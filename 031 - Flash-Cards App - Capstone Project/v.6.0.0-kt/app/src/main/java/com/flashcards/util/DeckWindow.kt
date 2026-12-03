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

    /** Loaded parts by part number; only [wantedParts] are kept. */
    val parts = HashMap<Int, List<Flashcard>>()

    fun wantedParts(): List<Int> = (current - 1..current + 1).filter { it in 0 until partCount }

    fun missingParts(): List<Int> = wantedParts().filter { it !in parts }

    /** Unseen words keep weight 1.0, words answered "unknown" grow above it, "known" ones drop below. */
    fun candidates(): List<Flashcard> =
        parts[current].orEmpty() + parts[current - 1].orEmpty().filter { it.weight >= 1.0 }

    fun shouldAdvance(answeredInCurrent: Int) =
        answeredInCurrent >= Constants.ADVANCE_AFTER && current + 1 < partCount

    /** Moves one part ahead and drops the part that left the window. */
    fun advance() {
        current++
        parts.keys.retainAll(wantedParts().toSet())
    }
}
