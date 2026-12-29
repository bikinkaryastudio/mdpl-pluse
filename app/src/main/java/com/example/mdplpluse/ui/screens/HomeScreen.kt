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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mdplpluse.data.WeatherFormatter
import com.example.mdplpluse.data.model.MountainRegion
import com.example.mdplpluse.data.model.MountainSummary
import com.example.mdplpluse.data.model.NusantaraPeak
import com.example.mdplpluse.data.model.TrailStatus
import com.example.mdplpluse.ui.components.EmptyGlassState
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.components.MdplLogoMark
import com.example.mdplpluse.ui.components.MountainListCard
import com.example.mdplpluse.ui.components.MountainPhoto
import com.example.mdplpluse.ui.theme.ElevatedSurface
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.PureBlack
import com.example.mdplpluse.ui.theme.StatusClosed
import com.example.mdplpluse.ui.theme.StatusOpen
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary
import com.example.mdplpluse.ui.theme.TrailOrange
import kotlin.math.roundToInt

/**
 * Screen 1 — Jelajah (Home)
 * Minimalist iOS dark layout: pure #000000 base, full-bleed hero fading smoothly to black,
 * single-line stats, one #F07C1A CTA, one small glass Live CCTV button, and one portrait carousel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    summaries: List<MountainSummary>,
    selectedRegion: MountainRegion,
    searchQuery: String,
    exploreSubTab: Int,
    nusantaraLoading: Boolean,
    nusantaraPeaks: List<NusantaraPeak>,
    nusantaraVolcanoOnly: Boolean,
    onRegionChange: (MountainRegion) -> Unit,
    onSearchChange: (String) -> Unit,
    onSubTabChange: (Int) -> Unit,
    onToggleVolcanoOnly: () -> Unit,
    onOpenMountain: (String) -> Unit,
    onOpenLiveCctv: (String) -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSearchSheet by remember { mutableStateOf(false) }

    val heroMountain = remember(summaries) {
        summaries.firstOrNull { it.meta.slug == "merbabu" } ?: summaries.firstOrNull()
    }

    val carouselMountains = remember(summaries) {
        val heroSlug = heroMountain?.meta?.slug
        val sorted = summaries.sortedBy { it.meta.slug }
        if (heroSlug != null) {
            listOfNotNull(heroMountain) + sorted.filter { it.meta.slug != heroSlug }
        } else {
            sorted
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 112.dp)
        ) {
            // Full-bleed Hero Section fading smoothly into #000000
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(470.dp)
            ) {
                heroMountain?.let { hero ->
                    MountainPhoto(
                        imageUrl = hero.meta.imageUrl,
                        contentDescription = "Gunung ${hero.meta.name}",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Smooth Netflix-style fade into pure #000000
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to PureBlack.copy(alpha = 0.62f),
                                    0.28f to Color.Transparent,
                                    0.58f to PureBlack.copy(alpha = 0.55f),
                                    0.84f to PureBlack.copy(alpha = 0.90f),
                                    1.0f to PureBlack
                                )
                            )
                        )
                )

                // Minimal Top Bar: Logo Mark (left), Search & Avatar (right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MdplLogoMark(showLabel = true)

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlass(cornerRadius = 50.dp) {
                            IconButton(
                                onClick = { showSearchSheet = true },
                                modifier = Modifier.testTag("home_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Cari gunung & puncak",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        LiquidGlass(cornerRadius = 50.dp) {
                            IconButton(
                                onClick = onOpenProfile,
                                modifier = Modifier.testTag("home_avatar_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "Profil pendaki",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Editorial Hero Content pinned at bottom of hero gradient
                heroMountain?.let { hero ->
                    val statusLabel = if (hero.activeWarningsCount > 0) TrailStatus.DITUTUP else TrailStatus.DIBUKA
                    val mdplFormatted = String.format("%,d", hero.meta.mdpl).replace(',', '.')
                    val tempRounded = hero.currentTempC.roundToInt()
                    val weatherWord = WeatherFormatter.describeWmo(hero.weatherCode)

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "Gunung ${hero.meta.name}",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 36.sp,
                                lineHeight = 40.sp
                            ),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$mdplFormatted MDPL • ${tempRounded}°C $weatherWord • ",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = statusLabel.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (statusLabel == TrailStatus.DIBUKA) StatusOpen else StatusClosed
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onOpenMountain(hero.meta.slug) },
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TrailOrange,
                                    contentColor = TextPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("home_explore_trail_cta")
                            ) {
                                Text(
                                    text = "Jelajahi Jalur",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                )
                            }

                            LiquidGlass(
                                cornerRadius = 22.dp,
                                elevated = true,
                                modifier = Modifier
                                    .height(50.dp)
                                    .clickable { onOpenLiveCctv(hero.meta.slug) }
                                    .testTag("home_live_cctv_button"),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.height(50.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Videocam,
                                        contentDescription = "Live CCTV",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Live CCTV",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Single clean horizontal portrait carousel: "30 Gunung Indonesia"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "30 Gunung Indonesia",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Semua",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showSearchSheet = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(carouselMountains, key = { it.meta.slug }) { item ->
                    PortraitMountainCard(
                        summary = item,
                        onClick = { onOpenMountain(item.meta.slug) }
                    )
                }
            }
        }
    }

    // Search & 23,856 Nusantara Directory Glass Sheet
    if (showSearchSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSearchSheet = false },
            sheetState = sheetState,
            containerColor = ElevatedSurface,
            contentColor = TextPrimary
        ) {
            SearchAndDirectorySheet(
                summaries = summaries,
                selectedRegion = selectedRegion,
                searchQuery = searchQuery,
                exploreSubTab = exploreSubTab,
                nusantaraLoading = nusantaraLoading,
                nusantaraPeaks = nusantaraPeaks,
                nusantaraVolcanoOnly = nusantaraVolcanoOnly,
                onRegionChange = onRegionChange,
                onSearchChange = onSearchChange,
                onSubTabChange = onSubTabChange,
                onToggleVolcanoOnly = onToggleVolcanoOnly,
                onOpenMountain = { slug ->
                    showSearchSheet = false
                    onOpenMountain(slug)
                }
            )
        }
    }
}

@Composable
private fun PortraitMountainCard(
    summary: MountainSummary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(152.dp)
            .height(228.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(ElevatedSurface)
            .clickable(onClick = onClick)
            .testTag("carousel_card_${summary.meta.slug}")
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
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.52f to PureBlack.copy(alpha = 0.25f),
                            1.0f to PureBlack.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
        ) {
            Text(
                text = "${summary.meta.mdpl} MDPL",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMono,
                    fontSize = 10.sp
                ),
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = summary.meta.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${summary.currentTempC.roundToInt()}°C • ${WeatherFormatter.describeWmo(summary.weatherCode)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SearchAndDirectorySheet(
    summaries: List<MountainSummary>,
    selectedRegion: MountainRegion,
    searchQuery: String,
    exploreSubTab: Int,
    nusantaraLoading: Boolean,
    nusantaraPeaks: List<NusantaraPeak>,
    nusantaraVolcanoOnly: Boolean,
    onRegionChange: (MountainRegion) -> Unit,
    onSearchChange: (String) -> Unit,
    onSubTabChange: (Int) -> Unit,
    onToggleVolcanoOnly: () -> Unit,
    onOpenMountain: (String) -> Unit
) {
    val filteredMain = remember(summaries, selectedRegion, searchQuery) {
        val q = searchQuery.trim().lowercase()
        summaries.filter { s ->
            val matchRegion = selectedRegion == MountainRegion.ALL || s.meta.region == selectedRegion
            val matchQuery = q.isEmpty() ||
                s.meta.name.lowercase().contains(q) ||
                s.meta.province.lowercase().contains(q)
            matchRegion && matchQuery
        }
    }

    val filteredNusantara = remember(nusantaraPeaks, searchQuery, nusantaraVolcanoOnly) {
        val q = searchQuery.trim().lowercase()
        nusantaraPeaks.asSequence()
            .filter { (!nusantaraVolcanoOnly || it.isVolcano) }
            .filter { q.isEmpty() || it.name.lowercase().contains(q) }
            .take(120)
            .toList()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(580.dp)
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Cari Gunung & Puncak",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))

        LiquidGlass(
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = if (exploreSubTab == 0) "Cari 30 gunung..." else "Cari 23.856 puncak Nusantara...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                        cursorBrush = SolidColor(TrailOrange),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hapus",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LiquidGlass(
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("30 Gunung Utama", "23.856 Puncak").forEachIndexed { idx, title ->
                    val active = exploreSubTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) Color.White.copy(alpha = 0.14f) else Color.Transparent)
                            .clickable { onSubTabChange(idx) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) TextPrimary else TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (exploreSubTab == 0) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MountainRegion.entries) { region ->
                    val selected = region == selectedRegion
                    LiquidGlass(
                        cornerRadius = 50.dp,
                        elevated = selected,
                        accentBorder = if (selected) TrailOrange else null,
                        modifier = Modifier.clickable { onRegionChange(region) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = region.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) TextPrimary else TextSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                if (filteredMain.isEmpty()) {
                    item {
                        EmptyGlassState(
                            icon = Icons.Rounded.SearchOff,
                            title = "Tidak ditemukan",
                            description = "Coba kata kunci atau filter wilayah lain."
                        )
                    }
                } else {
                    items(filteredMain, key = { it.meta.slug }) { s ->
                        MountainListCard(
                            summary = s,
                            onClick = { onOpenMountain(s.meta.slug) }
                        )
                    }
                }
            }
        } else {
            LiquidGlass(
                cornerRadius = 50.dp,
                elevated = nusantaraVolcanoOnly,
                accentBorder = if (nusantaraVolcanoOnly) TrailOrange else null,
                modifier = Modifier.clickable(onClick = onToggleVolcanoOnly),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (nusantaraVolcanoOnly) TrailOrange else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Gunung Api Aktif",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (nusantaraVolcanoOnly) TextPrimary else TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (nusantaraLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = TrailOrange)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredNusantara, key = { it.id }) { peak ->
                        LiquidGlass(
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (peak.isVolcano) Icons.Rounded.LocalFireDepartment else Icons.Rounded.Terrain,
                                    contentDescription = null,
                                    tint = if (peak.isVolcano) TrailOrange else TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = peak.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = String.format("%.4f, %.4f", peak.lat, peak.lon),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = if (peak.mdpl > 0) "${peak.mdpl} MDPL" else "-",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
