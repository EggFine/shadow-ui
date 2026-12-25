package com.eggfine.shadow.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

/** A content group without an obligatory section title. */
@Composable
fun ShadowSurface(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val action = if (onClick == null) Modifier else Modifier.shadowAction(onClick)
    Column(
        modifier.fillMaxWidth().then(action).clip(RoundedCornerShape(ShadowDimensions.surfaceRadius))
            .background(Shadow.colors.surface),
        content = content,
    )
}

@Composable
fun ShadowPageHeader(
    title: String,
    modifier: Modifier = Modifier,
    navigation: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 54.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        navigation?.invoke()
        ShadowText(
            title, Modifier.weight(1f).padding(start = if (navigation == null) 3.dp else 0.dp)
                .semantics { heading() },
            style = if (navigation == null) Shadow.type.title.copy(fontSize = 27.sp, lineHeight = 34.sp)
                else Shadow.type.title,
            maxLines = 2,
        )
        actions?.invoke(this)
    }
}

@Composable
fun ShadowIconButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Box(
        modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .semantics { contentDescription = description }.shadowAction(onClick),
        contentAlignment = Alignment.Center,
    ) { icon() }
}

/** State stays with the owner, allowing independent rows or a single open accordion. */
@Composable
fun ShadowDisclosure(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val angle by animateFloatAsState(if (expanded) 180f else 0f, label = "Disclosure arrow")
    val color = Shadow.colors.muted
    Column(modifier.fillMaxWidth()) {
        ShadowRow(
            title,
            modifier = Modifier.semantics {
                if (expanded) collapse { onExpandedChange(false); true }
                else expand { onExpandedChange(true); true }
            },
            leading = leading,
            onClick = { onExpandedChange(!expanded) },
        ) {
            Canvas(Modifier.size(18.dp).rotate(angle)) {
                val w = size.width
                val bottom = Offset(.5f*w, .65f*w)
                drawLine(color, Offset(.20f*w,.36f*w), bottom, 1.6.dp.toPx(), StrokeCap.Round)
                drawLine(color, bottom, Offset(.80f*w,.36f*w), 1.6.dp.toPx(), StrokeCap.Round)
            }
        }
        AnimatedVisibility(visible = expanded) { content() }
    }
}

/** Small, non-lazy grids. Paired items always share a height, including at large font scales. */
@Composable
fun ShadowTileGrid(
    count: Int,
    modifier: Modifier = Modifier,
    columns: Int = 2,
    tile: @Composable (index: Int, modifier: Modifier) -> Unit,
) {
    require(count >= 0 && columns > 0)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(ShadowDimensions.itemGap)) {
        for (base in 0 until count step columns) {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(ShadowDimensions.itemGap)) {
                repeat(columns) { index ->
                    val cell = Modifier.weight(1f).fillMaxHeight()
                    if (base + index < count) tile(base + index, cell) else Spacer(cell)
                }
            }
        }
    }
}

@Composable
fun ShadowCategoryTile(
    title: String,
    summary: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    changed: Boolean = false,
    preview: @Composable BoxScope.() -> Unit,
) {
    ShadowSurface(modifier, onClick = onClick) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(
                Modifier.fillMaxWidth().height(68.dp).clearAndSetSemantics {},
                contentAlignment = Alignment.Center,
                content = preview,
            )
            Spacer(Modifier.height(3.dp))
            ShadowText(title, style = Shadow.type.body.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold))
            ShadowText(
                summary, style = Shadow.type.caption,
                color = if (changed) Shadow.colors.accent else Shadow.colors.muted, maxLines = 2,
            )
        }
    }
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
    val amount by animateFloatAsState(if (selected) 1f else 0f, spring(stiffness = 720f), label = "Selected")
    val colors = Shadow.colors
    val tone by animateColorAsState(if (selected) colors.accent else colors.track, label = "Selection")
    ShadowRow(
        title, modifier.selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect,
            interactionSource = null, indication = null),
        subtitle, leading = leading,
    ) {
        Canvas(Modifier.size(22.dp)) {
            val radius = size.minDimension * .45f
            drawCircle(tone, radius, style = Stroke(1.6.dp.toPx()))
            if (amount > 0f) {
                drawCircle(tone, radius * amount.coerceAtMost(1f))
                val check = colors.onAccent.copy(alpha = amount.coerceIn(0f, 1f))
                val w = size.width
                val corner = Offset(.43f*w, .66f*w)
                drawLine(check, Offset(.25f*w, .5f*w), corner, 1.8.dp.toPx(), StrokeCap.Round)
                drawLine(check, corner, Offset(.75f*w, .35f*w), 1.8.dp.toPx(), StrokeCap.Round)
            }
        }
    }
}

@Composable
fun ShadowButton(
    label: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val c = Shadow.colors
    val action = if (enabled) Modifier.shadowAction(onClick)
        else Modifier.semantics { role = Role.Button; disabled() }
    Box(
        modifier.then(action).clip(RoundedCornerShape(16.dp))
            .background(if (primary && enabled) c.accent else c.surface)
            .heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        ShadowText(label, style = Shadow.type.label.copy(fontWeight = FontWeight.Medium, textAlign = TextAlign.Center),
            color = if (!enabled) c.muted else if (primary) c.onAccent else c.ink)
    }
}

@Composable
fun ShadowConfirmation(
    title: String,
    confirmLabel: String,
    cancelLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    message: String? = null,
) {
    Dialog(onDismissRequest = onDismiss) {
        ShadowSurface(Modifier.widthIn(max = 420.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ShadowText(title, Modifier.semantics { heading() }, style = Shadow.type.title)
                if (message != null) ShadowText(message, style = Shadow.type.label, color = Shadow.colors.muted)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShadowButton(cancelLabel, Modifier.weight(1f), onClick = onDismiss)
                    ShadowButton(confirmLabel, Modifier.weight(1f), primary = true, onClick = onConfirm)
                }
            }
        }
    }
}
