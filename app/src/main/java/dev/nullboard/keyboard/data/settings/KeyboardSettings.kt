package dev.nullboard.keyboard.data.settings

enum class KeyboardTheme(val label: String) {
    MonoDark("Mono oscuro"),
    MonoLight("Mono claro"),
    Paper("Papel"),
    Contrast("Alto contraste"),
    ;

    val isLight: Boolean
        get() = this == MonoLight || this == Paper
}

enum class AccentColor(val label: String, val argb: Long) {
    NothingRed("Rojo Nothing", 0xFFD71921),
    Mono("Mono", 0xFFEDEDED),
    Graphite("Grafito", 0xFF8A8A8A),
    Amber("Ámbar", 0xFFFFB000),
    Mint("Menta", 0xFF7CE7B2),
}

enum class KeyboardFont(val label: String) {
    Mono("Monoespaciada"),
    Sans("Sans"),
    Serif("Serif"),
    Cursive("Cursiva"),
}

enum class KeyShape(val label: String) {
    Squircle("Squircle"),
    Rounded("Redondeada"),
    Square("Cuadrada"),
}

enum class KeyboardLayout(val label: String) {
    Qwerty("QWERTY"),
    QwertyEs("QWERTY español"),
    Azerty("AZERTY"),
    Qwertz("QWERTZ"),
    Dvorak("Dvorak"),
}

/** UI language. [code] is an empty string for "follow the system". */
enum class UiLanguage(val label: String, val code: String) {
    System("Sistema", ""),
    Spanish("Español", "es"),
    English("English", "en"),
    French("Français", "fr"),
    Italian("Italiano", "it"),
    Portuguese("Português", "pt"),
}

enum class InputLanguage(val label: String, val code: String) {
    Spanish("Español", "es"),
    English("English", "en"),
    French("Français", "fr"),
    Italian("Italiano", "it"),
    Japanese("日本語", "ja"),
    Chinese("中文", "zh"),
    Korean("한국어", "ko"),
}

enum class KeyboardMode(val label: String) {    Standard("Normal"),
    OneHandLeft("Una mano · izq."),
    OneHandRight("Una mano · der."),
    Floating("Flotante"),
}

enum class TabletLayout(val label: String) {
    Auto("Automático"),
    Wide("Ancho completo"),
    Split("Dividido"),
}

enum class AiEngineChoice(val label: String) {
    Heuristic("Heurístico offline"),
    LlamaCpp("Llama.cpp (no instalado)"),
}

/** Free, keyless stock-media sources for the GIF/photos panel. */
enum class MediaSource(val label: String) {
    Openverse("Openverse"),
    Wikimedia("Wikimedia"),
    Picsum("Picsum"),
}

enum class VoiceEngineChoice(val label: String) {
    System("Voz del sistema"),
    WhisperCpp("Whisper.cpp (no instalado)"),
}

/**
 * Every user-facing knob of Nullboard. Immutable and persisted locally by
 * [SettingsRepository]. Nothing here ever leaves the device.
 */
data class KeyboardSettings(
    val onboardingDone: Boolean = false,
    val theme: KeyboardTheme = KeyboardTheme.MonoDark,
    val followSystemTheme: Boolean = false,
    val accent: AccentColor = AccentColor.NothingRed,
    val font: KeyboardFont = KeyboardFont.Mono,
    val keyShape: KeyShape = KeyShape.Squircle,
    val keyHeightDp: Int = 54,
    val fontSizeSp: Int = 20,
    val numberRow: Boolean = false,
    val keySpacingDp: Int = 3,
    val keyVerticalSpacingDp: Int = 2,

    val keyboardMode: KeyboardMode = KeyboardMode.Standard,
    val keyboardWidthPercent: Int = 88,
    val tabletLayout: TabletLayout = TabletLayout.Auto,

    val keySound: Boolean = true,
    val soundVolume: Int = 35,
    val haptics: Boolean = true,
    val hapticStrength: Int = 35,

    val layout: KeyboardLayout = KeyboardLayout.QwertyEs,
    val inputLanguage: InputLanguage = InputLanguage.Spanish,
    val uiLanguage: UiLanguage = UiLanguage.System,
    val showSuggestions: Boolean = true,
    val suggestionCount: Int = 3,
    val autoCapitalize: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val autoCorrect: Boolean = false,
    val nextWordPrediction: Boolean = true,
    val swipeTyping: Boolean = true,

    val keepHistory: Boolean = true,
    val clipboardHistory: Boolean = true,
    val historyLimit: Int = 80,

    val learnWords: Boolean = true,
    val dictionaryLimit: Int = 500,
    val learnContext: Boolean = true,
    val incognito: Boolean = false,
    val checkUpdates: Boolean = true,

    val aiEnabled: Boolean = true,
    val aiEngine: AiEngineChoice = AiEngineChoice.Heuristic,
    val voiceEnabled: Boolean = true,
    val voiceEngine: VoiceEngineChoice = VoiceEngineChoice.System,

    // Online media stays off until the user opts in: searching leaves the device.
    val mediaOnlineEnabled: Boolean = false,
    val mediaSource: MediaSource = MediaSource.Openverse,
)
