package com.eggfine.shadow.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer

/** Three localized choices in a card. The host owns the theme and persists the selected index. */
@Composable
fun ShadowAppearancePicker(
    systemLabel: String,
    lightLabel: String,
    darkLabel: String,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val labels = listOf(systemLabel, lightLabel, darkLabel)
    val style = Shadow.type.label.copy(fontWeight = FontWeight.Medium)
    val measurer = rememberTextMeasurer()
    val widest = remember(labels, style, measurer) {
        labels.maxOf { measurer.measure(it, style, softWrap = false).size.width }
    }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        // Keep the three options balanced. Drop decoration before wrapping a translated label.
        val iconsFit = with(LocalDensity.current) {
            val cell = (constraints.maxWidth - 2 * SegmentDimensions.cardInset.roundToPx()) / labels.size
            val space = cell - 2 * SegmentDimensions.labelPadding.roundToPx()
            space >= widest + SegmentDimensions.iconSize.roundToPx() + SegmentDimensions.iconGap.roundToPx()
        }
        SegmentRow(labels, selectedIndex, onSelected, Modifier, embedded = true) { index, tint ->
            if (iconsFit) AppearanceGlyph(index, tint)
        }
    }
}

@Composable
private fun AppearanceGlyph(index: Int, tint: Color) {
    Canvas(Modifier.size(SegmentDimensions.iconSize)) {
        val u = size.minDimension / 24f
        val stroke = Stroke(width = 1.85f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (index) {
            0 -> {
                drawCircle(tint, 9.1f * u, style = stroke)
                val r = 6.75f * u
                drawArc(tint, 90f, 180f, true, center - Offset(r, r), Size(2*r, 2*r))
            }
            1 -> {
                drawCircle(tint, 4.5f * u, style = stroke)
                repeat(8) { i ->
                    rotate(i * 45f) {
                        drawLine(tint, center - Offset(0f, 8f*u), center - Offset(0f, 10.2f*u),
                            stroke.width, StrokeCap.Round)
                    }
                }
            }
            2 -> {
                val moon = Path().apply {
                    moveTo(10f*u, 2.85f*u)
                    cubicTo(-.3f*u, 5.1f*u, .6f*u, 21.2f*u, 12.2f*u, 21.2f*u)
                    cubicTo(16.8f*u, 21.2f*u, 20.25f*u, 18.25f*u, 21.2f*u, 14.05f*u)
                    cubicTo(13.7f*u, 17.2f*u, 6.85f*u, 10.35f*u, 10f*u, 2.85f*u)
                    close()
                }
                drawPath(moon, tint, style = stroke)
            }
        }
    }
}
