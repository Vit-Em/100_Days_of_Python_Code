package com.flashcards.util

import java.io.File
import java.nio.ByteBuffer
import org.junit.Assert.assertEquals
import org.junit.Test

/** The three version numbers of the dictionary database cannot drift apart (see CLAUDE.md, dictionary numbers). */
class DictionaryVersionTest {
    private fun header(path: String) = ByteArray(64).also { bytes -> File(path).inputStream().use { it.read(bytes) } }

    @Test
    fun roomTheLoaderAndTheSampleDatabaseHaveTheSameVersion() {
        val source = File("src/main/java/com/flashcards/data/db/DictionaryDb.kt").readText()
        val room = Regex("version = (\\d+),").find(source)!!.groupValues[1].toInt()
        assertEquals(room, DictionaryLoader.DB_VERSION)
        assertEquals(room, ByteBuffer.wrap(header("src/dictionaries/sample_db/databases/dictionaries.db"), 60, 4).int)
    }
}
