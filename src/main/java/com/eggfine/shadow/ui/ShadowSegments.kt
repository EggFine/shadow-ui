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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** Discrete values with a continuously draggable indicator. Only release commits. */
@Composable
fun ShadowSegments(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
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
    val face = lerp(colors.surface, colors.accent, if (isDay) .04f else .17f)
    Row(
        modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup()
            .glassSurface(ShadowDimensions.surfaceRadius, backing, strength = .28f)
            .padding(ShadowDimensions.controlInset)
            .pointerInput(track) { trackNavigation(motion, track) { commit(it) } }
            .drawBehind {
                val w = size.width / labels.size
                val x = track.visual(motion.center) * size.width - .5f * w
                val pos = Offset(x, 0f)
                val shape = Size(w, size.height)
                val r = ShadowDimensions.controlRadius.toPx()
                val lift = if (motion.dragging) 1f else pressure
                drawRoundRect(colors.ink.copy(alpha = if (isDay) .075f else .04f),
                    pos + Offset(0f, 1.3.dp.toPx()), shape, androidx.compose.ui.geometry.CornerRadius(r))
                with(lens) { drawGlass(colors, face, r, .84f, lift, motion.center, pos, shape) }
            },
    ) {
        labels.forEachIndexed { i, label ->
            val source = sources[i]
            val hot by source.pressure()
            val tone by animateColorAsState(if (active == i) colors.ink else colors.muted, label = "Segment text")
            Box(
                Modifier.weight(1f).fillMaxHeight().heightIn(min = 48.dp)
                    .selectable(selectedIndex == i, interactionSource = source, indication = null,
                        role = Role.RadioButton, onClick = { onSelected(i) })
                    .drawBehind {
                        if (active != i && hot > 0f) {
                            drawRoundRect(colors.accent.copy(alpha = .085f * hot),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(ShadowDimensions.controlRadius.toPx()))
                        }
                    }
                    .padding(horizontal = 5.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                ShadowText(label, style = Shadow.type.label.copy(
                    textAlign = TextAlign.Center, fontWeight = FontWeight.Medium,
                ), color = tone)
            }
        }
    }
}
