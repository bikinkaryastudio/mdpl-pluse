package com.example.mdplpluse.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mdplpluse.data.WeatherFormatter
import com.example.mdplpluse.data.model.EarlyWarning
import com.example.mdplpluse.data.model.MountainSummary
import com.example.mdplpluse.ui.components.EmptyGlassState
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.theme.DangerCoral
import com.example.mdplpluse.ui.theme.FrostWhite
import com.example.mdplpluse.ui.theme.GlacierCyan
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.MistGray
import com.example.mdplpluse.ui.theme.SafeEmerald
import com.example.mdplpluse.ui.theme.SummitAmber
import kotlin.math.roundToInt

@Composable
fun AlertsScreen(
    warnings: List<EarlyWarning>,
    summaries: List<MountainSummary>,
    onOpenMountain: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val aqiRanked = remember(summaries) {
        summaries.filter { it.usAqi != null }.sortedByDescending { it.usAqi ?: 0 }.take(6)
    }

    val windiest = remember(summaries) {
        summaries.sortedByDescending { it.gustKmh }.take(3)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 112.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Peringatan & Udara",
                style = MaterialTheme.typography.displaySmall,
                color = FrostWhite
            )
            Text(
                text = "${warnings.size} peringatan BMKG aktif di wilayah pegunungan",
                style = MaterialTheme.typography.bodyMedium,
                color = MistGray
            )
        }

        if (warnings.isEmpty()) {
            item {
                EmptyGlassState(
                    icon = Icons.Rounded.CheckCircle,
                    title = "Semua Wilayah Terkendali",
                    description = "Tidak ada peringatan dini BMKG aktif saat ini."
                )
            }
        } else {
            items(warnings, key = { "${it.mountainSlug}_${it.title}" }) { warning ->
                LiquidGlass(
                    cornerRadius = 22.dp,
                    accentTint = DangerCoral,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenMountain(warning.mountainSlug) }
                        .testTag("alert_card_${warning.mountainSlug}"),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DangerCoral.copy(alpha = 0.28f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = "Peringatan",
                                    tint = SummitAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Gunung ${warning.mountainName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FrostWhite
                                )
                                Text(
                                    text = warning.pubDate.ifBlank { warning.author },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFD8C8),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = FrostWhite
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = warning.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SummitAmber
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = warning.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = FrostWhite.copy(alpha = 0.90f),
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Strongest Gusts Section
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Air,
                    contentDescription = null,
                    tint = GlacierCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Hembusan Angin Tertinggi",
                    style = MaterialTheme.typography.titleLarge,
                    color = FrostWhite
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                windiest.forEach { s ->
                    LiquidGlass(
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenMountain(s.meta.slug) },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Column {
                            Text(
                                text = s.meta.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = FrostWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${s.gustKmh.roundToInt()}",
                                style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMono),
                                color = SummitAmber
                            )
                            Text(
                                text = "km/j gust",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistGray
                            )
                        }
                    }
                }
            }
        }

        // Air Quality Ranking
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = SafeEmerald,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Kualitas Udara Puncak (US AQI)",
                    style = MaterialTheme.typography.titleLarge,
                    color = FrostWhite
                )
            }
        }

        items(aqiRanked, key = { "aqi_${it.meta.slug}" }) { s ->
            val (label, color) = WeatherFormatter.aqiCategory(s.usAqi)
            LiquidGlass(
                cornerRadius = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenMountain(s.meta.slug) },
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(color, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Gunung ${s.meta.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = FrostWhite
                        )
                        Text(
                            text = "PM2.5 ${s.pm25?.let { String.format("%.1f", it) } ?: "-"} µg/m³ • $label",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistGray
                        )
                    }
                    Text(
                        text = "AQI ${s.usAqi ?: "-"}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = color
                    )
                }
            }
        }
    }
}
