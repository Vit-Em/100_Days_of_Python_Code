package com.flashcards.util

import android.content.Context
import org.json.JSONObject
import java.io.IOException

class LocalizationManager(private val context: Context) {

    private var rootJson = JSONObject()
    private var currentLanguage = "en" // Default language

    init {
        loadAllLocales()
    }

    private fun loadAllLocales() {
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

    fun getString(key: String): String {
        val langObject = rootJson.optJSONObject(currentLanguage)
        // Fallback to "en" if the requested language object is missing
        val validLangObject = langObject ?: rootJson.optJSONObject("en")
        
        return validLangObject?.optString(key, key) ?: key
    }
}
