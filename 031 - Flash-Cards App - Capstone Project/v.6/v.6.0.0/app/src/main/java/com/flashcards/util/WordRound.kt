package com.flashcards.util

import com.flashcards.data.model.Flashcard

/**
 * The session list of up to SIZE answered words, each shown REPEATS more times (after about 10, 40 and
 * 150 cards). "Unknown" starts a word's repeats over. When the list is full and every repeat is done,
 * it starts again at 0. Lives in memory only: closing the app empties it.
 */
class WordRound {

    private class Entry(val card: Flashcard, var done: Int, var due: Int)

    private val entries = ArrayList<Entry>()
    private var clock = 0 // cards drawn
    private var lastWasRepeat = false

    val size: Int get() = entries.size

    /** Call once per drawn card. Returns a due repeat, or null for a normal card (at least every second one). */
    fun nextRepeat(shown: Flashcard?): Flashcard? {
        clock++
        val entry = if (lastWasRepeat) {
            null
        } else {
            entries.filter { it.done < REPEATS && it.due <= clock && it.card !== shown }.minByOrNull { it.due }
        }
        lastWasRepeat = entry != null
        entry?.let { it.due = clock + GAPS[it.done] } // a skipped repeat comes back later
        return entry?.card
    }

    /** Records an answer. Returns true when this answer completed the round (the list is empty again). */
    fun answer(card: Flashcard, isKnown: Boolean): Boolean {
        val entry = entries.find { it.card === card }
        if (entry == null) {
            if (entries.size < SIZE) entries.add(Entry(card, 0, clock + GAPS[0]))
        } else if (entry.done < REPEATS) {
            entry.done = if (isKnown) entry.done + 1 else 0
            if (entry.done < REPEATS) entry.due = clock + GAPS[entry.done]
        }
        if (entries.size < SIZE || entries.any { it.done < REPEATS }) return false
        entries.clear()
        return true
    }

    /** Statistics reset: the session list starts empty. */
    fun clear() {
        entries.clear()
        clock = 0
        lastWasRepeat = false
    }

    fun removeDictionary(dict: String) {
        entries.removeAll { it.card.sourceId == dict }
    }

    companion object {
        const val SIZE = 50
        const val REPEATS = 3
        private val GAPS = intArrayOf(10, 40, 150)
    }
}
