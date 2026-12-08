package dev.nullboard.keyboard.ai

import dev.nullboard.keyboard.data.settings.AiEngineChoice
import dev.nullboard.keyboard.data.settings.InputLanguage

class AiEngineRegistry(
    private val heuristics: Map<InputLanguage, LocalAiEngine>,
    private val llama: LocalAiEngine,
) {
    /**
     * Always returns a usable engine for the selected language, falling back to
     * Spanish (or any registered heuristic) when the choice is missing.
     */
    fun resolve(choice: AiEngineChoice, language: InputLanguage): LocalAiEngine {
        val heuristic = heuristics[language]
            ?: heuristics[InputLanguage.Spanish]
            ?: heuristics.values.first()
        val preferred = when (choice) {
            AiEngineChoice.Heuristic -> heuristic
            AiEngineChoice.LlamaCpp -> llama
        }
        return if (preferred.isAvailable) preferred else heuristic
    }
}
