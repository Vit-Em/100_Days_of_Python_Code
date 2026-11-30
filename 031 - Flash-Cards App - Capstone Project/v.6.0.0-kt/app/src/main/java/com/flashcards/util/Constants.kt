package com.flashcards.util

import androidx.compose.ui.graphics.Color

object Constants {
    // --- ASSET PATHS ---
    const val ASSET_DEU = "De_Ru.csv"
    const val ASSET_OXFORD = "Oxford_en.csv"
    const val ASSET_ANC = "ANC_en.csv"

    /** Dictionary id (stored in settings) -> asset file. */
    val DICTIONARIES = mapOf(
        "German" to ASSET_DEU,
        "British" to ASSET_OXFORD,
        "American" to ASSET_ANC,
    )

    // --- COLORS ---
    val COLOR_FRONT = Color(0xFFB0DFCB)
    val COLOR_BACK = Color(0xFF8FBCA8)

    // --- CARD LOGIC ---
    const val WEIGHT_MIN = 0.1
    const val WEIGHT_MAX = 10.0
    const val WEIGHT_DECREASE_FACTOR = 0.8
    const val WEIGHT_INCREASE_FACTOR = 1.2
    const val REACTION_TIME_THRESHOLD_SEC = 60
}
