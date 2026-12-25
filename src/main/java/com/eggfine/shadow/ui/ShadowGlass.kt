package com.eggfine.shadow.ui

import android.graphics.Paint
import android.graphics.RuntimeShader
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas

/** A capsule in a centered unit square. Radius is a fraction of the shorter side. */
@Immutable
data class GlassStroke(val start: Offset, val end: Offset, val radius: Float) {
    init {
        require(start != end && radius > 0f && radius <= .5f)
        require(start.x in 0f..1f && start.y in 0f..1f && end.x in 0f..1f && end.y in 0f..1f)
    }
}

/**
 * A two-layer optical mark over a solid surface. The front lens displaces the back
 * stroke. No bitmaps, screen capture or continuous frame loop are required.
 */
@Composable
fun ShadowGlass(
    front: GlassStroke,
    back: GlassStroke,
    modifier: Modifier = Modifier,
    background: Color = Shadow.colors.canvas,
    animateEntrance: Boolean = true,
) {
    val shader = remember {
        try {
            RuntimeShader(GLASS_SOURCE)
        } catch (error: IllegalArgumentException) {
            android.util.Log.w("ShadowGlass", "AGSL compilation failed", error)
            null
        }
    }
    val paint = remember(shader) { Paint().apply { this.shader = shader } }
    val focus = remember(animateEntrance) { Animatable(if (animateEntrance) 0f else 1f) }
    LaunchedEffect(focus) {
        if (animateEntrance) focus.animateTo(1f, tween(810, easing = CubicBezierEasing(.19f, .8f, .23f, 1f)))
    }
    val fallbackColor = Shadow.colors.ink
    Canvas(modifier) {
        val side = size.minDimension
        if (side <= 0f) return@Canvas
        drawIntoCanvas { canvas ->
            val target = canvas.nativeCanvas
            if (shader != null && target.isHardwareAccelerated) {
                shader.setFloatUniform("bounds", size.width, size.height)
                shader.setFloatUniform("base", background.red, background.green, background.blue)
                shader.setFloatUniform("focus", focus.value)
                shader.setFloatUniform("lensA", front.start.x, front.start.y, front.end.x, front.end.y)
                shader.setFloatUniform("lensB", back.start.x, back.start.y, back.end.x, back.end.y)
                shader.setFloatUniform("radii", front.radius, back.radius)
                target.drawRect(0f, 0f, size.width, size.height, paint)
            } else {
                val origin = center - Offset(side, side) / 2f
                for (line in listOf(back, front)) {
                    val a = origin + line.start * side
                    val b = origin + line.end * side
                    drawLine(fallbackColor.copy(alpha = .7f), a, b, line.radius * side * 2f, StrokeCap.Round)
                    drawLine(background, a, b, line.radius * side * 1.77f, StrokeCap.Round)
                }
            }
        }
    }
}

private const val GLASS_SOURCE = """
uniform float2 bounds;
uniform float3 base;
uniform float focus;
uniform float4 lensA;
uniform float4 lensB;
uniform float2 radii;

float bell(float x) { return exp(-x*x); }

// xy is the vector from the capsule axis, z its longitudinal coordinate.
float3 field(float2 p, float4 line, float r) {
    float2 d = line.zw - line.xy;
    float t = clamp(dot(p - line.xy, d) / dot(d, d), 0., 1.);
    return float3((p - line.xy - d*t)/r, t);
}

float3 glass(float3 under, float3 f, float px, float day) {
    float h = length(f.xy);
    float2 n = f.xy / sqrt(dot(f.xy, f.xy) + .024);
    float d = h - 1.;
    float z = sqrt(max(0., 1. - h*h));
    float inside = 1. - smoothstep(-px, px, d);
    float key = max(dot(n, float2(-.47,-.883)), 0.);
    float rim = max(dot(n, float2(.42,.907)), 0.);
    float pool = bell((f.z - .09)/.14) + .9*bell((f.z - .86)/.115);
    float spec = pow(key, 7.)*.8 + pow(rim, 6.);
    float patch = bell((f.z - .33 - n.y*.17)/.105);
    float sparkle = .11 + spec * (.12 + .95*pool) + pool*.42 + .72*patch;
    float soft = (1. - focus)*.24;
    float fresnel = pow(1. - z, 1.5);
    float3 ice = float3(.44,.79,1.);
    float3 fog = float3(.71,.89,1.) * (.021 + .124*pool + .115*spec + .21*patch);
    float3 body = mix(under, mix(float3(.06,.105,.13), float3(.44,.57,.66),day), .28 + .13*day);
    body += fog * (bell((d+.31)/.43) + .12*z);
    body += float3(.14,.17,.19) * bell((f.z-.63)/.19) * bell((f.x-.21)/.85)*(1.-day);
    body = mix(body, float3(.10,.24,.33), fresnel*.62);
    float3 c = mix(under, body, inside);
    c += ice * bell(d/.39)*(.019+.084*pool+.13*patch)*(1.-day);
    c -= float3(.56,.46,.38) * bell((d-.014)/(.087+soft)) * day * .94;
    c += ice * bell((d+.19)/(.048 + px + soft)) * sparkle * .49;
    c += mix(ice, float3(1.), .69) * bell((d+.045)/(.031 + px*.65 + soft)) * sparkle;
    c += float3(1.,.92,.79) * pool * pow(rim, 4.) * bell((d+.27)/.24)*.51;
    c += float3(.58,.37,.14) * bell((f.z-.81)/.062) * bell((d+.112)/.11) * rim;
    return c;
}

half4 main(float2 xy) {
    float side = min(bounds.x, bounds.y);
    float2 q = (xy - .5*bounds)/side;
    float2 p = q * (1. + .13*(1.-focus)) + .5;
    float day = smoothstep(.14,.86, dot(base, float3(.21,.72,.07)));
    float3 a = field(p, lensA, radii.x);
    float bend = max(0., 1. - dot(a.xy,a.xy)) * focus;
    float3 b = field(p - a.xy*bend*radii.x*1.58, lensB, radii.y);
    float3 c = base;
    float2 ray = p - lensB.xy;
    float2 axis = normalize(lensB.zw - lensB.xy);
    float caustic = bell(dot(ray, float2(-axis.y, axis.x))/.058)*bell(dot(ray,axis)/.24);
    float2 scatter = p - lensA.zw;
    caustic += bell((scatter.x + scatter.y - .115)/.066) * bell(scatter.y/.18);
    c += mix(float3(.071,.135,.185), float3(-.13,-.08,-.03), day)*caustic;
    c = glass(c, b, .82/(side*radii.y), day);
    c = mix(c, base, bend*.58);
    c = glass(c, a, .82/(side*radii.x), day);
    float mask = 1. - smoothstep(.41,.5,max(abs(q.x),abs(q.y)));
    return half4(mix(base,c,mask*focus), 1.);
}
"""
