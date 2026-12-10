package dev.nullboard.keyboard.ui.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nullboard.keyboard.ai.RewriteAction
import dev.nullboard.keyboard.ai.SwipeDecoder
import dev.nullboard.keyboard.data.settings.KeyboardMode
import dev.nullboard.keyboard.data.settings.KeyboardSettings
import dev.nullboard.keyboard.data.settings.InputLanguage
import dev.nullboard.keyboard.data.settings.TabletLayout
import dev.nullboard.keyboard.ime.KeyboardController
import dev.nullboard.keyboard.ui.components.DotGlyph
import dev.nullboard.keyboard.ui.components.NbIcon
import dev.nullboard.keyboard.ui.components.NbIconView
import dev.nullboard.keyboard.ui.emoji.EmojiPicker
import dev.nullboard.keyboard.ui.media.MediaPicker
import dev.nullboard.keyboard.ui.localization.AppStrings
import dev.nullboard.keyboard.ui.localization.LocalAppStrings
import java.util.Locale
import dev.nullboard.keyboard.ui.handwriting.HandwritingPad
import dev.nullboard.keyboard.ui.theme.NullboardColors
import dev.nullboard.keyboard.ui.theme.keyboardFontFamily
import dev.nullboard.keyboard.ui.theme.nullboardColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val TABLET_MIN_WIDTH_DP = 600
private val TabletMaxWidth = 840.dp
private val SplitMaxWidth = 1000.dp

@Composable
fun KeyboardRoot(controller: KeyboardController, systemLocale: Locale = Locale.getDefault()) {
    val settings by controller.settings.collectAsState()
    val inkTemplates by controller.inkTemplateEntries.collectAsState()
    val emojiRecents by controller.emojiRecents.collectAsState()
    val colors = remember(settings.theme, settings.accent) {
        nullboardColors(settings.theme, settings.accent)
    }
    val fontFamily = remember(settings.font) { keyboardFontFamily(settings.font) }
    val isTablet = LocalConfiguration.current.screenWidthDp >= TABLET_MIN_WIDTH_DP

    LaunchedEffect(controller.message) {
        if (controller.message != null) {
            delay(2600)
            controller.clearMessage()
        }
    }

    val strings = remember(settings.uiLanguage, systemLocale) {
        AppStrings.resolve(settings.uiLanguage, systemLocale)
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .navigationBarsPadding(),
    ) {
        // On tablets the keyboard stays centered and thumb-reachable instead of
        // stretching keys across the whole display.
        val baseWidth = when {
            !isTablet -> maxWidth
            settings.tabletLayout == TabletLayout.Wide -> maxWidth
            settings.tabletLayout == TabletLayout.Split -> minOf(maxWidth, SplitMaxWidth)
            else -> minOf(maxWidth, TabletMaxWidth)
        }

        Box(Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(baseWidth)
                    .align(Alignment.BottomCenter),
            ) {
                val mode = settings.keyboardMode
                val innerWidth = if (mode == KeyboardMode.Standard) {
                    baseWidth
                } else {
                    baseWidth * (settings.keyboardWidthPercent / 100f)
                }
                val innerAlignment = when (mode) {
                    KeyboardMode.OneHandLeft -> Alignment.BottomStart
                    KeyboardMode.OneHandRight -> Alignment.BottomEnd
                    else -> Alignment.BottomCenter
                }
                val density = LocalDensity.current
                val maxOffsetPx = with(density) { (baseWidth - innerWidth).toPx() / 2f }
                var dragOffset by remember(mode) { mutableFloatStateOf(0f) }
                val clampedOffset = dragOffset.coerceIn(-maxOffsetPx, maxOffsetPx)

                Column(
                    modifier = Modifier
                        .width(innerWidth)
                        .align(innerAlignment)
                        .offset {
                            IntOffset(
                                x = if (mode == KeyboardMode.Floating) clampedOffset.roundToInt() else 0,
                                y = 0,
                            )
                        }
                        .then(
                            if (mode == KeyboardMode.Floating) {
                                Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(colors.surface)
                                    .padding(horizontal = 2.dp)
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    if (mode == KeyboardMode.Floating) {
                        FloatingHandle(colors) { delta ->
                            dragOffset = (dragOffset + delta).coerceIn(-maxOffsetPx, maxOffsetPx)
                        }
                    }
                    TopStrip(controller, settings, colors, fontFamily)

                    when {
                        controller.handwritingVisible -> HandwritingPad(
                            colors = colors,
                            fontFamily = fontFamily,
                            language = settings.inputLanguage,
                            templates = inkTemplates,
                            onInsert = controller::commit,
                            onLearn = controller::learnInk,
                        )

                        controller.page == SymbolPage.Emoji -> EmojiPicker(
                            colors = colors,
                            fontFamily = fontFamily,
                            recents = emojiRecents,
                            suggested = controller.emojiSuggestions,
                            onEmoji = controller::commitEmoji,
                            onDelete = { controller.onKey(Keys.Backspace) },
                            onLetters = { controller.page = SymbolPage.Letters },
                            onSpace = { controller.onKey(Keys.Space) },
                            onEnter = { controller.onKey(Keys.Enter) },
                            onMedia = { controller.page = SymbolPage.Media },
                        )

                        controller.page == SymbolPage.Media -> MediaPicker(
                            colors = colors,
                            fontFamily = fontFamily,
                            enabled = settings.mediaOnlineEnabled,
                            source = settings.mediaSource,
                            onSourceChange = controller::setMediaSource,
                            onInsert = controller::insertMedia,
                            onOpenSettings = controller::openSettings,
                            onBack = { controller.page = SymbolPage.Emoji },
                            onDelete = { controller.onKey(Keys.Backspace) },
                            onSpace = { controller.onKey(Keys.Space) },
                            onEnter = { controller.onKey(Keys.Enter) },
                        )

                        else -> KeyboardKeys(
                            controller = controller,
                            settings = settings,
                            colors = colors,
                            isTablet = isTablet,
                        )
                    }
                    if (mode == KeyboardMode.Floating) Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
    }
}

/** Drag handle for the floating keyboard; horizontal movement only. */
@Composable
private fun FloatingHandle(colors: NullboardColors, onDrag: (Float) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .width(36.dp)
                .height(3.dp)
                .background(colors.mutedText.copy(alpha = 0.6f), RoundedCornerShape(2.dp)),
        )
    }
}

@Composable
private fun KeyboardKeys(
    controller: KeyboardController,
    settings: KeyboardSettings,
    colors: NullboardColors,
    isTablet: Boolean,
) {
    // Layouts are static per page/language: rebuild only when they change,
    // not on every keystroke-driven recomposition.
    val rows = remember(
        controller.page,
        settings.inputLanguage,
        settings.layout,
        settings.numberRow,
    ) {
        when (controller.page) {
            SymbolPage.Letters -> when (settings.inputLanguage) {
                InputLanguage.Japanese -> KeyboardLayouts.kana()
                InputLanguage.Korean -> KeyboardLayouts.hangul()
                else -> buildList {
                    if (settings.numberRow) add(KeyboardLayouts.numberRow())
                    addAll(KeyboardLayouts.letters(settings.layout, settings.inputLanguage))
                }
            }

            SymbolPage.Symbols1 -> KeyboardLayouts.symbols(secondPage = false)
            SymbolPage.Symbols2 -> KeyboardLayouts.symbols(secondPage = true)
            SymbolPage.Emoji, SymbolPage.Media -> emptyList()
        }
    }
    val split = isTablet &&
        settings.tabletLayout == TabletLayout.Split &&
        rows.size > 1
    var containerWidth by remember { mutableFloatStateOf(0f) }
    var swipePath by remember { mutableStateOf<List<Offset>>(emptyList()) }
    val swipeEnabled = settings.swipeTyping &&
        !split &&
        settings.inputLanguage != InputLanguage.Chinese &&
        settings.inputLanguage != InputLanguage.Korean

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { containerWidth = it.width.toFloat() }
            .then(
                if (swipeEnabled) {
                    Modifier.pointerInput(rows, settings.keyHeightDp) {
                        val rowHeight = settings.keyHeightDp.dp.toPx()
                        val rowPadding = 3.dp.toPx()
                        awaitEachGesture {
                            val down = awaitFirstDown(
                                requireUnconsumed = false,
                                pass = PointerEventPass.Initial,
                            )
                            val startKey = keyAt(down.position, containerWidth, rows, rowHeight, rowPadding)
                                ?: return@awaitEachGesture
                            if (startKey.type != KeyType.Character) return@awaitEachGesture
                            val firstChar = startKey.output.firstOrNull()?.lowercaseChar()
                                ?: return@awaitEachGesture

                            val visited = mutableListOf(firstChar)
                            val path = mutableListOf(down.position)
                            var swiping = false

                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (change.positionChanged()) {
                                    path.add(change.position)
                                    if (!swiping &&
                                        (change.position - down.position).getDistance() >
                                        viewConfiguration.touchSlop
                                    ) {
                                        swiping = true
                                        controller.beginSwipe()
                                    }
                                    if (swiping) {
                                        // Consume so the keys under the finger
                                        // never treat the drag as a tap.
                                        change.consume()
                                        val key = keyAt(
                                            change.position,
                                            containerWidth,
                                            rows,
                                            rowHeight,
                                            rowPadding,
                                        )
                                        if (key?.type == KeyType.Character) {
                                            val ch = key.output.firstOrNull()?.lowercaseChar()
                                            if (ch != null && ch != visited.last()) visited.add(ch)
                                        }
                                        swipePath = path.toList()
                                    }
                                }
                                if (change.changedToUp()) break
                            }

                            if (swiping) {
                                val word = SwipeDecoder
                                    .decode(visited, controller.swipeCandidates())
                                    .firstOrNull()
                                if (word != null) {
                                    controller.finishSwipe(word)
                                } else {
                                    controller.cancelSwipe()
                                }
                            }
                            swipePath = emptyList()
                        }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        Column(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
            rows.forEachIndexed { index, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(settings.keyHeightDp.dp)
                        .padding(horizontal = 3.dp),
                ) {
                    val bottomRow = index == rows.lastIndex
                    if (split && !bottomRow) {
                        val left = row.take((row.size + 1) / 2)
                        val right = row.drop(left.size)
                        left.forEach { KeyCell(it, controller, settings, colors) }
                        Spacer(Modifier.weight(0.8f))
                        right.forEach { KeyCell(it, controller, settings, colors) }
                    } else {
                        row.forEach { KeyCell(it, controller, settings, colors) }
                    }
                }
            }
        }

        if (swipePath.size > 1) {
            Canvas(Modifier.matchParentSize()) {
                val stroke = 5.dp.toPx()
                for (i in 1 until swipePath.size) {
                    drawLine(
                        color = colors.accent.copy(alpha = 0.55f),
                        start = swipePath[i - 1],
                        end = swipePath[i],
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

/**
 * Key under a local touch position, from the same weights the Row lays out.
 * Returns null outside the keyboard.
 */
private fun keyAt(
    position: Offset,
    width: Float,
    rows: List<List<KeyDef>>,
    rowHeight: Float,
    rowPadding: Float,
): KeyDef? {
    if (width <= 0f || rowHeight <= 0f) return null
    val row = rows.getOrNull((position.y / rowHeight).toInt()) ?: return null
    val totalWeight = row.sumOf { it.weight.toDouble() }.toFloat()
    if (totalWeight <= 0f) return null
    val contentWidth = width - rowPadding * 2
    var x = rowPadding
    for (key in row) {
        val keyWidth = contentWidth * key.weight / totalWeight
        if (position.x in x..(x + keyWidth)) return key
        x += keyWidth
    }
    return null
}

@Composable
private fun RowScope.KeyCell(
    key: KeyDef,
    controller: KeyboardController,
    settings: KeyboardSettings,
    colors: NullboardColors,
) {
    // Stable callbacks keep KeyView skippable when only its label state changes.
    val onPress = remember(controller) { controller::onKey }
    val onLongPress = remember(controller) { controller::showVariants }
    val onRepeat = remember(controller) { controller::repeatKey }
    val onCursorMove = remember(controller) { controller::moveCursor }
    val onDeleteWord = remember(controller) { controller::deleteWord }
    KeyView(
        key = key,
        settings = settings,
        colors = colors,
        shiftActive = controller.shiftActive,
        listening = controller.listening,
        onPress = onPress,
        onLongPress = onLongPress,
        onRepeat = onRepeat,
        modifier = Modifier
            .weight(key.weight)
            .fillMaxHeight(),
        onCursorMove = onCursorMove,
        onDeleteWord = onDeleteWord,
    )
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
            else -> SuggestionStrip(controller, colors, fontFamily, settings.incognito)
        }
    }
}

@Composable
private fun SuggestionStrip(
    controller: KeyboardController,
    colors: NullboardColors,
    fontFamily: FontFamily,
    incognito: Boolean,
) {
    val strings = LocalAppStrings.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val status = controller.message
        if (controller.listening || status != null) {
            Text(
                text = status ?: controller.voicePartial.ifBlank { strings.listening },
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
            if (incognito) {
                Text(
                    text = "⊘",
                    color = colors.accent,
                    fontFamily = fontFamily,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            } else {
                DotGlyph(
                    dots = 3,
                    active = 1,
                    dotSize = 3.dp,
                    spacing = 2.dp,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(controller.emojiSuggestions, key = { "emoji-$it" }) { emoji ->
                    StripChip(emoji, colors, fontFamily) {
                        controller.commitEmoji(emoji)
                    }
                }
                items(controller.suggestions) { suggestion ->
                    StripChip(suggestion, colors, fontFamily) {
                        controller.applySuggestion(suggestion)
                    }
                }
            }
        }

        StripIcon(NbIcon.Pencil, colors, active = controller.handwritingVisible) {
            controller.toggleHandwriting()
        }
        StripIcon(NbIcon.History, colors) { controller.toggleHistory() }
        StripIcon(NbIcon.Sparkle, colors) { controller.toggleAiMenu() }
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
        StripIcon(NbIcon.Close, colors) { controller.dismissVariants() }
    }
}

@Composable
private fun HistoryStrip(
    controller: KeyboardController,
    colors: NullboardColors,
    fontFamily: FontFamily,
) {
    val strings = LocalAppStrings.current
    val entries by controller.historyEntries.collectAsState()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item {
                if (!controller.clipboardText.isNullOrBlank()) {
                    StripChip(strings.paste, colors, fontFamily, leadingIcon = NbIcon.Clipboard) {
                        controller.pasteClipboard()
                    }
                }
            }
            item {
                if (!controller.clipboardText.isNullOrBlank()) {
                    StripChip(strings.saveClip, colors, fontFamily, leadingIcon = NbIcon.Clipboard) {
                        controller.saveCurrentClipboard()
                    }
                }
            }
            items(entries, key = { it.id }) { entry ->
                StripChip(
                    text = (if (entry.pinned) "📌 " else "") + entry.text.take(28),
                    colors = colors,
                    fontFamily = fontFamily,
                    onClick = { controller.insertHistory(entry.text) },
                    // Long-press pins/unpins (saved clips survive the limit);
                    // the trash icon clears the whole strip.
                    onLongClick = { controller.togglePinHistory(entry.id) },
                )
            }
            if (entries.isEmpty() && controller.clipboardText.isNullOrBlank()) {
                item {
                    Text(
                        strings.historyEmpty,
                        color = colors.mutedText,
                        fontFamily = fontFamily,
                        fontSize = 12.sp,
                    )
                }
            }
        }
        StripIcon(NbIcon.Trash, colors) { controller.clearHistory() }
        StripIcon(NbIcon.Close, colors) { controller.toggleHistory() }
    }
}

@Composable
private fun AiStrip(
    controller: KeyboardController,
    colors: NullboardColors,
    fontFamily: FontFamily,
) {
    val strings = LocalAppStrings.current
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
            item { StripChip(strings.copy, colors, fontFamily) { controller.copySelectionOrWord() } }
            item { StripChip(strings.cut, colors, fontFamily) { controller.cutSelection() } }
            item { StripChip(strings.paste, colors, fontFamily) { controller.pasteClipboard() } }
            item { StripChip(strings.selectAll, colors, fontFamily) { controller.selectAll() } }
            item { StripChip(strings.remember, colors, fontFamily) { controller.rememberSelectionAsClip() } }
            item { StripChip(strings.saveClip, colors, fontFamily) { controller.saveCurrentClipboard() } }
            item { StripChip(strings.translate, colors, fontFamily) { controller.translateText() } }
            item { StripChip(strings.listen, colors, fontFamily) { controller.speakLastText() } }
        }
        StripIcon(NbIcon.Close, colors) { controller.closeAiMenu() }
    }
}

@Composable
private fun StripChip(
    text: String,
    colors: NullboardColors,
    fontFamily: FontFamily,
    leadingIcon: NbIcon? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .pointerInput(onClick, onLongClick) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = onLongClick?.let { action -> { _ -> action() } },
                )
            }
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            NbIconView(leadingIcon, colors.keyText.copy(alpha = 0.8f), size = 13.dp)
            Spacer(Modifier.width(5.dp))
        }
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
    icon: NbIcon,
    colors: NullboardColors,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        NbIconView(
            icon = icon,
            tint = if (active) colors.accent else colors.keyText.copy(alpha = 0.85f),
            size = 16.dp,
        )
    }
}
