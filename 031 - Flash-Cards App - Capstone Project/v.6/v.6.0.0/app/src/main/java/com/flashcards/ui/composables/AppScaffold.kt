package com.flashcards.ui.composables

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.flashcards.util.Speaker
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.flashcards.util.Metrics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.mobile.R
import com.flashcards.ui.components.flashcardComponent
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.util.Constants
import com.flashcards.games.GameCatalog
import com.flashcards.util.LevelSystem

/**
 * Screen = independent parts; each one watches only its own data, so e.g. a swipe redraws the
 * card, the badge points and the stats line, but not the top bar.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun appScaffold(
    viewModel: FlashcardViewModel,
    levelSystem: LevelSystem,
    onOpenDrawer: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenCollection: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    var showGamePicker by rememberSaveable { mutableStateOf(false) }
    if (showGamePicker) gamePicker(viewModel) { showGamePicker = false }
    val game by viewModel.gameState.collectAsState()
    val mastersWord by viewModel.mastersWordState.collectAsState()
    val abbr by viewModel.abbrState.collectAsState()
    val abbrAnswers = remember { mutableStateListOf("", "") } // typed in "What's it short for?"; OK under the badge hands them in
    LaunchedEffect(abbr?.index, abbr == null) { abbrAnswers[0] = ""; abbrAnswers[1] = "" }
    val unlocked by viewModel.unlockedTitle.collectAsState()
    BackHandler(enabled = game != null || mastersWord != null || abbr != null) { viewModel.endGame() }
    // Result screen of a game: the pill only chooses (0 results, 1 again, 2 back to the cards); OK under the badge acts.
    var choice by rememberSaveable { mutableIntStateOf(ResultChoice.RESULTS) }
    var showResults by rememberSaveable { mutableStateOf(false) }
    var summarySeen by rememberSaveable { mutableStateOf(false) } // the summary of a finished game, before the choice
    // Test log: does a tap on the pill reach the app? (a tap that is missing here never arrived)
    val pickChoice: (Int) -> Unit = { choice = it; Metrics.log("result_choice", it, "summarySeen=$summarySeen") }
    val resultNow = game?.finished == true || mastersWord?.finished == true || abbr?.finished == true
    LaunchedEffect(resultNow) {
        if (!resultNow) {
            choice = ResultChoice.RESULTS
            showResults = false
            summarySeen = false
        }
    }
    Scaffold(
        topBar = { topBar(viewModel, onOpenDrawer, onOpenGames = { showGamePicker = true }, onOpenAbout = onOpenAbout) },
        bottomBar = { infoBar(viewModel, onOpenStats) },
    ) { innerPadding ->
        // The keyboard shrinks this box (the footer under it is already counted in innerPadding), so nothing hides under the keyboard.
        Box(Modifier.padding(innerPadding).consumeWindowInsets(innerPadding).imePadding().fillMaxSize()) {
        val keyboard = WindowInsets.isImeVisible
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .offset(y = (-40).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val area = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 32.dp)
            val running = game
            val d = mastersWord
            val a = abbr
            val examNeed = viewModel.examNeed() // the pass mark of a check with an own run
            val dVerdict = if (d != null && examNeed != null) ExamVerdict(examNeed, d.correct >= examNeed, unlocked) else null
            val aVerdict = if (a != null && examNeed != null) ExamVerdict(examNeed, a.results.count { it.correct } >= examNeed, unlocked) else null
            // A game lives in a box of its own: the result list is drawn INSIDE it, so it can never cover the badge and OK.
            val mastersWordPrefs by viewModel.userPreferences.collectAsState()
            val gameBox = Modifier.weight(1f).fillMaxWidth().padding(top = 52.dp, bottom = 8.dp) // 52 = 12 + the 40 dp of the column's upward offset
            if (running == null && d == null && a == null) {
                cardArea(viewModel, area)
            } else Box(gameBox) {
            if (d != null) {
                mastersWordArea(
                    d, viewModel.mastersWordRecords(), viewModel.mastersWordLevel(), mastersWordPrefs.mastersWordTimeMs, viewModel.localizationManager,
                    choice, pickChoice, showResults, viewModel::mastersWordSelect, viewModel::mastersWordTimeOut,
                    { viewModel.mastersWordAskAnswered(true) }, { viewModel.endGame() }, { viewModel.mastersWordAskAnswered(false) },
                    !summarySeen, viewModel::mastersWordMoreTime, dVerdict,
                    Modifier.fillMaxSize(),
                ) { viewModel.userPreferences.value.haptics }
            } else if (a != null) {
                abbrArea(
                    a, viewModel.localizationManager, viewModel.abbrClass(), viewModel.abbrDict(), choice, pickChoice, showResults,
                    abbrAnswers, viewModel::abbrHint, viewModel::abbrReveal, !summarySeen, aVerdict, Modifier.fillMaxSize(),
                )
            } else if (running != null) {
                gameArea(running, viewModel.localizationManager, unlocked, viewModel::answerGame, choice, pickChoice, showResults, { showResults = it }, !summarySeen, Modifier.fillMaxSize()) { viewModel.userPreferences.value.haptics }
            }
            if (showResults && resultNow) {
                val loc = viewModel.localizationManager
                resultOverlay(if (mastersWord != null) mastersWordRows(viewModel.mastersWordRecords(), loc) else if (abbr != null) abbrRows(abbr?.results.orEmpty(), loc) else game?.answers.orEmpty().map { answerRow(it, loc) })
            }
            }
            val onOk: (() -> Unit)? = if (running != null || d != null || a != null) { { Metrics.log("result_ok", choice, "resultNow=$resultNow summarySeen=$summarySeen showResults=$showResults"); if (resultNow && !summarySeen) summarySeen = true else if (a != null && !a.finished) viewModel.abbrSubmit(abbrAnswers.toList()) else if (showResults) showResults = false else when (choice) { ResultChoice.RESULTS -> showResults = true; ResultChoice.AGAIN -> viewModel.restartGame(); else -> viewModel.endGame() } } } else null
            badgeArea(viewModel, levelSystem, onOpenCollection, onBack = onOk, backEnabled = running?.finished == true || (d != null && (d.finished || d.selected != null)) || a != null, compact = keyboard && onOk != null)
        }
        }
    }
}

/** Static part: redraws only on language, dictionary or loading changes. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun topBar(viewModel: FlashcardViewModel, onOpenDrawer: () -> Unit, onOpenGames: () -> Unit, onOpenAbout: () -> Unit) {
    val isLoading by viewModel.isLoading.collectAsState()
    val activeSources by viewModel.activeSources.collectAsState()
    val prefs = viewModel.userPreferences.collectAsState()
    val language by remember { derivedStateOf { prefs.value.language } }
    val loc = viewModel.localizationManager
    val context = LocalContext.current

    // Name from the left edge, the three dictionary flags next to it, "Games" and the menu at the right edge.
    val title = remember(language) { loc.getString("app_title") }
    val games = remember(language) { loc.getString("games") }
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                } else {
                    val aboutDesc = loc.getString("about_app_open_desc")
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .heightIn(min = 48.dp) // touch target
                            .semantics { role = Role.Button; contentDescription = aboutDesc }
                            // Tap: the About window (plan 34). Test builds only: a long press makes the dictionary ready for the games (see debugReadyForGames).
                            .pointerInput(onOpenAbout) {
                                detectTapGestures(
                                    onTap = { onOpenAbout() },
                                    onLongPress = {
                                        if (Metrics.isTestBuild(context)) {
                                            viewModel.debugReadyForGames()
                                            Toast.makeText(context, "Ready for games", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                )
                            },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                flagIcon(R.drawable.ic_direction_de_ru, loc.getString("dict_de"), "German" in activeSources, { viewModel.toggleDictionary("German") }, 27.dp)
                flagIcon(R.drawable.ic_direction_gb_ru, loc.getString("dict_gb"), "British" in activeSources, { viewModel.toggleDictionary("British") }, 27.dp)
                flagIcon(R.drawable.ic_direction_us_ru, loc.getString("dict_us"), "American" in activeSources, { viewModel.toggleDictionary("American") }, 27.dp)
            }
        },
        actions = {
            TextButton(onClick = onOpenGames) {
                Text(games, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Default.MoreVert, contentDescription = loc.getString("settings"), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    )
}

/** Dynamic part: redraws on next card / flip only. */
@Composable
private fun cardArea(viewModel: FlashcardViewModel, modifier: Modifier) {
    val card by viewModel.currentCard.collectAsState()
    val isFlipped by viewModel.isFlipped.collectAsState()
    val prefs = viewModel.userPreferences.collectAsState()
    val foreignFirst by remember { derivedStateOf { prefs.value.foreignFirst } }
    val haptics by remember { derivedStateOf { prefs.value.haptics } }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        val current = card
        if (current == null) {
            Text(
                text = viewModel.localizationManager.getString("select_dictionary_prompt"),
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        } else {
            // A new card starts unflipped at once: without the key the 180°→0° flip of the old card would show the new card's back first.
            val serial by viewModel.cardSerial.collectAsState()
            key(serial) {
                flashcardComponent(
                    card = current,
                    isFlipped = isFlipped,
                    showForeignFirst = foreignFirst,
                    onFlip = viewModel::toggleFlip,
                    onSkip = viewModel::nextCard,
                    onSwipe = viewModel::answer,
                    haptics = haptics,
                )
            }
        }
    }
}

/**
 * One word per tap (offline voices only), bottom left of the card area right above the footer, outside the card's swipe
 * field. Always shown, whatever the interface language is (decision of the user 19.12.2026). The engine is freed when the screen is left.
 */
@Composable
private fun speakerButton(viewModel: FlashcardViewModel, modifier: Modifier) {
    val card by viewModel.currentCard.collectAsState()
    val prefs = viewModel.userPreferences.collectAsState()
    val context = LocalContext.current
    val loc = viewModel.localizationManager
    val speaker = remember { Speaker(context) { Toast.makeText(context, loc.getString("tts_missing"), Toast.LENGTH_LONG).show() } }
    DisposableEffect(speaker) { onDispose { speaker.shutdown() } }
    val current = card ?: return
    val base = Constants.baseDict(current.sourceId) // an abbreviation deck speaks and sounds like its language
    IconButton(
        onClick = { speaker.speak(current.word.removeSuffix("*"), Speaker.localeOf(base), prefs.value.voices[base]) },
        modifier = modifier.size(56.dp),
    ) {
        Icon(
            Icons.AutoMirrored.Outlined.VolumeUp,
            contentDescription = loc.getString("tts_speak"),
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant, // guide: 5C635E day / A3A8A0 night; visible, not loud
        )
    }
}

/** Dynamic part: redraws when the known-count (points/level) or the language changes. */
@Composable
private fun badgeArea(viewModel: FlashcardViewModel, levelSystem: LevelSystem, onOpenCollection: () -> Unit, onBack: (() -> Unit)? = null, backEnabled: Boolean = true, compact: Boolean = false) {
    val prefs = viewModel.userPreferences.collectAsState()
    val knownCount by remember { derivedStateOf { prefs.value.totalKnownCount } }
    val unlocked by remember { derivedStateOf { prefs.value.unlockedLevel } }
    val language by remember { derivedStateOf { prefs.value.language } }
    val loc = viewModel.localizationManager

    // When a rank is full, the knowledge check is offered once; the badge keeps a button for it.
    val examReady = LevelSystem.examReady(knownCount, unlocked)
    var offer by rememberSaveable { mutableStateOf(false) }
    var wasReady by remember { mutableStateOf(examReady) }
    LaunchedEffect(examReady) {
        if (examReady && !wasReady) offer = true
        wasReady = examReady
    }
    if (offer && examReady) {
        AlertDialog(
            onDismissRequest = { offer = false },
            title = { Text(loc.getString("exam_ready")) },
            text = {
                val level = LevelSystem.examLevel(unlocked)
                val plan = viewModel.examPlan() // the same plan the check will follow
                Text(loc.getString("exam_offer").format(plan?.need ?: LevelSystem.passScore(level), plan?.questions ?: LevelSystem.examQuestions(level), plan?.let { loc.getString(it.game.nameKey) }.orEmpty(), level))
            },
            dismissButton = { TextButton(onClick = { offer = false }) { Text(loc.getString("exam_later")) } },
            confirmButton = {
                TextButton(onClick = {
                    offer = false
                    viewModel.startExam()
                }) { Text(loc.getString("exam_start")) }
            },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (compact) 0.dp else 16.dp, bottom = if (compact) 8.dp else 32.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        levelBadge(knownCount, levelSystem, loc, language, unlocked, onExam = { offer = true }, onClick = onOpenCollection, onBack = onBack, backEnabled = backEnabled, compact = compact, dictKey = viewModel.focus())
        // Speaker icon: right edge, level with the middle of the badge (16 dp padding + half of the 150 dp badge - half of the 56 dp button).
        if (onBack == null) speakerButton(viewModel, Modifier.align(Alignment.TopEnd).padding(top = 63.dp, end = 8.dp))
    }
}
