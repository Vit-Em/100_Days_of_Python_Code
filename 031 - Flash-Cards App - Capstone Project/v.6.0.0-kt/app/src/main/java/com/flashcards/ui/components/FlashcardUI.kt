package com.flashcards.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun FlashcardComponent(
    card: Flashcard,
    showForeignFirst: Boolean,
    onFlip: () -> Unit,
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
                detectDragGestures(
                    onDragEnd = {
                        if (offsetX > 300) {
                            onSwipe(true) // Known
                        } else if (offsetX < -300) {
                            onSwipe(false) // Unknown
                        }
                        offsetX = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                    }
                )
            }
            .graphicsLayer {
                translationX = offsetX
            },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .fillMaxHeight(0.6f)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .clickable { onFlip() },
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
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    // Back
                    Text(
                        text = if (showForeignFirst) card.def else card.word,
                        fontSize = 24.sp,
                        modifier = Modifier
                            .graphicsLayer { rotationY = 180f }
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}
