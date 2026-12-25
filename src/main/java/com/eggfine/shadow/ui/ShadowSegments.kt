package com.eggfine.shadow.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.round

internal object SegmentDimensions {
    val cardInset = 8.dp
    val labelPadding = 5.dp
    val iconSize = 18.dp
    val iconGap = 6.dp
}

/** Discrete values with a continuously draggable indicator. Only release commits. */
@Composable
fun ShadowSegments(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    SegmentRow(labels, selectedIndex, onSelected, modifier, embedded = false)
}

@Composable
internal fun SegmentRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier,
    embedded: Boolean,
    icon: (@Composable (Int, Color) -> Unit)? = null,
) {
    require(selectedIndex in labels.indices) { "A segment must be selected" }
    val colors = Shadow.colors
    val isDay = colors.canvas.luminance() > .42f
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val track = remember(labels.size, rtl) { NavigationTrack(labels.size, rtl) }
    val motion = remember(track) { NavigationMotion(selectedIndex) }
    val commit by rememberUpdatedState(onSelected)
    val sources = remember(track) { List(labels.size) { MutableInteractionSource() } }
    val active by remember(track, selectedIndex) {
        derivedStateOf { if (motion.dragging) track.index(motion.center) else selectedIndex }
    }
    val lens = remember { GlassMaterial() }
    val pressure by sources[active].pressure()
    LaunchedEffect(motion, motion.dragging, motion.release, selectedIndex) { motion.settle(selectedIndex) }
    val backing = lerp(colors.surface, colors.track, if (isDay) .40f else .27f)
    val face = lerp(colors.surface, colors.accent, when {
        !isDay -> .17f
        embedded -> .10f
        else -> .04f
    })
    val ink = if (embedded) lerp(colors.accent, colors.ink, if (isDay) .30f else .16f) else colors.ink
    val inset = if (embedded) SegmentDimensions.cardInset else 0.dp
    val radius = if (embedded) ShadowDimensions.surfaceRadius - inset else ShadowDimensions.controlRadius
    val rail = if (embedded) {
        Modifier.padding(horizontal = inset)
    } else {
        Modifier.glassSurface(ShadowDimensions.surfaceRadius, backing, strength = .28f)
            .padding(ShadowDimensions.controlInset)
    }
    Row(
        modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup()
            .then(rail)
            .pointerInput(track) { trackNavigation(motion, track) { commit(it) } }
            .drawBehind {
                val w = size.width / labels.size
                val x = track.visual(motion.center) * size.width
                val r = radius.toPx()
                val lift = if (motion.dragging) 1f else pressure
                // The surrounding card is the track. Keep the touch target taller than the lens.
                val travel = abs(motion.center - round(motion.center)) * 2f
                val stretch = if (embedded) 4.dp.toPx() * travel else 0f
                val y = inset.toPx()
                val pos = Offset(x - w * .5f - stretch, y)
                val shape = Size(w + stretch * 2f, size.height - y * 2f)
                if (!embedded) {
                    drawRoundRect(colors.ink.copy(alpha = if (isDay) .075f else .04f),
                        pos + Offset(0f, 1.3.dp.toPx()), shape, CornerRadius(r))
                }
                with(lens) {
                    drawGlass(colors, face, r, if (embedded) .32f else .84f, lift, motion.center, pos, shape)
                }
            },
    ) {
        labels.forEachIndexed { i, label ->
            val source = sources[i]
            val hot by source.pressure()
            val tone by animateColorAsState(if (active == i) ink else colors.muted, label = "Segment text")
            Row(
                Modifier.weight(1f).fillMaxHeight().heightIn(min = if (embedded) 56.dp else 48.dp)
                    .selectable(selectedIndex == i, interactionSource = source, indication = null,
                        role = Role.RadioButton, onClick = { onSelected(i) })
                    .drawBehind {
                        if (active != i && hot > 0f) {
                            val y = inset.toPx()
                            drawRoundRect(colors.accent.copy(alpha = .085f * hot), Offset(0f, y),
                                Size(size.width, size.height - y * 2f), CornerRadius(radius.toPx()))
                        }
                    }
                    .padding(horizontal = SegmentDimensions.labelPadding, vertical = if (embedded) 14.dp else 9.dp),
                horizontalArrangement = Arrangement.spacedBy(SegmentDimensions.iconGap, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon?.invoke(i, tone)
                ShadowText(label, style = Shadow.type.label.copy(
                    textAlign = TextAlign.Center, fontWeight = FontWeight.Medium,
                ), color = tone)
            }
        }
    }
}
