package com.flashcards.util

import android.content.Context
import org.json.JSONObject
import java.io.IOException

class LevelSystem(context: Context) {

    companion object {
        const val MAX_LEVEL = 100
    }

    private var tiers = listOf<JSONObject>()

    init {
        loadAchievements(context)
    }

    private fun loadAchievements(context: Context) {
        try {
            val assetPath = "achievements.json"
            val jsonString = context.assets.open(assetPath).bufferedReader().use { it.readText() }
            val root = JSONObject(jsonString)
            val array = root.optJSONArray("language_learning_progression")
            val list = mutableListOf<JSONObject>()
            if (array != null) {
                for (i in 0 until array.length()) {
                    list.add(array.getJSONObject(i))
                }
            }
            tiers = list
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun calculateLevel(knownCount: Int): Int {
        return (knownCount / 10).coerceAtMost(MAX_LEVEL)
    }

    fun calculatePointsToNextLevel(knownCount: Int): Int {
        val currentLevel = calculateLevel(knownCount)
        if (currentLevel >= MAX_LEVEL) return 0
        val nextLevelPoints = (currentLevel + 1) * 10
        return nextLevelPoints - knownCount
    }

    fun getLevelTitle(level: Int, language: String): String {
        for (tier in tiers) {
            val levelsArray = tier.optJSONArray("levels") ?: continue
            for (i in 0 until levelsArray.length()) {
                val levelObj = levelsArray.getJSONObject(i)
                if (levelObj.optInt("level") == level) {
                    val key = if (language == "en") "title" else "title_$language"
                    return levelObj.optString(key, levelObj.optString("title", ""))
                }
            }
        }
        return "Novice"
    }

    fun getTierTitle(level: Int, language: String): String {
        for (tier in tiers) {
            val levelsArray = tier.optJSONArray("levels") ?: continue
            for (i in 0 until levelsArray.length()) {
                val levelObj = levelsArray.getJSONObject(i)
                if (levelObj.optInt("level") == level) {
                    val key = if (language == "en") "tier" else "tier_$language"
                    return tier.optString(key, tier.optString("tier", ""))
                }
            }
        }
        return ""
    }
}
