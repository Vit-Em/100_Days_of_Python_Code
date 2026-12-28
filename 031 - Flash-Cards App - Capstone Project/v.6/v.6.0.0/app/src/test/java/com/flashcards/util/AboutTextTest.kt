package com.flashcards.util

import org.junit.Assert.assertEquals
import org.junit.Test

class AboutTextTest {
    @Test
    fun versionLineHasNameAndCode() {
        assertEquals("Version 6.0.0 (602)", AboutText.version("Version {version} ({code})", "6.0.0", 602))
        assertEquals("Версия 6.0.0 (602)", AboutText.version("Версия {version} ({code})", "6.0.0", 602))
    }

    @Test
    fun databaseAndAuthorLines() {
        assertEquals("Wörterbücher: Version 13", AboutText.database("Wörterbücher: Version {db}", 13))
        assertEquals("Автор и разработчик: Виталий Емельянов", AboutText.author("Автор и разработчик: {name}", "Виталий Емельянов"))
    }

    @Test
    fun mailSubjectCarriesOnlyTheVersion() {
        assertEquals("FlashCards 6.0.0 (602)", AboutText.mailSubject("6.0.0", 602))
    }

    @Test
    fun theDatabaseVersionOfTheAboutLineIsTheOneOfTheLoader() {
        assertEquals("Dictionaries: version ${DictionaryLoader.DB_VERSION}", AboutText.database("Dictionaries: version {db}", DictionaryLoader.DB_VERSION))
    }
}
