package com.eggfine.shadow.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/** The thumb travels between the two cap centers, independent of touch padding. */
internal class SwitchTrack(private val rtl: Boolean) {
    fun visual(value: Float): Float = if (rtl) 1f - value else value

    fun drag(start: Float, dx: Float, travel: Float): Float {
        val delta = if (travel > 0f) dx / travel else 0f
        return (start + if (rtl) -delta else delta).coerceIn(0f, 1f)
    }

    fun target(position: Float, checked: Boolean): Boolean =
        if (position == .5f) checked else position > .5f
}

/** Only take over the row tap once a horizontal thumb drag wins against scrolling. */
internal suspend fun PointerInputScope.dragSwitch(
    motion: NavigationMotion,
    track: SwitchTrack,
    onRelease: (Float) -> Unit,
) {
    val slop = minOf(viewConfiguration.touchSlop, 3.dp.toPx())
    val travel = (SwitchWidth - SwitchHeight).toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        if (down.isConsumed) return@awaitEachGesture
        val start = motion.center
        try {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val move = event.changes.singleOrNull()?.takeIf { it.id == down.id } ?: break
                if (move.isConsumed) break
                val delta = move.position - down.position
                if (!motion.dragging && abs(delta.y) > slop && abs(delta.y) > abs(delta.x)) break
                if (motion.dragging || abs(delta.x) > slop) {
                    move.consume()
                    if (abs(delta.y) > size.height) break
                    motion.drag(track.drag(start, delta.x, travel))
                    if (!move.pressed) onRelease(motion.center)
                }
                if (!move.pressed) break
            }
        } finally {
            if (motion.dragging) motion.finish()
        }
    }
}

internal val SwitchWidth = 50.dp
internal val SwitchHeight = 30.dp
