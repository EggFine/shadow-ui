package com.eggfine.shadow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

@Composable
fun ShadowMetric(
    label: String, value: String, modifier: Modifier = Modifier, emphasized: Boolean = false,
) {
    Column(modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        ShadowText(label, style = Shadow.type.caption, color = Shadow.colors.muted)
        ShadowText(value, style = Shadow.type.title.copy(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
            color = if (emphasized) Shadow.colors.accent else Shadow.colors.ink)
    }
}

internal fun chartUnits(values: List<Long>): List<Float> {
    val peak = (values.maxOrNull() ?: 0L).coerceAtLeast(1L)
    return values.map { it.coerceAtLeast(0L).toFloat() / peak }
}

/** Chronological order runs left to right. A selectable chart exposes a discrete accessibility range. */
@Composable
fun ShadowBarChart(
    values: List<Long>, description: String, modifier: Modifier = Modifier,
    selectedIndex: Int? = null, onSelected: ((Int) -> Unit)? = null,
) {
    val colors = Shadow.colors
    val units = remember(values) { chartUnits(values) }
    val choose by rememberUpdatedState(onSelected)
    val active = selectedIndex?.takeIf { it in values.indices }
    val height by animateFloatAsState(if (units.any { it > 0f }) 1f else 0f, label = "Bar height")
    val touch = if (onSelected == null || values.isEmpty()) Modifier else Modifier
        .pointerInput(values.size) {
            detectTapGestures { p ->
                if (size.width > 0) choose?.invoke((p.x / size.width * values.size).toInt().coerceIn(values.indices))
            }
        }.semantics {
            if (values.size > 1) {
                progressBarRangeInfo = ProgressBarRangeInfo((active ?: values.lastIndex).toFloat(),
                    0f..values.lastIndex.toFloat(), values.size - 2)
                setProgress { choose?.invoke(it.toInt().coerceIn(values.indices)); true }
            }
        }
    Canvas(modifier.fillMaxWidth().heightIn(min = 56.dp).then(touch).semantics { contentDescription = description }) {
        if (units.isEmpty()) return@Canvas
        val stride = size.width / units.size
        val width = (stride * .68f).coerceAtMost(22.dp.toPx())
        val radius = CornerRadius(width / 2f)
        val base = lerp(colors.surface, colors.accent, .115f)
        for (i in units.indices) {
            val x = stride * (i + .5f) - width / 2f
            val h = (size.height * units[i] * height).coerceAtLeast(0f)
            val tone = if (active == null || active == i) colors.accent else lerp(base, colors.accent, .49f)
            drawRoundRect(base, Offset(x, 0f), Size(width, size.height), radius)
            if (h > 0f) {
                val bar = max(h, width * .55f).coerceAtMost(size.height)
                val top = size.height - bar
                drawRoundRect(Brush.verticalGradient(listOf(lerp(tone, colors.surface, .21f), tone),
                    startY = top, endY = size.height), Offset(x, top), Size(width, bar), radius)
            }
        }
    }
}

@Composable
fun ShadowEmptyState(
    title: String, message: String, modifier: Modifier = Modifier,
    artwork: (@Composable () -> Unit)? = null, action: (@Composable () -> Unit)? = null,
) {
    ShadowCard(modifier) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            artwork?.invoke()
            ShadowText(title, style = Shadow.type.body.copy(textAlign = TextAlign.Center))
            ShadowText(message, style = Shadow.type.label.copy(textAlign = TextAlign.Center), color = Shadow.colors.muted)
            action?.invoke()
        }
    }
}
