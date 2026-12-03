package com.flashcards.util

import androidx.compose.ui.graphics.Color

object Constants {
    // --- DICTIONARIES ---
    /** Dictionary id (stored in settings) -> asset folder with its 500-word parts (built from app/src/dictionaries). */
    val DICTIONARIES = mapOf(
        "German" to "dict/De_Ru",
        "British" to "dict/Oxford_en",
        "American" to "dict/ANC_en",
    )

    /** Words per part; keep in sync with SplitDictionariesTask.PART_SIZE in app/build.gradle.kts. */
    const val PART_SIZE = 500

    /** After this many answered words of the current part, the window moves one part ahead. */
    const val ADVANCE_AFTER = 301

    // --- COLORS ---
    val COLOR_FRONT = Color(0xFFB0DFCB)
    val COLOR_BACK = Color(0xFF8FBCA8)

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
