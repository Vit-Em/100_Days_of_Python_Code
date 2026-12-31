package com.flashcards.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashcards.data.model.Flashcard
import com.flashcards.data.model.SessionStats
import com.flashcards.data.repository.SettingsRepository
import com.flashcards.data.repository.UserPreferences
import com.flashcards.games.AbbrGame
import com.flashcards.games.AbbrRun
import com.flashcards.games.AbbrState
import com.flashcards.games.MastersWordGame
import com.flashcards.games.MastersWordOutcome
import com.flashcards.games.MastersWordRecord
import com.flashcards.games.MastersWordRun
import com.flashcards.games.MastersWordState
import com.flashcards.games.GameLevelRules
import com.flashcards.games.ModeState
import com.flashcards.games.PartOfSpeechModule
import com.flashcards.util.AgeCheck
import com.flashcards.util.AgeCheckResult
import com.flashcards.util.AgeTexts
import com.flashcards.util.CardGestures
import com.flashcards.util.CardVisibility
import com.flashcards.util.Constants
import com.flashcards.util.DeckWindow
import com.flashcards.util.DictionaryLoader
import com.flashcards.games.GameCatalog
import com.flashcards.games.GameInfo
import com.flashcards.games.GameKind
import com.flashcards.games.GameSession
import com.flashcards.games.GameEnv
import com.flashcards.games.GameRegistry
import com.flashcards.games.GameRun
import com.flashcards.util.PosCategories
import com.flashcards.games.GameState
import com.flashcards.util.LevelSystem
import com.flashcards.util.ExtendedPick
import com.flashcards.util.ExtendedPickIndex
import com.flashcards.util.LocalizationManager
import com.flashcards.util.Metrics
import com.flashcards.util.ProgressSaver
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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

    /** Abbreviation decks ("GermanAbbr", ...): loaded whole while the switch is on; they are drawn like words, see CardVisibility.abbrShare. */
    private val abbrDecks = HashMap<String, List<Flashcard>>()
    private val abbrLoading = mutableSetOf<String>()
    private val acronymCards = HashMap<String, List<Flashcard>>() // per dictionary, loaded together with its abbreviation deck
    private var abbrCandidates: List<Flashcard> = emptyList()

    /** The extended pick layer (plan 18): white list words of the open step and acronyms from outside the window, drawn by lot. */
    private val extendedPickIndex = HashMap<String, Pair<Int, ExtendedPickIndex>>() // dictionary -> (step it was loaded for, ranks of its white list cards)
    private val extendedPickBuffer = ArrayDeque<Flashcard>() // cards drawn from the index and read from the database in advance
    private val extendedPickDrawnIds = HashSet<Long>() // (dictionary, rank) of the index cards drawn in this session
    private val extendedPickBufferSize = 12
    private var refillJob: Job? = null
    private var acronymWeight = 0.0 // sum of ExtendedPick.weight of the acronym list: the two layers are mixed in the proportion of their weights
    /** What the user declared about the age (in memory only; the declaration itself is kept by AgeCheck): the switch "Strong language" works only for ADULT. */
    private val _age = MutableStateFlow<AgeCheckResult?>(null)
    val ageState: StateFlow<AgeCheckResult?> = _age.asStateFlow()
    private val _ageBusy = MutableStateFlow(false)
    val ageBusy: StateFlow<Boolean> = _ageBusy.asStateFlow()
    private val _ageTries = MutableStateFlow(0)
    val ageTries: StateFlow<Int> = _ageTries.asStateFlow()
    private fun profanityOn(p: UserPreferences = rawPrefs): Boolean = p.profanity && _age.value == AgeCheckResult.ADULT
    private var backgroundLoadsOpen = false // the abbreviation decks and the extended pick load only after the first card is on the screen (startup)
    private val extendedPickLoading = mutableSetOf<String>()
    private var extendedPick: List<Flashcard> = emptyList()
    private val extendedPickShown = HashSet<Flashcard>() // identity: Flashcard has no equals
    private var extendedPickDrawn: Flashcard? = null // the extended pick card on the screen (debug log)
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

    /** The saved settings with the points of EVERY dictionary; [userPreferences] shows the focus dictionary's points. */
    private var rawPrefs = UserPreferences()
    private var lastToggled: String? = null
    private val baseDicts = Constants.DICTIONARIES.keys.filterNot(Constants::isAbbr)
    private val _userPreferences = MutableStateFlow(UserPreferences())
    val userPreferences: StateFlow<UserPreferences> = _userPreferences.asStateFlow()

    /**
     * The dictionary whose level the badge, the check and the switch show. One active dictionary: that of the card on the screen.
     * Several: the one of the HIGHEST level (decision of the author, 20.12.2026), so the badge does not jump with every card; the dictionary of
     * the card on the screen comes first only while its own check is ready (else that check could never be offered). Points are still
     * counted and saved per dictionary.
     */
    fun focus(): String {
        val shown = _currentCard.value?.let { Constants.baseDict(it.sourceId) }
        val active = baseDicts.filter { it in _activeSources.value }
        if (active.size > 1) {
            if (shown != null && shown in active && LevelSystem.examReady(rawPrefs.pointsOf(shown), rawPrefs.unlockedOf(shown))) return shown
            return active.maxWithOrNull(compareBy<String>({ rawPrefs.levelOf(it) }, { it == shown }))!!
        }
        return shown ?: lastToggled?.takeIf { it in _activeSources.value } ?: _activeSources.value.firstOrNull() ?: "German"
    }

    private fun applyFocus() {
        val p = rawPrefs.forDict(focus())
        if (p != _userPreferences.value) _userPreferences.value = p
        refreshStats()
    }

    /** The footer counters follow the focus dictionary, like the badge (decision of the author: per active dictionary). */
    private fun refreshStats() {
        val st = statsByDict[focus()] ?: SessionStats()
        if (st != _stats.value) _stats.value = st
    }

    private val _activeSources = MutableStateFlow<Set<String>>(emptySet())
    val activeSources: StateFlow<Set<String>> = _activeSources.asStateFlow()

    private val reactionTimes = mutableMapOf<String, MutableList<Double>>() // per base dictionary
    private val statsByDict = mutableMapOf<String, SessionStats>()
    private var cardLoadTime: Long = 0
    val sessionStartTime = System.currentTimeMillis()
    private var sessionLogged = sessionStartTime // session time is in the daily log up to here
    /** False while the app is off screen (screen dark, other app): the card timers stand still. */
    private val onScreen = MutableStateFlow(false)

    private var autoFlipJob: Job? = null

    /** The running game (null = normal learning). A game never touches weights, points or the daily log. */
    private val _game = MutableStateFlow<GameState?>(null)
    val gameState: StateFlow<GameState?> = _game.asStateFlow()
    private var gameSession: GameRun? = null
    private var gameDict: String? = null
    private var gameIsExam = false

    /** Name of the level a passed check opens, for the result screen ("Continue as ..."). */
    private val _unlocked = MutableStateFlow<String?>(null)
    val unlockedTitle: StateFlow<String?> = _unlocked.asStateFlow()

    /** Writes the progress safely (see ProgressSaver): marks changes, writes in the background, keeps them on failure. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val saver = ProgressSaver(
        scope = viewModelScope,
        io = Dispatchers.IO.limitedParallelism(1),
        snapshot = { Metrics.time("save_snapshot_ms") { progress.freeze() } }, // a cheap copy on the main thread...
        write = { frozen -> // ...the text and the file in the background
            val text = Metrics.time("save_serialize_ms") { frozen.serialize() }
            Metrics.time("save_write_ms", "${text.length} chars") { progress.writeFile(text) }
        },
        enabled = { _userPreferences.value.saveProgress },
        onResult = { ok, error ->
            if (!ok) {
                Log.w("ProgressSaver", "Saving the progress failed, will retry", error)
                Metrics.log("flush_error", 1, error?.javaClass?.simpleName.orEmpty())
            }
        },
    )

    init {
        viewModelScope.launch { posCategories = dictionaryLoader.posCategories() }
        viewModelScope.launch {
            settingsRepository.userPreferencesFlow.collect { prefs ->
                val old = _userPreferences.value
                val oldRaw = rawPrefs
                val first = !_isReady.value
                if (first) {
                    val migrated = withContext(Dispatchers.IO) { // behind the splash screen
                        Metrics.log("ready_phase_ms", Metrics.sinceStart(), "settings arrived (process start to here)")
                        Metrics.time("ready_phase_ms", "localization") { localizationManager.load() }
                        Metrics.time("ready_phase_ms", "levels") { levelSystem.load() }
                        Metrics.time("ready_phase_ms", "progress_read") { if (prefs.saveProgress) progress.readFile() }
                        // A new dictionary file: weights follow corrected translations, the part follows its first word.
                        Metrics.time("ready_phase_ms", "migrate") { dictionaryLoader.migrateProgress(progress) }
                    }
                    if (migrated) saveSoon()
                }

                // Language first: UI reading strings recomposes on the prefs change below.
                localizationManager.loadLanguage(prefs.language)
                rawPrefs = prefs
                _activeSources.value = prefs.activeDictionaries
                _userPreferences.value = prefs.forDict(focus())

                // Only restart the timer when its own settings change (not on every counter update).
                if (first || old.autoFlip != prefs.autoFlip || old.flipRate != prefs.flipRate) {
                    manageAutoFlip(prefs.autoFlip, prefs.flipRate)
                }
                if (!first && prefs.saveProgress && !old.saveProgress) {
                    saver.markDirty() // saving was off: write everything collected meanwhile
                    saver.flush()
                }
                // The first part is read on the IO thread while the first screen is composed: activate before the splash goes away.
                prefs.activeDictionaries.forEach(::activate)
                _isReady.value = true
                if (first) Metrics.log("ready_ms", Metrics.sinceStart(), "splash can go")

                // The switch or the open step changed: acronym cards and the abbreviation decks come or go.
                if (first || visSig(oldRaw) != visSig(prefs)) {
                    syncAbbr()
                    syncExtendedPick()
                    rebuildCandidates()
                }
            }
        }
    }

    fun toggleDictionary(name: String) {
        // During a game or a check the dictionary stays: the badge, the result and "again" belong to the dictionary of the run.
        if (gameSession != null || mastersWordRun != null || abbrRun != null) { Metrics.log("toggle_blocked", 1, name); return }
        val current = _activeSources.value.toMutableSet()
        if (current.remove(name)) deactivate(name) else { current.add(name); lastToggled = name }
        _activeSources.value = current
        applyFocus()
        activate(name)
        viewModelScope.launch { settingsRepository.updateActiveDictionaries(current) }
    }

    private fun activate(dict: String) {
        val dir = Constants.DICTIONARIES[dict] ?: return
        if (dict !in _activeSources.value || dict in decks || !activating.add(dict)) return
        withLoading {
            // One trip to the IO thread for the part count and the current part: no waiting for the main thread in between (startup).
            val (count, first) = dictionaryLoader.firstPart(dir, progress.part(dict), dict)
            val deck = DeckWindow(dict, count, progress.part(dict))
            first.forEach { card -> progress.word(dict, card.key)?.let { card.weight = it.weight } }
            deck.parts[deck.current] = first // the current part first: the first card does not wait for the neighbours
            recount(deck)
            activating.remove(dict)
            if (dict in _activeSources.value) { // may have been switched off meanwhile
                decks[dict] = deck
                rebuildCandidates()
                if (_currentCard.value == null) nextCard()
                for (part in deck.missingParts()) deck.parts[part] = loadPart(dir, dict, part) // the neighbours after the first card
                if (decks[dict] === deck) {
                    recount(deck)
                    rebuildCandidates()
                    backgroundLoadsOpen = true // only now the decks and the extended pick may use the database
                    syncAbbr()
                    syncExtendedPick()
                }
            }
        }
    }

    private fun deactivate(dict: String) {
        decks.remove(dict) // frees its 1500 words
        abbrDecks.remove(dict + "Abbr")
        acronymCards.remove(dict)
        extendedPickIndex.remove(dict)
        extendedPickBuffer.removeAll { Constants.baseDict(it.sourceId) == dict }
        round.removeDictionary(dict)
        round.removeDictionary(dict + "Abbr")
        rebuildCandidates()
        if (_currentCard.value?.sourceId == dict) nextCard()
    }

    /** Loads one part and applies the saved learning weights from the progress index. */
    private suspend fun loadPart(dir: String, dict: String, part: Int): List<Flashcard> =
        dictionaryLoader.loadPart(dir, part, dict, background = true).onEach { card -> // every call from here is after the first card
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

    /** The switch (works from level 1) and the open CEFR step of [dict] in [p]: what decides which of its cards may be shown. */
    private fun visibility(p: UserPreferences, dict: String): Pair<Boolean, Int> {
        val shown = p.levelOf(dict)
        return Pair(p.abbreviations, LevelSystem.openStep(shown))
    }

    private fun visSig(p: UserPreferences) = baseDicts.map { visibility(p, it) } + listOf(profanityOn(p))

    private fun stepOf(card: Flashcard) = visibility(rawPrefs, Constants.baseDict(card.sourceId)).second

    private fun isVisible(card: Flashcard): Boolean {
        val (on, step) = visibility(rawPrefs, Constants.baseDict(card.sourceId))
        return CardVisibility.visible(card, on, step, profanityOn())
    }

    /** The shown level of [dict] (every dictionary has its own). */
    fun levelOf(dict: String): Int = rawPrefs.levelOf(dict)

    private fun rebuildCandidates() {
        candidates = decks.values.flatMap { it.candidates() }.filter(::isVisible)
        abbrCandidates = abbrDecks.values.flatten().filter(::isVisible)
        rebuildExtendedPick()
        val (on, step) = visibility(rawPrefs, focus())
        Metrics.log("abbr_switch", if (on) 1 else 0, "step=$step words=${candidates.size} acronym_cards=${candidates.count { it.acronym > 0 }} abbr_cards=${abbrCandidates.size}")
    }

    private var extendedPickJob: Job? = null

    /** The extended pick list is filtered in the background (up to ~17 000 cards): the main thread only takes a snapshot and later swaps the list in. */
    private fun rebuildExtendedPick() {
        val active = baseDicts.filter { it in _activeSources.value }
        val windows = active.associateWith { decks[it]?.current } // the window parts are drawn anyway, not by lot
        val acronyms = active.associateWith { acronymCards[it].orEmpty() }
        extendedPickJob?.cancel()
        extendedPickJob = viewModelScope.launch(Dispatchers.Default) {
            val list = Metrics.time("rebuild_ms", "extended") {
                active.flatMap { d ->
                    val current = windows[d]
                    acronyms.getValue(d).filter { c ->
                        val part = c.index / Constants.PART_SIZE
                        (current == null || (part != current && part != current - 1)) && isVisible(c)
                    }
                }.distinctBy { (it.sourceId.hashCode().toLong() shl 32) or it.index.toLong() } // one card of a dictionary once, no strings built
            }
            val weight = list.sumOf { ExtendedPick.weight(it) }
            withContext(Dispatchers.Main) {
                extendedPick = list
                acronymWeight = weight
            }
            Metrics.log("extended_pick_size", list.size, "acronym cards (the white list cards come from the index)")
        }
    }

    /** Reads the light index (ranks and levels) of the white list of every active dictionary for the extended pick; again when the step grows. */
    private fun syncExtendedPick() {
        if (!backgroundLoadsOpen) return
        for (dict in baseDicts) {
            if (dict !in _activeSources.value) { extendedPickIndex.remove(dict); continue }
            val step = visibility(rawPrefs, dict).second
            if (extendedPickIndex[dict]?.first == step || !extendedPickLoading.add(dict)) continue
            viewModelScope.launch {
                val t0 = System.nanoTime()
                val index = dictionaryLoader.whiteListIndex(Constants.DICTIONARIES.getValue(dict), step)
                extendedPickLoading.remove(dict)
                if (dict in _activeSources.value) {
                    extendedPickIndex[dict] = step to index
                    Metrics.log("extended_pick_loaded_ms", (System.nanoTime() - t0) / 1_000_000.0, "$dict step=$step cards=${index.size}")
                    refillExtendedPick()
                    syncExtendedPick() // the step may have changed while the index was loading
                }
            }
        }
    }

    /** Keeps a few extended pick cards read from the database in advance: the draw on a swipe never waits for the database. */
    private fun refillExtendedPick() {
        if (refillJob?.isActive == true) return
        refillJob = viewModelScope.launch {
            var tries = 0
            while (extendedPickBuffer.size < extendedPickBufferSize && tries++ < extendedPickBufferSize * 6) {
                val (dict, position) = drawIndexed() ?: break
                val index = extendedPickIndex[dict]?.second ?: continue
                val card = dictionaryLoader.loadCardAt(Constants.DICTIONARIES.getValue(dict), dict, index.ranks[position], index.levels[position].toInt()) ?: continue
                if (dict !in _activeSources.value) continue // switched off meanwhile
                progress.word(dict, card.key)?.let { card.weight = it.weight }
                if (card.weight <= Constants.MASTERED_WEIGHT || !isVisible(card)) continue
                extendedPickBuffer.addLast(card)
            }
        }
    }

    /** One (dictionary, position in its index) by lot: a dictionary by the weight of its index, never a card of the window or one drawn before. */
    private fun drawIndexed(): Pair<String, Int>? {
        val active = extendedPickIndex.filter { it.key in _activeSources.value }
        val total = active.values.sumOf { it.second.total }
        if (total <= 0.0) return null
        if (extendedPickDrawnIds.size >= active.values.sumOf { it.second.size }) extendedPickDrawnIds.clear() // everything was drawn: start over
        repeat(12) {
            var r = Random.nextDouble() * total
            val entry = active.entries.firstOrNull { e -> r -= e.value.second.total; r <= 0.0 } ?: active.entries.last()
            val index = entry.value.second
            val position = index.draw(Random)
            if (position < 0) return@repeat
            val rank = index.ranks[position]
            val part = rank / Constants.PART_SIZE
            val window = decks[entry.key]
            if (window != null && (part == window.current || part == window.current - 1)) return@repeat
            val id = (entry.key.hashCode().toLong() shl 32) or rank.toLong()
            if (!extendedPickDrawnIds.add(id)) return@repeat
            return entry.key to position
        }
        return null
    }

    /** The extended pick card for the next swipe: from the ready buffer (white list) or from the acronym list, in the proportion of their weights. */
    private fun pickExtendedPick(): Flashcard? {
        val white = if (extendedPickBuffer.isNotEmpty()) extendedPickIndex.filter { it.key in _activeSources.value }.values.sumOf { it.second.total } else 0.0
        val acronyms = if (extendedPick.isNotEmpty()) acronymWeight else 0.0
        if (white + acronyms <= 0.0) return null
        if (Random.nextDouble() * (white + acronyms) < white) {
            while (extendedPickBuffer.isNotEmpty()) { // a card that became invisible while it waited (the switch went off) is dropped
                val card = extendedPickBuffer.removeFirst()
                if (isVisible(card)) return card.also { refillExtendedPick() }
            }
            refillExtendedPick()
            return null
        }
        return ExtendedPick.pick(extendedPick, extendedPickShown)
    }

    /** Loads the abbreviation decks of the active dictionaries when the switch is on, drops them when it is off. */
    private fun syncAbbr() {
        if (!backgroundLoadsOpen) return // startup: first the first card
        for (dict in baseDicts) {
            val id = dict + "Abbr"
            val on = visibility(rawPrefs, dict).first
            if (on && dict in _activeSources.value) {
                if (id !in abbrDecks && abbrLoading.add(id)) withLoading {
                    val dir = Constants.DICTIONARIES.getValue(id)
                    val cards = (0 until dictionaryLoader.partCount(dir)).flatMap { loadPart(dir, id, it) }
                    val acronyms = dictionaryLoader.loadAcronyms(Constants.DICTIONARIES.getValue(dict), dict).onEach { card ->
                        progress.word(dict, card.key)?.let { card.weight = it.weight }
                    }
                    abbrLoading.remove(id)
                    if (visibility(rawPrefs, dict).first && dict in _activeSources.value) {
                        abbrDecks[id] = cards
                        acronymCards[dict] = acronyms
                        Metrics.log("abbr_loaded", cards.size, id)
                        rebuildCandidates()
                        if (_currentCard.value == null) nextCard()
                    }
                }
            } else if (abbrDecks.remove(id) != null) {
                acronymCards.remove(dict)
                round.removeDictionary(id)
                rebuildCandidates()
            }
        }
    }

    private fun manageAutoFlip(enabled: Boolean, rate: Int) {
        autoFlipJob?.cancel()
        if (enabled) {
            autoFlipJob = viewModelScope.launch {
                // Restarts with every new card or flip, so the time bar and the flip stay in step.
                combine(_cardSerial, _isFlipped, onScreen, _game) { serial, flipped, visible, game ->
                    Triple(serial, flipped, visible && game == null) // no auto flip behind a running game
                }.collectLatest { (_, flipped, visible) ->
                    if (!visible) return@collectLatest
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
    fun updateVoice(dict: String, voice: String) = viewModelScope.launch { settingsRepository.updateVoice(dict, voice) }
    fun updateHaptics(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateHaptics(enabled) }
    fun updateAbbreviations(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateAbbreviations(enabled) }
    fun updateProfanity(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateProfanity(enabled) }

    /** The saved choice is on, but the age has not been checked in this session yet (a declared 18+ answers at once). */
    fun wantsAgeCheck(): Boolean = rawPrefs.profanity && _age.value == null

    /** Words and cards of the installed dictionaries, for the Help text. */
    suspend fun dictionaryCounts() = dictionaryLoader.counts()

    /** Hash and signature of the installed dictionaries.db (About window, on request). */
    suspend fun verifyDictionary() = dictionaryLoader.verify()

    /** Asks the user to declare 18+ (a dialog; asked once, the answer stays on the phone); only the category is logged. */
    fun checkAge(activity: android.app.Activity, source: String = "button") {
        if (_ageBusy.value) return
        _ageBusy.value = true
        _ageTries.value += 1
        val started = System.currentTimeMillis()
        val texts = AgeTexts(
            localizationManager.getString("profanity"), localizationManager.getString("age_confirm_text"),
            localizationManager.getString("age_confirm_yes"), localizationManager.getString("age_confirm_no"),
        )
        AgeCheck.check(activity, texts) { result, reason ->
            viewModelScope.launch {
                kotlinx.coroutines.delay((600 - (System.currentTimeMillis() - started)).coerceAtLeast(0)) // the answer may come at once: keep the waiting line visible for a moment, so a tap is seen
                _ageBusy.value = false
                _age.value = result
                Metrics.log("age_check", 1, "${result.name} $reason try=${_ageTries.value} source=$source")
                rebuildCandidates()
            }
        }
    }

    /** Debug builds only: pretend that the user gave this answer (a stored declaration is not cleared). */
    fun debugSetAge(result: AgeCheckResult?) {
        _age.value = result
        Metrics.log("age_check", 1, "DEBUG ${result?.name ?: "reset"}")
        rebuildCandidates()
    }
    fun updateSaveProgress(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateSaveProgress(enabled) }
    fun updateLanguage(language: String) {
        localizationManager.loadLanguage(language)
        viewModelScope.launch { settingsRepository.updateLanguage(language) }
    }
    fun updateForeignFirst(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateForeignFirst(enabled) }

    fun nextCard() {
        val words = candidates
        val abbr = abbrCandidates
        _isFlipped.value = false
        if (words.isEmpty() && abbr.isEmpty()) {
            _currentCard.value = null
            return
        }
        // A card of a deck is drawn about as often as a word of the window; the decks together take at most ABBR_MAX_SHARE.
        val deckShare = CardVisibility.abbrShare(abbr.size, words.size)
        val pool = if (abbr.isNotEmpty() && (words.isEmpty() || Random.nextDouble() < deckShare)) abbr else words
        // Not from a deck: with the chance ExtendedPick.share a card from outside the window (decks and extended pick together at most OUTSIDE_MAX_SHARE).
        // A repeat of the word round comes first; only without it a extended pick card is picked (a card picked and then overridden would be marked as shown for nothing).
        val repeat = round.nextRepeat(_currentCard.value)
        val byLot = if (repeat == null && pool === words && (extendedPick.isNotEmpty() || extendedPickBuffer.isNotEmpty()) && Random.nextDouble() < ExtendedPick.share(deckShare, true)) Metrics.time("extended_pick_ms") { pickExtendedPick() } else null
        extendedPickDrawn = if (repeat == null) byLot else null
        _currentCard.value = repeat ?: byLot ?: if (_userPreferences.value.weightedRandom) {
            var r = Random.nextDouble() * pool.sumOf { CardVisibility.drawWeight(it, stepOf(it)) }
            pool.firstOrNull { r -= CardVisibility.drawWeight(it, stepOf(it)); r <= 0 } ?: pool.random()
        } else {
            pool.random()
        }
        applyFocus() // the badge follows the dictionary of the new card
        if (_currentCard.value != null) Metrics.firstCard()
        _currentCard.value?.let { c -> // debug log only: which card came up, from where, and how deep the window is (measurement of the draw, plan 18)
            val dict = Constants.baseDict(c.sourceId)
            val shownLevel = rawPrefs.levelOf(dict)
            val deck = decks[c.sourceId]
            Metrics.log("card_shown", c.index, "${c.sourceId} layer=${if (Constants.isAbbr(c.sourceId)) "deck" else if (c === extendedPickDrawn) "extended" else "window"} part=${c.index / Constants.PART_SIZE} acr=${c.acronym} wl=${c.level} " +
                "level=$shownLevel step=${LevelSystem.openStep(shownLevel)} points=${rawPrefs.pointsOf(dict)} winPart=${deck?.current ?: -1} winAnswered=${deck?.answered ?: -1} w=${"%.2f".format(Locale.US, c.weight)}")
            if (Constants.isAbbr(c.sourceId)) Metrics.log("abbr_card", 1, "${c.sourceId} ${c.word}")
            else if (c.acronym > 0) Metrics.log("acronym_card", c.acronym, "${c.sourceId} ${c.word}")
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
        if (!CardGestures.swipeAnswers(_isFlipped.value)) return // the translation was seen: no points (also guards a late gesture)
        val card = _currentCard.value ?: return
        val answerStart = System.nanoTime()
        // A level whose exam is not passed = practice: weights still learn, but no points, daily log or session counters.
        val dict = Constants.baseDict(card.sourceId)
        val training = LevelSystem.examReady(rawPrefs.pointsOf(dict), rawPrefs.unlockedOf(dict))

        val reactionMs = (System.currentTimeMillis() - cardLoadTime)
            .takeIf { cardLoadTime > 0 && it < Constants.REACTION_TIME_THRESHOLD_SEC * 1000L }
        val times = reactionTimes.getOrPut(dict) { mutableListOf() }
        reactionMs?.let { times.add(it / 1000.0) }

        val before = card.weight
        val factor = if (isKnown) Constants.WEIGHT_DECREASE_FACTOR else Constants.WEIGHT_INCREASE_FACTOR
        card.weight = (card.weight * factor).coerceIn(Constants.WEIGHT_MIN, Constants.WEIGHT_MAX)
        val firstAnswer = progress.record(card.sourceId, card.key, card.weight)
        val mastered = before > Constants.MASTERED_WEIGHT && card.weight <= Constants.MASTERED_WEIGHT
        if (!training) progress.recordDay(dayKey(), Constants.baseDict(card.sourceId), isKnown, mastered, reactionMs)

        // Footer counters count practice answers too (they only give no points and no daily log entry); kept per dictionary.
        val s = statsByDict[dict] ?: SessionStats()
        statsByDict[dict] = s.copy(
            viewed = s.viewed + 1,
            known = s.known + if (isKnown) 1 else 0,
            unknown = s.unknown + if (isKnown) 0 else 1,
            mrt = if (times.isNotEmpty()) times.average() else 0.0,
        )
        if (isKnown && !training) viewModelScope.launch { settingsRepository.incrementTotalKnownCount(dict) }

        decks[card.sourceId]?.let { deck ->
            if (firstAnswer) deck.countFirstAnswer(card)
            if (deck.shouldAdvance()) advance(deck)
        }
        round.answer(card, isKnown)
        // A21: a card answered "known" from outside the window (random pick) may be asked by the free games of this session
        if (isKnown && !training && !Constants.isAbbr(card.sourceId) &&
            decks[dict]?.parts?.values?.none { p -> p.any { it === card } } == true
        ) knownBeyond.getOrPut(dict) { LinkedHashMap() }[card.key] = card
        saveSoon()
        Metrics.log("card_answer", if (isKnown) 1 else 0, "${card.sourceId} rank=${card.index} first=$firstAnswer practice=$training")
        nextCard()
        Metrics.log("answer_ms", (System.nanoTime() - answerStart) / 1000 / 1000.0)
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

    /** The progress changed: the saver writes it within 2 s (not on every swipe: the whole index is serialized). */
    private fun saveSoon() = saver.markDirty()

    /** Writes now if something changed (nothing happens otherwise). Call on every screen change and when leaving the app. */
    fun flushProgress(reason: String) {
        Metrics.log("flush_request", 1, reason) // measurement log: shows which screen change asked for the write
        saver.flush()
    }

    /** Back on screen: the card gets its full time again, and the dark period is no reaction time. */
    fun onScreen() {
        onScreen.value = true
        if (cardLoadTime > 0) {
            cardLoadTime = System.currentTimeMillis()
            _cardSerial.value++ // restarts the time bar
        }
    }

    fun offScreen() {
        onScreen.value = false
        if (mastersWordRun != null) endGame() // a game with a clock stops when the app leaves the screen; the abbreviation game has no clock and waits for the player
        logSessionTime()
        logDeckState()
        flushProgress("onStop")
    }

    /** One line per dictionary when the app leaves the screen: the current part answered, mastered, hard, unseen (a demo dictionary is used up when unseen = 0). */
    private fun logDeckState() {
        for ((dict, deck) in decks) {
            val part = deck.parts[deck.current].orEmpty()
            Metrics.log("deck_state", part.size, "$dict part=${deck.current}/${deck.partCount} answered=${deck.answered} " +
                "mastered=${part.count { it.weight <= Constants.MASTERED_WEIGHT }} hard=${part.count { it.weight > MastersWordGame.HARD_WEIGHT }} " +
                "unseen=${part.count { it.weight == 1.0 }} level=${rawPrefs.levelOf(dict)} points=${rawPrefs.pointsOf(dict)}")
        }
    }

    /** The session as in the footer: everything since the app start, pauses and background included. */
    fun logSessionTime() {
        if (!_isReady.value) return // the saved log isn't read yet; saving now would overwrite it
        val now = System.currentTimeMillis()
        progress.addSessionTime(sessionLogged, now)
        sessionLogged = now
        saveSoon()
    }

    private val knownBeyond = HashMap<String, LinkedHashMap<String, Flashcard>>() // dictionary -> card key; this session only (A21)

    /**
     * Starts a free game on the loaded cards of [dict]: questions from its current part plus the cards answered "known" that came from
     * beyond the window (A21), traps from its window. The game must be open at the shown level (GameCatalog). "Guess the part of speech"
     * asks only cards with an unambiguous category (see PosCategories); fewer than 10 askable cards = no game.
     */
    fun startGame(dict: String = gameDict.orEmpty(), kind: GameKind = gameKind) {
        if (!GameCatalog.isOpen(kind, rawPrefs.levelOf(dict))) { Metrics.log("game_skip", 0, "$dict $kind locked level=${rawPrefs.levelOf(dict)}"); return }
        val deck = decks[dict] ?: return
        val beyond = knownBeyond[dict]?.values.orEmpty()
        val cards = askable(kind, (deck.parts[deck.current].orEmpty() + beyond).filter(::isVisible))
        Metrics.log("game_pool", beyond.size, "$dict $kind askable=${cards.size} beyond_known=${beyond.size}") // A21: how many known cards from beyond the window joined
        if (cards.size < 10) { Metrics.log("game_skip", cards.size, "$dict $kind too few askable cards"); return } // too few askable cards for a game
        begin(dict, kind, cards, deck.parts.values.flatten().filter(::isVisible), GameSession.LENGTH, passScore = null, exam = false)
    }

    // --- Master's Word ( own run and own state: three variants, no lives, no hints; the swipe games above know nothing about it) ---
    private var mastersWordRun: MastersWordRun? = null
    private var mastersWordDict = ""
    private var mastersWordLevel = 1
    private var mastersWordPos = false
    private val _duel = MutableStateFlow<MastersWordState?>(null)
    val mastersWordState: StateFlow<MastersWordState?> = _duel.asStateFlow()
    fun mastersWordLevel(): Int = mastersWordLevel
    fun mastersWordRecords(): List<MastersWordRecord> = mastersWordRun?.records.orEmpty()

    /** How many hard words (weight above the threshold) the visible cards of [dict] have; the Master's Word needs [MastersWordGame.POOL]. */
    fun mastersWordHardCount(dict: String, pos: Boolean = false): Int =
        decks[dict]?.parts?.values?.flatten()?.filter(::isVisible)?.let { MastersWordGame.hardest(mastersWordPool(it, pos)).size } ?: 0

    /** The part-of-speech task asks only cards with a clear category. */
    private fun mastersWordPool(cards: List<Flashcard>, pos: Boolean) = if (pos) cards.filter { posCategories.of(it) != null } else cards

    /** Starts a Master's Word of [level] (1 or 2) on [dict]: the level must be open for the level of the dictionary and the hard words enough. */
    fun startMastersWord(dict: String, level: Int, pos: Boolean = false, examLevel: Int = 0): Boolean {
        val deck = decks[dict] ?: return false
        val shown = rawPrefs.levelOf(dict)
        val state = if (level == 1) GameLevelRules.MASTERS_WORD.first(shown) else GameLevelRules.MASTERS_WORD.second(shown)
        if (state != ModeState.ACTIVE) return false
        val window = deck.parts.values.flatten().filter(::isVisible)
        val hardest = MastersWordGame.hardest(mastersWordPool(window, pos))
        if (hardest.size < MastersWordGame.POOL) return false
        mastersWordDict = dict
        mastersWordLevel = level
        mastersWordPos = pos
        gameDict = dict
        markRun(examLevel, GameCatalog.MASTERS_WORD)
        val lang = PartOfSpeechModule.language(dict)
        val make: ((Flashcard) -> MastersWordGame.Question)? =
            if (pos) { c -> MastersWordGame.posQuestion(c, posCategories, { localizationManager.getString("pos_$it", lang) }) } else null
        mastersWordRun = MastersWordRun(hardest, window, level, rawPrefs.mastersWordTimeMs, make = make, posMode = pos).also { _duel.value = it.state() }
        Metrics.log("masters_word_start", level, "$dict task=${if (pos) "pos" else "words"} time=${rawPrefs.mastersWordTimeMs} ms pool=${hardest.size}")
        return true
    }

    /** A run with an own state (Master Word, What is it about?): a knowledge check when [examLevel] is above 0, else a free game. */
    private fun markRun(examLevel: Int, game: GameInfo) {
        gameIsExam = examLevel > 0
        if (gameIsExam) examLevelNow = examLevel
        examPassNeed = if (gameIsExam) game.examPass else null
        _unlocked.value = null
    }

    private var examPassNeed: Int? = null

    /** The pass mark of the running check of a game with an own run (null = a free game or a swipe game: its state knows). */
    fun examNeed(): Int? = if (gameIsExam && (mastersWordRun != null || abbrRun != null)) examPassNeed else null

    /** A check with an own run is over: a passed one opens the level. */
    private fun finishOwnExam(correct: Int, total: Int) {
        val need = examPassNeed ?: return
        val passed = correct >= need
        Metrics.log("exam_end", correct, "of $total $gameDict passed=$passed")
        if (passed) {
            _unlocked.value = levelSystem.getLevelTitle(examLevelNow, _userPreferences.value.language)
            viewModelScope.launch { settingsRepository.setUnlockedLevel(gameDict.orEmpty(), examLevelNow) }
        }
    }

    private fun mastersWordRefresh() {
        val run = mastersWordRun ?: return
        val s = run.state()
        val was = _duel.value
        _duel.value = s
        if (s.finished && was?.finished != true) {
            Metrics.log("masters_word_end", s.correct, "of ${s.total} $mastersWordDict level=$mastersWordLevel timeouts=${run.records.count { it.outcome == MastersWordOutcome.TIMEOUT }}")
            if (gameIsExam) finishOwnExam(s.correct, s.total)
        }
    }

    /** A tap on a variant is the answer. */
    fun mastersWordSelect(choice: Int) { mastersWordRun?.select(choice); mastersWordRun?.confirm(); mastersWordRefresh() }

    /** +1 s during the round; the new time is also the player's time setting. */
    fun mastersWordMoreTime() {
        val run = mastersWordRun ?: return
        run.addTime(1000L)
        mastersWordRefresh()
        setMastersWordTime(run.currentMs)
    }
    fun mastersWordTimeOut() { mastersWordRun?.timeOut(); mastersWordRefresh() }

    /** The answer to "is the time enough?": [more] adds a second to the time setting and to the rest of the round. */
    fun mastersWordAskAnswered(more: Boolean) {
        val run = mastersWordRun ?: return
        run.timeAnswered()
        if (more) {
            run.addTime(1000L)
            setMastersWordTime(run.currentMs)
        }
        mastersWordRefresh()
    }

    /** The time of a card of the Master's Word in ms; it is always kept valid (0.5 s ... 10 s, never zero). */
    fun setMastersWordTime(ms: Long) { viewModelScope.launch { settingsRepository.updateMastersWordTime(ms) } }

    // --- "What is it about?" (own run: two text fields, hints, no clock; class 1 = abbreviation decks, class 2 = acronyms) ---
    private var abbrRun: AbbrRun? = null
    private var abbrDict = ""
    private var abbrClass = 1
    private val _abbr = MutableStateFlow<AbbrState?>(null)
    val abbrState: StateFlow<AbbrState?> = _abbr.asStateFlow()
    fun abbrClass(): Int = abbrClass
    fun abbrDict(): String = gameDict.orEmpty() // the dictionary of the running game: its language is the language of the abbreviations

    /** The cards the game may ask: the visible ones (so the switch "Acronyms / abbreviations" must be on) of the deck or of the dictionary. */
    private fun abbrPool(dict: String, cls: Int): List<Flashcard> {
        val cards = (if (cls == 1) abbrDecks[dict + "Abbr"] else acronymCards[dict]) ?: return emptyList()
        return AbbrGame.pool(cards.filter(::isVisible), cls, LevelSystem.openStep(rawPrefs.levelOf(dict)))
    }

    /** The switch "Acronyms / abbreviations" is on and open for [dict] (the game needs it). */
    fun abbrSwitchOn(dict: String): Boolean = visibility(rawPrefs, dict).first

    fun abbrPoolSize(dict: String, cls: Int): Int = abbrPool(dict, cls).size

    fun startAbbr(dict: String, cls: Int, examLevel: Int = 0): Boolean {
        val level = rawPrefs.levelOf(dict)
        val rules = GameLevelRules.ABBREVIATIONS
        if ((if (cls == 1) rules.first(level) else rules.second(level)) != ModeState.ACTIVE) return false
        val pool = abbrPool(dict, cls)
        if (!AbbrGame.playable(pool)) { Metrics.log("game_skip", pool.size, "$dict abbr class=$cls pool too small (needs ${AbbrGame.ROUND}) level=$level"); return false }
        abbrDict = dict
        abbrClass = cls
        gameDict = dict
        markRun(examLevel, GameCatalog.ABBR)
        abbrRun = AbbrRun(AbbrGame.round(pool, cls)).also { _abbr.value = it.state() }
        Metrics.log("abbr_start", cls, "$dict pool=${pool.size}")
        return true
    }

    private fun abbrRefresh() {
        val s = abbrRun?.state() ?: return
        val was = _abbr.value
        _abbr.value = s
        if (s.finished && was?.finished != true) Metrics.log("abbr_end", s.results.size, "$abbrDict class=$abbrClass score=${"%.2f".format(Locale.US, s.score)} of ${s.maxScore}")
        if (s.finished && was?.finished != true && gameIsExam) finishOwnExam(s.results.count { it.correct }, s.total)
    }

    fun abbrHint(field: Int) { abbrRun?.hint(field); abbrRefresh() }
    fun abbrReveal() { abbrRun?.reveal(); abbrRefresh() }
    fun abbrSubmit(answers: List<String>) {
        abbrRun?.submit(answers)
        abbrRefresh()
        // Every answer goes to the debug log with what was expected, so a mark that looks wrong can be traced.
        abbrRun?.state()?.results?.lastOrNull()?.let { r ->
            val expected = r.question.fields.joinToString(" / ") { f -> f.accepted.take(4).joinToString(", ") }
            Metrics.log("abbr_answer", r.scores.sum(), "${r.question.shown} | ${r.answers.joinToString(" / ")} | expected: $expected | grades: ${r.grades.joinToString(" ") { "%.2f".format(Locale.US, it.score) }} | hints: ${r.hints.joinToString("")}")
        }
    }

    private var gameKind = GameKind.TRANSLATION
    private var examLevelNow = 0 // the level the running exam opens
    @Volatile private var posCategories = PosCategories(emptyMap()) // loaded from the database at start

    private fun env() = GameEnv(posCategories) { key, language -> localizationManager.getString(key, language) }

    private fun askable(kind: GameKind, cards: List<Flashcard>) = GameRegistry.of(kind).askable(cards, env())

    private fun begin(dict: String, kind: GameKind, cards: List<Flashcard>, window: List<Flashcard>, length: Int, passScore: Int?, exam: Boolean) {
        gameDict = dict
        gameKind = kind
        gameIsExam = exam
        _unlocked.value = null
        gameSession = GameRegistry.of(kind).create(cards, window, length, passScore, dict, env())
            .also { _game.value = it.state() }
        Metrics.log(if (exam) "exam_start" else "game_start", examLevelNow, "$dict $kind questions=$length pool=${cards.size}")
    }

    /**
     * The exam of the next level (see LevelSystem): short, and a full one at the border of a rank. The game is one of the games
     * open at the shown level, in turn by level. Questions: the words the player marked as known (weight at most MASTERED_WEIGHT;
     * too few: the words answered "known" at all, then any). Passing opens the level.
     */
    fun startExam() {
        val dict = focus() // the check belongs to the dictionary of the badge
        val plan = examPlan() ?: return
        val level = LevelSystem.examLevel(rawPrefs.unlockedOf(dict))
        val shown = rawPrefs.levelOf(dict)
        // The games with an own run: a round of 10, the pass mark is that of the game.
        if (plan.game.nameKey == GameCatalog.MASTERS_WORD.nameKey) { startMastersWord(dict, examMastersWordLevel(dict, shown) ?: return, false, level); return }
        if (plan.game.nameKey == GameCatalog.ABBR.nameKey) { startAbbr(dict, examAbbrClass(dict, shown) ?: return, level); return }
        val length = LevelSystem.examQuestions(level)
        var kind = plan.game.kind ?: GameKind.TRANSLATION
        val deck = decks[dict] ?: return
        val window = deck.parts.values.flatten().filter(::isVisible) // games ask only the word decks and only visible cards
        fun pick(k: GameKind): List<Flashcard> {
            val tiers = listOf<(Flashcard) -> Boolean>({ it.weight <= Constants.MASTERED_WEIGHT }, { it.weight < 1.0 })
            for (tier in tiers) {
                val found = askable(k, window.filter(tier))
                if (found.size >= length) return found
            }
            return askable(k, window)
        }
        var cards = pick(kind)
        if (cards.size < minOf(length, 5)) { // not enough askable cards for this game: the translation game always works
            kind = GameKind.TRANSLATION
            cards = pick(kind)
        }
        if (cards.isEmpty()) return
        examLevelNow = level
        begin(deck.dict, kind, cards, window, length, LevelSystem.passScore(level), exam = true)
    }

    /** What the next knowledge check is: the [game], the right answers [need]ed and the [questions] asked. */
    class ExamPlan(val game: GameInfo, val need: Int, val questions: Int)

    private var lastExamFallback = ""

    /** The next check of the dictionary on the badge (null = none is due). A game that cannot be played now (too few hard words, the switch off) gives way to the translation game. */
    fun examPlan(): ExamPlan? {
        val dict = focus()
        if (!LevelSystem.examReady(rawPrefs.pointsOf(dict), rawPrefs.unlockedOf(dict))) return null
        val level = LevelSystem.examLevel(rawPrefs.unlockedOf(dict))
        val shown = rawPrefs.levelOf(dict)
        val wanted = GameCatalog.examGame(shown, level)
        val playable = when (wanted.nameKey) {
            GameCatalog.MASTERS_WORD.nameKey -> examMastersWordLevel(dict, shown) != null
            GameCatalog.ABBR.nameKey -> examAbbrClass(dict, shown) != null
            else -> true
        }
        val game = if (playable) wanted else GameCatalog.all.first() // the translation game always works
        if (!playable) "$dict wanted=${wanted.nameKey} used=${game.nameKey} level=$level shown=$shown".let {
            if (it != lastExamFallback) { lastExamFallback = it; Metrics.log("exam_fallback", 1, it) } // examPlan is read often: log only a change
        }
        val (need, questions) = GameCatalog.examNeed(game, level)
        return ExamPlan(game, need, questions)
    }

    /** The level of the Master Word a check uses (the higher one when both are open), null = not playable now. */
    private fun examMastersWordLevel(dict: String, shown: Int): Int? {
        val rules = GameLevelRules.MASTERS_WORD
        val level = if (rules.second(shown) == ModeState.ACTIVE) 2 else if (rules.first(shown) == ModeState.ACTIVE) 1 else return null
        return if (mastersWordHardCount(dict) >= MastersWordGame.POOL) level else null
    }

    /** The class of What is it about? a check uses (acronyms when open, else the decks), null = not playable now. */
    private fun examAbbrClass(dict: String, shown: Int): Int? {
        val rules = GameLevelRules.ABBREVIATIONS
        val cls = if (rules.second(shown) == ModeState.ACTIVE) 2 else if (rules.first(shown) == ModeState.ACTIVE) 1 else return null
        return if (AbbrGame.playable(abbrPool(dict, cls))) cls else null
    }

    /** Debug builds only (a button in the settings): sets the points to the next level, so its exam is due at once. */
    fun debugFillLevel() {
        val dict = focus()
        val target = (LevelSystem.levelCap(rawPrefs.unlockedOf(dict)) + 1) * LevelSystem.POINTS_PER_LEVEL
        if (rawPrefs.pointsOf(dict) < target && target <= LevelSystem.MAX_LEVEL * LevelSystem.POINTS_PER_LEVEL) {
            viewModelScope.launch { settingsRepository.setTotalKnownCount(dict, target) }
        }
    }

    /**
     * Debug builds only (ONE button in the settings): everything the games need, for the dictionary on the screen: 12 hard words
     * ("Master's Word"), the switch "Acronyms / abbreviations" on and level 80 (both levels of every game are open).
     */
    fun debugReadyForGames() {
        val dict = focus()
        val cards = decks[dict]?.parts?.values?.flatten()?.filter(::isVisible)
            ?.filter { it.weight <= MastersWordGame.HARD_WEIGHT && posCategories.of(it) != null }?.shuffled()?.take(MastersWordGame.POOL) ?: emptyList()
        cards.forEach {
            it.weight = 1.6
            progress.record(dict, it.key, it.weight)
        }
        saveSoon()
        viewModelScope.launch {
            settingsRepository.setTotalKnownCount(dict, maxOf(rawPrefs.pointsOf(dict), 80 * LevelSystem.POINTS_PER_LEVEL))
            settingsRepository.setUnlockedLevel(dict, maxOf(rawPrefs.unlockedOf(dict), 80))
            settingsRepository.updateAbbreviations(true)
        }
    }

    /** Debug builds only: the dictionary on the screen gets exactly [level] (points and passed exams) and the switch "Acronyms / abbreviations" goes on, to measure the draw at that step. */
    fun debugSetLevel(level: Int) {
        val dict = focus()
        viewModelScope.launch {
            settingsRepository.setTotalKnownCount(dict, level * LevelSystem.POINTS_PER_LEVEL)
            settingsRepository.setUnlockedLevel(dict, level)
            settingsRepository.updateAbbreviations(true)
        }
    }

    /** "Play again" of the result screen: a new run of the same kind (a failed check is repeated with other words). */
    fun restartGame() {
        val before = listOf<Any?>(gameSession, mastersWordRun, abbrRun)
        try { restartGameNow() } finally {
            val after = listOf<Any?>(gameSession, mastersWordRun, abbrRun)
            val started = before.indices.any { before[it] !== after[it] }
            Metrics.log("game_restart", if (started) 1 else 0, "exam=$gameIsExam dict=$gameDict focus=${focus()}")
        }
    }

    private fun restartGameNow() {
        val due = gameIsExam && examPlan() != null // a failed check is repeated
        if (mastersWordRun != null) {
            if (due) startExam() else startMastersWord(mastersWordDict, mastersWordLevel, mastersWordPos)
            return
        }
        if (abbrRun != null) {
            if (due) startExam() else startAbbr(abbrDict, abbrClass)
            return
        }
        // A passed check is not due any more (startExam would do nothing): play the same game freely, so "again" always works.
        val d = gameDict.orEmpty()
        if (gameIsExam && LevelSystem.examReady(rawPrefs.pointsOf(d), rawPrefs.unlockedOf(d))) startExam() else startGame()
    }

    /** Swipe right = "the translation is correct", left = "wrong". */
    fun answerGame(saidCorrect: Boolean) {
        val session = gameSession ?: return
        session.answer(saidCorrect)
        _game.value = session.state().also {
            if (!it.finished) return@also
            Metrics.log(if (gameIsExam) "exam_end" else "game_end", it.correct, "of ${it.total} $gameDict passed=${it.passed}")
            if (gameIsExam && it.passed == true) {
                _unlocked.value = levelSystem.getLevelTitle(examLevelNow, _userPreferences.value.language) // "Continue as ..."
                viewModelScope.launch { settingsRepository.setUnlockedLevel(gameDict.orEmpty(), examLevelNow) }
            }
        }
    }

    /** Back to normal learning; nothing was changed in the progress. */
    fun endGame() {
        mastersWordRun = null
        _duel.value = null
        abbrRun = null
        _abbr.value = null
        gameSession = null
        _unlocked.value = null
        _game.value = null
    }

    /** A game or a knowledge check is on and not finished; the About window restarts it when it is closed. */
    fun gameInProgress(): Boolean =
        _game.value?.finished == false || _duel.value?.finished == false || _abbr.value?.finished == false

    /**
     * Reset of all statistics (settings, two confirmations). A backup copy of the progress comes first; if it fails, nothing is
     * reset. Then weights, parts, the daily log, the session round and the badge points start from zero.
     */
    fun resetStatistics() {
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val snapshot = progress.serialize()
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    progress.writeBackup(snapshot, stamp)
                    if (!_userPreferences.value.saveProgress) progress.writeFile("") // saving is off: the old file must go as well
                }
            } catch (e: Exception) {
                Log.e("FlashcardViewModel", "Backup before the reset failed, nothing was reset", e)
                Metrics.log("reset_failed", 1, e.javaClass.simpleName)
                return@launch
            }
            endGame()
            progress.clear()
            round.clear()
            reactionTimes.clear()
            statsByDict.clear()
            _stats.value = SessionStats()
            settingsRepository.resetTotalKnownCount()
            val active = _activeSources.value
            active.forEach(::deactivate) // the windows start again at the first pack, all weights 1.0
            active.forEach(::activate)
            saver.markDirty()
            saver.flush()
            Metrics.log("stats_reset", 1, "backup $stamp")
        }
    }

    fun toggleFlip() {
        _isFlipped.value = !_isFlipped.value
    }

    // Progress chart: read-only access to the daily log (main thread, like all ProgressStore access).
    fun dayScore(date: String, dict: String): ProgressStore.DayScore? = progress.day(date, dict)

    fun firstLearningDay(): String? = progress.firstDay()
}
