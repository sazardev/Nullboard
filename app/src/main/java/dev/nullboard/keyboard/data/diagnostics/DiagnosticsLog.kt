package dev.nullboard.keyboard.data.diagnostics

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory ring buffer of technical events. It never stores typed text,
 * clipboard content, words or file contents: only counts, names and outcomes.
 */
object DiagnosticsLog {

    private const val MAX_ENTRIES = 80
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val _entries = MutableStateFlow<List<String>>(emptyList())
    val entries: StateFlow<List<String>> = _entries.asStateFlow()

    fun log(event: String) {
        val stamp = timeFormat.format(Date())
        _entries.value = (_entries.value + "$stamp  $event").takeLast(MAX_ENTRIES)
    }

    fun clear() {
        _entries.value = emptyList()
    }

    fun report(checks: List<HealthCheck.Check>): String = buildString {
        appendLine("Nullboard · informe de diagnóstico")
        checks.forEach { appendLine("${it.status.marker} ${it.title}: ${it.detail}") }
        appendLine()
        appendLine("Registro reciente:")
        _entries.value.takeLast(30).forEach { appendLine(it) }
    }
}
