package com.flashcards.util

import android.content.Context
import android.util.Log
import com.flashcards.data.model.Flashcard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads dictionary parts (500 cards each) from assets: dict/<name>/000.tsv, 001.tsv, ...
 * The parts are generated at build time by the splitDictionaries Gradle task.
 */
class DictionaryLoader(private val context: Context) {

    /** Parts of speech per dictionary; cards share these strings instead of holding copies. */
    private val speechParts = ConcurrentHashMap<String, List<String>>()

    suspend fun partCount(dir: String): Int = withContext(Dispatchers.IO) {
        context.assets.list(dir)?.size ?: 0
    }

    suspend fun loadPart(dir: String, part: Int, sourceId: String): List<Flashcard> = withContext(Dispatchers.IO) {
        try {
            val names = speechParts.getOrPut(dir) { context.assets.open("$dir.pos").bufferedReader().use { it.readLines() } }
            context.assets.open("$dir/%03d.tsv".format(part)).bufferedReader().useLines {
                parsePart(it, sourceId, part, names)
            }
        } catch (e: IOException) {
            Log.e("DictionaryLoader", "Error loading $dir part $part", e)
            emptyList()
        }
    }
}

/** Lines "word<TAB>n<TAB>translation<TAB>n" (n = line in [speechParts]) -> cards with their dictionary-wide index. */
fun parsePart(lines: Sequence<String>, sourceId: String, part: Int, speechParts: List<String>): List<Flashcard> =
    lines.mapIndexedNotNull { i, line ->
        val f = line.split('\t')
        if (f.size != 4 || f[0].isEmpty()) {
            null
        } else {
            Flashcard(
                f[0], f[2], sourceId, part * Constants.PART_SIZE + i,
                wordPart = f[1].toIntOrNull()?.let(speechParts::getOrNull).orEmpty(),
                defPart = f[3].toIntOrNull()?.let(speechParts::getOrNull).orEmpty(),
            )
        }
    }.toList()
