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
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WorkspacePremium

@Composable
fun levelBadge(knownCount: Int, levelSystem: LevelSystem, language: String) {
    val level = levelSystem.calculateLevel(knownCount)
    val levelTitle = levelSystem.getLevelTitle(level)
    val tierTitle = levelSystem.getTierTitle(level)
    val pointsToNext = levelSystem.calculatePointsToNextLevel(knownCount)
    
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Badge Icon instead of circle
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(120.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = "Badge",
                modifier = Modifier.fillMaxSize(),
                tint = Constants.COLOR_FRONT
            )
            Text(
                text = "$level",
                fontSize = 32.sp, // Reduced slightly to fit inside icon
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 10.dp) // Adjust based on icon shape
            )
        }
        
        // Combined text below: Tier \n Level \n Points
        val pointsText = if (level == 100) "Max Level" else "$pointsToNext pts to next level"
        
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 8.dp)) {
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
                text = "$levelTitle\n$pointsText",
                fontSize = 16.sp,
                color = Color.Black,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }
    }
}
