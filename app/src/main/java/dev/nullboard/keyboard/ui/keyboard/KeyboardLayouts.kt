package dev.nullboard.keyboard.ui.keyboard

import dev.nullboard.keyboard.data.settings.InputLanguage
import dev.nullboard.keyboard.data.settings.KeyboardLayout

enum class KeyType {
    Character,
    Shift,
    Backspace,
    Enter,
    Space,
    Symbols,
    SymbolsMore,
    Letters,
    Emoji,
    Voice,
    Comma,
    Period,
    ArrowLeft,
    ArrowRight,
}

data class KeyDef(
    val type: KeyType = KeyType.Character,
    val output: String = "",
    val label: String = "",
    val variants: List<String> = emptyList(),
    val weight: Float = 1f,
    /** Alternative output while shift is active (Korean double jamo). */
    val shiftOutput: String? = null,
) {
    val displayLabel: String
        get() = label.ifEmpty { output }
}

enum class SymbolPage { Letters, Symbols1, Symbols2, Emoji, Media }

object Keys {
    val Shift = KeyDef(type = KeyType.Shift, label = "⇧")
    val Backspace = KeyDef(type = KeyType.Backspace, label = "⌫", weight = 1.2f)
    val Enter = KeyDef(type = KeyType.Enter, label = "↵", weight = 1.4f)
    val Space = KeyDef(type = KeyType.Space, label = "· · ·", weight = 4.5f)
    val Symbols = KeyDef(type = KeyType.Symbols, label = "?123", weight = 1.3f)
    val SymbolsMore = KeyDef(type = KeyType.SymbolsMore, label = "=<", weight = 1.2f)
    val Letters = KeyDef(type = KeyType.Letters, label = "ABC", weight = 1.3f)
    val Emoji = KeyDef(type = KeyType.Emoji, label = "☺")
    val Voice = KeyDef(type = KeyType.Voice, label = "🎤")
    val Comma = KeyDef(type = KeyType.Comma, output = ",", label = ",")
    val Period = KeyDef(type = KeyType.Period, output = ".", label = ".")
    val IdeographicComma = KeyDef(type = KeyType.Comma, output = "、", label = "、")
    val IdeographicPeriod = KeyDef(type = KeyType.Period, output = "。", label = "。")
    val ArrowLeft = KeyDef(type = KeyType.ArrowLeft, label = "←")
    val ArrowRight = KeyDef(type = KeyType.ArrowRight, label = "→")
}

object KeyboardLayouts {

    fun letters(
        layout: KeyboardLayout,
        language: InputLanguage = InputLanguage.Spanish,
    ): List<List<KeyDef>> {
        val rows = when (layout) {
            KeyboardLayout.Qwerty -> listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
            KeyboardLayout.QwertyEs -> listOf("qwertyuiop", "asdfghjklñ", "zxcvbnm")
            KeyboardLayout.Azerty -> listOf("azertyuiop", "qsdfghjklm", "wxcvbn")
            KeyboardLayout.Qwertz -> listOf("qwertzuiop", "asdfghjkl", "yxcvbnm")
            KeyboardLayout.Dvorak -> listOf("',.pyfgcrl", "aoeuidhtns", ";qjkxbmwvz")
        }
        val accents = accentsFor(language)
        return listOf(
            rows[0].map { it.toKey(accents) },
            rows[1].map { it.toKey(accents) },
            listOf(Keys.Shift) + rows[2].map { it.toKey(accents) } + Keys.Backspace,
            bottomRow(listOf(Keys.Symbols)),
        )
    }

    fun numberRow(): List<KeyDef> = "1234567890".map { KeyDef(output = it.toString()) }

    fun symbols(secondPage: Boolean): List<List<KeyDef>> = if (!secondPage) {
        listOf(
            "1234567890".map { it.toKey(noAccents) },
            "@#$%&-_+()/".map { it.toKey(noAccents) },
            listOf("*", "\"", "'", ":", ";", "!", "?").map { it.toKey(noAccents) } + Keys.Backspace,
            bottomRow(listOf(Keys.SymbolsMore)),
        )
    } else {
        listOf(
            "~`|•√π÷×¶".map { it.toKey(noAccents) },
            "∆£¢€¥^°={}".map { it.toKey(noAccents) },
            listOf("©", "®", "™", "✓").map { it.toKey(noAccents) } +
                listOf(Keys.ArrowLeft, Keys.ArrowRight, Keys.Backspace),
            bottomRow(listOf(Keys.Symbols)),
        )
    }

    /** Direct hiragana input. No kanji conversion: that needs a real IME engine. */
    fun kana(): List<List<KeyDef>> {
        val rows = listOf(
            "あかさたなはまやらわ",
            "いきしちにひみりゐ",
            "うくすつぬふむゆる",
            "えけせてねへめれ",
            "おこそとのほもよろをんー",
        )
        return rows.map { row -> row.map { kanaKey(it) } } +
            listOf(
                bottomRow(
                    listOf(Keys.Symbols),
                    Keys.IdeographicComma,
                    Keys.IdeographicPeriod,
                ),
            )
    }

    /** Dubeolsik jamo layout; HangulComposer turns it into syllables. */
    fun hangul(): List<List<KeyDef>> = listOf(
        "ㅂㅈㄷㄱㅅㅛㅕㅑㅐㅔ".map { it.hangulKey() },
        "ㅁㄴㅇㄹㅎㅗㅓㅏㅣ".map { it.hangulKey() },
        listOf(Keys.Shift) + "ㅋㅌㅊㅍㅠㅜㅡ".map { it.hangulKey() } + Keys.Backspace,
        bottomRow(listOf(Keys.Symbols)),
    )

    private fun bottomRow(
        leading: List<KeyDef>,
        comma: KeyDef = Keys.Comma,
        period: KeyDef = Keys.Period,
    ): List<KeyDef> =
        leading + listOf(Keys.Emoji, Keys.Voice, Keys.Space, comma, period, Keys.Enter)

    private val noAccents: Map<Char, List<String>> = emptyMap()

    private fun Char.toKey(accents: Map<Char, List<String>>): KeyDef = KeyDef(
        output = toString(),
        variants = accents[this].orEmpty(),
    )

    private fun String.toKey(accents: Map<Char, List<String>>): KeyDef = first().toKey(accents)

    private val kanaVariants: Map<Char, List<String>> = buildMap {
        listOf('か', 'き', 'く', 'け', 'こ').forEach { put(it, listOf(dakuten(it))) }
        listOf('さ', 'し', 'す', 'せ', 'そ').forEach { put(it, listOf(dakuten(it))) }
        listOf('た', 'ち', 'つ', 'て', 'と').forEach { put(it, listOf(dakuten(it))) }
        listOf('は', 'ひ', 'ふ', 'へ', 'ほ').forEach {
            put(it, listOf(dakuten(it), handakuten(it)))
        }
        put('あ', listOf("ぁ"))
        put('い', listOf("ぃ"))
        put('う', listOf("ぅ"))
        put('え', listOf("ぇ"))
        put('お', listOf("ぉ"))
        put('や', listOf("ゃ"))
        put('ゆ', listOf("ゅ"))
        put('よ', listOf("ょ"))
        put('つ', listOf("っ", "づ"))
        put('わ', listOf("ゎ"))
    }

    private fun kanaKey(char: Char): KeyDef = KeyDef(
        output = char.toString(),
        variants = kanaVariants[char].orEmpty(),
    )

    private fun dakuten(char: Char): String = when (char) {
        'か' -> "が"
        'き' -> "ぎ"
        'く' -> "ぐ"
        'け' -> "げ"
        'こ' -> "ご"
        'さ' -> "ざ"
        'し' -> "じ"
        'す' -> "ず"
        'せ' -> "ぜ"
        'そ' -> "ぞ"
        'た' -> "だ"
        'ち' -> "ぢ"
        'つ' -> "づ"
        'て' -> "で"
        'と' -> "ど"
        'は' -> "ば"
        'ひ' -> "び"
        'ふ' -> "ぶ"
        'へ' -> "べ"
        'ほ' -> "ぼ"
        else -> char.toString()
    }

    private fun handakuten(char: Char): String = when (char) {
        'は' -> "ぱ"
        'ひ' -> "ぴ"
        'ふ' -> "ぷ"
        'へ' -> "ぺ"
        'ほ' -> "ぽ"
        else -> char.toString()
    }

    private val hangulShift: Map<Char, String> = mapOf(
        'ㅂ' to "ㅃ", 'ㅈ' to "ㅉ", 'ㄷ' to "ㄸ", 'ㄱ' to "ㄲ", 'ㅅ' to "ㅆ",
        'ㅐ' to "ㅒ", 'ㅔ' to "ㅖ",
    )

    private fun Char.hangulKey(): KeyDef = KeyDef(
        output = toString(),
        shiftOutput = hangulShift[this],
    )

    private fun accentsFor(language: InputLanguage): Map<Char, List<String>> =
        when (language) {
            InputLanguage.Spanish -> mapOf(
                'a' to listOf("á", "à", "ä"),
                'e' to listOf("é", "è", "ë"),
                'i' to listOf("í", "ì", "ï"),
                'o' to listOf("ó", "ò", "ö"),
                'u' to listOf("ú", "ü", "ù"),
                'n' to listOf("ñ"),
                'c' to listOf("ç"),
            )

            InputLanguage.English -> emptyMap()

            InputLanguage.French -> mapOf(
                'a' to listOf("à", "â"),
                'e' to listOf("é", "è", "ê", "ë"),
                'i' to listOf("î", "ï"),
                'o' to listOf("ô", "œ"),
                'u' to listOf("ù", "û", "ü"),
                'c' to listOf("ç"),
                'y' to listOf("ÿ"),
            )

            InputLanguage.Italian -> mapOf(
                'a' to listOf("à"),
                'e' to listOf("è", "é"),
                'i' to listOf("ì"),
                'o' to listOf("ò"),
                'u' to listOf("ù"),
            )

            InputLanguage.Japanese, InputLanguage.Chinese, InputLanguage.Korean -> emptyMap()
        }
}
