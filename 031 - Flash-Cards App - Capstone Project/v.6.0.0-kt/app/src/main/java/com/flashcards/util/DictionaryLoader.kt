package com.flashcards.util

import android.content.Context
import android.util.Log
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

/**
 * Table rows (tab separated: Weight, Word_1, Part_1, Word_2, Part_2, further tables) -> cards with their
 * dictionary-wide index. Only Word_1 and Word_2 are kept in memory.
 */
fun parsePart(lines: Sequence<String>, sourceId: String, part: Int): List<Flashcard> =
    lines.mapIndexedNotNull { i, line ->
        val f = line.split('\t', limit = 5)
        if (f.size < 4 || f[1].isEmpty() || f[3].isEmpty()) null
        else Flashcard(f[1], f[3], sourceId, part * Constants.PART_SIZE + i)
    }.toList()
