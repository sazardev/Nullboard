package dev.nullboard.keyboard.data.history

enum class HistoryKind { Typed, Clipboard, Emoji }

data class HistoryEntry(
    val id: Long,
    val text: String,
    val kind: HistoryKind,
    val timestamp: Long,
    /** Pinned entries (saved clips/reminders) survive the limit and sort first. */
    val pinned: Boolean = false,
)

/** Ordering rules shared by the repository and its unit tests. */
object HistoryOrdering {

    const val MAX_PINNED = 50

    /**
     * Pinned entries first (newest pin first), then the rest newest-first,
     * capped at [limit] unpinned entries.
     */
    fun order(entries: List<HistoryEntry>, limit: Int): List<HistoryEntry> {
        val pinned = entries.filter { it.pinned }
            .sortedByDescending { it.timestamp }
            .take(MAX_PINNED)
        val rest = entries.filter { !it.pinned }
            .sortedByDescending { it.timestamp }
            .take(limit.coerceAtLeast(0))
        return pinned + rest
    }
}
