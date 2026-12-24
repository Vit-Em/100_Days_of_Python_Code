package com.flashcards.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelGateTest {

    @Test
    fun `levels 0 and 1 are free, level 2 waits for its exam, level 3 is free again`() {
        assertEquals(1, LevelSystem.shownLevel(points = 10, unlocked = 1)) // level 1 is free
        assertEquals(1, LevelSystem.shownLevel(points = 20, unlocked = 1)) // 20 points would be level 2: the exam comes first
        assertEquals(1, LevelSystem.shownLevel(points = 900, unlocked = 1))
        assertEquals(3, LevelSystem.shownLevel(points = 900, unlocked = 2)) // exam of level 2 passed: level 3 opens with it
        assertEquals(5, LevelSystem.shownLevel(points = 900, unlocked = 4)) // exam of level 4 passed: level 5 is free
    }

    @Test
    fun `only even levels have an exam, so there are half as many exams`() {
        assertFalse(LevelSystem.examReady(points = 19, unlocked = 1))
        assertTrue(LevelSystem.examReady(points = 20, unlocked = 1))
        assertFalse(LevelSystem.examReady(points = 30, unlocked = 2)) // level 3 is free after the exam of level 2
        assertTrue(LevelSystem.examReady(points = 40, unlocked = 2))
        assertEquals(2, LevelSystem.examLevel(unlocked = 1)) // the first exam opens level 2
        assertEquals(4, LevelSystem.examLevel(unlocked = 2))
        assertEquals(6, LevelSystem.examLevel(unlocked = 4))
        assertEquals(2, LevelSystem.examLevel(unlocked = 0)) // below the free levels counts as the free levels
        for (u in 1..99) assertEquals(0, LevelSystem.examLevel(u) % 2)
    }

    @Test
    fun `points are never lost, the raw level keeps growing behind the gate`() {
        assertEquals(55, LevelSystem.rawLevel(550))
        assertEquals(100, LevelSystem.rawLevel(5000)) // capped at the last level
        assertEquals(55, LevelSystem.shownLevel(550, unlocked = 55))
        assertEquals(100, LevelSystem.shownLevel(5000, unlocked = 100))
    }

    @Test
    fun `a short exam of 5 questions, a rank exam of 10 at the border of a rank`() {
        assertFalse(LevelSystem.isRankExam(2))
        assertTrue(LevelSystem.isRankExam(10))
        assertTrue(LevelSystem.isRankExam(100))
        assertEquals(5, LevelSystem.examQuestions(8))
        assertEquals(10, LevelSystem.examQuestions(10))
        assertEquals(10, LevelSystem.examQuestions(20))
    }

    @Test
    fun `the exams are short but hard, the pass score grows with the level`() {
        assertEquals(4, LevelSystem.passScore(2)) // short exams: 4 of 5 below level 20, 5 of 5 later
        assertEquals(4, LevelSystem.passScore(18))
        assertEquals(5, LevelSystem.passScore(22))
        assertEquals(8, LevelSystem.passScore(10)) // rank exams of 10: 8, then 9
        assertEquals(9, LevelSystem.passScore(20))
        assertEquals(9, LevelSystem.passScore(100))
    }

    @Test
    fun `players from before the exams keep every level they have earned`() {
        assertEquals(37, LevelSystem.impliedUnlocked(points = 375))
        assertEquals(1, LevelSystem.impliedUnlocked(points = 5)) // at least the free levels
        assertEquals(37, LevelSystem.shownLevel(375, LevelSystem.impliedUnlocked(375)))
        assertFalse(LevelSystem.examReady(375, LevelSystem.impliedUnlocked(375)))
    }
}
