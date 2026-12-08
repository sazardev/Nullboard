package dev.nullboard.keyboard.language

import org.junit.Assert.assertEquals
import org.junit.Test

class HangulComposerTest {

    @Test
    fun `composes a basic syllable`() {
        assertEquals("가", HangulComposer.compose("ㄱㅏ".toList()))
        assertEquals("간", HangulComposer.compose("ㄱㅏㄴ".toList()))
    }

    @Test
    fun `combines compound vowels and finals`() {
        assertEquals("과", HangulComposer.compose("ㄱㅗㅏ".toList()))
        assertEquals("값", HangulComposer.compose("ㄱㅏㅂㅅ".toList()))
    }

    @Test
    fun `migrates batchim to the next syllable`() {
        assertEquals("하나", HangulComposer.compose("ㅎㅏㄴㅏ".toList()))
        assertEquals("사랑", HangulComposer.compose("ㅅㅏㄹㅏㅇ".toList()))
    }

    @Test
    fun `composes several syllables`() {
        assertEquals("안녕", HangulComposer.compose("ㅇㅏㄴㄴㅕㅇ".toList()))
        assertEquals("한국", HangulComposer.compose("ㅎㅏㄴㄱㅜㄱ".toList()))
        assertEquals("있어", HangulComposer.compose("ㅇㅣㅆㅇㅓ".toList()))
    }

    @Test
    fun `keeps standalone jamo`() {
        assertEquals("ㄱ", HangulComposer.compose(listOf('ㄱ')))
        assertEquals("ㅏ", HangulComposer.compose(listOf('ㅏ')))
        assertEquals("", HangulComposer.compose(emptyList()))
    }
}
