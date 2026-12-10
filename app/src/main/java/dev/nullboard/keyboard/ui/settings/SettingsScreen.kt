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
import androidx.compose.runtime.CompositionLocalProvider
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
import dev.nullboard.keyboard.data.settings.MediaSource
import dev.nullboard.keyboard.data.settings.SettingsRepository
import dev.nullboard.keyboard.data.settings.TabletLayout
import dev.nullboard.keyboard.data.settings.UiLanguage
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
import dev.nullboard.keyboard.ui.keyboard.KeyboardLayouts
import dev.nullboard.keyboard.ui.keyboard.SymbolPage
import dev.nullboard.keyboard.ui.localization.AppStrings
import dev.nullboard.keyboard.ui.localization.LocalAppStrings
import dev.nullboard.keyboard.ui.theme.LocalNullboardColors
import dev.nullboard.keyboard.ui.theme.keyboardFontFamily
import java.util.Locale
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
    systemLocale: Locale = Locale.getDefault(),
) {
    val settings by settingsRepository.settings.collectAsState()
    val history by historyRepository.entries.collectAsState()
    val learnedWords by userDictionaryRepository.entries.collectAsState()
    val inkTemplates by inkTemplateRepository.templates.collectAsState()
    val ngramEntries by ngramRepository.entries.collectAsState()
    val colors = LocalNullboardColors.current
    val strings = remember(settings.uiLanguage, systemLocale) {
        AppStrings.resolve(settings.uiLanguage, systemLocale)
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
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
            SettingsGroup(strings.appearance) {
                ChoiceRow(
                    title = strings.theme,
                    options = strings.themeLabels(),
                    selectedIndex = KeyboardTheme.entries.indexOf(settings.theme),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(theme = KeyboardTheme.entries[index]) }
                    },
                )
                ChoiceRow(
                    title = strings.uiLanguage,
                    options = UiLanguage.entries.map { it.label },
                    selectedIndex = UiLanguage.entries.indexOf(settings.uiLanguage),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(uiLanguage = UiLanguage.entries[index]) }
                    },
                )
                ToggleRow(
                    title = strings.followSystem,
                    subtitle = strings.followSystemSub,
                    checked = settings.followSystemTheme,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(followSystemTheme = checked) }
                    },
                )
                AccentRow(
                    title = strings.accent,
                    selected = settings.accent,
                    onSelect = { accent -> settingsRepository.update { it.copy(accent = accent) } },
                )
                ChoiceRow(
                    title = strings.keyShape,
                    options = strings.keyShapeLabels(),
                    selectedIndex = KeyShape.entries.indexOf(settings.keyShape),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(keyShape = KeyShape.entries[index]) }
                    },
                )
                SliderRow(
                    title = strings.keyHeight,
                    valueLabel = "${settings.keyHeightDp} dp",
                    value = settings.keyHeightDp.toFloat(),
                    range = 40f..72f,
                    steps = 15,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(keyHeightDp = value.roundToInt()) }
                    },
                )
                ToggleRow(
                    title = strings.numberRow,
                    checked = settings.numberRow,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(numberRow = checked) }
                    },
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup(strings.positionSize) {
                ChoiceRow(
                    title = strings.keyboardMode,
                    options = strings.keyboardModeLabels(),
                    selectedIndex = KeyboardMode.entries.indexOf(settings.keyboardMode),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(keyboardMode = KeyboardMode.entries[index]) }
                    },
                )
                if (settings.keyboardMode != KeyboardMode.Standard) {
                    SliderRow(
                        title = strings.keyboardWidth,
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
                    title = strings.tabletLayout,
                    options = strings.tabletLayoutLabels(),
                    selectedIndex = TabletLayout.entries.indexOf(settings.tabletLayout),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(tabletLayout = TabletLayout.entries[index]) }
                    },
                )
                ChoiceRow(
                    title = strings.spacingPreset,
                    options = strings.spacingPresetLabels(),
                    selectedIndex = spacingPresetIndex(settings),
                    onSelect = { index ->
                        val (horizontal, vertical) = SPACING_PRESETS[index]
                        settingsRepository.update {
                            it.copy(keySpacingDp = horizontal, keyVerticalSpacingDp = vertical)
                        }
                    },
                )
                SliderRow(
                    title = strings.keySpacing,
                    valueLabel = "${settings.keySpacingDp} dp",
                    value = settings.keySpacingDp.toFloat(),
                    range = 0f..8f,
                    steps = 7,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(keySpacingDp = value.roundToInt()) }
                    },
                )
                SliderRow(
                    title = strings.spacingVertical,
                    valueLabel = "${settings.keyVerticalSpacingDp} dp",
                    value = settings.keyVerticalSpacingDp.toFloat(),
                    range = 0f..8f,
                    steps = 7,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(keyVerticalSpacingDp = value.roundToInt()) }
                    },
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup(strings.typography) {
                ChoiceRow(
                    title = strings.font,
                    options = strings.fontLabels(),
                    selectedIndex = KeyboardFont.entries.indexOf(settings.font),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(font = KeyboardFont.entries[index]) }
                    },
                )
                SliderRow(
                    title = strings.fontSize,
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
            SettingsGroup(strings.soundVibration) {
                ToggleRow(
                    title = strings.keySound,
                    checked = settings.keySound,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(keySound = checked) }
                    },
                )
                SliderRow(
                    title = strings.volume,
                    valueLabel = "${settings.soundVolume}%",
                    value = settings.soundVolume.toFloat(),
                    range = 0f..100f,
                    steps = 19,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(soundVolume = value.roundToInt()) }
                    },
                )
                ToggleRow(
                    title = strings.vibration,
                    checked = settings.haptics,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(haptics = checked) }
                    },
                )
                SliderRow(
                    title = strings.intensity,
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
            SettingsGroup(strings.writing) {
                ChoiceRow(
                    title = strings.inputLanguage,
                    options = InputLanguage.entries.map { it.label },
                    selectedIndex = InputLanguage.entries.indexOf(settings.inputLanguage),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(inputLanguage = InputLanguage.entries[index]) }
                    },
                )
                InfoNote(strings.inputLanguageNote)
                ChoiceRow(
                    title = strings.layout,
                    options = strings.layoutLabels(),
                    selectedIndex = KeyboardLayout.entries.indexOf(settings.layout),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(layout = KeyboardLayout.entries[index]) }
                    },
                )
                ToggleRow(
                    title = strings.suggestions,
                    checked = settings.showSuggestions,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(showSuggestions = checked) }
                    },
                )
                SliderRow(
                    title = strings.visibleSuggestions,
                    valueLabel = "${settings.suggestionCount}",
                    value = settings.suggestionCount.toFloat(),
                    range = 1f..5f,
                    steps = 3,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(suggestionCount = value.roundToInt()) }
                    },
                )
                ToggleRow(
                    title = strings.autoCapitalize,
                    checked = settings.autoCapitalize,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(autoCapitalize = checked) }
                    },
                )
                ToggleRow(
                    title = strings.doubleSpacePeriod,
                    checked = settings.doubleSpacePeriod,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(doubleSpacePeriod = checked) }
                    },
                )
                ToggleRow(
                    title = strings.autoCorrect,
                    subtitle = strings.autoCorrectSub,
                    checked = settings.autoCorrect,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(autoCorrect = checked) }
                    },
                )
                ToggleRow(
                    title = strings.nextWord,
                    subtitle = strings.nextWordSub,
                    checked = settings.nextWordPrediction,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(nextWordPrediction = checked) }
                    },
                )
                ToggleRow(
                    title = strings.swipeTyping,
                    subtitle = strings.swipeTypingSub,
                    checked = settings.swipeTyping,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(swipeTyping = checked) }
                    },
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup(strings.historyClipboard) {
                ToggleRow(
                    title = strings.keepHistory,
                    subtitle = strings.keepHistorySub,
                    checked = settings.keepHistory,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(keepHistory = checked) }
                    },
                )
                ToggleRow(
                    title = strings.readClipboard,
                    checked = settings.clipboardHistory,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(clipboardHistory = checked) }
                    },
                )
                SliderRow(
                    title = strings.historyLimit,
                    valueLabel = strings.historyLimitValue(settings.historyLimit),
                    value = settings.historyLimit.toFloat(),
                    range = 20f..200f,
                    steps = 8,
                    onValueChange = { value ->
                        settingsRepository.update { it.copy(historyLimit = value.roundToInt()) }
                    },
                )
                ActionRow(
                    title = strings.clearHistory,
                    subtitle = strings.historySaved(history.size),
                    destructive = true,
                    onClick = { historyRepository.clear() },
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup(strings.localLearning) {
                ToggleRow(
                    title = strings.learnWords,
                    subtitle = strings.learnWordsSub,
                    checked = settings.learnWords,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(learnWords = checked) }
                    },
                )
                ToggleRow(
                    title = strings.learnContext,
                    subtitle = strings.learnContextSub,
                    checked = settings.learnContext,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(learnContext = checked) }
                    },
                )
                SliderRow(
                    title = strings.dictionaryLimit,
                    valueLabel = strings.dictionaryLimitValue(settings.dictionaryLimit),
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
                    title = strings.clearLearned,
                    subtitle = strings.learnedSaved(learnedWords.size),
                    destructive = true,
                    onClick = { userDictionaryRepository.clear() },
                )
                ActionRow(
                    title = strings.clearContext,
                    subtitle = strings.contextPatterns(ngramEntries.size),
                    destructive = true,
                    onClick = { ngramRepository.clear() },
                )
                ActionRow(
                    title = strings.clearInkTemplates,
                    subtitle = strings.inkChars(inkTemplates.size),
                    destructive = true,
                    onClick = { inkTemplateRepository.clear() },
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup(strings.tipsAi) {
                val topWord = ngramEntries.filter { it.tokens.size == 1 }.maxByOrNull { it.count }
                InfoNote(
                    strings.aiLearned(
                        ngramEntries.count { it.tokens.size > 1 },
                        ngramEntries.count { it.tokens.size == 1 },
                    ),
                )
                if (topWord != null) {
                    InfoNote(strings.topWord(topWord.tokens.first(), topWord.count))
                }
                InfoNote(strings.tipLongPress)
                InfoNote(strings.tipSwipePad)
                InfoNote(strings.tipPrediction)
            }
        }

        item {
            SettingsGroup(strings.aiVoice) {
                ToggleRow(
                    title = strings.localAi,
                    subtitle = strings.localAiSub,
                    checked = settings.aiEnabled,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(aiEnabled = checked) }
                    },
                )
                ChoiceRow(
                    title = strings.aiEngine,
                    options = strings.aiEngineLabels(),
                    selectedIndex = AiEngineChoice.entries.indexOf(settings.aiEngine),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(aiEngine = AiEngineChoice.entries[index]) }
                    },
                )
                ToggleRow(
                    title = strings.voiceDictation,
                    checked = settings.voiceEnabled,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(voiceEnabled = checked) }
                    },
                )
                ChoiceRow(
                    title = strings.voiceEngine,
                    options = strings.voiceEngineLabels(),
                    selectedIndex = VoiceEngineChoice.entries.indexOf(settings.voiceEngine),
                    onSelect = { index ->
                        settingsRepository.update { it.copy(voiceEngine = VoiceEngineChoice.entries[index]) }
                    },
                )
                ActionRow(
                    title = if (micGranted) strings.micGranted else strings.micAllow,
                    subtitle = if (micGranted) {
                        strings.micReadySub
                    } else {
                        strings.micNeededSub
                    },
                    onClick = onRequestMicPermission,
                    showDivider = false,
                )
            }
        }

        item {
            SettingsGroup(strings.integrations) {
                ToggleRow(
                    title = strings.mediaOnline,
                    subtitle = strings.mediaOnlineSub,
                    checked = settings.mediaOnlineEnabled,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(mediaOnlineEnabled = checked) }
                    },
                )
                if (settings.mediaOnlineEnabled) {
                    ChoiceRow(
                        title = strings.mediaSource,
                        options = MediaSource.entries.map { it.label },
                        selectedIndex = MediaSource.entries.indexOf(settings.mediaSource),
                        onSelect = { index ->
                            settingsRepository.update {
                                it.copy(mediaSource = MediaSource.entries[index])
                            }
                        },
                    )
                }
                InfoNote(strings.mediaAttribution)
                InfoNote(strings.integrationsPluggable)
                InfoNote(strings.integrationsEmoji)
            }
        }

        item {
            SettingsGroup(strings.privacy) {
                InfoNote(strings.privacyNoInternet)
                InfoNote(strings.privacyPassword)
                InfoNote(strings.privacyInk)
                ToggleRow(
                    title = strings.incognito,
                    subtitle = strings.incognitoSub,
                    checked = settings.incognito,
                    onCheckedChange = { checked ->
                        settingsRepository.update { it.copy(incognito = checked) }
                    },
                )
                ActionRow(
                    title = strings.clearAllLearned,
                    subtitle = strings.clearAllLearnedSub,
                    destructive = true,
                    onClick = {
                        historyRepository.clear()
                        userDictionaryRepository.clear()
                        ngramRepository.clear()
                        inkTemplateRepository.clear()
                    },
                )
                InfoNote(strings.backupsNote)
                ActionRow(
                    title = strings.resetAllSettings,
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
            SettingsGroup(strings.diagnostics) {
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
                    title = strings.copyReport,
                    subtitle = strings.copyReportSub,
                    onClick = { ClipboardReader.write(context, DiagnosticsLog.report(checks)) },
                )
                ActionRow(
                    title = strings.clearLog,
                    destructive = true,
                    onClick = { DiagnosticsLog.clear() },
                )
                val logEntries by DiagnosticsLog.entries.collectAsState()
                if (logEntries.isEmpty()) {
                    InfoNote(strings.noEvents)
                } else {
                    logEntries.takeLast(5).forEach { line -> InfoNote(line) }
                }
            }
        }

        item {
            SettingsGroup(strings.about) {
                InfoNote(strings.aboutVersion)
                InfoNote(strings.aboutStack)
            }
        }
    }
    }
}

@Composable
private fun Header() {
    val colors = LocalNullboardColors.current
    val strings = LocalAppStrings.current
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
            text = strings.tagline,
            color = colors.mutedText,
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun UpdateSection(settingsRepository: SettingsRepository) {
    val strings = LocalAppStrings.current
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
        status = strings.searching
        scope.launch {
            val latest = updater.latest()
            busy = false
            val newer = latest?.takeIf { updater.isNewer(it.version) }
            available = newer
            status = when {
                latest == null -> strings.updateFailed
                newer != null -> strings.newVersion(newer.version)
                else -> strings.upToDate(updater.currentVersion())
            }
        }
    }

    LaunchedEffect(Unit) {
        if (settings.checkUpdates) check()
    }

    SettingsGroup(strings.updates) {
        ToggleRow(
            title = strings.checkOnOpen,
            subtitle = strings.checkOnOpenSub,
            checked = settings.checkUpdates,
            onCheckedChange = { checked ->
                settingsRepository.update { it.copy(checkUpdates = checked) }
            },
        )
        ActionRow(
            title = if (busy) strings.searchingShort else strings.checkNow,
            subtitle = status,
            onClick = { check() },
        )
        ActionRow(
            title = strings.downloadLatest,
            subtitle = strings.downloadLatestSub,
            onClick = {
                if (!busy) {
                    busy = true
                    status = strings.downloading
                    scope.launch {
                        val latest = updater.latest()
                        if (latest == null) {
                            busy = false
                            status = strings.updateFailed
                        } else {
                            available = latest
                            val file = updater.download(latest)
                            busy = false
                            if (file == null) {
                                status = strings.downloadError
                            } else {
                                status = strings.openingInstaller
                                runCatching { updater.install(file) }
                                    .onFailure { status = strings.allowUnknownSources }
                            }
                        }
                    }
                }
            },
        )
        val update = available
        if (update != null) {
            ActionRow(
                title = strings.downloadInstall(update.version),
                subtitle = strings.downloadInstallSub,
                onClick = {
                    if (!busy) {
                        busy = true
                        status = strings.downloading
                        scope.launch {
                            val file = updater.download(update)
                            busy = false
                            if (file == null) {
                                status = strings.downloadError
                            } else {
                                status = strings.openingInstaller
                                runCatching { updater.install(file) }
                                    .onFailure { status = strings.allowUnknownSources }
                            }
                        }
                    }
                },
                showDivider = false,
            )
        }
    }
}

/** (horizontal, vertical) key spacing presets: compact → extra wide. */
private val SPACING_PRESETS = listOf(1 to 0, 3 to 2, 5 to 4, 7 to 6)

private fun spacingPresetIndex(settings: KeyboardSettings): Int =
    SPACING_PRESETS.indexOf(settings.keySpacingDp to settings.keyVerticalSpacingDp)

@Composable
private fun PreviewCard(settings: KeyboardSettings) {
    val strings = LocalAppStrings.current
    val colors = LocalNullboardColors.current
    val fontFamily = remember(settings.font) { keyboardFontFamily(settings.font) }
    var sample by remember { mutableStateOf("") }
    var shift by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf(SymbolPage.Letters) }
    val rows = remember(page, settings.inputLanguage, settings.layout, settings.numberRow) {
        when (page) {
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

    fun onKey(key: KeyDef) {
        when (key.type) {
            KeyType.Character -> {
                sample += if (shift) key.shiftOutput ?: key.output.uppercase() else key.output
                shift = false
            }

            KeyType.Space -> sample += " "
            KeyType.Enter -> sample += "\n"
            KeyType.Backspace -> if (sample.isNotEmpty()) sample = sample.dropLast(1)
            KeyType.Shift -> shift = !shift
            KeyType.Symbols -> page = SymbolPage.Symbols1
            KeyType.SymbolsMore -> page = SymbolPage.Symbols2
            KeyType.Letters -> page = SymbolPage.Letters
            KeyType.Comma, KeyType.Period -> sample += key.output
            else -> Unit
        }
    }

    SettingsGroup(strings.previewLive) {
        Column(Modifier.fillMaxWidth().padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(colors.surface, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = sample.ifEmpty { strings.previewPlaceholder },
                    color = if (sample.isEmpty()) colors.mutedText else colors.keyText,
                    fontFamily = fontFamily,
                    fontSize = 15.sp,
                    maxLines = 2,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(strings.previewTapHint, color = colors.mutedText, fontSize = 11.sp)
            Spacer(Modifier.height(8.dp))
            if (page == SymbolPage.Emoji) {
                Text(strings.previewTapHint, color = colors.mutedText, fontSize = 12.sp)
            } else {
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
                                shiftActive = shift,
                                listening = false,
                                onPress = { onKey(it) },
                                onLongPress = {},
                                onRepeat = {},
                                modifier = Modifier
                                    .weight(key.weight)
                                    .fillMaxHeight(),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlineButton(strings.previewClear, Modifier.fillMaxWidth()) {
                sample = ""
                shift = false
                page = SymbolPage.Letters
            }
        }
    }
}

@Composable
private fun SetupCard(
    micGranted: Boolean,
    onRequestMicPermission: () -> Unit,
    onFinish: () -> Unit,
) {
    val colors = LocalNullboardColors.current
    val strings = LocalAppStrings.current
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
        Text(strings.setupWelcome, color = colors.keyText, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            strings.setupIntro,
            color = colors.mutedText,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
        StepRow(
            number = "1",
            title = strings.step1Title,
            subtitle = if (enabled) strings.stepDone else strings.step1Pending,
            done = enabled,
            action = strings.actionActivate,
        ) {
            context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        StepRow(
            number = "2",
            title = strings.step2Title,
            subtitle = if (selected) strings.stepSelected else strings.step2Pending,
            done = selected,
            action = strings.actionChoose,
        ) {
            runCatching { manager.showInputMethodPicker() }
        }
        StepRow(
            number = "3",
            title = strings.step3Title,
            subtitle = if (micGranted) strings.stepGranted else strings.step3Pending,
            done = micGranted,
            action = if (micGranted) strings.actionReady else strings.actionAllow,
        ) {
            if (!micGranted) onRequestMicPermission()
        }
        Spacer(Modifier.height(10.dp))
        if (enabled && selected) {
            OutlineButton(strings.startUsing, Modifier.fillMaxWidth()) { onFinish() }
        } else {
            OutlineButton(strings.skipForNow, Modifier.fillMaxWidth()) { onFinish() }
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
