package com.flashcards.util

import com.flashcards.data.model.Flashcard

/**
 * Sliding window over one dictionary: previous | current | next part of PART_SIZE words
 * (max 1500 words in memory). Parts are numbered from the rarest words (0) to the most popular ones
 * (partCount - 1), so learning starts at the highest number: "next" is current - 1, "previous" is current + 1.
 * Cards are drawn from the current part plus the previous part's words that are not yet known;
 * the next part is only preloaded so the switch is seamless.
 */
class DeckWindow(val dict: String, val partCount: Int, start: Int?) {
    var current = (start ?: (partCount - 1)).coerceIn(0, (partCount - 1).coerceAtLeast(0))
        private set

    /** Loaded parts by part number; only [wantedParts] are kept. */
    val parts = HashMap<Int, List<Flashcard>>()

    fun wantedParts(): List<Int> = (current - 1..current + 1).filter { it in 0 until partCount }

    fun missingParts(): List<Int> = wantedParts().filter { it !in parts }

    /** Unseen words keep weight 1.0, words answered "unknown" grow above it, "known" ones drop below. */
    fun candidates(): List<Flashcard> =
        parts[current].orEmpty() + parts[current + 1].orEmpty().filter { it.weight >= 1.0 }

    /** The most popular part may be shorter than PART_SIZE, so the threshold scales with its size. */
    fun shouldAdvance(answeredInCurrent: Int): Boolean {
        val size = parts[current]?.size ?: return false
        val needed = (size * Constants.ADVANCE_AFTER + Constants.PART_SIZE - 1) / Constants.PART_SIZE
        return current > 0 && answeredInCurrent >= needed
    }

    /** Moves one part towards the rarer words and drops the part that left the window. */
    fun advance() {
        current--
        parts.keys.retainAll(wantedParts().toSet())
    }
}
