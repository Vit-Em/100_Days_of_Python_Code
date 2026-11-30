package com.flashcards.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput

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
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.first()

                    if (event.type == PointerEventType.Press) {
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
                            } else if (event.type == PointerEventType.Release) {
                                // Help swipe is usually Right-to-Left (Swipe Left) inside the drawer
                                if (totalDragX < -150f) {
                                    onOpenHelp()
                                }
                                break
                            }
                            
                            if (moveChange.isConsumed && !captured) break
                        }
                    }
                }
            },
    ) {
        content()
    }
}