package dev.nullboard.keyboard.ai

enum class RewriteAction(val label: String) {
    SentenceCase("Capitalizar frase"),
    UpperCase("MAYÚSCULAS"),
    LowerCase("minúsculas"),
    TitleCase("Cada Palabra"),
    Trim("Limpiar espacios"),
}

/**
 * Contract for every on-device intelligence engine. Implementations must never
 * perform network calls: Nullboard ships without the INTERNET permission.
 */
interface LocalAiEngine {
    val id: String
    val displayName: String
    val isAvailable: Boolean

    fun suggestions(textBeforeCursor: String, limit: Int = 3): List<String>

    fun rewrite(text: String, action: RewriteAction): String

    /** True when [word] already exists in this engine's dictionaries. */
    fun isKnownWord(word: String): Boolean = false

    /** Best single-edit correction for [word], using [context] when available. */
    fun correction(word: String, context: List<String> = emptyList()): String? = null

    /** Words this engine can match against a swipe path, best first. */
    fun swipeCandidates(): List<String> = emptyList()
}
