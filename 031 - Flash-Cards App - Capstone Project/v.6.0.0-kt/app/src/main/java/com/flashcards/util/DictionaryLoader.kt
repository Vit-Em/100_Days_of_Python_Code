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

    /** Fingerprint of the packaged dictionaries, written by the build. */
    suspend fun version(): String = withContext(Dispatchers.IO) {
        context.assets.open("dict/version.txt").bufferedReader().use { it.readText().trim() }
    }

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

/** Lines "word<TAB>part<TAB>translation<TAB>part" -> cards with their dictionary-wide index. */
fun parsePart(lines: Sequence<String>, sourceId: String, part: Int): List<Flashcard> =
    lines.mapIndexedNotNull { i, line ->
        val f = line.split('\t')
        if (f.size != 4 || f[0].isEmpty()) null
        else Flashcard(f[0], f[2], sourceId, part * Constants.PART_SIZE + i, wordPart = f[1], defPart = f[3])
    }.toList()
