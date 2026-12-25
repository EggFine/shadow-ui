package com.eggfine.shadow.ui

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt

/** Coordinates are measured in tabs. The first and last centers are 0 and count - 1. */
internal class NavigationTrack(val count: Int, private val rtl: Boolean) {
    init { require(count > 0) }

    fun coordinate(x: Float, width: Int): Float {
        val position = x * count / width.coerceAtLeast(1) - .5f
        return if (rtl) count - 1f - position else position
    }

    fun contained(position: Float) = position.coerceIn(0f, count - 1f)

    fun index(position: Float) = contained(position).roundToInt()

    fun visual(position: Float): Float {
        val logical = (contained(position) + .5f) / count
        return if (rtl) 1f - logical else logical
    }

    fun grabOffset(down: Float, center: Float) = if (index(down) == index(center)) down - center else 0f
}

@Stable
internal class NavigationMotion(initial: Int) {
    var center by mutableFloatStateOf(initial.toFloat())
        private set
    var dragging by mutableStateOf(false)
        private set
    var release by mutableIntStateOf(0)
        private set

    fun drag(to: Float) {
        dragging = true
        center = to
    }

    fun finish() {
        dragging = false
        release++
    }

    suspend fun settle(index: Int) {
        if (dragging || center == index.toFloat()) return
        animate(
            initialValue = center, targetValue = index.toFloat(),
            animationSpec = spring(dampingRatio = .83f, stiffness = 565f, visibilityThreshold = .001f),
        ) { value, _ ->
            if (!dragging) center = value
        }
    }
}

/**
 * Observe down before children. Leave taps, accessibility and keyboard activation to
 * selectable. Once a horizontal drag takes over, consume before the child sees up.
 */
internal suspend fun PointerInputScope.trackNavigation(
    motion: NavigationMotion,
    track: NavigationTrack,
    onCommit: (Int) -> Unit,
) {
    val threshold = minOf(viewConfiguration.touchSlop, 3.dp.toPx())
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        if (down.isConsumed) return@awaitEachGesture
        val initial = track.coordinate(down.position.x, size.width)
        val offset = track.grabOffset(initial, motion.center)
        var cancelled = false
        try {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                val dx = abs(pointer.position.x - down.position.x)
                val dy = abs(pointer.position.y - down.position.y)
                if (pointer.isConsumed || event.changes.size > 1 || dy > size.height * 1.15f) cancelled = true
                // A segment may live in a vertically scrolling sheet. Let its parent take this gesture.
                if (!motion.dragging && dy > viewConfiguration.touchSlop && dy > dx) break
                if (cancelled) {
                    pointer.consume()
                    break
                }
                if (motion.dragging || (dx > threshold && dx > dy)) {
                    val raw = track.coordinate(pointer.position.x, size.width)
                    motion.drag(track.contained(raw - offset))
                    pointer.consume()
                    if (!pointer.pressed) onCommit(track.index(motion.center))
                }
                if (!pointer.pressed) break
            }
        } finally {
            if (motion.dragging) motion.finish()
        }
    }
}
