package com.flashcards.util

import android.content.Context
import android.util.Log
import com.flashcards.data.model.Flashcard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Loads dictionaries directly from the app's assets.
 */
class DictionaryLoader(private val context: Context) {

    suspend fun loadDictionary(assetPath: String, sourceId: String): List<Flashcard> = withContext(Dispatchers.IO) {
        try {
            context.assets.open(assetPath).bufferedReader().useLines { lines ->
                parseDictionary(lines, sourceId).also {
                    Log.d("DictionaryLoader", "Loaded ${it.size} cards from $assetPath")
                }
            }
        } catch (e: IOException) {
            Log.e("DictionaryLoader", "Error loading dictionary: $assetPath", e)
            emptyList()
        }
    }
}

/** Parses CSV lines (first line = header) into flashcards; rows with a wrong column count are skipped. */
fun parseDictionary(lines: Sequence<String>, sourceId: String): List<Flashcard> {
    val it = lines.iterator()
    if (!it.hasNext()) return emptyList()
    val headers = parseCsvLine(it.next())
    val cards = mutableListOf<Flashcard>()
    while (it.hasNext()) {
        val values = parseCsvLine(it.next())
        if (values.size == headers.size) {
            Flashcard.fromCsvRow(headers.zip(values).toMap(), sourceId)?.let(cards::add)
        }
    }
    return cards
}

/** Splits one CSV line; supports "quoted, fields" and "" escapes. Values are trimmed. */
fun parseCsvLine(line: String): List<String> {
    val fields = mutableListOf<String>()
    val sb = StringBuilder()
    var inQuotes = false
    var i = 0
    while (i < line.length) {
        val c = line[i]
        when {
            c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> { sb.append('"'); i++ }
            c == '"' -> inQuotes = !inQuotes
            c == ',' && !inQuotes -> { fields.add(sb.toString().trim()); sb.clear() }
            else -> sb.append(c)
        }
        i++
    }
    fields.add(sb.toString().trim())
    return fields
}
