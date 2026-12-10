package dev.nullboard.keyboard.gif

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaProvidersTest {

    @Test
    fun `openverse splits gifs from photos`() {
        val body = """
            {"results":[
              {"id":"1","title":"Cat","url":"https://example.org/cat.jpg","thumbnail":"https://example.org/cat.thumb.jpg","width":800,"height":600,"creator":"Ann","foreign_landing_url":"https://example.org/page/1"},
              {"id":"2","title":"Dance","url":"https://example.org/dance.gif","thumbnail":"https://example.org/dance.thumb.jpg","width":480,"height":270,"creator":"Bob"}
            ]}
        """.trimIndent()

        val gifs = OpenverseMediaProvider.parseOpenverse(body, MediaKind.Gif, 10)
        val images = OpenverseMediaProvider.parseOpenverse(body, MediaKind.Image, 10)

        assertEquals(listOf("2"), gifs.map { it.id })
        assertEquals(MediaKind.Gif, gifs.first().kind)
        assertEquals(listOf("1"), images.map { it.id })
        assertEquals("Ann", images.first().creator)
        assertEquals("https://example.org/cat.thumb.jpg", images.first().previewUrl)
    }

    @Test
    fun `wikimedia filters by mime`() {
        val body = """
            {"query":{"pages":{
              "11":{"pageid":11,"title":"File:Mountain.jpg","imageinfo":[{"thumburl":"https://upload.wikimedia.org/thumb/mountain.jpg","url":"https://upload.wikimedia.org/mountain.jpg","width":1024,"height":768,"mime":"image/jpeg"}]},
              "12":{"pageid":12,"title":"File:Loop.gif","imageinfo":[{"thumburl":"https://upload.wikimedia.org/thumb/loop.gif","url":"https://upload.wikimedia.org/loop.gif","width":320,"height":240,"mime":"image/gif"}]}
            }}}
        """.trimIndent()

        val gifs = WikimediaMediaProvider.parseWikimedia(body, MediaKind.Gif, 10)
        val images = WikimediaMediaProvider.parseWikimedia(body, MediaKind.Image, 10)

        assertEquals(listOf("Loop"), gifs.map { it.title })
        assertEquals("image/gif", gifs.first().mimeType())
        assertEquals(listOf("Mountain"), images.map { it.title })
    }

    @Test
    fun `picsum parses the photo list`() {
        val body = """
            [{"id":"10","author":"Paul","width":2500,"height":1667,"url":"https://unsplash.com/photos/x","download_url":"https://picsum.photos/id/10/2500/1667"}]
        """.trimIndent()

        val items = PicsumMediaProvider.parsePicsum(body, 10)

        assertEquals(1, items.size)
        assertEquals("picsum-10", items.first().id)
        assertEquals("Paul", items.first().creator)
        assertEquals("https://picsum.photos/id/10/480/320", items.first().previewUrl)
        assertTrue(items.first().url.endsWith("/id/10/2500/1667"))
    }

    @Test
    fun `bad payloads parse to empty lists`() {
        assertTrue(OpenverseMediaProvider.parseOpenverse("not json", MediaKind.Image, 5).isEmpty())
        assertTrue(WikimediaMediaProvider.parseWikimedia("{}", MediaKind.Gif, 5).isEmpty())
        assertTrue(PicsumMediaProvider.parsePicsum("[]", 5).isEmpty())
    }

    @Test
    fun `mime type follows the file extension`() {
        fun item(url: String) = MediaItem("1", "t", url, url, MediaKind.Gif)
        assertEquals("image/gif", item("https://x/a.gif?size=1").mimeType())
        assertEquals("image/png", item("https://x/a.PNG#frag").mimeType())
        assertEquals("image/jpeg", item("https://x/a").mimeType())
    }
}
