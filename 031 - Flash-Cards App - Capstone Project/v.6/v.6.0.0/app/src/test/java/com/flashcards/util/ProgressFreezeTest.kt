package com.flashcards.util

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressFreezeTest {
    private fun store() = ProgressStore(File("unused")).apply {
        record("German", "haus\tдом", 1.2)
        record("British", "house\tдом", 0.8)
        setPart("German", 3)
        recordDay("2026-12-20", "German", true, false, 900)
        addSessionTime(1_000, 61_000)
    }

    @Test
    fun `the frozen copy does not follow later changes`() {
        val s = store()
        val frozen = s.freeze()
        s.record("German", "haus\tдом", 0.5)
        s.record("German", "neu\tновый", 1.0)
        val text = frozen.serialize()
        assertTrue(text, "W\tGerman\thaus\tдом\t1.2\t1" in text)
        assertTrue(text, "neu" !in text)
    }

    @Test
    fun `freeze then serialize equals serialize and survives a parse round trip`() {
        val s = store()
        assertEquals(s.serialize(), s.freeze().serialize())
        val copy = ProgressStore(File("unused"))
        copy.parse(s.serialize())
        assertEquals(s.serialize().lines().toSet(), copy.serialize().lines().toSet())
    }
}
