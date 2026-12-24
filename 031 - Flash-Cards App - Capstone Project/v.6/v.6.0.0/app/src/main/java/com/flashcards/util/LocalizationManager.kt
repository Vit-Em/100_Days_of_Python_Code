package com.flashcards.util

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject
import java.io.IOException

class LocalizationManager(private val context: Context) {

    private var rootJson = JSONObject()

    /** Compose state: every UI part that shows a string redraws by itself when the language changes. */
    private var currentLanguage by mutableStateOf("en")

    /** Blocking asset IO: call once from a background dispatcher before the UI shows. */
    fun load() {
        try {
            val jsonString = context.assets.open("locales.json").bufferedReader().use { it.readText() }
            rootJson = JSONObject(jsonString)
        } catch (e: IOException) {
            e.printStackTrace()
            rootJson = JSONObject()
        }
    }

    fun loadLanguage(language: String) {
        currentLanguage = language
    }

    /** The text in a given language (a game played in the foreign language); null or missing = the interface language. */
    fun getString(key: String, language: String?): String {
        val obj = language?.let { rootJson.optJSONObject(it) }
        return if (obj != null && obj.has(key)) obj.getString(key) else getString(key)
    }

    fun getString(key: String): String {
        // Missing in this language -> English -> the key itself.
        val langObject = rootJson.optJSONObject(currentLanguage)
        if (langObject != null && langObject.has(key)) return langObject.getString(key)
        return rootJson.optJSONObject("en")?.optString(key, key) ?: key
    }
}
