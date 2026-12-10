package dev.nullboard.keyboard.gif

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

enum class MediaKind { Gif, Image }

data class MediaItem(
    val id: String,
    val title: String,
    /** Full-size file the editor receives when the item is tapped. */
    val url: String,
    /** Smaller/faster URL for the picker grid. */
    val previewUrl: String,
    val kind: MediaKind,
    val width: Int = 0,
    val height: Int = 0,
    val creator: String? = null,
    val source: String = "",
    val pageUrl: String? = null,
) {
    fun mimeType(): String = when (extension()) {
        "gif" -> "image/gif"
        "png" -> "image/png"
        "webp" -> "image/webp"
        "svg" -> "image/svg+xml"
        else -> "image/jpeg"
    }

    fun extension(): String {
        val clean = url.substringBefore('?').substringBefore('#')
        return clean.substringAfterLast('.', "").lowercase().takeIf { it.length in 2..5 } ?: "jpg"
    }
}

/**
 * A free, keyless stock-media source. Implementations only talk to the
 * network when the user has explicitly enabled online media in settings.
 * Implementations throw on network failure so callers can tell errors
 * apart from a legitimately empty result set.
 */
interface MediaProvider {
    val id: String
    val displayName: String
    val requiresNetwork: Boolean get() = true

    suspend fun search(query: String, kind: MediaKind, limit: Int): List<MediaItem>
}

/** Adapts any [MediaProvider] to the older [GifProvider] contract. */
class MediaGifProvider(private val delegate: MediaProvider) : GifProvider {
    override val id: String = delegate.id
    override val displayName: String = delegate.displayName
    override val requiresNetwork: Boolean = delegate.requiresNetwork

    override suspend fun trending(limit: Int): List<GifItem> = search("", limit)

    override suspend fun search(query: String, limit: Int): List<GifItem> =
        delegate.search(query, MediaKind.Gif, limit).map { item ->
            GifItem(item.id, item.title, item.previewUrl, item.url)
        }
}

internal object MediaHttp {

    suspend fun get(url: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 15000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "Nullboard keyboard (Android, offline-first)")
            }
            try {
                if (connection.responseCode !in 200..299) return@runCatching null
                connection.inputStream.bufferedReader().use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }

    fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")
}

/**
 * Openverse (WordPress/CC catalog): free, no API key for basic use.
 * Great for photos and a good source of openly licensed GIFs.
 */
object OpenverseMediaProvider : MediaProvider {
    override val id: String = "openverse"
    override val displayName: String = "Openverse"

    override suspend fun search(query: String, kind: MediaKind, limit: Int): List<MediaItem> {
        val pageSize = if (kind == MediaKind.Gif) (limit * 3).coerceAtMost(60) else limit
        val url = buildString {
            append("https://api.openverse.org/v1/images/?page_size=")
            append(pageSize)
            append("&license_type=all")
            if (query.isNotBlank()) {
                append("&q=")
                append(MediaHttp.encode(query))
            }
        }
        val body = MediaHttp.get(url) ?: throw IOException("network")
        return parseOpenverse(body, kind, limit)
    }

    internal fun parseOpenverse(body: String, kind: MediaKind, limit: Int): List<MediaItem> =
        runCatching {
            val results = JSONObject(body).optJSONArray("results") ?: JSONArray()
            buildList {
                for (i in 0 until results.length()) {
                    val item = results.optJSONObject(i) ?: continue
                    val url = item.optString("url")
                    if (url.isEmpty()) continue
                    val isGif = url.substringBefore('?').endsWith(".gif", ignoreCase = true)
                    if (kind == MediaKind.Gif && !isGif) continue
                    if (kind == MediaKind.Image && isGif) continue
                    add(
                        MediaItem(
                            id = item.optString("id", url),
                            title = item.optString("title").ifBlank { "GIF" },
                            url = url,
                            previewUrl = item.optString("thumbnail").ifBlank { url },
                            kind = if (isGif) MediaKind.Gif else MediaKind.Image,
                            width = item.optInt("width"),
                            height = item.optInt("height"),
                            creator = item.optString("creator").ifBlank { null },
                            source = "Openverse",
                            pageUrl = item.optString("foreign_landing_url").ifBlank { null },
                        ),
                    )
                    if (size >= limit) break
                }
            }
        }.getOrDefault(emptyList())
}

/** Wikimedia Commons: free, no key, huge free-media archive. */
object WikimediaMediaProvider : MediaProvider {
    override val id: String = "wikimedia"
    override val displayName: String = "Wikimedia"

    override suspend fun search(query: String, kind: MediaKind, limit: Int): List<MediaItem> {
        val searchText = buildString {
            append(query.ifBlank { "nature" })
            if (kind == MediaKind.Gif) append(" animated")
        }
        val url = "https://commons.wikimedia.org/w/api.php?action=query&format=json" +
            "&generator=search&gsrnamespace=6&gsrlimit=${limit * 2}" +
            "&prop=imageinfo&iiprop=url|size|mime&iiurlwidth=480" +
            "&gsrsearch=" + MediaHttp.encode(searchText)
        val body = MediaHttp.get(url) ?: throw IOException("network")
        return parseWikimedia(body, kind, limit)
    }

    internal fun parseWikimedia(body: String, kind: MediaKind, limit: Int): List<MediaItem> =
        runCatching {
            val pages = JSONObject(body).optJSONObject("query")?.optJSONObject("pages")
                ?: JSONObject()
            val keys = pages.keys()
            buildList {
                while (keys.hasNext()) {
                    val page = pages.optJSONObject(keys.next()) ?: continue
                    val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                    val url = info.optString("url")
                    if (url.isEmpty()) continue
                    val mime = info.optString("mime")
                    val isGif = mime == "image/gif" || url.endsWith(".gif", ignoreCase = true)
                    if (kind == MediaKind.Gif && !isGif) continue
                    if (kind == MediaKind.Image && isGif) continue
                    add(
                        MediaItem(
                            id = page.optString("pageid", url),
                            title = page.optString("title")
                                .removePrefix("File:").substringBeforeLast('.').ifBlank { "Wikimedia" },
                            url = url,
                            previewUrl = info.optString("thumburl").ifBlank { url },
                            kind = if (isGif) MediaKind.Gif else MediaKind.Image,
                            width = info.optInt("width"),
                            height = info.optInt("height"),
                            source = "Wikimedia Commons",
                            pageUrl = info.optString("descriptionurl").ifBlank { null },
                        ),
                    )
                    if (size >= limit) break
                }
            }
        }.getOrDefault(emptyList())
}

/** Lorem Picsum: free curated photos, no key. No text search: topics pick a stable page. */
object PicsumMediaProvider : MediaProvider {
    override val id: String = "picsum"
    override val displayName: String = "Picsum"

    override suspend fun search(query: String, kind: MediaKind, limit: Int): List<MediaItem> {
        if (kind == MediaKind.Gif) return emptyList()
        val page = 1 + (kotlin.math.abs(query.lowercase().hashCode()) % 20)
        val body = MediaHttp.get("https://picsum.photos/v2/list?page=$page&limit=$limit")
            ?: throw IOException("network")
        return parsePicsum(body, limit)
    }

    internal fun parsePicsum(body: String, limit: Int): List<MediaItem> =
        runCatching {
            val array = JSONArray(body)
            buildList {
                for (i in 0 until minOf(array.length(), limit)) {
                    val item = array.optJSONObject(i) ?: continue
                    val id = item.optString("id")
                    if (id.isEmpty()) continue
                    add(
                        MediaItem(
                            id = "picsum-$id",
                            title = "Foto de ${item.optString("author").ifBlank { "Picsum" }}",
                            url = item.optString("download_url"),
                            previewUrl = "https://picsum.photos/id/$id/480/320",
                            kind = MediaKind.Image,
                            width = item.optInt("width"),
                            height = item.optInt("height"),
                            creator = item.optString("author").ifBlank { null },
                            source = "Picsum",
                            pageUrl = item.optString("url").ifBlank { null },
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
}

object MediaProviders {

    fun forSource(id: String): MediaProvider = when (id) {
        WikimediaMediaProvider.id -> WikimediaMediaProvider
        PicsumMediaProvider.id -> PicsumMediaProvider
        else -> OpenverseMediaProvider
    }

    fun forSource(source: dev.nullboard.keyboard.data.settings.MediaSource): MediaProvider =
        when (source) {
            dev.nullboard.keyboard.data.settings.MediaSource.Wikimedia -> WikimediaMediaProvider
            dev.nullboard.keyboard.data.settings.MediaSource.Picsum -> PicsumMediaProvider
            dev.nullboard.keyboard.data.settings.MediaSource.Openverse -> OpenverseMediaProvider
        }
}
