package dev.nullboard.keyboard.ui.localization

import dev.nullboard.keyboard.data.settings.AccentColor
import dev.nullboard.keyboard.data.settings.AiEngineChoice
import dev.nullboard.keyboard.data.settings.KeyShape
import dev.nullboard.keyboard.data.settings.KeyboardFont
import dev.nullboard.keyboard.data.settings.KeyboardLayout
import dev.nullboard.keyboard.data.settings.KeyboardMode
import dev.nullboard.keyboard.data.settings.KeyboardTheme
import dev.nullboard.keyboard.data.settings.TabletLayout
import dev.nullboard.keyboard.data.settings.UiLanguage
import dev.nullboard.keyboard.data.settings.VoiceEngineChoice
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppStringsTest {

    @Test
    fun `explicit UI language wins over system`() {
        assertEquals("en", AppStrings.resolve(UiLanguage.English, Locale.FRENCH).languageCode)
        assertEquals("pt", AppStrings.resolve(UiLanguage.Portuguese, Locale.ENGLISH).languageCode)
    }

    @Test
    fun `system follows the device locale with Spanish fallback`() {
        assertEquals("fr", AppStrings.resolve(UiLanguage.System, Locale.FRENCH).languageCode)
        assertEquals("it", AppStrings.resolve(UiLanguage.System, Locale.ITALIAN).languageCode)
        assertEquals("es", AppStrings.resolve(UiLanguage.System, Locale.GERMAN).languageCode)
        assertEquals("es", AppStrings.resolve(UiLanguage.System, Locale("es", "MX")).languageCode)
    }

    @Test
    fun `templates format their values`() {
        val es = AppStrings.spanish()
        assertEquals("5 entradas", es.historyLimitValue(5))
        assertEquals("Nueva versión: 0.3.0", es.newVersion("0.3.0"))
        assertEquals(
            "Palabra más usada: «hola» (3 veces).",
            es.topWord("hola", 3),
        )
    }

    @Test
    fun `label lists match the enum sizes in every language`() {
        for (code in listOf("es", "en", "fr", "it", "pt")) {
            val strings = AppStrings.forCode(code)
            assertEquals(KeyboardTheme.entries.size, strings.themeLabels().size)
            assertEquals(AccentColor.entries.size, strings.accentLabels().size)
            assertEquals(KeyShape.entries.size, strings.keyShapeLabels().size)
            assertEquals(KeyboardMode.entries.size, strings.keyboardModeLabels().size)
            assertEquals(TabletLayout.entries.size, strings.tabletLayoutLabels().size)
            assertEquals(KeyboardFont.entries.size, strings.fontLabels().size)
            assertEquals(KeyboardLayout.entries.size, strings.layoutLabels().size)
            assertEquals(AiEngineChoice.entries.size, strings.aiEngineLabels().size)
            assertEquals(VoiceEngineChoice.entries.size, strings.voiceEngineLabels().size)
            assertTrue(strings.tagline.isNotBlank())
            assertTrue(strings.theme.isNotBlank())
        }
    }

    @Test
    fun `voice errors map SpeechRecognizer codes`() {
        val en = AppStrings.english()
        assertEquals(en.voiceErrNetwork, en.voiceError(1))
        assertEquals(en.voiceErrNoMatch, en.voiceError(7))
        assertEquals("Voice error (42)", en.voiceError(42))
    }
}
