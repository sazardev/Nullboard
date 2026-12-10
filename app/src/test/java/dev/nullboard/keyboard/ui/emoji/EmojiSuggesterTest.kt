package dev.nullboard.keyboard.ui.emoji

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmojiSuggesterTest {

    @Test
    fun `suggests an emoji for the last typed keyword`() {
        assertEquals("🙏", EmojiSuggester.suggest("muchas gracias ").first())
        assertEquals("🎂", EmojiSuggester.suggest("feliz cumpleaños ").first())
    }

    @Test
    fun `matches keywords without accents or capitals`() {
        assertTrue(EmojiSuggester.suggest("quiero un CAFÉ").contains("☕"))
        assertTrue(EmojiSuggester.forWord("Música").contains("🎵"))
    }

    @Test
    fun `prefers the most recent word`() {
        val result = EmojiSuggester.suggest("me encanta la pizza")

        assertEquals("🍕", result.first())
    }

    @Test
    fun `returns nothing for unrelated text or empty input`() {
        assertTrue(EmojiSuggester.suggest("el zorro marron").isEmpty())
        assertTrue(EmojiSuggester.suggest("").isEmpty())
        assertTrue(EmojiSuggester.suggest("gracias", limit = 0).isEmpty())
    }

    @Test
    fun `respects the limit and has no duplicates`() {
        val result = EmojiSuggester.suggest("gracias amor gracias", limit = 2)

        assertEquals(2, result.size)
        assertEquals(result.size, result.distinct().size)
    }
}
