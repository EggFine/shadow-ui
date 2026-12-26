package com.eggfine.shadow.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Compact single-line field with a persistent label. The caller owns validation and state. */
@Composable
fun ShadowTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
    onDone: (() -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val light by animateFloatAsState(if (focused) 1f else 0f, label = "Input focus")
    val focus = LocalFocusManager.current
    val c = Shadow.colors
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        BasicTextField(
            value = value, onValueChange = onValueChange, enabled = enabled,
            modifier = Modifier.fillMaxWidth().semantics {
                contentDescription = label
                if (errorMessage != null) error(errorMessage)
            }.glassSurface(ShadowDimensions.controlRadius,
                lerp(c.canvas, c.accent, light * .06f), strength = .37f,
                emphasis = light, interaction = source, enabled = enabled),
            interactionSource = source, textStyle = Shadow.type.body.copy(
                color = if (enabled) c.ink else c.muted, fontSize = 15.sp, fontWeight = FontWeight.Medium,
            ),
            keyboardOptions = keyboardOptions,
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus(); onDone?.invoke() }),
            singleLine = true, cursorBrush = SolidColor(c.accent),
            decorationBox = { field ->
                Column(Modifier.padding(horizontal = 13.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    ShadowText(label, style = Shadow.type.caption, color = lerp(c.muted, c.accent, light))
                    Box {
                        if (value.isEmpty()) ShadowText(placeholder, style = Shadow.type.label, color = c.muted, maxLines = 1)
                        field()
                    }
                }
            },
        )
        if (errorMessage != null) ShadowText(errorMessage, Modifier.padding(horizontal = 8.dp),
            style = Shadow.type.caption, color = c.ink)
    }
}
