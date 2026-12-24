package com.flashcards.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ProgressStoreResetTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun filled(file: File) = ProgressStore(file).apply {
        setPart("German", 3)
        record("German", "Haus\tдом", 0.64)
        recordDay("2026-12-07", "German", known = true, mastered = true, reactionMs = 1200)
    }

    @Test
    fun `clear removes parts, words and the daily log`() {
        val store = filled(File(folder.root, "progress.tsv"))
        assertTrue(store.serialize().isNotEmpty())
        store.clear()
        assertEquals("", store.serialize())
        assertEquals(0, store.part("German"))
        assertEquals(null, store.word("German", "Haus\tдом"))
        assertEquals(null, store.day("2026-12-07", "German"))
    }

    @Test
    fun `the backup holds exactly the state before the reset`() {
        val file = File(folder.root, "progress.tsv")
        val store = filled(file)
        val before = store.serialize()
        store.writeBackup(before, "20261207-120000")
        store.clear()
        val backup = File(folder.root, "progress.tsv.reset-20261207-120000")
        assertTrue(backup.exists())
        assertEquals(before, backup.readText())
        // the backup can be loaded again: nothing is lost
        val restored = ProgressStore(file).apply { parse(backup.readText()) }
        assertEquals(3, restored.part("German"))
        assertEquals(0.64, restored.word("German", "Haus\tдом")!!.weight, 0.0)
    }
}
