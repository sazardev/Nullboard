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

        var result = entries
        for (tokens in sequences) {
            result = bump(result, tokens)
        }
        return result
            .sortedWith(compareByDescending<NgramEntry> { it.count }.thenBy { it.tokens.joinToString(" ") })
            .take(limit)
    }

    /** Best continuations for [context], preferring trigram → bigram. */
    fun next(entries: List<NgramEntry>, context: List<String>, limit: Int): List<String> {
        if (limit <= 0) return emptyList()
        val clean = context.takeLast(MAX_CONTEXT).map { it.lowercase() }
        for (size in clean.size downTo 1) {
            val suffix = clean.takeLast(size)
            val matches = entries
                .filter { it.tokens.size == size + 1 && it.tokens.dropLast(1) == suffix }
                .sortedByDescending { it.count }
                .map { it.tokens.last() }
            if (matches.isNotEmpty()) return matches.distinct().take(limit)
        }
        return emptyList()
    }

    fun topWords(entries: List<NgramEntry>, limit: Int): List<Pair<String, Int>> =
        entries
            .filter { it.tokens.size == 1 }
            .sortedByDescending { it.count }
            .take(limit)
            .map { it.tokens.first() to it.count }

    private fun bump(entries: List<NgramEntry>, tokens: List<String>): List<NgramEntry> {
        val index = entries.indexOfFirst { it.tokens == tokens }
        return if (index >= 0) {
            val entry = entries[index]
            entries.toMutableList().apply {
                this[index] = entry.copy(count = entry.count + 1)
            }
        } else {
            entries + NgramEntry(tokens, 1)
        }
    }
}
