package com.flashcards.util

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
    fun `tsv part gets dictionary-wide indexes, malformed lines skipped`() {
        val cards = parsePart(sequenceOf("Ich\tPronomen\tя\tместоимение", "broken", "ist*\tVerb\tявляется\tглагол"), "German", part = 2)
        assertEquals(listOf("Verb", "глагол"), listOf(cards[1].wordPart, cards[1].defPart))
        assertEquals(listOf("Ich", "ist*"), cards.map { it.word })
        assertEquals(listOf(1000, 1002), cards.map { it.index }) // line numbers keep the index stable
        assertEquals("я", cards[0].def)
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
        assertFalse(deck.shouldAdvance(Constants.ADVANCE_AFTER - 1))
        assertTrue(deck.shouldAdvance(Constants.ADVANCE_AFTER))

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
        assertFalse(deck.shouldAdvance(Constants.PART_SIZE))
        assertEquals(listOf(7, 8), deck.wantedParts())
    }

    @Test
    fun `new dictionaries drop saved positions but keep the daily log`() {
        val store = ProgressStore(java.io.File("unused"))
        store.useDictionaries("v1")
        store.setPart("German", 3)
        store.record("German", 5, 1.2)
        store.recordDay("2026-12-03", "German", known = true, mastered = false)

        val copy = ProgressStore(java.io.File("unused"))
        copy.parse(store.serialize())
        copy.useDictionaries("v1")
        assertEquals(3, copy.part("German"))
        copy.useDictionaries("v2")
        assertEquals(0, copy.part("German"))
        assertNull(copy.word("German", 5))
        assertEquals(1, copy.day("2026-12-03", "German")!!.known)
    }

    @Test
    fun `progress index survives serialize and parse`() {
        val store = ProgressStore(java.io.File("unused"))
        store.setPart("German", 3)
        store.record("German", 1501, 1.2)
        store.record("German", 1501, 0.96)
        store.record("American", 7, 0.8)

        val copy = ProgressStore(java.io.File("unused"))
        copy.parse(store.serialize() + "garbage\tline\n")
        assertEquals(3, copy.part("German"))
        assertEquals(0.96, copy.word("German", 1501)!!.weight, 1e-9)
        assertEquals(2, copy.word("German", 1501)!!.seen)
        assertEquals(1, copy.answeredInPart("German", 3))
        assertEquals(0, copy.part("British"))
        assertNull(copy.word("British", 0))
    }
}
