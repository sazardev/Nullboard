package dev.nullboard.keyboard.data.learning

import android.content.Context
import android.content.SharedPreferences
import dev.nullboard.keyboard.data.persistence.DebouncedWriter
import dev.nullboard.keyboard.data.security.LocalVault
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Private store for the n-grams learned from typing. It never leaves the app's
 * own SharedPreferences and can be wiped from settings.
 */
class NgramRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val vault = LocalVault()

    private val writer = DebouncedWriter()

    private val _entries = MutableStateFlow(load())
    val entries: StateFlow<List<NgramEntry>> = _entries.asStateFlow()

    @Volatile
    private var index: Map<List<String>, List<String>> = NgramModel.index(_entries.value)

    fun learn(context: List<String>, word: String) {
        val next = NgramModel.learn(_entries.value, context, word, MAX_ENTRIES)
        if (next == _entries.value) return
        _entries.value = next
        index = NgramModel.index(next)
        // Deferred and coalesced: encrypting the whole model on every word
        // used to block the IME thread while typing.
        writer.schedule { persist(_entries.value) }
    }

    fun next(context: List<String>, limit: Int): List<String> {
        if (limit <= 0) return emptyList()
        val clean = context.takeLast(NgramModel.MAX_CONTEXT).map { it.lowercase() }
        for (size in clean.size downTo 1) {
            val matches = index[clean.takeLast(size)]
            if (!matches.isNullOrEmpty()) return matches.take(limit)
        }
        return emptyList()
    }

    /** Persists the pending snapshot now (called when the IME detaches). */
    fun flush() = writer.flush { persist(_entries.value) }

    fun topWords(limit: Int): List<Pair<String, Int>> =
        NgramModel.topWords(_entries.value, limit)

    fun clear() {
        writer.cancelPending()
        _entries.value = emptyList()
        index = emptyMap()
        prefs.edit().clear().apply()
    }

    private fun load(): List<NgramEntry> {
        val raw = prefs.getString(KEY_ENTRIES, null)?.let(vault::open) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val tokensArray = item.getJSONArray("tokens")
                    val tokens = buildList {
                        for (t in 0 until tokensArray.length()) add(tokensArray.getString(t))
                    }
                    if (tokens.isNotEmpty()) add(NgramEntry(tokens, item.optInt("count", 1)))
                }
            }.sortedWith(compareByDescending<NgramEntry> { it.count })
        }.getOrDefault(emptyList())
    }

    private fun persist(entries: List<NgramEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("tokens", JSONArray(entry.tokens))
                    put("count", entry.count)
                },
            )
        }
        prefs.edit().putString(KEY_ENTRIES, vault.seal(array.toString())).apply()
    }

    private companion object {
        const val PREFS_NAME = "nullboard_ngrams"
        const val KEY_ENTRIES = "entries"
        const val MAX_ENTRIES = 3000
    }
}
