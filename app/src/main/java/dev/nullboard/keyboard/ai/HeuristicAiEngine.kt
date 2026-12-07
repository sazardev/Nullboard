package dev.nullboard.keyboard.ai

/**
 * A tiny, fully offline suggestion engine: prefix matching over a built-in
 * bilingual vocabulary plus the words the user already typed. It is the
 * default engine and the fallback whenever a heavier model is unavailable.
 */
class HeuristicAiEngine(
    private val vocabulary: List<String>,
    private val history: () -> List<String>,
) : LocalAiEngine {

    override val id: String = "heuristic"
    override val displayName: String = "Heurístico offline"
    override val isAvailable: Boolean = true

    override fun suggestions(textBeforeCursor: String, limit: Int): List<String> {
        val prefix = currentWord(textBeforeCursor)
        if (prefix.isEmpty()) return emptyList()

        val seen = HashSet<String>()
        return sequence {
            yieldAll(historyWords())
            yieldAll(vocabulary)
        }
            .filter { it.startsWith(prefix, ignoreCase = true) && !it.equals(prefix, ignoreCase = true) }
            .filter { seen.add(it.lowercase()) }
            .take(limit)
            .toList()
    }

    override fun rewrite(text: String, action: RewriteAction): String = when (action) {
        RewriteAction.SentenceCase ->
            text.trim().replaceFirstChar { it.titlecase() }

        RewriteAction.UpperCase -> text.uppercase()

        RewriteAction.LowerCase -> text.lowercase()

        RewriteAction.TitleCase ->
            text.split(" ").joinToString(" ") { word ->
                word.replaceFirstChar { it.titlecase() }
            }

        RewriteAction.Trim -> text.trim().replace(Regex("\\s+"), " ")
    }

    private fun currentWord(text: String): String =
        text.takeLastWhile { it.isLetter() || it == '\'' || it == '-' }

    private fun historyWords(): List<String> =
        history()
            .flatMap { it.split(Regex("[^\\p{L}']+")) }
            .filter { it.isNotBlank() }
}
