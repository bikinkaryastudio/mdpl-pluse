package com.example.mdplpluse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Native Jetpack Compose equivalent of the project's LiquidGlass.tsx component.
 * Recreates the translucent frosted glass base tint, diagonal specular sheen
 * gradient, and directional inner rim light (brighter top/left edges).
 */
@Composable
fun LiquidGlass(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    isLight: Boolean = false,
    accentTint: Color? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseFill = when {
        accentTint != null -> accentTint.copy(alpha = 0.22f)
        isLight -> Color.White.copy(alpha = 0.16f)
        else -> Color(0xFF101826).copy(alpha = 0.62f)
    }

    val sheenColors = if (isLight) {
        listOf(
            Color.White.copy(alpha = 0.40f),
            Color.White.copy(alpha = 0.14f),
            Color.White.copy(alpha = 0.03f),
            Color.White.copy(alpha = 0.16f)
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.20f),
            Color.White.copy(alpha = 0.06f),
            Color.White.copy(alpha = 0.01f),
            Color.White.copy(alpha = 0.07f)
        )
    }

    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isLight) 0.68f else 0.40f),
            Color.White.copy(alpha = if (isLight) 0.34f else 0.18f),
            Color.White.copy(alpha = if (isLight) 0.18f else 0.08f)
        ),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(baseFill, shape)
            .background(
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to sheenColors[0],
                        0.35f to sheenColors[1],
                        0.7f to sheenColors[2],
                        1.0f to sheenColors[3]
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                ),
                shape = shape
            )
            .drawBehind {
                val strokePx = 1.dp.toPx()
                val r = cornerRadius.toPx()
                drawRoundRect(
                    brush = rimBrush,
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = strokePx, pathEffect = PathEffect.cornerPathEffect(r))
                )
            }
            .padding(contentPadding),
        content = content
    )
}
