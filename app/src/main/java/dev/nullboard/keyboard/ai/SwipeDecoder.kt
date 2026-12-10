package dev.nullboard.keyboard.ai

/**
 * Lightweight gesture decoder: matches the keys visited by a swipe against a
 * candidate list. It is not a probabilistic model; it rewards words whose
 * letters appear in order along the path with few skipped keys, and requires
 * the first letter to match where the gesture started.
 */
object SwipeDecoder {

    fun decode(visited: List<Char>, candidates: List<String>, limit: Int = 1): List<String> {
        if (visited.size < 2 || limit <= 0) return emptyList()
        val first = visited.first().lowercaseChar()
        val seen = HashSet<String>()
        val scored = ArrayList<Pair<String, Int>>()

        for (raw in candidates) {
            // Cheap rejects first: lowercasing the whole vocabulary per swipe
            // dominated the decode time.
            if (raw.length < 2 || raw.first().lowercaseChar() != first) continue
            val word = raw.lowercase()
            if (!seen.add(word)) continue
            val score = score(word, visited) ?: continue
            scored.add(raw to score)
        }
        return scored
            .sortedWith(compareBy { it.second })
            .take(limit)
            .map { it.first }
    }

    /** Lower is better; null when the word cannot be traced along the path. */
    private fun score(word: String, visited: List<Char>): Int? {
        var searchFrom = 0
        var lastMatched = -1
        var skipped = 0

        word.forEachIndexed { index, letter ->
            val repeated = index > 0 && word[index - 1] == letter
            var found = -1
            var j = if (repeated) lastMatched else searchFrom
            while (j < visited.size) {
                if (visited[j].lowercaseChar() == letter) {
                    found = j
                    break
                }
                j++
            }
            if (found == -1) return null
            if (found > lastMatched) skipped += found - lastMatched - 1
            lastMatched = found
            searchFrom = found + 1
        }

        val trailing = visited.size - 1 - lastMatched
        return skipped + trailing * 3 + kotlin.math.abs(word.length - visited.size)
    }
}
