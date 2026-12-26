package com.flashcards.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.flashcards.games.MastersWordTiming
import com.flashcards.util.Constants
import com.flashcards.util.LevelSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The dictionaries that have a level of their own (the abbreviation decks count for their base dictionary). */
private val BASE_DICTS = Constants.DICTIONARIES.keys.filterNot(Constants::isAbbr)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Data class for user preferences. Default values are defined here.
 */
data class UserPreferences(
    val activeDictionaries: Set<String> = setOf("German"),
    val flipRate: Int = 5,
    val autoFlip: Boolean = false,
    val weightedRandom: Boolean = true,
    val theme: String = "Light",
    val language: String = "en",
    val foreignFirst: Boolean = true,
    /** Points and passed exams of the FOCUS dictionary (the ViewModel fills them by [forDict]; the saved values are per dictionary). */
    val totalKnownCount: Int = 0,
    /** The last level whose exam is passed (the free levels count); the shown level never goes beyond it. */
    val unlockedLevel: Int = LevelSystem.FREE_LEVELS,
    /** Badge points and last passed exam level per dictionary id ("German", "British", "American"): every dictionary has its own level. */
    val points: Map<String, Int> = emptyMap(),
    val unlocked: Map<String, Int> = emptyMap(),
    /** January notes 5e: learning progress (progress index file) survives app restarts. */
    val saveProgress: Boolean = true,
    /** Time bar above the footer in training; off by default. */
    val challengeTimer: Boolean = false,
    /** A short tick when a swipe crosses its threshold (no permission needed; can be switched off). */
    val haptics: Boolean = true,
    /** Acronym cards and the abbreviation decks are mixed in; works from level 1 (every card opens at its own CEFR step), off by default, switched on by hand. */
    val abbreviations: Boolean = false,
    /** The user's choice of the switch "Strong language"; it works only after the user has declared 18+ (the ViewModel checks that). */
    val profanity: Boolean = false,
    /** Chosen speech voice per dictionary id ("German", ...); a missing entry = the automatic choice. */
    val voices: Map<String, String> = emptyMap(),
    /** Time of a card of the Master's Word in ms: set by the player, 0.5 s ... 10 s, never zero (default 3 s). */
    val mastersWordTimeMs: Long = MastersWordTiming.DEFAULT_MS,
) {
    fun pointsOf(dict: String): Int = points[dict] ?: 0
    fun unlockedOf(dict: String): Int = unlocked[dict] ?: LevelSystem.FREE_LEVELS
    fun levelOf(dict: String): Int = LevelSystem.shownLevel(pointsOf(dict), unlockedOf(dict))

    /** The same settings with the points and the passed exams of [dict] in [totalKnownCount] and [unlockedLevel]. */
    fun forDict(dict: String): UserPreferences = copy(totalKnownCount = pointsOf(dict), unlockedLevel = unlockedOf(dict))
}

/**
 * Repository for managing user settings using Jetpack DataStore.
 */
class SettingsRepository(context: Context) {
    private val dataStore = context.dataStore

    /**
     * Flow of user preferences, which updates automatically when settings change.
     */
    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data.map { prefs ->
        val savedDictionaries = prefs[PreferencesKeys.ACTIVE_DICTIONARIES] ?: emptySet()
        // If saved set is empty, default to "German". If the user explicitly deselected all, this might re-enable it, 
        // but for a "default" behavior on first run (where it's empty), this logic holds.
        // To be safer: if key is missing, use default. If key exists but is empty, respect empty?
        // DataStore returns null if key is missing.
        val activeDictionaries = if (prefs.contains(PreferencesKeys.ACTIVE_DICTIONARIES)) {
             savedDictionaries
        } else {
             setOf("German")
        }

        UserPreferences(
            activeDictionaries = activeDictionaries,
            flipRate = prefs[PreferencesKeys.FLIP_RATE] ?: 5,
            autoFlip = prefs[PreferencesKeys.AUTO_FLIP] ?: false,
            weightedRandom = prefs[PreferencesKeys.WEIGHTED_RANDOM] ?: true,
            theme = prefs[PreferencesKeys.THEME] ?: "Light",
            language = prefs[PreferencesKeys.LANGUAGE] ?: "en",
            foreignFirst = prefs[PreferencesKeys.FOREIGN_FIRST] ?: true,
            points = BASE_DICTS.associateWith { prefs[PreferencesKeys.points(it)] ?: 0 },
            unlocked = BASE_DICTS.associateWith { prefs[PreferencesKeys.unlocked(it)] ?: LevelSystem.FREE_LEVELS },
            saveProgress = prefs[PreferencesKeys.SAVE_PROGRESS] ?: true,
            challengeTimer = prefs[PreferencesKeys.CHALLENGE_TIMER] ?: false,
            haptics = prefs[PreferencesKeys.HAPTICS] ?: true,
            abbreviations = prefs[PreferencesKeys.ABBREVIATIONS] ?: false,
            profanity = prefs[PreferencesKeys.PROFANITY] ?: false,
            mastersWordTimeMs = MastersWordTiming.valid(prefs[PreferencesKeys.MASTERS_WORD_TIME_MS]),
            voices = Constants.DICTIONARIES.keys.mapNotNull { d -> prefs[PreferencesKeys.voice(d)]?.let { d to it } }.toMap(),
        )
    }

    // Update functions for each preference
    suspend fun updateActiveDictionaries(activeDictionaries: Set<String>) {
        dataStore.edit { it[PreferencesKeys.ACTIVE_DICTIONARIES] = activeDictionaries }
    }
    suspend fun updateFlipRate(flipRate: Int) {
        dataStore.edit { it[PreferencesKeys.FLIP_RATE] = flipRate }
    }
    suspend fun updateAutoFlip(autoFlip: Boolean) {
        dataStore.edit { it[PreferencesKeys.AUTO_FLIP] = autoFlip }
    }
    suspend fun updateWeightedRandom(weightedRandom: Boolean) {
        dataStore.edit { it[PreferencesKeys.WEIGHTED_RANDOM] = weightedRandom }
    }
    suspend fun updateTheme(theme: String) {
        dataStore.edit { it[PreferencesKeys.THEME] = theme }
    }
    suspend fun updateLanguage(language: String) {
        dataStore.edit { it[PreferencesKeys.LANGUAGE] = language }
    }
    suspend fun updateSaveProgress(saveProgress: Boolean) {
        dataStore.edit { it[PreferencesKeys.SAVE_PROGRESS] = saveProgress }
    }
    suspend fun updateChallengeTimer(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.CHALLENGE_TIMER] = enabled }
    }
    suspend fun updateHaptics(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.HAPTICS] = enabled }
    }
    suspend fun updateAbbreviations(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.ABBREVIATIONS] = enabled }
    }
    suspend fun updateProfanity(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.PROFANITY] = enabled }
    }
    /** The saved time is always valid: zero and broken values become the default, others are cut to 0.5 s ... 10 s. */
    suspend fun updateMastersWordTime(ms: Long) {
        dataStore.edit { it[PreferencesKeys.MASTERS_WORD_TIME_MS] = MastersWordTiming.valid(ms) }
    }

    /** An empty [voice] returns to the automatic choice. */
    suspend fun updateVoice(dict: String, voice: String) {
        dataStore.edit { if (voice.isEmpty()) it.remove(PreferencesKeys.voice(dict)) else it[PreferencesKeys.voice(dict)] = voice }
    }
    suspend fun updateForeignFirst(foreignFirst: Boolean) {
        dataStore.edit { it[PreferencesKeys.FOREIGN_FIRST] = foreignFirst }
    }
    /** Statistics reset: the badge points and the passed exams of every dictionary start again at 0 (the old shared keys go too). */
    suspend fun resetTotalKnownCount() {
        dataStore.edit {
            it.remove(PreferencesKeys.TOTAL_KNOWN_COUNT)
            it.remove(PreferencesKeys.UNLOCKED_LEVEL)
            BASE_DICTS.forEach { d ->
                it[PreferencesKeys.points(d)] = 0
                it[PreferencesKeys.unlocked(d)] = LevelSystem.FREE_LEVELS
            }
        }
    }

    /** Debug builds only. */
    suspend fun setTotalKnownCount(dict: String, count: Int) {
        dataStore.edit { it[PreferencesKeys.points(dict)] = count }
    }

    suspend fun setUnlockedLevel(dict: String, level: Int) {
        dataStore.edit { it[PreferencesKeys.unlocked(dict)] = level }
    }

    /** Read-modify-write inside one edit, so fast swipes can't overwrite each other. */
    suspend fun incrementTotalKnownCount(dict: String) {
        dataStore.edit { it[PreferencesKeys.points(dict)] = (it[PreferencesKeys.points(dict)] ?: 0) + 1 }
    }

    /**
     * Keys for DataStore preferences.
     */
    private object PreferencesKeys {
        val ACTIVE_DICTIONARIES = stringSetPreferencesKey("active_dictionaries")
        val FLIP_RATE = intPreferencesKey("flip_rate")
        val AUTO_FLIP = booleanPreferencesKey("auto_flip")
        val WEIGHTED_RANDOM = booleanPreferencesKey("weighted_random")
        val THEME = stringPreferencesKey("theme")
        val LANGUAGE = stringPreferencesKey("language")
        val FOREIGN_FIRST = booleanPreferencesKey("foreign_first")
        val TOTAL_KNOWN_COUNT = intPreferencesKey("total_known_count")
    val UNLOCKED_LEVEL = intPreferencesKey("unlocked_level")
        val SAVE_PROGRESS = booleanPreferencesKey("save_progress")
        val CHALLENGE_TIMER = booleanPreferencesKey("challenge_timer")
        val HAPTICS = booleanPreferencesKey("haptics")
        val ABBREVIATIONS = booleanPreferencesKey("abbreviations")
        val PROFANITY = booleanPreferencesKey("profanity")
        val MASTERS_WORD_TIME_MS = longPreferencesKey("masters_word_time_ms")
        fun voice(dict: String) = stringPreferencesKey("voice_$dict")
        fun points(dict: String) = intPreferencesKey("total_known_$dict")
        fun unlocked(dict: String) = intPreferencesKey("unlocked_$dict")
    }
}
