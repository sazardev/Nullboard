package dev.nullboard.keyboard.sound

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dev.nullboard.keyboard.data.settings.KeyboardSettings

/** Key click + haptics, both fully controlled by the user's settings. */
class FeedbackController(context: Context) {

    private val appContext = context.applicationContext
    private var toneGenerator: ToneGenerator? = null
    private var toneVolume: Int = -1

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun keyPress(settings: KeyboardSettings) {
        if (settings.keySound) playSound(settings.soundVolume)
        if (settings.haptics) vibrate(settings.hapticStrength)
    }

    private fun playSound(volumePercent: Int) {
        val volume = volumePercent.coerceIn(0, 100)
        if (toneGenerator == null || toneVolume != volume) {
            toneGenerator?.release()
            toneGenerator = runCatching {
                ToneGenerator(AudioManager.STREAM_MUSIC, volume)
            }.getOrNull()
            toneVolume = volume
        }
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 22)
    }

    private fun vibrate(strengthPercent: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val amplitude = (strengthPercent.coerceIn(0, 100) / 100f * 254f)
            .toInt()
            .coerceIn(1, 255)
        val effect = if (v.hasAmplitudeControl()) {
            VibrationEffect.createOneShot(16, amplitude)
        } else {
            VibrationEffect.createOneShot(16, VibrationEffect.DEFAULT_AMPLITUDE)
        }
        runCatching { v.vibrate(effect) }
    }

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
        toneVolume = -1
    }
}
