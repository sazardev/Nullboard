package dev.nullboard.keyboard.ai

/**
 * Tiny string metric used by the local autocorrection. Damerau-Levenshtein
 * (optimal string alignment) counts insertions, deletions, substitutions and
 * adjacent transpositions, so "hla" → "hola" and "hoal" → "hola" both cost 1.
 */
object EditDistance {

    private val combiningMarks = Regex("\\p{Mn}+")

    /** Lowercase text without diacritics, for tolerant comparisons. */
    fun fold(text: String): String =
        java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD)
            .replace(combiningMarks, "")

    /** Distance between [a] and [b], capped at `max + 1` for early exit. */
    fun damerauLevenshtein(a: String, b: String, max: Int = Int.MAX_VALUE): Int {
        if (a == b) return 0
        if (kotlin.math.abs(a.length - b.length) > max) return max + 1

        val inf = if (max == Int.MAX_VALUE) Int.MAX_VALUE else max + 1
        var prevPrev = IntArray(b.length + 1)
        var prev = IntArray(b.length + 1) { it }
        var current = IntArray(b.length + 1)

        for (i in 1..a.length) {
            current[0] = i
            var rowMin = current[0]
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var value = minOf(
                    prev[j] + 1,        // delete from a
                    current[j - 1] + 1, // insert into a
                    prev[j - 1] + cost, // substitute
                )
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    value = minOf(value, prevPrev[j - 2] + 1) // transpose
                }
                current[j] = value.coerceAtMost(inf)
                rowMin = minOf(rowMin, current[j])
            }
            if (rowMin > max) return max + 1
            val swap = prevPrev
            prevPrev = prev
            prev = current
            current = swap
        }
        return prev[b.length]
    }
}
