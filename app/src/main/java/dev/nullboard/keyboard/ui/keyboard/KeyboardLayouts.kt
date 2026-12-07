package dev.nullboard.keyboard.ui.keyboard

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
) {
    val displayLabel: String
        get() = label.ifEmpty { output }
}

enum class SymbolPage { Letters, Symbols1, Symbols2, Emoji }

object Keys {
    val Shift = KeyDef(type = KeyType.Shift, label = "⇧")
    val Backspace = KeyDef(type = KeyType.Backspace, label = "⌫", weight = 1.2f)
    val Enter = KeyDef(type = KeyType.Enter, label = "↵", weight = 1.4f)
    val Space = KeyDef(type = KeyType.Space, label = "· · ·", weight = 4f)
    val Symbols = KeyDef(type = KeyType.Symbols, label = "?123", weight = 1.3f)
    val SymbolsMore = KeyDef(type = KeyType.SymbolsMore, label = "=<", weight = 1.2f)
    val Letters = KeyDef(type = KeyType.Letters, label = "ABC", weight = 1.3f)
    val Emoji = KeyDef(type = KeyType.Emoji, label = "☺")
    val Voice = KeyDef(type = KeyType.Voice, label = "🎤")
    val Comma = KeyDef(type = KeyType.Comma, output = ",", label = ",")
    val Period = KeyDef(type = KeyType.Period, output = ".", label = ".")
    val ArrowLeft = KeyDef(type = KeyType.ArrowLeft, label = "←")
    val ArrowRight = KeyDef(type = KeyType.ArrowRight, label = "→")
}

object KeyboardLayouts {

    private val accents: Map<Char, List<String>> = mapOf(
        'a' to listOf("á", "à", "ä", "â", "ã"),
        'e' to listOf("é", "è", "ë", "ê"),
        'i' to listOf("í", "ì", "ï", "î"),
        'o' to listOf("ó", "ò", "ö", "ô", "õ"),
        'u' to listOf("ú", "ù", "ü", "û"),
        'n' to listOf("ñ"),
        'c' to listOf("ç"),
        'y' to listOf("ý", "ÿ"),
        's' to listOf("ß"),
    )

    fun letters(layout: KeyboardLayout): List<List<KeyDef>> {
        val rows = when (layout) {
            KeyboardLayout.Qwerty -> listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
            KeyboardLayout.QwertyEs -> listOf("qwertyuiop", "asdfghjklñ", "zxcvbnm")
            KeyboardLayout.Azerty -> listOf("azertyuiop", "qsdfghjklm", "wxcvbn")
            KeyboardLayout.Qwertz -> listOf("qwertzuiop", "asdfghjkl", "yxcvbnm")
            KeyboardLayout.Dvorak -> listOf("',.pyfgcrl", "aoeuidhtns", ";qjkxbmwvz")
        }
        return listOf(
            rows[0].map { it.toKey() },
            rows[1].map { it.toKey() },
            listOf(Keys.Shift) + rows[2].map { it.toKey() } + Keys.Backspace,
            bottomRow(listOf(Keys.Symbols)),
        )
    }

    fun numberRow(): List<KeyDef> = "1234567890".map { it.toKey() }

    fun symbols(secondPage: Boolean): List<List<KeyDef>> = if (!secondPage) {
        listOf(
            "1234567890".map { it.toKey() },
            "@#$%&-_+()/".map { it.toKey() },
            listOf("*", "\"", "'", ":", ";", "!", "?").map { it.toKey() } + Keys.Backspace,
            bottomRow(listOf(Keys.SymbolsMore)),
        )
    } else {
        listOf(
            "~`|•√π÷×¶".map { it.toKey() },
            "∆£¢€¥^°={}".map { it.toKey() },
            listOf("©", "®", "™", "✓").map { it.toKey() } +
                listOf(Keys.ArrowLeft, Keys.ArrowRight, Keys.Backspace),
            bottomRow(listOf(Keys.Symbols)),
        )
    }

    private fun bottomRow(leading: List<KeyDef>): List<KeyDef> =
        leading + listOf(Keys.Emoji, Keys.Voice, Keys.Space, Keys.Comma, Keys.Period, Keys.Enter)

    private fun Char.toKey(): KeyDef = KeyDef(
        output = toString(),
        variants = accents[this].orEmpty(),
    )

    private fun String.toKey(): KeyDef = first().toKey()
}
