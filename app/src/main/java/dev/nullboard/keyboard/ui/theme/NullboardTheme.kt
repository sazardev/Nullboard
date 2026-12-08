package dev.nullboard.keyboard.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import dev.nullboard.keyboard.data.settings.AccentColor
import dev.nullboard.keyboard.data.settings.KeyShape
import dev.nullboard.keyboard.data.settings.KeyboardFont
import dev.nullboard.keyboard.data.settings.KeyboardSettings
import dev.nullboard.keyboard.data.settings.KeyboardTheme

data class NullboardColors(
    val background: Color,
    val surface: Color,
    val key: Color,
    val keyPressed: Color,
    val keyText: Color,
    val specialKey: Color,
    val specialKeyText: Color,
    val accent: Color,
    val border: Color,
    val mutedText: Color,
)

fun accentColor(accent: AccentColor): Color = Color(accent.argb)

fun nullboardColors(theme: KeyboardTheme, accent: AccentColor): NullboardColors {
    val accentColor = accentColor(accent)
    return when (theme) {
        KeyboardTheme.MonoDark -> NullboardColors(
            background = Color(0xFF0B0B0B),
            surface = Color(0xFF111111),
            key = Color(0xFF1A1A1A),
            keyPressed = Color(0xFF2C2C2C),
            keyText = Color(0xFFF2F2F2),
            specialKey = Color(0xFF141414),
            specialKeyText = Color(0xFFE0E0E0),
            accent = accentColor,
            border = Color(0xFF2A2A2A),
            mutedText = Color(0xFF9E9E9E),
        )

        KeyboardTheme.MonoLight -> NullboardColors(
            background = Color(0xFFEDEDED),
            surface = Color(0xFFF7F7F7),
            key = Color(0xFFFFFFFF),
            keyPressed = Color(0xFFDCDCDC),
            keyText = Color(0xFF0B0B0B),
            specialKey = Color(0xFFE3E3E3),
            specialKeyText = Color(0xFF3D3D3D),
            accent = accentColor,
            border = Color(0xFFD2D2D2),
            mutedText = Color(0xFF626262),
        )

        KeyboardTheme.Paper -> NullboardColors(
            background = Color(0xFFF2EEE6),
            surface = Color(0xFFFAF7F1),
            key = Color(0xFFFFFDF8),
            keyPressed = Color(0xFFE8E1D5),
            keyText = Color(0xFF1B1916),
            specialKey = Color(0xFFEDE6DA),
            specialKeyText = Color(0xFF514A3F),
            accent = accentColor,
            border = Color(0xFFDED5C6),
            mutedText = Color(0xFF6E6557),
        )

        KeyboardTheme.Contrast -> NullboardColors(
            background = Color(0xFF000000),
            surface = Color(0xFF000000),
            key = Color(0xFF000000),
            keyPressed = Color(0xFF333333),
            keyText = Color(0xFFFFFFFF),
            specialKey = Color(0xFF000000),
            specialKeyText = Color(0xFFFFFFFF),
            accent = accentColor,
            border = Color(0xFFFFFFFF),
            mutedText = Color(0xFFCCCCCC),
        )
    }
}

val LocalNullboardColors = staticCompositionLocalOf {
    nullboardColors(KeyboardTheme.MonoDark, AccentColor.NothingRed)
}

/** Resolves the manual theme or follows the system dark mode. */
@Composable
fun effectiveKeyboardTheme(settings: KeyboardSettings): KeyboardTheme =
    if (settings.followSystemTheme) {
        if (isSystemInDarkTheme()) KeyboardTheme.MonoDark else KeyboardTheme.MonoLight
    } else {
        settings.theme
    }

fun keyShape(shape: KeyShape): Shape = when (shape) {
    KeyShape.Squircle -> RoundedCornerShape(10.dp)
    KeyShape.Rounded -> RoundedCornerShape(percent = 50)
    KeyShape.Square -> RoundedCornerShape(4.dp)
}

fun keyboardFontFamily(font: KeyboardFont): FontFamily = when (font) {
    KeyboardFont.Mono -> FontFamily.Monospace
    KeyboardFont.Sans -> FontFamily.SansSerif
    KeyboardFont.Serif -> FontFamily.Serif
    KeyboardFont.Cursive -> FontFamily.Cursive
}

@Composable
fun NullboardTheme(
    theme: KeyboardTheme = KeyboardTheme.MonoDark,
    accent: AccentColor = AccentColor.NothingRed,
    content: @Composable () -> Unit,
) {
    val colors = remember(theme, accent) { nullboardColors(theme, accent) }
    val scheme = remember(colors, theme) {
        val onAccent = if (colors.accent.luminance() > 0.5f) Color.Black else Color.White
        if (theme.isLight) {
            lightColorScheme(
                primary = colors.accent,
                onPrimary = onAccent,
                background = colors.background,
                onBackground = colors.keyText,
                surface = colors.surface,
                onSurface = colors.keyText,
                surfaceVariant = colors.key,
                onSurfaceVariant = colors.mutedText,
                outline = colors.border,
            )
        } else {
            darkColorScheme(
                primary = colors.accent,
                onPrimary = onAccent,
                background = colors.background,
                onBackground = colors.keyText,
                surface = colors.surface,
                onSurface = colors.keyText,
                surfaceVariant = colors.key,
                onSurfaceVariant = colors.mutedText,
                outline = colors.border,
            )
        }
    }

    CompositionLocalProvider(LocalNullboardColors provides colors) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
