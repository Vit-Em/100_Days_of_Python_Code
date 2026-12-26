package com.flashcards.games

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameLevelsTest {
    private val mastersWord = GameLevelRules.MASTERS_WORD

    @Test
    fun firstLevelAloneThenBothThenOnlyTheSecond() {
        assertEquals(ModeState.LOCKED to ModeState.LOCKED, mastersWord.first(29) to mastersWord.second(29))
        assertEquals(ModeState.ACTIVE to ModeState.LOCKED, mastersWord.first(30) to mastersWord.second(30))
        assertEquals(ModeState.ACTIVE to ModeState.LOCKED, mastersWord.first(49) to mastersWord.second(49))
        assertEquals(ModeState.ACTIVE to ModeState.ACTIVE, mastersWord.first(50) to mastersWord.second(50))
        assertEquals(ModeState.ACTIVE to ModeState.ACTIVE, mastersWord.first(69) to mastersWord.second(69))
        assertEquals(ModeState.RETIRED to ModeState.ACTIVE, mastersWord.first(70) to mastersWord.second(70))
        assertEquals(ModeState.RETIRED to ModeState.ACTIVE, mastersWord.first(100) to mastersWord.second(100))
    }

    @Test
    fun abbreviationGameFollowsTheLevelsOfTheTable() {
        val g = GameLevelRules.ABBREVIATIONS
        assertFalse(g.playable(39))
        assertEquals(ModeState.ACTIVE to ModeState.LOCKED, g.first(40) to g.second(79))
        assertEquals(ModeState.ACTIVE to ModeState.ACTIVE, g.first(80) to g.second(80))
        assertEquals(ModeState.RETIRED to ModeState.ACTIVE, g.first(100) to g.second(100))
        assertTrue(g.playable(100))
    }

    @Test(expected = IllegalArgumentException::class)
    fun levelsMustGrow() {
        GameLevels(50, 30, 70)
    }
}
