package com.flashcards.games

import com.flashcards.data.model.Flashcard
import com.flashcards.games.TranslationGame.Trap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TranslationGameTest {

    private fun card(word: String, def: String, index: Int) = Flashcard(word, def, "British", index)

    private val affect = card("affect", "влиять", 0)
    private val pool = listOf(
        affect,
        card("effect", "эффект", 1),
        card("desert", "пустыня", 2),
        card("house", "дом", 3),
        card("mouse", "мышь", 4),
    )

    @Test
    fun `edit distance counts changes up to the limit and is null beyond it`() {
        assertEquals(1, editDistance("affect", "effect", 2))
        assertEquals(1, editDistance("desert", "dessert", 2))
        assertEquals(0, editDistance("same", "same", 2))
        assertEquals(1, editDistance("kitten", "sitten", 2))
        assertEquals(2, editDistance("flaw", "lawn", 2))
        assertNull(editDistance("house", "elephant", 2))
        assertNull(editDistance("abc", "xyz", 2))
    }

    @Test
    fun `about half of the questions are wrong and the share is stable`() {
        val game = TranslationGame(Random(42))
        val n = 4000
        val wrong = (0 until n).count { !game.question(affect, pool).isCorrect }
        assertTrue("wrong share was ${100.0 * wrong / n} %", wrong in (n * 45 / 100)..(n * 55 / 100))
    }

    @Test
    fun `a trap is never the true translation, also with equal translations in the pool`() {
        val tricky = pool + card("affects", "ВЛИЯТЬ", 5) + card("afflict", "влиять", 6)
        val game = TranslationGame(Random(7))
        repeat(3000) {
            val q = game.question(affect, tricky)
            if (!q.isCorrect) assertTrue(!q.shown.equals(affect.def, ignoreCase = true))
            else assertEquals(affect.def, q.shown)
        }
    }

    @Test
    fun `the closest spelling is chosen as the trap`() {
        val game = TranslationGame(Random(1))
        val wrong = (0 until 200).map { game.question(affect, pool) }.filter { !it.isCorrect }
        assertTrue(wrong.isNotEmpty())
        wrong.forEach {
            assertEquals(Trap.SIMILAR, it.trap)
            assertEquals("эффект", it.shown) // effect: distance 1, the others are further away
        }
    }

    @Test
    fun `without a similar word the neighbour in the frequency order is the trap`() {
        val far = listOf(card("apple", "яблоко", 10), card("table", "стол", 11), card("river", "река", 30))
        val game = TranslationGame(Random(3))
        val wrong = (0 until 200).map { game.question(far[0], far) }.filter { !it.isCorrect }
        assertTrue(wrong.isNotEmpty())
        wrong.forEach {
            assertEquals(Trap.NEIGHBOR, it.trap)
            assertEquals("стол", it.shown) // index 11 is next to index 10
        }
    }

    @Test
    fun `a pool without other words gives only correct questions and the star is ignored`() {
        val game = TranslationGame(Random(5))
        val alone = listOf(card("ist*", "является", 0), card("ist", "это", 1)) // same word, '*' only marks several cards
        repeat(100) { assertTrue(game.question(alone[0], alone).isCorrect) }
    }
}
