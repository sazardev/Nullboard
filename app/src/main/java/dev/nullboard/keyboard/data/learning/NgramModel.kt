package dev.nullboard.keyboard.data.learning

/** A token sequence (1–3 words) and how many times it was seen. */
data class NgramEntry(val tokens: List<String>, val count: Int)

/**
 * Tiny statistical language model: learns unigrams, bigrams and trigrams from
 * what the user writes and predicts the next word from the longest context it
 * knows. Pure and deterministic so it can be unit tested without Android.
 */
object NgramModel {

    const val MAX_CONTEXT = 2

    /** Records [word] after [context], bumping the unigram and every suffix context. */
    fun learn(
        entries: List<NgramEntry>,
        context: List<String>,
        word: String,
        limit: Int,
    ): List<NgramEntry> {
        val clean = word.trim().lowercase()
        if (clean.isEmpty() || limit <= 0) return entries

        val suffix = context
            .takeLast(MAX_CONTEXT)
            .map { it.lowercase() }
            .filter { it.isNotBlank() }

        val sequences = buildList {
            add(listOf(clean))
            for (size in 1..suffix.size) add(suffix.takeLast(size) + clean)
        }

        // Single pass over the entries, then one sort: learning a word used to
        // re-sort the whole model once per bumped sequence.
        val counts = LinkedHashMap<List<String>, Int>(entries.size + sequences.size)
        entries.forEach { counts[it.tokens] = it.count }
        sequences.forEach { tokens -> counts[tokens] = (counts[tokens] ?: 0) + 1 }

        return counts.entries
            .map { (tokens, count) -> NgramEntry(tokens, count) }
            .sortedWith(compareByDescending<NgramEntry> { it.count }.thenBy { it.tokens.joinToString(" ") })
            .take(limit)
    }

    /** Best continuations for [context], preferring trigram → bigram. */
    fun next(entries: List<NgramEntry>, context: List<String>, limit: Int): List<String> {
        if (limit <= 0) return emptyList()
        val clean = context.takeLast(MAX_CONTEXT).map { it.lowercase() }
        if (clean.isEmpty()) return emptyList()

        // One pass grouping continuations by their context; entries arrive
        // sorted by count but we still rank explicitly to keep this pure.
        val byContext = HashMap<List<String>, MutableList<Pair<String, Int>>>()
        for (entry in entries) {
            if (entry.tokens.size < 2) continue
            val entryContext = entry.tokens.dropLast(1)
            if (entryContext.size > clean.size) continue
            if (clean.takeLast(entryContext.size) != entryContext) continue
            byContext.getOrPut(entryContext) { ArrayList() }
                .add(entry.tokens.last() to entry.count)
        }
        for (size in clean.size downTo 1) {
            val matches = byContext[clean.takeLast(size)]
                ?.sortedByDescending { it.second }
                ?.map { it.first }
            if (!matches.isNullOrEmpty()) return matches.distinct().take(limit)
        }
        return emptyList()
    }

    fun topWords(entries: List<NgramEntry>, limit: Int): List<Pair<String, Int>> =
        entries
            .filter { it.tokens.size == 1 }
            .sortedByDescending { it.count }
            .take(limit)
            .map { it.tokens.first() to it.count }

    /** Context → ranked continuations, for O(1) lookups in the repository. */
    fun index(entries: List<NgramEntry>): Map<List<String>, List<String>> {
        val grouped = LinkedHashMap<List<String>, MutableList<Pair<String, Int>>>()
        for (entry in entries) {
            if (entry.tokens.size < 2) continue
            grouped.getOrPut(entry.tokens.dropLast(1)) { ArrayList() }
                .add(entry.tokens.last() to entry.count)
        }
        return grouped.mapValues { (_, continuations) ->
            continuations.sortedByDescending { it.second }.map { it.first }.distinct()
        }
    }
}
