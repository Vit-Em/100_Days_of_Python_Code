package com.flashcards.util

import com.flashcards.data.model.Flashcard

/** Which cards may be drawn and how often (white list and acronyms; see materials/call_for_improvements.md, section 9). */
object CardVisibility {
    /**
     * A card with acronym = 0 is always visible. An acronym card (step 3 = B1, 4 = B2, 5 = C1) is visible only when
     * the switch "Acronyms / abbreviations" is on and the open step has reached its own.
     */
    fun visible(card: Flashcard, abbreviationsOn: Boolean, step: Int, profanityOn: Boolean = false): Boolean =
        (card.profane == 0 || profanityOn) && (card.acronym == 0 || (abbreviationsOn && card.acronym <= step))

    /** The chance that the next card comes from the abbreviation decks: their share of all visible cards, at most [Constants.ABBR_MAX_SHARE]. */
    fun abbrShare(abbrCards: Int, wordCards: Int): Double =
        if (abbrCards <= 0) 0.0 else minOf(abbrCards.toDouble() / (abbrCards + wordCards), Constants.ABBR_MAX_SHARE)

    /**
     * The chance of a card in the weighted draw: a word of the white list whose level is open and whose saved weight is
     * at least 1.0 (not yet known) counts WHITE_LIST_BOOST times. The saved weight itself never changes.
     */
    fun drawWeight(card: Flashcard, step: Int): Double =
        if (card.level in 1..step && card.weight >= 1.0) card.weight * Constants.WHITE_LIST_BOOST else card.weight
}
