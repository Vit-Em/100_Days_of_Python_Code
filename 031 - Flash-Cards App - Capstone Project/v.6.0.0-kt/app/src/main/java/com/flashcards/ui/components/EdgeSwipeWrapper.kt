package com.flashcards.ui.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun edgeSwipeWrapper(
    onCloseApp: () -> Unit,
    onOpenSettings: () -> Unit,
    edgeThreshold: Dp = 80.dp,
    dragThreshold: Dp = 100.dp,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    var containerWidthPx by remember { mutableStateOf(0f) }
    val edgeThresholdPx = with(density) { edgeThreshold.toPx() }
    val dragThresholdPx = with(density) { dragThreshold.toPx() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .onSizeChanged { containerWidthPx = it.width.toFloat() }
            .pointerInput(containerWidthPx) {
                if (containerWidthPx <= 0f) return@pointerInput

                awaitEachGesture {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.first()

                    if (event.type == PointerEventType.Press) {
                        val startX = change.position.x
                        val isLeftEdge = startX < edgeThresholdPx
                        val isRightEdge = startX > (containerWidthPx - edgeThresholdPx)

                        if (isLeftEdge || isRightEdge) {
                            var totalDragX = 0f
                            var captured = false

                            while (true) {
                                val moveEvent = awaitPointerEvent(PointerEventPass.Initial)
                                val moveChange = moveEvent.changes.first()

                                if (moveEvent.type == PointerEventType.Move) {
                                    val delta = moveChange.position.x - moveChange.previousPosition.x
                                    totalDragX += delta

                                    if (Math.abs(totalDragX) > 20f) {
                                        captured = true
                                    }

                                    if (captured) {
                                        moveChange.consume()
                                    }
                                } else if (moveEvent.type == PointerEventType.Release) {
                                    // Swapped mapping to match standard UX
                                    if (isLeftEdge && totalDragX > dragThresholdPx) {
                                        // Left -> Right: Open Settings
                                        onOpenSettings()
                                    } else if (isRightEdge && totalDragX < -dragThresholdPx) {
                                        // Right -> Left: Close App
                                        onCloseApp()
                                    }
                                    break
                                }

                                if (moveChange.isConsumed && !captured) break
                            }
                        }
                    }
                }
            },
    ) {
        content()
    }
}
