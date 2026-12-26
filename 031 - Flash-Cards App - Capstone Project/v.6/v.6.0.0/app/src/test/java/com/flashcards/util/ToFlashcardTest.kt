package com.flashcards.util

import com.flashcards.data.db.CardEntity
import org.junit.Assert.assertEquals
import org.junit.Test

/** The '*' marks every word with several meanings: several cards, several parts of speech, several senses in the translation. */
class ToFlashcardTest {

    private val speech = mapOf(1 to "preposition, adverb", 2 to "noun")
    private val multi = setOf(1)

    private fun card(pos1: Int, translation: String, several: Int = 0) =
        CardEntity(id = 1_000_001, word = "on", pos1 = pos1, translation = translation, pos2 = 0, several = several, acronym = 0)
            .toFlashcard("British", speech, multi).word

    @Test
    fun `several parts of speech are marked`() = assertEquals("on*", card(1, "на"))

    @Test
    fun `several cards are marked`() = assertEquals("on*", card(2, "на", several = 1))

    @Test
    fun `several senses in the translation are marked`() = assertEquals("on*", card(2, "на; о"))

    @Test
    fun `a plain word is not marked`() = assertEquals("on", card(2, "на"))
}
