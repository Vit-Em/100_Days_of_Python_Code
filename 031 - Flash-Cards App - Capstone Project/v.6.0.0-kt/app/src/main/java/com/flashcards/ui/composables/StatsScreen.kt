package com.flashcards.ui.composables

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.ui.MainColorDark
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.util.Constants
import com.flashcards.util.LevelSystem
import com.flashcards.util.ProgressStore
import com.flashcards.util.daysSince
import com.flashcards.util.lastDays
import kotlin.math.ceil
import kotlin.math.log10
import kotlin.math.pow

/** Chart score: "Known" answers per day, or words newly mastered per day. */
private enum class Score(val key: String, val value: (ProgressStore.DayScore) -> Int) {
    KNOWN("score_known", { it.known }),
    MASTERED("score_mastered", { it.mastered }),
}

private val FooterStripColor = Color(0xFF212121)

/** Range chips: days shown (0 = all days since the first learning day). */
private val RANGES = listOf(7 to "range_7", 30 to "range_30", 0 to "range_all")

/** Badge palette: GER app green (lighter in night mode for contrast), GBR badge blue, USA badge red. */
private fun languageColors(dark: Boolean) = listOf(
    if (dark) MainColorDark else Color(0xFF3C6E4F),
    Color(0xFF3F7FD0),
    Color(0xFFE5533D),
)

/** Progress screen: total score, score type, language filter (legend), stacked bars per day, period summary. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun statsScreen(viewModel: FlashcardViewModel, levelSystem: LevelSystem, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val loc = viewModel.localizationManager
    val prefs by viewModel.userPreferences.collectAsState()
    val colors = languageColors(MaterialTheme.colorScheme.background.luminance() < 0.5f)

    var score by remember { mutableStateOf(Score.KNOWN) }
    var rangeDays by remember { mutableIntStateOf(7) }
    var active by remember { mutableStateOf(listOf(true, true, true)) } // per TITLE_CODES entry
    var selectedDay by remember { mutableStateOf<Int?>(null) }

    val days = remember(rangeDays) {
        if (rangeDays == 0) daysSince(viewModel.firstLearningDay()) else lastDays(rangeDays)
    }
    // scores[day][language]; unknowns kept for the "% correct" summary.
    val scores = remember(days) { days.map { d -> TITLE_CODES.map { (dict, _) -> viewModel.dayScore(d, dict) } } }
    fun sum(lang: Int, pick: (ProgressStore.DayScore) -> Int) = scores.sumOf { day -> day[lang]?.let(pick) ?: 0 }
    fun sumActive(pick: (ProgressStore.DayScore) -> Int) = TITLE_CODES.indices.filter { active[it] }.sumOf { sum(it, pick) }

    val values = scores.map { day -> day.map { it?.let(score.value) ?: 0 } }
    val periodTotal = sumActive(score.value)
    val todayTotal = TITLE_CODES.indices.filter { active[it] }.sumOf { values.last()[it] }
    val known = sumActive { it.known }
    val answered = known + sumActive { it.unknown }
    val correct = if (answered > 0) " · ${known * 100 / answered}% ${loc.getString("correct")}" else ""
    val summary = "${loc.getString("today")}: $todayTotal · ${loc.getString("period")}: $periodTotal$correct"

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Constants.COLOR_FRONT)
                    .statusBarsPadding() // green header continues behind the status bar
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = loc.getString("back"), tint = Color.Black)
                }
                Text(loc.getString("progress_title"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Total score: the badge points, large and readable.
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(loc.getString("total_score"), fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                    Text("${prefs.totalKnownCount}", fontSize = 56.sp, fontWeight = FontWeight.Bold)
                    val level = levelSystem.calculateLevel(prefs.totalKnownCount)
                    Text(
                        "${levelSystem.getTierTitle(level, prefs.language)} · ${levelSystem.getLevelTitle(level, prefs.language)}",
                        fontSize = 14.sp,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Score.entries.forEach { s ->
                        FilterChip(selected = score == s, onClick = { score = s }, label = { Text(loc.getString(s.key)) })
                    }
                }

                // Interactive legend: any combination of languages; each chip shows its period total.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TITLE_CODES.forEachIndexed { i, (_, code) ->
                        FilterChip(
                            selected = active[i],
                            onClick = { active = active.toMutableList().also { it[i] = !it[i] } },
                            label = { Text("$code ${sum(i, score.value)}") },
                            leadingIcon = {
                                Box(
                                    Modifier
                                        .size(10.dp)
                                        .background(if (active[i]) colors[i] else Color.Transparent, CircleShape),
                                )
                            },
                        )
                    }
                }

                stackedBarChart(
                    values = values,
                    active = active,
                    colors = colors,
                    labels = days.map { "${it.substring(8, 10)}.${it.substring(5, 7)}" },
                    selected = selectedDay,
                    onSelect = { selectedDay = it },
                    emptyText = loc.getString("no_data"),
                    description = summary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RANGES.forEach { (n, key) ->
                        FilterChip(
                            selected = rangeDays == n,
                            onClick = { rangeDays = n; selectedDay = null },
                            label = { Text(loc.getString(key)) },
                        )
                    }
                }

                Text(summary, fontSize = 14.sp)
                selectedDay?.takeIf { it in days.indices }?.let { i ->
                    val parts = TITLE_CODES.indices.filter { active[it] }.joinToString(" · ") { "${TITLE_CODES[it].second} ${values[i][it]}" }
                    Text("${days[i].substring(8, 10)}.${days[i].substring(5, 7)}: $parts", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            // Same dark strip as the main footer behind the navigation bar (its icons are light on every screen).
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .background(FooterStripColor)
                    .windowInsetsBottomHeight(WindowInsets.navigationBars),
            )
        }
    }
}

/** Bars per day, stacked by language; tap a bar to select that day. */
@Composable
private fun stackedBarChart(
    values: List<List<Int>>,
    active: List<Boolean>,
    colors: List<Color>,
    labels: List<String>,
    selected: Int?,
    onSelect: (Int?) -> Unit,
    emptyText: String,
    description: String,
    modifier: Modifier,
) {
    val measurer = rememberTextMeasurer()
    val onBackground = MaterialTheme.colorScheme.onBackground
    val gridColor = onBackground.copy(alpha = 0.25f)
    val labelStyle = TextStyle(fontSize = 10.sp, color = onBackground.copy(alpha = 0.7f))
    val totals = values.map { day -> day.indices.sumOf { if (active[it]) day[it] else 0 } }
    val max = niceMax(totals.maxOrNull() ?: 0)
    val labelStep = ceil(values.size / 6.0).toInt().coerceAtLeast(1)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .semantics { contentDescription = description }
                .pointerInput(values.size) {
                    detectTapGestures { pos ->
                        val left = 32.dp.toPx()
                        val i = ((pos.x - left) / ((size.width - left) / values.size)).toInt()
                        onSelect(if (pos.x >= left && i in values.indices) i else null)
                    }
                },
        ) {
            val left = 32.dp.toPx()
            val top = 8.dp.toPx()
            val bottom = size.height - 18.dp.toPx()
            val slot = (size.width - left) / values.size
            val barWidth = (slot * 0.7f).coerceAtLeast(1f)

            listOf(0, max / 2, max).forEach { v ->
                val y = bottom - (bottom - top) * v / max
                drawLine(gridColor, Offset(left, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                val text = measurer.measure("$v", labelStyle)
                drawText(text, topLeft = Offset(left - text.size.width - 4.dp.toPx(), y - text.size.height / 2))
            }

            values.forEachIndexed { i, day ->
                val x = left + i * slot + (slot - barWidth) / 2
                var y = bottom
                day.forEachIndexed { lang, v ->
                    if (active[lang] && v > 0) {
                        val h = (bottom - top) * v / max
                        drawRect(colors[lang], Offset(x, y - h), Size(barWidth, h))
                        y -= h
                    }
                }
                if (i == selected) {
                    drawRect(onBackground, Offset(left + i * slot, top), Size(slot, bottom - top), style = Stroke(1.dp.toPx()))
                }
                if (i % labelStep == 0 || i == values.lastIndex) {
                    val text = measurer.measure(labels[i], labelStyle)
                    val lx = (x + barWidth / 2 - text.size.width / 2).coerceIn(left, size.width - text.size.width)
                    drawText(text, topLeft = Offset(lx, bottom + 2.dp.toPx()))
                }
            }
        }
        if (totals.all { it == 0 }) Text(emptyText, fontSize = 14.sp, color = onBackground.copy(alpha = 0.6f))
    }
}

/** Round the axis maximum up to 10, 20, 30… / 100, 200…; at least 10. */
private fun niceMax(v: Int): Int {
    if (v <= 10) return 10
    val step = 10.0.pow(log10(v.toDouble()).toInt()).toInt()
    return (v + step - 1) / step * step
}
