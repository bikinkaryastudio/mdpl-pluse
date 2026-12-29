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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mdplpluse.data.model.MountainRegion
import com.example.mdplpluse.data.model.MountainSummary
import com.example.mdplpluse.data.model.NusantaraPeak
import com.example.mdplpluse.data.model.SafetyLevel
import com.example.mdplpluse.ui.components.EmptyGlassState
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.components.MountainListCard
import com.example.mdplpluse.ui.components.safetyColor
import com.example.mdplpluse.ui.theme.DangerCoral
import com.example.mdplpluse.ui.theme.FrostWhite
import com.example.mdplpluse.ui.theme.GlacierCyan
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.MistGray
import com.example.mdplpluse.ui.theme.SummitAmber

@Composable
fun ExploreScreen(
    summaries: List<MountainSummary>,
    selectedRegion: MountainRegion,
    selectedSafety: SafetyLevel?,
    searchQuery: String,
    exploreSubTab: Int,
    nusantaraLoading: Boolean,
    nusantaraPeaks: List<NusantaraPeak>,
    nusantaraVolcanoOnly: Boolean,
    onRegionChange: (MountainRegion) -> Unit,
    onSafetyChange: (SafetyLevel?) -> Unit,
    onSearchChange: (String) -> Unit,
    onSubTabChange: (Int) -> Unit,
    onToggleVolcanoOnly: () -> Unit,
    onOpenMountain: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredMain = remember(summaries, selectedRegion, selectedSafety, searchQuery) {
        val q = searchQuery.trim().lowercase()
        summaries.filter { s ->
            val matchRegion = selectedRegion == MountainRegion.ALL || s.meta.region == selectedRegion
            val matchSafety = selectedSafety == null || s.safetyLevel == selectedSafety
            val matchQuery = q.isEmpty() ||
                s.meta.name.lowercase().contains(q) ||
                s.meta.province.lowercase().contains(q) ||
                s.meta.subtitle.lowercase().contains(q)
            matchRegion && matchSafety && matchQuery
        }
    }

    val filteredNusantara = remember(nusantaraPeaks, searchQuery, nusantaraVolcanoOnly) {
        val q = searchQuery.trim().lowercase()
        nusantaraPeaks.asSequence()
            .filter { (!nusantaraVolcanoOnly || it.isVolcano) }
            .filter { q.isEmpty() || it.name.lowercase().contains(q) }
            .take(150)
            .toList()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Jelajah Gunung",
            style = MaterialTheme.typography.displaySmall,
            color = FrostWhite
        )
        Text(
            text = if (exploreSubTab == 0) {
                "${filteredMain.size} dari ${summaries.size} gunung terpantau"
            } else {
                "Menampilkan ${filteredNusantara.size} dari ${nusantaraPeaks.size} puncak Indonesia"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MistGray
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Search glass input
        LiquidGlass(
            cornerRadius = 20.dp,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Cari",
                    tint = GlacierCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = if (exploreSubTab == 0) "Cari Semeru, Prau, Jawa Timur..." else "Cari dari 23.856 puncak...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MistGray.copy(alpha = 0.7f)
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = FrostWhite),
                        cursorBrush = SolidColor(GlacierCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("explore_search_input")
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hapus pencarian",
                            tint = MistGray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Sub-tab switcher: 30 Utama vs Direktori Nusantara
        LiquidGlass(
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("30 Gunung Utama", "Direktori Nusantara").forEachIndexed { idx, title ->
                    val active = exploreSubTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) GlacierCyan.copy(alpha = 0.24f) else Color.Transparent)
                            .clickable { onSubTabChange(idx) }
                            .testTag("explore_subtab_$idx")
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) FrostWhite else MistGray,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (exploreSubTab == 0) {
            // Region filter chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(MountainRegion.entries) { region ->
                    val selected = region == selectedRegion
                    LiquidGlass(
                        cornerRadius = 50.dp,
                        accentTint = if (selected) GlacierCyan else null,
                        modifier = Modifier
                            .clickable { onRegionChange(region) }
                            .testTag("region_chip_${region.name}"),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = region.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) FrostWhite else MistGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Safety status chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(SafetyLevel.entries) { level ->
                    val selected = level == selectedSafety
                    val tint = safetyColor(level)
                    LiquidGlass(
                        cornerRadius = 50.dp,
                        accentTint = if (selected) tint else null,
                        modifier = Modifier.clickable { onSafetyChange(level) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.FilterList,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = level.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) FrostWhite else MistGray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredMain.isEmpty()) {
                    item {
                        EmptyGlassState(
                            icon = Icons.Rounded.SearchOff,
                            title = "Gunung tidak ditemukan",
                            description = "Coba hapus filter wilayah atau ubah kata kunci pencarian."
                        )
                    }
                } else {
                    items(filteredMain, key = { it.meta.slug }) { summary ->
                        MountainListCard(
                            summary = summary,
                            onClick = { onOpenMountain(summary.meta.slug) }
                        )
                    }
                }
            }
        } else {
            // Nusantara Peak Directory filter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlass(
                    cornerRadius = 50.dp,
                    accentTint = if (nusantaraVolcanoOnly) DangerCoral else null,
                    modifier = Modifier.clickable(onClick = onToggleVolcanoOnly),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (nusantaraVolcanoOnly) SummitAmber else MistGray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Gunung Api Aktif",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (nusantaraVolcanoOnly) FrostWhite else MistGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (nusantaraLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = GlacierCyan)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Memuat 23.856 puncak Nusantara...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistGray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (peak.isVolcano) DangerCoral.copy(alpha = 0.22f)
                                            else GlacierCyan.copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (peak.isVolcano) Icons.Rounded.LocalFireDepartment else Icons.Rounded.Terrain,
                                        contentDescription = null,
                                        tint = if (peak.isVolcano) SummitAmber else GlacierCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = peak.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = FrostWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = String.format("%.4f, %.4f", peak.lat, peak.lon),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMono,
                                            fontSize = 11.sp
                                        ),
                                        color = MistGray
                                    )
                                }
                                Text(
                                    text = if (peak.mdpl > 0) "${peak.mdpl} mdpl" else "-",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = SummitAmber
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
