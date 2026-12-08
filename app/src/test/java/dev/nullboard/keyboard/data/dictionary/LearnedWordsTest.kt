package dev.nullboard.keyboard.data.dictionary

import org.junit.Assert.assertEquals
import org.junit.Test

class LearnedWordsTest {

    @Test
    fun `counts repeated words case-insensitively`() {
        var entries = LearnedWords.learn(emptyList(), "Hola", 10)
        entries = LearnedWords.learn(entries, "hola", 10)
        entries = LearnedWords.learn(entries, "mundo", 10)

        assertEquals(
            listOf(LearnedWord("hola", 2), LearnedWord("mundo", 1)),
            entries,
        )
    }

    @Test
    fun `ignores short, blank and symbol-only input`() {
        assertEquals(emptyList<LearnedWord>(), LearnedWords.learn(emptyList(), "a", 10))
        assertEquals(emptyList<LearnedWord>(), LearnedWords.learn(emptyList(), "123", 10))
        assertEquals(emptyList<LearnedWord>(), LearnedWords.learn(emptyList(), "  ", 10))
    }

    @Test
    fun `keeps only the most frequent words up to the limit`() {
        var entries = emptyList<LearnedWord>()
        entries = LearnedWords.learn(entries, "uno", 2)
        entries = LearnedWords.learn(entries, "dos", 2)
        entries = LearnedWords.learn(entries, "dos", 2)
        entries = LearnedWords.learn(entries, "tres", 2)

        assertEquals(listOf("dos", "tres"), entries.map { it.word })
    }

    @Test
    fun `accepts accents and apostrophes`() {
        val entries = LearnedWords.learn(emptyList(), "pingüino", 10)

        assertEquals("pingüino", entries.single().word)
    }

    @Test
    fun `trim respects a lower limit`() {
        val entries = listOf(LearnedWord("uno", 3), LearnedWord("dos", 2), LearnedWord("tres", 1))

        assertEquals(listOf("uno", "dos"), LearnedWords.trim(entries, 2).map { it.word })
        assertEquals(emptyList<LearnedWord>(), LearnedWords.trim(entries, 0))
    }
}
