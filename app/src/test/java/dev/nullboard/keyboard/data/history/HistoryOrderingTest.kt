package dev.nullboard.keyboard.data.history

import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryOrderingTest {

    private fun entry(text: String, ts: Long, pinned: Boolean = false) =
        HistoryEntry(id = ts, text = text, kind = HistoryKind.Typed, timestamp = ts, pinned = pinned)

    @Test
    fun `pinned entries come first newest first`() {
        val entries = listOf(entry("a", 1), entry("old", 2, pinned = true), entry("b", 3), entry("new", 4, pinned = true))

        assertEquals(listOf("new", "old", "b", "a"), HistoryOrdering.order(entries, 10).map { it.text })
    }

    @Test
    fun `limit only caps unpinned entries`() {
        val entries = listOf(entry("pin", 1, pinned = true), entry("a", 2), entry("b", 3))

        assertEquals(listOf("pin", "b"), HistoryOrdering.order(entries, 1).map { it.text })
        assertEquals(listOf("pin"), HistoryOrdering.order(entries, 0).map { it.text })
    }

    @Test
    fun `caps pinned entries`() {
        val entries = (1..60).map { entry("p$it", it.toLong(), pinned = true) }

        assertEquals(HistoryOrdering.MAX_PINNED, HistoryOrdering.order(entries, 10).size)
    }
}
