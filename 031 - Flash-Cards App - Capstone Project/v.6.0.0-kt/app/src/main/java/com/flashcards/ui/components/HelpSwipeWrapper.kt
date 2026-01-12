package com.flashcards.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange

@Composable
fun helpSwipeWrapper(
    isHelpMode: Boolean,
    onOpenHelp: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(isHelpMode) {
                if (isHelpMode) return@pointerInput

                awaitEachGesture {
                    val down = awaitFirstDown(pass = PointerEventPass.Initial)
                    var totalDragX = 0f
                    
                    horizontalDrag(down.id) { change ->
                        totalDragX += change.positionChange().x
                        if (totalDragX < -50f) {
                            change.consume()
                        }
                    }

                    if (totalDragX < -50f) {
                        onOpenHelp()
                    }
                }
            },
    ) {
        content()
    }
}
