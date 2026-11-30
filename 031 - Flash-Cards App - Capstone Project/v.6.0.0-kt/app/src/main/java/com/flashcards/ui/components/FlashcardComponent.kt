package com.flashcards.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.data.model.Flashcard
import com.flashcards.ui.MainColorDark
import com.flashcards.ui.MainColorLight

@Composable
fun flashcardComponent(
    card: Flashcard,
    showForeignFirst: Boolean,
    onFlip: () -> Unit,
    onSkip: () -> Unit,
    onSwipe: (Boolean) -> Unit
) {
    var offsetX by remember { mutableStateOf(0f) }
    
    val rotation by animateFloatAsState(
        targetValue = if (card.isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "FlipAnimation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                val threshold = 100.dp.toPx()
                detectHorizontalDragGestures(
                    onDragEnd = {
                        when {
                            offsetX > threshold -> onSwipe(true) // Known
                            offsetX < -threshold -> onSwipe(false) // Unknown
                        } // shorter drags just snap back
                        offsetX = 0f
                    },
                    onDragCancel = { offsetX = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount
                    },
                )
            }
            .graphicsLayer {
                translationX = offsetX
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .fillMaxHeight(0.6f)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                // Help text: tap flips, second tap skips without scoring.
                .clickable { if (card.isFlipped) onSkip() else onFlip() },
            colors = CardDefaults.cardColors(
                containerColor = if (rotation <= 90f || rotation >= 270f) MainColorLight else MainColorDark
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (rotation <= 90f || rotation >= 270f) {
                    // Front
                    Text(
                        text = if (showForeignFirst) card.word else card.def,
                        fontSize = 34.sp,
                        color = androidx.compose.ui.graphics.Color.Black,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    // Back
                    Text(
                        text = if (showForeignFirst) card.def else card.word,
                        fontSize = 24.sp,
                        color = androidx.compose.ui.graphics.Color.Black,
                        modifier = Modifier
                            .graphicsLayer { rotationY = 180f }
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}
