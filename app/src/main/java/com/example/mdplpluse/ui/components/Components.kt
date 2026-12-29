package com.example.mdplpluse.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Terrain
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.mdplpluse.data.WeatherFormatter
import com.example.mdplpluse.data.model.MountainSummary
import com.example.mdplpluse.data.model.SafetyLevel
import com.example.mdplpluse.data.model.TrailStatus
import com.example.mdplpluse.ui.theme.ForestBrand
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.PhotoPlaceholderDark
import com.example.mdplpluse.ui.theme.PureBlack
import com.example.mdplpluse.ui.theme.StatusClosed
import com.example.mdplpluse.ui.theme.StatusOpen
import com.example.mdplpluse.ui.theme.StatusWarning
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary
import com.example.mdplpluse.ui.theme.TrailOrange
import kotlin.math.roundToInt

enum class AppTab(
    val route: String,
    val label: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector
) {
    JELAJAH("jelajah", "Jelajah", Icons.Rounded.Explore, Icons.Outlined.Explore),
    PETA_3D("peta_3d", "Peta 3D", Icons.Rounded.Terrain, Icons.Outlined.Terrain),
    HUNTER("hunter", "Hunter", Icons.Rounded.MilitaryTech, Icons.Outlined.MilitaryTech),
    PROFIL("profil", "Profil", Icons.Rounded.Person, Icons.Outlined.Person)
}

@Composable
fun PureBlackBackdrop(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
    )
}

/**
 * Minimalist "M" mountain line logo mark drawn directly on top of hero imagery
 * (no dark square box, no adjacent text by default for the clean Figma / Netflix top bar).
 */
@Composable
fun MdplLogoMark(
    modifier: Modifier = Modifier,
    showLabel: Boolean = false,
    withBadge: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val markCanvas: @Composable () -> Unit = {
            Canvas(modifier = Modifier.size(width = 30.dp, height = 22.dp)) {
                val w = size.width
                val h = size.height
                val mountainM = Path().apply {
                    moveTo(w * 0.06f, h * 0.86f)
                    lineTo(w * 0.30f, h * 0.22f)
                    lineTo(w * 0.48f, h * 0.62f)
                    lineTo(w * 0.68f, h * 0.14f)
                    lineTo(w * 0.94f, h * 0.86f)
                }
                // Soft shadow stroke directly under mark for crisp legibility over bright sky
                drawPath(
                    path = mountainM,
                    color = Color.Black.copy(alpha = 0.42f),
                    style = Stroke(
                        width = 4.2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                drawPath(
                    path = mountainM,
                    color = Color.White,
                    style = Stroke(
                        width = 2.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        if (withBadge) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ForestBrand),
                contentAlignment = Alignment.Center
            ) {
                markCanvas()
            }
        } else {
            markCanvas()
        }

        if (showLabel) {
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "MDPL Pluse+",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp
                ),
                color = TextPrimary
            )
        }
    }
}

@Composable
fun MountainPhoto(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val placeholderPainter = remember { ColorPainter(PhotoPlaceholderDark) }
    val request = remember(imageUrl, context) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        placeholder = placeholderPainter,
        error = placeholderPainter,
        fallback = placeholderPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier.background(PhotoPlaceholderDark)
    )
}

/**
 * True translucent frosted Liquid Glass Floating Bottom Navigation Bar:
 * - Real-time RenderEffect blur on Android 12+ via GraphicsLayer backdrop sampling
 * - Crisp 1dp top-left specular white hairline border
 * - Monochrome iOS style: active tab uses soft white frosted pill + crisp white icon/label (no orange)
 * - Tiny Trail Orange dot only when Live Track is actively recording on Peta 3D
 */
@Composable
fun FloatingGlassNavBar(
    currentTab: AppTab,
    isTrackingActive: Boolean,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlass(
            cornerRadius = 32.dp,
            elevated = true,
            tint = GlassTint.DARK,
            blurRadius = 26.dp,
            useBackdropBlur = true,
            shadowElevation = 14.dp,
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val tint by animateColorAsState(
                        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.62f),
                        animationSpec = spring(),
                        label = "navTint"
                    )
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) Color.White.copy(alpha = 0.16f) else Color.Transparent,
                        animationSpec = spring(),
                        label = "navPill"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(26.dp))
                            .background(pillBg)
                            .then(
                                if (selected) {
                                    Modifier.drawBehind {
                                        val r = 26.dp.toPx()
                                        drawRoundRect(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.34f),
                                                    Color.White.copy(alpha = 0.06f)
                                                )
                                            ),
                                            cornerRadius = CornerRadius(r, r),
                                            style = Stroke(width = 0.8.dp.toPx())
                                        )
                                    }
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onSelect(tab) }
                            .testTag("nav_${tab.route}")
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box {
                                Icon(
                                    imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier.size(21.dp)
                                )
                                if (tab == AppTab.PETA_3D && isTrackingActive) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(6.dp)
                                            .background(TrailOrange, CircleShape)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = tint,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

fun safetyColor(level: SafetyLevel): Color = when (level) {
    SafetyLevel.SAFE -> StatusOpen
    SafetyLevel.CAUTION -> StatusWarning
    SafetyLevel.DANGER -> StatusClosed
}

@Composable
fun TrailStatusBadge(
    status: TrailStatus,
    modifier: Modifier = Modifier
) {
    val color = if (status == TrailStatus.DIBUKA) StatusOpen else StatusClosed
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            ),
            color = color
        )
    }
}

@Composable
fun MountainListCard(
    summary: MountainSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlass(
        cornerRadius = 22.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("mountain_card_${summary.meta.slug}"),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                MountainPhoto(
                    imageUrl = summary.meta.imageUrl,
                    contentDescription = summary.meta.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f))
                            )
                        )
                )
                Text(
                    text = "${summary.meta.mdpl}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = TextPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.meta.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${summary.meta.province} • ${summary.posCount} pos",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TrailStatusBadge(
                        status = if (summary.activeWarningsCount > 0) TrailStatus.DITUTUP else TrailStatus.DIBUKA
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = summary.rainProbPct?.let { "$it%" } ?: "—",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Air,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = summary.windKmh?.let { "${it.roundToInt()}" } ?: "—",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Icon(
                    imageVector = WeatherFormatter.iconForWmo(summary.weatherCode),
                    contentDescription = WeatherFormatter.describeWmo(summary.weatherCode),
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = WeatherFormatter.formatTemp(summary.currentTempC),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary
                )
                Text(
                    text = WeatherFormatter.describeWmo(summary.weatherCode).take(12),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun EmptyGlassState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    LiquidGlass(
        cornerRadius = 24.dp,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}
