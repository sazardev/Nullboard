package dev.nullboard.keyboard.ai

import dev.nullboard.keyboard.data.learning.NgramModel

/**
 * A tiny, fully offline suggestion engine: prefix matching over learned words,
 * the user's history and a built-in bilingual vocabulary, plus next-word
 * prediction from bigrams and single-edit autocorrection.
 *
 * The vocabulary is indexed by first letter on construction so each keystroke
 * only scans a small bucket instead of the whole word list.
 */
class HeuristicAiEngine(
    private val vocabulary: List<String>,
    private val history: () -> List<String>,
    private val learned: () -> List<String> = { emptyList() },
    private val extraCandidates: (String) -> List<String> = { emptyList() },
    private val nextWords: (List<String>) -> List<String> = { emptyList() },
) : LocalAiEngine {

    override val id: String = "heuristic"
    override val displayName: String = "Heurístico offline"
    override val isAvailable: Boolean = true

    private val vocabularyByInitial: Map<Char, List<String>> =
        vocabulary.filter { it.isNotEmpty() }.groupBy { it.first().lowercaseChar() }

    private val vocabularyLower: Set<String> =
        vocabulary.filter { it.isNotEmpty() }.mapTo(HashSet()) { it.lowercase() }

    override fun suggestions(textBeforeCursor: String, limit: Int): List<String> {
        val prefix = currentWord(textBeforeCursor)
        if (prefix.isEmpty()) return nextWordPredictions(textBeforeCursor, limit)

        val seen = HashSet<String>()
        // Script candidates (pinyin → hanzi) bypass prefix matching: they are
        // already the translation of the Latin prefix.
        val extras = extraCandidates(prefix).filter { seen.add(it.lowercase()) }
        // The n-gram model predicts the next word from context; if it also
        // matches what is being typed, it should rank first.
        val predicted = nextWords(previousWords(textBeforeCursor))
            .mapTo(HashSet()) { it.lowercase() }
        val matches = sequence {
            yieldAll(learned())
            yieldAll(historyWords())
            yieldAll(vocabularyByInitial[prefix.first().lowercaseChar()].orEmpty())
        }
            .filter { it.isNotEmpty() }
            .filter { it.startsWith(prefix, ignoreCase = true) && !it.equals(prefix, ignoreCase = true) }
            .filter { seen.add(it.lowercase()) }
            .sortedBy { if (it.lowercase() in predicted) 0 else 1 }
        return (extras + matches).take(limit).toList()
    }

    override fun isKnownWord(word: String): Boolean {
        val lower = word.lowercase()
        return lower in vocabularyLower ||
            learned().any { it.equals(word, ignoreCase = true) } ||
            historyWords().any { it.equals(word, ignoreCase = true) }
    }

    override fun correction(word: String, context: List<String>): String? {
        if (word.length < 3) return null
        val lower = word.lowercase()
        val predicted = nextWords(context).mapTo(HashSet()) { it.lowercase() }
        val seen = HashSet<String>()
        val candidates = sequence {
            yieldAll(learned())
            yieldAll(historyWords())
            yieldAll(vocabularyByInitial[lower.first()].orEmpty())
        }
            .filter { candidate ->
                candidate.length in (word.length - 1)..(word.length + 1) &&
                    !candidate.equals(word, ignoreCase = true) &&
                    seen.add(candidate.lowercase())
            }

        var best: String? = null
        var bestScore = Int.MAX_VALUE
        for (candidate in candidates) {
            if (EditDistance.damerauLevenshtein(lower, candidate.lowercase(), max = 1) != 1) {
                continue
            }
            val score = if (candidate.lowercase() in predicted) 0 else 1
            if (score < bestScore) {
                best = candidate
                bestScore = score
            }
            if (bestScore == 0) break
        }
        return best
    }

    override fun swipeCandidates(): List<String> =
        learned() + historyWords() + vocabulary.filter { it.isNotEmpty() }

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

    /**
     * At a word boundary, proposes what could come next: first the pairs the
     * user already wrote, then the built-in bilingual bigrams.
     */
    private fun nextWordPredictions(text: String, limit: Int): List<String> {
        if (text.isEmpty() || !text.last().isWhitespace()) return emptyList()
        val context = previousWords(text)
        val previous = context.lastOrNull() ?: return emptyList()

        val seen = HashSet<String>()
        return sequence {
            yieldAll(nextWords(context))
            yieldAll(historyNextWords(previous))
            yieldAll(CommonBigrams.after(previous))
        }
            .filter { it.isNotBlank() }
            .filter { seen.add(it.lowercase()) }
            .take(limit)
            .toList()
    }

    private fun previousWords(text: String): List<String> {
        val trimmed = text.trimEnd()
        val words = Regex("[\\p{L}']+")
            .findAll(trimmed)
            .map { it.value }
            .toList()
        // While a word is being typed, the last token is the prefix itself.
        val context = if (trimmed.isNotEmpty() && !text.last().isWhitespace()) {
            words.dropLast(1)
        } else {
            words
        }
        return context.takeLast(NgramModel.MAX_CONTEXT)
    }

    private fun historyNextWords(previous: String): List<String> {
        val counts = HashMap<String, Int>()
        history().forEach { phrase ->
            val words = phrase.lowercase()
                .split(Regex("[^\\p{L}']+"))
                .filter { it.isNotBlank() }
            words.zipWithNext().forEach { (first, second) ->
                if (first == previous) counts[second] = (counts[second] ?: 0) + 1
            }
        }
        return counts.entries
            .sortedByDescending { it.value }
            .map { it.key }
    }
}
