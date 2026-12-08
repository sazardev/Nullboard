package dev.nullboard.keyboard.ai

/**
 * Hand-picked Spanish/English bigrams for next-word prediction. They only seed
 * the ranking: the user's own history is consulted first, so the keyboard adapts
 * to how each person writes without any network or model download.
 */
object CommonBigrams {

    private val after: Map<String, List<String>> = mapOf(
        // Español
        "por" to listOf("favor", "que", "el", "la", "un"),
        "que" to listOf("no", "se", "me", "la", "el", "es"),
        "de" to listOf("la", "que", "los", "las", "un", "una", "el"),
        "la" to listOf("que", "de", "vida", "gente"),
        "el" to listOf("que", "tiempo", "mundo", "día"),
        "en" to listOf("el", "la", "un", "mi"),
        "y" to listOf("no", "el", "la", "que"),
        "a" to listOf("la", "los", "que", "el"),
        "un" to listOf("poco", "día", "hombre", "momento"),
        "una" to listOf("vez", "persona", "cosa", "idea"),
        "no" to listOf("sé", "es", "me", "puedo", "hay"),
        "es" to listOf("que", "un", "una", "muy", "el"),
        "mi" to listOf("vida", "hermano", "amigo", "trabajo"),
        "tu" to listOf("vida", "trabajo", "mensaje"),
        "hola" to listOf("que", "cómo", "buenas"),
        "gracias" to listOf("por", "muy"),
        "porque" to listOf("no", "es", "yo"),
        "como" to listOf("estás", "se", "un", "una"),
        "muy" to listOf("bien", "bueno", "bonito"),
        "bien" to listOf("y", "no", "gracias"),
        "para" to listOf("que", "el", "la", "ti"),
        "con" to listOf("el", "la", "un", "mis"),
        "me" to listOf("gusta", "parece", "voy"),
        "te" to listOf("quiero", "gusta", "digo"),
        "nos" to listOf("vemos", "gusta"),
        "está" to listOf("bien", "en", "aquí"),
        "estoy" to listOf("en", "bien", "muy"),
        // English
        "i" to listOf("am", "have", "think", "want"),
        "the" to listOf("same", "best", "world"),
        "you" to listOf("are", "can", "know"),
        "we" to listOf("are", "can", "should"),
        "it" to listOf("is", "was", "works"),
        "thanks" to listOf("for", "a"),
        "hello" to listOf("there", "world"),
    )

    fun after(word: String): List<String> = after[word.lowercase()].orEmpty()
}
