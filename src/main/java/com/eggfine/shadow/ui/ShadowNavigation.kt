package com.eggfine.shadow.ui

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.cos
import kotlin.math.sin

private class NavigationShaders {
    val lens = RuntimeShader(NAVIGATION_SHADER)
    val ink = RuntimeShader(NAVIGATION_INK)
}

/** Update two incident light directions, independent of pointer tracking and layout.
 * Stop when the owning screen is paused or the user disables motion. */
@Composable
private fun rememberLightPhase(enabled: Boolean): androidx.compose.runtime.FloatState {
    val phase = remember { mutableFloatStateOf(0f) }
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner, enabled) {
        if (!enabled) return@LaunchedEffect
        val scale = coroutineContext[MotionDurationScale]
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            snapshotFlow { scale?.scaleFactor ?: 1f }.collectLatest { speed ->
                if (speed <= 0f) return@collectLatest
                var previous = withFrameNanos { it }
                while (true) {
                    delay(33)
                    val now = withFrameNanos { it }
                    val elapsed = (now - previous).coerceAtMost(100_000_000L) / 1_000_000_000f
                    phase.floatValue = (phase.floatValue + elapsed / speed) % 240f
                    previous = now
                }
            }
        }
    }
    return phase
}

/**
 * Place inside the system insets. Apply the supplied bottom padding at the end of
 * scrollable content. The scene layer contains only the page, never the controls.
 */
@Composable
fun ShadowNavigation(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    icon: @Composable (index: Int, selected: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (bottomPadding: Dp) -> Unit,
) {
    require(selectedIndex in labels.indices)
    val colors = Shadow.colors
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val track = remember(labels.size, rtl) { NavigationTrack(labels.size, rtl) }
    val motion = remember(track) { NavigationMotion(selectedIndex) }
    val commit by rememberUpdatedState(onSelected)
    val active by remember(motion, selectedIndex) {
        derivedStateOf { if (motion.dragging) track.index(motion.center) else selectedIndex }
    }
    LaunchedEffect(motion, selectedIndex, motion.dragging, motion.release) {
        motion.settle(selectedIndex)
    }

    val scene = rememberGraphicsLayer()
    var pageHeight by remember { mutableIntStateOf(0) }
    val accelerated = LocalView.current.isHardwareAccelerated
    val shaders = remember(accelerated) {
        if (!accelerated) null else try {
            NavigationShaders()
        } catch (e: IllegalArgumentException) {
            android.util.Log.w("ShadowNavigation", "Glass shader unavailable", e)
            null
        }
    }
    val lens = shaders?.lens
    val ink = shaders?.ink
    val phase by rememberLightPhase(lens != null)
    val releaseLight = remember { Animatable(0f) }
    LaunchedEffect(selectedIndex, motion.release) {
        if (lens != null) {
            releaseLight.snapTo(1f)
            releaseLight.animateTo(0f, tween(880, easing = LinearOutSlowInEasing))
        }
    }
    val radius = with(LocalDensity.current) { 10.dp.toPx() }
    val diffusion = remember(radius) {
        RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP)
    }
    val sources = remember(track) { List(labels.size) { MutableInteractionSource() } }
    val pressed = sources.map { it.collectIsPressedAsState().value }.any { it }
    val lift by animateFloatAsState(
        if (motion.dragging) 1f else if (pressed) .68f else 0f,
        spring(dampingRatio = .82f, stiffness = 800f), label = "Lens depth",
    )
    val margin = ShadowDimensions.pageInset
    val bottom = 10.dp
    val height = 66.dp
    val top = 18.dp
    val footer = height + bottom + top
    val corner = ShadowDimensions.surfaceRadius / height
    val inset = ShadowDimensions.controlInset / height
    Box(modifier.fillMaxSize().onSizeChanged { pageHeight = it.height }) {
        Box(Modifier.fillMaxSize().drawWithContent {
            if (lens == null) {
                drawContent()
            } else {
                scene.record {
                    drawRect(colors.canvas)
                    this@drawWithContent.drawContent()
                }
                drawLayer(scene)
            }
        }) { content(footer) }

        // The render target includes a gutter around the glass so the outer
        // normal can sample beyond the rim, even while text scrolls underneath.
        if (lens != null) {
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(footer)
                    .graphicsLayer {
                        if (size.minDimension > 0f) {
                            lens.setFloatUniform("frame", size.width, height.toPx(), margin.toPx(), top.toPx())
                            lens.setFloatUniform("motion", track.visual(motion.center), track.count.toFloat(), lift)
                            lens.setFloatUniform("shape", corner, inset)
                            // Periods divide the phase wrap period, so the two lights never jump.
                            val time = phase * (2f * Math.PI.toFloat())
                            val key = sin(time / 6f) * .78f + sin(time / 4f) * .22f
                            val fill = cos(time / 8f) * .82f + sin(time / 5f) * .18f
                            lens.setFloatUniform("light", key, fill, releaseLight.value)
                            lens.setFloatUniform("day", colors.canvas.luminance())
                            // Only the page is diffused. Both specular rims and foreground
                            // ink remain full resolution.
                            val material = RenderEffect.createRuntimeShaderEffect(lens, "page")
                            renderEffect = RenderEffect.createChainEffect(material, diffusion).asComposeRenderEffect()
                        }
                    }.drawBehind {
                        translate(0f, size.height - pageHeight) { drawLayer(scene) }
                    },
            )
        }

        Row(
            Modifier.align(Alignment.BottomCenter).padding(horizontal = margin).padding(bottom = bottom)
                .fillMaxWidth().height(height).clip(RoundedCornerShape(ShadowDimensions.surfaceRadius))
                .drawBehind {
                    if (lens == null) {
                        drawRect(colors.surface)
                        val w = size.width / labels.size
                        val gap = ShadowDimensions.controlInset.toPx()
                        drawRoundRect(
                            colors.selected, Offset(track.visual(motion.center) * size.width - w / 2 + gap, gap),
                            Size(w - 2 * gap, size.height - 2 * gap), CornerRadius(ShadowDimensions.controlRadius.toPx()),
                        )
                    }
                }.graphicsLayer {
                    renderEffect = if (ink != null && size.minDimension > 0f) {
                        ink.setFloatUniform("bounds", size.width, size.height)
                        ink.setFloatUniform("motion", track.visual(motion.center), track.count.toFloat(), lift)
                        ink.setFloatUniform("shape", corner, inset)
                        ink.setFloatUniform("day", colors.canvas.luminance())
                        RenderEffect.createRuntimeShaderEffect(ink, "ink").asComposeRenderEffect()
                    } else null
                }.selectableGroup().pointerInput(track, motion) { trackNavigation(motion, track) { commit(it) } },
        ) {
            labels.forEachIndexed { index, title ->
                val source = sources[index]
                val selected = active == index
                val hover by source.collectIsHoveredAsState()
                val focus by source.collectIsFocusedAsState()
                val down by source.collectIsPressedAsState()
                val light by animateFloatAsState(
                    if (!motion.dragging && (hover || focus || down)) 1f else 0f,
                    tween(115), label = "Tab illumination",
                )
                val emphasis by animateFloatAsState(
                    if (selected) 1f else 0f, spring(stiffness = 750f), label = "Tab emphasis",
                )
                Column(
                    Modifier.weight(1f).height(height)
                        .selectable(
                            selected = index == selectedIndex, interactionSource = source, indication = null,
                            role = Role.Tab, onClick = { commit(index) },
                        ).drawBehind {
                            if (light > .001f) drawRect(
                                Brush.radialGradient(
                                    listOf(Color(0xFFC3EEFF).copy(alpha = light * .22f), Color.Transparent),
                                    radius = size.minDimension * .82f,
                                ),
                            )
                        }.graphicsLayer {
                            scaleX = 1f + .039f * emphasis + .025f * light
                            scaleY = scaleX
                            translationY = -(.65f * light + .62f * lift * emphasis).dp.toPx()
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                ) {
                    icon(index, selected)
                    ShadowText(
                        title, style = Shadow.type.caption.copy(fontSize = 12.sp, lineHeight = 16.sp), maxLines = 1,
                        color = if (selected || focus) colors.ink else colors.muted,
                    )
                }
            }
        }
    }
}

/** Keep both surfaces visible during the handover, without fading through the canvas. */
@Composable
fun ShadowPage(index: Int, modifier: Modifier = Modifier, content: @Composable (Int) -> Unit) {
    AnimatedContent(
        targetState = index,
        modifier = modifier,
        transitionSpec = { fadeIn(tween(185)) togetherWith fadeOut(tween(195)) },
        label = "Refractive transition",
    ) { page ->
        val depth by transition.animateFloat(transitionSpec = { tween(240) }, label = "Page focus") {
            when (it) {
                EnterExitState.PreEnter -> -1f
                EnterExitState.Visible -> 0f
                EnterExitState.PostExit -> 1f
            }
        }
        Box(Modifier.fillMaxSize().graphicsLayer {
            scaleX = 1f + depth * .014f
            scaleY = scaleX
            val radius = (kotlin.math.abs(depth) * 4f).dp.toPx()
            renderEffect = if (radius > .35f) BlurEffect(radius, radius) else null
        }) { content(page) }
    }
}
