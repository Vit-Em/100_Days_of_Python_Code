package com.flashcards.util

import androidx.compose.ui.graphics.Color

object Constants {
    // --- ASSET PATHS ---
    const val ASSET_DEU = "De_Ru.csv"
    const val ASSET_OXFORD = "Oxford_en.csv"
    const val ASSET_ANC = "ANC_en.csv"

    // --- ICONS ---
    const val ICON_START_SCREEN = "flashCards_app_icon_start_screen.png"
    const val ICON_GER = "ger_rus_icon.png"
    const val ICON_ENG = "eng_rus_icon.png"
    const val ICON_USA = "usa_rus_icon.png"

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
