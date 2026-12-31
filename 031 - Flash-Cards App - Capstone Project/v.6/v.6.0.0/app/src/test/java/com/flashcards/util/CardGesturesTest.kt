package com.flashcards.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CardGesturesTest {
    @Test
    fun frontSideTapFlipsAndSwipeAnswers() {
        assertEquals(CardGestures.Tap.FLIP, CardGestures.tap(isFlipped = false))
        assertTrue(CardGestures.swipeAnswers(isFlipped = false))
    }

    @Test
    fun backSideTapSkipsAndSwipeGivesNoPoints() {
        assertEquals(CardGestures.Tap.SKIP, CardGestures.tap(isFlipped = true))
        assertFalse(CardGestures.swipeAnswers(isFlipped = true))
    }
}
