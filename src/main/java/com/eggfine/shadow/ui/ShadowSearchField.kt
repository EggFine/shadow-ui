package com.eggfine.shadow.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

/** Caller owns the query, result list and translations. Submit never clears the query. */
@Composable
fun ShadowSearchField(
    state: TextFieldState,
    placeholder: String,
    clearLabel: String,
    modifier: Modifier = Modifier,
    onSearch: (String) -> Unit = {},
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val focus = LocalFocusManager.current
    val colors = Shadow.colors
    val outline by animateColorAsState(
        if (focused) colors.accent.copy(alpha = .52f) else Color.Transparent, label = "Search outline",
    )
    val shape = RoundedCornerShape(17.dp)
    BasicTextField(
        state = state,
        lineLimits = TextFieldLineLimits.SingleLine,
        textStyle = Shadow.type.body.copy(color = colors.ink),
        cursorBrush = SolidColor(colors.accent),
        interactionSource = source,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = {
            focus.clearFocus()
            onSearch(state.text.toString())
        },
        modifier = modifier.fillMaxWidth().background(colors.surface, shape).border(1.dp, outline, shape),
        decorator = { input ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 16.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Canvas(Modifier.size(18.dp)) {
                    val color = if (focused) colors.accent else colors.muted
                    drawCircle(color, size.width * .355f, center * .84f, style = Stroke(1.7.dp.toPx()))
                    drawLine(color, center * 1.36f, center * 1.89f, 1.8.dp.toPx(), StrokeCap.Round)
                }
                Box(Modifier.weight(1f)) {
                    if (state.text.isEmpty()) ShadowText(placeholder, style = Shadow.type.label, color = colors.muted)
                    input()
                }
                if (state.text.isNotEmpty()) {
                    Box(Modifier.size(48.dp).semantics { contentDescription = clearLabel }
                        .shadowAction { state.edit { replace(0, length, "") } },
                        contentAlignment = Alignment.Center) {
                        Canvas(Modifier.size(18.dp)) {
                            drawCircle(colors.track)
                            val a = center * .4f
                            val b = Offset(-a.x, a.y)
                            drawLine(colors.ink, center - a, center + a, 1.4.dp.toPx(), StrokeCap.Round)
                            drawLine(colors.ink, center - b, center + b, 1.4.dp.toPx(), StrokeCap.Round)
                        }
                    }
                } else Spacer(Modifier.width(6.dp))
            }
        },
    )
}
