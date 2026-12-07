package dev.nullboard.keyboard.voice

/**
 * Extension point for whisper.cpp. It reports itself unavailable until the
 * native library and a model are bundled, so the UI can be honest about it.
 */
class WhisperCppSpeechInput : SpeechInput {
    override val id: String = "whisper_cpp"
    override val displayName: String = "Whisper.cpp"
    override val isAvailable: Boolean = false

    override fun start(
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        onError("Whisper.cpp no está instalado todavía")
    }

    override fun stop() = Unit

    override fun destroy() = Unit
}
