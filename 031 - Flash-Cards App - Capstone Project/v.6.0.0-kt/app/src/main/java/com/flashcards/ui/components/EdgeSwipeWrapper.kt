package com.flashcards.ui.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun edgeSwipeWrapper(
    onCloseApp: () -> Unit,
    onOpenSettings: () -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    var containerWidth by remember { mutableStateOf(0.dp) }

    val edgeThreshold = 40.dp
    val dragThreshold = 100.dp
    var isLeftEdgeSwipe by remember { mutableStateOf(false) }
    var isRightEdgeSwipe by remember { mutableStateOf(false) }
    var dragTotal by remember { mutableStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged {
                containerWidth = with(density) { it.width.toDp() }
            }
            .pointerInput(containerWidth) {
                if (containerWidth == 0.dp) return@pointerInput // Don't detect gestures until we have a width

                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        dragTotal = 0f
                        val x = with(density) { offset.x.toDp() }
                        isLeftEdgeSwipe = x < edgeThreshold
                        isRightEdgeSwipe = x > (containerWidth - edgeThreshold)
                    },
                    onDragEnd = {
                        if (isLeftEdgeSwipe && dragTotal > dragThreshold.toPx()) {
                            onCloseApp()
                        } else if (isRightEdgeSwipe && dragTotal < -dragThreshold.toPx()) {
                            onOpenSettings()
                        }
                        isLeftEdgeSwipe = false
                        isRightEdgeSwipe = false
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        dragTotal += dragAmount
                    },
                )
            },
    ) {
        content()
    }
}
