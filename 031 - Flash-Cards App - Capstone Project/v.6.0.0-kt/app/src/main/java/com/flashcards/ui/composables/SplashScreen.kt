package com.flashcards.ui.composables

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.flashcards.util.Constants
import kotlinx.coroutines.delay
import java.io.IOException

@Composable
fun splashScreen(onFinished: () -> Unit) {
    val context = LocalContext.current
    val splashBitmap = remember { loadBitmapFromAsset(context, Constants.ICON_START_SCREEN) }
    
    LaunchedEffect(Unit) {
        delay(2000)
        onFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        if (splashBitmap != null) {
            Image(
                bitmap = splashBitmap,
                contentDescription = "Splash Screen",
                modifier = Modifier.size(200.dp)
            )
        }
    }
}

private fun loadBitmapFromAsset(context: Context, assetName: String): ImageBitmap? {
    return try {
        context.assets.open(assetName).use { inputStream ->
            BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
        }
    } catch (e: IOException) {
        e.printStackTrace()
        null
    }
}
