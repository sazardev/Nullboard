package dev.nullboard.keyboard.data.history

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
 * Typed words, pasted snippets and used emoji, capped by the user's limit and
 * stored only in the app's private SharedPreferences.
 */
class HistoryRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val vault = LocalVault()

    private val writer = DebouncedWriter()

    private val _entries = MutableStateFlow(load())
    val entries: StateFlow<List<HistoryEntry>> = _entries.asStateFlow()

    private val _emojiRecents = MutableStateFlow(loadEmojiRecents())
    val emojiRecents: StateFlow<List<String>> = _emojiRecents.asStateFlow()

    fun rememberEmoji(emoji: String) {
        val next = (listOf(emoji) + _emojiRecents.value.filterNot { it == emoji })
            .take(MAX_EMOJI_RECENTS)
        if (next == _emojiRecents.value) return
        _emojiRecents.value = next
        schedulePersist()
    }

    fun add(text: String, kind: HistoryKind, limit: Int, pinned: Boolean = false) {
        val clean = text.trim()
        if (clean.isEmpty() || limit <= 0) return

        val now = System.currentTimeMillis()
        val previous = _entries.value
        val duplicate = previous.firstOrNull { it.text == clean && it.kind == kind }
        val withoutDuplicate = previous.filterNot { it.text == clean && it.kind == kind }
        val entry = HistoryEntry(
            id = now,
            text = clean,
            kind = kind,
            timestamp = now,
            pinned = pinned || (duplicate?.pinned == true),
        )
        _entries.value = HistoryOrdering.order(listOf(entry) + withoutDuplicate, limit)
        schedulePersist()
    }

    fun togglePin(id: Long) {
        val next = _entries.value.map { entry ->
            if (entry.id == id) entry.copy(pinned = !entry.pinned) else entry
        }
        if (next == _entries.value) return
        _entries.value = HistoryOrdering.order(next, _entries.value.size)
        schedulePersist()
    }

    fun remove(id: Long) {
        val next = _entries.value.filterNot { it.id == id }
        _entries.value = next
        schedulePersist()
    }

    fun clear() {
        writer.cancelPending()
        _entries.value = emptyList()
        _emojiRecents.value = emptyList()
        prefs.edit().clear().apply()
    }

    /** Persists the pending snapshot now (called when the IME detaches). */
    fun flush() = writer.flush { persistAll() }

    private fun schedulePersist() {
        writer.schedule { persistAll() }
    }

    private fun persistAll() {
        persist(_entries.value)
        prefs.edit()
            .putString(
                KEY_EMOJI_RECENTS,
                vault.seal(JSONArray(_emojiRecents.value).toString()),
            )
            .apply()
    }

    private fun load(): List<HistoryEntry> {
        val raw = prefs.getString(KEY_ENTRIES, null)?.let(vault::open) ?: return emptyList()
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
                            pinned = item.optBoolean("pinned", false),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun loadEmojiRecents(): List<String> {
        val raw = prefs.getString(KEY_EMOJI_RECENTS, null)?.let(vault::open) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList { for (i in 0 until array.length()) add(array.getString(i)) }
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
                    put("pinned", entry.pinned)
                },
            )
        }
        prefs.edit().putString(KEY_ENTRIES, vault.seal(array.toString())).apply()
    }

    private companion object {
        const val PREFS_NAME = "nullboard_history"
        const val KEY_ENTRIES = "entries"
        const val KEY_EMOJI_RECENTS = "emoji_recents"
        const val MAX_EMOJI_RECENTS = 24
    }
}
