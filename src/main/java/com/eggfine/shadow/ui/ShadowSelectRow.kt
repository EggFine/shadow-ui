package com.eggfine.shadow.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp

/** A compact value field with an accessible, scrollable sheet of mutually exclusive options. */
@Composable
fun ShadowSelectRow(
    title: String,
    labels: List<String>,
    selectedIndex: Int,
    closeLabel: String,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
) {
    require(selectedIndex in labels.indices)
    var open by rememberSaveable { mutableStateOf(false) }
    val c = Shadow.colors
    ShadowRow(title, modifier, leading = leading, onClick = { open = true }) {
        Row(
            Modifier.widthIn(max = 174.dp).shadowInset()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShadowText(labels[selectedIndex], Modifier.weight(1f, fill = false), style = Shadow.type.label)
            Canvas(Modifier.size(13.dp)) {
                val w = size.width
                val corner = Offset(w * .5f, w * .67f)
                drawLine(c.muted, Offset(.16f*w,.34f*w), corner, 1.5.dp.toPx(), StrokeCap.Round)
                drawLine(c.muted, corner, Offset(.84f*w,.34f*w), 1.5.dp.toPx(), StrokeCap.Round)
            }
        }
    }
    if (open) {
        ShadowSheet(title, closeLabel, onDismiss = { open = false }) {
            ShadowOptionGroup(labels, selectedIndex, onSelected = { index ->
                open = false
                if (index != selectedIndex) onSelected(index)
            })
        }
    }
}
