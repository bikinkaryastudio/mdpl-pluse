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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mdplpluse.data.WeatherFormatter
import com.example.mdplpluse.data.model.EarlyWarning
import com.example.mdplpluse.data.model.MountainMeta
import com.example.mdplpluse.data.model.MountainSummary
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.components.MountainListCard
import com.example.mdplpluse.ui.components.MountainPhoto
import com.example.mdplpluse.ui.components.SafetyPill
import com.example.mdplpluse.ui.theme.CautionGold
import com.example.mdplpluse.ui.theme.DangerCoral
import com.example.mdplpluse.ui.theme.FrostWhite
import com.example.mdplpluse.ui.theme.GlacierCyan
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.MistGray
import com.example.mdplpluse.ui.theme.SafeEmerald
import com.example.mdplpluse.ui.theme.SummitAmber
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    summaries: List<MountainSummary>,
    warnings: List<EarlyWarning>,
    favorites: Set<String>,
    onOpenMountain: (String) -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val featured = remember(summaries, favorites) {
        val favs = summaries.filter { it.meta.slug in favorites }
        val others = summaries.filter { it.meta.slug !in favorites }
        (favs + others).take(6)
    }

    val coldest = remember(summaries) { summaries.minByOrNull { it.currentTempC } }
    val windiest = remember(summaries) { summaries.maxByOrNull { it.windKmh } }
    val safeCount = remember(summaries) { summaries.count { it.activeWarningsCount == 0 && it.rainProbPct < 60 } }
    val updatedLabel = remember(summaries) {
        summaries.firstOrNull()?.updatedAt?.let { WeatherFormatter.formatTimestamp(it) } ?: "28 Des 2026"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 112.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(listOf(GlacierCyan, Color(0xFF1D6EA5)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Terrain,
                                contentDescription = null,
                                tint = FrostWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "MDPL Pluse+",
                            style = MaterialTheme.typography.headlineMedium,
                            color = FrostWhite
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Pemantauan • $updatedLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = MistGray
                    )
                }

                LiquidGlass(
                    cornerRadius = 50.dp,
                    modifier = Modifier
                        .clickable(onClick = onOpenExplore)
                        .testTag("home_search_button"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Cari gunung",
                            tint = GlacierCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Cari",
                            style = MaterialTheme.typography.labelLarge,
                            color = FrostWhite
                        )
                    }
                }
            }
        }

        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(212.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .clickable {
                        featured.firstOrNull()?.let { onOpenMountain(it.meta.slug) }
                    }
                    .testTag("home_hero_card")
            ) {
                val heroMountain = featured.firstOrNull()
                MountainPhoto(
                    imageUrl = heroMountain?.meta?.imageUrl
                        ?: MountainMeta.imageUrlForSlug("semeru"),
                    contentDescription = heroMountain?.meta?.name?.let { "Panorama Gunung $it" }
                        ?: "Panorama Gunung Indonesia",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.15f),
                                    Color(0xFF070B12).copy(alpha = 0.45f),
                                    Color(0xFF070B12).copy(alpha = 0.90f)
                                )
                            )
                        )
                )

                // Top floating pill
                LiquidGlass(
                    cornerRadius = 50.dp,
                    isLight = false,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(SafeEmerald, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "30 Gunung • 23.856 Puncak",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = FrostWhite
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Text(
                        text = "Cuaca Puncak\nPer Pos Pendakian",
                        style = MaterialTheme.typography.displaySmall,
                        color = FrostWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Open-Meteo, prakiraan resmi BMKG, kualitas udara & peta jalur GeoJSON dalam satu genggaman.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistGray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // BMKG Active Early Warning Ticker
        if (warnings.isNotEmpty()) {
            item {
                LiquidGlass(
                    cornerRadius = 22.dp,
                    accentTint = DangerCoral,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenAlerts)
                        .testTag("home_warning_ticker"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DangerCoral.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = "Peringatan dini BMKG",
                                tint = SummitAmber,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${warnings.size} Peringatan Dini BMKG Aktif",
                                style = MaterialTheme.typography.labelLarge,
                                color = FrostWhite
                            )
                            Text(
                                text = warnings.firstOrNull()?.title ?: "",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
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
                }
            }
        }

        // Atmospheric Summary Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickStatGlass(
                    icon = Icons.Rounded.AcUnit,
                    iconTint = GlacierCyan,
                    label = "Terdingin",
                    value = coldest?.let { "${it.currentTempC.roundToInt()}°C" } ?: "-",
                    caption = coldest?.meta?.name ?: "",
                    modifier = Modifier.weight(1f),
                    onClick = { coldest?.let { onOpenMountain(it.meta.slug) } }
                )
                QuickStatGlass(
                    icon = Icons.Rounded.Air,
                    iconTint = SummitAmber,
                    label = "Terangin",
                    value = windiest?.let { "${it.windKmh.roundToInt()} km/j" } ?: "-",
                    caption = windiest?.meta?.name ?: "",
                    modifier = Modifier.weight(1f),
                    onClick = { windiest?.let { onOpenMountain(it.meta.slug) } }
                )
                QuickStatGlass(
                    icon = Icons.Rounded.Landscape,
                    iconTint = SafeEmerald,
                    label = "Kondusif",
                    value = "$safeCount/30",
                    caption = "Gunung",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenExplore
                )
            }
        }

        // Featured Carousel
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gunung Pilihan",
                    style = MaterialTheme.typography.titleLarge,
                    color = FrostWhite
                )
                Text(
                    text = "Lihat semua",
                    style = MaterialTheme.typography.labelLarge,
                    color = GlacierCyan,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenExplore)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(featured, key = { it.meta.slug }) { item ->
                    FeaturedMountainCard(
                        summary = item,
                        isFavorite = item.meta.slug in favorites,
                        onClick = { onOpenMountain(item.meta.slug) }
                    )
                }
            }
        }

        // Full Monitored List Header
        item {
            Text(
                text = "Pantauan Populer",
                style = MaterialTheme.typography.titleLarge,
                color = FrostWhite
            )
        }

        items(summaries.take(8), key = { "list_${it.meta.slug}" }) { summary ->
            MountainListCard(
                summary = summary,
                onClick = { onOpenMountain(summary.meta.slug) }
            )
        }
    }
}

@Composable
private fun QuickStatGlass(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    caption: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlass(
        cornerRadius = 20.dp,
        modifier = modifier.clickable(onClick = onClick),
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold
                ),
                color = FrostWhite,
                maxLines = 1
            )
            Text(
                text = caption.ifBlank { label },
                style = MaterialTheme.typography.labelSmall,
                color = MistGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeaturedMountainCard(
    summary: MountainSummary,
    isFavorite: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(178.dp)
            .height(216.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("featured_${summary.meta.slug}")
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
                        colors = listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.20f),
                            Color(0xFF070B12).copy(alpha = 0.90f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SafetyPill(level = summary.safetyLevel, compact = true)
            if (isFavorite) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Favorit",
                    tint = CautionGold,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = "${summary.meta.mdpl} mdpl",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                color = GlacierCyan
            )
            Text(
                text = summary.meta.name,
                style = MaterialTheme.typography.titleLarge,
                color = FrostWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            LiquidGlass(
                cornerRadius = 14.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = WeatherFormatter.iconForWmo(summary.weatherCode),
                        contentDescription = null,
                        tint = SummitAmber,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${summary.currentTempC.roundToInt()}°C",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = FrostWhite
                    )
                    Text(
                        text = "• ${summary.windKmh.roundToInt()} km/j",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistGray
                    )
                }
            }
        }
    }
}
