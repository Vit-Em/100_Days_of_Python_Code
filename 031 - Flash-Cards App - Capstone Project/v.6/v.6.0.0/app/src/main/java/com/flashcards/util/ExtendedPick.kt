package com.flashcards.util

import com.flashcards.data.model.Flashcard
import kotlin.random.Random

/**
 * The extended pick layer of the draw (materials/call_for_improvements.md, section 18): cards from OUTSIDE the sliding window
 * (white list words of the open step, acronyms) are drawn by lot, the more popular (lower rank) the more often.
 */
object ExtendedPick {
    /** A card of rank [Flashcard.index] counts 1 / (1 + rank / RANK_SCALE) of a card of rank 0. */
    const val RANK_SCALE = 1000.0

    /** The chance of a extended pick card when the next card is not from an abbreviation deck: together with the decks at most [Constants.OUTSIDE_MAX_SHARE]. */
    fun share(deckShare: Double, hasPool: Boolean): Double =
        if (!hasPool || deckShare >= 1.0) 0.0 else ((Constants.OUTSIDE_MAX_SHARE - deckShare).coerceAtLeast(0.0)) / (1.0 - deckShare)

    /** Not yet known words come more often (weight grows with "unknown"); the rank makes popular cards likelier. */
    fun weight(card: Flashcard): Double = card.weight / (1.0 + card.index / RANK_SCALE)

    /**
     * One card by lot: never a mastered word and never a card of [shown] (this session, compared by identity: the cards of the pool
     * are the same objects all the time, so no key strings are built); when everything was shown, [shown] starts over. Null only
     * if the pool has no card that is not mastered. Two passes over the pool without any allocation (a swipe costs well under a millisecond).
     */
    fun pick(pool: List<Flashcard>, shown: MutableSet<Flashcard>, random: Random = Random): Flashcard? {
        repeat(2) {
            var total = 0.0
            for (c in pool) if (allowed(c, shown)) total += weight(c)
            if (total > 0.0) {
                var r = random.nextDouble() * total
                var last: Flashcard? = null
                for (c in pool) {
                    if (!allowed(c, shown)) continue
                    last = c
                    r -= weight(c)
                    if (r <= 0.0) return c.also { shown.add(it) }
                }
                return last?.also { shown.add(it) }
            }
            shown.clear()
        }
        return null
    }

    private fun allowed(c: Flashcard, shown: Set<Flashcard>) = c.weight > Constants.MASTERED_WEIGHT && c !in shown
}
