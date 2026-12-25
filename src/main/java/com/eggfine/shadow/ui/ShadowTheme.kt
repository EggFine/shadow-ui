package com.eggfine.shadow.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Keep a constant corner offset between a surface and a control nested inside it. */
object ShadowDimensions {
    val pageInset = 20.dp
    val surfaceRadius = 22.dp
    val controlInset = 5.dp
    val controlRadius = surfaceRadius - controlInset
    val itemGap = 12.dp
    val groupGap = 20.dp
}

@Immutable
data class ShadowColors(
    val canvas: Color,
    val surface: Color,
    val ink: Color,
    val muted: Color,
    val stroke: Color,
    val track: Color,
    val selected: Color,
    val accent: Color = Color(0xFF237CBC),
    val onAccent: Color = Color.White,
)

val ShadowNight = ShadowColors(
    canvas = Color(0xFF090B0E),
    surface = Color(0xFF16191E),
    ink = Color(0xFFF4F7FA),
    muted = Color(0xFFA1A9B3),
    stroke = Color(0xFF2A2F35),
    track = Color(0xFF393F47),
    selected = Color(0xFF333942),
    accent = Color(0xFF91CBF7),
    onAccent = Color(0xFF09131D),
)
val ShadowDay = ShadowColors(
    canvas = Color(0xFFF2F4F7),
    surface = Color.White,
    ink = Color(0xFF14171D),
    muted = Color(0xFF606972),
    stroke = Color(0xFFE7EBEF),
    track = Color(0xFFD3DAE1),
    selected = Color(0xFFE6EBF1),
)

@Immutable
data class ShadowType(
    val display: TextStyle = TextStyle(fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.8).sp),
    val title: TextStyle = TextStyle(fontSize = 22.sp, lineHeight = 29.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.6).sp),
    val body: TextStyle = TextStyle(fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Medium),
    val label: TextStyle = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    val caption: TextStyle = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
)

private val LocalColors = staticCompositionLocalOf { ShadowNight }
private val LocalType = staticCompositionLocalOf { ShadowType() }

object Shadow {
    val colors: ShadowColors @Composable get() = LocalColors.current
    val type: ShadowType @Composable get() = LocalType.current
}

@Composable
fun ShadowTheme(
    dark: Boolean = isSystemInDarkTheme(),
    lightColors: ShadowColors = ShadowDay,
    darkColors: ShadowColors = ShadowNight,
    typography: ShadowType = ShadowType(),
    content: @Composable () -> Unit,
) {
    val palette = if (dark) darkColors else lightColors
    @Composable fun tone(color: Color): Color {
        val value by animateColorAsState(color, tween(300), label = "Shadow palette")
        return value
    }
    val colors = with(palette) {
        ShadowColors(
            tone(canvas), tone(surface), tone(ink), tone(muted), tone(stroke), tone(track), tone(selected),
            tone(accent), tone(onAccent),
        )
    }
    CompositionLocalProvider(LocalColors provides colors, LocalType provides typography, content = content)
}

@Composable
fun ShadowText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = Shadow.type.body,
    color: Color = Shadow.colors.ink,
    maxLines: Int = Int.MAX_VALUE,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(color = color),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}
