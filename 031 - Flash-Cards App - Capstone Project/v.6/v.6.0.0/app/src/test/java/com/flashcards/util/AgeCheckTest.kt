package com.flashcards.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgeCheckTest {
    @Test
    fun `only an age range that starts at 18 or later counts as an adult`() {
        assertTrue(AgeCheck.isAdult(18))
        assertTrue(AgeCheck.isAdult(21))
        assertFalse(AgeCheck.isAdult(16)) // the range 16-17
        assertFalse(AgeCheck.isAdult(13))
        assertFalse(AgeCheck.isAdult(0))
    }

    @Test
    fun `an age that is not shared is never an adult`() {
        assertFalse(AgeCheck.isAdult(null))
    }
}
