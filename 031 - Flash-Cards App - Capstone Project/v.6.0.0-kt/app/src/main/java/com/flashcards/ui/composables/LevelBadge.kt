package com.flashcards.ui.composables

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.flashcards.ui.MainColorDark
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
    onClick: () -> Unit,
) {
    val level = levelSystem.calculateLevel(knownCount)
    // Starts at the real level: the app only composes after settings are loaded, so no false flip on launch.
    var displayedLevel by remember { mutableIntStateOf(level) }
    var rotation by remember { mutableFloatStateOf(0f) }

    val animatedRotation by animateFloatAsState(
        targetValue = rotation,
        animationSpec = tween(durationMillis = 400),
        label = "LevelBadgeRotation",
    )

    LaunchedEffect(level) {
        if (level != displayedLevel) {
            rotation += 360f
            delay(200) // swap artwork mid-flip
            displayedLevel = level
        }
    }

    val levelTitle = levelSystem.getLevelTitle(displayedLevel, language)
    val tierTitle = levelSystem.getTierTitle(displayedLevel, language)
    val pointsText = if (displayedLevel == LevelSystem.MAX_LEVEL) {
        loc.getString("level_max")
    } else {
        loc.getString("points_to_next").format(levelSystem.calculatePointsToNextLevel(knownCount))
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Ring = progress towards the next badge, one segment per point; tap opens the collection.
        val level10 = LevelSystem.POINTS_PER_LEVEL
        val filled = if (level == LevelSystem.MAX_LEVEL) level10 else knownCount % level10
        val track = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(172.dp)
                .clickable(onClickLabel = loc.getString("collection_title"), role = Role.Button, onClick = onClick)
                .semantics { stateDescription = pointsText }
                .drawBehind {
                    val stroke = 6.dp.toPx()
                    val sweep = 360f / level10
                    repeat(level10) { i ->
                        drawArc(
                            color = if (i < filled) ringColor(filled) else track,
                            startAngle = -90f + i * sweep + 2f,
                            sweepAngle = sweep - 4f,
                            useCenter = false,
                            topLeft = Offset(stroke / 2, stroke / 2),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(stroke),
                        )
                    }
                },
        ) {
            Image(
                painter = painterResource(BADGES[displayedLevel]),
                contentDescription = levelTitle,
                modifier = Modifier
                    .height(140.dp)
                    .aspectRatio(512f / 600f)
                    .graphicsLayer { rotationY = animatedRotation },
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 8.dp)) {
            if (tierTitle.isNotEmpty()) {
                Text(text = tierTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            // The English name is already drawn into the badge art.
            if (language != "en") {
                Text(text = levelTitle, fontSize = 16.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

/** The last two segments before the next badge turn amber. */
private fun ringColor(filled: Int) = if (filled >= LevelSystem.POINTS_PER_LEVEL - 2) TimeAmber else MainColorDark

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
