package dev.nullboard.keyboard.ime

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import dev.nullboard.keyboard.NullboardApp
import dev.nullboard.keyboard.sound.FeedbackController
import dev.nullboard.keyboard.ui.keyboard.KeyboardRoot
import dev.nullboard.keyboard.ui.theme.NullboardTheme
import dev.nullboard.keyboard.ui.theme.effectiveKeyboardTheme
import java.util.Locale

class NullboardIme : InputMethodService() {

    private val app: NullboardApp
        get() = application as NullboardApp

    private lateinit var owners: ImeViewOwners
    private lateinit var feedback: FeedbackController
    private lateinit var controller: KeyboardController

    override fun onCreate() {
        super.onCreate()
        owners = ImeViewOwners()
        feedback = FeedbackController(this)
        controller = KeyboardController(
            context = this,
            settingsRepository = app.settingsRepository,
            historyRepository = app.historyRepository,
            userDictionaryRepository = app.userDictionaryRepository,
            inkTemplateRepository = app.inkTemplateRepository,
            ngramRepository = app.ngramRepository,
            aiEngines = app.aiEngines,
            feedback = feedback,
        )
    }

    override fun onCreateInputView(): View {
        owners.onCreate()

        // Compose's window recomposer looks up the owners from the IME window
        // decor, not from the ComposeView itself.
        window?.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(owners)
            decor.setViewTreeViewModelStoreOwner(owners)
            decor.setViewTreeSavedStateRegistryOwner(owners)
        }

        // Read outside Compose: configuration locales are not observable state.
        val systemLocale = resources.configuration.locales[0] ?: Locale.getDefault()
        return ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(owners)
            setViewTreeViewModelStoreOwner(owners)
            setViewTreeSavedStateRegistryOwner(owners)
            setContent {
                val settings by app.settingsRepository.settings.collectAsState()
                NullboardTheme(theme = effectiveKeyboardTheme(settings), accent = settings.accent) {
                    // Keep the root wrapping its content: the IME window sizes
                    // itself to this view, so filling the screen would push the
                    // keyboard to the top of the display.
                    KeyboardRoot(controller, systemLocale = systemLocale)
                }
            }
        }
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        controller.attach(currentInputConnection, attribute)
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        owners.onStart()
        owners.onResume()
    }

    override fun onWindowHidden() {
        owners.onPause()
        owners.onStop()
        super.onWindowHidden()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        owners.onPause()
        owners.onStop()
        controller.detach()
        super.onFinishInputView(finishingInput)
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int,
    ) {
        super.onUpdateSelection(
            oldSelStart,
            oldSelEnd,
            newSelStart,
            newSelEnd,
            candidatesStart,
            candidatesEnd,
        )
        controller.onSelectionChanged()
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onDestroy() {
        controller.release()
        feedback.release()
        owners.onDestroy()
        super.onDestroy()
    }
}
