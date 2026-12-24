package com.flashcards.util

import com.flashcards.data.db.CardEntity
import com.flashcards.data.model.Flashcard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CardVisibilityTest {
    private fun card(acronym: Int = 0, level: Int = 0, weight: Double = 1.0) =
        Flashcard("w", "d", "German", 0, weight = weight, acronym = acronym, level = level)

    @Test
    fun `open steps at the borders`() {
        assertEquals(1, LevelSystem.openStep(0))
        assertEquals(2, LevelSystem.openStep(39))
        assertEquals(3, LevelSystem.openStep(40))
        assertEquals(4, LevelSystem.openStep(60))
        assertEquals(5, LevelSystem.openStep(80))
        assertEquals(5, LevelSystem.openStep(100))
    }

    @Test
    fun `an acronym is hidden below level 40 and while the switch is off`() {
        val acr = card(acronym = 3)
        assertFalse(CardVisibility.visible(acr, abbreviationsOn = true, step = LevelSystem.openStep(39)))
        assertTrue(CardVisibility.visible(acr, abbreviationsOn = true, step = LevelSystem.openStep(40)))
        assertFalse(CardVisibility.visible(acr, abbreviationsOn = false, step = LevelSystem.openStep(100)))
    }

    @Test
    fun `a card of strong language is hidden unless the switch is on`() {
        val rude = Flashcard("w", "d", "German", 0, profane = 1)
        assertFalse(CardVisibility.visible(rude, abbreviationsOn = true, step = 5))
        assertFalse(CardVisibility.visible(rude, abbreviationsOn = true, step = 5, profanityOn = false))
        assertTrue(CardVisibility.visible(rude, abbreviationsOn = false, step = 1, profanityOn = true))
        assertTrue(CardVisibility.visible(card(), abbreviationsOn = false, step = 1, profanityOn = false))
    }

    @Test
    fun `an ordinary card is always visible, a step 5 acronym waits for level 80`() {
        assertTrue(CardVisibility.visible(card(), abbreviationsOn = false, step = 1))
        assertFalse(CardVisibility.visible(card(acronym = 5), abbreviationsOn = true, step = LevelSystem.openStep(79)))
        assertTrue(CardVisibility.visible(card(acronym = 5), abbreviationsOn = true, step = LevelSystem.openStep(80)))
    }

    @Test
    fun `white list boost only for an open level and a weight of at least 1`() {
        assertEquals(2.0, CardVisibility.drawWeight(card(level = 2, weight = 1.0), step = 2), 1e-9)
        assertEquals(2.4, CardVisibility.drawWeight(card(level = 1, weight = 1.2), step = 2), 1e-9)
        assertEquals(1.0, CardVisibility.drawWeight(card(level = 3, weight = 1.0), step = 2), 1e-9) // level not open yet
        assertEquals(0.8, CardVisibility.drawWeight(card(level = 2, weight = 0.8), step = 2), 1e-9) // already known
        assertEquals(1.0, CardVisibility.drawWeight(card(level = 0, weight = 1.0), step = 5), 1e-9) // not in a white list
    }

    @Test
    fun `acronym and level reach the card`() {
        val c = CardEntity(id = 7, word = "gm", pos1 = 0, translation = "ГМ", pos2 = 1, several = 0, acronym = 3).toFlashcard("American", emptyMap(), level = 4)
        assertEquals(listOf(3, 4), listOf(c.acronym, c.level))
    }

    @Test
    fun abbreviationDecksAreDrawnLikeWordsButNeverMoreThanTheCap() {
        assertEquals(0.0, CardVisibility.abbrShare(0, 1500), 0.0)
        assertEquals(145.0 / 1645, CardVisibility.abbrShare(145, 1500), 1e-9) // a small deck: a card as often as a word
        assertEquals(0.15, CardVisibility.abbrShare(700, 1500), 1e-9) // a big deck would be 32 %: capped
        assertEquals(0.15, CardVisibility.abbrShare(5, 0), 1e-9)
    }
}
