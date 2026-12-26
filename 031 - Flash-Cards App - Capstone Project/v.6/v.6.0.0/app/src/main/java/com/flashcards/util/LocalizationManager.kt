package com.flashcards.util

import android.util.Log
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject
import java.io.IOException
import java.text.NumberFormat
import java.util.Locale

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
            Log.w("LocalizationManager", "locales.json could not be read", e)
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

    /** Language of the interface ("en", "de", "ru"). */
    val language: String get() = currentLanguage

    /** Numbers follow the language of the interface, not the locale of the phone: decimal point in English, comma in German and Russian. */
    val locale: Locale get() = Locale.forLanguageTag(currentLanguage)

    fun number(value: Double, decimals: Int): String = String.format(locale, "%.${decimals}f", value)

    fun integer(value: Int): String = NumberFormat.getIntegerInstance(locale).format(value)

    /** "99%" in English, "99 %" (non-breaking space) in German and Russian. */
    fun percent(value: Int): String = if (currentLanguage == "en") "$value%" else "$value\u00a0%"

    /** A text with %d / %f placeholders, formatted with the language of the interface. */
    fun format(key: String, vararg args: Any): String = String.format(locale, getString(key), *args)

    /** The numbers of the installed database in the Help text: {de_words}, {de_cards}, {gb_words}, {gb_cards}, {us_words}, {us_cards}; "…" until they are read. */
    fun withDictionaryNumbers(text: String, counts: Map<Int, DictionaryCounts>?): String {
        var out = text
        for ((id, prefix) in listOf(0 to "de", 1 to "gb", 2 to "us")) {
            out = out.replace("{${prefix}_words}", counts?.get(id)?.let { integer(it.words) } ?: "…")
                .replace("{${prefix}_cards}", counts?.get(id)?.let { integer(it.cards) } ?: "…")
        }
        return out
    }

    fun getString(key: String): String {
        // Missing in this language -> English -> the key itself.
        val langObject = rootJson.optJSONObject(currentLanguage)
        if (langObject != null && langObject.has(key)) return langObject.getString(key)
        return rootJson.optJSONObject("en")?.optString(key, key) ?: key
    }
}
