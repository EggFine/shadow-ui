package com.eggfine.shadow.ui

import android.graphics.Paint
import android.graphics.RuntimeShader
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.withTranslation
import kotlin.math.min

/** A single analytic light field. Text and icons are painted afterwards and stay sharp. */
internal class GlassMaterial {
    // Offscreen list items and idle feedback layers should not compile a shader.
    private val lens by lazy(LazyThreadSafetyMode.NONE) {
        try {
            RuntimeShader(MATERIAL)
        } catch (error: IllegalArgumentException) {
            android.util.Log.w("ShadowMaterial", "Using the vector material", error)
            null
        }
    }
    private val brush by lazy(LazyThreadSafetyMode.NONE) {
        Paint(Paint.ANTI_ALIAS_FLAG).also { it.shader = lens }
    }

    fun DrawScope.drawGlass(
        colors: ShadowColors,
        base: Color,
        radius: Float,
        strength: Float,
        pressure: Float = 0f,
        phase: Float = 0f,
        origin: Offset = Offset.Zero,
        extent: Size = size,
        alpha: Float = 1f,
        // A switch thumb is a second lens above the track, in track coordinates.
        thumbX: Float = 0f,
        thumbWidth: Float = 0f,
    ) {
        if (extent.minDimension <= 0f || alpha <= 0f) return
        val r = min(radius, extent.minDimension * .5f)
        val c = drawContext.canvas.nativeCanvas
        val day = ((colors.canvas.luminance() - .02f) / .83f).coerceIn(0f, 1f)
        val shader = if (c.isHardwareAccelerated) lens else null
        if (shader == null) {
            val rim = lerp(base, Color.White, .14f + day * .46f)
            val shape = CornerRadius(r)
            val fill = Brush.linearGradient(
                listOf(lerp(base, rim, .36f), base, lerp(base, colors.accent, .06f + pressure * .07f)),
                origin, origin + Offset(extent.width, extent.height),
            )
            drawRoundRect(fill, origin, extent, shape, alpha)
            drawRoundRect(colors.muted.copy(alpha = .32f * alpha), origin, extent, shape, style = Stroke(1f))
            if (thumbWidth > 0f) {
                val h = extent.height - 6.dp.toPx()
                drawRoundRect(Color.White, origin + Offset(thumbX - thumbWidth / 2, 3.dp.toPx()),
                    Size(thumbWidth, h), CornerRadius(h * .5f), alpha = alpha)
            }
            return
        }
        shader.setFloatUniform("frame", extent.width, extent.height, r, density)
        shader.setFloatUniform("base", base.red, base.green, base.blue)
        shader.setFloatUniform("tint", colors.accent.red, colors.accent.green, colors.accent.blue)
        shader.setFloatUniform("light", day, strength, pressure.coerceIn(0f, 1f), phase)
        shader.setFloatUniform("thumb", thumbX, thumbWidth)
        val paint = brush
        paint.alpha = (alpha.coerceIn(0f, 1f) * 255 + .5f).toInt()
        c.withTranslation(origin.x, origin.y) {
            drawRoundRect(0f, 0f, extent.width, extent.height, r, r, paint)
        }
    }
}

@Composable
internal fun InteractionSource.pressure(enabled: Boolean = true): State<Float> {
    val pressed by collectIsPressedAsState()
    val focused by collectIsFocusedAsState()
    val hovered by collectIsHoveredAsState()
    return animateFloatAsState(
        when {
            !enabled -> 0f
            pressed -> 1f
            focused -> .64f
            hovered -> .36f
            else -> 0f
        }, spring(dampingRatio = .84f, stiffness = 670f), label = "Glass pressure",
    )
}

@Composable
internal fun Modifier.glassSurface(
    radius: Dp,
    base: Color = Shadow.colors.surface,
    strength: Float = .32f,
    raised: Boolean = false,
    interaction: InteractionSource? = null,
    enabled: Boolean = true,
    emphasis: Float = 0f,
): Modifier {
    val colors = Shadow.colors
    val material = remember { GlassMaterial() }
    val pressure = interaction?.pressure(enabled)
    val shape = RoundedCornerShape(radius)
    // Sample a shared light direction as surfaces scroll. Moving light does not
    // recompose their contents or start an animation loop.
    val position = remember { mutableFloatStateOf(0f) }
    val offset = if (raised) Modifier.onGloballyPositioned {
        val p = it.positionInRoot()
        position.floatValue = (p.x * .63f + p.y) / (it.size.width.coerceAtLeast(1) * 1.25f)
    } else Modifier
    val elevation = if (raised) 3.dp else 0.dp
    return then(offset)
        .shadow(elevation, shape, clip = false, ambientColor = Color(0x33112843), spotColor = Color(0x33112843))
        .clip(shape)
        .drawBehind {
            with(material) {
                drawGlass(colors, base, radius.toPx(), strength,
                    maxOf(emphasis, pressure?.value ?: 0f), position.floatValue)
            }
        }
}

// The lens displaces a soft, continuous light field. Distances, including the
// bevel and the caustic, are in physical pixels. No noise, clock or bitmap.
private const val MATERIAL = """
uniform float4 frame;
uniform float3 base;
uniform float3 tint;
uniform float4 light;
uniform float2 thumb;

float fog(float x) { return exp(-x*x); }

// xy = outward normal, z = signed distance to the rounded boundary.
float3 rounded(float2 p, float2 box, float r) {
    float2 k = abs(p) - box + r;
    float2 q = max(k, 0.);
    float d = length(q);
    float2 n = d > .001 ? q/d : (k.x > k.y ? float2(1.,0.) : float2(0.,1.));
    return float3(n*sign(p), d + min(max(k.x,k.y), 0.) - r);
}

float3 plate(float2 uv, float shift) {
    float day = light.x, relief = light.y;
    float2 ray = uv - float2(.80 + .16*shift, .12);
    float cloud = fog((ray.x + .20*ray.y)/.28) * fog(ray.y/.67);
    float bounce = fog((uv.x - .19 + .11*shift)/.24) * fog((uv.y-1.04)/.42);
    float3 cold = mix(float3(.29,.55,.74),tint,.52);
    float3 body = mix(base, cold, (.026 + .053*relief + .095*light.z + .051*day) * (cloud + .67*bounce));
    body += (1.-day) * float3(.012,.027,.038) * (cloud + .40*bounce);
    return body + (float3(1.) - body)*relief*.07*fog((uv.y-.10)/.28);
}

half4 main(float2 p) {
    float2 sz = frame.xy, mid = sz * .5;
    float dp = frame.w, day = light.x, depth = light.y, press = light.z;
    float shift = sin(light.w*1.6 + .42);
    float3 edge = rounded(p-mid, mid, frame.z);
    float2 n = edge.xy;
    float d = -edge.z / dp;
    float bevel = max(.24,min(frame.z/dp,1.3+depth*4.3+press*2.4));
    float slope = 1.-smoothstep(0.,bevel,d);
    float2 uv = p/sz;
    float2 sampleAt = (p - n*slope*bevel*dp*(1.7+.65*press))/sz;
    float3 color = plate(sampleAt,shift);
    float3 lamp = float3(.82,.94,1.);
    float key = clamp(dot(n,float2(-.45,-.89)),0.,1.);
    float rim = clamp(dot(n,float2(.58,.81)),0.,1.);
    float pool = fog((uv.x-.15-.14*shift)/.21) + .85*fog((uv.x-.83+.10*shift)/.14);
    float edgeLight = (.07+.72*key+.37*rim)*(.26+.84*pool);
    float band = fog((d-.52)/.49);
    float caustic = fog((d-bevel*.65)/(bevel*.55));
    color = mix(color, float3(.025,.095,.17), (.035+.088*day+.051*depth)*fog((d-.16)/.62));
    color += lamp*(.13 + .21*depth + .14*press) * edgeLight * band;
    color += lamp*edgeLight*caustic*(.018+.060*depth+.062*press);
    color += (1.-day)*float3(.031,.081,.13)*press*(.4+.6*pool);
    // Broad corner reflections and the thinner, displaced rim share the same normals.
    float large = smoothstep(25.,53.,mid.x/dp);
    float diag = n.x*n.y;
    float peak = fog((diag+.39+.10*shift)/.21);
    float ray = fog((sampleAt.x+.32*sampleAt.y-.91-.10*shift)/.12);
    float arc = (.16+.8*peak+.24*ray) * (.65+.35*abs(n.y));
    float gleam = large*(arc + .24*pool)*(.64+.35*press);
    float soft = fog((d-bevel*.77)/(bevel*1.3));
    float glint = fog((d-1.02)/.4);
    color = mix(color, float3(.29,.58,.84), day * gleam * (.22*soft + .26*band));
    color += mix(float3(.53,.81,1.), float3(1.), day)*gleam*(.56*glint+.061*soft);
    color += float3(.50,.74,1.)*peak*(1.-day)*(.12+.12*depth)*band;
    color += lamp*.26*depth*fog((d-.9)/.52)*key*key*key;
    if (thumb.y > 0.) {
        float r = mid.y - dp*(3.0-.55*press);
        float2 center = float2(thumb.x,mid.y);
        float3 lens = rounded(p-center,float2(thumb.y*.5,r),r);
        float h = clamp(1.+lens.z/r,0.,1.);
        float2 normal = lens.xy*h;
        float z = sqrt(max(0.,1.-h*h));
        float2 samplePos = p - normal*(.28+.65*z)*r;
        float3 below = plate(samplePos/sz,shift);
        float contact = fog((lens.z/dp-1.)/1.75);
        color *= 1.-contact*(.13+.19*max(0.,lens.y));
        float3 frost = mix(float3(.89,.95,1.),float3(.985,.995,1.),day);
        float3 pearl = mix(frost,below,.03+.22*pow(1.-z,1.3));
        pearl += lamp*.33*fog((normal.x+.32)/.48)*fog((normal.y+.58)/.22);
        pearl -= float3(.19,.14,.09)*pow(max(normal.y,0.),2.);
        pearl += lamp*(.14+.19*abs(lens.y))*fog((lens.z/dp+.78)/.42);
        color = mix(color,pearl,1.-smoothstep(-.6,.6,lens.z));
    }
    return half4(clamp(color,0.,1.),1.);
}
"""
