package dev.nullboard.keyboard.handwriting

data class InkPoint(val x: Float, val y: Float)

data class InkStroke(val points: List<InkPoint>)

data class InkTemplate(val label: String, val strokes: List<InkStroke>)

/**
 * Offline template recognizer inspired by the $1 unistroke algorithm. A drawing
 * is normalized to a unit box, resampled to a fixed number of points and
 * compared against stored templates by average point distance.
 *
 * It recognizes what the user taught it, with no model and no network. A
 * future TFLite recognizer can implement the same contract and be swapped in
 * by the UI.
 */
object InkRecognizer {

    const val RESAMPLE_COUNT = 48

    /** Average normalized distance below which two drawings are a match. */
    const val MATCH_THRESHOLD = 0.28f

    fun recognize(
        templates: List<InkTemplate>,
        strokes: List<InkStroke>,
        limit: Int = 3,
    ): List<String> {
        if (limit <= 0) return emptyList()
        val drawing = feature(strokes) ?: return emptyList()

        val best = HashMap<String, Float>()
        for (template in templates) {
            val candidate = feature(template.strokes) ?: continue
            val score = distance(drawing, candidate)
            if (score <= MATCH_THRESHOLD && score < (best[template.label] ?: Float.MAX_VALUE)) {
                best[template.label] = score
            }
        }
        return best.entries
            .sortedBy { it.value }
            .map { it.key }
            .take(limit)
    }

    /** Concatenates and normalizes strokes into a fixed-length point sequence. */
    internal fun feature(strokes: List<InkStroke>): List<InkPoint>? {
        val points = strokes.flatMap { it.points }
        if (points.size < 2) return null
        val minX = points.minOf { it.x }
        val maxX = points.maxOf { it.x }
        val minY = points.minOf { it.y }
        val maxY = points.maxOf { it.y }
        val scale = maxOf(maxX - minX, maxY - minY)
        if (scale <= 0.0001f) return null
        val normalized = points.map {
            InkPoint((it.x - minX) / scale, (it.y - minY) / scale)
        }
        return resample(normalized, RESAMPLE_COUNT)
    }

    internal fun distance(a: List<InkPoint>, b: List<InkPoint>): Float {
        if (a.isEmpty() || a.size != b.size) return Float.MAX_VALUE
        var total = 0f
        for (i in a.indices) {
            val dx = a[i].x - b[i].x
            val dy = a[i].y - b[i].y
            total += kotlin.math.sqrt(dx * dx + dy * dy)
        }
        return total / a.size
    }

    internal fun resample(points: List<InkPoint>, count: Int): List<InkPoint> {
        if (points.isEmpty() || count <= 0) return emptyList()
        if (points.size == 1 || count == 1) return List(count) { points.first() }

        val total = points.zipWithNext().sumOf { (a, b) ->
            val dx = b.x - a.x
            val dy = b.y - a.y
            kotlin.math.sqrt(dx * dx + dy * dy).toDouble()
        }.toFloat()
        if (total <= 0f) return List(count) { points.first() }

        val step = total / (count - 1)
        val result = ArrayList<InkPoint>(count)
        result.add(points.first())
        var previous = points.first()
        var accumulated = 0f
        var index = 1

        while (index < points.size && result.size < count) {
            val current = points[index]
            val dx = current.x - previous.x
            val dy = current.y - previous.y
            val segment = kotlin.math.sqrt(dx * dx + dy * dy)
            if (accumulated + segment >= step && segment > 0f) {
                val ratio = (step - accumulated) / segment
                val next = InkPoint(
                    previous.x + dx * ratio,
                    previous.y + dy * ratio,
                )
                result.add(next)
                previous = next
                accumulated = 0f
            } else {
                accumulated += segment
                previous = current
                index++
            }
        }
        while (result.size < count) result.add(points.last())
        return result
    }
}
