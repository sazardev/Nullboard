package dev.nullboard.keyboard.ui.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nullboard.keyboard.ai.RewriteAction
import dev.nullboard.keyboard.data.settings.KeyboardSettings
import dev.nullboard.keyboard.ime.KeyboardController
import dev.nullboard.keyboard.ui.components.DotGlyph
import dev.nullboard.keyboard.ui.emoji.EmojiPicker
import dev.nullboard.keyboard.ui.theme.NullboardColors
import dev.nullboard.keyboard.ui.theme.keyboardFontFamily
import dev.nullboard.keyboard.ui.theme.nullboardColors
import kotlinx.coroutines.delay

@Composable
fun KeyboardRoot(controller: KeyboardController) {
    val settings by controller.settings.collectAsState()
    val colors = remember(settings.theme, settings.accent) {
        nullboardColors(settings.theme, settings.accent)
    }
    val fontFamily = remember(settings.font) { keyboardFontFamily(settings.font) }

    LaunchedEffect(controller.message) {
        if (controller.message != null) {
            delay(2600)
            controller.clearMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .navigationBarsPadding(),
    ) {
        TopStrip(controller, settings, colors, fontFamily)

        when (controller.page) {
            SymbolPage.Emoji -> EmojiPicker(
                colors = colors,
                fontFamily = fontFamily,
                recents = controller.emojiRecents,
                onEmoji = controller::commitEmoji,
                onDelete = { controller.onKey(Keys.Backspace) },
                onLetters = { controller.page = SymbolPage.Letters },
                onSpace = { controller.onKey(Keys.Space) },
                onEnter = { controller.onKey(Keys.Enter) },
            )

            else -> KeyboardKeys(controller, settings, colors, fontFamily)
        }
    }
}

@Composable
private fun KeyboardKeys(
    controller: KeyboardController,
    settings: KeyboardSettings,
    colors: NullboardColors,
    fontFamily: FontFamily,
) {
    val rows = when (controller.page) {
        SymbolPage.Letters -> buildList {
            if (settings.numberRow) add(KeyboardLayouts.numberRow())
            addAll(KeyboardLayouts.letters(settings.layout))
        }

        SymbolPage.Symbols1 -> KeyboardLayouts.symbols(secondPage = false)
        SymbolPage.Symbols2 -> KeyboardLayouts.symbols(secondPage = true)
        SymbolPage.Emoji -> emptyList()
    }

    Column(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(settings.keyHeightDp.dp)
                    .padding(horizontal = 3.dp),
            ) {
                row.forEach { key ->
                    KeyView(
                        key = key,
                        settings = settings,
                        colors = colors,
                        shiftActive = controller.shiftActive,
                        listening = controller.listening,
                        onPress = controller::onKey,
                        onLongPress = controller::showVariants,
                        onRepeat = controller::repeatKey,
                        modifier = Modifier
                            .weight(key.weight)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun TopStrip(
    controller: KeyboardController,
    settings: KeyboardSettings,
    colors: NullboardColors,
    fontFamily: FontFamily,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            controller.variantKey != null -> VariantStrip(controller, colors, fontFamily)
            controller.historyVisible -> HistoryStrip(controller, colors, fontFamily)
            controller.aiMenuVisible -> AiStrip(controller, colors, fontFamily)
            else -> SuggestionStrip(controller, colors, fontFamily)
        }
    }
}

@Composable
private fun SuggestionStrip(
    controller: KeyboardController,
    colors: NullboardColors,
    fontFamily: FontFamily,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val status = controller.message
        if (controller.listening || status != null) {
            Text(
                text = status ?: ("🎤 " + controller.voicePartial.ifBlank { "Escuchando…" }),
                color = if (status != null) colors.accent else colors.keyText,
                fontFamily = fontFamily,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
            )
        } else {
            DotGlyph(
                dots = 3,
                active = 1,
                dotSize = 3.dp,
                spacing = 2.dp,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(controller.suggestions) { suggestion ->
                    StripChip(suggestion, colors, fontFamily) {
                        controller.applySuggestion(suggestion)
                    }
                }
            }
        }

        StripIcon("◷", colors, fontFamily) { controller.toggleHistory() }
        StripIcon("✦", colors, fontFamily) { controller.toggleAiMenu() }
    }
}

@Composable
private fun VariantStrip(
    controller: KeyboardController,
    colors: NullboardColors,
    fontFamily: FontFamily,
) {
    val key = controller.variantKey ?: return
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(listOf(key.output) + key.variants) { variant ->
                StripChip(variant, colors, fontFamily) {
                    controller.chooseVariant(variant)
                }
            }
        }
        StripIcon("✕", colors, fontFamily) { controller.dismissVariants() }
    }
}

@Composable
private fun HistoryStrip(
    controller: KeyboardController,
    colors: NullboardColors,
    fontFamily: FontFamily,
) {
    val entries by controller.historyEntries.collectAsState()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item {
                if (!controller.clipboardText.isNullOrBlank()) {
                    StripChip("📋 Pegar", colors, fontFamily) {
                        controller.pasteClipboard()
                    }
                }
            }
            items(entries, key = { it.id }) { entry ->
                StripChip(entry.text.take(28), colors, fontFamily) {
                    controller.insertHistory(entry.text)
                }
            }
            if (entries.isEmpty() && controller.clipboardText.isNullOrBlank()) {
                item {
                    Text(
                        "Historial vacío",
                        color = colors.mutedText,
                        fontFamily = fontFamily,
                        fontSize = 12.sp,
                    )
                }
            }
        }
        StripIcon("🗑", colors, fontFamily) { controller.clearHistory() }
        StripIcon("✕", colors, fontFamily) { controller.toggleHistory() }
    }
}

@Composable
private fun AiStrip(
    controller: KeyboardController,
    colors: NullboardColors,
    fontFamily: FontFamily,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(RewriteAction.entries.toList()) { action ->
                StripChip(action.label, colors, fontFamily) {
                    controller.applyRewrite(action)
                }
            }
        }
        StripIcon("✕", colors, fontFamily) { controller.closeAiMenu() }
    }
}

@Composable
private fun StripChip(
    text: String,
    colors: NullboardColors,
    fontFamily: FontFamily,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, colors.border, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            color = colors.keyText,
            fontFamily = fontFamily,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StripIcon(
    glyph: String,
    colors: NullboardColors,
    fontFamily: FontFamily,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, color = colors.mutedText, fontFamily = fontFamily, fontSize = 15.sp)
    }
}
