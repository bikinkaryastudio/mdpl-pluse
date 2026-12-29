package com.example.mdplpluse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Battery guard signal: pauses multi-layer translucent sheen/blur rendering
 * when battery drops below 20% or low-battery toggle is enabled manually.
 */
val LocalLowPowerGlassMode = compositionLocalOf { false }

/**
 * Neutral frosted dark Liquid Glass container:
 * - Pure neutral frosted white tint (8%–12% opacity) over #000000 / #0A0A0C
 * - Subtle crisp white hairline border (18% opacity)
 * - Rounded corners (20dp–28dp)
 * - Automatically simplifies to flat #0A0A0C surface in Low-Battery mode (<20%)
 */
@Composable
fun LiquidGlass(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevated: Boolean = false,
    accentBorder: Color? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val lowPowerMode = LocalLowPowerGlassMode.current
    val shape = RoundedCornerShape(cornerRadius)

    val borderBrush = if (accentBorder != null) {
        Brush.linearGradient(
            listOf(
                accentBorder.copy(alpha = 0.65f),
                accentBorder.copy(alpha = 0.25f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (lowPowerMode) 0.14f else 0.22f),
                Color.White.copy(alpha = if (lowPowerMode) 0.12f else 0.18f),
                Color.White.copy(alpha = if (lowPowerMode) 0.08f else 0.10f)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    }

    val containerModifier = if (lowPowerMode) {
        modifier
            .clip(shape)
            .background(Color(0xFF0A0A0C), shape)
    } else {
        val baseFill = if (elevated) {
            Color.White.copy(alpha = 0.12f)
        } else {
            Color.White.copy(alpha = 0.085f)
        }
        val sheenBrush = Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.10f),
                0.40f to Color.White.copy(alpha = 0.03f),
                0.75f to Color.Transparent,
                1.0f to Color.White.copy(alpha = 0.04f)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
        modifier
            .clip(shape)
            .background(Color(0xFF0A0A0C).copy(alpha = if (elevated) 0.82f else 0.72f), shape)
            .background(baseFill, shape)
            .background(sheenBrush, shape)
    }

    Box(
        modifier = containerModifier
            .drawBehind {
                val strokePx = 1.dp.toPx()
                val r = cornerRadius.toPx()
                drawRoundRect(
                    brush = borderBrush,
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = strokePx)
                )
            }
            .padding(contentPadding),
        content = content
    )
}
