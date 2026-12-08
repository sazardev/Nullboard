package dev.nullboard.keyboard.language

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KanaDictionaryTest {

    @Test
    fun `converts an exact reading and offers a longer word`() {
        assertEquals(listOf("日本", "日本語"), KanaDictionary.candidates("にほん", 2))
    }

    @Test
    fun `returns several kanji for ambiguous readings`() {
        assertEquals(listOf("雨", "飴"), KanaDictionary.candidates("あめ", 2))
    }

    @Test
    fun `unknown reading is empty`() {
        assertTrue(KanaDictionary.candidates("ぬぬぬ").isEmpty())
        assertTrue(KanaDictionary.candidates("").isEmpty())
    }

    @Test
    fun `respects the limit`() {
        assertEquals(1, KanaDictionary.candidates("にほん", 1).size)
    }
}
