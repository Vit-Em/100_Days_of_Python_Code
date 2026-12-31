package com.flashcards.ui.components

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.data.model.Flashcard
import com.flashcards.util.CardBack
import com.flashcards.util.CardGestures
import kotlin.math.abs
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.BorderStroke
import com.flashcards.ui.answerRight
import com.flashcards.ui.answerWrong

/**
 * The card's own shadow, only recoloured (the card itself has no shadow any more): from the middle of the card to the left it is
 * red, from the middle to the right green. Muted at rest; the side of the drag gets stronger. Two half-card shapes cast the two
 * halves. Put it BEFORE the card in the same Box.
 */
@Composable
fun swipeShadows(offset: () -> Float, reach: Float) {
    val wrong = answerWrong()
    val right = answerRight()
    Box(Modifier.fillMaxWidth(0.8f).fillMaxHeight(0.6f)) {
        for (side in listOf(-1f, 1f)) {
            Box(
                Modifier
                    .align(if (side < 0f) Alignment.CenterStart else Alignment.CenterEnd)
                    .fillMaxWidth(0.5f)
                    .fillMaxHeight()
                    .graphicsLayer {
                        val p = (side * offset() / reach).coerceIn(0f, 1f)
                        val color = (if (side < 0f) wrong else right).copy(alpha = 0.7f + 0.3f * p)
                        shadowElevation = 10.dp.toPx()
                        // Outer corners round like the card's, the corners at the middle straight.
                        shape = if (side < 0f) RoundedCornerShape(12.dp, 0.dp, 0.dp, 12.dp) else RoundedCornerShape(0.dp, 12.dp, 12.dp, 0.dp)
                        clip = false
                        ambientShadowColor = color
                        spotShadowColor = color
                    },
            )
        }
    }
}

/** A short buzz on the swipe threshold. MIUI ignores view haptics, so the Vibrator is used (needs VIBRATE); the app setting still rules. */
@Composable
fun rememberTick(enabled: Boolean): () -> Unit {
    val context = LocalContext.current
    val on by rememberUpdatedState(enabled)
    val vibrator = remember(context) { context.getSystemService(Vibrator::class.java) }
    return remember(vibrator) {
        {
            if (on && vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= 26) vibrator.vibrate(VibrationEffect.createOneShot(20L, VibrationEffect.DEFAULT_AMPLITUDE))
                else @Suppress("DEPRECATION") vibrator.vibrate(20L)
            }
        }
    }
}

@Composable
fun flashcardComponent(
    card: Flashcard,
    isFlipped: Boolean,
    showForeignFirst: Boolean,
    onFlip: () -> Unit,
    onSkip: () -> Unit,
    onSwipe: (Boolean) -> Unit,
    haptics: Boolean = true,
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    val tick = rememberTick(haptics)
    val reach = with(LocalDensity.current) { 160.dp.toPx() }
    // pointerInput(Unit) lives across recompositions; always call the latest callback.
    val currentOnSwipe by rememberUpdatedState(onSwipe)
    // The rule lives in CardGestures (tested); read the latest side inside the long-lived pointerInput.
    val swipeAnswers by rememberUpdatedState(CardGestures.swipeAnswers(isFlipped))

    // Read only in the draw phase (graphicsLayer) -> the flip animates without recomposing.
    val rotation = animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "FlipAnimation",
    )
    // Front/back switches once per flip (at 90°), not on every animation frame.
    val showBack by remember { derivedStateOf { rotation.value > 90f } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                val distance = 72.dp.toPx()
                val flingVelocity = 600.dp.toPx() // per second
                val tracker = VelocityTracker()
                var crossed = false // one short tick per swipe, when the threshold is passed
                detectHorizontalDragGestures(
                    onDragStart = {
                        tracker.resetTracking()
                        crossed = false
                    },
                    onDragEnd = {
                        // A long drag OR a quick flick counts; slow short drags snap back.
                        val velocity = tracker.calculateVelocity().x
                        if (swipeAnswers) when {
                            offsetX > distance || velocity > flingVelocity -> currentOnSwipe(true) // Known
                            offsetX < -distance || velocity < -flingVelocity -> currentOnSwipe(false) // Unknown
                        }
                        offsetX = 0f
                    },
                    onDragCancel = { offsetX = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        if (!swipeAnswers) return@detectHorizontalDragGestures
                        change.consume()
                        tracker.addPosition(change.uptimeMillis, change.position)
                        offsetX += dragAmount
                        val past = abs(offsetX) > distance
                        if (past && !crossed) tick()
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
                .fillMaxHeight(0.6f)
                .graphicsLayer {
                    rotationY = rotation.value
                    cameraDistance = 12f * density
                }
                // Help text: tap flips, second tap skips without scoring.
                .clickable { if (CardGestures.tap(isFlipped) == CardGestures.Tap.SKIP) onSkip() else onFlip() },
            colors = CardDefaults.cardColors(containerColor = if (showBack) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), // the shadow comes from swipeShadows
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                val foreign = showForeignFirst != showBack
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .graphicsLayer { if (showBack) rotationY = 180f } // un-mirror the back side
                        .padding(16.dp),
                ) {
                    // The back of an acronym or abbreviation: the full name, and the full Russian translation under it in the same font (A40).
                    val lines = if (showBack) CardBack.lines(card.word, card.def, card.expansion, foreign) else listOf(if (foreign) card.word else card.def)
                    lines.forEachIndexed { i, line ->
                        Text(
                            text = line,
                            fontSize = if (showBack) 24.sp else 34.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = if (i > 0) 6.dp else 0.dp),
                        )
                    }
                    Text(
                        text = if (foreign) card.wordPart else card.defPart,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}
