package com.eggfine.shadow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp

/** The centre is decorative. Include the meaning of the fraction in [description]. */
@Composable
fun ShadowProgressRing(
    progress: Float,
    description: String,
    modifier: Modifier = Modifier,
    center: @Composable BoxScope.() -> Unit = {},
) {
    val target = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f
    val fraction by animateFloatAsState(target, tween(320), label = "Progress ring")
    val colors = Shadow.colors
    Box(
        modifier.size(64.dp).clearAndSetSemantics {
            contentDescription = description
            progressBarRangeInfo = ProgressBarRangeInfo(target, 0f..1f)
        },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val diameter = size.minDimension
            if (diameter <= 0f) return@Canvas
            val width = (diameter * .09375f).coerceAtMost(10.dp.toPx())
            val radius = (diameter - width) / 2f
            val track = lerp(colors.surface, colors.accent, .13f)
            drawCircle(track, radius, style = Stroke(width))
            if (fraction > 0f) {
                val paint = Brush.verticalGradient(listOf(lerp(colors.accent, colors.surface, .2f), colors.accent))
                drawArc(paint, -90f, fraction * 360f, false, this.center - Offset(radius, radius),
                    Size(radius * 2f, radius * 2f), style = Stroke(width, cap = StrokeCap.Round))
            }
        }
        center()
    }
}

/** Single action feedback without implicit dismissal or timers. */
@Composable
fun ShadowActionNotice(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
) {
    ShadowCard(modifier.semantics { liveRegion = LiveRegionMode.Polite }, emphasized = true) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            leading?.invoke()
            ShadowText(message, Modifier.weight(1f), style = Shadow.type.label)
            ShadowChip(actionLabel, emphasized = true, onClick = onAction)
        }
    }
}
