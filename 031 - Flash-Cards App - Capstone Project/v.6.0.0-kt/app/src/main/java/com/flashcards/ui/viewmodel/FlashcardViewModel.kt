package com.flashcards.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashcards.data.model.Flashcard
import com.flashcards.data.model.SessionStats
import com.flashcards.data.repository.SettingsRepository
import com.flashcards.data.repository.UserPreferences
import com.flashcards.util.Constants
import com.flashcards.util.DictionaryLoader
import com.flashcards.util.LocalizationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

class FlashcardViewModel(
    private val dictionaryLoader: DictionaryLoader,
    private val settingsRepository: SettingsRepository,
    val localizationManager: LocalizationManager
) : ViewModel() {

    private val _vocabulary = mutableListOf<Flashcard>()
    private val existingWordsSet = mutableSetOf<Pair<String, String>>()

    private val _currentCard = MutableStateFlow<Flashcard?>(null)
    val currentCard: StateFlow<Flashcard?> = _currentCard.asStateFlow()

    private val _stats = MutableStateFlow(SessionStats())
    val stats: StateFlow<SessionStats> = _stats.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** False until saved settings are loaded; the splash screen stays up until then. */
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _userPreferences = MutableStateFlow(UserPreferences())
    val userPreferences: StateFlow<UserPreferences> = _userPreferences.asStateFlow()

    private val _activeSources = MutableStateFlow<Set<String>>(emptySet())
    val activeSources: StateFlow<Set<String>> = _activeSources.asStateFlow()

    private val reactionTimes = mutableListOf<Double>()
    private var cardLoadTime: Long = 0
    private val sessionStartTime = System.currentTimeMillis()

    private var autoFlipJob: Job? = null

    init {
        viewModelScope.launch {
            settingsRepository.userPreferencesFlow.collect { prefs ->
                // Language first: UI reading strings recomposes on the prefs change below.
                localizationManager.loadLanguage(prefs.language)
                _userPreferences.value = prefs
                _activeSources.value = prefs.activeDictionaries
                _isReady.value = true
                
                manageAutoFlip(prefs.autoFlip, prefs.flipRate)

                // Load active dictionaries if not already loaded
                prefs.activeDictionaries.forEach { name ->
                    if (_vocabulary.none { it.sourceId == name }) {
                        val assetPath = when(name) {
                            "British" -> Constants.ASSET_OXFORD
                            "American" -> Constants.ASSET_ANC
                            "German" -> Constants.ASSET_DEU
                            else -> null
                        }
                        assetPath?.let { loadDictionaryFromAsset(name, it) }
                    }
                }
            }
        }
    }

    fun toggleDictionary(name: String, assetPath: String) {
        val current = _activeSources.value.toMutableSet()
        if (current.contains(name)) {
            current.remove(name)
        } else {
            current.add(name)
            if (_vocabulary.none { it.sourceId == name }) {
                loadDictionaryFromAsset(name, assetPath)
            }
        }
        _activeSources.value = current
        viewModelScope.launch { settingsRepository.updateActiveDictionaries(current) }
    }

    private fun loadDictionaryFromAsset(dictName: String, assetPath: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val dictionary = dictionaryLoader.loadDictionary(assetPath, dictName)
            _vocabulary.addAll(dictionary)
            if (_currentCard.value == null) nextCard(userPreferences.value.weightedRandom)
            _isLoading.value = false
        }
    }

    private fun manageAutoFlip(enabled: Boolean, rate: Int) {
        autoFlipJob?.cancel()
        if (enabled) {
            autoFlipJob = viewModelScope.launch {
                while (true) {
                    delay(rate * 1000L)
                    if (_currentCard.value?.isFlipped == true) {
                        nextCard(_userPreferences.value.weightedRandom)
                    } else {
                        toggleFlip()
                    }
                }
            }
        }
    }
    
    fun getSessionTime(): String {
        val duration = System.currentTimeMillis() - sessionStartTime
        val seconds = (duration / 1000) % 60
        val minutes = (duration / (1000 * 60)) % 60
        val hours = duration / (1000 * 60 * 60)
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    // Settings Updates
    fun updateAutoFlip(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateAutoFlip(enabled) }
    fun updateFlipRate(rate: Int) = viewModelScope.launch { settingsRepository.updateFlipRate(rate) }
    fun updateWeightedRandom(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateWeightedRandom(enabled) }
    fun updateTheme(theme: String) = viewModelScope.launch { settingsRepository.updateTheme(theme) }
    fun updateLanguage(language: String) {
        localizationManager.loadLanguage(language)
        viewModelScope.launch { settingsRepository.updateLanguage(language) }
    }
    fun updateForeignFirst(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateForeignFirst(enabled) }

    fun nextCard(useWeighted: Boolean) {
        val activeVocab = _vocabulary.filter { _activeSources.value.contains(it.sourceId) }
        if (activeVocab.isEmpty()) {
            _currentCard.value = null
            return
        }

        val next = if (useWeighted) {
            val totalWeight = activeVocab.sumOf { it.weight }
            var randomVal = Random.nextDouble() * totalWeight
            activeVocab.firstOrNull {
                randomVal -= it.weight
                randomVal <= 0
            } ?: activeVocab.random()
        } else {
            activeVocab.random()
        }
        
        _currentCard.value = next.copy(isFlipped = false)
        cardLoadTime = System.currentTimeMillis()
    }

    fun updateWeight(isKnown: Boolean) {
        val card = _currentCard.value ?: return
        
        if (cardLoadTime > 0) {
            val delta = (System.currentTimeMillis() - cardLoadTime) / 1000.0
            if (delta < Constants.REACTION_TIME_THRESHOLD_SEC) reactionTimes.add(delta)
        }

        _vocabulary.find { it.word == card.word && it.sourceId == card.sourceId }?.let {
            val newWeight = if (isKnown) {
                it.weight * Constants.WEIGHT_DECREASE_FACTOR
            } else {
                it.weight * Constants.WEIGHT_INCREASE_FACTOR
            }
            it.weight = newWeight.coerceIn(Constants.WEIGHT_MIN, Constants.WEIGHT_MAX)
        }

        val newKnownCount = _stats.value.known + if (isKnown) 1 else 0

        _stats.value = _stats.value.copy(
            viewed = _stats.value.viewed + 1,
            known = newKnownCount,
            unknown = _stats.value.unknown + if (!isKnown) 1 else 0,
            mrt = if (reactionTimes.isNotEmpty()) reactionTimes.average() else 0.0
        )

        if (isKnown) {
            viewModelScope.launch {
                settingsRepository.updateTotalKnownCount(_userPreferences.value.totalKnownCount + 1)
            }
        }
    }

    fun toggleFlip() {
        _currentCard.value = _currentCard.value?.copy(isFlipped = !(_currentCard.value?.isFlipped ?: false))
    }

    fun takeScreenshot(bitmap: Bitmap, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val screenshotDir = File(context.cacheDir, "screenshots")
                if (!screenshotDir.exists()) screenshotDir.mkdirs()
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val file = File(screenshotDir, "screenshot_$timestamp.png")
                FileOutputStream(file).use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
