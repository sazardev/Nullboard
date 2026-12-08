package dev.nullboard.keyboard.language

/**
 * Shared prefix lookup for the script dictionaries (pinyin → hanzi, kana →
 * kanji). The exact prefix wins, then a longer entry that starts with it (a
 * full word), then the remaining characters of the exact match.
 */
internal object PrefixLookup {

    fun candidates(
        dictionary: Map<String, List<String>>,
        prefix: String,
        limit: Int,
    ): List<String> {
        val key = prefix.lowercase()
        if (key.isEmpty() || limit <= 0) return emptyList()

        val exact = dictionary[key].orEmpty()
        val extended = dictionary.entries
            .filter { it.key.length > key.length && it.key.startsWith(key) }
            .sortedBy { it.key.length }
            .flatMap { it.value }
            .filter { it.length > 1 }

        return buildList {
            exact.firstOrNull()?.let(::add)
            extended.firstOrNull()?.let(::add)
            addAll(exact.drop(1))
        }.distinct().take(limit)
    }
}
