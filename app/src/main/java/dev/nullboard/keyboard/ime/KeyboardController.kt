package dev.nullboard.keyboard.ime

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.nullboard.keyboard.ai.AiEngineRegistry
import dev.nullboard.keyboard.ai.RewriteAction
import dev.nullboard.keyboard.data.clipboard.ClipboardReader
import dev.nullboard.keyboard.data.history.HistoryKind
import dev.nullboard.keyboard.data.history.HistoryRepository
import dev.nullboard.keyboard.data.settings.KeyboardSettings
import dev.nullboard.keyboard.data.settings.SettingsRepository
import dev.nullboard.keyboard.data.settings.VoiceEngineChoice
import dev.nullboard.keyboard.sound.FeedbackController
import dev.nullboard.keyboard.ui.keyboard.KeyDef
import dev.nullboard.keyboard.ui.keyboard.KeyType
import dev.nullboard.keyboard.ui.keyboard.SymbolPage
import dev.nullboard.keyboard.voice.AndroidSpeechInput
import dev.nullboard.keyboard.voice.SpeechInput
import dev.nullboard.keyboard.voice.WhisperCppSpeechInput
import kotlinx.coroutines.flow.StateFlow

/**
 * Holds every piece of mutable IME state. The Compose UI reads it, the service
 * feeds it the current InputConnection, and all edits go through here.
 */
class KeyboardController(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val historyRepository: HistoryRepository,
    private val aiEngines: AiEngineRegistry,
    private val feedback: FeedbackController,
) {

    val settings: StateFlow<KeyboardSettings> = settingsRepository.settings

    var inputConnection: InputConnection? = null
        private set

    var editorInfo: EditorInfo? = null
        private set

    var shiftOn by mutableStateOf(false)
        private set
    var capsLock by mutableStateOf(false)
        private set

    val shiftActive: Boolean
        get() = shiftOn || capsLock

    var page by mutableStateOf(SymbolPage.Letters)
    var suggestions by mutableStateOf<List<String>>(emptyList())
        private set
    var variantKey by mutableStateOf<KeyDef?>(null)
        private set
    var historyVisible by mutableStateOf(false)
        private set
    var aiMenuVisible by mutableStateOf(false)
        private set
    var clipboardText by mutableStateOf<String?>(null)
        private set
    var listening by mutableStateOf(false)
        private set
    var voicePartial by mutableStateOf("")
        private set
    var message by mutableStateOf<String?>(null)
        private set

    val emojiRecents = mutableStateListOf<String>()

    val historyEntries = historyRepository.entries

    private var speechInput: SpeechInput? = null
    private var lastSpaceTap = 0L
    private var lastCommitted = ""

    fun attach(connection: InputConnection?, info: EditorInfo?) {
        inputConnection = connection
        editorInfo = info
        updateShiftFromContext()
        refreshSuggestions()
    }

    fun detach() {
        stopVoice()
        inputConnection = null
        editorInfo = null
        suggestions = emptyList()
        variantKey = null
        historyVisible = false
        aiMenuVisible = false
        clipboardText = null
    }

    fun release() {
        stopVoice()
    }

    fun onSelectionChanged() {
        updateShiftFromContext()
        refreshSuggestions()
    }

    fun onKey(key: KeyDef) {
        feedback.keyPress(settingsRepository.current)
        variantKey = null
        when (key.type) {
            KeyType.Character -> typeCharacter(key.output)
            KeyType.Shift -> cycleShift()
            KeyType.Backspace -> delete()
            KeyType.Enter -> enter()
            KeyType.Space -> space()
            KeyType.Symbols -> page = SymbolPage.Symbols1
            KeyType.SymbolsMore -> page = SymbolPage.Symbols2
            KeyType.Letters -> page = SymbolPage.Letters
            KeyType.Emoji -> page = SymbolPage.Emoji
            KeyType.Voice -> toggleVoice()
            KeyType.Comma -> {
                rememberWord()
                commitRaw(",")
                updateShiftFromContext()
            }

            KeyType.Period -> {
                rememberWord()
                commitRaw(".")
                updateShiftFromContext()
            }

            KeyType.ArrowLeft -> moveCursor(-1)
            KeyType.ArrowRight -> moveCursor(1)
        }
    }

    fun repeatKey(key: KeyDef) {
        when (key.type) {
            KeyType.Backspace -> delete()
            KeyType.ArrowLeft -> moveCursor(-1)
            KeyType.ArrowRight -> moveCursor(1)
            else -> Unit
        }
    }

    fun chooseVariant(variant: String) {
        variantKey = null
        typeCharacter(variant)
    }

    fun showVariants(key: KeyDef) {
        if (key.variants.isEmpty()) return
        variantKey = key
        historyVisible = false
        aiMenuVisible = false
    }

    fun dismissVariants() {
        variantKey = null
    }

    fun applySuggestion(word: String) {
        val ic = inputConnection ?: return
        val prefix = currentPrefix()
        if (prefix.isNotEmpty()) ic.deleteSurroundingText(prefix.length, 0)
        commitRaw("$word ")
        updateShiftFromContext()
    }

    fun commit(text: String) {
        commitRaw(text)
        updateShiftFromContext()
    }

    fun commitEmoji(emoji: String) {
        if (emojiRecents.contains(emoji)) emojiRecents.remove(emoji)
        emojiRecents.add(0, emoji)
        if (emojiRecents.size > 24) emojiRecents.removeAt(emojiRecents.lastIndex)
        commitRaw(emoji)
        val s = settingsRepository.current
        if (s.keepHistory) historyRepository.add(emoji, HistoryKind.Emoji, s.historyLimit)
        updateShiftFromContext()
    }

    fun toggleHistory() {
        historyVisible = !historyVisible
        aiMenuVisible = false
        variantKey = null
        clipboardText = if (historyVisible) ClipboardReader.read(context) else null
    }

    fun insertHistory(text: String) {
        commitRaw(text)
        historyVisible = false
        updateShiftFromContext()
    }

    fun removeHistory(id: Long) = historyRepository.remove(id)

    fun clearHistory() = historyRepository.clear()

    fun pasteClipboard() {
        val text = clipboardText ?: ClipboardReader.read(context)
        if (text.isNullOrBlank()) {
            message = "Portapapeles vacío"
            return
        }
        commitRaw(text)
        val s = settingsRepository.current
        if (s.keepHistory) historyRepository.add(text, HistoryKind.Clipboard, s.historyLimit)
        historyVisible = false
        updateShiftFromContext()
    }

    fun toggleAiMenu() {
        aiMenuVisible = !aiMenuVisible
        historyVisible = false
        variantKey = null
    }

    fun closeAiMenu() {
        aiMenuVisible = false
    }

    fun applyRewrite(action: RewriteAction) {
        aiMenuVisible = false
        val s = settingsRepository.current
        if (!s.aiEnabled) {
            message = "IA desactivada en ajustes"
            return
        }
        val ic = inputConnection ?: return
        val before = textBeforeCursor(600)
        if (before.isBlank()) {
            message = "Nada que reescribir"
            return
        }
        val start = before.lastIndexOfAny(charArrayOf('.', '!', '?', '\n')) + 1
        val segment = before.substring(start)
        val leading = segment.takeWhile { it.isWhitespace() }
        val core = segment.trim()
        if (core.isEmpty()) return
        val engine = aiEngines.resolve(s.aiEngine)
        val rewritten = leading + engine.rewrite(core, action)
        ic.deleteSurroundingText(segment.length, 0)
        ic.commitText(rewritten, 1)
        refreshSuggestions()
    }

    fun toggleVoice() {
        val s = settingsRepository.current
        if (!s.voiceEnabled) {
            message = "Voz desactivada en ajustes"
            return
        }
        if (listening) {
            stopVoice()
            return
        }
        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            message = "Concede el micrófono en Nullboard › Ajustes"
            return
        }
        val input = if (s.voiceEngine == VoiceEngineChoice.System) {
            AndroidSpeechInput(context)
        } else {
            WhisperCppSpeechInput()
        }
        if (!input.isAvailable) {
            message = "${input.displayName} no disponible"
            return
        }
        speechInput = input
        listening = true
        voicePartial = ""
        input.start(
            onPartial = { voicePartial = it },
            onFinal = { text ->
                commitRaw(text.trim() + " ")
                updateShiftFromContext()
                stopVoice()
            },
            onError = { error ->
                message = error
                stopVoice()
            },
        )
    }

    fun stopVoice() {
        speechInput?.stop()
        speechInput = null
        listening = false
        voicePartial = ""
    }

    fun clearMessage() {
        message = null
    }

    private fun typeCharacter(output: String) {
        val text = if (shiftActive) output.uppercase() else output
        commitRaw(text)
        if (!capsLock) shiftOn = false
        updateShiftFromContext()
    }

    private fun cycleShift() {
        when {
            capsLock -> {
                capsLock = false
                shiftOn = false
            }

            shiftOn -> capsLock = true
            else -> shiftOn = true
        }
    }

    private fun space() {
        val s = settingsRepository.current
        val now = System.currentTimeMillis()
        if (s.doubleSpacePeriod && now - lastSpaceTap < 350 && lastCommitted == " ") {
            inputConnection?.deleteSurroundingText(1, 0)
            commitRaw(". ")
        } else {
            rememberWord()
            commitRaw(" ")
        }
        lastSpaceTap = now
        updateShiftFromContext()
    }

    private fun enter() {
        rememberWord()
        val ic = inputConnection ?: return
        val action = editorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
        updateShiftFromContext()
    }

    private fun delete() {
        val ic = inputConnection ?: return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            val before = textBeforeCursor(2)
            val count = if (
                before.length >= 2 &&
                before[before.length - 2].isHighSurrogate() &&
                before[before.length - 1].isLowSurrogate()
            ) {
                2
            } else {
                1
            }
            ic.deleteSurroundingText(count, 0)
        }
        updateShiftFromContext()
        refreshSuggestions()
    }

    private fun moveCursor(direction: Int) {
        val ic = inputConnection ?: return
        val keyCode = if (direction < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun rememberWord() {
        val s = settingsRepository.current
        if (!s.keepHistory) return
        val before = textBeforeCursor(80)
        val word = before.takeLastWhile { it.isLetter() || it == '\'' || it == '-' }
        if (word.length >= 2) historyRepository.add(word, HistoryKind.Typed, s.historyLimit)
    }

    private fun updateShiftFromContext() {
        if (capsLock) return
        val s = settingsRepository.current
        if (!s.autoCapitalize) {
            shiftOn = false
            return
        }
        val before = inputConnection?.getTextBeforeCursor(4, 0)?.toString() ?: return
        val last = before.lastOrNull { !it.isWhitespace() }
        shiftOn = last == null || last in ".!?\n"
    }

    private fun refreshSuggestions() {
        val s = settingsRepository.current
        if (!s.showSuggestions || !s.aiEnabled) {
            suggestions = emptyList()
            return
        }
        val before = textBeforeCursor(64)
        suggestions = aiEngines.resolve(s.aiEngine).suggestions(before, 3)
    }

    private fun currentPrefix(): String =
        textBeforeCursor(64).takeLastWhile { it.isLetter() || it == '\'' || it == '-' }

    private fun textBeforeCursor(max: Int): String =
        runCatching { inputConnection?.getTextBeforeCursor(max, 0)?.toString().orEmpty() }
            .getOrDefault("")

    private fun commitRaw(text: String) {
        val ic = inputConnection ?: return
        ic.commitText(text, 1)
        lastCommitted = text
        refreshSuggestions()
    }
}
