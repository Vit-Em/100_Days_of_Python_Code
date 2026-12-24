package com.flashcards.util

import com.flashcards.data.db.CardEntity
import com.flashcards.data.model.Flashcard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeckWindowTest {

    private fun part(p: Int) = (0 until Constants.PART_SIZE).map { Flashcard("w$p-$it", "d", "German", p * Constants.PART_SIZE + it) }

    private fun DeckWindow.fill() = missingParts().forEach { parts[it] = part(it) }

    @Test
    fun `card row becomes a flashcard with star, parts of speech and rank as index`() {
        val speech = mapOf(0 to "Pronomen", 1 to "местоимение", 2 to "Verb", 3 to "глагол")
        val several = CardEntity(id = 2_001_002, word = "ist", pos1 = 2, translation = "является", pos2 = 3, several = 1, acronym = 0).toFlashcard("German", speech)
        assertEquals("ist*", several.word)
        assertEquals("ist\tявляется", several.key) // '*' is not part of the saved key
        assertEquals(listOf("Verb", "глагол"), listOf(several.wordPart, several.defPart))
        assertEquals(1002, several.index) // the rank inside the dictionary, as the old part * 500 + line
        val single = CardEntity(id = 5, word = "Ich", pos1 = 0, translation = "я", pos2 = 1, several = 0, acronym = 0).toFlashcard("German", speech)
        assertEquals(listOf("Ich", "я", 5), listOf(single.word, single.def, single.index))
    }

    @Test
    fun `window holds at most three parts and starts without a previous part`() {
        val deck = DeckWindow("German", partCount = 9, start = 0)
        assertEquals(listOf(0, 1), deck.wantedParts())
        deck.fill()
        assertEquals(Constants.PART_SIZE, deck.candidates().size) // next part is preloaded, not shown
    }

    @Test
    fun `advances after 301 answered words and drops the oldest part`() {
        val deck = DeckWindow("German", partCount = 9, start = 1)
        deck.fill()
        assertEquals(setOf(0, 1, 2), deck.parts.keys)
        val seen = deck.parts[1]!!.take(Constants.ADVANCE_AFTER - 1).toSet()
        deck.recount { it in seen }
        deck.countFirstAnswer(deck.parts[0]!![0]) // previous part doesn't count
        assertFalse(deck.shouldAdvance())
        deck.countFirstAnswer(deck.parts[1]!![400])
        assertTrue(deck.shouldAdvance())

        deck.advance()
        assertEquals(2, deck.current)
        assertEquals(setOf(1, 2), deck.parts.keys) // part 0 left memory
        assertEquals(listOf(3), deck.missingParts()) // loaded next in the background
    }

    @Test
    fun `previous part contributes only words not yet known`() {
        val deck = DeckWindow("German", partCount = 9, start = 1)
        deck.fill()
        deck.parts[0]!!.forEachIndexed { i, c -> c.weight = if (i < 400) 0.8 else 1.2 } // 400 known, 100 unknown
        assertEquals(Constants.PART_SIZE + 100, deck.candidates().size)
    }

    @Test
    fun `never advances past the last part`() {
        val deck = DeckWindow("German", partCount = 9, start = 8)
        deck.answered = Constants.PART_SIZE
        assertFalse(deck.shouldAdvance())
        assertEquals(listOf(7, 8), deck.wantedParts())
    }

    @Test
    fun `progress index survives serialize and parse`() {
        val store = ProgressStore(java.io.File("unused"))
        store.setPart("German", 3)
        assertTrue(store.record("German", "Haus\tдом", 1.2))
        assertFalse(store.record("German", "Haus\tдом", 0.96))
        store.record("American", "house\tдом", 0.8)

        val copy = ProgressStore(java.io.File("unused"))
        copy.parse(store.serialize() + "garbage\tline\nW\tGerman\t1501\t1.2\t3\n") // old position-keyed line
        assertEquals(3, copy.part("German"))
        assertEquals(0.96, copy.word("German", "Haus\tдом")!!.weight, 1e-9)
        assertEquals(2, copy.word("German", "Haus\tдом")!!.seen)
        assertNull(copy.word("German", "1501"))
        assertEquals(0, copy.part("British"))
        assertNull(copy.word("British", "house\tдом"))
    }
}
