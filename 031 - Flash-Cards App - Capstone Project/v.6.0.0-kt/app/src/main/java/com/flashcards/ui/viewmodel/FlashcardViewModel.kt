package com.flashcards.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flashcards.data.model.Flashcard
import com.flashcards.data.model.SessionStats
import com.flashcards.data.repository.CloudRepository
import com.flashcards.data.repository.SettingsRepository
import com.flashcards.data.repository.UserPreferences
import com.flashcards.util.Constants
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class FlashcardViewModel(
    private val repository: CloudRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val _vocabulary = mutableListOf<Flashcard>()
    private val existingWordsSet = mutableSetOf<Pair<String, String>>() // word, sourceId

    private val _currentCard = MutableStateFlow<Flashcard?>(null)
    val currentCard: StateFlow<Flashcard?> = _currentCard

    private val _stats = MutableStateFlow(SessionStats())
    val stats: StateFlow<SessionStats> = _stats

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _userPreferences = MutableStateFlow(UserPreferences(emptySet(), 5, false, true, "Light", "en", true, true))
    val userPreferences: StateFlow<UserPreferences> = _userPreferences

    private val _activeSources = MutableStateFlow<Set<String>>(emptySet())
    val activeSources: StateFlow<Set<String>> = _activeSources

    private val sessionStartTime = System.currentTimeMillis()

    fun getSessionTime(): String {
        val durationMillis = System.currentTimeMillis() - sessionStartTime
        val seconds = (durationMillis / 1000) % 60
        val minutes = (durationMillis / (1000 * 60)) % 60
        val hours = (durationMillis / (1000 * 60 * 60))
        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }

    private val reactionTimes = mutableListOf<Double>()
    private var cardLoadTime: Long = 0

    private val dictStates = mutableMapOf<String, DictState>()
    private val fetchJobs = mutableMapOf<String, Job>()
    private var autoFlipJob: Job? = null

    data class DictState(
        var byteOffset: Long = 0,
        var buffer: String = "",
        var headers: List<String>? = null
    )

    init {
        // Load settings
        viewModelScope.launch {
            settingsRepository.userPreferencesFlow.collect { prefs ->
                _userPreferences.value = prefs
                _activeSources.value = prefs.activeDictionaries
                
                // Restart auto-flip if needed
                manageAutoFlip(prefs.autoFlip, prefs.flipRate)

                // Sync dictionaries that are active but not being fetched
                prefs.activeDictionaries.forEach { name ->
                    if (!fetchJobs.containsKey(name)) {
                        val url = when(name) {
                            "British" -> Constants.URL_OXFORD
                            "American" -> Constants.URL_ANC
                            "German" -> Constants.URL_DEU
                            else -> null
                        }
                        url?.let { startFetching(name, it) }
                    }
                }
            }
        }

        // Initialize dictionary states
        Constants.run {
            listOf("British", "American", "German").forEach {
                dictStates[it] = DictState()
            }
        }
    }

    fun toggleDictionary(name: String, url: String) {
        val current = _activeSources.value.toMutableSet()
        if (current.contains(name)) {
            current.remove(name)
            fetchJobs[name]?.cancel()
            fetchJobs.remove(name)
        } else {
            current.add(name)
            startFetching(name, url)
        }
        _activeSources.value = current
        viewModelScope.launch {
            settingsRepository.updateActiveDictionaries(current)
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

    fun updateAutoFlip(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateAutoFlip(enabled)
        }
    }

    fun updateFlipRate(rate: Int) {
        viewModelScope.launch {
            settingsRepository.updateFlipRate(rate)
        }
    }

    fun updateWeightedRandom(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateWeightedRandom(enabled)
        }
    }

    fun updateTheme(theme: String) {
        viewModelScope.launch {
            settingsRepository.updateTheme(theme)
        }
    }

    fun updateLanguage(language: String) {
        viewModelScope.launch {
            settingsRepository.updateLanguage(language)
        }
    }

    fun updateForeignFirst(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateForeignFirst(enabled)
        }
    }
    
    fun updateCacheEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateCacheEnabled(enabled)
        }
    }

    private fun startFetching(name: String, url: String) {
        if (fetchJobs.containsKey(name)) return

        fetchJobs[name] = viewModelScope.launch {
            while (true) {
                _isLoading.value = true
                val state = dictStates[name] ?: DictState()
                val chunk = repository.fetchPacket(name, url, state.byteOffset, true)
                
                if (chunk != null) {
                    processChunk(name, chunk)
                    state.byteOffset += chunk.toByteArray(Charsets.UTF_8).size
                }
                
                _isLoading.value = false
                // Drip feed interval
                delay(60000) // 60 seconds as per v.0.6.0
            }
        }
    }

    private fun processChunk(dictName: String, textChunk: String) {
        val state = dictStates[dictName] ?: return
        val fullText = state.buffer + textChunk
        val lines = fullText.split("\n").toMutableList()
        
        // Handle trailing partial line
        if (fullText.endsWith("\n")) {
            state.buffer = ""
        } else if (lines.isNotEmpty()) {
            state.buffer = lines.removeAt(lines.size - 1)
        }

        val newFlashcards = mutableListOf<Flashcard>()
        for (line in lines) {
            if (line.isBlank()) continue
            
            val row = splitCsvLine(line)
            
            // If headers are not set yet, this first non-blank line must be the header
            if (state.headers == null) {
                state.headers = row.map { it.trim() }
                continue
            }

            Flashcard.fromCsvRow(row, state.headers, dictName)?.let { card ->
                val key = Pair(card.word, dictName)
                if (!existingWordsSet.contains(key)) {
                    existingWordsSet.add(key)
                    newFlashcards.add(card)
                }
            }
        }

        if (newFlashcards.isNotEmpty()) {
            _vocabulary.addAll(newFlashcards)
            if (_currentCard.value == null) nextCard(_userPreferences.value.weightedRandom)
        }
    }

    private fun splitCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var currentField = StringBuilder()
        var inQuotes = false
        
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '\"') {
                inQuotes = !inQuotes
            } else if (c == ',' && !inQuotes) {
                result.add(currentField.toString().trim())
                currentField = StringBuilder()
            } else {
                currentField.append(c)
            }
            i++
        }
        result.add(currentField.toString().trim())
        return result
    }

    fun nextCard(useWeighted: Boolean = _userPreferences.value.weightedRandom) {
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
        
        // Calculate Reaction Time
        if (cardLoadTime > 0) {
            val delta = (System.currentTimeMillis() - cardLoadTime) / 1000.0
            if (delta < Constants.REACTION_TIME_THRESHOLD_SEC) {
                reactionTimes.add(delta)
            }
        }

        // Adjust weight in master vocabulary
        val vocabCard = _vocabulary.find { it.word == card.word && it.sourceId == card.sourceId }
        vocabCard?.let {
            if (isKnown) {
                it.weight = maxOf(Constants.WEIGHT_MIN, it.weight * Constants.WEIGHT_DECREASE_FACTOR)
            } else {
                it.weight = minOf(Constants.WEIGHT_MAX, it.weight * Constants.WEIGHT_INCREASE_FACTOR)
            }
        }

        // Update stats
        _stats.value = _stats.value.copy(
            viewed = _stats.value.viewed + 1,
            known = _stats.value.known + (if (isKnown) 1 else 0),
            unknown = _stats.value.unknown + (if (isKnown) 0 else 1),
            mrt = if (reactionTimes.isNotEmpty()) reactionTimes.average() else 0.0
        )
    }

    fun toggleFlip() {
        _currentCard.value = _currentCard.value?.copy(isFlipped = !(_currentCard.value?.isFlipped ?: false))
    }

    fun takeScreenshot(bitmap: Bitmap, context: android.content.Context) {
        viewModelScope.launch {
            try {
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val filename = "screenshot_$timestamp.png"
                
                val resolver = context.contentResolver
                val contentValues = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_PICTURES + "/FlashCards")
                }

                val imageUri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                imageUri?.let { uri ->
                    resolver.openOutputStream(uri).use { outputStream ->
                        if (outputStream != null) {
                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                        }
                    }
                    android.widget.Toast.makeText(context, "Screenshot saved to Pictures/FlashCards", android.widget.Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                android.widget.Toast.makeText(context, "Failed to save screenshot", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }
}

class FlashcardViewModelFactory(
    private val repository: CloudRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FlashcardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FlashcardViewModel(repository, settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
