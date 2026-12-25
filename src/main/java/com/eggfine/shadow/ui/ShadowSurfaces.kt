package com.eggfine.shadow.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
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
    ShadowCard(modifier, onClick = onClick, content = content)
}

/** Raised optical surface. Optional emphasis changes the material, never the content contrast. */
@Composable
fun ShadowCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    emphasized: Boolean = false,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val colors = Shadow.colors
    val action = if (onClick == null) Modifier else Modifier.glassAction(source, onClick)
    val strength = if (onClick == null) .23f else .44f
    val tint = if (!emphasized) 0f else if (colors.canvas.luminance() > .42f) .034f else .052f
    Column(
        modifier.fillMaxWidth().then(action)
            .glassSurface(ShadowDimensions.surfaceRadius, lerp(colors.surface, colors.accent, tint),
                strength = strength, raised = true, interaction = if (onClick == null) null else source),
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
    val source = remember { MutableInteractionSource() }
    Box(
        modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .semantics { contentDescription = description }.glassAction(source, onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(37.dp).glassSurface(18.5.dp, strength = .48f, interaction = source),
            contentAlignment = Alignment.Center) { icon() }
    }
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
    val source = remember { MutableInteractionSource() }
    ShadowCard(modifier, onClick = onClick, emphasized = changed, interactionSource = source) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(
                Modifier.fillMaxWidth().height(68.dp).clearAndSetSemantics {}.shadowRefraction(source),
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
fun ShadowButton(
    label: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val c = Shadow.colors
    val source = remember { MutableInteractionSource() }
    val action = if (enabled) Modifier.glassAction(source, onClick)
        else Modifier.semantics { role = Role.Button; disabled() }
    val base = when {
        !enabled -> c.selected
        primary -> c.accent
        else -> lerp(c.surface, c.accent, .045f)
    }
    Box(
        modifier.then(action)
            .glassSurface(ShadowDimensions.controlRadius, base, .66f, interaction = source, enabled = enabled)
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
        val scroll = rememberScrollState()
        ShadowSurface(Modifier.widthIn(max = 420.dp)) {
            Column(Modifier.verticalScroll(scroll).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
