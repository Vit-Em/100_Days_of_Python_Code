package com.flashcards.games

import com.flashcards.util.PosCategories
import com.flashcards.data.model.Flashcard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PartOfSpeechGameTest {

    private val csv = """
        text,categories,uses
        "Noun, singular or mass",noun,100
        "Существительное, единственное число",noun,100
        Verb,verb,50
        глагол,verb,50
        "verb, noun",noun;verb,5
        Titel,other,1
    """.trimIndent()

    private val categories = PosCategories.parse(csv)

    private fun card(word: String, wordPart: String, defPart: String) =
        Flashcard(word, "перевод", "German", 0, wordPart = wordPart, defPart = defPart)

    @Test
    fun `the table is read with quoted commas and several categories`() {
        assertEquals("noun", categories.single("Noun, singular or mass"))
        assertEquals("verb", categories.single("Verb"))
        assertNull(categories.single("verb, noun")) // two categories: ambiguous
        assertNull(categories.single("Titel")) // other is not asked
        assertNull(categories.single("unknown text"))
    }

    @Test
    fun `only unambiguous cards are asked`() {
        assertEquals("noun", categories.of(card("Haus", "Noun, singular or mass", "Существительное, единственное число")))
        assertNull(categories.of(card("Haus*", "Noun, singular or mass", "Существительное, единственное число"))) // several cards
        assertNull(categories.of(card("laufen", "Verb", "Существительное, единственное число"))) // the sides disagree
        assertNull(categories.of(card("x", "verb, noun", "глагол")))
    }

    @Test
    fun `about half of the questions are wrong and a wrong label is never the true one`() {
        val game = PartOfSpeechGame(categories, { "label:$it" }, Random(11))
        val noun = card("Haus", "Noun, singular or mass", "Существительное, единственное число")
        val n = 4000
        var wrong = 0
        repeat(n) {
            val q = game.question(noun, emptyList())
            if (q.isCorrect) {
                assertEquals("label:noun", q.shown)
            } else {
                wrong++
                assertTrue(q.shown != "label:noun")
                assertTrue(PosCategories.FALSE_LABELS.any { q.shown == "label:$it" })
            }
        }
        assertTrue("wrong share was ${100.0 * wrong / n} %", wrong in (n * 45 / 100)..(n * 55 / 100))
    }

    @Test
    fun `a game session works with the part of speech questions and counts the answers`() {
        val game = PartOfSpeechGame(categories, { it }, Random(3))
        val cards = (0 until 30).map { card("w$it", "Verb", "глагол") }
        val session = GameSession(cards, cards, Random(3), kind = GameKind.PART_OF_SPEECH, questions = game::question)
        assertEquals(GameKind.PART_OF_SPEECH, session.state().kind)
        while (!session.state().finished) session.answer(session.state().question!!.isCorrect)
        assertEquals(20, session.state().correct)
        assertFalse(cards.any { it.weight != 1.0 })
    }
}
