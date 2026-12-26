package com.flashcards.ui.composables

import kotlinx.coroutines.delay
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import com.flashcards.ui.components.rememberTick
import com.flashcards.ui.components.swipeShadows
import kotlin.math.abs
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.games.GameCatalog
import com.flashcards.games.GameLevelRules
import com.flashcards.games.GameKind
import com.flashcards.games.GameState
import com.flashcards.util.LocalizationManager
import androidx.compose.foundation.BorderStroke
import com.flashcards.ui.answerRightText
import com.flashcards.ui.answerWrongText

/** "Games" dialog: pick the game and the dictionary (one tap each). Only the active dictionaries are offered. */
@Composable
fun gamePicker(viewModel: FlashcardViewModel, onDismiss: () -> Unit) {
    val prefs by viewModel.userPreferences.collectAsState()
    val loc = viewModel.localizationManager
    val names = mapOf("German" to "dict_de", "British" to "dict_gb", "American" to "dict_us")
    var setupDict by remember { mutableStateOf<String?>(null) }
    setupDict?.let { d ->
        mastersWordSetup(viewModel, d, onStart = { level, pos -> viewModel.startMastersWord(d, level, pos); onDismiss() }, onDismiss = { setupDict = null })
    }
    var abbrDict by remember { mutableStateOf<String?>(null) }
    abbrDict?.let { d ->
        abbrSetup(viewModel, d, onStart = { cls -> viewModel.startAbbr(d, cls); onDismiss() }, onDismiss = { abbrDict = null })
    }
    val dict = viewModel.focus()
    val code = TITLE_CODES.firstOrNull { it.first == dict }?.second.orEmpty()
    var rulesFor by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(loc.getString("games")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // The game is played in the dictionary of the card on the screen (its level is on the badge).
                Text(
                    "${loc.getString("games_pick")}  \u00B7  $code ${loc.getString(names.getValue(dict))}",
                    fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
                // The games are rewards and exams of different difficulty: names in bold; a game that is not open yet is grey and
                // says at which level it opens (the ViewModel checks the level again). Tap the name = start; "Rules" = the rules window.
                val level = prefs.levelOf(dict)
                val grey = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                GameCatalog.all.forEachIndexed { i, game ->
                    if (i > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                    val open = game.unlocked(level)
                    val start: (() -> Unit)? = when {
                        !open -> null
                        game.nameKey == "game_masters_word" -> { { setupDict = dict } }
                        game.nameKey == "game_abbr" -> { { abbrDict = dict } }
                        game.kind != null -> { { viewModel.startGame(dict, game.kind); onDismiss() } }
                        else -> null
                    }
                    Row(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            loc.getString(game.nameKey),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = if (open) MaterialTheme.colorScheme.onSurface else grey,
                            modifier = (if (start != null) Modifier.clickable(role = Role.Button, onClick = start) else Modifier).padding(vertical = 12.dp),
                        )
                        Text("  " + loc.getString("games_or") + "  ", fontSize = 18.sp, color = grey)
                        // Both parts are buttons of the same look (plain text), the word "or" between them says so.
                        Text(
                            loc.getString("btn_rules"),
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.clickable(role = Role.Button) { rulesFor = game.nameKey }.padding(vertical = 12.dp),
                        )
                    }
                    when {
                        !open -> Text(loc.getString("game_locked").format(game.unlockLevel), fontSize = 14.sp, color = grey)
                        start == null -> Text(loc.getString("game_soon"), fontSize = 14.sp, color = grey)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(loc.getString("btn_ok")) } },
    )
    rulesFor?.let { key ->
        AlertDialog(
            onDismissRequest = { rulesFor = null },
            title = { Text(loc.getString(key)) },
            text = { Column(modifier = Modifier.verticalScroll(rememberScrollState())) { Text(loc.getString("rules_$key") + "\n" + loc.getString("rules_end"), fontSize = 16.sp) } },
            confirmButton = { TextButton(onClick = { rulesFor = null }) { Text(loc.getString("btn_ok")) } },
        )
    }
}

/** The game in the card area of the main screen: swipe right = the translation is correct, left = wrong. */
@Composable
fun gameArea(
    state: GameState,
    loc: LocalizationManager,
    unlockedTitle: String?,
    onAnswer: (Boolean) -> Unit,
    choice: Int, // result screen: 0 = results, 1 = play again, 2 = back to the cards; it only chooses, OK (under the badge) acts
    onChoice: (Int) -> Unit,
    showResults: Boolean,
    onShowResults: (Boolean) -> Unit,
    summary: Boolean, // true until OK is pressed on the summary of the game
    modifier: Modifier,
    haptics: () -> Boolean,
) {
    Box(modifier = modifier) {
        val question = state.question
        if (state.finished || question == null) {
            if (summary) {
                val lines = listOf(loc.getString("game_sum_right").format(state.correct) to ResultGreen, loc.getString("game_sum_wrong").format(state.total - state.correct) to ResultRed)
                gameSummary(loc, state.correct, state.total, lines, state.passScore?.let { ExamVerdict(it, state.passed == true, unlockedTitle) })
            } else gameResult(state, loc, unlockedTitle, choice, onChoice, showResults, onShowResults) // shared by all games
            return@Box
        }

        // The counter flashes green (right) or red (wrong) for a moment after each answer.
        var flash by remember { mutableStateOf<Boolean?>(null) }
        LaunchedEffect(state.index) {
            flash = state.lastRight
            delay(500)
            flash = null
        }
        Column(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(loc.getString(GameCatalog.nameKey(state.kind)), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "${state.index + 1} / ${state.total}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = when (flash) {
                    true -> answerRightText()
                    false -> answerWrongText()
                    null -> Color.Unspecified
                },
            )
        }

        // The swipe distance resets with every new question (index is the key).
        var offsetX by remember(state.index) { mutableFloatStateOf(0f) }
        val currentAnswer by rememberUpdatedState(onAnswer)
        val tick = rememberTick(true)
        val hapticsNow by rememberUpdatedState(haptics)
        val reach = with(LocalDensity.current) { 160.dp.toPx() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(state.index) {
                    val distance = 72.dp.toPx()
                    val flingVelocity = 600.dp.toPx()
                    val tracker = VelocityTracker()
                    var crossed = false
                    detectHorizontalDragGestures(
                        onDragStart = {
                            tracker.resetTracking()
                            crossed = false
                        },
                        onDragEnd = {
                            val velocity = tracker.calculateVelocity().x
                            when {
                                offsetX > distance || velocity > flingVelocity -> currentAnswer(true)
                                offsetX < -distance || velocity < -flingVelocity -> currentAnswer(false)
                            }
                            offsetX = 0f
                        },
                        onDragCancel = { offsetX = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            tracker.addPosition(change.uptimeMillis, change.position)
                            offsetX += dragAmount
                            val past = abs(offsetX) > distance
                            if (past && !crossed && hapticsNow()) tick()
                            crossed = past
                        },
                    )
                }
                .graphicsLayer { translationX = offsetX },
            contentAlignment = Alignment.BottomCenter,
        ) {
            swipeShadows({ offsetX }, reach)
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .fillMaxHeight(0.6f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), // the shadow comes from swipeShadows
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // One card = one pair, no flip, no tap: the word and what is proposed for it, both visible at once.
                    Text(question.card.word, fontSize = 34.sp, color = MaterialTheme.colorScheme.onPrimaryContainer, textAlign = TextAlign.Center)
                    // The part of speech of the word is the answer of the second game: it stays hidden there.
                    if (state.kind == GameKind.TRANSLATION) {
                        Text(question.card.wordPart, fontSize = 14.sp, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f), textAlign = TextAlign.Center)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(0.5f), color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.25f))
                    Text(question.shown, fontSize = 28.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
