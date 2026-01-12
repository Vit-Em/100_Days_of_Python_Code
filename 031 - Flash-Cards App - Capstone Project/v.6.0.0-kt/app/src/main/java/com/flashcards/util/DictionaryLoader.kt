package com.flashcards.util

import android.content.Context
import android.util.Log
import com.flashcards.data.model.Flashcard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * A utility class to load dictionaries directly from the app's assets.
 * This provides a simpler alternative to the repository pattern.
 */
class DictionaryLoader(private val context: Context) {

    suspend fun loadDictionary(assetPath: String, sourceId: String): List<Flashcard> = withContext(Dispatchers.IO) {
        Log.d("DictionaryLoader", "Loading dictionary from: $assetPath")
        try {
            context.assets.open(assetPath).bufferedReader().useLines { lines ->
                val linesIterator = lines.iterator()
                if (!linesIterator.hasNext()) {
                    Log.w("DictionaryLoader", "Empty file: $assetPath")
                    return@useLines emptyList()
                }

                val headers = linesIterator.next().split(",").map { it.trim() }
                val flashcards = mutableListOf<Flashcard>()

                while (linesIterator.hasNext()) {
                    val line = linesIterator.next()
                    val values = line.split(",").map { it.trim() }
                    if (values.size == headers.size) {
                        val rowMap = headers.zip(values).toMap()
                        Flashcard.fromCsvRow(rowMap, sourceId)?.let {
                            flashcards.add(it)
                        }
                    }
                }
                Log.d("DictionaryLoader", "Loaded ${flashcards.size} cards from $assetPath")
                flashcards
            }
        } catch (e: IOException) {
            Log.e("DictionaryLoader", "Error loading dictionary: $assetPath", e)
            emptyList()
        }
    }
}
