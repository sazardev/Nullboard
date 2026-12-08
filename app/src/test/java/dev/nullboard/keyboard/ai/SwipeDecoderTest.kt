package dev.nullboard.keyboard.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SwipeDecoderTest {

    @Test
    fun `picks the word that follows the path exactly`() {
        val result = SwipeDecoder.decode(
            visited = "hola".toList(),
            candidates = listOf("hola", "hello", "mundo"),
        )

        assertEquals(listOf("hola"), result)
    }

    @Test
    fun `tolerates keys crossed between letters`() {
        // h → e → l → o drags over r, t, y, u, i, o on the way.
        val result = SwipeDecoder.decode(
            visited = listOf('h', 'e', 'r', 't', 'y', 'u', 'i', 'o', 'l', 'o'),
            candidates = listOf("hello", "hero", "hola"),
        )

        assertEquals(listOf("hello"), result)
    }

    @Test
    fun `requires the first letter where the swipe started`() {
        val result = SwipeDecoder.decode(
            visited = "mundo".toList(),
            candidates = listOf("hola", "mundo"),
        )

        assertEquals(listOf("mundo"), result)
    }

    @Test
    fun `matches doubled letters against a single visited key`() {
        val result = SwipeDecoder.decode(
            visited = listOf('h', 'e', 'l', 'o'),
            candidates = listOf("hello"),
        )

        assertEquals(listOf("hello"), result)
    }

    @Test
    fun `deduplicates candidates ignoring case`() {
        val result = SwipeDecoder.decode(
            visited = "hola".toList(),
            candidates = listOf("Hola", "hola", "HOLA"),
        )

        assertEquals(listOf("Hola"), result)
    }

    @Test
    fun `returns nothing for a two-point path or empty candidates`() {
        assertTrue(SwipeDecoder.decode(listOf('h'), listOf("hola")).isEmpty())
        assertTrue(SwipeDecoder.decode("hola".toList(), emptyList()).isEmpty())
    }

    @Test
    fun `respects the limit`() {
        val result = SwipeDecoder.decode(
            visited = "hola".toList(),
            candidates = listOf("hola", "holaa"),
            limit = 2,
        )

        assertEquals(2, result.size)
        assertEquals("hola", result.first())
    }
}
