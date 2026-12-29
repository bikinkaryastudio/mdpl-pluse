package com.example.mdplpluse.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.mdplpluse.data.model.MountainDetail
import com.example.mdplpluse.ui.components.ForecastSparkChart
import com.example.mdplpluse.ui.components.LiquidGlass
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
fun MountainDetailScreen(
    detail: MountainDetail?,
    isLoading: Boolean,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenMap: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    if (isLoading || detail == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = GlacierCyan)
        }
        return
    }

    val meta = detail.summary.meta
    var selectedPosIdx by remember(meta.slug) {
        mutableIntStateOf((detail.positions.size - 1).coerceAtLeast(0))
    }
    LaunchedEffect(detail.positions.size) {
        if (selectedPosIdx >= detail.positions.size) {
            selectedPosIdx = (detail.positions.size - 1).coerceAtLeast(0)
        }
    }

    val activePos = detail.positions.getOrNull(selectedPosIdx)
    val refIdx = remember(activePos) {
        activePos?.hourly?.indexOfFirst { it.isoTime.endsWith("T10:00") }?.takeIf { it >= 0 } ?: 0
    }
    val current = activePos?.hourly?.getOrNull(refIdx)
    val aqNow = detail.airQuality.getOrNull(refIdx) ?: detail.airQuality.firstOrNull()
    val (aqiLabel, aqiColor) = WeatherFormatter.aqiCategory(aqNow?.usAqi)

    val gearList = remember(current, meta.isActiveVolcano) {
        WeatherFormatter.gearRecommendations(
            tempC = current?.tempC ?: detail.summary.currentTempC,
            windKmh = current?.windKmh ?: detail.summary.windKmh,
            rainProbPct = current?.rainProbPct ?: detail.summary.rainProbPct,
            visibilityM = current?.visibilityM ?: detail.summary.visibilityM,
            isVolcano = meta.isActiveVolcano
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Header Photo
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                ) {
                    MountainPhoto(
                        imageUrl = meta.imageUrl,
                        contentDescription = meta.name,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF070B12).copy(alpha = 0.55f),
                                        Color.Transparent,
                                        Color(0xFF070B12).copy(alpha = 0.85f),
                                        Color(0xFF070B12)
                                    )
                                )
                            )
                    )

                    // Top Floating Glass Back & Favorite
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LiquidGlass(cornerRadius = 50.dp) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("detail_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = FrostWhite
                                )
                            }
                        }

                        LiquidGlass(cornerRadius = 50.dp) {
                            IconButton(
                                onClick = { onToggleFavorite(meta.slug) },
                                modifier = Modifier.testTag("detail_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Simpan gunung favorit",
                                    tint = if (isFavorite) CautionGold else FrostWhite
                                )
                            }
                        }
                    }

                    // Bottom Summit Title & Temp
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SafetyPill(level = detail.summary.safetyLevel)
                            if (meta.isActiveVolcano) {
                                LiquidGlass(
                                    cornerRadius = 50.dp,
                                    accentTint = DangerCoral,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = SummitAmber,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Gunung Api",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = FrostWhite
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Gunung ${meta.name}",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = FrostWhite
                                )
                                Text(
                                    text = "${meta.subtitle} • ${meta.mdpl} mdpl",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MistGray
                                )
                            }
                            Text(
                                text = current?.let { WeatherFormatter.formatTemp(it.tempC) }
                                    ?: WeatherFormatter.formatTemp(detail.summary.currentTempC),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = JetBrainsMono,
                                    fontSize = 42.sp
                                ),
                                color = FrostWhite
                            )
                        }
                    }
                }
            }

            // Active BMKG Warnings
            if (detail.warnings.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        detail.warnings.forEach { w ->
                            LiquidGlass(
                                cornerRadius = 20.dp,
                                accentTint = DangerCoral,
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = "Peringatan dini",
                                        tint = SummitAmber,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = w.title,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = FrostWhite
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = w.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFFFFE4DA)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Per-Pos Checkpoint Selector
            if (detail.positions.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = "Cuaca Per Pos Pendakian",
                            style = MaterialTheme.typography.titleLarge,
                            color = FrostWhite
                        )
                        Text(
                            text = activePos?.let { "${it.name} • ${it.elevationM} mdpl (${it.timezoneAbbr})" } ?: "",
                            style = MaterialTheme.typography.labelMedium,
                            color = GlacierCyan
                        )
                    }
                }

                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(detail.positions) { idx, pos ->
                            val selected = idx == selectedPosIdx
                            LiquidGlass(
                                cornerRadius = 50.dp,
                                accentTint = if (selected) GlacierCyan else null,
                                modifier = Modifier
                                    .clickable { selectedPosIdx = idx }
                                    .testTag("pos_chip_$idx"),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = pos.name,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                        color = if (selected) FrostWhite else MistGray,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${pos.elevationM}m",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMono,
                                            fontSize = 10.sp
                                        ),
                                        color = if (selected) GlacierCyan else MistGray.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Key Weather Metrics Grid
            if (current != null) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricTile(
                                icon = Icons.Rounded.Thermostat,
                                tint = SummitAmber,
                                label = "Terasa Seperti",
                                value = "${current.apparentTempC.roundToInt()}°C",
                                caption = WeatherFormatter.describeWmo(current.weatherCode),
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                icon = Icons.Rounded.Air,
                                tint = GlacierCyan,
                                label = "Angin & Gust",
                                value = "${current.windKmh.roundToInt()}/${current.gustKmh.roundToInt()}",
                                caption = "km/j • ${WeatherFormatter.compassDirection(current.windDirDeg)} (${current.windDirDeg}°)",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricTile(
                                icon = Icons.Rounded.WaterDrop,
                                tint = GlacierCyan,
                                label = "Peluang Hujan",
                                value = "${current.rainProbPct}%",
                                caption = "Curah ${String.format("%.1f", current.precipitationMm)} mm",
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                icon = Icons.Rounded.Opacity,
                                tint = SafeEmerald,
                                label = "Kelembapan",
                                value = "${current.humidityPct}%",
                                caption = "Embun ${current.dewPointC.roundToInt()}°C",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricTile(
                                icon = Icons.Rounded.Visibility,
                                tint = MistGray,
                                label = "Jarak Pandang",
                                value = WeatherFormatter.formatVisibility(current.visibilityM),
                                caption = "Awan total ${current.cloudCoverPct}%",
                                modifier = Modifier.weight(1f)
                            )
                            MetricTile(
                                icon = Icons.Rounded.Cloud,
                                tint = GlacierCyan,
                                label = "Angin Atas 700hPa",
                                value = current.wind700Kmh?.let { "${it.roundToInt()} km/j" } ?: "-",
                                caption = current.temp700C?.let { "Suhu ${it.roundToInt()}°C" } ?: "Lapisan ~3000m",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 24h Spark Chart Card
            if (activePos != null && activePos.hourly.size >= 2) {
                item {
                    LiquidGlass(
                        cornerRadius = 24.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "Tren 24 Jam (${activePos.name})",
                                style = MaterialTheme.typography.titleMedium,
                                color = FrostWhite
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            ForecastSparkChart(hourly = activePos.hourly)
                        }
                    }
                }
            }

            // BMKG Official 3-Hourly Forecast Strip
            if (detail.bmkgEntries.isNotEmpty()) {
                item {
                    Text(
                        text = "Prakiraan Resmi BMKG",
                        style = MaterialTheme.typography.titleLarge,
                        color = FrostWhite,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(detail.bmkgEntries.take(12)) { entry ->
                            LiquidGlass(
                                cornerRadius = 18.dp,
                                modifier = Modifier.width(106.dp),
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = if (entry.localDateTime.length >= 16) entry.localDateTime.substring(11, 16) else entry.localDateTime,
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                        color = GlacierCyan
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Icon(
                                        imageVector = WeatherFormatter.iconForWmo(entry.weatherCode),
                                        contentDescription = entry.weatherDesc,
                                        tint = SummitAmber,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${entry.tempC}°C",
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                                        color = FrostWhite
                                    )
                                    Text(
                                        text = entry.weatherDesc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistGray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Navigation,
                                            contentDescription = null,
                                            tint = MistGray,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = "${entry.windDir} ${entry.windSpeedKmh.roundToInt()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MistGray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Air Quality Card
            item {
                LiquidGlass(
                    cornerRadius = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = aqiColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Kualitas Udara Puncak",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FrostWhite
                                )
                            }
                            Text(
                                text = "AQI ${aqNow?.usAqi ?: "-"} • $aqiLabel",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = aqiColor
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { ((aqNow?.usAqi ?: 0) / 150f).coerceIn(0.05f, 1f) },
                            color = aqiColor,
                            trackColor = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "PM2.5: ${aqNow?.pm25?.let { String.format("%.1f", it) } ?: "-"} µg/m³",
                                style = MaterialTheme.typography.labelMedium,
                                color = MistGray
                            )
                            Text(
                                text = "PM10: ${aqNow?.pm10?.let { String.format("%.1f", it) } ?: "-"} µg/m³",
                                style = MaterialTheme.typography.labelMedium,
                                color = MistGray
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = WeatherFormatter.aqiAdvice(aqNow?.usAqi),
                            style = MaterialTheme.typography.bodyMedium,
                            color = FrostWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Smart Packing Checklist
            item {
                LiquidGlass(
                    cornerRadius = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Rekomendasi Perlengkapan",
                            style = MaterialTheme.typography.titleMedium,
                            color = FrostWhite
                        )
                        gearList.forEach { (title, note) ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircleOutline,
                                    contentDescription = null,
                                    tint = GlacierCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = FrostWhite
                                    )
                                    Text(
                                        text = note,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                        color = MistGray
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Open Full Trail Map Button
            item {
                Button(
                    onClick = { onOpenMap(meta.slug) },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlacierCyan,
                        contentColor = Color(0xFF04131E)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp)
                        .height(54.dp)
                        .testTag("detail_open_map_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Buka Peta Jalur GeoJSON",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    LiquidGlass(
        cornerRadius = 20.dp,
        modifier = modifier,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MistGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold
                ),
                color = FrostWhite
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MistGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
