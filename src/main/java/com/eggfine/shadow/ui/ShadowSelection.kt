package com.eggfine.shadow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** A standalone switch has its own semantics. In a row only the row is a toggle. */
@Composable
fun ShadowSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier.toggleable(checked, interactionSource = source, indication = null, enabled = enabled,
            role = Role.Switch, onValueChange = onCheckedChange).sizeIn(minHeight = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        SwitchLens(checked, enabled, source, onCheckedChange)
    }
}

@Composable
fun ShadowSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    ShadowRow(
        title, modifier.toggleable(checked, interactionSource = source, indication = null, enabled = enabled,
            role = Role.Switch, onValueChange = onCheckedChange).choiceLight(source, enabled),
        subtitle, leading = leading,
    ) {
        SwitchLens(checked, enabled, source, onCheckedChange)
    }
}

@Composable
private fun SwitchLens(
    checked: Boolean,
    enabled: Boolean,
    source: MutableInteractionSource,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = Shadow.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val track = remember(rtl) { SwitchTrack(rtl) }
    val motion = remember { NavigationMotion(if (checked) 1 else 0) }
    val commit by rememberUpdatedState(onCheckedChange)
    val latest by rememberUpdatedState(checked)
    val material = remember { GlassMaterial() }
    val pressure by source.pressure(enabled)
    LaunchedEffect(checked, motion.dragging, motion.release) {
        motion.settle(if (checked) 1 else 0)
    }
    val touch = if (!enabled) Modifier else Modifier.pointerInput(track, motion) {
        dragSwitch(motion, track) { position ->
            val target = track.target(position, latest)
            if (target != latest) commit(target)
        }
    }
    Canvas(Modifier.size(SwitchWidth, SwitchHeight).then(touch)) {
        val p = motion.center.coerceIn(0f, 1f)
        val down = if (motion.dragging) 1f else pressure
        val h = size.height
        val w = size.width
        val radius = h * .5f
        val stretch = 4.dp.toPx() * down + 3.dp.toPx() * (4f * p * (1f - p))
        val width = h - 6.dp.toPx() + stretch
        val x = radius + stretch / 2f + (w - h - stretch) * track.visual(p)
        val on = if (colors.canvas.luminance() < .42f) lerp(colors.accent, colors.canvas, .22f) else colors.accent
        val off = lerp(colors.track, colors.muted, .17f)
        with(material) {
            drawGlass(colors, lerp(off, on, p), radius, .93f, down, phase = p * 2f,
                alpha = if (enabled) 1f else .48f, thumbX = x, thumbWidth = width)
        }
    }
}

/** Menu membership is independent per item. Use ShadowOptionRow for exclusive choices. */
@Composable
fun ShadowCheckboxRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    ShadowRow(
        title, modifier.toggleable(checked, interactionSource = source, indication = null, enabled = enabled,
            role = Role.Checkbox, onValueChange = onCheckedChange).choiceLight(source, enabled),
        subtitle, leading = leading,
    ) { ChoiceMark(checked, enabled, source, square = true) }
}

@Composable
fun ShadowCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier.toggleable(checked, interactionSource = source, indication = null, enabled = enabled,
            role = Role.Checkbox, onValueChange = onCheckedChange).sizeIn(minWidth = 48.dp, minHeight = 48.dp),
        contentAlignment = Alignment.Center,
    ) { ChoiceMark(checked, enabled, source, square = true) }
}

@Composable
fun ShadowRadioButton(
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier.selectable(selected, interactionSource = source, indication = null, enabled = enabled,
            role = Role.RadioButton, onClick = onSelect).sizeIn(minWidth = 48.dp, minHeight = 48.dp),
        contentAlignment = Alignment.Center,
    ) { ChoiceMark(selected, enabled, source, square = false) }
}

@Composable
fun ShadowOptionRow(
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    OptionRow(title, selected, onSelect, modifier, subtitle, enabled, leading, showHighlight = selected)
}

@Composable
private fun OptionRow(
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier,
    subtitle: String?,
    enabled: Boolean,
    leading: (@Composable () -> Unit)?,
    showHighlight: Boolean,
) {
    val source = remember { MutableInteractionSource() }
    ShadowRow(
        title, modifier.selectable(selected, interactionSource = source, indication = null, enabled = enabled,
            role = Role.RadioButton, onClick = onSelect).choiceLight(source, enabled, showHighlight),
        subtitle, leading = leading,
    ) { ChoiceMark(selected, enabled, source, square = false) }
}

@Composable
private fun Modifier.choiceLight(
    source: MutableInteractionSource,
    enabled: Boolean,
    selected: Boolean = false,
): Modifier {
    val colors = Shadow.colors
    val lift by source.pressure(enabled)
    val active by selectionAmount(selected)
    val material = remember { GlassMaterial() }
    return drawBehind {
        val alpha = maxOf(active, lift * .72f).coerceIn(0f, 1f)
        if (alpha <= .001f) return@drawBehind
        val pad = ShadowDimensions.controlInset.toPx()
        val area = Size(size.width - 2 * pad, size.height - 2 * pad)
        val color = lerp(colors.surface, colors.accent, if (colors.canvas.luminance() > .42f) .092f else .135f)
        with(material) {
            drawGlass(colors, color, ShadowDimensions.controlRadius.toPx(), .40f, lift, active,
                Offset(pad, pad), area, alpha * if (enabled) 1f else .52f)
        }
    }
}

@Composable
private fun selectionAmount(checked: Boolean): State<Float> = animateFloatAsState(
    if (checked) 1f else 0f, spring(dampingRatio = .78f, stiffness = 610f), label = "Choice",
)

@Composable
private fun ChoiceMark(
    selected: Boolean,
    enabled: Boolean,
    source: MutableInteractionSource,
    square: Boolean,
) {
    val colors = Shadow.colors
    val pressure by source.pressure(enabled)
    val selection by selectionAmount(selected)
    val outside = remember { GlassMaterial() }
    val inside = remember { GlassMaterial() }
    Canvas(Modifier.size(23.dp)) {
        val t = selection.coerceIn(0f, 1f)
        val alpha = if (enabled) 1f else .46f
        val dim = size.minDimension * (1f - pressure * .085f)
        val radius = if (square) dim * .31f else dim * .5f
        val outer = lerp(lerp(colors.surface, colors.muted, .68f), colors.accent, t)
        val inset = 1.15.dp.toPx() + t * .45.dp.toPx()
        fun place(side: Float) = center - Offset(side, side) / 2f
        with(outside) {
            drawGlass(colors, outer, radius, .95f, pressure, t, place(dim), Size(dim,dim), alpha)
        }
        val inner = dim - inset * 2f
        val fill = lerp(colors.surface, colors.track, .27f)
        with(inside) {
            drawGlass(colors, lerp(fill, colors.accent, if (square) t else 0f),
                radius - inset, .8f, pressure, t, place(inner), Size(inner, inner), alpha)
        }
        if (t <= 0f) return@Canvas
        if (square) {
            val start = center + Offset(-.24f, -.01f) * dim
            val corner = center + Offset(-.065f, .16f) * dim
            val end = center + Offset(.25f, -.18f) * dim
            val ink = colors.onAccent.copy(alpha = alpha)
            drawLine(ink, start, start + (corner-start) * (t/.36f).coerceAtMost(1f), 2.dp.toPx(), StrokeCap.Round)
            if (t > .36f) drawLine(ink, corner, corner + (end-corner) * ((t-.36f)/.64f), 2.dp.toPx(), StrokeCap.Round)
        } else {
            val bead = dim * .58f * selection.coerceIn(0f, 1.05f)
            with(outside) {
                drawGlass(colors, colors.accent, bead / 2, 1f, pressure, t*2,
                    place(bead), Size(bead,bead), alpha * t)
            }
        }
    }
}

@Composable
fun ShadowOptionGroup(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    subtitles: List<String?> = emptyList(),
    enabled: Boolean = true,
    itemModifier: @Composable (Int) -> Modifier = { Modifier },
) {
    require(selectedIndex in labels.indices)
    require(subtitles.isEmpty() || subtitles.size == labels.size)
    // Heights include translated subtitles, wrapping and the user's font scale.
    val bounds = remember(labels.size) { mutableStateMapOf<Int, Pair<Float, Int>>() }
    val current = bounds[selectedIndex]
    val colors = Shadow.colors
    val material = remember { GlassMaterial() }
    val highlight = if (current == null) Modifier else {
        val top by animateFloatAsState(current.first, spring(.85f, 530f), label = "Choice top")
        val height by animateFloatAsState(current.second.toFloat(), spring(.88f, 470f), label = "Choice height")
        val tone = lerp(colors.surface, colors.accent, if (colors.canvas.luminance() > .42f) .10f else .16f)
        Modifier.drawBehind {
            val inset = ShadowDimensions.controlInset.toPx()
            val extent = Size(size.width - 2 * inset, height - 2 * inset)
            val phase = top / height.coerceAtLeast(1f)
            val motion = (kotlin.math.abs(top - current.first) / height.coerceAtLeast(1f)).coerceAtMost(1f)
            with(material) {
                drawGlass(colors, tone, ShadowDimensions.controlRadius.toPx(), .52f,
                    motion, phase, Offset(inset, top + inset), extent)
            }
        }
    }
    Column(modifier.selectableGroup().then(highlight)) {
        labels.forEachIndexed { index, title ->
            if (index > 0) {
                if (index == selectedIndex || index - 1 == selectedIndex) Spacer(Modifier.height(.5.dp))
                else ShadowDivider()
            }
            OptionRow(
                title, selectedIndex == index, { onSelected(index) },
                itemModifier(index).onPlaced {
                    val next = it.positionInParent().y to it.size.height
                    if (bounds[index] != next) bounds[index] = next
                },
                subtitles.getOrNull(index), enabled, leading = null, showHighlight = false,
            )
        }
    }
}
