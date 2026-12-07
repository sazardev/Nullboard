package dev.nullboard.keyboard.ui.settings

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nullboard.keyboard.data.history.HistoryRepository
import dev.nullboard.keyboard.data.settings.AccentColor
import dev.nullboard.keyboard.data.settings.AiEngineChoice
import dev.nullboard.keyboard.data.settings.KeyShape
import dev.nullboard.keyboard.data.settings.KeyboardFont
import dev.nullboard.keyboard.data.settings.KeyboardLayout
import dev.nullboard.keyboard.data.settings.KeyboardTheme
import dev.nullboard.keyboard.data.settings.SettingsRepository
import dev.nullboard.keyboard.data.settings.VoiceEngineChoice
import dev.nullboard.keyboard.ui.components.AccentRow
import dev.nullboard.keyboard.ui.components.ActionRow
import dev.nullboard.keyboard.ui.components.ChoiceRow
import dev.nullboard.keyboard.ui.components.DotGlyph
import dev.nullboard.keyboard.ui.components.InfoNote
import dev.nullboard.keyboard.ui.components.SettingsGroup
import dev.nullboard.keyboard.ui.components.SliderRow
import dev.nullboard.keyboard.ui.components.ToggleRow
import dev.nullboard.keyboard.ui.theme.LocalNullboardColors
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository,
    historyRepository: HistoryRepository,
    micGranted: Boolean,
    onRequestMicPermission: () -> Unit,
) {
    val settings by settingsRepository.settings.collectAsState()
    val history by historyRepository.entries.collectAsState()
    val colors = LocalNullboardColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 48.dp),
    ) {
        item {
            Header()
            Spacer(Modifier.height(18.dp))
            SetupCard(micGranted = micGranted, onRequestMicPermission = onRequestMicPermission)
        }

        item {
            SettingsGroup("Apariencia") {
                ChoiceRow(
                    title = "Tema",
                    options = KeyboardTheme.entries.map { it.label },
                    selectedIndex = KeyboardTheme.entries.indexOf(settings.theme),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(theme = KeyboardTheme.entries[index]) }
                    },
                )
                AccentRow(
                    title = "Acento",
                    selected = settings.accent,
                    onSelect = { accent -> settingsRepository.update { it.copy(accent = accent) } },
                )
                ChoiceRow(
                    title = "Forma de tecla",
                    options = KeyShape.entries.map { it.label },
                    selectedIndex = KeyShape.entries.indexOf(settings.keyShape),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(keyShape = KeyShape.entries[index]) }
                    },
                )
                SliderRow(
                    title = "Altura de tecla",
                    valueLabel = "${settings.keyHeightDp} dp",
                    value = settings.keyHeightDp.toFloat(),
                    range = 40f..72f,
                    steps = 15,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(keyHeightDp = value.roundToInt()) }
                    },
                )
                ToggleRow(
                    title = "Fila de números",
                    checked = settings.numberRow,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(numberRow = checked) }
                    },
                )
                ToggleRow(
                    title = "Bordes de tecla",
                    checked = settings.showKeyBorders,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(showKeyBorders = checked) }
                    },
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup("Tipografía") {
                ChoiceRow(
                    title = "Fuente",
                    options = KeyboardFont.entries.map { it.label },
                    selectedIndex = KeyboardFont.entries.indexOf(settings.font),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(font = KeyboardFont.entries[index]) }
                    },
                )
                SliderRow(
                    title = "Tamaño de letra",
                    valueLabel = "${settings.fontSizeSp} sp",
                    value = settings.fontSizeSp.toFloat(),
                    range = 14f..28f,
                    steps = 13,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(fontSizeSp = value.roundToInt()) }
                    },
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup("Sonido y vibración") {
                ToggleRow(
                    title = "Sonido de tecla",
                    checked = settings.keySound,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(keySound = checked) }
                    },
                )
                SliderRow(
                    title = "Volumen",
                    valueLabel = "${settings.soundVolume}%",
                    value = settings.soundVolume.toFloat(),
                    range = 0f..100f,
                    steps = 19,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(soundVolume = value.roundToInt()) }
                    },
                )
                ToggleRow(
                    title = "Vibración",
                    checked = settings.haptics,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(haptics = checked) }
                    },
                )
                SliderRow(
                    title = "Intensidad",
                    valueLabel = "${settings.hapticStrength}%",
                    value = settings.hapticStrength.toFloat(),
                    range = 0f..100f,
                    steps = 19,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(hapticStrength = value.roundToInt()) }
                    },
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup("Escritura") {
                ChoiceRow(
                    title = "Distribución",
                    options = KeyboardLayout.entries.map { it.label },
                    selectedIndex = KeyboardLayout.entries.indexOf(settings.layout),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(layout = KeyboardLayout.entries[index]) }
                    },
                )
                ToggleRow(
                    title = "Sugerencias",
                    checked = settings.showSuggestions,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(showSuggestions = checked) }
                    },
                )
                ToggleRow(
                    title = "Autocapitalizar",
                    checked = settings.autoCapitalize,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(autoCapitalize = checked) }
                    },
                )
                ToggleRow(
                    title = "Doble espacio → punto",
                    checked = settings.doubleSpacePeriod,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(doubleSpacePeriod = checked) }
                    },
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup("Historial y portapapeles") {
                ToggleRow(
                    title = "Guardar historial de escritura",
                    subtitle = "Solo en el almacenamiento privado de la app",
                    checked = settings.keepHistory,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(keepHistory = checked) }
                    },
                )
                ToggleRow(
                    title = "Leer portapapeles",
                    checked = settings.clipboardHistory,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(clipboardHistory = checked) }
                    },
                )
                SliderRow(
                    title = "Límite de historial",
                    valueLabel = "${settings.historyLimit} entradas",
                    value = settings.historyLimit.toFloat(),
                    range = 20f..200f,
                    steps = 8,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(historyLimit = value.roundToInt()) }
                    },
                )
                ActionRow(
                    title = "Borrar historial",
                    subtitle = "${history.size} entradas guardadas",
                    destructive = true,
                    onClick = { historyRepository.clear() },
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup("IA y voz") {
                ToggleRow(
                    title = "IA local",
                    subtitle = "Sugerencias y reescritura sin salir del dispositivo",
                    checked = settings.aiEnabled,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(aiEnabled = checked) }
                    },
                )
                ChoiceRow(
                    title = "Motor de IA",
                    options = AiEngineChoice.entries.map { it.label },
                    selectedIndex = AiEngineChoice.entries.indexOf(settings.aiEngine),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(aiEngine = AiEngineChoice.entries[index]) }
                    },
                )
                ToggleRow(
                    title = "Dictado por voz",
                    checked = settings.voiceEnabled,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(voiceEnabled = checked) }
                    },
                )
                ChoiceRow(
                    title = "Motor de voz",
                    options = VoiceEngineChoice.entries.map { it.label },
                    selectedIndex = VoiceEngineChoice.entries.indexOf(settings.voiceEngine),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(voiceEngine = VoiceEngineChoice.entries[index]) }
                    },
                )
                ActionRow(
                    title = if (micGranted) "Micrófono concedido" else "Permitir micrófono",
                    subtitle = if (micGranted) {
                        "El dictado está listo"
                    } else {
                        "Necesario para dictar; el audio se procesa en el dispositivo"
                    },
                    onClick = onRequestMicPermission,
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup("Integraciones") {
                InfoNote(
                    "GIFs y stickers: la interfaz GifProvider está preparada, pero no se incluye " +
                        "ningún proveedor para mantener la app 100 % offline. Puedes añadir uno local " +
                        "o uno online explícito.",
                )
                InfoNote(
                    "IA y voz son pluggables: nuevos motores en los paquetes ai y voice sin tocar la UI.",
                )
                InfoNote("Emojis incluidos con categorías y recientes.")
            }
        }

        item {
            SettingsGroup("Privacidad") {
                InfoNote("Sin permiso de INTERNET. Nada sale de este dispositivo: ni texto, ni audio, ni estadísticas.")
                InfoNote("Copias de seguridad desactivadas. El historial vive en SharedPreferences privado y puedes borrarlo cuando quieras.")
                ActionRow(
                    title = "Restablecer todos los ajustes",
                    destructive = true,
                    onClick = { settingsRepository.resetAll() },
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup("Acerca de") {
                InfoNote("Nullboard 0.1.0 · Código abierto bajo licencia Apache-2.0.")
                InfoNote("Kotlin + Jetpack Compose. Sin anuncios, sin cuentas, sin telemetría.")
            }
        }
    }
}

@Composable
private fun Header() {
    val colors = LocalNullboardColors.current
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DotGlyph(dots = 5, active = 2, dotSize = 5.dp, spacing = 4.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                text = "NULLBOARD",
                color = colors.keyText,
                fontSize = 22.sp,
                letterSpacing = 4.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Teclado minimalista · privado · configurable",
            color = colors.mutedText,
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun SetupCard(micGranted: Boolean, onRequestMicPermission: () -> Unit) {
    val colors = LocalNullboardColors.current
    val context = LocalContext.current

    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.surface, RoundedCornerShape(20.dp))
            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Text("Activar Nullboard", color = colors.keyText, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            "Añádelo como teclado del sistema y selecciónalo como entrada actual.",
            color = colors.mutedText,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlineButton("Activar teclado", Modifier.weight(1f)) {
                context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
            OutlineButton("Elegir teclado", Modifier.weight(1f)) {
                runCatching {
                    val manager =
                        context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    manager.showInputMethodPicker()
                }
            }
        }
        if (!micGranted) {
            Spacer(Modifier.height(10.dp))
            OutlineButton("Permitir micrófono", Modifier.fillMaxWidth()) {
                onRequestMicPermission()
            }
        }
    }
}

@Composable
private fun OutlineButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = LocalNullboardColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = colors.keyText, fontSize = 13.sp)
    }
}
