package dev.nullboard.keyboard.ui.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nullboard.keyboard.data.settings.KeyboardSettings
import dev.nullboard.keyboard.ui.components.NbIcon
import dev.nullboard.keyboard.ui.components.NbIconView
import dev.nullboard.keyboard.ui.theme.NullboardColors
import dev.nullboard.keyboard.ui.theme.keyShape
import dev.nullboard.keyboard.ui.theme.keyboardFontFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs

private val CursorStep = 10.dp
private val WordDeleteStep = 20.dp

@Composable
fun KeyView(
    key: KeyDef,
    settings: KeyboardSettings,
    colors: NullboardColors,
    shiftActive: Boolean,
    listening: Boolean,
    onPress: (KeyDef) -> Unit,
    onLongPress: (KeyDef) -> Unit,
    onRepeat: (KeyDef) -> Unit,
    modifier: Modifier = Modifier,
    onCursorMove: (Int) -> Unit = {},
    onDeleteWord: () -> Unit = {},
) {
    val shape = keyShape(settings.keyShape)
    val fontFamily = keyboardFontFamily(settings.font)
    val isSpecial = key.type != KeyType.Character
    var pressed by remember(key) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var repeatJob by remember(key) { mutableStateOf<Job?>(null) }

    val background = when {
        key.type == KeyType.Enter -> colors.accent
        pressed -> colors.keyPressed
        isSpecial -> colors.specialKey
        else -> colors.key
    }
    val contentColor = when {
        key.type == KeyType.Enter -> if (colors.accent.luminance() > 0.5f) Color.Black else Color.White
        key.type == KeyType.Shift && shiftActive -> colors.accent
        key.type == KeyType.Voice && listening -> colors.accent
        isSpecial -> colors.specialKeyText
        else -> colors.keyText
    }
    val label = when (key.type) {
        KeyType.Character -> when {
            shiftActive && key.shiftOutput != null -> key.shiftOutput
            shiftActive -> key.displayLabel.uppercase()
            else -> key.displayLabel
        }

        KeyType.Shift -> if (shiftActive) "⇪" else "⇧"
        else -> key.displayLabel
    }
    val fontSize = when {
        key.type == KeyType.Character -> settings.fontSizeSp.sp
        key.type == KeyType.Space -> 14.sp
        else -> (settings.fontSizeSp - 3).coerceAtLeast(12).sp
    }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "keyScale",
    )

    val gestureModifier = when (key.type) {
        // Space becomes a cursor trackpad when dragged, a space when tapped.
        KeyType.Space -> Modifier.pointerInput(key) {
            awaitEachGesture {
                val down = awaitFirstDown()
                down.consume()
                pressed = true
                var dragged = false
                var lastX = down.position.x
                var accumulated = 0f
                val step = CursorStep.toPx()

                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (change.positionChanged()) {
                        val dx = change.position.x - lastX
                        lastX = change.position.x
                        if (!dragged &&
                            abs(change.position.x - down.position.x) > viewConfiguration.touchSlop
                        ) {
                            dragged = true
                        }
                        if (dragged) {
                            accumulated += dx
                            while (accumulated >= step) {
                                onCursorMove(1)
                                accumulated -= step
                            }
                            while (accumulated <= -step) {
                                onCursorMove(-1)
                                accumulated += step
                            }
                            change.consume()
                        }
                    }
                    if (change.changedToUp()) break
                }
                pressed = false
                if (!dragged) onPress(key)
            }
        }

        // Backspace deletes on press and repeats; dragging left deletes words.
        KeyType.Backspace -> Modifier.pointerInput(key) {
            awaitEachGesture {
                val down = awaitFirstDown()
                down.consume()
                pressed = true
                onPress(key)

                var wordMode = false
                var lastX = down.position.x
                var accumulated = 0f
                val step = WordDeleteStep.toPx()
                val repeat = scope.launch {
                    delay(420)
                    while (isActive) {
                        onRepeat(key)
                        delay(55)
                    }
                }

                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (change.positionChanged()) {
                        val dx = change.position.x - lastX
                        lastX = change.position.x
                        if (!wordMode &&
                            abs(change.position.x - down.position.x) > viewConfiguration.touchSlop
                        ) {
                            wordMode = true
                            repeat.cancel()
                        }
                        if (wordMode) {
                            accumulated -= dx
                            while (accumulated >= step) {
                                onDeleteWord()
                                accumulated -= step
                            }
                            change.consume()
                        }
                    }
                    if (change.changedToUp()) break
                }
                repeat.cancel()
                pressed = false
            }
        }

        else -> Modifier.pointerInput(key, settings.keyHeightDp) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    onPress(key)
                    if (key.type == KeyType.ArrowLeft || key.type == KeyType.ArrowRight) {
                        repeatJob = scope.launch {
                            delay(420)
                            while (isActive) {
                                onRepeat(key)
                                delay(55)
                            }
                        }
                    }
                    tryAwaitRelease()
                    pressed = false
                    repeatJob?.cancel()
                    repeatJob = null
                },
                onLongPress = { onLongPress(key) },
            )
        }
    }

    Box(
        modifier = modifier
            .padding(horizontal = settings.keySpacingDp.dp, vertical = 2.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(background)
            .then(
                if (settings.showKeyBorders && key.type != KeyType.Enter) {
                    Modifier.border(
                        1.dp,
                        if (pressed) colors.accent else colors.border.copy(alpha = 0.55f),
                        shape,
                    )
                } else {
                    Modifier
                },
            )
            .then(gestureModifier),
        contentAlignment = Alignment.Center,
    ) {
        when (key.type) {
            KeyType.Emoji -> NbIconView(
                icon = NbIcon.Smiley,
                tint = contentColor,
                size = 20.dp,
                contentDescription = "Emoji",
            )

            KeyType.Voice -> NbIconView(
                icon = NbIcon.Mic,
                tint = contentColor,
                size = 19.dp,
                contentDescription = "Dictado por voz",
            )

            KeyType.Backspace -> NbIconView(
                icon = NbIcon.Backspace,
                tint = contentColor,
                size = 21.dp,
                contentDescription = "Borrar",
            )

            KeyType.Enter -> NbIconView(
                icon = NbIcon.Enter,
                tint = contentColor,
                size = 19.dp,
                contentDescription = "Intro",
            )

            KeyType.Shift -> NbIconView(
                icon = if (shiftActive) NbIcon.CapsLock else NbIcon.Shift,
                tint = contentColor,
                size = 18.dp,
                contentDescription = "Mayúsculas",
            )

            else -> Text(
                text = label,
                color = contentColor,
                fontFamily = fontFamily,
                fontSize = fontSize,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
        }
    }
}
