package dev.nullboard.keyboard.handwriting

import android.content.Context
import android.content.SharedPreferences
import dev.nullboard.keyboard.data.security.LocalVault
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Private store for the handwriting templates the user taught. Coordinates are
 * normalized floats; nothing is sent anywhere.
 */
class InkTemplateRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val vault = LocalVault()

    private val _templates = MutableStateFlow(load())
    val templates: StateFlow<List<InkTemplate>> = _templates.asStateFlow()

    fun learn(label: String, strokes: List<InkStroke>, limit: Int = 400) {
        val clean = strokes.filter { it.points.size > 1 }
        if (label.isBlank() || clean.isEmpty() || limit <= 0) return
        // One template per label: teaching the same character again replaces it.
        val next = (_templates.value.filterNot { it.label == label } + InkTemplate(label, clean))
            .take(limit)
        _templates.value = next
        persist(next)
    }

    fun remove(label: String) {
        val next = _templates.value.filterNot { it.label == label }
        if (next.size == _templates.value.size) return
        _templates.value = next
        persist(next)
    }

    fun clear() {
        _templates.value = emptyList()
        prefs.edit().clear().apply()
    }

    private fun load(): List<InkTemplate> {
        val raw = prefs.getString(KEY_TEMPLATES, null)?.let(vault::open) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val label = item.getString("label")
                    val strokesArray = item.getJSONArray("strokes")
                    val strokes = buildList {
                        for (s in 0 until strokesArray.length()) {
                            val flat = strokesArray.getJSONArray(s)
                            val points = buildList {
                                var p = 0
                                while (p + 1 < flat.length()) {
                                    add(InkPoint(flat.getDouble(p).toFloat(), flat.getDouble(p + 1).toFloat()))
                                    p += 2
                                }
                            }
                            if (points.size > 1) add(InkStroke(points))
                        }
                    }
                    if (label.isNotBlank() && strokes.isNotEmpty()) {
                        add(InkTemplate(label, strokes))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persist(templates: List<InkTemplate>) {
        val array = JSONArray()
        templates.forEach { template ->
            val strokes = JSONArray()
            template.strokes.forEach { stroke ->
                val flat = JSONArray()
                stroke.points.forEach {
                    flat.put(it.x.toDouble())
                    flat.put(it.y.toDouble())
                }
                strokes.put(flat)
            }
            array.put(
                JSONObject().apply {
                    put("label", template.label)
                    put("strokes", strokes)
                },
            )
        }
        prefs.edit().putString(KEY_TEMPLATES, vault.seal(array.toString())).apply()
    }

    private companion object {
        const val PREFS_NAME = "nullboard_handwriting"
        const val KEY_TEMPLATES = "templates"
    }
}
