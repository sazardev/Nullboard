package dev.nullboard.keyboard.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.nullboard.keyboard.NullboardApp
import dev.nullboard.keyboard.ui.theme.NullboardTheme
import dev.nullboard.keyboard.ui.theme.effectiveKeyboardTheme
import java.util.Locale

class SettingsActivity : ComponentActivity() {

    private var micGranted by mutableStateOf(false)

    private val micPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            micGranted = granted
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        micGranted =
            checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

        val app = application as NullboardApp
        // Read outside Compose: configuration locales are not observable state.
        val systemLocale = resources.configuration.locales[0] ?: Locale.getDefault()
        setContent {
            val settings by app.settingsRepository.settings.collectAsState()
            NullboardTheme(theme = effectiveKeyboardTheme(settings), accent = settings.accent) {
                SettingsScreen(
                    settingsRepository = app.settingsRepository,
                    historyRepository = app.historyRepository,
                    userDictionaryRepository = app.userDictionaryRepository,
                    inkTemplateRepository = app.inkTemplateRepository,
                    ngramRepository = app.ngramRepository,
                    micGranted = micGranted,
                    onRequestMicPermission = {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    systemLocale = systemLocale,
                )
            }
        }
    }
}
