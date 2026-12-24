package com.flashcards.games

import com.flashcards.data.model.Flashcard
import com.flashcards.util.PosCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MastersWordGameTest {
    private fun card(i: Int, weight: Double = 2.0) = Flashcard("w$i", "перевод$i", "British", i, weight = weight)
    private val window = (1..30).map { card(it, 1.0) }

    @Test
    fun theTimeIsNeverZeroAndStaysInTheRange() {
        assertEquals(3000L, MastersWordTiming.valid(null))
        assertEquals(3000L, MastersWordTiming.valid(0))
        assertEquals(3000L, MastersWordTiming.valid(-5))
        assertEquals(500L, MastersWordTiming.valid(100))
        assertEquals(500L, MastersWordTiming.valid(500))
        assertEquals(10_000L, MastersWordTiming.valid(99_999))
        assertEquals(2500L, MastersWordTiming.valid(2500))
    }

    @Test
    fun levelOneGivesTheSameTimeToEveryCard() {
        assertTrue((0 until MastersWordGame.ROUND).all { MastersWordTiming.limitMs(1, 2000, it) == 2000L })
        assertEquals(3000L, MastersWordTiming.limitMs(1, 0, 4)) // zero is replaced by the default
    }

    @Test
    fun levelTwoTimeRunsDownInTenParts() {
        val times = (0 until MastersWordGame.ROUND).map { MastersWordTiming.limitMs(2, 3000, it) }
        assertEquals(listOf(3000L, 2730L, 2460L, 2190L, 1920L, 1650L, 1380L, 1110L, 840L, 570L), times)
        assertEquals(listOf(500L, 480L, 460L), (0..2).map { MastersWordTiming.limitMs(2, 500, it) })
        assertTrue((0..20).all { MastersWordTiming.limitMs(2, 5000, it) >= MastersWordTiming.FLOOR_MS })
    }

    @Test
    fun hardestAreTheHeaviestCardsAboveTheThreshold() {
        val cards = (1..20).map { card(it, 1.0 + it * 0.1) } + card(99, 1.2)
        val hardest = MastersWordGame.hardest(cards)
        assertEquals(12, hardest.size)
        assertEquals((20 downTo 9).map { "w$it" }, hardest.map { it.word })
        assertTrue(hardest.all { it.weight > MastersWordGame.HARD_WEIGHT })
        assertEquals(0, MastersWordGame.hardest(window).size)
    }

    @Test
    fun oneNetUnknownMakesAWordHardAndAWordIsAskedOnce() {
        val cards = listOf(card(1, 1.2), card(2, 1.0), card(3, 1.0001), Flashcard("w1", "другой перевод", "British", 9, weight = 2.0))
        val hardest = MastersWordGame.hardest(cards)
        assertEquals(listOf("w1", "w3"), hardest.map { it.word }) // w2 is at the start weight, w1 counts once (the heavier card)
        assertEquals("другой перевод", hardest[0].def)
    }

    @Test
    fun partOfSpeechQuestionHasTheTrueCategoryAmongTwoOthers() {
        val pos = PosCategories(mapOf("Noun" to setOf("noun"), "сущ" to setOf("noun")))
        val c = Flashcard("w", "п", "British", 1, wordPart = "Noun", defPart = "сущ", weight = 2.0)
        val q = MastersWordGame.posQuestion(c, pos, { "L:$it" }, Random(3))
        assertEquals(3, q.choices.size)
        assertEquals(3, q.choices.distinct().size)
        assertEquals("L:noun", q.choices[q.correct])
        val run = MastersWordRun((1..12).map { c }, window, 1, 3000, Random(2), { MastersWordGame.posQuestion(it, pos, { s -> "L:$s" }) }, true)
        assertTrue(run.state().posMode)
    }

    @Test
    fun questionHasThreeDistinctChoicesWithTheTrueOne() {
        val q = MastersWordGame.question(card(5), window, Random(1))
        assertEquals(3, q.choices.size)
        assertEquals(3, q.choices.distinct().size)
        assertEquals("перевод5", q.choices[q.correct])
    }

    private fun run(level: Int = 1, start: Long = 3000) = MastersWordRun((1..12).map { card(it) }, window, level, start, Random(2))
    private fun MastersWordRun.right() = state().question!!.correct
    private fun MastersWordRun.wrong() = state().question!!.choices.indices.first { it != right() }
    private fun MastersWordRun.answer(choice: Int) { select(choice); confirm() }

    @Test
    fun onlyASelectedAndConfirmedVariantIsAnAnswer() {
        val r = run()
        r.select(r.right())
        assertEquals(0, r.state().correct)
        assertEquals(0, r.state().index)
        r.confirm()
        assertEquals(1, r.state().correct)
        assertEquals(MastersWordOutcome.RIGHT, r.records[0].outcome)
    }

    @Test
    fun confirmWithoutASelectionDoesNothing() {
        val r = run()
        r.confirm()
        assertEquals(0, r.state().index)
    }

    @Test
    fun aSelectedButNotConfirmedVariantIsATimeOut() {
        val r = run()
        r.select(r.right())
        r.timeOut()
        assertEquals(0, r.state().correct)
        assertEquals(1, r.state().index)
        assertEquals(MastersWordOutcome.TIMEOUT, r.records[0].outcome)
        assertNull(r.records[0].chosen)
        assertNull(r.state().selected) // the next card starts clean
    }

    @Test
    fun mistakesAndTimeOutsNeverEndTheRoundBeforeTenCards() {
        val r = run()
        repeat(3) { r.timeOut() }
        r.answer(r.wrong())
        assertFalse(r.state().finished)
        assertEquals(4, r.state().index)
        repeat(MastersWordGame.ROUND - 4) { r.answer(r.right()) }
        assertTrue(r.state().finished)
        assertEquals(MastersWordGame.ROUND, r.records.size)
        assertEquals(MastersWordGame.ROUND - 4, r.state().correct)
    }

    @Test
    fun theThirdMissedAnswerAsksOnceAboutTheTimeAndTheRoundGoesOn() {
        val r = run()
        r.timeOut()
        r.timeOut()
        assertFalse(r.state().askTime)
        r.timeOut()
        assertTrue(r.state().askTime)
        assertFalse(r.state().finished) // the round is not over
        r.timeAnswered()
        assertFalse(r.state().askTime)
        r.timeOut() // a fourth miss does not ask again
        assertFalse(r.state().askTime)
        assertEquals(4, r.records.size)
    }

    @Test
    fun wrongAnswersDoNotCountAsMissedAnswers() {
        val r = run()
        repeat(5) { r.answer(r.wrong()) }
        assertFalse(r.state().askTime)
    }

    @Test
    fun aCleanRunEndsAfterTenCardsWithTheLevelTwoTimes() {
        val r = run(level = 2)
        val limits = ArrayList<Long>()
        repeat(MastersWordGame.ROUND) { limits.add(r.state().limitMs); r.answer(r.right()) }
        assertTrue(r.state().finished)
        assertEquals(MastersWordGame.ROUND, r.state().correct)
        assertEquals((0 until MastersWordGame.ROUND).map { MastersWordTiming.limitMs(2, 3000, it) }, limits)
        assertEquals(MastersWordGame.ROUND, r.records.size)
    }
}
