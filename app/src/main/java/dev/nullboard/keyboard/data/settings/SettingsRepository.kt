package dev.nullboard.keyboard.data.settings

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local-only settings store. SharedPreferences keeps reads synchronous, which
 * matters because the IME needs its configuration on the very first frame.
 */
class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<KeyboardSettings> = _settings.asStateFlow()

    val current: KeyboardSettings
        get() = _settings.value

    fun update(transform: (KeyboardSettings) -> KeyboardSettings) {
        val next = transform(_settings.value)
        if (next == _settings.value) return
        _settings.value = next
        save(next)
    }

    fun resetAll() {
        prefs.edit().clear().apply()
        _settings.value = KeyboardSettings()
    }

    private fun load(): KeyboardSettings {
        val d = KeyboardSettings()
        return KeyboardSettings(
            onboardingDone = prefs.getBoolean(KEY_ONBOARDING, d.onboardingDone),
            theme = enum(KEY_THEME, d.theme),
            followSystemTheme = prefs.getBoolean(KEY_SYSTEM_THEME, d.followSystemTheme),
            accent = enum(KEY_ACCENT, d.accent),
            font = enum(KEY_FONT, d.font),
            keyShape = enum(KEY_SHAPE, d.keyShape),
            keyHeightDp = prefs.getInt(KEY_HEIGHT, d.keyHeightDp),
            fontSizeSp = prefs.getInt(KEY_FONT_SIZE, d.fontSizeSp),
            numberRow = prefs.getBoolean(KEY_NUMBER_ROW, d.numberRow),
            keySpacingDp = prefs.getInt(KEY_SPACING, d.keySpacingDp),
            keyVerticalSpacingDp = prefs.getInt(KEY_VERTICAL_SPACING, d.keyVerticalSpacingDp),
            keyboardMode = enum(KEY_MODE, d.keyboardMode),
            keyboardWidthPercent = prefs.getInt(KEY_WIDTH, d.keyboardWidthPercent),
            tabletLayout = enum(KEY_TABLET, d.tabletLayout),
            keySound = prefs.getBoolean(KEY_SOUND, d.keySound),
            soundVolume = prefs.getInt(KEY_SOUND_VOLUME, d.soundVolume),
            haptics = prefs.getBoolean(KEY_HAPTICS, d.haptics),
            hapticStrength = prefs.getInt(KEY_HAPTIC_STRENGTH, d.hapticStrength),
            layout = enum(KEY_LAYOUT, d.layout),
            inputLanguage = enum(KEY_LANGUAGE, d.inputLanguage),
            uiLanguage = enum(KEY_UI_LANGUAGE, d.uiLanguage),
            showSuggestions = prefs.getBoolean(KEY_SUGGESTIONS, d.showSuggestions),
            suggestionCount = prefs.getInt(KEY_SUGGESTION_COUNT, d.suggestionCount),
            autoCapitalize = prefs.getBoolean(KEY_AUTO_CAPS, d.autoCapitalize),
            doubleSpacePeriod = prefs.getBoolean(KEY_DOUBLE_SPACE, d.doubleSpacePeriod),
            autoCorrect = prefs.getBoolean(KEY_AUTO_CORRECT, d.autoCorrect),
            nextWordPrediction = prefs.getBoolean(KEY_NEXT_WORD, d.nextWordPrediction),
            swipeTyping = prefs.getBoolean(KEY_SWIPE, d.swipeTyping),
            keepHistory = prefs.getBoolean(KEY_HISTORY, d.keepHistory),
            clipboardHistory = prefs.getBoolean(KEY_CLIPBOARD, d.clipboardHistory),
            historyLimit = prefs.getInt(KEY_HISTORY_LIMIT, d.historyLimit),
            learnWords = prefs.getBoolean(KEY_LEARN, d.learnWords),
            dictionaryLimit = prefs.getInt(KEY_DICTIONARY_LIMIT, d.dictionaryLimit),
            learnContext = prefs.getBoolean(KEY_LEARN_CONTEXT, d.learnContext),
            incognito = prefs.getBoolean(KEY_INCOGNITO, d.incognito),
            checkUpdates = prefs.getBoolean(KEY_CHECK_UPDATES, d.checkUpdates),
            aiEnabled = prefs.getBoolean(KEY_AI, d.aiEnabled),
            aiEngine = enum(KEY_AI_ENGINE, d.aiEngine),
            voiceEnabled = prefs.getBoolean(KEY_VOICE, d.voiceEnabled),
            voiceEngine = enum(KEY_VOICE_ENGINE, d.voiceEngine),
            mediaOnlineEnabled = prefs.getBoolean(KEY_MEDIA_ENABLED, d.mediaOnlineEnabled),
            mediaSource = enum(KEY_MEDIA_SOURCE, d.mediaSource),
        )
    }

    private fun save(s: KeyboardSettings) {
        prefs.edit().apply {
            putBoolean(KEY_ONBOARDING, s.onboardingDone)
            putString(KEY_THEME, s.theme.name)
            putBoolean(KEY_SYSTEM_THEME, s.followSystemTheme)
            putString(KEY_ACCENT, s.accent.name)
            putString(KEY_FONT, s.font.name)
            putString(KEY_SHAPE, s.keyShape.name)
            putInt(KEY_HEIGHT, s.keyHeightDp)
            putInt(KEY_FONT_SIZE, s.fontSizeSp)
            putBoolean(KEY_NUMBER_ROW, s.numberRow)
            putInt(KEY_SPACING, s.keySpacingDp)
            putInt(KEY_VERTICAL_SPACING, s.keyVerticalSpacingDp)
            putString(KEY_MODE, s.keyboardMode.name)
            putInt(KEY_WIDTH, s.keyboardWidthPercent)
            putString(KEY_TABLET, s.tabletLayout.name)
            putBoolean(KEY_SOUND, s.keySound)
            putInt(KEY_SOUND_VOLUME, s.soundVolume)
            putBoolean(KEY_HAPTICS, s.haptics)
            putInt(KEY_HAPTIC_STRENGTH, s.hapticStrength)
            putString(KEY_LAYOUT, s.layout.name)
            putString(KEY_LANGUAGE, s.inputLanguage.name)
            putString(KEY_UI_LANGUAGE, s.uiLanguage.name)
            putBoolean(KEY_SUGGESTIONS, s.showSuggestions)
            putInt(KEY_SUGGESTION_COUNT, s.suggestionCount)
            putBoolean(KEY_AUTO_CAPS, s.autoCapitalize)
            putBoolean(KEY_DOUBLE_SPACE, s.doubleSpacePeriod)
            putBoolean(KEY_AUTO_CORRECT, s.autoCorrect)
            putBoolean(KEY_NEXT_WORD, s.nextWordPrediction)
            putBoolean(KEY_SWIPE, s.swipeTyping)
            putBoolean(KEY_HISTORY, s.keepHistory)
            putBoolean(KEY_CLIPBOARD, s.clipboardHistory)
            putInt(KEY_HISTORY_LIMIT, s.historyLimit)
            putBoolean(KEY_LEARN, s.learnWords)
            putInt(KEY_DICTIONARY_LIMIT, s.dictionaryLimit)
            putBoolean(KEY_LEARN_CONTEXT, s.learnContext)
            putBoolean(KEY_INCOGNITO, s.incognito)
            putBoolean(KEY_CHECK_UPDATES, s.checkUpdates)
            putBoolean(KEY_AI, s.aiEnabled)
            putString(KEY_AI_ENGINE, s.aiEngine.name)
            putBoolean(KEY_VOICE, s.voiceEnabled)
            putString(KEY_VOICE_ENGINE, s.voiceEngine.name)
            putBoolean(KEY_MEDIA_ENABLED, s.mediaOnlineEnabled)
            putString(KEY_MEDIA_SOURCE, s.mediaSource.name)
        }.apply()
    }

    private inline fun <reified T : Enum<T>> enum(key: String, default: T): T {
        val raw = prefs.getString(key, null) ?: return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }

    private companion object {
        const val PREFS_NAME = "nullboard_settings"

        const val KEY_THEME = "theme"
        const val KEY_ONBOARDING = "onboarding_done"
        const val KEY_SYSTEM_THEME = "follow_system_theme"
        const val KEY_ACCENT = "accent"
        const val KEY_FONT = "font"
        const val KEY_SHAPE = "key_shape"
        const val KEY_HEIGHT = "key_height"
        const val KEY_FONT_SIZE = "font_size"
        const val KEY_VERTICAL_SPACING = "key_vertical_spacing"
        const val KEY_NUMBER_ROW = "number_row"
        const val KEY_SPACING = "key_spacing"
        const val KEY_MODE = "keyboard_mode"
        const val KEY_WIDTH = "keyboard_width"
        const val KEY_TABLET = "tablet_layout"
        const val KEY_SOUND = "key_sound"
        const val KEY_SOUND_VOLUME = "sound_volume"
        const val KEY_HAPTICS = "haptics"
        const val KEY_HAPTIC_STRENGTH = "haptic_strength"
        const val KEY_LAYOUT = "layout"
        const val KEY_LANGUAGE = "input_language"
        const val KEY_UI_LANGUAGE = "ui_language"
        const val KEY_SUGGESTIONS = "suggestions"
        const val KEY_SUGGESTION_COUNT = "suggestion_count"
        const val KEY_AUTO_CAPS = "auto_caps"
        const val KEY_DOUBLE_SPACE = "double_space"
        const val KEY_AUTO_CORRECT = "auto_correct"
        const val KEY_NEXT_WORD = "next_word"
        const val KEY_SWIPE = "swipe_typing"
        const val KEY_HISTORY = "history"
        const val KEY_CLIPBOARD = "clipboard"
        const val KEY_HISTORY_LIMIT = "history_limit"
        const val KEY_LEARN = "learn_words"
        const val KEY_DICTIONARY_LIMIT = "dictionary_limit"
        const val KEY_LEARN_CONTEXT = "learn_context"
        const val KEY_INCOGNITO = "incognito"
        const val KEY_CHECK_UPDATES = "check_updates"
        const val KEY_AI = "ai"
        const val KEY_AI_ENGINE = "ai_engine"
        const val KEY_VOICE = "voice"
        const val KEY_VOICE_ENGINE = "voice_engine"
        const val KEY_MEDIA_ENABLED = "media_enabled"
        const val KEY_MEDIA_SOURCE = "media_source"
    }
}
