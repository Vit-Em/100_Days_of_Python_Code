package com.flashcards.ui.composables

import com.flashcards.util.LocalizationManager

/** Dictionary id -> country code for the title and the progress chart (January notes item 2; GER as in the notes). */
internal val TITLE_CODES = listOf("German" to "GER", "British" to "GBR", "American" to "USA")

/**
 * "Flash Cards GER/RUS" (EN), "Flashkarten GER/RUS" (DE), "Флэш-Карточки RUS/GER" (RU):
 * the Russian UI names the mother tongue first.
 */
fun getDynamicTitle(loc: LocalizationManager, sources: Set<String>, language: String): String {
    val base = loc.getString("app_title")
    val codes = TITLE_CODES.filter { it.first in sources }.joinToString("/") { it.second }
    if (codes.isEmpty()) return base
    return if (language == "ru") "$base RUS/$codes" else "$base $codes/RUS"
}
