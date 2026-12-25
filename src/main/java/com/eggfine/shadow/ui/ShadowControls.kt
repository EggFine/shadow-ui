package com.eggfine.shadow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Composable
fun ShadowHero(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    artwork: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        artwork()
        Column(
            Modifier.align(Alignment.CenterStart).fillMaxWidth(0.58f).padding(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ShadowText(title, Modifier.semantics { heading() }, style = Shadow.type.display)
            ShadowText(description, style = Shadow.type.label, color = Shadow.colors.muted)
        }
    }
}

@Composable
fun ShadowSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        ShadowText(
            title, Modifier.padding(horizontal = 6.dp).semantics { heading() },
            style = Shadow.type.caption, color = Shadow.colors.muted,
        )
        ShadowSurface(content = content)
    }
}

@Composable
fun ShadowDivider() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(0.5.dp).background(Shadow.colors.stroke))
}

@Composable
fun Modifier.shadowAction(onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    val amount by animateFloatAsState(if (pressed) 1f else 0f, spring(stiffness = 940f), label = "Press")
    val accent = Shadow.colors.accent
    return graphicsLayer {
        scaleX = 1f - .017f * amount
        scaleY = scaleX
    }.drawBehind {
        if (hovered || focused) drawRoundRect(accent.copy(alpha = .12f), cornerRadius = CornerRadius(16.dp.toPx()))
    }
        .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
}

@Composable
fun ShadowRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val action = if (onClick == null) Modifier else Modifier.shadowAction(onClick)
    Row(
        modifier.fillMaxWidth().then(action).heightIn(min = 60.dp)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            ShadowText(title)
            if (subtitle != null) ShadowText(subtitle, style = Shadow.type.caption, color = Shadow.colors.muted)
        }
        trailing?.invoke()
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
    val colors = Shadow.colors
    val position by animateFloatAsState(if (checked) 1f else 0f, tween(220), label = "Switch")
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val compression by animateFloatAsState(if (pressed) 1f else 0f, tween(115), label = "Thumb press")
    ShadowRow(
        title = title,
        modifier = modifier.toggleable(
            value = checked, enabled = enabled, role = Role.Switch, interactionSource = interaction,
            indication = null, onValueChange = onCheckedChange,
        ),
        subtitle = subtitle,
        leading = leading,
        trailing = {
            Canvas(Modifier.size(46.dp, 28.dp).graphicsLayer { alpha = if (enabled) 1f else 0.48f }) {
                val radius = size.height / 2f
                val progress = if (layoutDirection == LayoutDirection.Ltr) position else 1f - position
                drawRoundRect(lerp(colors.track, colors.accent, position), cornerRadius = CornerRadius(radius))
                drawCircle(
                    lerp(colors.surface, colors.onAccent, position),
                    radius = radius - (3f + compression).dp.toPx(),
                    center = Offset(radius + (size.width - size.height) * progress, radius),
                )
            }
        },
    )
}

@Composable
fun ShadowSegments(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    require(selectedIndex in labels.indices) { "A segment must be selected" }
    val colors = Shadow.colors
    val position by animateFloatAsState(selectedIndex.toFloat(), tween(280), label = "Segment")
    Row(
        modifier.fillMaxWidth().selectableGroup().clip(RoundedCornerShape(ShadowDimensions.surfaceRadius))
            .background(colors.surface).padding(ShadowDimensions.controlInset)
            .drawBehind {
                val width = size.width / labels.size
                val index = if (layoutDirection == LayoutDirection.Ltr) position else labels.lastIndex - position
                drawRoundRect(
                    colors.selected, Offset(index * width, 0f), Size(width, size.height),
                    cornerRadius = CornerRadius(ShadowDimensions.controlRadius.toPx()),
                )
            },
    ) {
        labels.forEachIndexed { index, label ->
            val selected = selectedIndex == index
            Box(
                Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                    .selectable(selected, role = Role.RadioButton, interactionSource = null, indication = null) { onSelected(index) }
                    .padding(6.dp),
                contentAlignment = Alignment.Center,
            ) {
                ShadowText(label, style = Shadow.type.label, color = if (selected) colors.ink else colors.muted)
            }
        }
    }
}
