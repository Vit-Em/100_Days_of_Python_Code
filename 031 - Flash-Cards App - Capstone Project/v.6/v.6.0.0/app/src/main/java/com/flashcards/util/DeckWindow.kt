package com.flashcards.util

import com.flashcards.data.model.Flashcard

/**
 * Sliding window over one dictionary: previous | current | next part of PART_SIZE words
 * (max 1500 words in memory). Cards are drawn from the current part plus the previous part's
 * words that are not yet known; the next part is only preloaded so the switch is seamless.
 */
class DeckWindow(val dict: String, val partCount: Int, start: Int) {
    var current = start.coerceIn(0, (partCount - 1).coerceAtLeast(0))
        private set

    /** Different cards of the current part answered so far; counted once per part, then incremented. */
    var answered = 0

    /** Loaded parts by part number; only [wantedParts] are kept. */
    val parts = HashMap<Int, List<Flashcard>>()

    fun wantedParts(): List<Int> = (current - 1..current + 1).filter { it in 0 until partCount }

    fun missingParts(): List<Int> = wantedParts().filter { it !in parts }

    /** Unseen words keep weight 1.0, words answered "unknown" grow above it, "known" ones drop below. */
    fun candidates(): List<Flashcard> =
        parts[current].orEmpty() + parts[current - 1].orEmpty().filter { it.weight >= 1.0 }

    fun recount(isAnswered: (Flashcard) -> Boolean) {
        answered = parts[current].orEmpty().count(isAnswered)
    }

    /** Call for a card answered for the first time. */
    fun countFirstAnswer(card: Flashcard) {
        if (card.index / Constants.PART_SIZE == current) answered++
    }

    fun shouldAdvance() = answered >= Constants.ADVANCE_AFTER && current + 1 < partCount

    /** Moves one part ahead and drops the part that left the window. */
    fun advance() {
        current++
        answered = 0
        parts.keys.retainAll(wantedParts().toSet())
    }
}
