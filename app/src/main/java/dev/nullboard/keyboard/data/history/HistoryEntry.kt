package dev.nullboard.keyboard.data.history

enum class HistoryKind { Typed, Clipboard, Emoji }

data class HistoryEntry(
    val id: Long,
    val text: String,
    val kind: HistoryKind,
    val timestamp: Long,
)
