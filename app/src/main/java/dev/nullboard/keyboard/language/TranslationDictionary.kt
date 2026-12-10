package dev.nullboard.keyboard.language

import java.text.Normalizer

/**
 * Offline word-by-word Spanish <-> English translator for short selections
 * and sentences typed on the keyboard. Phrases win over single words,
 * accents are folded for lookup, and unknown words pass through untouched.
 * It is deliberately small: a pocket glossary, not a translation engine.
 */
object TranslationDictionary {

    private val words: List<Pair<String, String>> = listOf(
        "hola" to "hello", "gracias" to "thank you", "favor" to "please",
        "si" to "yes", "no" to "no", "bien" to "well", "mal" to "bad",
        "yo" to "I", "tú" to "you", "el" to "the", "ella" to "she",
        "nosotros" to "we", "ellos" to "they", "mi" to "my", "tu" to "your",
        "su" to "his", "nuestro" to "our", "me" to "me", "te" to "you",
        "le" to "him", "se" to "itself", "lo" to "it", "la" to "the",
        "los" to "the", "las" to "the", "un" to "a", "una" to "a",
        "y" to "and", "o" to "or", "pero" to "but", "porque" to "because",
        "que" to "that", "de" to "of", "en" to "in", "a" to "to",
        "con" to "with", "sin" to "without", "por" to "for", "para" to "for",
        "sobre" to "about", "entre" to "between", "hasta" to "until",
        "desde" to "since", "cuando" to "when", "donde" to "where",
        "como" to "how", "qué" to "what", "quien" to "who", "cual" to "which",
        "cuanto" to "how much", "ahora" to "now", "hoy" to "today",
        "manana" to "tomorrow", "ayer" to "yesterday", "siempre" to "always",
        "nunca" to "never", "tambien" to "also", "muy" to "very",
        "mucho" to "much", "poco" to "little", "todo" to "everything",
        "nada" to "nothing", "algo" to "something", "alguien" to "someone",
        "nadie" to "nobody", "aquí" to "here", "ahi" to "there",
        "cerca" to "near", "lejos" to "far", "pronto" to "soon",
        "tarde" to "late", "temprano" to "early", "después" to "after",
        "antes" to "before", "luego" to "later", "ya" to "already",
        "todavia" to "still", "aqui" to "here",
        "quiero" to "I want", "puedo" to "I can", "tengo" to "I have",
        "voy" to "I go", "vamos" to "let's go", "soy" to "I am",
        "eres" to "you are", "es" to "is", "esta" to "is", "estoy" to "I am",
        "está" to "is", "son" to "are", "hay" to "there is",
        "tiene" to "has", "hace" to "does", "hacer" to "to do",
        "decir" to "to say", "saber" to "to know", "ver" to "to see",
        "ir" to "to go", "venir" to "to come", "hablar" to "to speak",
        "escribir" to "to write", "leer" to "to read", "comer" to "to eat",
        "beber" to "to drink", "pensar" to "to think", "sentir" to "to feel",
        "mirar" to "to look", "escuchar" to "to listen", "entender" to "to understand",
        "aprender" to "to learn", "trabajar" to "to work", "vivir" to "to live",
        "amar" to "to love", "querer" to "to want", "poder" to "to be able",
        "deber" to "must", "necesitar" to "to need", "esperar" to "to wait",
        "llegar" to "to arrive", "salir" to "to leave", "quedar" to "to stay",
        "gustar" to "to like", "parecer" to "to seem", "llamar" to "to call",
        "ayudar" to "to help", "buscar" to "to look for", "encontrar" to "to find",
        "dar" to "to give", "poner" to "to put", "tomar" to "to take",
        "casa" to "house", "trabajo" to "work", "mundo" to "world",
        "vida" to "life", "tiempo" to "time", "dia" to "day", "día" to "day",
        "noche" to "night", "ano" to "year", "año" to "year",
        "hora" to "hour", "minuto" to "minute", "semana" to "week", "mes" to "month",
        "gente" to "people", "persona" to "person", "amigo" to "friend",
        "familia" to "family", "ciudad" to "city", "pais" to "country", "país" to "country",
        "lugar" to "place", "cosa" to "thing", "agua" to "water",
        "comida" to "food", "escuela" to "school", "amor" to "love",
        "feliz" to "happy", "triste" to "sad", "bueno" to "good",
        "grande" to "big", "nuevo" to "new", "mejor" to "better",
        "buenos" to "good", "buenas" to "good", "gato" to "cat", "perro" to "dog",
        "cafe" to "coffee", "café" to "coffee", "libro" to "book",
        "dinero" to "money", "telefono" to "phone", "teléfono" to "phone",
        "coche" to "car", "calle" to "street", "puerta" to "door",
        "mesa" to "table", "silla" to "chair", "ventana" to "window",
        "sol" to "sun", "luna" to "moon", "mar" to "sea", "tierra" to "earth",
        "cielo" to "sky", "lluvia" to "rain", "viento" to "wind",
        "árbol" to "tree", "flor" to "flower", "animal" to "animal",
        "nombre" to "name", "mensaje" to "message", "palabra" to "word",
        "pregunta" to "question", "respuesta" to "answer", "idea" to "idea",
        "historia" to "story", "musica" to "music", "música" to "music",
        "pelicula" to "movie", "película" to "movie", "comida" to "food",
        "hambre" to "hunger", "sed" to "thirst", "sueño" to "sleep",
        "cansado" to "tired", "enfermo" to "sick", "salud" to "health",
        "gracias" to "thank you", "perdon" to "sorry", "perdón" to "sorry",
        "vale" to "okay", "claro" to "of course", "seguro" to "sure",
        "listo" to "ready", "contento" to "happy", "enfadado" to "angry",
        "preocupado" to "worried", "tranquilo" to "calm", "rapido" to "fast",
        "rápido" to "fast", "lento" to "slow", "facil" to "easy", "fácil" to "easy",
        "dificil" to "difficult", "difícil" to "difficult", "importante" to "important",
        "primero" to "first", "ultimo" to "last", "último" to "last",
        "otro" to "another", "mismo" to "same", "tal" to "such",
        "uno" to "one", "dos" to "two", "tres" to "three", "cuatro" to "four",
        "cinco" to "five", "primero" to "first",
    )

    private val phrases: List<Pair<String, String>> = listOf(
        "buenos dias" to "good morning",
        "buenas tardes" to "good afternoon",
        "buenas noches" to "good night",
        "muchas gracias" to "thank you very much",
        "de nada" to "you're welcome",
        "por favor" to "please",
        "feliz cumpleanos" to "happy birthday",
        "feliz navidad" to "merry christmas",
        "como estas" to "how are you",
        "que tal" to "how is it going",
        "hasta luego" to "see you later",
        "con permiso" to "excuse me",
        "lo siento" to "I'm sorry",
        "te quiero" to "I love you",
        "me gusta" to "I like",
        "tengo hambre" to "I am hungry",
        "tengo sueño" to "I am sleepy",
        "mucho gusto" to "nice to meet you",
        "buen provecho" to "enjoy your meal",
        "feliz ano nuevo" to "happy new year",
        "que tengas un buen dia" to "have a nice day",
        "nos vemos" to "see you",
        "cuídate" to "take care",
        "de nada" to "you're welcome",
        "sin embargo" to "however",
        "por cierto" to "by the way",
        "de verdad" to "really",
        "claro que si" to "of course",
    )

    private val spanishToEnglishWords: Map<String, String> by lazy {
        buildMap {
            words.forEach { (es, en) -> put(fold(es.lowercase()), en) }
        }
    }

    private val englishToSpanishWords: Map<String, String> by lazy {
        buildMap {
            words.forEach { (es, en) -> put(fold(en.lowercase()), es) }
            // A few explicit reversals where the auto-reverse would be odd.
            put("morning", "mañana")
            put("afternoon", "tarde")
        }
    }

    private val spanishToEnglishPhrases: Map<String, String> by lazy {
        phrases.associate { (es, en) -> fold(es.lowercase()) to en }
    }

    private val englishToSpanishPhrases: Map<String, String> by lazy {
        buildMap {
            phrases.forEach { (es, en) -> put(fold(en.lowercase()), es) }
        }
    }

    fun translate(text: String, toEnglish: Boolean): String {
        val wordMap = if (toEnglish) spanishToEnglishWords else englishToSpanishWords
        val phraseMap = if (toEnglish) spanishToEnglishPhrases else englishToSpanishPhrases
        val tokens = WORD.findAll(text).toList()
        if (tokens.isEmpty()) return text

        val out = StringBuilder(text.length)
        var lastEnd = 0
        var i = 0
        while (i < tokens.size) {
            var matched: Pair<String, Int>? = null
            val maxPhrase = minOf(4, tokens.size - i)
            for (length in maxPhrase downTo 2) {
                val span = tokens.subList(i, i + length)
                if (!span.zipWithNext().all { (a, b) -> text.substring(a.range.last + 1, b.range.first).isBlank() }) {
                    continue
                }
                val key = span.joinToString(" ") { fold(it.value.lowercase()) }
                val translation = phraseMap[key]
                if (translation != null) {
                    matched = translation to length
                    break
                }
            }
            if (matched != null) {
                val (translation, length) = matched
                out.append(text, lastEnd, tokens[i].range.first)
                out.append(preserveCase(translation, tokens[i].value))
                lastEnd = tokens[i + length - 1].range.last + 1
                i += length
                continue
            }
            val token = tokens[i]
            val translation = wordMap[fold(token.value.lowercase())]
            if (translation != null) {
                out.append(text, lastEnd, token.range.first)
                out.append(preserveCase(translation, token.value))
                lastEnd = token.range.last + 1
            }
            i++
        }
        out.append(text, lastEnd, text.length)
        return out.toString()
    }

    private fun preserveCase(translation: String, source: String): String = when {
        source.length > 1 && source.all { it.isUpperCase() } -> translation.uppercase()
        source.firstOrNull()?.isUpperCase() == true ->
            translation.replaceFirstChar { it.titlecase() }
        else -> translation
    }

    private fun fold(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD).replace(COMBINING_MARKS, "")

    private val WORD = Regex("[\\p{L}']+")
    private val COMBINING_MARKS = Regex("\\p{Mn}+")
}
