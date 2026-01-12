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

@Composable
fun levelBadge(knownCount: Int, levelSystem: LevelSystem, language: String) {
    val level = levelSystem.calculateLevel(knownCount)
    val levelTitle = levelSystem.getLevelTitle(level)
    val tierTitle = levelSystem.getTierTitle(level)
    
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (tierTitle.isNotEmpty()) {
            Text(tierTitle, fontSize = 10.sp, color = Color.Black.copy(alpha = 0.7f))
        }
        
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .background(Constants.COLOR_BACK, CircleShape)
        ) {
            Text(
                text = "$level",
                fontSize = 24.sp,
                color = Color.Black
            )
        }
        Text(levelTitle, fontSize = 14.sp, color = Color.Black, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
    }
}
