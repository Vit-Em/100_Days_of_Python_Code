package com.flashcards.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashcards.data.model.Flashcard
import com.flashcards.data.model.SessionStats
import com.flashcards.data.repository.SettingsRepository
import com.flashcards.data.repository.UserPreferences
import com.flashcards.util.Constants
import com.flashcards.util.DeckWindow
import com.flashcards.util.DictionaryLoader
import com.flashcards.util.LevelSystem
import com.flashcards.util.LocalizationManager
import com.flashcards.util.ProgressStore
import com.flashcards.util.WordRound
import com.flashcards.util.dayKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class FlashcardViewModel(
    private val dictionaryLoader: DictionaryLoader,
    private val settingsRepository: SettingsRepository,
    private val progress: ProgressStore,
    val localizationManager: LocalizationManager,
    val levelSystem: LevelSystem,
) : ViewModel() {

    /** One sliding window (max 3 parts = 1500 words) per active dictionary. */
    private val decks = HashMap<String, DeckWindow>()
    private val activating = mutableSetOf<String>()

    /** Cards that can be drawn; rebuilt only when a window or the active dictionaries change. */
    private var candidates: List<Flashcard> = emptyList()
    private val round = WordRound()

    /** Counts drawn cards, so the timer restarts even if the same card comes twice. */
    private val _cardSerial = MutableStateFlow(0)
    val cardSerial: StateFlow<Int> = _cardSerial.asStateFlow()

    private val _currentCard = MutableStateFlow<Flashcard?>(null)
    val currentCard: StateFlow<Flashcard?> = _currentCard.asStateFlow()

    private val _isFlipped = MutableStateFlow(false)
    val isFlipped: StateFlow<Boolean> = _isFlipped.asStateFlow()

    private val _stats = MutableStateFlow(SessionStats())
    val stats: StateFlow<SessionStats> = _stats.asStateFlow()

    private var runningLoads = 0
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** False until saved settings and progress are loaded; the splash screen stays up until then. */
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _userPreferences = MutableStateFlow(UserPreferences())
    val userPreferences: StateFlow<UserPreferences> = _userPreferences.asStateFlow()

    private val _activeSources = MutableStateFlow<Set<String>>(emptySet())
    val activeSources: StateFlow<Set<String>> = _activeSources.asStateFlow()

    private val reactionTimes = mutableListOf<Double>()
    private var cardLoadTime: Long = 0
    val sessionStartTime = System.currentTimeMillis()

    private var autoFlipJob: Job? = null
    private var saveJob: Job? = null
    private var unsaved = false

    /** One background writer: progress snapshots are written in the order they were taken. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val progressWriter = Dispatchers.IO.limitedParallelism(1)

    init {
        viewModelScope.launch {
            settingsRepository.userPreferencesFlow.collect { prefs ->
                val old = _userPreferences.value
                val first = !_isReady.value
                if (first) {
                    withContext(Dispatchers.IO) { // behind the splash screen
                        localizationManager.load()
                        levelSystem.load()
                        if (prefs.saveProgress) progress.readFile()
                    }
                }

                // Language first: UI reading strings recomposes on the prefs change below.
                localizationManager.loadLanguage(prefs.language)
                _userPreferences.value = prefs
                _activeSources.value = prefs.activeDictionaries

                // Only restart the timer when its own settings change (not on every counter update).
                if (first || old.autoFlip != prefs.autoFlip || old.flipRate != prefs.flipRate) {
                    manageAutoFlip(prefs.autoFlip, prefs.flipRate)
                }
                if (!first && prefs.saveProgress && !old.saveProgress) saveProgress()
                _isReady.value = true

                prefs.activeDictionaries.forEach(::activate)
            }
        }
    }

    fun toggleDictionary(name: String) {
        val current = _activeSources.value.toMutableSet()
        if (current.remove(name)) deactivate(name) else current.add(name)
        _activeSources.value = current
        activate(name)
        viewModelScope.launch { settingsRepository.updateActiveDictionaries(current) }
    }

    private fun activate(dict: String) {
        val dir = Constants.DICTIONARIES[dict] ?: return
        if (dict !in _activeSources.value || dict in decks || !activating.add(dict)) return
        withLoading {
            val deck = DeckWindow(dict, dictionaryLoader.partCount(dir), progress.part(dict))
            for (part in deck.missingParts()) deck.parts[part] = loadPart(dir, dict, part)
            recount(deck)
            activating.remove(dict)
            if (dict in _activeSources.value) { // may have been switched off meanwhile
                decks[dict] = deck
                rebuildCandidates()
                if (_currentCard.value == null) nextCard()
            }
        }
    }

    private fun deactivate(dict: String) {
        decks.remove(dict) // frees its 1500 words
        round.removeDictionary(dict)
        rebuildCandidates()
        if (_currentCard.value?.sourceId == dict) nextCard()
    }

    /** Loads one part and applies the saved learning weights from the progress index. */
    private suspend fun loadPart(dir: String, dict: String, part: Int): List<Flashcard> =
        dictionaryLoader.loadPart(dir, part, dict).onEach { card ->
            progress.word(dict, card.key)?.let { card.weight = it.weight }
        }

    private fun recount(deck: DeckWindow) = deck.recount { progress.word(deck.dict, it.key) != null }

    private fun withLoading(block: suspend () -> Unit) {
        runningLoads++
        _isLoading.value = true
        viewModelScope.launch {
            try {
                block()
            } finally {
                runningLoads--
                _isLoading.value = runningLoads > 0
            }
        }
    }

    private fun rebuildCandidates() {
        candidates = decks.values.flatMap { it.candidates() }
    }

    private fun manageAutoFlip(enabled: Boolean, rate: Int) {
        autoFlipJob?.cancel()
        if (enabled) {
            autoFlipJob = viewModelScope.launch {
                // Restarts with every new card or flip, so the time bar and the flip stay in step.
                combine(_cardSerial, _isFlipped, ::Pair).collectLatest { (_, flipped) ->
                    delay(rate * 1000L)
                    if (flipped) nextCard() else toggleFlip()
                }
            }
        }
    }

    // Settings Updates
    fun updateAutoFlip(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateAutoFlip(enabled) }
    fun updateFlipRate(rate: Int) {
        if (rate != _userPreferences.value.flipRate) viewModelScope.launch { settingsRepository.updateFlipRate(rate) }
    }
    fun updateWeightedRandom(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateWeightedRandom(enabled) }
    fun updateTheme(theme: String) = viewModelScope.launch { settingsRepository.updateTheme(theme) }
    fun updateChallengeTimer(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateChallengeTimer(enabled) }
    fun updateSaveProgress(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateSaveProgress(enabled) }
    fun updateLanguage(language: String) {
        localizationManager.loadLanguage(language)
        viewModelScope.launch { settingsRepository.updateLanguage(language) }
    }
    fun updateForeignFirst(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateForeignFirst(enabled) }

    fun nextCard() {
        val pool = candidates
        _isFlipped.value = false
        if (pool.isEmpty()) {
            _currentCard.value = null
            return
        }
        val repeat = round.nextRepeat(_currentCard.value)
        _currentCard.value = repeat ?: if (_userPreferences.value.weightedRandom) {
            var r = Random.nextDouble() * pool.sumOf { it.weight }
            pool.firstOrNull { r -= it.weight; r <= 0 } ?: pool.random()
        } else {
            pool.random()
        }
        cardLoadTime = System.currentTimeMillis()
        _cardSerial.value++
    }

    /** Time for the current card in training: about twice the mean reaction time. */
    fun challengeSeconds(): Double {
        val mrt = _stats.value.mrt
        return if (mrt > 0) (2 * mrt).coerceIn(Constants.TIMER_MIN_SEC, Constants.TIMER_MAX_SEC) else Constants.TIMER_DEFAULT_SEC
    }

    /** Swipe result: scores the shown card itself (no search), records progress, shows the next card. */
    fun answer(isKnown: Boolean) {
        val card = _currentCard.value ?: return

        if (cardLoadTime > 0) {
            val delta = (System.currentTimeMillis() - cardLoadTime) / 1000.0
            if (delta < Constants.REACTION_TIME_THRESHOLD_SEC) reactionTimes.add(delta)
        }

        val before = card.weight
        val factor = if (isKnown) Constants.WEIGHT_DECREASE_FACTOR else Constants.WEIGHT_INCREASE_FACTOR
        card.weight = (card.weight * factor).coerceIn(Constants.WEIGHT_MIN, Constants.WEIGHT_MAX)
        val firstAnswer = progress.record(card.sourceId, card.key, card.weight)
        val mastered = before > Constants.MASTERED_WEIGHT && card.weight <= Constants.MASTERED_WEIGHT
        progress.recordDay(dayKey(), card.sourceId, isKnown, mastered)

        val s = _stats.value
        _stats.value = s.copy(
            viewed = s.viewed + 1,
            known = s.known + if (isKnown) 1 else 0,
            unknown = s.unknown + if (isKnown) 0 else 1,
            mrt = if (reactionTimes.isNotEmpty()) reactionTimes.average() else 0.0,
        )
        if (isKnown) viewModelScope.launch { settingsRepository.incrementTotalKnownCount() }

        decks[card.sourceId]?.let { deck ->
            if (firstAnswer) deck.countFirstAnswer(card)
            if (deck.shouldAdvance()) advance(deck)
        }
        round.answer(card, isKnown)
        saveSoon()
        nextCard()
    }

    /** Next part becomes current (already preloaded); the following part loads in the background. */
    private fun advance(deck: DeckWindow) {
        deck.advance()
        recount(deck)
        progress.setPart(deck.dict, deck.current)
        rebuildCandidates()
        val dir = Constants.DICTIONARIES[deck.dict] ?: return
        withLoading {
            for (part in deck.missingParts()) deck.parts[part] = loadPart(dir, deck.dict, part)
            recount(deck) // in case the new current part was still loading
        }
    }

    /** Serializing the whole index on every swipe would slow down as it grows: at most every 2 s. */
    private fun saveSoon() {
        unsaved = true
        if (saveJob?.isActive == true) return
        saveJob = viewModelScope.launch {
            delay(2000)
            flushProgress()
        }
    }

    /** Also called when the app leaves the screen. */
    fun flushProgress() {
        if (unsaved) saveProgress()
    }

    private fun saveProgress() {
        if (!_userPreferences.value.saveProgress) return
        unsaved = false
        val snapshot = progress.serialize() // taken on the main thread, written in the background
        viewModelScope.launch(progressWriter) { progress.writeFile(snapshot) }
    }

    fun toggleFlip() {
        _isFlipped.value = !_isFlipped.value
    }

    // Progress chart: read-only access to the daily log (main thread, like all ProgressStore access).
    fun dayScore(date: String, dict: String): ProgressStore.DayScore? = progress.day(date, dict)

    fun firstLearningDay(): String? = progress.firstDay()
}
