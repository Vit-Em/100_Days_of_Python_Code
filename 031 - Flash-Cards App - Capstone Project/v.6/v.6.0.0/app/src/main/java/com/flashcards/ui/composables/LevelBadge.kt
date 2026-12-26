package com.flashcards.ui.composables

import com.flashcards.ui.LatoBlack
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.flashcards.ui.BadgeOutline
import com.flashcards.ui.MainColorLight
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.mobile.R
import com.flashcards.util.LevelSystem
import com.flashcards.util.LocalizationManager
import kotlinx.coroutines.delay

@Composable
fun levelBadge(
    knownCount: Int,
    levelSystem: LevelSystem,
    loc: LocalizationManager,
    language: String,
    unlocked: Int,
    onExam: () -> Unit,
    onClick: () -> Unit,
    onBack: (() -> Unit)? = null, // set while a game runs: a text button back to the main screen
    backEnabled: Boolean = true, // during a game the OK button is inactive; it works on the result screen
    compact: Boolean = false, // the keyboard is open: only the OK button stays, the badge and its titles are hidden
    dictKey: String = "", // the dictionary of the card on the screen: another dictionary changes the badge without a flip or a pulse
) {
    // The points are always counted; the shown level stops until the exam (a game) of the next level is passed.
    val level = levelSystem.calculateLevel(knownCount, unlocked)
    val examReady = LevelSystem.examReady(knownCount, unlocked)
    // Starts at the real level: the app only composes after settings are loaded, so no false flip on launch.
    var displayedLevel by remember { mutableIntStateOf(level) }
    var rotation by remember { mutableFloatStateOf(0f) }

    val animatedRotation by animateFloatAsState(
        targetValue = rotation,
        animationSpec = tween(durationMillis = 400),
        label = "LevelBadgeRotation",
    )

    var shownDict by remember { mutableStateOf(dictKey) }
    LaunchedEffect(level, dictKey) {
        if (dictKey != shownDict) {
            shownDict = dictKey // another dictionary has its own level: the badge just shows it
            displayedLevel = level
        } else if (level != displayedLevel) {
            rotation += 360f
            delay(200) // swap artwork mid-flip
            displayedLevel = level
        }
    }

    val levelTitle = levelSystem.getLevelTitle(displayedLevel, language)
    val tierTitle = levelSystem.getTierTitle(displayedLevel, language)
    val pointsText = when {
        examReady -> loc.getString("exam_ready")
        displayedLevel == LevelSystem.MAX_LEVEL -> loc.getString("level_max")
        else -> loc.getString("points_to_next").format(levelSystem.calculatePointsToNextLevel(knownCount, unlocked))
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Arc on the badge's outer border = progress towards the next badge; tap opens the collection.
        val points = LevelSystem.POINTS_PER_LEVEL
        val filled = if (level == LevelSystem.MAX_LEVEL || examReady) points else knownCount % points
        // Springs forward on every new point...
        val progress = animateFloatAsState(
            targetValue = filled / points.toFloat(),
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
            label = "LevelProgress",
        )
        // ...and pulses once.
        val pulse = remember { Animatable(0f) }
        var shownCount by remember { mutableIntStateOf(knownCount) }
        var pulseDict by remember { mutableStateOf(dictKey) }
        LaunchedEffect(knownCount, dictKey) {
            if (dictKey != pulseDict) {
                pulseDict = dictKey
                shownCount = knownCount // no pulse for a dictionary switch
            } else if (knownCount != shownCount) {
                shownCount = knownCount
                pulse.snapTo(1f)
                pulse.animateTo(0f, tween(500))
            }
        }
        if (!compact) Image(
            painter = painterResource(BADGES[displayedLevel]),
            contentDescription = levelTitle,
            modifier = Modifier
                .height(if (onBack != null) 110.dp else 150.dp) // smaller while a game runs: more room for the game
                .aspectRatio(512f / 525f)
                .clickable(onClickLabel = loc.getString("collection_title"), role = Role.Button, onClick = onClick)
                .semantics { stateDescription = pointsText }
                .graphicsLayer { rotationY = animatedRotation } // the arc flips with the badge
                .drawWithContent {
                    drawContent()
                    levelArc(progress.value.coerceIn(0f, 1f), pulse.value, ringColor(filled))
                },
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 8.dp)) {
            // The art carries no text: the name is ordinary Text in every language, in the font of the level number.
            if (!compact) {
                Text(
                    text = levelTitle.substringBefore(" (").uppercase(),
                    fontFamily = LatoBlack, fontWeight = FontWeight.Black, fontSize = 14.sp, textAlign = TextAlign.Center,
                )
            }
            if (!compact && tierTitle.isNotEmpty()) {
                Text(text = tierTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            if (onBack != null) {
                TextButton(onClick = onBack, enabled = backEnabled) { Text(loc.getString("btn_ok"), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            } else if (examReady) {
                Text(loc.getString("training_no_points"), fontSize = 12.sp, textAlign = TextAlign.Center, color = Color.Gray)
                TextButton(onClick = onExam) { Text(loc.getString("exam_ready"), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

/** The last two points before the next badge turn amber. */
private fun ringColor(filled: Int) = if (filled >= LevelSystem.POINTS_PER_LEVEL - 2) TimeAmber else MainColorLight

/**
 * Drawn over the badge's outer border, in the artwork's own units (viewBox 512x600: circle centre
 * 256/290, border between radius 200 and 218). The level number sits on top of the circle, so the arc
 * starts right of it and ends left of it.
 */
private fun DrawScope.levelArc(progress: Float, pulse: Float, color: Color) {
    val unit = size.width / 512f
    val center = Offset(256 * unit, 290 * unit)
    val radius = 209 * unit
    val stroke = 24 * unit * (1f + 0.5f * pulse)
    val start = -90f + NUMBER_GAP
    val full = 360f - 2 * NUMBER_GAP
    fun arc(sweep: Float, arcColor: Color, width: Float) = drawArc(
        color = arcColor,
        startAngle = start,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(2 * radius, 2 * radius),
        style = Stroke(width, cap = StrokeCap.Round),
    )
    arc(full, ArcTrack, stroke) // dark groove: readable on every badge colour, Day and Night
    if (progress <= 0f) return
    arc(full * progress, color, stroke * 0.7f)
    val end = Math.toRadians((start + full * progress).toDouble())
    val head = Offset(center.x + radius * cos(end).toFloat(), center.y + radius * sin(end).toFloat())
    drawCircle(color.copy(alpha = 0.35f), radius = stroke * (0.8f + pulse), center = head) // glow
    drawCircle(Color.White, radius = stroke * 0.3f, center = head)
}

private val ArcTrack = BadgeOutline // the badges' outline colour (guide 383B3E)
private const val NUMBER_GAP = 19f // degrees on each side of the level number

/** Badge artwork per level; index == level (0..100). Source: materials/img_assets/Badges. */
internal val BADGES = intArrayOf(
    R.drawable.badge_000_tabula_rasa, R.drawable.badge_001_silent_observer, R.drawable.badge_002_babbler,
    R.drawable.badge_003_sound_mimic, R.drawable.badge_004_parrot, R.drawable.badge_005_word_spotter,
    R.drawable.badge_006_syllable_shaper, R.drawable.badge_007_listener, R.drawable.badge_008_repeater,
    R.drawable.badge_009_vocab_novice, R.drawable.badge_010_tourist, R.drawable.badge_011_backpacker,
    R.drawable.badge_012_sign_reader, R.drawable.badge_013_menu_decipherer, R.drawable.badge_014_direction_asker,
    R.drawable.badge_015_greeter, R.drawable.badge_016_basic_buyer, R.drawable.badge_017_pocket_phrasebook,
    R.drawable.badge_018_slow_speaker, R.drawable.badge_019_sentence_builder, R.drawable.badge_020_language_pupil,
    R.drawable.badge_021_note_taker, R.drawable.badge_022_flashcard_flipper, R.drawable.badge_023_grammar_grasper,
    R.drawable.badge_024_verb_conjugator, R.drawable.badge_025_tense_traveler, R.drawable.badge_026_homework_hero,
    R.drawable.badge_027_quiz_master, R.drawable.badge_028_exam_passer, R.drawable.badge_029_diligent_scholar,
    R.drawable.badge_030_chatterbox, R.drawable.badge_031_small_talker, R.drawable.badge_032_ice_breaker,
    R.drawable.badge_033_storyteller, R.drawable.badge_034_joke_teller, R.drawable.badge_035_slang_slinger,
    R.drawable.badge_036_casual_debater, R.drawable.badge_037_social_butterfly, R.drawable.badge_038_fluent_friend,
    R.drawable.badge_039_party_polyglot, R.drawable.badge_040_interpreter, R.drawable.badge_041_translator,
    R.drawable.badge_042_negotiator, R.drawable.badge_043_diplomat, R.drawable.badge_044_envoy,
    R.drawable.badge_045_correspondent, R.drawable.badge_046_journalist, R.drawable.badge_047_technical_writer,
    R.drawable.badge_048_contract_reader, R.drawable.badge_049_business_voice, R.drawable.badge_050_poet,
    R.drawable.badge_051_bard, R.drawable.badge_052_lyricist, R.drawable.badge_053_novelist,
    R.drawable.badge_054_playwright, R.drawable.badge_055_dramatist, R.drawable.badge_056_actor,
    R.drawable.badge_057_orator, R.drawable.badge_058_rhetorician, R.drawable.badge_059_wordsmith,
    R.drawable.badge_060_local, R.drawable.badge_061_native_impostor, R.drawable.badge_062_accent_master,
    R.drawable.badge_063_dialect_detective, R.drawable.badge_064_cultural_insider, R.drawable.badge_065_idiom_expert,
    R.drawable.badge_066_pun_master, R.drawable.badge_067_sarcasm_detector, R.drawable.badge_068_subtext_reader,
    R.drawable.badge_069_mind_reader, R.drawable.badge_070_analyst, R.drawable.badge_071_critic,
    R.drawable.badge_072_editor, R.drawable.badge_073_proofreader, R.drawable.badge_074_publisher,
    R.drawable.badge_075_researcher, R.drawable.badge_076_theorist, R.drawable.badge_077_philosopher,
    R.drawable.badge_078_historian, R.drawable.badge_079_archivist, R.drawable.badge_080_tutor,
    R.drawable.badge_081_teacher, R.drawable.badge_082_instructor, R.drawable.badge_083_mentor,
    R.drawable.badge_084_guide, R.drawable.badge_085_guru, R.drawable.badge_086_elder,
    R.drawable.badge_087_oracle, R.drawable.badge_088_seer, R.drawable.badge_089_prophet,
    R.drawable.badge_090_lexicographer, R.drawable.badge_091_etymologist, R.drawable.badge_092_phonologist,
    R.drawable.badge_093_semanticist, R.drawable.badge_094_syntactician, R.drawable.badge_095_grammarian,
    R.drawable.badge_096_morphologist, R.drawable.badge_097_polyglot, R.drawable.badge_098_hyperpolyglot,
    R.drawable.badge_099_architect_of_words, R.drawable.badge_100_professor_of_linguistics,
)
