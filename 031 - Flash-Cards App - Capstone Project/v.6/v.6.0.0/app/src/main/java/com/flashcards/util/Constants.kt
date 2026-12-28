package com.flashcards.util

import androidx.compose.ui.graphics.Color

object Constants {
    // --- DICTIONARIES ---
    /** Dictionary id (stored in settings) -> "dict/<name in dictionaries.db>"; DictionaryLoader reads the name after the slash. */
    val DICTIONARIES = mapOf(
        "German" to "dict/De_Ru",
        "British" to "dict/British_en",
        "American" to "dict/American_en",
        // abbreviation decks (dictionaries 3..5 of the database): drawn into the stream, never a source of their own
        "GermanAbbr" to "dict/De_Ru_abbr",
        "BritishAbbr" to "dict/British_en_abbr",
        "AmericanAbbr" to "dict/American_en_abbr",
    )

    /** The dictionary id without the abbreviation suffix: the language, voice and progress day follow the base. */
    fun baseDict(id: String): String = id.removeSuffix("Abbr")

    fun isAbbr(id: String): Boolean = id.endsWith("Abbr")

    /** The abbreviation decks take part in the draw like words (a card of a deck is drawn about as often as a word of the window), but never more than this share of all cards. */
    const val ABBR_MAX_SHARE = 0.15

    /** Contact address of the About window (decision of the author, 27.12.2026). */
    const val CONTACT_EMAIL = "vitaly.emeliyanov@gmail.com"

    /** Cards from outside the window (abbreviation decks and the extended pick of white list words and acronyms) together take at most this share (plan 18). */
    const val OUTSIDE_MAX_SHARE = 0.30

    /** A word of the open white list level with a saved weight >= 1.0 is drawn this many times more often. */
    const val WHITE_LIST_BOOST = 2.0

    /** Cards per part: a part is the id range [part * PART_SIZE, (part + 1) * PART_SIZE) of a dictionary in dictionaries.db. */
    const val PART_SIZE = 500

    /** After this many answered words of the current part, the window moves one part ahead. */
    const val ADVANCE_AFTER = 301

    // --- CARD LOGIC ---
    const val WEIGHT_MIN = 0.1
    const val WEIGHT_MAX = 10.0
    const val WEIGHT_DECREASE_FACTOR = 0.8
    const val WEIGHT_INCREASE_FACTOR = 1.2
    const val REACTION_TIME_THRESHOLD_SEC = 60

    /** A word counts as "mastered" when its weight drops to this (2 net "known" answers: 0.8^2 = 0.64). */
    const val MASTERED_WEIGHT = 0.65

    // --- CHALLENGE TIMER: about twice the user's mean reaction time ---
    const val TIMER_MIN_SEC = 3.0
    const val TIMER_MAX_SEC = 10.0
    const val TIMER_DEFAULT_SEC = 6.0 // before the first answer
}
