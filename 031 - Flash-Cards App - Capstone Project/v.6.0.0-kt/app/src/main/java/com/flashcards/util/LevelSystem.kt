package com.flashcards.util

import android.content.Context
import org.json.JSONObject

class LevelSystem(private val context: Context) {

    companion object {
        const val MAX_LEVEL = 100
        const val POINTS_PER_LEVEL = 10
    }

    /** Indexed once at start: level -> its JSON entry and its tier entry (direct lookup, no search). */
    private val levelEntries = arrayOfNulls<JSONObject>(MAX_LEVEL + 1)
    private val tierEntries = arrayOfNulls<JSONObject>(MAX_LEVEL + 1)

    /** Blocking asset IO: call once from a background dispatcher before the UI shows. */
    fun load() {
        try {
            val json = context.assets.open("achievements.json").bufferedReader().use { it.readText() }
            val tiers = JSONObject(json).optJSONArray("language_learning_progression")
            for (t in 0 until (tiers?.length() ?: 0)) {
                val tier = tiers!!.getJSONObject(t)
                val levels = tier.optJSONArray("levels") ?: continue
                for (i in 0 until levels.length()) {
                    val entry = levels.getJSONObject(i)
                    val level = entry.optInt("level", -1)
                    if (level in 0..MAX_LEVEL) {
                        levelEntries[level] = entry
                        tierEntries[level] = tier
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun calculateLevel(knownCount: Int): Int {
        return (knownCount / POINTS_PER_LEVEL).coerceAtMost(MAX_LEVEL)
    }

    fun calculatePointsToNextLevel(knownCount: Int): Int {
        val currentLevel = calculateLevel(knownCount)
        if (currentLevel >= MAX_LEVEL) return 0
        val nextLevelPoints = (currentLevel + 1) * POINTS_PER_LEVEL
        return nextLevelPoints - knownCount
    }

    fun getLevelTitle(level: Int, language: String): String =
        levelEntries.getOrNull(level)?.localized("title", language) ?: "Novice"

    fun getTierTitle(level: Int, language: String): String =
        tierEntries.getOrNull(level)?.localized("tier", language) ?: ""

    /** "title" for EN, "title_de"/"title_ru" otherwise, falling back to English. */
    private fun JSONObject.localized(key: String, language: String): String =
        optString(if (language == "en") key else "${key}_$language", optString(key, ""))
}
