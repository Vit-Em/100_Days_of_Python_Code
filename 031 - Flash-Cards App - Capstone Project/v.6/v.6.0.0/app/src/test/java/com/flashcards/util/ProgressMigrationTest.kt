package com.flashcards.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

class ProgressMigrationTest {
    private fun store() = ProgressStore(File.createTempFile("progress", ".tsv").apply { deleteOnExit() })

    @Test
    fun `weight moves to the corrected translation of a word that has one card`() {
        val s = store()
        s.record("American", "house\tдом", 0.64)
        val moved = s.remapWords("American") { word -> if (word == "house") listOf("дом (здание)") else emptyList() }
        assertEquals(1, moved)
        assertNull(s.word("American", "house\tдом"))
        assertEquals(0.64, s.word("American", "house\tдом (здание)")!!.weight, 1e-9)
    }

    @Test
    fun `an unchanged card and a word with several cards are left alone`() {
        val s = store()
        s.record("American", "run\tбежать", 0.8)
        s.record("American", "set\tнабор", 1.2)
        val moved = s.remapWords("American") { word -> if (word == "run") listOf("бежать") else listOf("набор", "ставить") }
        assertEquals(0, moved)
        assertNotNull(s.word("American", "run\tбежать"))
        assertNotNull(s.word("American", "set\tнабор")) // two cards now: which one is meant is unknown
    }

    @Test
    fun `a word that left the dictionary and an occupied new key keep their weights`() {
        val s = store()
        s.record("American", "gone\tушёл", 0.7)
        s.record("American", "a\tб", 1.5)
        s.record("American", "a\tв", 0.9)
        val moved = s.remapWords("American") { word -> if (word == "a") listOf("в") else emptyList() }
        assertEquals(0, moved) // "a\tб" would collide with the existing "a\tв"
        assertNotNull(s.word("American", "gone\tушёл"))
        assertEquals(1.5, s.word("American", "a\tб")!!.weight, 1e-9)
    }

    @Test
    fun `the part follows the first word of the old part`() {
        val anchors = mapOf(3 to "tree", 4 to "road")
        assertEquals(7, PartAnchor.newPart(3, anchors) { if (it == "tree") 7 * Constants.PART_SIZE + 12 else null })
    }

    @Test
    fun `a gone anchor falls back to the next part and steps back by the skipped parts`() {
        val anchors = mapOf(3 to "tree", 4 to "road")
        // "tree" is gone; "road" now starts part 9 -> the saved position (part 3) is one part before it: 8
        assertEquals(8, PartAnchor.newPart(3, anchors) { if (it == "road") 9 * Constants.PART_SIZE else null })
        assertNull(PartAnchor.newPart(3, anchors) { null })
        assertNull(PartAnchor.newPart(3, emptyMap()) { 0 })
    }
}
