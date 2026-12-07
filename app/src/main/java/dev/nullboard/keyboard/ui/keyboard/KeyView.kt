package dev.nullboard.keyboard.ui.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nullboard.keyboard.data.settings.KeyboardSettings
import dev.nullboard.keyboard.ui.theme.NullboardColors
import dev.nullboard.keyboard.ui.theme.keyShape
import dev.nullboard.keyboard.ui.theme.keyboardFontFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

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
        KeyType.Character -> if (shiftActive) key.displayLabel.uppercase() else key.displayLabel
        KeyType.Shift -> if (shiftActive) "⇪" else "⇧"
        else -> key.displayLabel
    }
    val fontSize = when {
        key.type == KeyType.Character -> settings.fontSizeSp.sp
        key.type == KeyType.Space -> 14.sp
        else -> (settings.fontSizeSp - 3).coerceAtLeast(12).sp
    }

    Box(
        modifier = modifier
            .padding(horizontal = 2.dp, vertical = 3.dp)
            .clip(shape)
            .background(background)
            .then(
                if (settings.showKeyBorders && key.type != KeyType.Enter) {
                    Modifier.border(1.dp, if (pressed) colors.accent else colors.border, shape)
                } else {
                    Modifier
                },
            )
            .pointerInput(key, settings.keyHeightDp) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onPress(key)
                        if (key.type == KeyType.Backspace || key.type == KeyType.ArrowLeft || key.type == KeyType.ArrowRight) {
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
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = contentColor,
            fontFamily = fontFamily,
            fontSize = fontSize,
            fontWeight = if (key.type == KeyType.Enter) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}
