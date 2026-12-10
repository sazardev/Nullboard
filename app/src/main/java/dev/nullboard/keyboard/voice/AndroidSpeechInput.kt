package dev.nullboard.keyboard.voice

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

/**
 * Wraps Android's SpeechRecognizer. On Android 12+ the on-device recognizer is
 * preferred when the device has one, and EXTRA_PREFER_OFFLINE is always set.
 */
class AndroidSpeechInput(
    context: Context,
    private val locale: Locale = Locale.getDefault(),
    private val errorMessage: ((Int) -> String)? = null,
) : SpeechInput {

    private val appContext = context.applicationContext

    override val id: String = "system"
    override val displayName: String = "Voz del sistema"
    override val isAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(appContext)

    private var recognizer: SpeechRecognizer? = null
    private var onPartial: ((String) -> Unit)? = null
    private var onFinal: ((String) -> Unit)? = null
    private var onError: ((String) -> Unit)? = null

    override fun start(
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        stop()
        this.onPartial = onPartial
        this.onFinal = onFinal
        this.onError = onError

        val speech = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)
        ) {
            SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
        } else {
            SpeechRecognizer.createSpeechRecognizer(appContext)
        }
        recognizer = speech
        speech.setRecognitionListener(listener)

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        }
        speech.startListening(intent)
    }

    override fun stop() {
        recognizer?.let {
            runCatching { it.stopListening() }
            runCatching { it.cancel() }
            runCatching { it.destroy() }
        }
        recognizer = null
    }

    override fun destroy() = stop()

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit

        override fun onPartialResults(partialResults: Bundle?) {
            partialResults?.best()?.let { onPartial?.invoke(it) }
        }

        override fun onResults(results: Bundle?) {
            val text = results?.best()
            if (text.isNullOrBlank()) {
                onError?.invoke(errorMessage?.invoke(SpeechRecognizer.ERROR_NO_MATCH) ?: "No se entendió el audio")
            } else {
                onFinal?.invoke(text)
            }
        }

        override fun onError(error: Int) {
            onError?.invoke(errorMessage?.invoke(error) ?: messageFor(error))
        }
    }

    private fun Bundle.best(): String? =
        getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()

    private fun messageFor(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_AUDIO -> "Error de audio"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permiso de micrófono denegado"
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "El reconocedor intentó usar la red"
        SpeechRecognizer.ERROR_NO_MATCH -> "No se entendió"
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Reconocedor ocupado"
        SpeechRecognizer.ERROR_SERVER -> "Error del servicio de voz"
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Sin voz detectada"
        SpeechRecognizer.ERROR_CLIENT -> "Error del cliente de voz"
        else -> "Error de voz ($error)"
    }
}
