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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nullboard.keyboard.data.dictionary.UserDictionaryRepository
import dev.nullboard.keyboard.data.diagnostics.DiagnosticsLog
import dev.nullboard.keyboard.data.diagnostics.HealthCheck
import dev.nullboard.keyboard.data.history.HistoryRepository
import dev.nullboard.keyboard.handwriting.InkTemplateRepository
import dev.nullboard.keyboard.data.learning.NgramRepository
import dev.nullboard.keyboard.data.clipboard.ClipboardReader
import dev.nullboard.keyboard.data.settings.AccentColor
import dev.nullboard.keyboard.data.settings.AiEngineChoice
import dev.nullboard.keyboard.data.settings.InputLanguage
import dev.nullboard.keyboard.data.settings.KeyShape
import dev.nullboard.keyboard.data.settings.KeyboardFont
import dev.nullboard.keyboard.data.settings.KeyboardLayout
import dev.nullboard.keyboard.data.settings.KeyboardMode
import dev.nullboard.keyboard.data.settings.KeyboardSettings
import dev.nullboard.keyboard.data.settings.KeyboardTheme
import dev.nullboard.keyboard.data.settings.SettingsRepository
import dev.nullboard.keyboard.data.settings.TabletLayout
import dev.nullboard.keyboard.data.settings.VoiceEngineChoice
import dev.nullboard.keyboard.data.update.GithubUpdater
import dev.nullboard.keyboard.data.update.UpdateInfo
import dev.nullboard.keyboard.ui.components.AccentRow
import dev.nullboard.keyboard.ui.components.ActionRow
import dev.nullboard.keyboard.ui.components.ChoiceRow
import dev.nullboard.keyboard.ui.components.DotGlyph
import dev.nullboard.keyboard.ui.components.InfoNote
import dev.nullboard.keyboard.ui.components.NbIcon
import dev.nullboard.keyboard.ui.components.NbIconView
import dev.nullboard.keyboard.ui.components.SettingsGroup
import dev.nullboard.keyboard.ui.components.SliderRow
import dev.nullboard.keyboard.ui.components.ToggleRow
import dev.nullboard.keyboard.ui.keyboard.KeyDef
import dev.nullboard.keyboard.ui.keyboard.KeyType
import dev.nullboard.keyboard.ui.keyboard.KeyView
import dev.nullboard.keyboard.ui.theme.LocalNullboardColors
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository,
    historyRepository: HistoryRepository,
    userDictionaryRepository: UserDictionaryRepository,
    inkTemplateRepository: InkTemplateRepository,
    ngramRepository: NgramRepository,
    micGranted: Boolean,
    onRequestMicPermission: () -> Unit,
) {
    val settings by settingsRepository.settings.collectAsState()
    val history by historyRepository.entries.collectAsState()
    val learnedWords by userDictionaryRepository.entries.collectAsState()
    val inkTemplates by inkTemplateRepository.templates.collectAsState()
    val ngramEntries by ngramRepository.entries.collectAsState()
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
            if (!settings.onboardingDone) {
                SetupCard(
                    micGranted = micGranted,
                    onRequestMicPermission = onRequestMicPermission,
                    onFinish = { settingsRepository.update { it.copy(onboardingDone = true) } },
                )
            }
        }

        item {
            PreviewCard(settings)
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
                ToggleRow(
                    title = "Seguir al sistema",
                    subtitle = "Alterna claro/oscuro con Android",
                    checked = settings.followSystemTheme,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(followSystemTheme = checked) }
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
            SettingsGroup("Posición y tamaño") {
                ChoiceRow(
                    title = "Modo de teclado",
                    options = KeyboardMode.entries.map { it.label },
                    selectedIndex = KeyboardMode.entries.indexOf(settings.keyboardMode),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(keyboardMode = KeyboardMode.entries[index]) }
                    },
                )
                if (settings.keyboardMode != KeyboardMode.Standard) {
                    SliderRow(
                        title = "Ancho del teclado",
                        valueLabel = "${settings.keyboardWidthPercent}%",
                        value = settings.keyboardWidthPercent.toFloat(),
                        range = 60f..100f,
                        steps = 7,
                        onValueChange = { value ->
                            settingsRepository.update { it.copy(keyboardWidthPercent = value.roundToInt()) }
                        },
                    )
                }
                ChoiceRow(
                    title = "Diseño en tableta",
                    options = TabletLayout.entries.map { it.label },
                    selectedIndex = TabletLayout.entries.indexOf(settings.tabletLayout),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(tabletLayout = TabletLayout.entries[index]) }
                    },
                )
                SliderRow(
                    title = "Espaciado de tecla",
                    valueLabel = "${settings.keySpacingDp} dp",
                    value = settings.keySpacingDp.toFloat(),
                    range = 0f..6f,
                    steps = 5,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(keySpacingDp = value.roundToInt()) }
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
                    title = "Idioma de entrada",
                    options = InputLanguage.entries.map { it.label },
                    selectedIndex = InputLanguage.entries.indexOf(settings.inputLanguage),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(inputLanguage = InputLanguage.entries[index]) }
                    },
                )
                InfoNote(
                    "Japonés: kana directo (sin conversión a kanji). Coreano: composición de hangul. " +
                        "Chino: diccionario pinyin básico integrado. La conversión completa necesita motores adicionales.",
                )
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
                SliderRow(
                    title = "Sugerencias visibles",
                    valueLabel = "${settings.suggestionCount}",
                    value = settings.suggestionCount.toFloat(),
                    range = 1f..5f,
                    steps = 3,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(suggestionCount = value.roundToInt()) }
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
                )
                ToggleRow(
                    title = "Autocorrección",
                    subtitle = "Solo palabras desconocidas a un error de distancia",
                    checked = settings.autoCorrect,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(autoCorrect = checked) }
                    },
                )
                ToggleRow(
                    title = "Predecir siguiente palabra",
                    subtitle = "Aprende de tus frases del historial, todo local",
                    checked = settings.nextWordPrediction,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(nextWordPrediction = checked) }
                    },
                )
                ToggleRow(
                    title = "Deslizar para escribir",
                    subtitle = "Traza una palabra sobre las letras; no en chino/coreano ni en modo dividido",
                    checked = settings.swipeTyping,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(swipeTyping = checked) }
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
            SettingsGroup("Aprendizaje local") {
                ToggleRow(
                    title = "Aprender al escribir",
                    subtitle = "Tus palabras mejoran las sugerencias; nunca salen del dispositivo",
                    checked = settings.learnWords,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(learnWords = checked) }
                    },
                )
                ToggleRow(
                    title = "Aprender contexto",
                    subtitle = "Pares y tríos de palabras para predecir la siguiente",
                    checked = settings.learnContext,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(learnContext = checked) }
                    },
                )
                SliderRow(
                    title = "Límite del diccionario",
                    valueLabel = "${settings.dictionaryLimit} palabras",
                    value = settings.dictionaryLimit.toFloat(),
                    range = 100f..2000f,
                    steps = 18,
                    onValueChange = { value ->
                        val limit = value.roundToInt()
                        settingsRepository.update { it.copy(dictionaryLimit = limit) }
                        userDictionaryRepository.trim(limit)
                    },
                )
                ActionRow(
                    title = "Borrar palabras aprendidas",
                    subtitle = "${learnedWords.size} palabras guardadas",
                    destructive = true,
                    onClick = { userDictionaryRepository.clear() },
                )
                ActionRow(
                    title = "Borrar contexto aprendido",
                    subtitle = "${ngramEntries.size} patrones de IA local",
                    destructive = true,
                    onClick = { ngramRepository.clear() },
                )
                ActionRow(
                    title = "Borrar plantillas de escritura",
                    subtitle = "${inkTemplates.size} caracteres dibujados",
                    destructive = true,
                    onClick = { inkTemplateRepository.clear() },
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup("Trucos e IA local") {
                val topWord = ngramEntries.filter { it.tokens.size == 1 }.maxByOrNull { it.count }
                InfoNote(
                    "Tu IA local ha aprendido ${ngramEntries.count { it.tokens.size > 1 }} patrones de contexto " +
                        "y ${ngramEntries.count { it.tokens.size == 1 }} palabras. Todo se queda en el dispositivo.",
                )
                if (topWord != null) {
                    InfoNote("Palabra más usada: «${topWord.tokens.first()}» (${topWord.count} veces).")
                }
                InfoNote("Mantén una tecla para acentos y variantes; doble espacio añade un punto.")
                InfoNote("Desliza sobre las letras para escribir; el icono del lápiz abre el pad de escritura a mano.")
                InfoNote("La predicción de la siguiente palabra usa tu historial y lo que aprendes aquí.")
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
                InfoNote("En campos de contraseña no se guardan palabras, historial ni sugerencias.")
                InfoNote("Los trazos de escritura a mano se guardan normalizados en el almacenamiento privado y puedes borrarlos desde aquí.")
                ToggleRow(
                    title = "Modo incógnito",
                    subtitle = "No guarda ni aprende nada de lo que escribes",
                    checked = settings.incognito,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(incognito = checked) }
                    },
                )
                ActionRow(
                    title = "Borrar todo lo aprendido",
                    subtitle = "Historial, diccionario, contexto y trazos",
                    destructive = true,
                    onClick = {
                        historyRepository.clear()
                        userDictionaryRepository.clear()
                        ngramRepository.clear()
                        inkTemplateRepository.clear()
                    },
                )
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
            UpdateSection(settingsRepository)
        }

        item {
            SettingsGroup("Diagnóstico") {
                val context = LocalContext.current
                val checks = remember(
                    settings,
                    learnedWords.size,
                    ngramEntries.size,
                    inkTemplates.size,
                    micGranted,
                ) {
                    HealthCheck.run(
                        context = context,
                        settings = settings,
                        learnedWords = learnedWords.size,
                        contextPatterns = ngramEntries.size,
                        inkTemplates = inkTemplates.size,
                        micGranted = micGranted,
                    )
                }
                checks.forEach { check ->
                    InfoNote("${check.status.marker} ${check.title}: ${check.detail}")
                }
                ActionRow(
                    title = "Copiar informe",
                    subtitle = "Comprobaciones y registro reciente, sin texto escrito",
                    onClick = { ClipboardReader.write(context, DiagnosticsLog.report(checks)) },
                )
                ActionRow(
                    title = "Limpiar registro",
                    destructive = true,
                    onClick = { DiagnosticsLog.clear() },
                )
                val logEntries by DiagnosticsLog.entries.collectAsState()
                if (logEntries.isEmpty()) {
                    InfoNote("Sin eventos todavía.")
                } else {
                    logEntries.takeLast(5).forEach { line -> InfoNote(line) }
                }
            }
        }

        item {
            SettingsGroup("Acerca de") {
                InfoNote("Nullboard 0.2.4 · Código abierto bajo licencia Apache-2.0.")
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
private fun UpdateSection(settingsRepository: SettingsRepository) {
    val settings by settingsRepository.settings.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val updater = remember(context) { GithubUpdater(context) }
    var status by remember { mutableStateOf<String?>(null) }
    var available by remember { mutableStateOf<UpdateInfo?>(null) }
    var busy by remember { mutableStateOf(false) }

    fun check() {
        if (busy) return
        busy = true
        status = "Buscando en GitHub…"
        scope.launch {
            val latest = updater.latest()
            busy = false
            val newer = latest?.takeIf { updater.isNewer(it.version) }
            available = newer
            status = when {
                latest == null -> "No se pudo consultar GitHub"
                newer != null -> "Nueva versión: ${newer.version}"
                else -> "Al día · ${updater.currentVersion()}"
            }
        }
    }

    LaunchedEffect(Unit) {
        if (settings.checkUpdates) check()
    }

    SettingsGroup("Actualizaciones") {
        ToggleRow(
            title = "Buscar al abrir la app",
            subtitle = "Consulta GitHub; la instalación la confirmas tú",
            checked = settings.checkUpdates,
            onCheckedChange = { checked ->
                settingsRepository.update { it.copy(checkUpdates = checked) }
            },
        )
        ActionRow(
            title = if (busy) "Buscando…" else "Buscar actualización ahora",
            subtitle = status,
            onClick = { check() },
        )
        val update = available
        if (update != null) {
            ActionRow(
                title = "Descargar e instalar ${update.version}",
                subtitle = "Se abrirá el instalador de Android",
                onClick = {
                    if (!busy) {
                        busy = true
                        status = "Descargando…"
                        scope.launch {
                            val file = updater.download(update)
                            busy = false
                            if (file == null) {
                                status = "Error al descargar"
                            } else {
                                status = "Abriendo instalador…"
                                runCatching { updater.install(file) }
                                    .onFailure { status = "Permite instalar apps desconocidas" }
                            }
                        }
                    }
                },
                showDivider = false,
            )
        }
    }
}

@Composable
private fun PreviewCard(settings: KeyboardSettings) {
    val preview = remember(settings) {
        settings.copy(keyHeightDp = 44, fontSizeSp = 16)
    }
    SettingsGroup("Vista previa") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            PreviewKey(KeyDef(output = "q"), preview)
            PreviewKey(KeyDef(output = "ñ"), preview)
            PreviewKey(KeyDef(type = KeyType.Symbols, label = "?123"), preview)
            PreviewKey(KeyDef(type = KeyType.Space, label = "· · ·"), preview)
            PreviewKey(KeyDef(type = KeyType.Enter, label = "↵"), preview)
        }
    }
}

@Composable
private fun RowScope.PreviewKey(key: KeyDef, settings: KeyboardSettings) {
    KeyView(
        key = key,
        settings = settings,
        colors = LocalNullboardColors.current,
        shiftActive = false,
        listening = false,
        onPress = {},
        onLongPress = {},
        onRepeat = {},
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
    )
}

@Composable
private fun SetupCard(
    micGranted: Boolean,
    onRequestMicPermission: () -> Unit,
    onFinish: () -> Unit,
) {
    val colors = LocalNullboardColors.current
    val context = LocalContext.current
    val manager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    val enabled = manager.enabledInputMethodList.any { it.packageName == context.packageName }
    val selected = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.DEFAULT_INPUT_METHOD,
    )?.startsWith(context.packageName) == true

    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.surface, RoundedCornerShape(16.dp))
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Text("Bienvenido a Nullboard", color = colors.keyText, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            "Tres pasos y listo. Todo se queda en tu dispositivo.",
            color = colors.mutedText,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
        StepRow(
            number = "1",
            title = "Activar el teclado",
            subtitle = if (enabled) "Activado" else "Añádelo como teclado del sistema",
            done = enabled,
            action = "Activar",
        ) {
            context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        StepRow(
            number = "2",
            title = "Elegirlo como entrada",
            subtitle = if (selected) "Seleccionado" else "Elige Nullboard en el selector",
            done = selected,
            action = "Elegir",
        ) {
            runCatching { manager.showInputMethodPicker() }
        }
        StepRow(
            number = "3",
            title = "Micrófono (opcional)",
            subtitle = if (micGranted) "Concedido" else "Solo para dictado, en el dispositivo",
            done = micGranted,
            action = if (micGranted) "Listo" else "Permitir",
        ) {
            if (!micGranted) onRequestMicPermission()
        }
        Spacer(Modifier.height(10.dp))
        if (enabled && selected) {
            OutlineButton("Empezar a usar Nullboard", Modifier.fillMaxWidth()) { onFinish() }
        } else {
            OutlineButton("Omitir por ahora", Modifier.fillMaxWidth()) { onFinish() }
        }
    }
}

@Composable
private fun StepRow(
    number: String,
    title: String,
    subtitle: String,
    done: Boolean,
    action: String,
    onAction: () -> Unit,
) {
    val colors = LocalNullboardColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (done) colors.accent.copy(alpha = 0.15f) else Color.Transparent)
                .border(1.dp, if (done) colors.accent else colors.border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (done) {
                NbIconView(NbIcon.Check, colors.accent, size = 13.dp)
            } else {
                Text(number, color = colors.mutedText, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = colors.keyText, fontSize = 14.sp)
            Text(subtitle, color = colors.mutedText, fontSize = 11.sp, lineHeight = 15.sp)
        }
        Spacer(Modifier.width(8.dp))
        OutlineButton(action, onClick = onAction)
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
