package com.flashcards.ui.composables

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.flashcards.ui.MainColorLight
import com.flashcards.ui.viewmodel.FlashcardViewModel

val TimeAmber = Color(0xFFF2C14E) // badge yellow: "hurry up" without alarming red

/**
 * Thin bar on the top edge of the footer: time left for the card, shrinking from both ends to the middle
 * (a one-sided bar would look like a swipe hint). Shown for Auto Card Flip and for the Challenge timer.
 */
@Composable
fun timeBar(viewModel: FlashcardViewModel) {
    val prefs by viewModel.userPreferences.collectAsState()
    val serial by viewModel.cardSerial.collectAsState()
    val flipped by viewModel.isFlipped.collectAsState()
    val autoFlip = prefs.autoFlip
    val left = remember { Animatable(1f) }

    // Auto flip times each side; the challenge timer times the card.
    LaunchedEffect(serial, autoFlip && flipped, autoFlip, prefs.challengeTimer, prefs.flipRate) {
        if (!autoFlip && !prefs.challengeTimer) return@LaunchedEffect
        val seconds = if (autoFlip) prefs.flipRate.toDouble() else viewModel.challengeSeconds()
        left.snapTo(1f)
        left.animateTo(0f, tween((seconds * 1000).toInt(), easing = LinearEasing))
    }

    // The height is always reserved, so the screen doesn't jump when the timer is switched.
    Canvas(Modifier.fillMaxWidth().height(4.dp)) {
        if (!autoFlip && !prefs.challengeTimer) return@Canvas
        val width = size.width * left.value // read in the draw phase: no recomposition per frame
        drawRect(
            color = if (left.value > 0.25f) MainColorLight else TimeAmber,
            topLeft = Offset((size.width - width) / 2, 0f),
            size = Size(width, size.height),
        )
    }
}
