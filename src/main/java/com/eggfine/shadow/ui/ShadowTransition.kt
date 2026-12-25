package com.eggfine.shadow.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Two destinations share one reversible focus curve. Unmount the page that
 * has disappeared, so it cannot handle input or be read by accessibility.
 */
@Composable
fun ShadowTransition(
    showDetail: Boolean,
    modifier: Modifier = Modifier,
    main: @Composable () -> Unit,
    detail: @Composable () -> Unit,
) {
    val transition = updateTransition(showDetail, label = "Page focus")
    val depth by transition.animateFloat(
        transitionSpec = { tween(440, easing = CubicBezierEasing(.27f, .08f, .15f, 1f)) },
        label = "Depth",
    ) { if (it) 1f else 0f }
    val showSecond = depth >= .5f
    val blur = if (showSecond) 2f - 2f * depth else 2f * depth
    val scale = if (showSecond) 1f + blur * .024f else 1f - blur * .036f
    Box(
        modifier.graphicsLayer {
            alpha = 1f - blur
            scaleX = scale
            scaleY = scale
        }.blur((blur * 10f).dp),
    ) {
        if (showSecond) detail() else main()
    }
}
