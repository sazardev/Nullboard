package dev.nullboard.keyboard.data.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NgramModelTest {

    @Test
    fun `learns unigrams and context`() {
        val entries = NgramModel.learn(emptyList(), listOf("por"), "favor", 100)

        assertEquals(listOf("favor"), NgramModel.next(entries, listOf("por"), 3))
        assertEquals(listOf("favor" to 1), NgramModel.topWords(entries, 3))
    }

    @Test
    fun `prefers the longest context`() {
        var entries = emptyList<NgramEntry>()
        entries = NgramModel.learn(entries, listOf("de"), "la", 100)
        entries = NgramModel.learn(entries, listOf("de", "la"), "vida", 100)
        entries = NgramModel.learn(entries, listOf("de", "la"), "casa", 100)
        entries = NgramModel.learn(entries, listOf("de", "la"), "casa", 100)

        assertEquals(listOf("casa", "vida"), NgramModel.next(entries, listOf("x", "de", "la"), 2))
    }

    @Test
    fun `falls back to the shorter context`() {
        val entries = NgramModel.learn(emptyList(), listOf("hola"), "mundo", 100)

        assertEquals(listOf("mundo"), NgramModel.next(entries, listOf("x", "hola"), 3))
    }

    @Test
    fun `respects the entry limit keeping the most frequent`() {
        var entries = emptyList<NgramEntry>()
        entries = NgramModel.learn(entries, emptyList(), "uno", 2)
        entries = NgramModel.learn(entries, emptyList(), "dos", 2)
        entries = NgramModel.learn(entries, emptyList(), "dos", 2)
        entries = NgramModel.learn(entries, emptyList(), "tres", 2)

        assertTrue(entries.any { it.tokens == listOf("dos") })
        assertTrue(entries.none { it.tokens == listOf("uno") })
    }

    @Test
    fun `ignores blank words and empty models`() {
        assertEquals(emptyList<NgramEntry>(), NgramModel.learn(emptyList(), emptyList(), "  ", 10))
        assertTrue(NgramModel.next(emptyList(), listOf("hola"), 3).isEmpty())
        assertTrue(NgramModel.topWords(emptyList(), 3).isEmpty())
    }
}
