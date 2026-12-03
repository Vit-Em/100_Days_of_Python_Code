package com.flashcards.ui.components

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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.data.model.Flashcard
import com.flashcards.ui.MainColorDark
import com.flashcards.ui.MainColorLight

@Composable
fun flashcardComponent(
    card: Flashcard,
    isFlipped: Boolean,
    showForeignFirst: Boolean,
    onFlip: () -> Unit,
    onSkip: () -> Unit,
    onSwipe: (Boolean) -> Unit,
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    // pointerInput(Unit) lives across recompositions; always call the latest callback.
    val currentOnSwipe by rememberUpdatedState(onSwipe)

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
                detectHorizontalDragGestures(
                    onDragStart = { tracker.resetTracking() },
                    onDragEnd = {
                        // A long drag OR a quick flick counts; slow short drags snap back.
                        val velocity = tracker.calculateVelocity().x
                        when {
                            offsetX > distance || velocity > flingVelocity -> currentOnSwipe(true) // Known
                            offsetX < -distance || velocity < -flingVelocity -> currentOnSwipe(false) // Unknown
                        }
                        offsetX = 0f
                    },
                    onDragCancel = { offsetX = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        tracker.addPosition(change.uptimeMillis, change.position)
                        offsetX += dragAmount
                    },
                )
            }
            .graphicsLayer { translationX = offsetX },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .fillMaxHeight(0.6f)
                .graphicsLayer {
                    rotationY = rotation.value
                    cameraDistance = 12f * density
                }
                // Help text: tap flips, second tap skips without scoring.
                .clickable { if (isFlipped) onSkip() else onFlip() },
            colors = CardDefaults.cardColors(containerColor = if (showBack) MainColorDark else MainColorLight),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                val foreign = showForeignFirst != showBack
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .graphicsLayer { if (showBack) rotationY = 180f } // un-mirror the back side
                        .padding(16.dp),
                ) {
                    Text(
                        text = if (foreign) card.word else card.def,
                        fontSize = if (showBack) 24.sp else 34.sp,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = if (foreign) card.wordPart else card.defPart,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic,
                        color = Color.Black.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}
