package com.flashcards.util

import org.junit.Assert.assertEquals
import org.junit.Test

class AgeCheckTest {
    @Test
    fun `only a declared 18 or older opens the switch`() {
        assertEquals(AgeCheckResult.ADULT, AgeCheck.resultOf(true))
        assertEquals(AgeCheckResult.NOT_ADULT, AgeCheck.resultOf(false))
    }

    @Test
    fun `a dismissed dialog declares nothing and stays locked`() {
        assertEquals(AgeCheckResult.NOT_SHARED, AgeCheck.resultOf(null))
    }
}
