package com.flashcards.ui.composables

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.util.Constants
import com.flashcards.util.LevelSystem
import kotlinx.coroutines.delay

@Composable
fun levelBadge(knownCount: Int, levelSystem: LevelSystem, language: String) {
    val level = levelSystem.calculateLevel(knownCount)
    var previousLevel by remember { mutableStateOf(level) }
    var rotation by remember { mutableStateOf(0f) }

    val animatedRotation by animateFloatAsState(
        targetValue = rotation,
        animationSpec = tween(durationMillis = 400),
        label = "LevelBadgeRotation"
    )

    var displayedLevel by remember { mutableStateOf(level) }

    LaunchedEffect(level) {
        if (level != previousLevel) {
            rotation += 360f
            delay(200) // Delay for text to change mid-flip
            displayedLevel = level
            previousLevel = level
        }
    }

    val levelTitle = levelSystem.getLevelTitle(displayedLevel, language)
    val tierTitle = levelSystem.getTierTitle(displayedLevel, language)
    val pointsToNext = levelSystem.calculatePointsToNextLevel(knownCount)
    val pointsText = if (displayedLevel == 100) "Max Level" else "$pointsToNext pts to next level"

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(120.dp)
                .graphicsLayer { rotationY = animatedRotation }
                .background(Constants.COLOR_BACK, CircleShape)
        ) {
            Text(
                text = "$displayedLevel",
                fontSize = 48.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 12.dp)) {
            if (tierTitle.isNotEmpty()) {
                Text(
                    text = tierTitle,
                    fontSize = 18.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
            Text(
                text = levelTitle,
                fontSize = 16.sp,
                color = Color.Black,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
            Text(
                text = pointsText,
                fontSize = 16.sp,
                color = Color.Black,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }
    }
}
