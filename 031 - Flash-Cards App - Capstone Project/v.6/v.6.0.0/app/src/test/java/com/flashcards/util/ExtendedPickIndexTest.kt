package com.flashcards.util

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtendedPickIndexTest {
    private fun index(vararg ranks: Int) = ExtendedPickIndex(ranks, ByteArray(ranks.size) { 1 })

    @Test
    fun `an empty index draws nothing`() {
        assertEquals(-1, ExtendedPickIndex.EMPTY.draw(Random(1)))
        assertEquals(0.0, ExtendedPickIndex.EMPTY.total, 0.0)
    }

    @Test
    fun `a popular rank is drawn far more often than a rare one`() {
        val idx = index(10, 9_000)
        val random = Random(5)
        val counts = IntArray(2)
        repeat(5_000) { counts[idx.draw(random)]++ }
        assertTrue("${counts.toList()}", counts[0] > counts[1] * 5)
    }

    @Test
    fun `every position can be drawn and none outside`() {
        val idx = index(0, 100, 200, 300)
        val random = Random(9)
        val seen = HashSet<Int>()
        repeat(2_000) { seen.add(idx.draw(random)) }
        assertEquals(setOf(0, 1, 2, 3), seen)
    }

    @Test
    fun `the same seed gives the same positions`() {
        val idx = index(*IntArray(300) { it * 20 })
        fun run() = (1..40).map { idx.draw(Random(it)) }
        assertEquals(run(), run())
    }

    @Test
    fun `the total grows with the size and matches the weight of a single card`() {
        assertEquals(1.0, index(0).total, 1e-9)
        assertEquals(1.0 / (1.0 + 1000 / ExtendedPick.RANK_SCALE), index(1000).total, 1e-9)
        assertTrue(index(0, 0).total > index(0).total)
    }
}
