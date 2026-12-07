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
        setContent {
            val settings by app.settingsRepository.settings.collectAsState()
            NullboardTheme(theme = settings.theme, accent = settings.accent) {
                SettingsScreen(
                    settingsRepository = app.settingsRepository,
                    historyRepository = app.historyRepository,
                    micGranted = micGranted,
                    onRequestMicPermission = {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                )
            }
        }
    }
}
