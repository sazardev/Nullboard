package dev.nullboard.keyboard.data.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class UpdateInfo(val version: String, val apkUrl: String, val notes: String)

/** Semantic-ish version ordering that tolerates "v1.2", "1.2.3-beta", etc. */
object VersionComparator {

    fun compare(a: String, b: String): Int {
        val left = parse(a)
        val right = parse(b)
        for (i in 0 until maxOf(left.size, right.size)) {
            val diff = left.getOrElse(i) { 0 } - right.getOrElse(i) { 0 }
            if (diff != 0) return diff
        }
        return 0
    }

    fun isNewer(remote: String, current: String): Boolean = compare(remote, current) > 0

    private fun parse(version: String): List<Int> {
        val core = version.trim().trimStart('v', 'V')
            .substringBefore('-').substringBefore('+')
        if (core.isEmpty()) return listOf(0)
        return core.split('.').map { segment ->
            segment.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
    }
}

/**
 * Checks GitHub Releases for a newer Nullboard APK and downloads it.
 * Only runs when the user enables updates; the app stays fully offline by
 * default. Installing always goes through Android's own installer dialog.
 */
class GithubUpdater(private val context: Context) {

    fun currentVersion(): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }.getOrDefault("")

    fun isNewer(remote: String): Boolean =
        VersionComparator.isNewer(remote, currentVersion())

    suspend fun latest(): UpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(API_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Nullboard-Updater")
            }
            try {
                if (connection.responseCode !in 200..299) return@runCatching null
                val json = connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
                val version = json.getString("tag_name").removePrefix("v")
                val assets = json.getJSONArray("assets")
                val apk = (0 until assets.length())
                    .map { assets.getJSONObject(it) }
                    .firstOrNull { it.getString("name").endsWith(".apk") }
                    ?: return@runCatching null
                UpdateInfo(
                    version = version,
                    apkUrl = apk.getString("browser_download_url"),
                    notes = json.optString("body").take(500),
                )
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }

    suspend fun download(info: UpdateInfo): File? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            val file = File(dir, "Nullboard-${info.version}.apk")
            // Download beside the target and rename atomically: a partial or
            // error-page body must never be handed to the installer.
            val part = File(dir, "Nullboard-${info.version}.apk.part")
            part.delete()
            val connection = (URL(info.apkUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000
                readTimeout = 30000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Nullboard-Updater")
            }
            val downloaded = try {
                if (connection.responseCode !in 200..299) return@runCatching null
                val expected = connection.contentLengthLong
                var copied = 0L
                connection.inputStream.use { input ->
                    part.outputStream().use { output -> copied = input.copyTo(output) }
                }
                if (expected > 0 && copied != expected) {
                    part.delete()
                    return@runCatching null
                }
                if (!part.renameTo(file)) {
                    part.delete()
                    return@runCatching null
                }
                file
            } finally {
                connection.disconnect()
            }
            downloaded
        }.getOrNull()
    }

    fun install(apk: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private companion object {
        const val API_URL = "https://api.github.com/repos/sazardev/Nullboard/releases/latest"
    }
}
