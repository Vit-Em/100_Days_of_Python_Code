package com.flashcards.util

import com.flashcards.data.model.Entry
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
        val cards = parsePart(sequenceOf("1\tIch\tp\tя\tp\t9\tdie\tp\tта\tp", "broken", "2\tist\tp\tявляется\tp\t\t\t\t\t"), "German", part = 2)
        assertEquals(listOf("Ich", "ist"), cards.map { it.word })
        assertEquals(listOf(1000, 1002), cards.map { it.index }) // line numbers keep the index stable
        assertEquals("я", cards[0].def)
        assertEquals(Entry(1.0, "Ich", "p", "я", "p"), cards[0].tables[0])
        assertEquals(Entry(9.0, "die", "p", "та", "p"), cards[0].tables[1])
        assertNull(cards[1].tables[1]) // blank cells of a shorter table
    }

    @Test
    fun `a new dictionary starts at the most popular part with at most three parts`() {
        val deck = DeckWindow("German", partCount = 9, start = null)
        assertEquals(8, deck.current)
        assertEquals(listOf(7, 8), deck.wantedParts())
        deck.fill()
        assertEquals(Constants.PART_SIZE, deck.candidates().size) // next part is preloaded, not shown
    }

    @Test
    fun `advances downwards after 301 answered words and drops the oldest part`() {
        val deck = DeckWindow("German", partCount = 9, start = 7)
        deck.fill()
        assertEquals(setOf(6, 7, 8), deck.parts.keys)
        assertFalse(deck.shouldAdvance(Constants.ADVANCE_AFTER - 1))
        assertTrue(deck.shouldAdvance(Constants.ADVANCE_AFTER))

        deck.advance()
        assertEquals(6, deck.current)
        assertEquals(setOf(6, 7), deck.parts.keys) // part 8 left memory
        assertEquals(listOf(5), deck.missingParts()) // loaded next in the background
    }

    @Test
    fun `a short top part advances after the same share of its words`() {
        val deck = DeckWindow("British", partCount = 11, start = null)
        deck.parts[10] = part(10).take(129)
        assertFalse(deck.shouldAdvance(77))
        assertTrue(deck.shouldAdvance(78))
    }

    @Test
    fun `previous part contributes only words not yet known`() {
        val deck = DeckWindow("German", partCount = 9, start = 7)
        deck.fill()
        deck.parts[8]!!.forEachIndexed { i, c -> c.weight = if (i < 400) 0.8 else 1.2 } // 400 known, 100 unknown
        assertEquals(Constants.PART_SIZE + 100, deck.candidates().size)
    }

    @Test
    fun `never advances past the rarest part`() {
        val deck = DeckWindow("German", partCount = 9, start = 0)
        deck.fill()
        assertFalse(deck.shouldAdvance(Constants.PART_SIZE))
        assertEquals(listOf(0, 1), deck.wantedParts())
    }

    @Test
    fun `old progress files keep only the daily log`() {
        val store = ProgressStore(java.io.File("unused"))
        store.parse("P\tGerman\t3\nW\tGerman\t7\t0.8\t1\nD\t2026-11-02\tGerman\t1\t0\t0\n")
        assertNull(store.part("German"))
        assertNull(store.word("German", 7))
        assertEquals(1, store.day("2026-11-02", "German")!!.known)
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
        assertEquals(3, copy.part("German")!!.toInt())
        assertEquals(0.96, copy.word("German", 1501)!!.weight, 1e-9)
        assertEquals(2, copy.word("German", 1501)!!.seen)
        assertEquals(1, copy.answeredInPart("German", 3))
        assertNull(copy.part("British"))
        assertNull(copy.word("British", 0))
    }
}
