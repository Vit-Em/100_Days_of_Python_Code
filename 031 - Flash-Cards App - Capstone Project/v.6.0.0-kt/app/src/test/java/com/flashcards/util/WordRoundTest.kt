package com.flashcards.util

import com.flashcards.data.model.Flashcard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class WordRoundTest {

    private fun card(i: Int) = Flashcard("w$i", "d$i", "German", i)

    private fun WordRound.draw(times: Int) = (1..times).mapNotNull { nextRepeat(null) }

    @Test
    fun `a word comes back after about ten cards, then three times in all`() {
        val round = WordRound()
        val a = card(1)
        round.nextRepeat(null)
        round.answer(a, true)
        assertTrue(round.draw(9).isEmpty())
        assertSame(a, round.nextRepeat(null))
        round.answer(a, true)
        assertSame(a, round.draw(60).first())
        round.answer(a, true)
        assertSame(a, round.draw(200).first())
        round.answer(a, true)
        assertTrue(round.draw(500).isEmpty()) // three repeats done
    }

    @Test
    fun `never two repeats in a row`() {
        val round = WordRound()
        (1..5).forEach { round.answer(card(it), true) }
        round.draw(20)
        val drawn = (1..6).map { round.nextRepeat(null) != null }
        assertTrue(drawn.zipWithNext().none { (a, b) -> a && b })
    }

    @Test
    fun `list holds fifty words and restarts when all repeats are done`() {
        val round = WordRound()
        val cards = (1..60).map(::card)
        cards.forEach { round.answer(it, true) }
        assertEquals(WordRound.SIZE, round.size)
        val completions = (1..WordRound.REPEATS).flatMap { cards.take(WordRound.SIZE).map { c -> round.answer(c, true) } }
        assertEquals(1, completions.count { it })
        assertTrue(completions.last())
        assertEquals(0, round.size)
        assertNull(round.nextRepeat(null))
    }

    @Test
    fun `unknown starts the repeats over`() {
        val round = WordRound()
        val a = card(1)
        round.answer(a, true)
        round.answer(a, true)
        round.answer(a, true)
        round.answer(a, false)
        assertSame(a, round.draw(10).single())
    }
}
