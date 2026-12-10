package dev.nullboard.keyboard.data.dictionary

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
 * Private, on-device dictionary that learns the words the user types and feeds
 * them back into suggestions. It never leaves the app's storage.
 */
class UserDictionaryRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val vault = LocalVault()

    private val writer = DebouncedWriter()

    private val _entries = MutableStateFlow(load())
    val entries: StateFlow<List<LearnedWord>> = _entries.asStateFlow()

    fun learn(word: String, limit: Int) {
        val next = LearnedWords.learn(_entries.value, word, limit)
        if (next == _entries.value) return
        _entries.value = next
        writer.schedule { persist(_entries.value) }
    }

    fun trim(limit: Int) {
        val next = LearnedWords.trim(_entries.value, limit)
        if (next == _entries.value) return
        _entries.value = next
        writer.schedule { persist(_entries.value) }
    }

    /** Persists the pending snapshot now (called when the IME detaches). */
    fun flush() = writer.flush { persist(_entries.value) }

    fun clear() {
        writer.cancelPending()
        _entries.value = emptyList()
        prefs.edit().clear().apply()
    }

    private fun load(): List<LearnedWord> {
        val raw = prefs.getString(KEY_ENTRIES, null)?.let(vault::open) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val word = item.getString("word")
                    if (word.isNotBlank()) {
                        add(LearnedWord(word, item.optInt("count", 1)))
                    }
                }
            }.sortedWith(compareByDescending<LearnedWord> { it.count }.thenBy { it.word })
        }.getOrDefault(emptyList())
    }

    private fun persist(entries: List<LearnedWord>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("word", entry.word)
                    put("count", entry.count)
                },
            )
        }
        prefs.edit().putString(KEY_ENTRIES, vault.seal(array.toString())).apply()
    }

    private companion object {
        const val PREFS_NAME = "nullboard_dictionary"
        const val KEY_ENTRIES = "entries"
    }
}
