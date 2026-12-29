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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Videocam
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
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
import com.example.mdplpluse.ui.components.EmptyGlassState
import com.example.mdplpluse.ui.components.GlassTint
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.components.MdplLogoMark
import com.example.mdplpluse.ui.components.MountainListCard
import com.example.mdplpluse.ui.components.MountainPhoto
import com.example.mdplpluse.ui.theme.BarlowCondensed
import com.example.mdplpluse.ui.theme.ElevatedSurface
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.PureBlack
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary
import kotlin.math.roundToInt

/**
 * Screen 1 — Jelajah (Home)
 * Pure iOS Liquid Glass + Netflix / Apple TV poster aesthetic:
 * - Zero solid orange buttons anywhere on Home
 * - Edge-to-edge full-bleed photo extending behind the status bar
 * - Bare minimalist "M" mountain logo mark left, two frosted circular glass buttons right
 * - Upper-sky massive condensed uppercase display title with subtle soft shadow
 * - Single quiet translucent Liquid Glass pill "Cek Detail" (+ tiny glass CCTV icon button)
 * - Clean 24dp rounded vertical poster carousel fading smoothly from #000000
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

    val heroMetaLine = remember(heroMountain) {
        if (heroMountain == null) {
            "Data tidak tersedia"
        } else {
            val mdplFormatted = String.format("%,d", heroMountain.meta.mdpl).replace(',', '.')
            val tempText = heroMountain.currentTempC?.let { "${it.roundToInt()}°C" } ?: "—"
            val desc = WeatherFormatter.describeWmo(heroMountain.weatherCode)
            if (heroMountain.currentTempC != null) {
                "$mdplFormatted MDPL  •  $tempText $desc"
            } else {
                "$mdplFormatted MDPL  •  ${heroMountain.posCount} pos"
            }
        }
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
                .padding(bottom = 118.dp)
        ) {
            // TRUE Full-Bleed Cinematic Hero extending BEHIND status bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(548.dp)
            ) {
                heroMountain?.let { hero ->
                    MountainPhoto(
                        imageUrl = hero.meta.imageUrl,
                        contentDescription = "Gunung ${hero.meta.name}",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Soft atmospheric top scrim + deep bottom vertical fade into #000000
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to PureBlack.copy(alpha = 0.56f),
                                    0.24f to PureBlack.copy(alpha = 0.28f),
                                    0.46f to Color.Transparent,
                                    0.68f to PureBlack.copy(alpha = 0.34f),
                                    0.86f to PureBlack.copy(alpha = 0.84f),
                                    1.0f to PureBlack
                                )
                            )
                        )
                )

                // Floating Top Bar: bare "M" mark left, two frosted circular glass buttons right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MdplLogoMark(
                        showLabel = false,
                        withBadge = false,
                        modifier = Modifier.padding(start = 2.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlass(
                            cornerRadius = 50.dp,
                            tint = GlassTint.DARK,
                            elevated = true,
                            shadowElevation = 6.dp
                        ) {
                            IconButton(
                                onClick = { showSearchSheet = true },
                                modifier = Modifier.testTag("home_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Cari gunung & puncak",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        LiquidGlass(
                            cornerRadius = 50.dp,
                            tint = GlassTint.DARK,
                            elevated = true,
                            shadowElevation = 6.dp
                        ) {
                            IconButton(
                                onClick = onOpenProfile,
                                modifier = Modifier.testTag("home_avatar_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = "Menu profil",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Poster-Style Typography positioned in the UPPER sky area of the hero photo
                heroMountain?.let { hero ->
                    val mdplFormatted = String.format("%,d", hero.meta.mdpl).replace(',', '.')

                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(start = 22.dp, end = 22.dp, top = 74.dp)
                    ) {
                        Text(
                            text = hero.meta.province,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.6.sp,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.55f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 10f
                                )
                            ),
                            color = Color.White.copy(alpha = 0.88f)
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = hero.meta.name.uppercase(),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 78.sp,
                                lineHeight = 72.sp,
                                letterSpacing = (-1.6).sp,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.42f),
                                    offset = Offset(0f, 5f),
                                    blurRadius = 22f
                                )
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = heroMetaLine,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.2.sp,
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.60f),
                                        offset = Offset(0f, 2f),
                                        blurRadius = 12f
                                    )
                                ),
                                color = Color.White.copy(alpha = 0.86f)
                            )
                        }
                    }

                    // Lower Floating Glass Action: Single subtle "Cek Detail" glass pill + quiet CCTV icon
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 32.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlass(
                            cornerRadius = 50.dp,
                            tint = GlassTint.LIGHT,
                            elevated = true,
                            shadowElevation = 10.dp,
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onOpenMountain(hero.meta.slug) }
                                .testTag("home_explore_trail_cta"),
                            contentPadding = PaddingValues(horizontal = 28.dp)
                        ) {
                            Box(
                                modifier = Modifier.height(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Cek Detail",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        letterSpacing = 0.2.sp
                                    ),
                                    color = Color.White
                                )
                            }
                        }

                        LiquidGlass(
                            cornerRadius = 50.dp,
                            tint = GlassTint.DARK,
                            elevated = true,
                            shadowElevation = 8.dp
                        ) {
                            IconButton(
                                onClick = { onOpenLiveCctv(hero.meta.slug) },
                                modifier = Modifier.testTag("home_live_cctv_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Videocam,
                                    contentDescription = "Live CCTV Gunung",
                                    tint = Color.White.copy(alpha = 0.90f),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Seamless Poster Carousel Section below the black fade
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "30 Gunung Indonesia",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.2).sp
                    ),
                    color = TextPrimary
                )
                Text(
                    text = "Semua",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.56f),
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
            .width(156.dp)
            .height(232.dp)
            .clip(RoundedCornerShape(24.dp))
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
                            0.55f to Color.Black.copy(alpha = 0.16f),
                            1.0f to Color.Black.copy(alpha = 0.86f)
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
                text = summary.meta.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            val cardTemp = summary.currentTempC?.let { "${it.roundToInt()}°C" } ?: "—"
            Text(
                text = "${summary.meta.mdpl} MDPL • $cardTemp",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                color = Color.White.copy(alpha = 0.72f),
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
                        cursorBrush = SolidColor(Color.White),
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
                            .background(if (active) Color.White.copy(alpha = 0.16f) else Color.Transparent)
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
                        tint = if (selected) GlassTint.LIGHT else GlassTint.DARK,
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
                tint = if (nusantaraVolcanoOnly) GlassTint.LIGHT else GlassTint.DARK,
                modifier = Modifier.clickable(onClick = onToggleVolcanoOnly),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (nusantaraVolcanoOnly) Color.White else TextSecondary,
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
                    CircularProgressIndicator(color = Color.White)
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
                                    tint = Color.White.copy(alpha = if (peak.isVolcano) 0.90f else 0.56f),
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
