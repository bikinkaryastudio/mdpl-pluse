package com.example.mdplpluse.ui.components

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Battery guard signal: pauses multi-layer translucent sheen/blur rendering
 * when battery drops below 20% or low-battery toggle is enabled manually.
 */
val LocalLowPowerGlassMode = compositionLocalOf { false }

/**
 * Shared GraphicsLayer backdrop handle so floating Liquid Glass bars & sheets
 * can sample and real-time RenderEffect-blur the actual scrolled pixels behind them
 * on Android 12+ (API 31+), with seamless translucent frosted fallback on older APIs.
 */
@Stable
class LiquidGlassBackdropState(
    val layer: GraphicsLayer
) {
    var originInRoot by mutableStateOf(Offset.Zero)
    var frameTick by mutableIntStateOf(0)
}

val LocalGlassBackdrop = compositionLocalOf<LiquidGlassBackdropState?> { null }

@Composable
fun rememberLiquidGlassBackdropState(): LiquidGlassBackdropState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { LiquidGlassBackdropState(layer) }
}

/**
 * Marks a screen content container as the visual backdrop sampled by floating Liquid Glass.
 * MUST be placed on a sibling behind floating glass bars/sheets (never an ancestor of them).
 */
fun Modifier.liquidGlassBackdropSource(state: LiquidGlassBackdropState): Modifier =
    this
        .onGloballyPositioned { coords ->
            state.originInRoot = coords.positionInRoot()
        }
        .drawWithContent {
            state.layer.record {
                this@drawWithContent.drawContent()
            }
            drawLayer(state.layer)
        }

enum class GlassTint {
    DARK,
    LIGHT,
    SUBTLE
}

/**
 * True iOS Liquid Glass surface matching components/LiquidGlass.tsx:
 * 1. Real-time Android 12+ RenderEffect backdrop blur via Compose GraphicsLayer when available
 * 2. Translucent glass tint (clear frosted feel, never muddy opaque gray)
 * 3. Diagonal specular light sheen LinearGradient
 * 4. Asymmetric directional 1dp inner rim highlight (bright top-left, subtle bottom-right)
 * 5. Soft ambient shadow elevation
 */
@Composable
fun LiquidGlass(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevated: Boolean = false,
    tint: GlassTint = GlassTint.DARK,
    blurRadius: Dp = 22.dp,
    useBackdropBlur: Boolean = false,
    accentBorder: Color? = null,
    shadowElevation: Dp = if (elevated) 10.dp else 4.dp,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val lowPowerMode = LocalLowPowerGlassMode.current
    val backdrop = if (useBackdropBlur && !lowPowerMode) LocalGlassBackdrop.current else null
    val shape = RoundedCornerShape(cornerRadius)
    val density = LocalDensity.current
    val blurPx = with(density) { blurRadius.toPx() }
    val supportsRenderEffect = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    var glassPosInRoot by remember { mutableStateOf(Offset.Zero) }

    val tintColor = when {
        lowPowerMode -> Color(0xFF0A0A0C).copy(alpha = 0.94f)
        tint == GlassTint.LIGHT -> Color.White.copy(alpha = if (elevated) 0.22f else 0.16f)
        tint == GlassTint.SUBTLE -> Color(0xFF14161A).copy(alpha = if (backdrop != null) 0.26f else 0.42f)
        else -> Color(0xFF12151A).copy(alpha = if (backdrop != null) (if (elevated) 0.34f else 0.26f) else (if (elevated) 0.62f else 0.48f))
    }

    val sheenBrush = when (tint) {
        GlassTint.LIGHT -> Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.48f),
                0.35f to Color.White.copy(alpha = 0.16f),
                0.70f to Color.White.copy(alpha = 0.04f),
                1.0f to Color.White.copy(alpha = 0.20f)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
        else -> Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = if (elevated) 0.24f else 0.18f),
                0.35f to Color.White.copy(alpha = 0.07f),
                0.70f to Color.White.copy(alpha = 0.01f),
                1.0f to Color.White.copy(alpha = 0.09f)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    }

    // Directional top-left bright rim highlight matching iOS Liquid Glass specular edge
    val rimBrush = if (accentBorder != null) {
        Brush.linearGradient(
            colors = listOf(
                accentBorder.copy(alpha = 0.72f),
                accentBorder.copy(alpha = 0.32f),
                accentBorder.copy(alpha = 0.16f)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    } else {
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(
                    alpha = when {
                        lowPowerMode -> 0.16f
                        tint == GlassTint.LIGHT -> 0.72f
                        else -> 0.46f
                    }
                ),
                0.42f to Color.White.copy(
                    alpha = when {
                        lowPowerMode -> 0.12f
                        tint == GlassTint.LIGHT -> 0.36f
                        else -> 0.22f
                    }
                ),
                0.75f to Color.White.copy(alpha = if (tint == GlassTint.LIGHT) 0.22f else 0.12f),
                1.0f to Color.White.copy(alpha = if (tint == GlassTint.LIGHT) 0.26f else 0.09f)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    }

    Box(
        modifier = modifier
            .then(
                if (shadowElevation > 0.dp && !lowPowerMode) {
                    Modifier.shadow(
                        elevation = shadowElevation,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = 0.45f),
                        spotColor = Color.Black.copy(alpha = 0.55f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .onGloballyPositioned { coords ->
                if (useBackdropBlur) {
                    glassPosInRoot = coords.positionInRoot()
                }
            }
    ) {
        // Layer 1: Live blurred backdrop slice (Android 12+ RenderEffect)
        if (backdrop != null && supportsRenderEffect) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        renderEffect = BlurEffect(blurPx, blurPx, TileMode.Clamp)
                    }
            ) {
                val dx = glassPosInRoot.x - backdrop.originInRoot.x
                val dy = glassPosInRoot.y - backdrop.originInRoot.y
                translate(left = -dx, top = -dy) {
                    drawLayer(backdrop.layer)
                }
            }
        }

        // Layer 2 + 3 + 4: Base glass tint + diagonal specular sheen + directional inner rim
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(tintColor, shape)
                .then(if (!lowPowerMode) Modifier.background(sheenBrush, shape) else Modifier)
                .drawBehind {
                    val strokePx = 1.dp.toPx()
                    val r = cornerRadius.toPx()
                    drawRoundRect(
                        brush = rimBrush,
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = strokePx)
                    )
                }
        )

        // Content padded safely inside
        Box(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}
