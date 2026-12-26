package com.flashcards.data.repository

import com.flashcards.util.LevelSystem
import org.junit.Assert.assertEquals
import org.junit.Test

/** Every dictionary has its own points and passed exams: what one dictionary earns never moves another (user decision 2026-12-15). */
class UserPreferencesTest {
    private val prefs = UserPreferences(
        points = mapOf("German" to 12, "British" to 535, "American" to 0),
        unlocked = mapOf("German" to 1, "British" to 50, "American" to 1),
    )

    @Test
    fun eachDictionaryHasItsOwnLevel() {
        assertEquals(1, prefs.levelOf("German"))
        assertEquals(51, prefs.levelOf("British")) // level 50 is passed, 51 opens free, 52 needs its exam
        assertEquals(0, prefs.levelOf("American"))
    }

    @Test
    fun forDictShowsOnlyThatDictionary() {
        val american = prefs.forDict("American")
        assertEquals(0, american.totalKnownCount)
        assertEquals(LevelSystem.FREE_LEVELS, american.unlockedLevel)
        val british = prefs.forDict("British")
        assertEquals(535, british.totalKnownCount)
        assertEquals(50, british.unlockedLevel)
        assertEquals(prefs.points, british.points) // all dictionaries stay in the copy (the progress screen shows them together)
    }

    @Test
    fun missingEntriesStartAtZero() {
        val empty = UserPreferences()
        assertEquals(0, empty.pointsOf("British"))
        assertEquals(LevelSystem.FREE_LEVELS, empty.unlockedOf("British"))
        assertEquals(0, empty.levelOf("British"))
    }

    @Test
    fun examIsDuePerDictionary() {
        // British has 535 points but only level 50 passed (51 opens free): the exam of level 52 is due; American with 0 points is not.
        assertEquals(true, LevelSystem.examReady(prefs.pointsOf("British"), prefs.unlockedOf("British")))
        assertEquals(false, LevelSystem.examReady(prefs.pointsOf("American"), prefs.unlockedOf("American")))
    }
}
