package com.flashcards.util

import android.util.Log
import android.content.Context
import org.json.JSONObject

class LevelSystem(private val context: Context) {

    companion object {
        const val MAX_LEVEL = 100
        const val POINTS_PER_LEVEL = 10
        const val LEVELS_PER_RANK = 10

        /** Levels 0 and 1 open without an exam (a quick start); the first exam opens level 2. */
        const val FREE_LEVELS = 1

        /** A short exam of a level / a full exam at the border of a rank (levels 10, 20, ... 100): number of questions. */
        const val SHORT_QUESTIONS = 5
        const val RANK_QUESTIONS = 10

        fun rawLevel(points: Int): Int = (points / POINTS_PER_LEVEL).coerceAtMost(MAX_LEVEL)

        /**
         * The highest level that may be shown: [unlocked] = the last level whose exam is passed (the free levels count as passed).
         * Only even levels have an exam (half as many exams); the odd level after a passed exam opens free.
         */
        fun levelCap(unlocked: Int): Int =
            (if (unlocked >= 2 && unlocked % 2 == 0) unlocked + 1 else maxOf(unlocked, FREE_LEVELS)).coerceAtMost(MAX_LEVEL)

        /** The level on the badge: points are always counted, but every new level opens only after its exam is passed. */
        fun shownLevel(points: Int, unlocked: Int): Int = minOf(rawLevel(points), levelCap(unlocked))

        /** The open CEFR step: 1 = A1 (levels 0-19) ... 5 = C1 (from level 80). A card with acronym <= step may be shown. */
        fun openStep(shownLevel: Int): Int = minOf(shownLevel / 20 + 1, 5)

        /** True while the points would already give the next level, but its exam is not passed. */
        fun examReady(points: Int, unlocked: Int): Boolean = rawLevel(points) > levelCap(unlocked)

        /** The level the next exam opens. */
        fun examLevel(unlocked: Int): Int = levelCap(unlocked) + 1

        fun isRankExam(level: Int): Boolean = level % LEVELS_PER_RANK == 0

        fun examQuestions(level: Int): Int = if (isRankExam(level)) RANK_QUESTIONS else SHORT_QUESTIONS

        /**
         * Correct answers needed for the exam of [level]: short but hard. Short exam (5 questions): 4 below level 20, 5 later
         * (chance to pass by guessing 19 %, 3 %). Rank exam (10 questions): 8 for level 10, 9 later (5.5 %, 1.1 %).
         */
        fun passScore(level: Int): Int = if (isRankExam(level)) {
            if (level <= LEVELS_PER_RANK) 8 else 9
        } else {
            if (level < 20) 4 else 5
        }

        /** Players from before the exams keep all the levels they have earned. */
        fun impliedUnlocked(points: Int): Int = maxOf(FREE_LEVELS, rawLevel(points))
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
            Log.w("LevelSystem", "The level table could not be read", e)
        }
    }

    /** [unlocked] = the last level whose exam is passed; the default lets every level through. */
    fun calculateLevel(knownCount: Int, unlocked: Int = MAX_LEVEL): Int = shownLevel(knownCount, unlocked)

    fun calculatePointsToNextLevel(knownCount: Int, unlocked: Int = MAX_LEVEL): Int {
        if (examReady(knownCount, unlocked)) return 0 // the ring is full, the exam is next
        val currentLevel = calculateLevel(knownCount, unlocked)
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
