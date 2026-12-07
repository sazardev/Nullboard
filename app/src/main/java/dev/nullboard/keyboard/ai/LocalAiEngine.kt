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
}
