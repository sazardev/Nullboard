package dev.nullboard.keyboard.ai

import dev.nullboard.keyboard.data.learning.NgramModel

/**
 * A tiny, fully offline suggestion engine: prefix matching over learned words,
 * the user's history and a built-in bilingual vocabulary, plus next-word
 * prediction from bigrams and single-edit autocorrection.
 *
 * The vocabulary is indexed by first letter on construction so each keystroke
 * only scans a small bucket instead of the whole word list. History and the
 * learned dictionary are tokenized once and cached (keyed by the supplier
 * lists), and ranking stops as soon as enough suggestions were collected, so
 * a short prefix like "a" no longer walks thousands of vocabulary matches.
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

    /** Original list position of each word: earlier means more common/preferred. */
    private val rankByWord: Map<String, Int> by lazy {
        val ranks = HashMap<String, Int>(vocabulary.size)
        vocabulary.forEachIndexed { index, word ->
            if (word.isNotEmpty()) ranks.putIfAbsent(word.lowercase(), index)
        }
        ranks
    }

    /** Accent-folded vocabulary, sorted, for tolerant prefix matching ("telef" → "teléfono"). */
    private val foldedVocabulary: List<Pair<String, String>> by lazy {
        vocabulary.filter { it.isNotEmpty() }
            .map { EditDistance.fold(it.lowercase()) to it }
            .sortedBy { it.first }
    }

    private data class TokenizedHistory(
        val words: List<String>,
        val counts: Map<String, Int>,
        val nextByPrevious: Map<String, List<String>>,
    )

    private var cachedHistoryRaw: List<String>? = null
    private var cachedHistory: TokenizedHistory =
        TokenizedHistory(emptyList(), emptyMap(), emptyMap())
    private var cachedLearnedRaw: List<String>? = null
    private var cachedLearnedWords: List<String> = emptyList()
    private var cachedLearnedLower: Set<String> = emptySet()
    private var swipeLearnedRaw: List<String>? = null
    private var swipeHistoryRaw: List<String>? = null
    private var swipeCache: List<String>? = null

    override fun suggestions(textBeforeCursor: String, limit: Int): List<String> {
        if (limit <= 0) return emptyList()
        val prefix = currentWord(textBeforeCursor)
        if (prefix.isEmpty()) return nextWordPredictions(textBeforeCursor, limit)

        val result = ArrayList<String>(limit)
        val seen = HashSet<String>()
        fun add(word: String): Boolean {
            if (result.size >= limit || word.isEmpty()) return false
            if (word.equals(prefix, ignoreCase = true)) return false
            if (!seen.add(word.lowercase())) return false
            result.add(word)
            return true
        }

        // Script candidates (pinyin → hanzi) bypass prefix matching: they are
        // already the translation of the Latin prefix.
        extraCandidates(prefix).forEach { add(it) }
        if (result.size >= limit) return result

        val foldedPrefix = if (prefix.length >= 3) EditDistance.fold(prefix.lowercase()) else ""
        fun matches(word: String): Boolean =
            word.startsWith(prefix, ignoreCase = true) ||
                (foldedPrefix.isNotEmpty() &&
                    EditDistance.fold(word.lowercase()).startsWith(foldedPrefix))

        // The n-gram model predicts the next word from context; if it also
        // matches what is being typed, it should rank first.
        val predicted = nextWords(previousWords(textBeforeCursor))
        predicted.filter { matches(it) }.forEach { add(it) }
        if (result.size >= limit) return result

        learnedWords().forEach { word -> if (matches(word)) add(word) }
        if (result.size >= limit) return result

        val tokenized = tokenizedHistory()
        tokenized.words
            .distinctBy { it.lowercase() }
            .filter { matches(it) }
            .sortedByDescending { tokenized.counts[it.lowercase()] ?: 0 }
            .forEach { add(it) }
        if (result.size >= limit) return result

        vocabularyBucket(prefix)
            .sortedBy { rankByWord[it.lowercase()] ?: Int.MAX_VALUE }
            .forEach { add(it) }
        if (result.size >= limit) return result

        if (foldedPrefix.isNotEmpty()) {
            foldedBucket(foldedPrefix)
                .sortedBy { rankByWord[it.lowercase()] ?: Int.MAX_VALUE }
                .forEach { add(it) }
            if (result.size >= limit) return result
        }

        // Last resort for a mistyped prefix: one-edit neighbours.
        oneEditCandidates(prefix)
            .sortedWith(
                compareBy<Pair<String, Int>> { it.second }
                    .thenBy { rankByWord[it.first.lowercase()] ?: Int.MAX_VALUE },
            )
            .forEach { (word, _) -> add(word) }
        return result
    }

    override fun isKnownWord(word: String): Boolean {
        val index = lowerBound(word)
        val inVocabulary = index < sortedVocabulary.size &&
            sortedVocabulary[index].equals(word, ignoreCase = true)
        return inVocabulary ||
            word.lowercase() in learnedLower() ||
            tokenizedHistory().counts.containsKey(word.lowercase())
    }

    override fun correction(word: String, context: List<String>): String? {
        if (word.length < 3) return null
        val predicted = nextWords(context).mapTo(HashSet()) { it.lowercase() }
        val matches = oneEditCandidates(word)
        if (matches.isEmpty()) return null

        // Prefer a candidate the context model expects; otherwise only act
        // when there is a single plausible word, so ambiguity changes nothing.
        val bestDistance = matches.minOf { it.second }
        val best = matches.filter { it.second == bestDistance }
        best.firstOrNull { it.first.lowercase() in predicted }?.let { return it.first }
        return best.distinctBy { it.first.lowercase() }.singleOrNull()?.first
    }

    override fun swipeCandidates(): List<String> {
        val learnedList = learnedWords()
        val historyList = tokenizedHistory().words
        val cached = swipeCache
        if (cached != null &&
            swipeLearnedRaw == cachedLearnedRaw &&
            swipeHistoryRaw == cachedHistoryRaw
        ) {
            return cached
        }
        val result = learnedList + historyList + vocabulary.filter { it.isNotEmpty() }
        swipeLearnedRaw = cachedLearnedRaw
        swipeHistoryRaw = cachedHistoryRaw
        swipeCache = result
        return result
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

        RewriteAction.Trim -> text.trim().replace(WHITESPACE, " ")
    }

    /** One-edit candidates for [word] with their distance (0 = accent-only difference). */
    private fun oneEditCandidates(word: String): List<Pair<String, Int>> {
        val lower = word.lowercase()
        val folded = EditDistance.fold(lower)
        val wordAccents = lower.count { it.code > 127 }
        val seen = HashSet<String>()
        val matches = ArrayList<Pair<String, Int>>()

        for (candidate in sequence {
            yieldAll(learnedWords())
            yieldAll(tokenizedHistory().words)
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
        return matches
    }

    private fun currentWord(text: String): String =
        text.takeLastWhile { it.isLetter() || it == '\'' || it == '-' }

    /** Words starting with [prefix], found with binary search on the sorted list. */
    private fun vocabularyBucket(prefix: String): List<String> {
        val result = ArrayList<String>()
        var index = lowerBound(prefix)
        while (index < sortedVocabulary.size) {
            val word = sortedVocabulary[index]
            if (!word.startsWith(prefix, ignoreCase = true)) break
            result.add(word)
            index++
        }
        return result
    }

    /** Words whose accent-folded form starts with [foldedPrefix]. */
    private fun foldedBucket(foldedPrefix: String): List<String> {
        val result = ArrayList<String>()
        var index = foldedLowerBound(foldedPrefix)
        while (index < foldedVocabulary.size) {
            val (folded, word) = foldedVocabulary[index]
            if (!folded.startsWith(foldedPrefix)) break
            result.add(word)
            index++
        }
        return result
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

    private fun foldedLowerBound(target: String): Int {
        var low = 0
        var high = foldedVocabulary.size
        while (low < high) {
            val mid = (low + high) ushr 1
            if (foldedVocabulary[mid].first < target) {
                low = mid + 1
            } else {
                high = mid
            }
        }
        return low
    }

    private fun learnedWords(): List<String> {
        val raw = learned()
        if (raw != cachedLearnedRaw) {
            cachedLearnedRaw = raw
            cachedLearnedWords = raw.filter { it.isNotEmpty() }
            cachedLearnedLower = cachedLearnedWords.mapTo(HashSet()) { it.lowercase() }
        }
        return cachedLearnedWords
    }

    private fun learnedLower(): Set<String> {
        learnedWords()
        return cachedLearnedLower
    }

    private fun tokenizedHistory(): TokenizedHistory {
        val raw = history()
        if (raw == cachedHistoryRaw) return cachedHistory

        val words = ArrayList<String>()
        val counts = HashMap<String, Int>()
        val bigramCounts = HashMap<String, LinkedHashMap<String, Int>>()
        for (phrase in raw) {
            val tokens = phrase.split(WORD_SPLIT).filter { it.isNotBlank() }
            tokens.zipWithNext().forEach { (first, second) ->
                val next = bigramCounts.getOrPut(first.lowercase()) { LinkedHashMap() }
                val key = second.lowercase()
                next[key] = (next[key] ?: 0) + 1
            }
            tokens.forEach { token ->
                words.add(token)
                val key = token.lowercase()
                counts[key] = (counts[key] ?: 0) + 1
            }
        }
        val nextByPrevious = bigramCounts.mapValues { (_, next) ->
            next.entries.sortedByDescending { it.value }.map { it.key }
        }
        val tokenized = TokenizedHistory(words, counts, nextByPrevious)
        cachedHistoryRaw = raw
        cachedHistory = tokenized
        return tokenized
    }

    /**
     * At a word boundary, proposes what could come next: first the pairs the
     * user already wrote, then the built-in bilingual bigrams.
     */
    private fun nextWordPredictions(text: String, limit: Int): List<String> {
        if (text.isEmpty() || !text.last().isWhitespace()) return emptyList()
        val context = previousWords(text)
        val previous = context.lastOrNull() ?: return emptyList()

        val seen = HashSet<String>()
        return (nextWords(context) +
            tokenizedHistory().nextByPrevious[previous.lowercase()].orEmpty() +
            CommonBigrams.after(previous))
            .filter { it.isNotBlank() }
            .filter { seen.add(it.lowercase()) }
            .take(limit)
    }

    private fun previousWords(text: String): List<String> {
        val trimmed = text.trimEnd()
        val words = WORD.findAll(trimmed).map { it.value }.toList()
        // While a word is being typed, the last token is the prefix itself.
        val context = if (trimmed.isNotEmpty() && !text.last().isWhitespace()) {
            words.dropLast(1)
        } else {
            words
        }
        return context.takeLast(NgramModel.MAX_CONTEXT)
    }

    private companion object {
        val WORD = Regex("[\\p{L}']+")
        val WORD_SPLIT = Regex("[^\\p{L}']+")
        val WHITESPACE = Regex("\\s+")
    }
}
