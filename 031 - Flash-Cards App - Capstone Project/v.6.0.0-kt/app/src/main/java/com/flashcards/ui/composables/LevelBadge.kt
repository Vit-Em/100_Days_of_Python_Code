package com.flashcards.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.util.Constants
import com.flashcards.util.LevelSystem

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.text.font.FontWeight

@Composable
fun levelBadge(knownCount: Int, levelSystem: LevelSystem, language: String) {
    val level = levelSystem.calculateLevel(knownCount)
    val levelTitle = levelSystem.getLevelTitle(level)
    val tierTitle = levelSystem.getTierTitle(level)
    val pointsToNext = levelSystem.calculatePointsToNextLevel(knownCount)
    
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Round placeholder for badge
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(120.dp)
                .background(Constants.COLOR_FRONT, CircleShape)
        ) {
            Text(
                text = "$level",
                fontSize = 48.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }
        
        // Combined text below: Tier \n Level \n Points
        val pointsText = if (level == 100) "Max Level" else "$pointsToNext pts to next level"
        val combinedText = buildString {
            if (tierTitle.isNotEmpty()) append("$tierTitle\n")
            append("$levelTitle\n")
            append(pointsText)
        }
        
        Text(
            text = combinedText,
            fontSize = 18.sp,
            color = Color.Black, // Black text on white background
            textAlign = TextAlign.Center,
            lineHeight = 26.sp,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
