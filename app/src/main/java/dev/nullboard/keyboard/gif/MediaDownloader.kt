package dev.nullboard.keyboard.gif

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Downloads a picked [MediaItem] into the app cache so the editor receives
 * a real image (via commitContent) instead of a bare link. Files are capped
 * and sniffed: a 200 response with an HTML error page never reaches the editor.
 */
object MediaDownloader {

    private const val MAX_BYTES = 15L * 1024 * 1024

    suspend fun download(context: Context, item: MediaItem): File? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "media").apply { mkdirs() }
            val safeId = item.id.replace(Regex("[^A-Za-z0-9_-]"), "_").take(48)
            val file = File(dir, "$safeId.${item.extension()}")
            if (file.exists() && file.length() > 0 && looksLikeImage(file, item)) return@runCatching file

            val connection = (URL(item.url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 30000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Nullboard keyboard (Android)")
            }
            try {
                if (connection.responseCode !in 200..299) return@runCatching null
                val tmp = File(dir, "${file.name}.part")
                tmp.delete()
                var copied = 0L
                connection.inputStream.use { input ->
                    tmp.outputStream().use { output ->
                        val buffer = ByteArray(8192)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            copied += read
                            if (copied > MAX_BYTES) {
                                tmp.delete()
                                return@runCatching null
                            }
                            output.write(buffer, 0, read)
                        }
                    }
                }
                if (copied == 0L || !looksLikeImage(tmp, item)) {
                    tmp.delete()
                    return@runCatching null
                }
                if (file.exists()) file.delete()
                if (!tmp.renameTo(file)) {
                    tmp.delete()
                    return@runCatching null
                }
                file
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }

    private fun looksLikeImage(file: File, item: MediaItem): Boolean = runCatching {
        val header = ByteArray(12)
        file.inputStream().use { input ->
            var offset = 0
            while (offset < header.size) {
                val read = input.read(header, offset, header.size - offset)
                if (read < 0) break
                offset += read
            }
        }
        val text = String(header, Charsets.ISO_8859_1)
        when (item.extension()) {
            "gif" -> text.startsWith("GIF87a") || text.startsWith("GIF89a")
            "png" -> header[0] == 0x89.toByte() && text[1] == 'P'
            "webp" -> text.startsWith("RIFF") && text.substring(8).startsWith("WEBP")
            else -> header[0] == 0xFF.toByte() && header[1] == 0xD8.toByte() ||
                text.startsWith("GIF") || header[0] == 0x89.toByte()
        }
    }.getOrDefault(false)
}
