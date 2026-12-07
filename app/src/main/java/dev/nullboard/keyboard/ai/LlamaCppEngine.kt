package dev.nullboard.keyboard.ai

/**
 * Extension point for a real on-device LLM (llama.cpp, MediaPipe, MLC...).
 * It intentionally reports itself as unavailable so the UI can fall back to
 * [HeuristicAiEngine] instead of pretending a model is installed.
 */
class LlamaCppEngine : LocalAiEngine {
    override val id: String = "llama_cpp"
    override val displayName: String = "Llama.cpp"
    override val isAvailable: Boolean = false

    override fun suggestions(textBeforeCursor: String, limit: Int): List<String> = emptyList()

    override fun rewrite(text: String, action: RewriteAction): String = text
}
