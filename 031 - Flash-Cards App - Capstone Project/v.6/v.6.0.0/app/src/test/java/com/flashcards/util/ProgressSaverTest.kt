package com.flashcards.util

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicInteger

@OptIn(ExperimentalCoroutinesApi::class)
class ProgressSaverTest {

    private val written = mutableListOf<String>()
    private val results = mutableListOf<Boolean>()
    private var snapshots = 0

    private fun TestScope.saver(
        enabled: () -> Boolean = { true },
        write: (String) -> Unit = { written.add(it) },
    ) = ProgressSaver(
        scope = backgroundScope,
        io = StandardTestDispatcher(testScheduler),
        snapshot = { "state ${++snapshots}" },
        write = write,
        enabled = enabled,
        onResult = { ok, _ -> results.add(ok) },
    )

    /** Moves virtual time forward and lets everything due run (the timer fires at the end of the step). */
    private fun TestScope.pass(ms: Long) {
        advanceTimeBy(ms + 1)
        runCurrent()
    }

    @Test
    fun `nothing changed means no snapshot and no write`() = runTest {
        val saver = saver()
        saver.flush()
        advanceUntilIdle()
        assertEquals(0, snapshots)
        assertTrue(written.isEmpty())
    }

    @Test
    fun `a change is written within two seconds and then the buffer is empty`() = runTest {
        val saver = saver()
        saver.markDirty()
        pass(1998) // time is 1999 ms now
        assertTrue("not before the interval", written.isEmpty())
        pass(2)
        assertEquals(1, written.size)
        saver.flush() // already saved: no second write
        advanceUntilIdle()
        assertEquals(1, written.size)
        assertEquals(listOf(true), results)
    }

    @Test
    fun `flush writes at once on a screen change`() = runTest {
        val saver = saver()
        saver.markDirty()
        saver.flush()
        runCurrent()
        assertEquals(1, written.size)
    }

    @Test
    fun `a change during a write is not lost`() = runTest {
        lateinit var saver: ProgressSaver<String>
        saver = saver(write = { text ->
            written.add(text)
            if (written.size == 1) saver.markDirty() // the user answers while the first write runs
        })
        saver.markDirty()
        pass(2000)
        assertEquals(1, written.size)
        pass(2000)
        assertEquals(2, written.size)
        assertEquals(listOf("state 1", "state 2"), written)
    }

    @Test
    fun `a failed write keeps the changes, never throws and retries with a growing wait`() = runTest {
        var attempts = 0
        val saver = saver(write = {
            attempts++
            if (attempts <= 2) throw IOException("disk full")
            written.add(it)
        })
        saver.markDirty()
        pass(2000)
        assertEquals(1, attempts) // failed
        pass(3000)
        assertEquals(1, attempts) // the wait doubled: 4 s, not 2 s
        pass(1000)
        assertEquals(2, attempts) // failed again
        pass(7000)
        assertEquals(2, attempts) // 8 s
        pass(1000)
        assertEquals(3, attempts) // worked
        assertEquals(listOf(false, false, true), results)
        assertEquals(1, written.size)
        saver.flush() // buffer is empty now
        advanceUntilIdle()
        assertEquals(3, attempts)
    }

    @Test
    fun `saving switched off writes nothing, switching on writes what was collected`() = runTest {
        var on = false
        val saver = saver(enabled = { on })
        saver.markDirty()
        pass(5000)
        assertTrue(written.isEmpty())
        on = true
        saver.flush()
        runCurrent()
        assertEquals(1, written.size)
    }

    @Test
    fun `a hung write is reported after the timeout and never doubled`() = runTest {
        val gate = CountDownLatch(1)
        val writes = AtomicInteger()
        val pool = Executors.newSingleThreadExecutor()
        try {
            val saver = ProgressSaver(
                scope = backgroundScope,
                io = pool.asCoroutineDispatcher(),
                snapshot = { "state" },
                write = {
                    writes.incrementAndGet()
                    gate.await() // the disk does not answer
                },
                onResult = { ok, error -> if (!ok) errors.add(error) else results.add(true) },
            )
            saver.markDirty()
            pass(2000)
            waitUntil { writes.get() == 1 }
            pass(3000) // the 3 s timeout runs out: the caller is free, an error is reported
            assertEquals(1, errors.size)
            assertTrue(errors[0] is TimeoutException)
            pass(12_000) // retries come, but the first write is still running: no second write
            assertEquals(1, writes.get())

            gate.countDown() // the disk answers
            waitUntil { writes.get() == 1 && pool.submit { }.get(1, TimeUnit.SECONDS) == null }
            pass(40_000)
            waitUntil { writes.get() == 2 }
            Thread.sleep(100)
            runCurrent()
            assertTrue("saved after the disk came back", results.contains(true))
        } finally {
            gate.countDown()
            pool.shutdownNow()
        }
    }

    private val errors = mutableListOf<Throwable?>()

    private fun waitUntil(condition: () -> Boolean) {
        val end = System.currentTimeMillis() + 5000
        while (!condition() && System.currentTimeMillis() < end) Thread.sleep(5)
        assertTrue("waited for a background thread", condition())
    }
}
