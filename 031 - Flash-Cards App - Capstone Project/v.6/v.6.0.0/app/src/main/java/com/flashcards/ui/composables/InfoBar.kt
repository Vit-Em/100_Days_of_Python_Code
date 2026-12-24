package com.flashcards.ui.composables

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.flashcards.ui.viewmodel.FlashcardViewModel
import com.flashcards.util.LocalizationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val FooterColor = Color(0xFF212121)

@Composable
fun infoBar(viewModel: FlashcardViewModel, onOpenStats: () -> Unit) {
    val loc = viewModel.localizationManager
    val view = LocalView.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Surface(modifier = Modifier.fillMaxWidth(), color = FooterColor) {
        Column {
        timeBar(viewModel)
        Row(
            modifier = Modifier
                .navigationBarsPadding() // dark footer continues behind the navigation bar
                .height(64.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                    view.draw(Canvas(bitmap))
                    scope.launch { shareScreenshot(context, bitmap, loc.getString("share_title")) }
                },
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.Gray.copy(alpha = 0.5f), CircleShape)
                    .clip(CircleShape),
            ) {
                Icon(Icons.Filled.Share, contentDescription = loc.getString("share_screenshot"), tint = Color.White)
            }

            // Tapping the stats opens the progress chart.
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClickLabel = loc.getString("show_progress"), role = Role.Button, onClick = onOpenStats),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    clockLine(viewModel.sessionStartTime, loc)
                    statsLines(viewModel, loc)
                }
                Icon(
                    Icons.Filled.KeyboardArrowUp,
                    contentDescription = null, // the row itself is announced as "Show progress"
                    tint = Color.White,
                    modifier = Modifier.width(44.dp),
                )
            }
        }
        }
    }
}

/** Ticks every second; only this line redraws. */
@Composable
private fun clockLine(sessionStart: Long, loc: LocalizationManager) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000 - now % 1000) // align with the wall-clock second
            now = System.currentTimeMillis()
        }
    }
    val format = remember { SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault()) }
    val s = (now - sessionStart) / 1000
    footerText(
        "${format.format(Date(now))} | ${loc.getString("stat_session")}: " +
            "%02d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60),
        bold = true,
    )
}

/** Changes only after a swipe. */
@Composable
private fun statsLines(viewModel: FlashcardViewModel, loc: LocalizationManager) {
    val stats by viewModel.stats.collectAsState()
    footerText("${loc.getString("stat_mrt")}: %.2fs".format(stats.mrt))
    footerText(
        "${loc.getString("stat_viewed")}: ${stats.viewed} | " +
            "${loc.getString("stat_known")}: ${stats.known} | " +
            "${loc.getString("stat_unknown")}: ${stats.unknown}",
    )
}

@Composable
private fun footerText(text: String, bold: Boolean = false) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        maxLines = 1,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    )
}

/** Saves the screenshot in the app cache (phone) and opens the Android share sheet. */
private suspend fun shareScreenshot(context: Context, bitmap: Bitmap, title: String) {
    try {
        val uri = withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "screenshots").apply { mkdirs() }
            dir.listFiles()?.forEach { it.delete() } // keep only the newest one
            val file = File(dir, "flashcards_${System.currentTimeMillis()}.png")
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
        val send = Intent(Intent.ACTION_SEND)
            .setType("image/png")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, title))
    } catch (e: Exception) {
        Log.e("InfoBar", "Screenshot sharing failed", e)
    }
}
