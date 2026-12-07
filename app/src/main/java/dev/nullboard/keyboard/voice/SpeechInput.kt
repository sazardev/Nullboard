package dev.nullboard.keyboard.voice

/**
 * Contract for offline speech-to-text. Implementations must work without
 * sending audio anywhere; the system engine is only used with its offline
 * preference enabled, and whisper.cpp can be plugged in later.
 */
interface SpeechInput {
    val id: String
    val displayName: String
    val isAvailable: Boolean

    fun start(
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (String) -> Unit,
    )

    fun stop()

    fun destroy()
}
