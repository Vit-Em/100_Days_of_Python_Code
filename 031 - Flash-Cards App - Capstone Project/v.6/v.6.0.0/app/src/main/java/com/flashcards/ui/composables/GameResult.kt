package com.flashcards.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.withStyle
import com.flashcards.games.Answered
import com.flashcards.games.GameState
import com.flashcards.util.LocalizationManager
import androidx.compose.runtime.ReadOnlyComposable
import com.flashcards.ui.answerRightText
import com.flashcards.ui.answerWrongText

/** The three choices of the result pill. The pill only chooses; the OK button under the badge runs the choice. */
object ResultChoice {
    const val RESULTS = 0
    const val AGAIN = 1
    const val BACK = 2
    val labelKeys = listOf("game_results", "game_again", "game_close")
}

internal val ResultGreen: Color // answered right (palette green, contrast-safe text version)
    @Composable @ReadOnlyComposable get() = answerRightText()
internal val ResultRed: Color // answered wrong
    @Composable @ReadOnlyComposable get() = answerWrongText()

/** The verdict of a knowledge check: [need] right answers were needed; [title] is the name of the new level when it was passed. */
class ExamVerdict(val need: Int, val passed: Boolean, val title: String?)

/** The same verdict line in every game: "Continue as ..." or "Need N of M". Nothing for a free game. */
@Composable
fun examVerdictLine(loc: LocalizationManager, verdict: ExamVerdict?, total: Int) {
    if (verdict == null) return
    val text = if (verdict.passed) loc.getString("exam_passed").format(verdict.title.orEmpty()) else loc.getString("exam_need").format(verdict.need, total)
    Text(text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
}

/** The first screen after EVERY game: how many were right, the lines that tell more, the verdict of a check; OK under the badge goes on to the choice. */
@Composable
fun gameSummary(loc: LocalizationManager, right: Int, total: Int, lines: List<Pair<String, Color>>, verdict: ExamVerdict?) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(loc.getString("game_sum_title"), fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        Text("$right / $total", fontSize = 48.sp, fontWeight = FontWeight.Bold)
        examVerdictLine(loc, verdict, total)
        Column(modifier = Modifier.padding(top = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            lines.forEach { (text, color) -> Text(text, fontSize = 16.sp, color = color, fontWeight = if (color == Color.Unspecified) FontWeight.Normal else FontWeight.SemiBold) }
        }
        Text(loc.getString("game_sum_ok"), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), modifier = Modifier.padding(top = 20.dp))
    }
}

/** One line of the result list in EVERY game: the asked word, a dash, the answer that was given (green = right, red = wrong or none). */
class ResultRow(val task: String, val answer: String, val right: Boolean, val unanswered: Boolean = false) // unanswered: neither right nor wrong (grey)

/** The row of a swipe game: the pair that was shown (the word and the proposed translation or category) and what the player said. */
fun answerRow(a: Answered, loc: LocalizationManager) =
    ResultRow("${a.word}  =  ${a.shown}", loc.getString(if (a.said) "answer_yes" else "answer_no"), a.right)

/**
 * The list of the answers, the same in all games: a transparent layer over the card area and the badge (the badge shows through
 * a little). The layer takes no touches, so OK under the badge works; the text stays above OK.
 */
@Composable
fun resultOverlay(rows: List<ResultRow>) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background) // opaque: nothing of the game shows through
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val muted = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
            rows.forEach { r ->
                Text(
                    buildAnnotatedString {
                        append(r.task)
                        append("  —  ")
                        withStyle(SpanStyle(color = if (r.unanswered) muted else if (r.right) ResultGreen else ResultRed)) { append(r.answer) }
                    },
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/**
 * The result screen of EVERY game and knowledge check (and of the games to come): it only needs a finished [GameState]
 * (score, pass mark, the list of answered pairs). A new game fills `GameSession` the same way and shows this screen when it ends.
 * [showResults] = the list of the solved pairs (right = green, wrong = red); OK under the badge goes back to the score.
 */
@Composable
fun gameResult(
    state: GameState,
    loc: LocalizationManager,
    unlockedTitle: String?,
    choice: Int,
    onChoice: (Int) -> Unit,
    showResults: Boolean,
    onShowResults: (Boolean) -> Unit,
) {
    if (showResults) {
        return // the list is drawn by the scaffold as an overlay (resultOverlay)
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(loc.getString("game_result"), fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        Text("${state.correct} / ${state.total}", fontSize = 48.sp, fontWeight = FontWeight.Bold)
        // Knowledge check: passed = the next level is open, otherwise it can be repeated at once.
        examVerdictLine(loc, state.passScore?.let { ExamVerdict(it, state.passed == true, unlockedTitle) }, state.total)
        // The same pill as the language choice in the menu: the chosen segment is filled.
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
