package com.flashcards.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color

@Composable
fun edgeSwipeWrapper(
    onCloseApp: () -> Unit,
    onOpenSettings: () -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    var containerWidthPx by remember { mutableStateOf(0f) }
    val edgeThresholdPx = with(density) { 80.dp.toPx() }
    val dragThresholdPx = with(density) { 100.dp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent) // Ensure it hit-tests
            .onSizeChanged { containerWidthPx = it.width.toFloat() }
            .pointerInput(containerWidthPx) {
                if (containerWidthPx <= 0f) return@pointerInput

                awaitEachGesture {
                    val down = awaitFirstDown(pass = PointerEventPass.Initial)
                    val startX = down.position.x
                    
                    val isLeftEdge = startX < edgeThresholdPx
                    val isRightEdge = startX > (containerWidthPx - edgeThresholdPx)

                    if (isLeftEdge || isRightEdge) {
                        Log.d("EdgeSwipe", "Edge detected at $startX. Left: $isLeftEdge, Right: $isRightEdge")
                        var totalDragX = 0f
                        var captured = false
                        val pointerId = down.id

                        // Track the drag
                        horizontalDrag(pointerId) { change ->
                            totalDragX += change.positionChange().x
                            
                            // If we've dragged enough, we "capture" the gesture to prevent children from reacting
                            if (Math.abs(totalDragX) > 20f) {
                                if (!captured) Log.d("EdgeSwipe", "Gesture captured. Drag: $totalDragX")
                                captured = true
                            }
                            
                            if (captured) {
                                change.consume()
                            }
                        }

                        Log.d("EdgeSwipe", "Drag ended. Total X: $totalDragX")
                        // On drag end, check if we met the full threshold
                        if (isLeftEdge && totalDragX > dragThresholdPx) {
                            Log.d("EdgeSwipe", "Triggering Close App")
                            onCloseApp()
                        } else if (isRightEdge && totalDragX < -dragThresholdPx) {
                            Log.d("EdgeSwipe", "Triggering Open Settings")
                            onOpenSettings()
                        }
                    }
                }
            },
    ) {
        content()
    }
}