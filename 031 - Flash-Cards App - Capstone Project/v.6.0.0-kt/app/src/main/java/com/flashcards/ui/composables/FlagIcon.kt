package com.flashcards.ui.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun flagIcon(
    bitmap: ImageBitmap?,
    active: Boolean,
    onClick: () -> Unit,
    size: Dp = 48.dp,
) {
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            modifier =
                Modifier
                    .size(size)
                    .clip(CircleShape)
                    .clickable(onClick = onClick)
                    .alpha(if (active) 1f else 0.5f),
        )
    }
}
