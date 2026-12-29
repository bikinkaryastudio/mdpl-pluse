package com.example.mdplpluse.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.mdplpluse.R
import com.example.mdplpluse.data.WeatherFormatter
import com.example.mdplpluse.data.model.MountainSummary
import com.example.mdplpluse.data.model.SafetyLevel
import com.example.mdplpluse.ui.theme.CautionGold
import com.example.mdplpluse.ui.theme.DangerCoral
import com.example.mdplpluse.ui.theme.FrostWhite
import com.example.mdplpluse.ui.theme.GlacierCyan
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.MistGray
import com.example.mdplpluse.ui.theme.PhotoPlaceholderDark
import com.example.mdplpluse.ui.theme.SafeEmerald
import com.example.mdplpluse.ui.theme.SummitAmber
import kotlin.math.roundToInt

enum class AppTab(
    val route: String,
    val label: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector
) {
    HOME("home", "Beranda", Icons.Rounded.Home, Icons.Outlined.Home),
    EXPLORE("explore", "Jelajah", Icons.Rounded.Explore, Icons.Outlined.Explore),
    MAP("map", "Peta", Icons.Rounded.Map, Icons.Outlined.Map),
    ALERTS("alerts", "Peringatan", Icons.Rounded.Notifications, Icons.Outlined.Notifications)
}

@Composable
fun AlpineBackdrop(modifier: Modifier = Modifier) {
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_alpine_night) else null
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        AsyncImage(
            model = R.drawable.img_alpine_night,
            contentDescription = null,
            placeholder = preview,
            error = preview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF070B12).copy(alpha = 0.35f),
                            Color(0xFF070B12).copy(alpha = 0.55f),
                            Color(0xFF070B12).copy(alpha = 0.85f)
                        )
                    )
                )
        )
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

@Composable
fun FloatingGlassNavBar(
    currentTab: AppTab,
    alertBadgeCount: Int,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlass(
            cornerRadius = 32.dp,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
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
                        targetValue = if (selected) GlacierCyan else MistGray,
                        animationSpec = spring(),
                        label = "navTint"
                    )
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) GlacierCyan.copy(alpha = 0.18f) else Color.Transparent,
                        animationSpec = spring(),
                        label = "navPill"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(pillBg)
                            .clickable { onSelect(tab) }
                            .testTag("nav_${tab.route}")
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box {
                                Icon(
                                    imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier.size(22.dp)
                                )
                                if (tab == AppTab.ALERTS && alertBadgeCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(8.dp)
                                            .background(DangerCoral, CircleShape)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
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
    SafetyLevel.SAFE -> SafeEmerald
    SafetyLevel.CAUTION -> CautionGold
    SafetyLevel.DANGER -> DangerCoral
}

@Composable
fun SafetyPill(
    level: SafetyLevel,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val color = safetyColor(level)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.18f))
            .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = if (compact) when (level) {
                SafetyLevel.SAFE -> "Aman"
                SafetyLevel.CAUTION -> "Waspada"
                SafetyLevel.DANGER -> "Risiko"
            } else level.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            maxLines = 1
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
                    .size(72.dp)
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
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.58f))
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
                    color = FrostWhite,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = summary.meta.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = FrostWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (summary.activeWarningsCount > 0) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Peringatan dini aktif",
                            tint = SummitAmber,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Text(
                    text = "${summary.meta.province} • ${summary.posCount} pos",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MistGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SafetyPill(level = summary.safetyLevel, compact = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = GlacierCyan,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${summary.rainProbPct}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MistGray
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Air,
                            contentDescription = null,
                            tint = MistGray,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${summary.windKmh.roundToInt()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MistGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Icon(
                    imageVector = WeatherFormatter.iconForWmo(summary.weatherCode),
                    contentDescription = WeatherFormatter.describeWmo(summary.weatherCode),
                    tint = if (summary.weatherCode >= 61) GlacierCyan else SummitAmber,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = WeatherFormatter.formatTemp(summary.currentTempC),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold
                    ),
                    color = FrostWhite
                )
                Text(
                    text = WeatherFormatter.describeWmo(summary.weatherCode).take(12),
                    style = MaterialTheme.typography.labelSmall,
                    color = MistGray,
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
                tint = GlacierCyan,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = FrostWhite
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MistGray
            )
        }
    }
}
