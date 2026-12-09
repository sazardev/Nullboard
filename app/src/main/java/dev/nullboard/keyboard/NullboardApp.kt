package dev.nullboard.keyboard

import android.app.Application
import dev.nullboard.keyboard.ai.AiEngineRegistry
import dev.nullboard.keyboard.ai.HeuristicAiEngine
import dev.nullboard.keyboard.ai.LlamaCppEngine
import dev.nullboard.keyboard.data.dictionary.UserDictionaryRepository
import dev.nullboard.keyboard.data.history.HistoryRepository
import dev.nullboard.keyboard.data.learning.NgramRepository
import dev.nullboard.keyboard.data.settings.InputLanguage
import dev.nullboard.keyboard.data.settings.SettingsRepository
import dev.nullboard.keyboard.handwriting.InkTemplateRepository
import dev.nullboard.keyboard.language.KanaDictionary
import dev.nullboard.keyboard.language.LanguageWords
import dev.nullboard.keyboard.language.PinyinDictionary

class NullboardApp : Application() {

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }

    val historyRepository: HistoryRepository by lazy { HistoryRepository(this) }

    val userDictionaryRepository: UserDictionaryRepository by lazy {
        UserDictionaryRepository(this)
    }

    val inkTemplateRepository: InkTemplateRepository by lazy {
        InkTemplateRepository(this)
    }

    val ngramRepository: NgramRepository by lazy {
        NgramRepository(this)
    }

    val aiEngines: AiEngineRegistry by lazy {
        AiEngineRegistry(
            heuristics = InputLanguage.entries.associateWith { language ->
                HeuristicAiEngine(
                    vocabulary = LanguageWords.load(this@NullboardApp, language),
                    history = { historyRepository.entries.value.map { it.text } },
                    learned = { userDictionaryRepository.entries.value.map { it.word } },
                    extraCandidates = when (language) {
                        InputLanguage.Japanese -> { prefix: String ->
                            KanaDictionary.candidates(prefix)
                        }

                        InputLanguage.Chinese -> { prefix: String ->
                            PinyinDictionary.candidates(prefix)
                        }

                        else -> { _ -> emptyList() }
                    },
                    nextWords = { context -> ngramRepository.next(context, 3) },
                )
            },
            llama = LlamaCppEngine(),
        )
    }
}
