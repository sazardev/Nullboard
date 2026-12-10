package dev.nullboard.keyboard.ui.media

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import dev.nullboard.keyboard.data.settings.MediaSource
import dev.nullboard.keyboard.gif.MediaItem
import dev.nullboard.keyboard.gif.MediaKind
import dev.nullboard.keyboard.gif.MediaProvider
import dev.nullboard.keyboard.gif.MediaProviders
import dev.nullboard.keyboard.ui.components.NbIcon
import dev.nullboard.keyboard.ui.components.NbIconView
import dev.nullboard.keyboard.ui.localization.LocalAppStrings
import dev.nullboard.keyboard.ui.theme.NullboardColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

private val TOPICS = listOf(
    "😂 Funny" to "funny",
    "❤️ Love" to "love",
    "🐱 Cats" to "cat",
    "🌿 Nature" to "nature",
    "🎉 Party" to "party",
    "😮 Wow" to "surprised",
    "☕ Coffee" to "coffee",
    "⚽ Sport" to "sport",
)

/**
 * GIF/photos panel. Searches run only when the user enabled online media;
 * tapping an item inserts it as real content (or its link as a fallback).
 */
@Composable
fun MediaPicker(
    colors: NullboardColors,
    fontFamily: FontFamily,
    enabled: Boolean,
    source: MediaSource,
    onSourceChange: (MediaSource) -> Unit,
    onInsert: (MediaItem) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onSpace: () -> Unit,
    onEnter: () -> Unit,
) {
    val strings = LocalAppStrings.current
    var kind by remember { mutableStateOf(MediaKind.Gif) }
    var text by remember { mutableStateOf("") }
    var debounced by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var loadToken by remember { mutableStateOf(0) }

    LaunchedEffect(text) {
        delay(650)
        debounced = text
    }

    val provider: MediaProvider = remember(source) { MediaProviders.forSource(source) }
    val query = topic ?: debounced

    LaunchedEffect(enabled, provider, kind, query, loadToken) {
        if (!enabled) {
            results = emptyList()
            loading = false
            return@LaunchedEffect
        }
        loading = true
        failed = false
        val outcome = withContext(Dispatchers.IO) {
            runCatching { provider.search(query, kind, 24) }
        }
        if (outcome.isSuccess) {
            results = outcome.getOrThrow()
        } else {
            results = emptyList()
            failed = true
        }
        loading = false
    }

    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MediaTab(strings.mediaGifTab, kind == MediaKind.Gif, colors, fontFamily) {
                kind = MediaKind.Gif
            }
            MediaTab(strings.mediaPhotosTab, kind == MediaKind.Image, colors, fontFamily) {
                kind = MediaKind.Image
            }
            Box(Modifier.weight(1f))
            MediaSource.entries.forEach { option ->
                val selected = option == source
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) colors.accent else Color.Transparent)
                        .clickable { onSourceChange(option) }
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = option.label,
                        color = when {
                            selected && colors.accent.luminance() > 0.5f -> Color.Black
                            selected -> Color.White
                            else -> colors.mutedText
                        },
                        fontFamily = fontFamily,
                        fontSize = 10.sp,
                        maxLines = 1,
                    )
                }
            }
        }

        if (!enabled) {
            Box(
                modifier = Modifier.fillMaxWidth().height(178.dp).padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        strings.mediaEnableFirst,
                        color = colors.mutedText,
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.accent)
                            .clickable { onOpenSettings() }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            strings.mediaOpenSettings,
                            color = Color.White,
                            fontFamily = fontFamily,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.surface)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    value = text,
                    onValueChange = { value ->
                        text = value.take(60)
                        if (value.isNotEmpty()) topic = null
                    },
                    textStyle = TextStyle(
                        color = colors.keyText,
                        fontFamily = fontFamily,
                        fontSize = 13.sp,
                    ),
                    cursorBrush = SolidColor(colors.accent),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        if (text.isEmpty()) {
                            Text(strings.mediaSearchHint, color = colors.mutedText, fontSize = 13.sp)
                        }
                        inner()
                    },
                )
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(TOPICS) { (label, topicQuery) ->
                    val selected = topic == topicQuery
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) colors.accent else colors.surface)
                            .clickable { topic = topicQuery }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            label,
                            color = if (selected) Color.White else colors.keyText,
                            fontFamily = fontFamily,
                            fontSize = 11.sp,
                        )
                    }
                }
            }

            Box(Modifier.fillMaxWidth().height(178.dp).padding(horizontal = 6.dp)) {
                when {
                    loading -> Text(
                        strings.mediaLoading,
                        color = colors.mutedText,
                        fontFamily = fontFamily,
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.Center),
                    )

                    failed -> Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            if (failed) strings.mediaError else strings.mediaEmpty,
                            color = colors.mutedText,
                            fontFamily = fontFamily,
                            fontSize = 12.sp,
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.accent)
                                .clickable { loadToken++ }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(strings.mediaRetry, color = Color.White, fontFamily = fontFamily, fontSize = 12.sp)
                        }
                    }

                    else -> LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxWidth().height(178.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(results, key = { it.source + it.id }) { item ->
                            MediaImage(
                                url = item.previewUrl,
                                modifier = Modifier
                                    .aspectRatio(1.35f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.surface)
                                    .clickable { onInsert(item) },
                            )
                        }
                    }
                }
            }

            Text(
                text = strings.mediaAttribution + " · " + provider.displayName,
                color = colors.mutedText,
                fontFamily = fontFamily,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 3.dp, vertical = 2.dp),
        ) {
            MediaControl("ABC", 1.3f, colors, fontFamily, onBack)
            MediaControl(null, 1.2f, colors, fontFamily, onDelete, icon = NbIcon.Backspace)
            MediaControl("· · ·", 3f, colors, fontFamily, onSpace)
            MediaControl(null, 1.4f, colors, fontFamily, onEnter, icon = NbIcon.Enter)
        }
    }
}

@Composable
private fun MediaTab(
    label: String,
    selected: Boolean,
    colors: NullboardColors,
    fontFamily: FontFamily,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) colors.accent else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            label,
            color = when {
                selected && colors.accent.luminance() > 0.5f -> Color.Black
                selected -> Color.White
                else -> colors.mutedText
            },
            fontFamily = fontFamily,
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun RowScope.MediaControl(
    label: String?,
    weight: Float,
    colors: NullboardColors,
    fontFamily: FontFamily,
    onClick: () -> Unit,
    icon: NbIcon? = null,
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .fillMaxHeight()
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.specialKey)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            NbIconView(icon, colors.specialKeyText, size = 18.dp)
        } else {
            Text(label.orEmpty(), color = colors.specialKeyText, fontFamily = fontFamily, fontSize = 13.sp)
        }
    }
}

private fun Color.luminance(): Float =
    0.2126f * red + 0.7152f * green + 0.0722f * blue

/**
 * Tiny cached image loader built on [ImageDecoder]: animated GIFs play via
 * AnimatedImageDrawable on API 28+, static frames are used below that.
 * (Coil's KMP artifacts are not visible to AGP 9's built-in Kotlin compiler.)
 */
@Composable
private fun MediaImage(url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var drawable by remember(url) { mutableStateOf<android.graphics.drawable.Drawable?>(null) }

    LaunchedEffect(url) {
        val loaded = withContext(Dispatchers.IO) { loadDrawable(context, url) }
        drawable = loaded
        startAnimated(loaded)
    }

    DisposableEffect(url, drawable) {
        onDispose { stopAnimated(drawable) }
    }

    AndroidView(
        factory = { appContext ->
            ImageView(appContext).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
        },
        update = { imageView -> imageView.setImageDrawable(drawable) },
        modifier = modifier,
    )
}

private fun startAnimated(drawable: android.graphics.drawable.Drawable?) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && drawable is AnimatedImageDrawable) {
        drawable.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
        drawable.start()
    }
}

private fun stopAnimated(drawable: android.graphics.drawable.Drawable?) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && drawable is AnimatedImageDrawable) {
        drawable.stop()
    }
}

private fun loadDrawable(context: android.content.Context, url: String): android.graphics.drawable.Drawable? {
    val file = previewCacheFile(context, url)
    if (!file.exists() || file.length() == 0L) {
        val ok = downloadPreview(url, file)
        if (!ok) return null
    }
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(file)
            ImageDecoder.decodeDrawable(source) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return@runCatching null
            android.graphics.drawable.BitmapDrawable(context.resources, bitmap)
        }
    }.getOrNull()
}

private fun previewCacheFile(context: android.content.Context, url: String): File {
    val dir = File(context.cacheDir, "media_previews").apply { mkdirs() }
    val digest = MessageDigest.getInstance("SHA-256").digest(url.toByteArray(Charsets.UTF_8))
    val key = digest.joinToString("") { "%02x".format(it) }.take(32)
    return File(dir, key)
}

private fun downloadPreview(url: String, target: File): Boolean = runCatching {
    val connection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 8000
        readTimeout = 20000
        instanceFollowRedirects = true
        setRequestProperty("User-Agent", "Nullboard keyboard (Android)")
    }
    try {
        if (connection.responseCode !in 200..299) {
            false
        } else {
            val tmp = File(target.parent, target.name + ".part")
            tmp.delete()
            var copied = 0L
            var ok = true
            connection.inputStream.use { input ->
                tmp.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        copied += read
                        if (copied > 10L * 1024 * 1024) {
                            ok = false
                            break
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }
            if (ok && copied > 0 && tmp.renameTo(target)) true else {
                tmp.delete()
                false
            }
        }
    } finally {
        connection.disconnect()
    }
}.getOrDefault(false)
