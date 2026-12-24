package com.flashcards.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** GB (Oxford_en) and US (ANC_en) share many words: their weights and daily scores must stay apart, also after a restart. */
class ProgressStoreDictionariesTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val key = "colour\tцвет" // the same word and translation in both English dictionaries

    @Test
    fun `the same word keeps its own weight and score in British and American`() {
        val store = ProgressStore(File(folder.root, "progress.tsv"))
        // Mixed session: answers alternate between the two dictionaries.
        store.record("British", key, 0.8)
        store.record("American", key, 1.2)
        store.recordDay("2026-12-07", "British", known = true, mastered = false)
        store.recordDay("2026-12-07", "American", known = false, mastered = false)
        store.recordDay("2026-12-07", "British", known = true, mastered = true)

        assertEquals(0.8, store.word("British", key)!!.weight, 1e-9)
        assertEquals(1.2, store.word("American", key)!!.weight, 1e-9)
        assertEquals(2, store.day("2026-12-07", "British")!!.known)
        assertEquals(0, store.day("2026-12-07", "American")!!.known)
        assertEquals(1, store.day("2026-12-07", "American")!!.unknown)

        // ... and after the phone has stored and read the file again.
        val reread = ProgressStore(File(folder.root, "other.tsv")).apply { parse(store.serialize()) }
        assertEquals(0.8, reread.word("British", key)!!.weight, 1e-9)
        assertEquals(1.2, reread.word("American", key)!!.weight, 1e-9)
        assertNotNull(reread.day("2026-12-07", "American"))
        assertEquals(2, reread.day("2026-12-07", "British")!!.known)
    }
}
