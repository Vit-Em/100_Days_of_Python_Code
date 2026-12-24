package com.flashcards.util

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Saves the progress safely: the main thread only marks "changed" and takes a snapshot (a cheap copy [T]); the text and the write run in the background.
 *  - "Changed" is cleared only after a successful write; a failed or hung write keeps it, the next try comes later
 *    (the wait doubles per failure, at most [maxBackoffMs]), the app never crashes on a write error.
 *  - A write that takes longer than [timeoutMs] is abandoned by the caller (reported as an error); no second write starts
 *    until the first one has really ended, so two writes never touch the file at once.
 *  - Nothing changed (or saving switched off) = no snapshot, no write.
 * All calls and the state belong to the thread of [scope] (the main thread); only [write] runs on [io].
 */
class ProgressSaver<T>(
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher,
    private val snapshot: () -> T,
    private val write: (T) -> Unit,
    private val enabled: () -> Boolean = { true },
    private val intervalMs: Long = 2000,
    private val timeoutMs: Long = 3000,
    private val maxBackoffMs: Long = 30_000,
    private val onResult: (ok: Boolean, error: Throwable?) -> Unit = { _, _ -> },
) {
    private var version = 0L // grows with every change
    private var savedVersion = 0L // the version the last successful write contained
    private var failures = 0
    private var waiting = false // a timer is running
    private val inFlight = AtomicBoolean(false)

    /** Something changed: it is written within [intervalMs]. */
    fun markDirty() {
        version++
        schedule()
    }

    /** Writes now if something changed (screen change, leaving the app); otherwise nothing happens. */
    fun flush() {
        if (version == savedVersion || !enabled()) return
        if (!inFlight.compareAndSet(false, true)) {
            schedule() // the previous write is still running: try again later
            return
        }
        val saving = version
        val text = try {
            snapshot()
        } catch (e: Exception) {
            inFlight.set(false)
            fail(e)
            return
        }
        // The result travels in a CompletableDeferred, so an exception of the write never leaves the coroutine
        // (it would otherwise cancel or crash the parent scope).
        val result = CompletableDeferred<Throwable?>()
        scope.launch(io) {
            try {
                write(text)
                result.complete(null)
            } catch (e: CancellationException) {
                result.cancel()
                throw e
            } catch (e: Exception) {
                result.complete(e)
            } finally {
                inFlight.set(false)
            }
        }
        scope.launch {
            val outcome = withTimeoutOrNull(timeoutMs) { result.await() }
            // withTimeoutOrNull gives null both for a successful write and for a timeout: tell them apart by the result.
            val error = if (!result.isCompleted) TimeoutException("write took longer than $timeoutMs ms") else outcome
            if (error == null) {
                savedVersion = saving
                failures = 0
                onResult(true, null)
                if (version != savedVersion) schedule() // changed while writing
            } else {
                fail(error)
            }
        }
    }

    private fun fail(error: Throwable) {
        failures++
        onResult(false, error)
        schedule()
    }

    private fun schedule() {
        if (waiting) return
        waiting = true
        val wait = (intervalMs shl failures.coerceAtMost(5)).coerceAtMost(maxBackoffMs)
        scope.launch {
            delay(wait)
            waiting = false
            flush()
        }
    }
}
