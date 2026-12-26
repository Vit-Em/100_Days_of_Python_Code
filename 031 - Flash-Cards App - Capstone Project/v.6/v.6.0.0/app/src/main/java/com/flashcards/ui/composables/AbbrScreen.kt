package com.flashcards.ui.composables

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.games.AbbrFieldKind
import com.flashcards.games.AbbrGame
import com.flashcards.games.AbbrResult
import com.flashcards.games.AbbrState
import com.flashcards.games.GameLevelRules
import com.flashcards.games.ModeState
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.util.LocalizationManager
import java.util.Locale
import androidx.compose.foundation.BorderStroke

/**
 * The game "What is it about?" in the card area: the task in words, the shown name, an input field per answer with a clear hint
 * button under it; no clock. Enter on the keyboard closes the keyboard; OK under the badge hands the answers in.
 */
@Composable
fun abbrArea(
    state: AbbrState,
    loc: LocalizationManager,
    cls: Int,
    dict: String, // the dictionary of the game: "German" = abbreviations in German, else in English
    choice: Int, // result screen: 0 = results, 1 = play again, 2 = back to the cards; it only chooses, OK (under the badge) acts
    onChoice: (Int) -> Unit,
    showResults: Boolean,
    answers: SnapshotStateList<String>,
    onHint: (Int) -> Unit,
    onReveal: () -> Unit, // the third hint: shows what was expected, the question is then not answered
    summary: Boolean, // true until OK is pressed on the summary of the game
    exam: ExamVerdict?, // the verdict of a knowledge check, null in a free game
    modifier: Modifier,
) {
    val focus = LocalFocusManager.current
    LaunchedEffect(state.finished) { if (state.finished) focus.clearFocus() } // the keyboard never stays over the result screen
    val first = remember { FocusRequester() }
    var showContext by rememberSaveable { mutableStateOf(false) } // Expected shows the text in brackets only when the player wants it
    // After OK the next question starts with the cursor in its first (empty) field and the keyboard stays up.
    LaunchedEffect(state.index) { if (state.index > 0 && !state.finished) runCatching { first.requestFocus() } }
    Box(modifier = modifier) {
        val question = state.question
        if (state.finished || question == null) {
            if (summary) {
                val right = state.results.count { it.correct }
                val late = state.results.count { it.unanswered }
                val lines = listOf(
                    loc.getString("game_sum_right").format(right) to ResultGreen,
                    loc.getString("game_sum_wrong").format(state.results.size - right - late) to ResultRed,
                    loc.getString("game_sum_unanswered").format(late) to Color.Unspecified,
                )
                gameSummary(loc, right, state.total, lines, exam)
            } else abbrResult(state, loc, choice, onChoice, showResults, exam)
            return@Box
        }
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(loc.getString("game_abbr") + "  ·  " + loc.getString("abbr_class$cls"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text("${state.index + 1} / ${state.total}  ·  ${loc.getString("abbr_points")}: ${points(loc, state.score)}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(0.92f), verticalAlignment = Alignment.CenterVertically) {
                Text(loc.getString("abbr_how"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), modifier = Modifier.weight(1f))
                Text(loc.getString("abbr_context"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                Switch(checked = showContext, onCheckedChange = { showContext = it }, modifier = Modifier.scale(0.7f))
            }
            // The body takes the rest of the area and scrolls when the keyboard or a small screen leaves less room: nothing is cut off.
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    loc.getString(when { cls != 1 -> "abbr_task2"; question.fields.first().kind == AbbrFieldKind.ABBREVIATION -> if (dict == "German") "abbr_task1_de" else "abbr_task1_en"; else -> "abbr_task3" }),
                    fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(0.92f),
                )
                Card(
                    modifier = Modifier.fillMaxWidth(0.92f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(question.shown, fontSize = 24.sp, color = MaterialTheme.colorScheme.onPrimaryContainer, textAlign = TextAlign.Center)
                        if (question.note.isNotBlank()) Text(question.note, fontSize = 14.sp, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f), textAlign = TextAlign.Center)
                    }
                }
                question.fields.forEachIndexed { i, field ->
                    val hint = state.hints.getOrNull(i)
                    val level = hint?.level ?: 0
                    // A hint says its words in the label of the field; the third hint puts the expected answer into the field (grey, locked).
                    val expected = if (showContext) field.withContext else field.accepted.first() // the wording of the card; the other accepted spellings stay hidden
                    val hintLine: String? = hint?.let {
                        val letters = loc.getString("abbr_hint_letters").format(it.letters)
                        val words = if (it.words > 1) ", " + loc.getString("abbr_hint_words").format(it.words) else ""
                        letters + words + if (it.start.isNotEmpty()) "  ·  ${it.start}…" else ""
                    }
                    Column(modifier = Modifier.fillMaxWidth(0.92f)) {
                        OutlinedTextField(
                            value = if (state.revealed) expected else answers[i],
                            onValueChange = { if (!state.revealed) answers[i] = it },
                            label = { Text(loc.getString(field.labelKey) + (hintLine?.let { "  ·  " + it } ?: "")) },
                            enabled = !state.revealed,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }), // Enter: this input is final and the keyboard goes down
                            modifier = Modifier.fillMaxWidth().then(if (i == 0) Modifier.focusRequester(first) else Modifier),
                        )
                        // The three hints in one line: hint 2 and Expected make the answer not count, hint 1 does not.
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            TextButton(onClick = { onHint(i) }, enabled = !state.revealed && level == 0, modifier = Modifier.height(36.dp)) { Text(loc.getString("hint_n").format(1), fontSize = 14.sp) }
                            TextButton(onClick = { onHint(i) }, enabled = !state.revealed && level == 1, modifier = Modifier.height(36.dp)) { Text(loc.getString("hint_n").format(2), fontSize = 14.sp) }
                            TextButton(onClick = onReveal, enabled = !state.revealed, modifier = Modifier.height(36.dp)) { Text(loc.getString("game_expected"), fontSize = 14.sp) }
                        }
                    }
                }
            }
        }
    }
}

/** The score and the pill that only chooses (like every game); the list of the answers is the overlay of the scaffold. */
@Composable
private fun abbrResult(state: AbbrState, loc: LocalizationManager, choice: Int, onChoice: (Int) -> Unit, showResults: Boolean, exam: ExamVerdict?) {
    if (showResults) return
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(loc.getString("game_result"), fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        Text("${points(loc, state.score)} / ${points(loc, state.maxScore)}", fontSize = 48.sp, fontWeight = FontWeight.Bold)
        Text(loc.getString("abbr_points"), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        examVerdictLine(loc, exam, state.total)
        Row(
            modifier = Modifier.padding(top = 20.dp).fillMaxWidth(0.95f).clip(RoundedCornerShape(50)).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50)),
        ) {
            ResultChoice.labelKeys.forEachIndexed { i, key -> languageSegment(Modifier.weight(1f), loc.getString(key), choice == i) { onChoice(i) } }
        }
    }
}

private fun points(loc: LocalizationManager, x: Double): String = if (x == Math.rint(x)) x.toInt().toString() else loc.number(x, 2)

/** The list at the end, as in every game: the asked name and what was typed (green = right, red = wrong). */
fun abbrRows(results: List<AbbrResult>, loc: LocalizationManager): List<ResultRow> = results.map { r ->
    if (r.unanswered) ResultRow(r.question.shown, loc.getString("abbr_unanswered"), right = false, unanswered = true)
    else ResultRow(r.question.shown, r.answers.take(r.question.fields.size).joinToString(" · ") { it.ifBlank { "—" } }, r.correct)
}

/** The choice of the class (1 = decks, 2 = acronyms) before the game; a class that is not open or has too few cards cannot be started. */
@Composable
fun abbrSetup(viewModel: FlashcardViewModel, dict: String, onStart: (Int) -> Unit, onDismiss: () -> Unit) {
    val loc = viewModel.localizationManager
    val rules = GameLevelRules.ABBREVIATIONS
    val level = viewModel.levelOf(dict)
    val states = listOf(rules.first(level), rules.second(level))
    var chosen by remember { mutableIntStateOf(if (states[0] == ModeState.ACTIVE) 1 else 2) }
    val have = viewModel.abbrPoolSize(dict, chosen)
    val enough = have >= AbbrGame.ROUND
    val open = states[chosen - 1] == ModeState.ACTIVE
    val grey = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(loc.getString("game_abbr")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))) {
                    (1..2).forEach { c ->
                        languageSegment(Modifier.weight(1f), loc.getString("abbr_class$c"), chosen == c && states[c - 1] == ModeState.ACTIVE) { if (states[c - 1] == ModeState.ACTIVE) chosen = c }
                    }
                }
                if (states[0] == ModeState.LOCKED) Text("1: " + loc.getString("game_locked").format(rules.firstFrom), fontSize = 14.sp, color = grey)
                if (states[1] == ModeState.LOCKED) Text("2: " + loc.getString("game_locked").format(rules.secondFrom), fontSize = 14.sp, color = grey)
                if (open && !viewModel.abbrSwitchOn(dict)) Text(loc.getString("abbr_switch_off"), fontSize = 14.sp, color = ResultRed)
                else if (open && !enough) Text(loc.getString("abbr_need").format(AbbrGame.ROUND, have), fontSize = 14.sp, color = ResultRed)
            }
        },
        confirmButton = { TextButton(onClick = { onStart(chosen) }, enabled = open && enough) { Text(loc.getString("btn_start")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(loc.getString("btn_cancel")) } },
    )
}
