package dev.nullboard.keyboard.handwriting

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InkRecognizerTest {

    private fun stroke(vararg points: Pair<Float, Float>): InkStroke =
        InkStroke(points.map { InkPoint(it.first, it.second) })

    private val horizontal = InkTemplate(
        "一",
        listOf(stroke(0f to 0f, 1f to 0f, 2f to 0f)),
    )

    private val square = InkTemplate(
        "口",
        listOf(stroke(0f to 0f, 1f to 0f, 1f to 1f, 0f to 1f, 0f to 0f)),
    )

    @Test
    fun `resamples to a fixed number of points`() {
        val points = (0..10).map { InkPoint(it.toFloat(), 0f) }
        val result = InkRecognizer.resample(points, 48)

        assertEquals(48, result.size)
    }

    @Test
    fun `normalization ignores translation and scale`() {
        val drawing = listOf(stroke(10f to 10f, 20f to 10f, 30f to 10f))
        val feature = InkRecognizer.feature(drawing)!!

        assertTrue(feature.all { it.x in 0f..1f && it.y in 0f..1f })
        assertEquals(listOf("一"), InkRecognizer.recognize(listOf(horizontal), drawing))
    }

    @Test
    fun `recognizes a trained shape`() {
        val drawing = listOf(
            stroke(0.1f to 0.1f, 1.1f to 0.1f, 1.1f to 1.1f, 0.1f to 1.1f, 0.1f to 0.1f),
        )

        assertEquals(listOf("口"), InkRecognizer.recognize(listOf(square), drawing))
    }

    @Test
    fun `rejects a different shape`() {
        val vertical = listOf(stroke(0f to 0f, 0f to 1f, 0f to 2f))

        assertTrue(InkRecognizer.recognize(listOf(horizontal), vertical).isEmpty())
    }

    @Test
    fun `returns nothing without a drawing`() {
        assertTrue(InkRecognizer.recognize(listOf(horizontal), emptyList()).isEmpty())
        assertTrue(
            InkRecognizer.recognize(listOf(horizontal), listOf(stroke(0f to 0f))).isEmpty(),
        )
    }

    @Test
    fun `keeps the best score per label and respects the limit`() {
        val templates = listOf(horizontal, horizontal.copy(), square)
        val drawing = listOf(stroke(0f to 0f, 1f to 0f, 2f to 0f))

        assertEquals(listOf("一"), InkRecognizer.recognize(templates, drawing, limit = 1))
    }
}
