package dev.nullboard.keyboard

import android.app.Application
import dev.nullboard.keyboard.ai.AiEngineRegistry
import dev.nullboard.keyboard.ai.CommonWords
import dev.nullboard.keyboard.ai.HeuristicAiEngine
import dev.nullboard.keyboard.ai.LlamaCppEngine
import dev.nullboard.keyboard.data.history.HistoryRepository
import dev.nullboard.keyboard.data.settings.SettingsRepository

class NullboardApp : Application() {

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }

    val historyRepository: HistoryRepository by lazy { HistoryRepository(this) }

    val aiEngines: AiEngineRegistry by lazy {
        AiEngineRegistry(
            heuristic = HeuristicAiEngine(
                vocabulary = CommonWords.all,
                history = { historyRepository.entries.value.map { it.text } },
            ),
            llama = LlamaCppEngine(),
        )
    }
}
