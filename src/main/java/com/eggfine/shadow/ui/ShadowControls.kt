package com.eggfine.shadow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
    val c = Shadow.colors.stroke
    Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(0.5.dp).drawBehind {
        drawRect(Brush.horizontalGradient(listOf(c.copy(alpha = .22f), c, c, c.copy(alpha = .22f))))
    })
}

@Composable
fun Modifier.shadowAction(onClick: () -> Unit): Modifier =
    glassAction(remember { MutableInteractionSource() }, onClick, rowLight = true)

@Composable
internal fun Modifier.glassAction(
    source: MutableInteractionSource,
    onClick: () -> Unit,
    rowLight: Boolean = false,
): Modifier {
    val pressed by source.collectIsPressedAsState()
    val amount by animateFloatAsState(if (pressed) 1f else 0f,
        spring(dampingRatio = .81f, stiffness = 780f), label = "Press")
    val lift = if (rowLight) source.pressure() else null
    val accent = Shadow.colors.accent
    return graphicsLayer {
        scaleX = 1f - .018f * amount
        scaleY = scaleX
    }.drawBehind {
        val light = lift?.value ?: 0f
        if (light > .001f) {
            drawRoundRect(Brush.horizontalGradient(listOf(
                accent.copy(alpha = .048f * light), accent.copy(alpha = .13f * light),
                accent.copy(alpha = .05f * light),
            )), cornerRadius = CornerRadius(ShadowDimensions.controlRadius.toPx()))
        }
    }.clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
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
