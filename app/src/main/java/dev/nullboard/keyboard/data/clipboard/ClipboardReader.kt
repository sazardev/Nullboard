package dev.nullboard.keyboard.data.clipboard

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build

/**
 * Clipboard access is best effort: Android 10+ can deny it depending on which
 * window has focus, so callers must always handle null. Clips flagged as
 * sensitive (passwords) are never read back into the keyboard.
 */
object ClipboardReader {

    fun read(context: Context): String? {
        return runCatching {
            val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = manager.primaryClip ?: return null
            if (clip.itemCount == 0 || isSensitive(clip)) return null
            clip.getItemAt(0)
                .coerceToText(context)
                ?.toString()
                ?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    fun isSensitive(clip: ClipData): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        return runCatching {
            clip.description?.extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE) == true
        }.getOrDefault(false)
    }

    /** True when the clip was actually written. */
    fun write(context: Context, text: String): Boolean {
        if (text.isEmpty()) return false
        return runCatching {
            val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            manager.setPrimaryClip(ClipData.newPlainText("Nullboard", text))
            true
        }.getOrDefault(false)
    }
}
