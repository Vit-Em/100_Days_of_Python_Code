package com.flashcards.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.games.MastersWordGame
import com.flashcards.games.MastersWordOutcome
import com.flashcards.games.MastersWordRecord
import com.flashcards.games.MastersWordState
import com.flashcards.games.MastersWordTiming
import com.flashcards.games.GameLevelRules
import com.flashcards.games.ModeState
import com.flashcards.ui.components.rememberTick
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.util.LocalizationManager
import kotlinx.coroutines.delay
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.foundation.BorderStroke
import com.flashcards.ui.answerRightText
import com.flashcards.ui.answerWrongText

private val MastersWordGreen: Color // the true translation in the results
    @Composable @ReadOnlyComposable get() = answerRightText()
private val MastersWordRed: Color // the traps in the results
    @Composable @ReadOnlyComposable get() = answerWrongText()
private val MastersWordAmber = Color(0xFFB26A00) // the last quarter of the time

/**
 * The Master's Word in the card area of the main screen (the same calm card as the other games): the word, a thin time line, three
 * variants one under another. A tap on a variant is the answer; a card whose time ran out without a tap is a time-out.
 * "+1 s" adds time during the round.
 */
@Composable
fun mastersWordArea(
    state: MastersWordState,
    records: List<MastersWordRecord>,
    level: Int,
    mastersWordTimeMs: Long,
    loc: LocalizationManager,
    choice: Int, // result screen: 0 = results, 1 = play again, 2 = back to the cards; it only chooses, OK (under the badge) acts
    onChoice: (Int) -> Unit,
    showResults: Boolean,
    onSelect: (Int) -> Unit,
    onTimeOut: () -> Unit,
    onMoreTime: () -> Unit,
    onTrain: () -> Unit,
    onKeepTime: () -> Unit, // the time stays as it is
    summary: Boolean, // true until OK is pressed on the summary of the round
    onMoreTimeNow: () -> Unit, // +1 s during the round
    exam: ExamVerdict?, // the verdict of a knowledge check, null in a free game
    modifier: Modifier,
    haptics: () -> Boolean,
) {
    BoxWithConstraints(modifier = modifier) {
        val question = state.question
        if (state.finished || question == null) {
            if (summary) mastersWordSummary(state, records, loc, exam) else mastersWordResult(state, records, mastersWordTimeMs, loc, choice, onChoice, showResults, onMoreTime, onTrain, onKeepTime, exam)
            return@BoxWithConstraints
        }

        // A mistake (a wrong answer or a time-out) is felt when the vibration is on in the settings.
        val tick = rememberTick(true)
        val hapticsNow by rememberUpdatedState(haptics)
        LaunchedEffect(records.size) {
            val last = records.lastOrNull()
            if (last != null && last.outcome != MastersWordOutcome.RIGHT && hapticsNow()) tick()
        }

        // The time of the card runs from its appearance; a hint adds a second (the limit changes, the start stays).
        var started by remember(state.index) { mutableLongStateOf(System.nanoTime()) }
        var pausedAt by remember(state.index) { mutableLongStateOf(0L) }
        var fraction by remember(state.index) { mutableFloatStateOf(1f) }
        val timeOut by rememberUpdatedState(onTimeOut)
        // While the question about the time is open the clock of the card waits: its pause is not part of the card time.
        LaunchedEffect(state.askTime) {
            if (state.askTime) pausedAt = System.nanoTime()
            else if (pausedAt != 0L) {
                started += System.nanoTime() - pausedAt
                pausedAt = 0L
            }
        }
        LaunchedEffect(state.index, state.limitMs, state.askTime) {
            if (state.askTime) return@LaunchedEffect
            while (true) {
                val left = state.limitMs - (System.nanoTime() - started) / 1_000_000
                if (left <= 0) {
                    timeOut()
                    break
                }
                fraction = left.toFloat() / state.limitMs
                delay(30)
            }
        }

        if (state.askTime) askTimeDialog(loc, mastersWordTimeMs, onMoreTime, onKeepTime, onTrain)

        // The three choices take what is left of the area after the fixed parts (title, counter line, card frame).
        val choiceHeight = ((maxHeight - 176.dp) / 3).coerceIn(36.dp, 56.dp)
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(loc.getString("game_masters_word") + "  ·  " + loc.getString("masters_word_level").format(level), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        // One line: the counter in the middle, "+1 s" on the right.
        Box(modifier = Modifier.fillMaxWidth(0.92f).height(44.dp)) {
            Text("${state.index + 1} / ${state.total}", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
            TextButton(onClick = onMoreTimeNow, modifier = Modifier.align(Alignment.CenterEnd)) { Text(loc.getString("masters_word_time_plus")) }
        }

        Card(
            modifier = Modifier.fillMaxWidth(0.92f).weight(1f, fill = false),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(question.card.word, fontSize = 28.sp, color = MaterialTheme.colorScheme.onPrimaryContainer, textAlign = TextAlign.Center)
                if (!state.posMode) Text(question.card.wordPart, fontSize = 14.sp, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f), textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = if (fraction < 0.25f) MastersWordAmber else answerRightText(),
                    trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    question.choices.forEachIndexed { i, text ->
                        val selected = state.selected == i
                        Text(
                            text = if (selected) "✓  $text" else text,
                            textAlign = TextAlign.Center,
                            fontSize = 18.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = when {
                                selected -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer)
                                .heightIn(min = choiceHeight)
                                .selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(i) })
                                .wrapContentHeight(Alignment.CenterVertically)
                                .padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }
        }
    }
}

/** The rows of the result list of a Master's Word: the asked word and the answer that was given (none in time = the time-out text). */
fun mastersWordRows(records: List<MastersWordRecord>, loc: LocalizationManager) =
    records.map { r -> ResultRow(r.card.word, r.chosen?.let { r.choices[it] } ?: loc.getString("masters_word_timeout"), r.outcome == MastersWordOutcome.RIGHT) }

/** The first screen after a round: how many words, how many right and wrong. OK under the badge goes on to the choice (results, again, cards). */
@Composable
private fun mastersWordSummary(state: MastersWordState, records: List<MastersWordRecord>, loc: LocalizationManager, exam: ExamVerdict?) {
    val right = records.count { it.outcome == MastersWordOutcome.RIGHT }
    val wrong = records.count { it.outcome == MastersWordOutcome.WRONG }
    val late = records.count { it.outcome == MastersWordOutcome.TIMEOUT }
    gameSummary(
        loc, right, state.total,
        listOf(
            loc.getString("masters_word_sum_words").format(state.total) to Color.Unspecified,
            loc.getString("masters_word_sum_answered").format(records.size) to Color.Unspecified,
            loc.getString("game_sum_right").format(right) to MastersWordGreen,
            loc.getString("game_sum_wrong").format(wrong) to MastersWordRed,
            loc.getString("masters_word_sum_timeout").format(late) to MastersWordRed,
        ),
        exam,
    )
}

/** After the third missed answer: is the time enough? Asked once per round (the time is a condition the player sets, not a task). */
@Composable
private fun askTimeDialog(loc: LocalizationManager, mastersWordTimeMs: Long, onMore: () -> Unit, onKeep: () -> Unit, onTrain: () -> Unit) {
    AlertDialog(
        onDismissRequest = onKeep,
        title = { Text(loc.getString("masters_word_ask_title")) },
        text = { Text(loc.getString("masters_word_time") + ": " + loc.format("masters_word_seconds", mastersWordTimeMs / 1000.0)) },
        confirmButton = { TextButton(onClick = onMore) { Text(loc.getString("masters_word_ask_more")) } },
        dismissButton = {
            Row {
                TextButton(onClick = onKeep) { Text(loc.getString("masters_word_ask_keep")) }
                TextButton(onClick = onTrain) { Text(loc.getString("masters_word_ask_train")) }
            }
        },
    )
}

/** The result of a Master's Word: the score, a pill that only chooses, the list of pairs (asked word, given answer). */
@Composable
private fun mastersWordResult(
    state: MastersWordState,
    records: List<MastersWordRecord>,
    mastersWordTimeMs: Long,
    loc: LocalizationManager,
    choice: Int,
    onChoice: (Int) -> Unit,
    showResults: Boolean,
    onMoreTime: () -> Unit,
    onTrain: () -> Unit,
    onKeepTime: () -> Unit,
    exam: ExamVerdict?,
) {
    if (state.askTime) askTimeDialog(loc, mastersWordTimeMs, onMoreTime, onKeepTime, onTrain) // the third miss was on the last card
    if (showResults) return // the list is drawn by the scaffold as an overlay (resultOverlay)
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(loc.getString("game_result"), fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        Text("${state.correct} / ${state.total}", fontSize = 48.sp, fontWeight = FontWeight.Bold)
        examVerdictLine(loc, exam, state.total)
        Row(
            modifier = Modifier
                .padding(top = 20.dp)
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(50))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50)),
        ) {
            ResultChoice.labelKeys.forEachIndexed { i, key ->
                languageSegment(Modifier.weight(1f), loc.getString(key), choice == i) { onChoice(i) }
            }
        }
    }
}

/** One segment of the level pill; a level that is not open (or no longer offered) is grey and cannot be chosen. */
@Composable
private fun levelSegment(modifier: Modifier, text: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        textAlign = TextAlign.Center,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        color = when {
            !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
            selected -> MaterialTheme.colorScheme.onPrimary
            else -> MaterialTheme.colorScheme.onSurface
        },
        fontSize = 16.sp,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .heightIn(min = 44.dp)
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .wrapContentHeight(Alignment.CenterVertically),
    )
}

/** Before the Master's Word: the level (by the level of the dictionary), the time per card (0.5 s ... 10 s, never zero) and the start. */
@Composable
fun mastersWordSetup(viewModel: FlashcardViewModel, dict: String, onStart: (Int, Boolean) -> Unit, onDismiss: () -> Unit) {
    val prefs by viewModel.userPreferences.collectAsState()
    val loc = viewModel.localizationManager
    val rules = GameLevelRules.MASTERS_WORD
    val level = viewModel.levelOf(dict)
    val first = rules.first(level)
    val second = rules.second(level)
    var chosen by remember { mutableIntStateOf(if (first == ModeState.ACTIVE) 1 else 2) }
    var pos by remember { mutableStateOf(false) } // the task: the hard words or their parts of speech
    val hard = viewModel.mastersWordHardCount(dict, pos)
    val enough = hard >= MastersWordGame.POOL
    val chosenOpen = if (chosen == 1) first == ModeState.ACTIVE else second == ModeState.ACTIVE
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(loc.getString("game_masters_word")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50)),
                ) {
                    levelSegment(Modifier.weight(1f), loc.getString("masters_word_task_words"), !pos, true) { pos = false }
                    levelSegment(Modifier.weight(1f), loc.getString("masters_word_task_pos"), pos, true) { pos = true }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50)),
                ) {
                    levelSegment(Modifier.weight(1f), loc.getString("masters_word_level").format(1), chosen == 1 && first == ModeState.ACTIVE, first == ModeState.ACTIVE) { chosen = 1 }
                    levelSegment(Modifier.weight(1f), loc.getString("masters_word_level").format(2), chosen == 2 && second == ModeState.ACTIVE, second == ModeState.ACTIVE) { chosen = 2 }
                }
                if (first == ModeState.LOCKED) Text("1: " + loc.getString("game_locked").format(rules.firstFrom), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                if (second == ModeState.LOCKED) Text("2: " + loc.getString("game_locked").format(rules.secondFrom), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                HorizontalDivider()
                Text(loc.getString("masters_word_time"), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TextButton(onClick = { viewModel.setMastersWordTime(prefs.mastersWordTimeMs - MastersWordTiming.STEP_MS) }, enabled = prefs.mastersWordTimeMs > MastersWordTiming.MIN_MS) { Text("−", fontSize = 24.sp) }
                    Text(loc.format("masters_word_seconds", prefs.mastersWordTimeMs / 1000.0), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { viewModel.setMastersWordTime(prefs.mastersWordTimeMs + MastersWordTiming.STEP_MS) }, enabled = prefs.mastersWordTimeMs < MastersWordTiming.MAX_MS) { Text("+", fontSize = 24.sp) }
                }
                if (!enough) Text(loc.getString("masters_word_need").format(MastersWordGame.POOL, hard), fontSize = 14.sp, color = MastersWordRed)
            }
        },
        confirmButton = { TextButton(onClick = { onStart(chosen, pos) }, enabled = enough && chosenOpen) { Text(loc.getString("btn_start")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(loc.getString("btn_cancel")) } },
    )
}
