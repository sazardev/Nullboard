package dev.nullboard.keyboard.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Reads text aloud with the system TTS engine, fully offline. Initialization
 * is asynchronous: the first utterance is queued and spoken once ready.
 */
class TextSpeaker(context: Context) {

    private val appContext = context.applicationContext
    private var ready = false
    private var pending: Pair<String, Locale>? = null

    private var engine: TextToSpeech? = TextToSpeech(appContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            ready = true
            pending?.let { (text, locale) -> speakNow(text, locale) }
            pending = null
        }
    }

    fun speak(text: String, locale: Locale) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        if (!ready || engine == null) {
            pending = clean to locale
            return
        }
        speakNow(clean, locale)
    }

    private fun speakNow(text: String, locale: Locale) {
        val tts = engine ?: return
        val result = tts.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA ||
            result == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            tts.setLanguage(Locale.getDefault())
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
    }

    fun stop() {
        engine?.stop()
    }

    fun shutdown() {
        engine?.stop()
        engine?.shutdown()
        engine = null
        ready = false
        pending = null
    }

    private companion object {
        const val UTTERANCE_ID = "nullboard-tts"
    }
}
