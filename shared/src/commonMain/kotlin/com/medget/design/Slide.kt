package com.medget.design

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.ui.semantics.role

/**
 * Drag the white thumb past 85% of the track to confirm; short of that it glides home. The label
 * fades as the thumb covers it and a lighter trail follows the thumb. Changing [resetKey] sends a
 * finished slide back to the start (e.g. when placing the order failed). While [busy] the thumb
 * stays at the end and spins.
 */
@Composable
fun SlideToConfirm(
    label: String,
    description: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    resetKey: Int = 0,
    busy: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    var x by remember { mutableFloatStateOf(0f) }
    var maxX by remember { mutableFloatStateOf(1f) }
    var done by remember { mutableStateOf(false) }
    val firstKey = remember { resetKey }
    LaunchedEffect(resetKey) {
        if (resetKey == firstKey) return@LaunchedEffect
        done = false
        animate(x, 0f, animationSpec = tween(420, easing = Ease.Smooth)) { v, _ -> x = v }
    }
    val thumbPx = with(density) { 56.dp.toPx() }
    val labelFadePx = with(density) { 150.dp.toPx() }
    fun finish() {
        if (done || busy) return
        done = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            animate(x, maxX, animationSpec = tween(220, easing = Ease.Smooth)) { v, _ -> x = v }
            delay(200)
            onConfirm()
        }
    }
    val drag = rememberDraggableState { d -> if (!done && !busy) x = (x + d).coerceIn(0f, maxX) }
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier
            .fillMaxWidth()
            .height(64.dp)
            .shadows(shape, listOf(Elevation(16.dp, 30.dp, (-16).dp, Color(0xB31F4FE0))))
            .clip(shape)
            .background(Grad.Blue)
            .onSizeChanged { maxX = it.width - with(density) { 64.dp.toPx() } }
            .draggable(
                state = drag,
                orientation = Orientation.Horizontal,
                onDragStopped = {
                    scope.launch {
                        if (x >= maxX * 0.85f) finish()
                        else animate(x, 0f, animationSpec = tween(420, easing = Ease.Smooth)) { v, _ -> x = v }
                    }
                },
            )
            .drawBehind {
                drawRoundRect(Color.White.copy(alpha = 0.2f), size = Size(x + thumbPx + 4.dp.toPx(), size.height), cornerRadius = CornerRadius(size.height / 2))
            }
            .sweep(alpha = 0.18f, periodMs = 3200, delayMs = 900)
            .semantics(mergeDescendants = true) {
                contentDescription = description
                role = Role.Button
                onClick { finish(); true }
            },
    ) {
        Box(
            Modifier.matchParentSize().padding(start = 56.dp).graphicsLayer { alpha = (1f - x / labelFadePx).coerceIn(0f, 1f) },
            contentAlignment = Alignment.Center,
        ) { Txt(label, ui(16f, 800, Color.White), maxLines = 1, fit = true) }
        Box(
            Modifier
                .offset { IntOffset((4.dp.toPx() + x).roundToInt(), 4.dp.roundToPx()) }
                .size(56.dp)
                .background(Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (busy) Spinner(24.dp, Palette.Blue) else Icon(Icons.ArrowRight, 24.dp, Palette.Blue, 2.4f)
        }
    }
}
