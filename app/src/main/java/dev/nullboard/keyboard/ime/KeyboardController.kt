package dev.nullboard.keyboard.ime

import android.Manifest
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.text.InputType
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import dev.nullboard.keyboard.ai.AiEngineRegistry
import dev.nullboard.keyboard.ai.LocalAiEngine
import dev.nullboard.keyboard.ai.RewriteAction
import dev.nullboard.keyboard.data.clipboard.ClipboardReader
import dev.nullboard.keyboard.data.diagnostics.DiagnosticsLog
import dev.nullboard.keyboard.data.dictionary.UserDictionaryRepository
import dev.nullboard.keyboard.data.history.HistoryKind
import dev.nullboard.keyboard.data.history.HistoryRepository
import dev.nullboard.keyboard.data.learning.NgramModel
import dev.nullboard.keyboard.data.learning.NgramRepository
import dev.nullboard.keyboard.data.settings.KeyboardSettings
import dev.nullboard.keyboard.data.settings.InputLanguage
import dev.nullboard.keyboard.data.settings.MediaSource
import dev.nullboard.keyboard.data.settings.SettingsRepository
import dev.nullboard.keyboard.data.settings.VoiceEngineChoice
import dev.nullboard.keyboard.gif.MediaDownloader
import dev.nullboard.keyboard.gif.MediaItem
import dev.nullboard.keyboard.handwriting.InkStroke
import dev.nullboard.keyboard.handwriting.InkTemplateRepository
import dev.nullboard.keyboard.language.HangulComposer
import dev.nullboard.keyboard.language.TranslationDictionary
import dev.nullboard.keyboard.sound.FeedbackController
import dev.nullboard.keyboard.ui.keyboard.KeyDef
import dev.nullboard.keyboard.ui.keyboard.KeyType
import dev.nullboard.keyboard.ui.emoji.EmojiSuggester
import dev.nullboard.keyboard.ui.keyboard.SymbolPage
import dev.nullboard.keyboard.ui.settings.SettingsActivity
import java.io.File
import dev.nullboard.keyboard.ui.localization.AppStrings
import java.util.Locale
import dev.nullboard.keyboard.voice.AndroidSpeechInput
import dev.nullboard.keyboard.voice.SpeechInput
import dev.nullboard.keyboard.voice.TextSpeaker
import dev.nullboard.keyboard.voice.WhisperCppSpeechInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Holds every piece of mutable IME state. The Compose UI reads it, the service
 * feeds it the current InputConnection, and all edits go through here.
 */
class KeyboardController(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val historyRepository: HistoryRepository,
    private val userDictionaryRepository: UserDictionaryRepository,
    private val inkTemplateRepository: InkTemplateRepository,
    private val ngramRepository: NgramRepository,
    private val aiEngines: AiEngineRegistry,
    private val feedback: FeedbackController,
) {

    val settings: StateFlow<KeyboardSettings> = settingsRepository.settings

    private fun strings(): AppStrings = AppStrings.resolve(
        settingsRepository.current.uiLanguage,
        Locale.getDefault(),
    )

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
    var emojiSuggestions by mutableStateOf<List<String>>(emptyList())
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
    var handwritingVisible by mutableStateOf(false)
        private set
    var voicePartial by mutableStateOf("")
        private set
    var message by mutableStateOf<String?>(null)
        private set

    val emojiRecents = historyRepository.emojiRecents

    val historyEntries = historyRepository.entries

    val inkTemplateEntries = inkTemplateRepository.templates

    private var speechInput: SpeechInput? = null
    private var speaker: TextSpeaker? = null
    private val mediaScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var lastSpaceTap = 0L
    private var lastCommitted = ""
    private var suggestionCachePrefix: String? = null
    private var suggestionCache: List<String> = emptyList()
    private var lastCommitAt = 0L
    private var swipeUndo = 0
    private var swipeCapitalize = false
    private val hangulJamos = mutableListOf<Char>()
    private var compositionLength = 0
    private var compositionText = ""
    private val recentWords = ArrayDeque<String>()
    private var lastCorrection: Correction? = null

    private val clipboardListener =
        ClipboardManager.OnPrimaryClipChangedListener { onClipboardChanged() }
    private var clipboardListenerRegistered = false

    private data class Correction(val original: String, val corrected: String, val at: Long)

    /** Password fields and editors that opt out of personalized learning. */
    private val sensitiveField: Boolean
        get() {
            val info = editorInfo ?: return false
            if (info.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING != 0) return true
            val inputType = info.inputType
            if (inputType and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS != 0) return true
            val variation = inputType and InputType.TYPE_MASK_VARIATION
            return when (inputType and InputType.TYPE_MASK_CLASS) {
                InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD

                InputType.TYPE_CLASS_NUMBER ->
                    variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD

                else -> false
            }
        }

    fun attach(connection: InputConnection?, info: EditorInfo?) {
        inputConnection = connection
        editorInfo = info
        suggestionCachePrefix = null
        suggestionCache = emptyList()
        registerClipboardListener()
        clipboardText = if (settingsRepository.current.clipboardHistory) {
            ClipboardReader.read(context)
        } else {
            null
        }
        DiagnosticsLog.log("IME adjuntado · ${settingsRepository.current.inputLanguage.code}")
        updateShiftFromContext()
        refreshSuggestions()
    }

    fun detach() {
        stopVoice()
        speaker?.stop()
        finishComposition()
        recentWords.clear()
        unregisterClipboardListener()
        // Flush deferred writes so nothing learned is lost between sessions.
        historyRepository.flush()
        userDictionaryRepository.flush()
        ngramRepository.flush()
        DiagnosticsLog.log("IME separado")
        inputConnection = null
        editorInfo = null
        suggestions = emptyList()
        emojiSuggestions = emptyList()
        variantKey = null
        historyVisible = false
        aiMenuVisible = false
        handwritingVisible = false
        clipboardText = null
        suggestionCachePrefix = null
        suggestionCache = emptyList()
    }

    fun release() {
        stopVoice()
        speaker?.shutdown()
        speaker = null
        mediaScope.cancel()
    }

    fun setMediaSource(source: MediaSource) {
        settingsRepository.update { it.copy(mediaSource = source) }
    }

    fun openSettings() {
        runCatching {
            context.startActivity(
                Intent(context, SettingsActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    /** Downloads [item] and inserts it as real content, falling back to its link. */
    fun insertMedia(item: MediaItem) {
        mediaScope.launch {
            val file = MediaDownloader.download(context, item)
            withContext(Dispatchers.Main) {
                val inserted = file != null && commitMediaContent(file, item)
                if (inserted) {
                    message = strings().msgMediaInserted
                } else {
                    commitRaw(item.url)
                    message = strings().msgMediaLinkInserted
                }
            }
        }
    }

    private fun commitMediaContent(file: File, item: MediaItem): Boolean {
        val ic = inputConnection ?: return false
        val info = editorInfo ?: return false
        val mime = item.mimeType()
        val supported = EditorInfoCompat.getContentMimeTypes(info)
        if (supported != null && supported.isNotEmpty() &&
            mime !in supported && "*/*" !in supported && "image/*" !in supported
        ) {
            return false
        }
        return runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", file)
            val contentInfo = InputContentInfoCompat(
                uri,
                ClipDescription("Nullboard media", arrayOf(mime)),
                null,
            )
            InputConnectionCompat.commitContent(ic, info, contentInfo, 0, null)
        }.getOrDefault(false)
    }

    fun onSelectionChanged() {
        updateShiftFromContext()
        refreshSuggestions()
    }

    fun onKey(key: KeyDef) {
        feedback.keyPress(settingsRepository.current)
        variantKey = null
        if (key.type != KeyType.Backspace) lastCorrection = null
        // Any key except shift/backspace closes an in-progress Hangul syllable.
        if (key.type != KeyType.Shift && key.type != KeyType.Backspace) {
            val continuesHangul = key.type == KeyType.Character &&
                settingsRepository.current.inputLanguage == InputLanguage.Korean &&
                key.output.length == 1 &&
                HangulComposer.isJamo(key.output[0])
            if (!continuesHangul) finishComposition()
        }
        when (key.type) {
            KeyType.Character -> {
                val output = if (shiftActive) key.shiftOutput ?: key.output else key.output
                val koreanJamo = settingsRepository.current.inputLanguage == InputLanguage.Korean &&
                    output.length == 1 &&
                    HangulComposer.isJamo(output[0])
                if (koreanJamo) {
                    typeHangul(output[0])
                } else {
                    typeCharacter(output)
                }
            }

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
                autoCorrect()
                rememberWord()
                commitRaw(key.output)
                updateShiftFromContext()
            }

            KeyType.Period -> {
                autoCorrect()
                rememberWord()
                commitRaw(key.output)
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
        finishComposition()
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
        val display = if (shiftActive) word.replaceFirstChar { it.titlecase() } else word
        commitRaw("$display${wordSeparator()}")
        val s = settingsRepository.current
        if (s.learnWords && !sensitiveField && !s.incognito) {
            userDictionaryRepository.learn(display, s.dictionaryLimit)
        }
        updateShiftFromContext()
    }

    fun commit(text: String) {
        commitRaw(text)
        updateShiftFromContext()
    }

    /** Called once a drag is recognized as a swipe; remembers what to undo. */
    fun beginSwipe() {
        val recent = System.currentTimeMillis() - lastCommitAt < 500
        swipeUndo = if (recent && lastCommitted.length == 1 && lastCommitted[0].isLetter()) 1 else 0
        swipeCapitalize = recent && lastCommitted.firstOrNull()?.isUpperCase() == true
    }

    fun finishSwipe(word: String) {
        val ic = inputConnection ?: return
        if (swipeUndo > 0) ic.deleteSurroundingText(swipeUndo, 0)
        val display = if (swipeCapitalize) word.replaceFirstChar { it.titlecase() } else word
        swipeUndo = 0
        swipeCapitalize = false
        commitRaw("$display${wordSeparator()}")
        DiagnosticsLog.log("gesto decodificado · ${display.length} letras")
        val s = settingsRepository.current
        if (s.learnWords && !sensitiveField && !s.incognito) {
            userDictionaryRepository.learn(display, s.dictionaryLimit)
        }
        updateShiftFromContext()
    }

    fun cancelSwipe() {
        swipeUndo = 0
        swipeCapitalize = false
    }

    fun swipeCandidates(): List<String> = engine().swipeCandidates()

    fun commitEmoji(emoji: String) {
        commitRaw(emoji)
        val s = settingsRepository.current
        if (!sensitiveField && !s.incognito) historyRepository.rememberEmoji(emoji)
        if (s.keepHistory && !sensitiveField && !s.incognito) {
            historyRepository.add(emoji, HistoryKind.Emoji, s.historyLimit)
        }
        updateShiftFromContext()
    }

    fun toggleHistory() {
        historyVisible = !historyVisible
        aiMenuVisible = false
        variantKey = null
        clipboardText = if (historyVisible && settingsRepository.current.clipboardHistory) {
            ClipboardReader.read(context)
        } else {
            null
        }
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
            message = strings().msgClipboardEmpty
            return
        }
        commitRaw(text)
        val s = settingsRepository.current
        if (s.clipboardHistory && s.keepHistory && !sensitiveField && !s.incognito) {
            historyRepository.add(text, HistoryKind.Clipboard, s.historyLimit)
        }
        historyVisible = false
        updateShiftFromContext()
    }

    fun togglePinHistory(id: Long) = historyRepository.togglePin(id)

    /** Saves the current system clip as a pinned reminder in the history strip. */
    fun saveCurrentClipboard() {
        val s = settingsRepository.current
        val text = clipboardText ?: ClipboardReader.read(context)
        if (text.isNullOrBlank()) {
            message = strings().msgClipboardEmpty
            return
        }
        if (sensitiveField) {
            message = strings().msgSensitiveField
            return
        }
        if (s.incognito) {
            message = strings().msgIncognitoBlocked
            return
        }
        clipboardText = text
        historyRepository.add(text, HistoryKind.Clipboard, s.historyLimit, pinned = true)
        message = strings().msgSavedClip
    }

    /** Records the selection (or current word/sentence) as a pinned clip. */
    fun rememberSelectionAsClip() {
        val s = settingsRepository.current
        if (sensitiveField || s.incognito) {
            message = strings().msgIncognitoBlocked
            return
        }
        val ic = inputConnection ?: return
        val selected = ic.getSelectedText(0)?.toString()?.takeIf { it.isNotBlank() }
        val text = selected ?: currentWordOf(textBeforeCursor(200))
            .takeIf { it.isNotBlank() }
            ?: textBeforeCursor(200).substringAfterLastAnySentence().trim()
                .takeIf { it.isNotBlank() }
        if (text.isNullOrBlank()) {
            message = strings().msgNothingToRemember
            return
        }
        historyRepository.add(text.take(280), HistoryKind.Clipboard, s.historyLimit, pinned = true)
        message = strings().msgRemembered
    }

    /** Copies the selection, falling back to the word being typed. */
    fun copySelectionOrWord() {
        val ic = inputConnection ?: return
        val text = ic.getSelectedText(0)?.toString()?.takeIf { it.isNotBlank() }
            ?: currentPrefix().takeIf { it.isNotBlank() }
        if (text.isNullOrBlank()) {
            message = strings().msgNothingToCopy
            return
        }
        message = if (ClipboardReader.write(context, text)) strings().msgCopied else strings().msgCouldNotCopy
    }

    fun cutSelection() {
        val ic = inputConnection ?: return
        val selected = ic.getSelectedText(0)?.toString()?.takeIf { it.isNotBlank() }
        if (selected.isNullOrBlank()) {
            message = strings().msgSelectToCut
            return
        }
        if (!ClipboardReader.write(context, selected)) {
            message = strings().msgCouldNotCut
            return
        }
        ic.commitText("", 1)
        message = strings().msgCut
        updateShiftFromContext()
        refreshSuggestions()
    }

    fun selectAll() {
        val ic = inputConnection ?: return
        ic.performContextMenuAction(android.R.id.selectAll)
    }

    private fun String.substringAfterLastAnySentence(): String {
        val start = lastIndexOfAny(charArrayOf('.', '!', '?', '\n')) + 1
        return drop(start)
    }

    private fun registerClipboardListener() {
        if (clipboardListenerRegistered) return
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return
        runCatching { manager.addPrimaryClipChangedListener(clipboardListener) }
            .onSuccess { clipboardListenerRegistered = true }
    }

    private fun unregisterClipboardListener() {
        if (!clipboardListenerRegistered) return
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        runCatching { manager?.removePrimaryClipChangedListener(clipboardListener) }
        clipboardListenerRegistered = false
    }

    private fun onClipboardChanged() {
        val s = settingsRepository.current
        val text = if (s.clipboardHistory) ClipboardReader.read(context) else null
        clipboardText = text
        if (text.isNullOrBlank()) return
        // Auto-save copies as clips, unless the field is sensitive/incognito.
        if (s.clipboardHistory && s.keepHistory && !sensitiveField && !s.incognito) {
            historyRepository.add(text, HistoryKind.Clipboard, s.historyLimit)
        }
    }

    /** Translates the selection (or last sentence) ES <-> EN, fully offline. */
    fun translateText() {
        aiMenuVisible = false
        val ic = inputConnection ?: return
        val before = textBeforeCursor(600)
        val selected = ic.getSelectedText(0)?.toString()
        val segment: String
        val replaceFrom: Int
        if (!selected.isNullOrEmpty()) {
            segment = selected
            replaceFrom = -1
        } else {
            if (before.isBlank()) {
                message = strings().msgNothingToTranslate
                return
            }
            val start = before.lastIndexOfAny(charArrayOf('.', '!', '?', '\n')) + 1
            segment = before.substring(start)
            replaceFrom = start
        }
        val leading = segment.takeWhile { it.isWhitespace() }
        val trailing = segment.takeLastWhile { it.isWhitespace() }
        val core = segment.trim()
        if (core.isEmpty()) {
            message = strings().msgNothingToTranslate
            return
        }
        val toEnglish = settingsRepository.current.inputLanguage != InputLanguage.English
        val translated = TranslationDictionary.translate(core, toEnglish = toEnglish)
        if (translated == core) {
            message = strings().msgNothingToTranslate
            return
        }
        if (replaceFrom >= 0) {
            ic.deleteSurroundingText(segment.length, 0)
        } else {
            ic.commitText("", 1)
        }
        ic.commitText(leading + translated + trailing, 1)
        refreshSuggestions()
    }

    fun toggleAiMenu() {
        aiMenuVisible = !aiMenuVisible
        historyVisible = false
        variantKey = null
    }

    fun closeAiMenu() {
        aiMenuVisible = false
    }

    fun toggleHandwriting() {
        handwritingVisible = !handwritingVisible
        historyVisible = false
        aiMenuVisible = false
        variantKey = null
    }

    fun learnInk(label: String, strokes: List<InkStroke>) =
        inkTemplateRepository.learn(label, strokes)

    fun applyRewrite(action: RewriteAction) {
        aiMenuVisible = false
        val s = settingsRepository.current
        if (!s.aiEnabled) {
            message = strings().msgAiDisabled
            return
        }
        val ic = inputConnection ?: return
        val before = textBeforeCursor(600)
        if (before.isBlank()) {
            message = strings().msgNothingToRewrite
            return
        }
        val start = before.lastIndexOfAny(charArrayOf('.', '!', '?', '\n')) + 1
        val segment = before.substring(start)
        val leading = segment.takeWhile { it.isWhitespace() }
        val core = segment.trim()
        if (core.isEmpty()) return
        val engine = engine()
        val rewritten = leading + engine.rewrite(core, action)
        ic.deleteSurroundingText(segment.length, 0)
        ic.commitText(rewritten, 1)
        refreshSuggestions()
    }

    fun toggleVoice() {
        val s = settingsRepository.current
        if (!s.voiceEnabled) {
            message = strings().msgVoiceDisabled
            return
        }
        if (listening) {
            stopVoice()
            return
        }
        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            message = strings().msgMicGuide
            return
        }
        val input = if (s.voiceEngine == VoiceEngineChoice.System) {
            AndroidSpeechInput(
                context,
                locale = inputLocale(),
                errorMessage = { code -> strings().voiceError(code) },
            )
        } else {
            WhisperCppSpeechInput()
        }
        if (!input.isAvailable) {
            message = strings().engineUnavailable(input.displayName)
            return
        }
        speechInput = input
        listening = true
        voicePartial = ""
        DiagnosticsLog.log("dictado iniciado · ${input.id}")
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

    /** Reads the selection (or the last sentence) aloud in the input language. */
    fun speakLastText() {
        if (sensitiveField) {
            message = strings().msgSensitiveField
            return
        }
        val ic = inputConnection ?: return
        val text = ic.getSelectedText(0)?.toString()
            ?.takeIf { it.isNotBlank() }
            ?: textBeforeCursor(600).substringAfterLastAnySentence().trim()
                .takeIf { it.isNotBlank() }
        if (text.isNullOrBlank()) {
            message = strings().msgNothingToSpeak
            return
        }
        val tts = speaker ?: TextSpeaker(context).also { speaker = it }
        tts.speak(text.take(1200), inputLocale())
        message = strings().msgSpeaking
    }

    private fun inputLocale(): Locale = Locale.forLanguageTag(
        when (settingsRepository.current.inputLanguage.code) {
            "es" -> "es-ES"
            "en" -> "en-US"
            "fr" -> "fr-FR"
            "it" -> "it-IT"
            "ja" -> "ja-JP"
            "zh" -> "zh-CN"
            "ko" -> "ko-KR"
            else -> settingsRepository.current.inputLanguage.code
        },
    )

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

    /** Feeds one jamo into the current Hangul syllable and repaints it. */
    private fun typeHangul(jamo: Char) {
        if (!compositionMatchesCursor()) finishComposition()
        hangulJamos.add(jamo)
        replaceComposition(HangulComposer.compose(hangulJamos))
        if (!capsLock) shiftOn = false
        updateShiftFromContext()
    }

    private fun replaceComposition(text: String) {
        val ic = inputConnection ?: return
        if (compositionLength > 0) ic.deleteSurroundingText(compositionLength, 0)
        if (text.isNotEmpty()) ic.commitText(text, 1)
        compositionLength = text.length
        compositionText = text
        lastCommitted = text
        lastCommitAt = System.currentTimeMillis()
        refreshSuggestions()
    }

    private fun finishComposition() {
        hangulJamos.clear()
        compositionLength = 0
        compositionText = ""
    }

    /**
     * True when the text just before the cursor is still the syllable we are
     * composing. False means the user moved the cursor (or the editor changed
     * the text) and continuing would delete the wrong characters.
     */
    private fun compositionMatchesCursor(): Boolean {
        if (compositionLength == 0) return true
        val ic = inputConnection ?: return false
        val before = runCatching { ic.getTextBeforeCursor(compositionLength, 0)?.toString() }
            .getOrNull()
        return before == compositionText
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
            autoCorrect()
            rememberWord()
            commitRaw(" ")
        }
        lastSpaceTap = now
        updateShiftFromContext()
    }

    private fun enter() {
        autoCorrect()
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
        if (compositionLength > 0 && !compositionMatchesCursor()) finishComposition()
        if (compositionLength > 0) {
            if (hangulJamos.isNotEmpty()) hangulJamos.removeAt(hangulJamos.lastIndex)
            val text = HangulComposer.compose(hangulJamos)
            ic.deleteSurroundingText(compositionLength, 0)
            if (text.isNotEmpty()) ic.commitText(text, 1)
            compositionLength = text.length
            compositionText = text
            lastCommitted = text
            refreshSuggestions()
            return
        }
        val pending = lastCorrection
        if (pending != null &&
            System.currentTimeMillis() - pending.at < UNDO_WINDOW_MS &&
            undoCorrection(ic, pending)
        ) {
            return
        }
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

    /** Restores the word replaced by autocorrection, if it is still right there. */
    private fun undoCorrection(ic: InputConnection, pending: Correction): Boolean {
        val before = textBeforeCursor(pending.corrected.length + 1)
        val length = when {
            before.endsWith(pending.corrected + " ") -> pending.corrected.length + 1
            before.endsWith(pending.corrected) -> pending.corrected.length
            else -> return false
        }
        lastCorrection = null
        ic.deleteSurroundingText(length, 0)
        ic.commitText(pending.original, 1)
        val s = settingsRepository.current
        if (s.learnWords && !sensitiveField && !s.incognito) {
            // The user rejected this correction: remember the word as theirs.
            userDictionaryRepository.learn(pending.original, s.dictionaryLimit)
        }
        DiagnosticsLog.log("corrección deshecha")
        updateShiftFromContext()
        refreshSuggestions()
        return true
    }

    /** Deletes trailing spaces plus one whole word. */
    fun deleteWord() {
        val ic = inputConnection ?: return
        finishComposition()
        val before = textBeforeCursor(64)
        var index = before.length
        while (index > 0 && before[index - 1].isWhitespace()) index--
        while (index > 0 && !before[index - 1].isWhitespace()) index--
        val count = before.length - index
        if (count == 0) return
        ic.deleteSurroundingText(count, 0)
        updateShiftFromContext()
        refreshSuggestions()
    }

    fun moveCursor(direction: Int) {        val ic = inputConnection ?: return
        val keyCode = if (direction < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun rememberWord() {
        val s = settingsRepository.current
        if (sensitiveField || s.incognito) return
        val before = textBeforeCursor(80)
        val word = before.takeLastWhile { it.isLetter() || it == '\'' || it == '-' }
        if (word.length < 2) return
        if (s.keepHistory) historyRepository.add(word, HistoryKind.Typed, s.historyLimit)
        if (s.learnWords) userDictionaryRepository.learn(word, s.dictionaryLimit)
        if (s.learnContext) {
            ngramRepository.learn(recentWords.toList(), word)
            recentWords.addLast(word)
            while (recentWords.size > NgramModel.MAX_CONTEXT) recentWords.removeFirst()
        }
    }

    private fun updateShiftFromContext() {
        if (capsLock) return
        val s = settingsRepository.current
        if (!s.autoCapitalize || sensitiveField) {
            shiftOn = false
            return
        }
        val before = inputConnection?.getTextBeforeCursor(4, 0)?.toString() ?: return
        val last = before.lastOrNull { !it.isWhitespace() }
        shiftOn = last == null || last in ".!?\n"
    }

    /**
     * Replaces the word under the cursor when it is unknown and another word is
     * one edit away. Conservative on purpose: never touches known words,
     * acronyms, words with punctuation, selections or sensitive fields.
     */
    private fun autoCorrect() {
        val s = settingsRepository.current
        if (!s.autoCorrect || sensitiveField) return
        val ic = inputConnection ?: return
        if (!ic.getSelectedText(0).isNullOrEmpty()) return
        val word = currentPrefix()
        if (word.length < 3) return
        if (word.any { !it.isLetter() } || word.all { it.isUpperCase() }) return
        val engine = engine()
        if (engine.isKnownWord(word)) return
        val correction = engine.correction(word, recentWords.toList()) ?: return
        val display = if (word.first().isUpperCase()) {
            correction.replaceFirstChar { it.titlecase() }
        } else {
            correction
        }
        ic.deleteSurroundingText(word.length, 0)
        commitRaw(display)
        lastCorrection = Correction(word, display, System.currentTimeMillis())
        DiagnosticsLog.log("autocorrección aplicada · ${word.length} letras")
    }

    private fun refreshSuggestions() {
        val s = settingsRepository.current
        if (!s.showSuggestions || !s.aiEnabled || sensitiveField) {
            suggestions = emptyList()
            emojiSuggestions = emptyList()
            return
        }
        val before = textBeforeCursor(64)
        // Cheap and context-dependent (last words, not just the prefix), so it
        // is recomputed on every refresh instead of using the cache below.
        emojiSuggestions = if (s.incognito) {
            emptyList()
        } else {
            EmojiSuggester.suggest(before, limit = 3)
        }
        val prefix = currentWordOf(before)
        // At a word boundary the prediction depends on the previous word, so
        // the prefix alone is not a valid cache key.
        val key = if (prefix.isNotEmpty()) {
            "w:${s.suggestionCount}:$prefix"
        } else {
            val previous = before.trimEnd()
                .takeLastWhile { it.isLetter() || it == '\'' || it == '-' }
                .lowercase()
            "n:${s.suggestionCount}:${s.nextWordPrediction}:$previous"
        }
        if (key == suggestionCachePrefix) {
            suggestions = suggestionCache
            return
        }
        val result = if (prefix.isEmpty() && !s.nextWordPrediction) {
            emptyList()
        } else {
            engine().suggestions(before, s.suggestionCount)
        }
        suggestionCachePrefix = key
        suggestionCache = result
        suggestions = result
    }

    private fun currentPrefix(): String = currentWordOf(textBeforeCursor(64))

    /** Japanese and Chinese do not separate words with spaces. */
    private fun wordSeparator(): String = when (settingsRepository.current.inputLanguage) {
        InputLanguage.Japanese, InputLanguage.Chinese -> ""
        else -> " "
    }

    private fun engine(): LocalAiEngine = aiEngines.resolve(
        settingsRepository.current.aiEngine,
        settingsRepository.current.inputLanguage,
    )

    private fun currentWordOf(text: String): String =
        text.takeLastWhile { it.isLetter() || it == '\'' || it == '-' }

    private fun textBeforeCursor(max: Int): String =
        runCatching { inputConnection?.getTextBeforeCursor(max, 0)?.toString().orEmpty() }
            .getOrDefault("")

    private fun commitRaw(text: String) {
        val ic = inputConnection ?: return
        ic.commitText(text, 1)
        lastCommitted = text
        lastCommitAt = System.currentTimeMillis()
        refreshSuggestions()
    }

    private companion object {
        const val UNDO_WINDOW_MS = 5000L
    }
}
