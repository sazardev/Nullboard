package dev.nullboard.keyboard.ai

import org.junit.Assert.assertEquals
import org.junit.Test

class EditDistanceTest {

    @Test
    fun `identical strings are zero`() {
        assertEquals(0, EditDistance.damerauLevenshtein("hola", "hola"))
    }

    @Test
    fun `counts insertion deletion and substitution`() {
        assertEquals(1, EditDistance.damerauLevenshtein("hla", "hola"))
        assertEquals(1, EditDistance.damerauLevenshtein("holaa", "hola"))
        assertEquals(1, EditDistance.damerauLevenshtein("hola", "mola"))
    }

    @Test
    fun `counts an adjacent transposition as one`() {
        assertEquals(1, EditDistance.damerauLevenshtein("hoal", "hola"))
    }

    @Test
    fun `caps the result at max plus one`() {
        assertEquals(2, EditDistance.damerauLevenshtein("abc", "xyz", max = 1))
    }

    @Test
    fun `folds diacritics without touching the base letters`() {
        assertEquals("pinguino", EditDistance.fold("pingüino"))
        assertEquals("mas", EditDistance.fold("más"))
        assertEquals("nino", EditDistance.fold("niño"))
    }

    @Test
    fun `handles empty strings`() {
        assertEquals(3, EditDistance.damerauLevenshtein("", "abc"))
        assertEquals(3, EditDistance.damerauLevenshtein("abc", ""))
    }
}
