package dev.nullboard.keyboard.data.clipboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

/**
 * Clipboard access is best effort: Android 10+ can deny it depending on which
 * window has focus, so callers must always handle null.
 */
object ClipboardReader {

    fun read(context: Context): String? {
        return runCatching {
            val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = manager.primaryClip ?: return null
            if (clip.itemCount == 0) return null
            clip.getItemAt(0)
                .coerceToText(context)
                ?.toString()
                ?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    fun write(context: Context, text: String) {
        runCatching {
            val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            manager.setPrimaryClip(ClipData.newPlainText("Nullboard", text))
        }
    }
}
