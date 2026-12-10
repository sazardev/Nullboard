package dev.nullboard.keyboard.language

import org.junit.Assert.assertEquals
import org.junit.Test

class TranslationDictionaryTest {

    @Test
    fun `translates single words with case preserved`() {
        assertEquals("hello", TranslationDictionary.translate("hola", toEnglish = true))
        assertEquals("Hello", TranslationDictionary.translate("Hola", toEnglish = true))
        assertEquals("hola", TranslationDictionary.translate("hello", toEnglish = false))
    }

    @Test
    fun `phrases win over word by word`() {
        assertEquals(
            "Thank you very much for everything",
            TranslationDictionary.translate("Muchas gracias por todo", toEnglish = true),
        )
        assertEquals(
            "muchas gracias",
            TranslationDictionary.translate("thank you very much", toEnglish = false),
        )
        assertEquals(
            "good morning",
            TranslationDictionary.translate("buenos dias", toEnglish = true),
        )
    }

    @Test
    fun `folds accents for lookup`() {
        assertEquals("yes", TranslationDictionary.translate("sí", toEnglish = true))
        assertEquals("also", TranslationDictionary.translate("también", toEnglish = true))
        assertEquals("coffee", TranslationDictionary.translate("café", toEnglish = true))
    }

    @Test
    fun `unknown words and punctuation pass through`() {
        assertEquals(
            "hello zorro!",
            TranslationDictionary.translate("hola zorro!", toEnglish = true),
        )
        assertEquals("", TranslationDictionary.translate("", toEnglish = true))
    }
}
