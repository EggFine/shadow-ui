package com.eggfine.shadow.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** A compact label. A clickable chip keeps a 48 dp target around its visible face. */
@Composable
fun ShadowChip(
    label: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val c = Shadow.colors
    val source = remember { MutableInteractionSource() }
    val action = if (onClick != null) Modifier.heightIn(min = 48.dp).glassAction(source, onClick) else Modifier
    Box(modifier.then(action), contentAlignment = Alignment.Center) {
        ShadowText(
            label,
            Modifier.glassSurface(ShadowDimensions.controlRadius,
                lerp(c.surface, c.accent, if (emphasized) .13f else .06f), .54f, interaction = source)
                .padding(horizontal = 13.dp, vertical = 8.dp),
            color = if (emphasized) c.accent else c.ink,
            style = Shadow.type.label.copy(fontWeight = FontWeight.Medium),
        )
    }
}

/** Equal height actions also when one translation wraps. */
@Composable
fun ShadowButtonGroup(
    labels: List<String>,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primaryIndex: Int? = null,
) {
    require(labels.isNotEmpty() && (primaryIndex == null || primaryIndex in labels.indices))
    Row(
        modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        labels.forEachIndexed { index, label ->
            ShadowButton(label, Modifier.weight(1f).fillMaxHeight(),
                primary = primaryIndex == index, enabled = enabled) { onClick(index) }
        }
    }
}
