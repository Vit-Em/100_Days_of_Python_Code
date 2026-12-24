package com.flashcards.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class StatsDaysTest {

    private val now = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 2, 14, 30, 0) }.timeInMillis

    @Test
    fun `last days end today and cross the month boundary`() {
        assertEquals(listOf("2026-10-31", "2026-11-01", "2026-11-02"), lastDays(3, now))
        assertEquals(7, lastDays(7, now).size)
    }

    @Test
    fun `all days run from the first learning day to today`() {
        assertEquals(listOf("2026-10-30", "2026-10-31", "2026-11-01", "2026-11-02"), daysSince("2026-10-30", now))
        assertEquals(lastDays(7, now), daysSince(null, now)) // no history yet
        assertEquals(listOf("2026-11-02"), daysSince("2026-11-02", now))
    }

    @Test
    fun `session and reaction time survive the index file and old day lines still load`() {
        val store = ProgressStore(java.io.File("unused"))
        val midnight = nextMidnight(now)
        store.addSessionTime(midnight - 4000, midnight + 1000) // split between two days
        store.recordDay("2026-11-02", "German", known = true, mastered = false, reactionMs = 1500)
        store.recordDay("2026-11-02", "German", known = false, mastered = false) // too slow: no reaction

        val copy = ProgressStore(java.io.File("unused"))
        copy.parse(store.serialize() + "D\t2026-11-01\tGerman\t3\t2\t1\n")
        assertEquals(4000L, copy.day("2026-11-02", ProgressStore.SESSION)!!.sessionMs)
        assertEquals(1000L, copy.day("2026-11-03", ProgressStore.SESSION)!!.sessionMs)
        val day = copy.day("2026-11-02", "German")!!
        assertEquals(listOf(1500L, 1L), listOf(day.reactionMs, day.reactions.toLong()))
        val old = copy.day("2026-11-01", "German")!!
        assertEquals(listOf(3L, 0L), listOf(old.known.toLong(), old.sessionMs))
    }

    @Test
    fun `daily log counts known, unknown and mastered and survives the index file`() {
        val store = ProgressStore(java.io.File("unused"))
        store.recordDay("2026-11-02", "German", known = true, mastered = false)
        store.recordDay("2026-11-02", "German", known = true, mastered = true)
        store.recordDay("2026-11-02", "German", known = false, mastered = false)
        store.recordDay("2026-11-01", "American", known = true, mastered = false)

        val copy = ProgressStore(java.io.File("unused"))
        copy.parse(store.serialize())
        val day = copy.day("2026-11-02", "German")!!
        assertEquals(listOf(2, 1, 1), listOf(day.known, day.unknown, day.mastered))
        assertEquals("2026-11-01", copy.firstDay())
        assertNull(copy.day("2026-11-02", "British"))
    }
}
