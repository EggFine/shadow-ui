package com.eggfine.shadow.ui

import android.view.Gravity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider

/** A modal surface with a fixed title, a close action and independently scrollable content. */
@Composable
fun ShadowSheet(
    title: String,
    closeLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setGravity(Gravity.BOTTOM) }
        val entrance = remember { Animatable(0f) }
        LaunchedEffect(Unit) { entrance.animateTo(1f, tween(235)) }
        val colors = Shadow.colors
        Column(
            modifier.widthIn(max = 600.dp).fillMaxWidth().padding(10.dp)
                .graphicsLayer {
                    alpha = entrance.value
                    translationY = (1f - entrance.value) * 22.dp.toPx()
                }.clip(RoundedCornerShape(ShadowDimensions.surfaceRadius + 4.dp))
                .background(colors.surface).semantics { paneTitle = title },
        ) {
            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShadowText(title, Modifier.weight(1f).semantics { heading() }, style = Shadow.type.title)
                ShadowIconButton(closeLabel, onClick = onDismiss) {
                    Canvas(Modifier.size(30.dp)) {
                        drawCircle(colors.selected)
                        val a = center * .33f
                        val b = Offset(-a.x, a.y)
                        drawLine(colors.ink, center-a, center+a, 1.7.dp.toPx(), StrokeCap.Round)
                        drawLine(colors.ink, center-b, center+b, 1.7.dp.toPx(), StrokeCap.Round)
                    }
                }
            }
            Column(
                Modifier.weight(1f, fill = false).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(bottom = 14.dp),
                content = content,
            )
        }
    }
}
