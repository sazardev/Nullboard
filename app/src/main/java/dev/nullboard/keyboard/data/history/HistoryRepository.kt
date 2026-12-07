package dev.nullboard.keyboard.data.history

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Typed words, pasted snippets and used emoji, capped by the user's limit and
 * stored only in the app's private SharedPreferences.
 */
class HistoryRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _entries = MutableStateFlow(load())
    val entries: StateFlow<List<HistoryEntry>> = _entries.asStateFlow()

    fun add(text: String, kind: HistoryKind, limit: Int) {
        val clean = text.trim()
        if (clean.isEmpty() || limit <= 0) return

        val previous = _entries.value
        val withoutDuplicate = previous.filterNot { it.text == clean && it.kind == kind }
        val entry = HistoryEntry(
            id = System.currentTimeMillis(),
            text = clean,
            kind = kind,
            timestamp = System.currentTimeMillis(),
        )
        val next = (listOf(entry) + withoutDuplicate).take(limit)
        _entries.value = next
        persist(next)
    }

    fun remove(id: Long) {
        val next = _entries.value.filterNot { it.id == id }
        _entries.value = next
        persist(next)
    }

    fun clear() {
        _entries.value = emptyList()
        prefs.edit().clear().apply()
    }

    private fun load(): List<HistoryEntry> {
        val raw = prefs.getString(KEY_ENTRIES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(
                        HistoryEntry(
                            id = item.getLong("id"),
                            text = item.getString("text"),
                            kind = runCatching {
                                HistoryKind.valueOf(item.getString("kind"))
                            }.getOrDefault(HistoryKind.Typed),
                            timestamp = item.optLong("timestamp"),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persist(entries: List<HistoryEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("text", entry.text)
                    put("kind", entry.kind.name)
                    put("timestamp", entry.timestamp)
                },
            )
        }
        prefs.edit().putString(KEY_ENTRIES, array.toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "nullboard_history"
        const val KEY_ENTRIES = "entries"
    }
}
