package dev.nullboard.keyboard.data.persistence

import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/**
 * Coalesces bursts of writes (one per typed word) into a single deferred
 * serialization on a background thread. The task reads the latest snapshot
 * when it finally runs, so repeated schedules only keep the last one alive.
 */
class DebouncedWriter(private val delayMs: Long = DEFAULT_DELAY_MS) {

    private val executor: ScheduledExecutorService =
        Executors.newSingleThreadScheduledExecutor { runnable ->
            Thread(runnable, "nullboard-persist").apply { isDaemon = true }
        }

    private var pending: ScheduledFuture<*>? = null

    @Synchronized
    fun schedule(task: () -> Unit) {
        pending?.cancel(false)
        pending = executor.schedule({ runCatching { task() } }, delayMs, TimeUnit.MILLISECONDS)
    }

    /** Runs [task] on the writer thread as soon as queued, skipping the delay. */
    @Synchronized
    fun flush(task: () -> Unit) {
        pending?.cancel(false)
        pending = null
        executor.execute { runCatching { task() } }
    }

    @Synchronized
    fun cancelPending() {
        pending?.cancel(false)
        pending = null
    }

    private companion object {
        const val DEFAULT_DELAY_MS = 1500L
    }
}
