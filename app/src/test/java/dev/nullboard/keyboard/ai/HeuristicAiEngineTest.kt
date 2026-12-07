package dev.nullboard.keyboard.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeuristicAiEngineTest {

    private val engine = HeuristicAiEngine(
        vocabulary = listOf("hola", "holanda", "hello", "mundo"),
        history = { listOf("hola mundo", "horno") },
    )

    @Test
    fun `suggests history words first, then vocabulary, without duplicates`() {
        val result = engine.suggestions("ho", limit = 5)

        assertEquals(listOf("hola", "horno", "holanda"), result)
    }

    @Test
    fun `matches prefixes case insensitively`() {
        val result = engine.suggestions("HoL", limit = 5)

        assertTrue(result.contains("hola"))
        assertTrue(result.contains("holanda"))
    }

    @Test
    fun `returns nothing without a current word`() {
        assertTrue(engine.suggestions("hola ", limit = 5).isEmpty())
        assertTrue(engine.suggestions("", limit = 5).isEmpty())
    }

    @Test
    fun `does not suggest the exact prefix back`() {
        assertFalse(engine.suggestions("mundo", limit = 5).contains("mundo"))
    }

    @Test
    fun `rewrites sentence case`() {
        assertEquals(
            "Hola mundo",
            engine.rewrite("hola mundo", RewriteAction.SentenceCase),
        )
    }

    @Test
    fun `rewrites title case`() {
        assertEquals(
            "Hola Mundo",
            engine.rewrite("hola mundo", RewriteAction.TitleCase),
        )
    }

    @Test
    fun `rewrites case actions`() {
        assertEquals("HOLA", engine.rewrite("hola", RewriteAction.UpperCase))
        assertEquals("hola", engine.rewrite("HOLA", RewriteAction.LowerCase))
    }

    @Test
    fun `trims and collapses whitespace`() {
        assertEquals(
            "hola mundo",
            engine.rewrite("  hola   mundo  ", RewriteAction.Trim),
        )
    }
}
