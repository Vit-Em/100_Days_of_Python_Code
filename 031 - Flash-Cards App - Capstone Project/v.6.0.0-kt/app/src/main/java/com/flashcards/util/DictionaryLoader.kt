package com.flashcards.util

import android.content.Context
import android.util.Log
import com.flashcards.data.model.Entry
import com.flashcards.data.model.Flashcard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Loads dictionary parts (500 words each) from assets: dict/<name>/000.tsv, 001.tsv, ...
 * The parts are generated at build time by the splitDictionaries Gradle task.
 */
class DictionaryLoader(private val context: Context) {

    suspend fun partCount(dir: String): Int = withContext(Dispatchers.IO) {
        context.assets.list(dir)?.size ?: 0
    }

    suspend fun loadPart(dir: String, part: Int, sourceId: String): List<Flashcard> = withContext(Dispatchers.IO) {
        try {
            context.assets.open("$dir/%03d.tsv".format(part)).bufferedReader().useLines {
                parsePart(it, sourceId, part)
            }
        } catch (e: IOException) {
            Log.e("DictionaryLoader", "Error loading $dir part $part", e)
            emptyList()
        }
    }
}

/** Columns of one table; every further table (year) repeats them to the right. */
private const val TABLE_WIDTH = 5

/** Table rows (tab separated, all columns of all tables) -> cards with their dictionary-wide index. */
fun parsePart(lines: Sequence<String>, sourceId: String, part: Int): List<Flashcard> =
    lines.mapIndexedNotNull { i, line ->
        val tables = line.split('\t').chunked(TABLE_WIDTH).map(::parseEntry)
        tables.firstOrNull()?.let { main ->
            Flashcard(main.word, main.translation, sourceId, part * Constants.PART_SIZE + i, tables = tables)
        }
    }.toList()

private fun parseEntry(f: List<String>): Entry? =
    if (f.size < TABLE_WIDTH || f[1].isEmpty() || f[3].isEmpty()) null
    else Entry(f[0].toDoubleOrNull(), f[1], f[2], f[3], f[4])
