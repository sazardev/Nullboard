package dev.nullboard.keyboard.ui.emoji

import java.text.Normalizer

/**
 * Suggests emojis from the words just typed: "gracias 🙏", "feliz cumpleaños 🎂".
 * Pure and offline; keys are accent-folded lowercase Spanish/English words.
 */
object EmojiSuggester {

    fun suggest(textBeforeCursor: String, limit: Int = 3): List<String> {
        if (limit <= 0) return emptyList()
        val words = WORD_SPLIT.split(textBeforeCursor.lowercase())
            .map { fold(it) }
            .filter { it.isNotEmpty() }
            .takeLast(4)

        val result = ArrayList<String>(limit)
        // Most recent word first: it is what the sentence is about right now.
        for (word in words.asReversed()) {
            for (emoji in BY_KEYWORD[word].orEmpty()) {
                if (emoji !in result) result.add(emoji)
                if (result.size >= limit) return result
            }
        }
        return result
    }

    fun forWord(word: String): List<String> = BY_KEYWORD[fold(word.lowercase())].orEmpty()

    private fun fold(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD).replace(COMBINING_MARKS, "")

    private val WORD_SPLIT = Regex("[^\\p{L}']+")
    private val COMBINING_MARKS = Regex("\\p{Mn}+")

    private val BY_KEYWORD: Map<String, List<String>> = mapOf(
        "gracias" to listOf("🙏", "🥰", "❤️"),
        "thanks" to listOf("🙏", "😊"),
        "amor" to listOf("❤️", "😍", "🥰", "💕"),
        "love" to listOf("❤️", "😍", "🥰"),
        "enamorado" to listOf("😍", "🥰", "💘"),
        "beso" to listOf("😘", "💋", "❤️"),
        "abrazo" to listOf("🤗", "🫂", "❤️"),
        "cumpleaños" to listOf("🎂", "🎉", "🥳", "🎈"),
        "cumpleanos" to listOf("🎂", "🎉", "🥳", "🎈"),
        "birthday" to listOf("🎂", "🎉", "🥳"),
        "boda" to listOf("💍", "👰", "🤵", "🎉"),
        "navidad" to listOf("🎄", "🎅", "🎁"),
        "christmas" to listOf("🎄", "🎅", "🎁"),
        "halloween" to listOf("🎃", "👻", "🦇"),
        "risa" to listOf("😂", "🤣", "😆"),
        "feliz" to listOf("😊", "🎉", "🥳"),
        "happy" to listOf("😊", "🎉", "🥳"),
        "triste" to listOf("😢", "😭", "💔"),
        "sad" to listOf("😢", "😭"),
        "enfado" to listOf("😡", "😤"),
        "enojo" to listOf("😡", "😤", "🙄"),
        "miedo" to listOf("😱", "😨"),
        "verguenza" to listOf("😳", "🙈"),
        "sueño" to listOf("😴", "🥱"),
        "sueno" to listOf("😴", "🥱"),
        "cansado" to listOf("😴", "🥱", "😩"),
        "tired" to listOf("😴", "🥱"),
        "hambre" to listOf("🍔", "🍕", "😋"),
        "hungry" to listOf("🍔", "🍕", "😋"),
        "comida" to listOf("🍔", "🍟", "🍕"),
        "food" to listOf("🍔", "🍟", "🍕"),
        "pizza" to listOf("🍕", "😋"),
        "cafe" to listOf("☕", "😋"),
        "coffee" to listOf("☕", "😋"),
        "cerveza" to listOf("🍺", "🍻"),
        "vino" to listOf("🍷", "🍇"),
        "perro" to listOf("🐶", "🐕", "🦴"),
        "dog" to listOf("🐶", "🐕"),
        "gato" to listOf("🐱", "🐈"),
        "cat" to listOf("🐱", "🐈"),
        "dinero" to listOf("💰", "💵", "🤑"),
        "money" to listOf("💰", "💵", "🤑"),
        "trabajo" to listOf("💻", "📈", "☕"),
        "work" to listOf("💻", "📈"),
        "escuela" to listOf("📚", "✏️", "🎒"),
        "school" to listOf("📚", "✏️"),
        "examen" to listOf("📚", "😰", "🍀"),
        "exam" to listOf("📚", "😰"),
        "viaje" to listOf("✈️", "🌍", "🏖️"),
        "travel" to listOf("✈️", "🌍", "🧳"),
        "playa" to listOf("🏖️", "🌊", "☀️"),
        "beach" to listOf("🏖️", "🌊", "☀️"),
        "musica" to listOf("🎵", "🎧", "🎶"),
        "music" to listOf("🎵", "🎧", "🎶"),
        "pelicula" to listOf("🎬", "🍿"),
        "movie" to listOf("🎬", "🍿"),
        "libro" to listOf("📚", "📖", "🤓"),
        "book" to listOf("📚", "📖"),
        "futbol" to listOf("⚽", "🏆", "🥅"),
        "football" to listOf("⚽", "🏆"),
        "soccer" to listOf("⚽", "🏆"),
        "coche" to listOf("🚗", "🏎️"),
        "car" to listOf("🚗", "🏎️"),
        "casa" to listOf("🏠", "❤️"),
        "home" to listOf("🏠", "❤️"),
        "hola" to listOf("👋", "😊", "🙋"),
        "hello" to listOf("👋", "😊"),
        "adios" to listOf("👋", "🥺"),
        "bye" to listOf("👋", "🥺"),
        "frio" to listOf("🥶", "❄️"),
        "calor" to listOf("🥵", "☀️"),
        "lluvia" to listOf("🌧️", "☔"),
        "rain" to listOf("🌧️", "☔"),
        "sol" to listOf("☀️", "🌞"),
        "noche" to listOf("🌙", "⭐"),
        "night" to listOf("🌙", "⭐"),
        "bebé" to listOf("👶", "🍼"),
        "bebe" to listOf("👶", "🍼"),
        "baby" to listOf("👶", "🍼"),
    )
}
