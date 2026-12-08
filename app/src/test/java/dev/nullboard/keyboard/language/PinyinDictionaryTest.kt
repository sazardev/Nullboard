package dev.nullboard.keyboard.language

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinyinDictionaryTest {

    @Test
    fun `exact pinyin returns characters`() {
        assertEquals(listOf("你", "你好", "呢"), PinyinDictionary.candidates("ni", 3))
    }

    @Test
    fun `offers a full word alongside the character`() {
        assertTrue(PinyinDictionary.candidates("xie", 3).contains("谢谢"))
    }

    @Test
    fun `returns nothing for unknown pinyin`() {
        assertTrue(PinyinDictionary.candidates("zzz").isEmpty())
        assertTrue(PinyinDictionary.candidates("").isEmpty())
    }

    @Test
    fun `respects the limit`() {
        assertEquals(1, PinyinDictionary.candidates("shi", 1).size)
    }

    @Test
    fun `expanded dictionary resolves common characters`() {
        assertEquals(listOf("最"), PinyinDictionary.candidates("zui", 1))
    }

    @Test
    fun `full phrases are offered`() {
        assertEquals(listOf("生日快乐"), PinyinDictionary.candidates("shengrikuaile", 1))
    }
}
