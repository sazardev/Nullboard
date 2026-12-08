package dev.nullboard.keyboard.data.dictionary

/** A word the keyboard learned from the user, with how many times it was seen. */
data class LearnedWord(val word: String, val count: Int)

/**
 * Pure ranking rules for the on-device user dictionary. Kept apart from
 * [UserDictionaryRepository] so it can be unit tested without Android.
 */
object LearnedWords {

    private val validWord = Regex("[\\p{L}][\\p{L}'-]*")

    /**
     * Records one occurrence of [raw], deduplicating case-insensitively and
     * keeping the most frequent [limit] words. Canonical form is lowercase.
     */
    fun learn(entries: List<LearnedWord>, raw: String, limit: Int): List<LearnedWord> {
        val clean = raw.trim()
        if (limit <= 0 || clean.length < 2 || !validWord.matches(clean)) return entries
        val key = clean.lowercase()
        val previous = entries.firstOrNull { it.word == key }?.count ?: 0
        return (listOf(LearnedWord(key, previous + 1)) + entries.filterNot { it.word == key })
            .sortedWith(compareByDescending<LearnedWord> { it.count }.thenBy { it.word })
            .take(limit)
    }

    fun trim(entries: List<LearnedWord>, limit: Int): List<LearnedWord> =
        if (limit <= 0) emptyList() else entries.take(limit)
}
