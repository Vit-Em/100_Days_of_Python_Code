package com.flashcards.util

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The About texts exist in EN, DE and RU with the same keys (plan 34). */
class AboutLocalesTest {
    private val text = File("src/main/assets/locales.json").readText()

    private fun keys(language: String): Set<String> {
        val start = text.indexOf("\n  \"$language\": {")
        require(start >= 0) { "block $language not found" }
        val end = text.indexOf("\n  }", start)
        return Regex("\"(about_app_[a-z_]+)\":").findAll(text.substring(start, end)).map { it.groupValues[1] }.toSet()
    }

    @Test
    fun threeLanguagesHaveTheSameAboutKeys() {
        assertEquals(keys("en"), keys("de"))
        assertEquals(keys("en"), keys("ru"))
        assertEquals(13, keys("en").size)
    }

    @Test
    fun noAboutTextIsEmpty() {
        assertNull(Regex("\"about_app_[a-z_]+\":\\s*\"\"").find(text))
        assertTrue(text.contains("\"about_app_title\""))
    }
}
