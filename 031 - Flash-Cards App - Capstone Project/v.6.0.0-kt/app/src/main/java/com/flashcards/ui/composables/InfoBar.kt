package com.flashcards.ui.composables

import android.graphics.Bitmap
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flashcards.data.model.SessionStats
import com.flashcards.ui.viewmodel.FlashcardViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun infoBar(
    stats: SessionStats,
    view: View,
    viewModel: FlashcardViewModel,
    onScreenshot: (Bitmap) -> Unit,
) {
    var currentTime by remember { mutableStateOf(Date()) }
    var sessionTime by remember { mutableStateOf(viewModel.getSessionTime()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Date()
            sessionTime = viewModel.getSessionTime()
            delay(1000)
        }
    }

    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(64.dp),
        color = Color(0xFF212121), // Dark Footer
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = {
                    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(bitmap)
                    view.draw(canvas)
                    onScreenshot(bitmap)
                },
                modifier =
                    Modifier
                        .size(44.dp)
                        .background(Color.Gray.copy(alpha = 0.5f), CircleShape)
                        .clip(CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Filled.AddAPhoto,
                    contentDescription = "Screenshot",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }

            val dateFormat = SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault())

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text =
                        "${dateFormat.format(currentTime)} | Session: $sessionTime | " +
                            "${viewModel.localizationManager.getString("stat_mrt")}: %.2fs".format(stats.mrt),
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text =
                        "${viewModel.localizationManager.getString("stat_viewed")}: ${stats.viewed} | " +
                            "${viewModel.localizationManager.getString("stat_known")}: ${stats.known} | " +
                            "${viewModel.localizationManager.getString("stat_unknown")}: ${stats.unknown}",
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(modifier = Modifier.width(44.dp)) // Balance the icon
        }
    }
}
