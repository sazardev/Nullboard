package dev.nullboard.keyboard.language

/**
 * Composes Korean jamo into Hangul syllables following the standard IME rules:
 * choseong + jungseong + optional jongseong, with compound vowels/finals and
 * batchim migration to the next syllable ("한" + "아" → "하나").
 *
 * Pure and stateless: pass the whole jamo sequence typed so far and get the
 * text to show. That keeps backspace trivial (drop the last jamo and recompose).
 */
object HangulComposer {

    private const val CHOSEONG = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ"
    private const val JUNGSEONG = "ㅏㅐㅑㅒㅓㅔㅕㅖㅗㅘㅙㅚㅛㅜㅝㅞㅟㅠㅡㅢㅣ"
    private const val JONGSEONG = " ㄱㄲㄳㄴㄵㄶㄷㄹㄺㄻㄼㄽㄾㄿㅀㅁㅂㅄㅅㅆㅇㅈㅊㅋㅌㅍㅎ"

    private val finalConsonants: Set<Char> = JONGSEONG.drop(1).toSet()

    private val compoundVowels: Map<String, Char> = mapOf(
        "ㅗㅏ" to 'ㅘ', "ㅗㅐ" to 'ㅙ', "ㅗㅣ" to 'ㅚ',
        "ㅜㅓ" to 'ㅝ', "ㅜㅔ" to 'ㅞ', "ㅜㅣ" to 'ㅟ',
        "ㅡㅣ" to 'ㅢ',
    )

    private val compoundFinals: Map<String, Char> = mapOf(
        "ㄱㅅ" to 'ㄳ', "ㄴㅈ" to 'ㄵ', "ㄴㅎ" to 'ㄶ', "ㄹㄱ" to 'ㄺ',
        "ㄹㅁ" to 'ㄻ', "ㄹㅂ" to 'ㄼ', "ㄹㅅ" to 'ㄽ', "ㄹㅌ" to 'ㄾ',
        "ㄹㅍ" to 'ㄿ', "ㄹㅎ" to 'ㅀ', "ㅂㅅ" to 'ㅄ',
    )

    fun isJamo(char: Char): Boolean =
        char in CHOSEONG || char in JUNGSEONG || char in JONGSEONG

    fun compose(jamos: List<Char>): String {
        val out = StringBuilder()
        var cho: Char? = null
        var jung: Char? = null
        var jong: Char? = null

        fun flush() {
            val choValue = cho
            val jungValue = jung
            val jongValue = jong
            if (choValue != null && jungValue != null) {
                val choIndex = CHOSEONG.indexOf(choValue)
                val jungIndex = JUNGSEONG.indexOf(jungValue)
                val jongIndex = if (jongValue == null) 0 else JONGSEONG.indexOf(jongValue)
                if (choIndex >= 0 && jungIndex >= 0 && jongIndex >= 0) {
                    out.append((0xAC00 + (choIndex * 21 + jungIndex) * 28 + jongIndex).toChar())
                } else {
                    out.append(choValue)
                    out.append(jungValue)
                    if (jongValue != null) out.append(jongValue)
                }
            } else {
                if (choValue != null) out.append(choValue)
                if (jungValue != null) out.append(jungValue)
                if (jongValue != null) out.append(jongValue)
            }
            cho = null
            jung = null
            jong = null
        }

        for (jamo in jamos) {
            if (jamo in JUNGSEONG) {
                when {
                    cho == null && jung == null -> jung = jamo
                    cho != null && jung == null -> jung = jamo
                    jong != null -> {
                        // The batchim becomes the initial of the next syllable.
                        val moved = jong
                        jong = null
                        flush()
                        cho = moved
                        jung = jamo
                    }
                    jung != null -> {
                        val combined = compoundVowels["$jung$jamo"]
                        if (combined != null) {
                            jung = combined
                        } else {
                            flush()
                            jung = jamo
                        }
                    }
                    else -> {
                        flush()
                        jung = jamo
                    }
                }
            } else {
                when {
                    cho == null && jung == null && jong == null -> {
                        if (jamo in CHOSEONG) cho = jamo else out.append(jamo)
                    }
                    jung == null && jong == null -> {
                        flush()
                        if (jamo in CHOSEONG) cho = jamo else out.append(jamo)
                    }
                    jong == null -> {
                        if (jamo in finalConsonants) {
                            jong = jamo
                        } else {
                            flush()
                            if (jamo in CHOSEONG) cho = jamo else out.append(jamo)
                        }
                    }
                    else -> {
                        val combined = compoundFinals["$jong$jamo"]
                        if (combined != null) {
                            jong = combined
                        } else {
                            flush()
                            if (jamo in CHOSEONG) cho = jamo else out.append(jamo)
                        }
                    }
                }
            }
        }
        flush()
        return out.toString()
    }
}
