package com.eggfine.shadow.ui

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Fill the available space, inside system bar insets. Use [bottomPadding] from the
 * content callback at the end of a scrollable page so the last control stays reachable.
 * Only the page is recorded, never the navigation bar itself.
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
    val direction = LocalLayoutDirection.current
    val layer = rememberGraphicsLayer()
    val lens = remember {
        try {
            RuntimeShader(NAVIGATION_SHADER)
        } catch (e: IllegalArgumentException) {
            android.util.Log.w("ShadowNavigation", "Glass shader unavailable", e)
            null
        }
    }
    val position by animateFloatAsState(
        selectedIndex.toFloat(), tween(360, easing = FastOutSlowInEasing), label = "Selected lens",
    )
    val margin = 18.dp
    val bottom = 10.dp
    val height = 68.dp
    var pageHeight by remember { mutableIntStateOf(0) }
    Box(modifier.fillMaxSize().onSizeChanged { pageHeight = it.height }) {
        Box(Modifier.fillMaxSize().drawWithContent {
            layer.record {
                drawRect(colors.canvas)
                this@drawWithContent.drawContent()
            }
            drawLayer(layer)
        }) { content(height + bottom + 18.dp) }

        Box(
            Modifier.align(Alignment.BottomCenter).padding(horizontal = margin).padding(bottom = bottom)
                .fillMaxWidth().height(height).clip(CircleShape),
        ) {
            if (lens != null) {
                Box(
                    Modifier.matchParentSize().background(colors.canvas).graphicsLayer {
                        if (size.minDimension > 0f) {
                            val offset = if (direction == LayoutDirection.Ltr) position else labels.lastIndex - position
                            lens.setFloatUniform("bounds", size.width, size.height)
                            lens.setFloatUniform("active", (offset + .5f) / labels.size, labels.size.toFloat())
                            lens.setFloatUniform("day", colors.canvas.luminance())
                            renderEffect = RenderEffect.createRuntimeShaderEffect(lens, "page").asComposeRenderEffect()
                        }
                    }.drawBehind {
                        translate(-margin.toPx(), size.height + bottom.toPx() - pageHeight) { drawLayer(layer) }
                    },
                )
            } else {
                Box(Modifier.matchParentSize().background(colors.surface))
            }
            Row(Modifier.fillMaxSize().selectableGroup()) {
                labels.forEachIndexed { index, title ->
                    val selected = selectedIndex == index
                    Column(
                        Modifier.weight(1f).height(height).selectable(selected, role = Role.Tab) { onSelected(index) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                    ) {
                        icon(index, selected)
                        ShadowText(
                            title, style = Shadow.type.caption, maxLines = 1,
                            color = if (selected) colors.ink else colors.muted,
                        )
                    }
                }
            }
        }
    }
}

/** Fade through optical defocus. Rapid selection changes cancel the previous transition. */
@Composable
fun ShadowPage(index: Int, modifier: Modifier = Modifier, content: @Composable (Int) -> Unit) {
    var page by remember { mutableIntStateOf(index) }
    val focus = remember { Animatable(1f) }
    LaunchedEffect(index) {
        if (page != index) {
            focus.animateTo(0f, tween(120))
            page = index
        }
        focus.animateTo(1f, tween(230))
    }
    Box(modifier.graphicsLayer {
        alpha = focus.value
        scaleX = .984f + focus.value * .016f
        scaleY = scaleX
    }.blur((1f - focus.value).times(8f).dp)) {
        content(page)
    }
}

private const val NAVIGATION_SHADER = """
uniform shader page;
uniform float2 bounds;
uniform float2 active;
uniform float day;

float capsule(float2 p, float2 extent) {
    float r = min(extent.x, extent.y);
    float2 center = clamp(p, -extent + r, extent - r);
    return length(p-center)-r;
}
float bell(float x) { return exp(-x*x); }

half4 main(float2 p) {
    float2 aspect = bounds / bounds.y;
    float2 q = (p - .5*bounds) / bounds.y;
    float2 halfBar = aspect*.5;
    float edge = -capsule(q, halfBar);
    float2 local = q - float2((active.x-.5)*aspect.x, 0.);
    float2 halfLens = float2(halfBar.x/active.y-.074,.416);
    float d = capsule(local, halfLens);
    float inside = 1.-smoothstep(-.02,.012,d);
    float2 n = normalize(float2(q.x - clamp(q.x,.5-halfBar.x,halfBar.x-.5), q.y) + .0001);
    float2 offset = -n*.115*bell((edge-.03)/.09)
                  + local * (.14*inside - .21*bell(d/.08));
    float2 sampleAt = clamp(p + offset*bounds.y, float2(1.), bounds-1.);
    float2 dx = float2(.052*bounds.y,0.);
    float2 dy = dx.yx;
    float3 image = page.eval(sampleAt).rgb * .24;
    image += (page.eval(sampleAt+dx).rgb + page.eval(sampleAt-dx).rgb
           + page.eval(sampleAt+dy).rgb + page.eval(sampleAt-dy).rgb) * .12;
    image += (page.eval(sampleAt+dx+dy).rgb + page.eval(sampleAt-dx-dy).rgb
           + page.eval(sampleAt+dx-dy).rgb + page.eval(sampleAt-dx+dy).rgb) * .07;
    float mode = smoothstep(.15,.9,day);
    float3 base = mix(float3(.085,.102,.122),float3(.995,.998,1.),mode);
    float3 c = mix(base, image, .16 + .065*inside);
    float3 tint = mix(float3(.25,.33,.41),float3(.70,.79,.86),mode);
    c = mix(c, tint, inside*.39);
    float illumination = .1+.82*bell((local.x+.41+local.y)/.35)+.55*bell((local.x-.57+local.y)/.27);
    float sky = .04+.51*bell((q.x+halfBar.x-.52+q.y*.29)/.32)+.36*bell((q.x-halfBar.x+.22)/.33);
    c += float3(.73,.89,1.)*(illumination*.37*bell((d+.009)/.012)+sky*bell((edge-.008)/.011));
    c += float3(.53,.78,1.) * illumination * .118*bell(d/.092);
    c += float3(.68,.86,1.)*sky*(.16*bell((edge-.045)/.065)+.22*bell((edge-.033)/.009));
    c -= mode*float3(.23,.2,.17)*(.6*bell((edge-.014)/.016)+.37*bell(d/.03));
    return half4(c,1.);
}
"""
