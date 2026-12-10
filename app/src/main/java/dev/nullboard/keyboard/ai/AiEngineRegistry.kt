package dev.nullboard.keyboard.ai

import dev.nullboard.keyboard.data.settings.AiEngineChoice
import dev.nullboard.keyboard.data.settings.InputLanguage
import java.util.concurrent.ConcurrentHashMap

/**
 * Resolves the engine for a language, building it lazily on first use.
 * Eagerly loading every language's vocabulary (hundreds of thousands of
 * words) used to slow down the first keyboard show.
 */
class AiEngineRegistry(
    private val provider: (InputLanguage) -> LocalAiEngine,
    private val llama: LocalAiEngine,
) {

    private val cache = ConcurrentHashMap<InputLanguage, LocalAiEngine>()

    /**
     * Always returns a usable engine for the selected language, falling back to
     * Spanish (or any registered heuristic) when the choice is missing.
     */
    fun resolve(choice: AiEngineChoice, language: InputLanguage): LocalAiEngine {
        val heuristic = runCatching { heuristicFor(language) }
            .getOrElse { runCatching { heuristicFor(InputLanguage.Spanish) }.getOrNull() }
            ?: llama
        val preferred = when (choice) {
            AiEngineChoice.Heuristic -> heuristic
            AiEngineChoice.LlamaCpp -> llama
        }
        return if (preferred.isAvailable) preferred else heuristic
    }

    private fun heuristicFor(language: InputLanguage): LocalAiEngine =
        cache.computeIfAbsent(language) { provider(it) }
}
