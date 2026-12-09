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

    private val sortedVocabulary: List<String> =
        vocabulary.filter { it.isNotEmpty() }.sortedWith(String.CASE_INSENSITIVE_ORDER)

    /** Only built when autocorrection needs same-initial candidates. */
    private val vocabularyByInitial: Map<Char, List<String>> by lazy {
        vocabulary.filter { it.isNotEmpty() }.groupBy { it.first().lowercaseChar() }
    }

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
            yieldAll(vocabularyMatches(prefix))
        }
            .filter { it.isNotEmpty() }
            .filter { it.startsWith(prefix, ignoreCase = true) && !it.equals(prefix, ignoreCase = true) }
            .filter { seen.add(it.lowercase()) }
            .sortedBy { if (it.lowercase() in predicted) 0 else 1 }
        return (extras + matches).take(limit).toList()
    }

    override fun isKnownWord(word: String): Boolean {
        val index = lowerBound(word)
        val inVocabulary = index < sortedVocabulary.size &&
            sortedVocabulary[index].equals(word, ignoreCase = true)
        return inVocabulary ||
            learned().any { it.equals(word, ignoreCase = true) } ||
            historyWords().any { it.equals(word, ignoreCase = true) }
    }

    override fun correction(word: String, context: List<String>): String? {
        if (word.length < 3) return null
        val lower = word.lowercase()
        val folded = EditDistance.fold(lower)
        val wordAccents = lower.count { it.code > 127 }
        val predicted = nextWords(context).mapTo(HashSet()) { it.lowercase() }
        val seen = HashSet<String>()
        val matches = ArrayList<Pair<String, Int>>()

        for (candidate in sequence {
            yieldAll(learned())
            yieldAll(historyWords())
            yieldAll(vocabularyByInitial[lower.first()].orEmpty())
        }) {
            val candidateLower = candidate.lowercase()
            if (candidateLower == lower || !seen.add(candidateLower)) continue
            if (candidate.length !in (word.length - 1)..(word.length + 1)) continue

            val candidateFolded = EditDistance.fold(candidateLower)
            val distance = if (candidateFolded == folded) {
                // Accents may be added, never stripped from what the user typed.
                if (candidateLower.count { it.code > 127 } >= wordAccents) 0 else 2
            } else {
                EditDistance.damerauLevenshtein(folded, candidateFolded, max = 1)
            }
            if (distance <= 1) matches.add(candidate to distance)
        }
        if (matches.isEmpty()) return null

        // Prefer a candidate the context model expects; otherwise only act
        // when there is a single plausible word, so ambiguity changes nothing.
        val bestDistance = matches.minOf { it.second }
        val best = matches.filter { it.second == bestDistance }
        best.firstOrNull { it.first.lowercase() in predicted }?.let { return it.first }
        return best.distinctBy { it.first.lowercase() }.singleOrNull()?.first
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

    /** Words starting with [prefix], found with binary search on the sorted list. */
    private fun vocabularyMatches(prefix: String): Sequence<String> = sequence {
        var index = lowerBound(prefix)
        while (index < sortedVocabulary.size) {
            val word = sortedVocabulary[index]
            if (!word.startsWith(prefix, ignoreCase = true)) break
            yield(word)
            index++
        }
    }

    private fun lowerBound(target: String): Int {
        var low = 0
        var high = sortedVocabulary.size
        while (low < high) {
            val mid = (low + high) ushr 1
            if (sortedVocabulary[mid].compareTo(target, ignoreCase = true) < 0) {
                low = mid + 1
            } else {
                high = mid
            }
        }
        return low
    }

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
