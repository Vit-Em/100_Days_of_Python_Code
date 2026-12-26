package com.flashcards.util

import com.flashcards.data.model.Flashcard
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtendedPickTest {
    private fun card(rank: Int, weight: Double = 1.0) = Flashcard("w$rank", "d$rank", "American", rank, weight = weight)

    @Test
    fun `decks and extendedPick together never take more than the outside share`() {
        for (deck in listOf(0.0, 0.05, 0.15, 0.30, 0.5)) {
            val total = deck + (1 - deck) * ExtendedPick.share(deck, hasPool = true)
            assertTrue("deck $deck gives $total", total <= Constants.OUTSIDE_MAX_SHARE + 1e-9 || deck > Constants.OUTSIDE_MAX_SHARE)
        }
        assertEquals(0.30, 0.0 + ExtendedPick.share(0.0, true), 1e-9)
        assertEquals(0.0, ExtendedPick.share(0.15, false), 1e-9)
        assertEquals(0.0, ExtendedPick.share(0.5, true), 1e-9)
    }

    @Test
    fun `a popular card is drawn more often than a rare one`() {
        val pool = listOf(card(10), card(9_000))
        val random = Random(7)
        val counts = IntArray(2)
        repeat(4_000) { counts[if (ExtendedPick.pick(pool, HashSet<Flashcard>(), random)!!.index == 10) 0 else 1]++ }
        assertTrue("${counts.toList()}", counts[0] > counts[1] * 5)
    }

    @Test
    fun `mastered cards and cards already shown are skipped, then the session starts over`() {
        val shown = HashSet<Flashcard>()
        val pool = listOf(card(1), card(2), card(3, weight = Constants.MASTERED_WEIGHT))
        val random = Random(1)
        val first = ExtendedPick.pick(pool, shown, random)!!
        val second = ExtendedPick.pick(pool, shown, random)!!
        assertTrue(first.index != second.index)
        assertTrue(listOf(first, second).none { it.index == 3 })
        val third = ExtendedPick.pick(pool, shown, random) // both were shown: the list starts over
        assertNotNull(third)
        assertTrue(third!!.index in 1..2)
    }

    @Test
    fun `a pool of mastered cards gives nothing`() {
        assertNull(ExtendedPick.pick(listOf(card(1, Constants.MASTERED_WEIGHT)), HashSet<Flashcard>(), Random(3)))
    }

    @Test
    fun `the same seed gives the same cards`() {
        val pool = (0 until 200).map { card(it * 50) }
        fun run() = (1..30).map { ExtendedPick.pick(pool, HashSet<Flashcard>(), Random(it))!!.index }
        assertEquals(run(), run())
    }
}
