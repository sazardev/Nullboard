package dev.nullboard.keyboard.gif

data class GifItem(
    val id: String,
    val title: String,
    val previewUrl: String,
    val fullUrl: String,
)

/**
 * Extension point for GIF/sticker integrations. Nullboard ships with no
 * provider and no INTERNET permission: an online provider (Tenor, Giphy...)
 * must be explicitly added and enabled by the user, or a fully local sticker
 * pack can implement this interface instead.
 */
interface GifProvider {
    val id: String
    val displayName: String
    val requiresNetwork: Boolean

    suspend fun trending(limit: Int): List<GifItem>

    suspend fun search(query: String, limit: Int): List<GifItem>
}

object NoGifProvider : GifProvider {
    override val id: String = "none"
    override val displayName: String = "Ninguno"
    override val requiresNetwork: Boolean = false

    override suspend fun trending(limit: Int): List<GifItem> = emptyList()

    override suspend fun search(query: String, limit: Int): List<GifItem> = emptyList()
}
