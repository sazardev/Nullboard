package dev.nullboard.keyboard.ai

/**
 * Compact bilingual starter vocabulary used by the offline engine. It is meant
 * to be extended: add words here or load a bigger word list from assets.
 */
object CommonWords {
    val all: List<String> = listOf(
        // Español
        "de", "la", "que", "el", "en", "y", "a", "los", "se", "del",
        "las", "un", "por", "con", "no", "una", "su", "para", "es", "al",
        "lo", "como", "más", "pero", "sus", "le", "ya", "o", "este", "sí",
        "porque", "esta", "entre", "cuando", "muy", "sin", "sobre", "también",
        "me", "hasta", "hay", "donde", "quien", "desde", "todo", "nos",
        "durante", "todos", "uno", "les", "ni", "contra", "otros", "ese",
        "eso", "ante", "ellos", "e", "esto", "mí", "antes", "algunos",
        "qué", "unos", "yo", "otro", "otras", "otra", "él", "tanto",
        "esa", "estos", "mucho", "quienes", "nada", "muchos", "cual",
        "poco", "ella", "estar", "estas", "algunas", "algo", "nosotros",
        "mi", "mis", "tú", "te", "ti", "tu", "tus", "ellas", "nosotras",
        "vosotros", "vosotras", "os", "mío", "mía", "míos", "mías",
        "tuyo", "tuya", "tuyos", "tuyas", "suyo", "suya", "suyos", "suyas",
        "nuestro", "nuestra", "nuestros", "nuestras", "vuestro", "vuestra",
        "hola", "gracias", "por favor", "buenos", "días", "buenas", "tardes",
        "noches", "adios", "adiós", "hasta", "luego", "mañana", "hoy", "ayer",
        "bien", "mal", "bueno", "mala", "grande", "pequeño", "nuevo",
        "tiempo", "año", "años", "día", "días", "semana", "mes", "hora",
        "casa", "trabajo", "mundo", "vida", "gente", "persona", "mujer",
        "hombre", "niño", "niña", "amigo", "amiga", "familia", "ciudad",
        "país", "lugar", "manera", "forma", "parte", "cosa", "cosas",
        "puedo", "puedes", "puede", "podemos", "pueden", "quiero", "quieres",
        "quiere", "queremos", "tengo", "tienes", "tiene", "tenemos", "tienen",
        "hago", "haces", "hace", "hacemos", "hacen", "voy", "vas", "va",
        "vamos", "van", "estoy", "estás", "está", "estamos", "están",
        "sé", "sabes", "sabe", "sabemos", "saben", "digo", "dices", "dice",
        "decir", "hacer", "tener", "poder", "querer", "saber", "ver",
        "dar", "venir", "ir", "ser", "estar", "hablar", "escribir", "leer",
        "comer", "beber", "dormir", "trabajar", "jugar", "pensar", "sentir",
        "hola", "bueno", "vale", "claro", "perfecto", "genial",
        // English
        "the", "be", "to", "of", "and", "a", "in", "that", "have", "i",
        "it", "for", "not", "on", "with", "he", "as", "you", "do", "at",
        "this", "but", "his", "by", "from", "they", "we", "say", "her",
        "she", "or", "an", "will", "my", "one", "all", "would", "there",
        "their", "what", "so", "up", "out", "if", "about", "who", "get",
        "which", "go", "me", "when", "make", "can", "like", "time", "no",
        "just", "him", "know", "take", "people", "into", "year", "your",
        "good", "some", "could", "them", "see", "other", "than", "then",
        "now", "look", "only", "come", "its", "over", "think", "also",
        "back", "after", "use", "two", "how", "our", "work", "first",
        "well", "way", "even", "new", "want", "because", "any", "these",
        "give", "day", "most", "us", "is", "are", "was", "were", "been",
        "has", "had", "did", "does", "hello", "thanks", "please", "sorry",
        "yes", "maybe", "today", "tomorrow", "yesterday", "morning",
        "night", "friend", "family", "home", "world", "life", "love",
    ).distinct()
}
