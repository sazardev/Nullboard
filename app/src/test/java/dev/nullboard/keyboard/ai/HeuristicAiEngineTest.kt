package dev.nullboard.keyboard.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
    fun `returns nothing without context`() {
        assertTrue(engine.suggestions("", limit = 5).isEmpty())
        assertTrue(engine.suggestions("123 ", limit = 5).isEmpty())
    }

    @Test
    fun `predicts the next word from history`() {
        assertEquals("mundo", engine.suggestions("hola ", limit = 5).first())
    }

    @Test
    fun `prefers locally learned context over history`() {
        val learningEngine = HeuristicAiEngine(
            vocabulary = emptyList(),
            history = { listOf("hola mundo") },
            nextWords = { context ->
                if (context == listOf("hola")) listOf("amigo", "mundo") else emptyList()
            },
        )

        assertEquals(listOf("amigo", "mundo"), learningEngine.suggestions("hola ", limit = 2))
    }

    @Test
    fun `boosts the predicted word among prefix matches`() {
        val contextual = HeuristicAiEngine(
            vocabulary = listOf("cama", "calle", "casa"),
            history = { emptyList() },
            nextWords = { context ->
                if (context == listOf("mi")) listOf("casa") else emptyList()
            },
        )

        assertEquals("casa", contextual.suggestions("mi ca", limit = 3).first())
    }

    @Test
    fun `corrects a one-edit typo to a known word`() {
        assertEquals("hola", engine.correction("hla"))
        assertEquals("hola", engine.correction("hoal"))
        assertNull(engine.correction("xyz"))
    }

    @Test
    fun `uses context to choose between equal corrections`() {
        val contextual = HeuristicAiEngine(
            vocabulary = listOf("cosa", "casa"),
            history = { emptyList() },
            nextWords = { context ->
                if (context == listOf("mi")) listOf("casa") else emptyList()
            },
        )

        assertEquals("casa", contextual.correction("csa", listOf("mi")))
    }

    @Test
    fun `does not guess when two corrections are equally plausible`() {
        val ambiguous = HeuristicAiEngine(
            vocabulary = listOf("casa", "cosa"),
            history = { emptyList() },
        )

        assertNull(ambiguous.correction("csa"))
    }

    @Test
    fun `adds missing accents but never strips them`() {
        val accented = HeuristicAiEngine(vocabulary = listOf("más"), history = { emptyList() })
        val plain = HeuristicAiEngine(vocabulary = listOf("mas"), history = { emptyList() })

        assertEquals("más", accented.correction("mas"))
        assertNull(plain.correction("más"))
    }

    @Test
    fun `knows vocabulary, learned and history words`() {
        assertTrue(engine.isKnownWord("hola"))
        assertTrue(engine.isKnownWord("HOLA"))
        assertTrue(engine.isKnownWord("horno"))
        assertFalse(engine.isKnownWord("zzzz"))
    }

    @Test
    fun `does not suggest the exact prefix back`() {
        assertFalse(engine.suggestions("mundo", limit = 5).contains("mundo"))
    }

    @Test
    fun `suggests learned words before history and vocabulary`() {
        val learningEngine = HeuristicAiEngine(
            vocabulary = listOf("hola", "holanda"),
            history = { listOf("horno") },
            learned = { listOf("hospital", "hongo") },
        )

        assertEquals(
            listOf("hospital", "hongo", "horno", "hola", "holanda"),
            learningEngine.suggestions("ho", limit = 5),
        )
    }

    @Test
    fun `ignores empty vocabulary entries`() {
        val engine = HeuristicAiEngine(vocabulary = listOf("", "hola"), history = { emptyList() })

        assertEquals(listOf("hola"), engine.suggestions("ho", limit = 5))
    }

    @Test
    fun `finds prefix matches ranked by vocabulary order`() {
        val engine = HeuristicAiEngine(
            vocabulary = listOf("zorro", "casa", "camino", "cama", "ca"),
            history = { emptyList() },
        )

        // Earlier vocabulary entries are the more common words, so they win.
        assertEquals(listOf("casa", "camino", "cama"), engine.suggestions("ca", limit = 5))
    }

    @Test
    fun `ranks common vocabulary before alphabetical neighbours`() {
        val engine = HeuristicAiEngine(
            vocabulary = listOf("amor", "aardvark"),
            history = { emptyList() },
        )

        assertEquals("amor", engine.suggestions("a", limit = 2).first())
    }

    @Test
    fun `matches prefixes without accents against accented words`() {
        val engine = HeuristicAiEngine(
            vocabulary = listOf("teléfono", "televisión"),
            history = { emptyList() },
        )

        assertTrue(engine.suggestions("telef", limit = 5).contains("teléfono"))
    }

    @Test
    fun `suggests one-edit neighbours for a mistyped prefix`() {
        assertTrue(engine.suggestions("hla", limit = 5).contains("hola"))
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
