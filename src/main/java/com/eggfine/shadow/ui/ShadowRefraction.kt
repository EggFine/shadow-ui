package com.eggfine.shadow.ui

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp

/**
 * Refract a transparent drawing using its live alpha contour. Keep labels and
 * accessibility targets outside this layer. Software rendering keeps the original.
 */
@Composable
fun Modifier.shadowRefraction(interactionSource: InteractionSource? = null): Modifier {
    if (!LocalView.current.isHardwareAccelerated) return this
    val lens = remember {
        try {
            RuntimeShader(ARTWORK)
        } catch (error: IllegalArgumentException) {
            android.util.Log.w("ShadowArt", "Keeping original artwork", error)
            null
        }
    } ?: return this
    val lift = interactionSource?.pressure()
    val light = Shadow.colors.canvas.luminance()
    return graphicsLayer {
        if (size.minDimension > 0f) {
            lens.setFloatUniform("frame", size.width, size.height, density, light)
            lens.setFloatUniform("pressure", lift?.value ?: 0f)
            renderEffect = RenderEffect.createRuntimeShaderEffect(lens, "art").asComposeRenderEffect()
        }
    }
}

/** Inset track for a preview or compact control nested in a larger card. */
@Composable
fun Modifier.shadowInset(radius: Dp = ShadowDimensions.controlRadius): Modifier {
    val c = Shadow.colors
    return glassSurface(radius, lerp(c.surface, c.track, .56f), strength = .42f)
}

private const val ARTWORK = """
uniform shader art;
uniform float4 frame;
uniform float pressure;
half4 main(float2 p) {
    float px = frame.z;
    float2 uv = p/frame.xy;
    float2 dx = float2(px*.62,0.);
    float2 dy = float2(0.,px*.62);
    float2 edge = float2(art.eval(p-dx).a-art.eval(p+dx).a, art.eval(p-dy).a-art.eval(p+dy).a);
    float2 lens = uv-.5;
    float power = max(0.,1.-dot(lens,lens)*3.4);
    float2 q = p-edge*(.21+pressure*.29)*px-lens*(power*pressure*4.8)*px;
    half4 sampleColor = art.eval(q);
    float a = sampleColor.a;
    float3 rgb = sampleColor.rgb;
    float day = smoothstep(.10,.8,frame.w);
    float spec = dot(edge,normalize(float2(-.63+.44*pressure,-1.)));
    float sky = smoothstep(-.4,.9,spec);
    float beam = .5+.5*cos((uv.x+.27*uv.y)*11.+.84*pressure);
    float3 cold = mix(float3(.47,.77,1.),float3(.18,.44,.65),day);
    float powerEdge = clamp(dot(edge,edge),0.,1.);
    rgb = mix(rgb,cold*a,powerEdge*(.24+.12*beam));
    rgb += a*powerEdge*sky*float3(.146,.19,.22)*(.32+.68*beam);
    rgb *= 1.-.13*powerEdge*max(0.,-spec);
    return half4(clamp(rgb,0.,a),a);
}
"""
