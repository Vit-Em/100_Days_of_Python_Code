package com.flashcards.ui.composables

import com.flashcards.util.LocalizationManager

fun getDynamicTitle(loc: LocalizationManager, sources: Set<String>, foreignFirst: Boolean): String {
    val base = loc.getString("app_title")
    
    if (sources.isEmpty()) return base

    val parts = mutableListOf<String>()
    if (sources.contains("British")) parts.add("GB")
    if (sources.contains("American")) parts.add("US")
    if (sources.contains("German")) parts.add("DE")
    
    val sourceCode = parts.joinToString("/")
    
    // Interactive orientation: If RU is on front, RU comes first
    return if (foreignFirst) {
        // Foreign first: GB/RU
        "$base $sourceCode/RU"
    } else {
        // Mother tongue first: RU/GB
        "$base RU/$sourceCode"
    }
}