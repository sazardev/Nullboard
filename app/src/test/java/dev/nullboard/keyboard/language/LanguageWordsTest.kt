package dev.nullboard.keyboard.language

import dev.nullboard.keyboard.data.settings.InputLanguage
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageWordsTest {

    @Test
    fun `every language has starter words`() {
        InputLanguage.entries.forEach { language ->
            assertTrue(
                "${language.name} no tiene vocabulario",
                LanguageWords.words(language).isNotEmpty(),
            )
        }
    }

    @Test
    fun `every word is unique within its language`() {
        InputLanguage.entries.forEach { language ->
            val words = LanguageWords.words(language)
            assertTrue(
                "${language.name} tiene duplicados",
                words.size == words.distinct().size,
            )
        }
    }
}
