package com.flashcards.util

import com.flashcards.data.model.Expansion

/**
 * The big lines of the BACK of a card (plan A40, decision of the author 20.12.2026). A card of an acronym or an abbreviation shows the
 * full name in its own language first and the full Russian translation under it, in the same font; the part of speech stays small under
 * them (the caller draws it). When the Russian side is the back (Russian first), the word comes first and its full name under it.
 * A card without a full name, and the front side, are not changed: one line, the word or the translation.
 */
object CardBack {
    fun lines(word: String, def: String, expansion: Expansion?, foreignSide: Boolean): List<String> {
        val raw = when {
            expansion == null -> listOf(if (foreignSide) word else def)
            foreignSide -> listOf(word, expansion.native)
            else -> listOf(expansion.native, expansion.ru.ifBlank { def })
        }
        return raw.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() } // the same text twice is shown once
    }
}
