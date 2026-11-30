package com.flashcards.ui.composables

import com.flashcards.util.LocalizationManager

/** Country codes for the title (January notes item 2; GER as written in the notes). */
private val TITLE_CODES = listOf("German" to "GER", "British" to "GBR", "American" to "USA")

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
