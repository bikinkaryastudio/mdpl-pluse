package com.example.mdplpluse.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mdplpluse.data.model.CoupleSummitCard
import com.example.mdplpluse.data.model.MonthlyJournalEntry
import com.example.mdplpluse.data.model.MountainMeta
import com.example.mdplpluse.data.model.MountainSummary
import com.example.mdplpluse.data.model.StempelPapasan
import com.example.mdplpluse.ui.components.GlassTint
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.components.MountainPhoto
import com.example.mdplpluse.ui.theme.ElevatedSurface
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.OswaldDisplay
import com.example.mdplpluse.ui.theme.PureBlack
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary
import com.example.mdplpluse.ui.theme.TrailOrange

/**
 * Screen 6 — Profil / Jurnal Bulanan (Panora Reference Strictly + Honest Empty States)
 * - Clean minimal top bar on #000000: ONLY "2026 ▾" left + calendar icon right
 * - Vibrant full-bleed monthly photo cards for REAL saved hikes
 * - Clean minimalist Liquid Glass empty states when journals/coupleCard/stempels are empty
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    confirmedXp: Int,
    pendingXp: Int,
    journals: List<MonthlyJournalEntry>,
    coupleCard: CoupleSummitCard?,
    stempels: List<StempelPapasan>,
    summaries: List<MountainSummary>,
    onOpenMountain: (String) -> Unit,
    onStartFirstHike: () -> Unit,
    onCreateCoupleCard: (hikerOne: String, hikerTwo: String, mountainSlug: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedYear by remember { mutableIntStateOf(2026) }
    var showYearMenu by remember { mutableStateOf(false) }
    var activeJournalDetail by remember { mutableStateOf<MonthlyJournalEntry?>(null) }
    var showCoupleSheet by remember { mutableStateOf(false) }
    var showArchiveSection by remember { mutableIntStateOf(0) } // 0 = Barengan, 1 = Stempel

    val availableYears = remember(journals) {
        (journals.map { it.year } + listOf(2026, 2025)).distinct().sortedDescending()
    }
    val visibleJournals = remember(journals, selectedYear) {
        journals.filter { it.year == selectedYear }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 98.dp,
                bottom = 122.dp,
                start = 18.dp,
                end = 18.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (visibleJournals.isEmpty()) {
                item {
                    LiquidGlass(
                        cornerRadius = 26.dp,
                        tint = GlassTint.DARK,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 32.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Landscape,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = "Belum ada jurnal pendakian",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Simpan perjalanan pertama dari Live Track di Peta 3D untuk membuat kartu jurnal bulananmu.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LiquidGlass(
                                cornerRadius = 50.dp,
                                tint = GlassTint.LIGHT,
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable(onClick = onStartFirstHike)
                                    .testTag("profile_start_first_hike"),
                                contentPadding = PaddingValues(horizontal = 22.dp)
                            ) {
                                Box(
                                    modifier = Modifier.height(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Mulai Pendakian Pertama",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(visibleJournals, key = { it.id }) { journal ->
                    PanoraMonthlyCard(
                        journal = journal,
                        onCardClick = { onOpenMountain(journal.mountainSlug) },
                        onMoreClick = { activeJournalDetail = journal }
                    )
                }
            }

            // Quiet breathable archive switcher below the journal stack
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Barengan", "Stempel (${stempels.size})").forEachIndexed { idx, label ->
                            val selected = showArchiveSection == idx
                            LiquidGlass(
                                cornerRadius = 50.dp,
                                tint = if (selected) GlassTint.LIGHT else GlassTint.DARK,
                                elevated = selected,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .clickable { showArchiveSection = idx }
                                    .testTag("profile_tab_$idx"),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.62f)
                                )
                            }
                        }
                    }

                    Text(
                        text = "${confirmedXp + pendingXp} XP",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                        color = TextSecondary
                    )
                }
            }

            item {
                if (showArchiveSection == 0) {
                    if (coupleCard != null) {
                        CompactCoupleSummitCard(
                            coupleCard = coupleCard,
                            onShare = {
                                val shareText = "Summit Barengan MDPL Pluse+!\n" +
                                    "${coupleCard.hikerOne} & ${coupleCard.hikerTwo}\n" +
                                    "${coupleCard.mountainName} (${coupleCard.mdpl} MDPL) — ${coupleCard.routeName}\n" +
                                    "${coupleCard.dateLabel} • Kode #${coupleCard.sharedCode}"
                                context.startActivity(
                                    Intent.createChooser(
                                        Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        },
                                        "Bagikan Barengan Summit Card"
                                    )
                                )
                            }
                        )
                    } else {
                        LiquidGlass(
                            cornerRadius = 24.dp,
                            tint = GlassTint.DARK,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "Belum ada Kartu Barengan",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Abadikan pendakian berdua dengan pasangan atau sahabatmu.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                LiquidGlass(
                                    cornerRadius = 50.dp,
                                    tint = GlassTint.LIGHT,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable { showCoupleSheet = true }
                                        .testTag("profile_create_couple_card"),
                                    contentPadding = PaddingValues(horizontal = 20.dp)
                                ) {
                                    Box(modifier = Modifier.height(48.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Buat Kartu Barengan",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (stempels.isEmpty()) {
                        LiquidGlass(
                            cornerRadius = 24.dp,
                            tint = GlassTint.DARK,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCode2,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text(
                                    text = "Belum ada Stempel Papasan",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Tukar kode QR offline saat berpapasan dengan pendaki lain di jalur.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                LiquidGlass(
                                    cornerRadius = 50.dp,
                                    tint = GlassTint.LIGHT,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable(onClick = onStartFirstHike)
                                        .testTag("profile_scan_papasan"),
                                    contentPadding = PaddingValues(horizontal = 20.dp)
                                ) {
                                    Box(modifier = Modifier.height(48.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Scan Stempel Papasan",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(end = 6.dp)
                        ) {
                            items(stempels, key = { it.id }) { stamp ->
                                LiquidGlass(
                                    cornerRadius = 22.dp,
                                    tint = GlassTint.DARK,
                                    modifier = Modifier.width(208.dp),
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.White.copy(alpha = 0.10f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.QrCode2,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stamp.partnerName,
                                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "#${stamp.code} • ${stamp.mountainName.removePrefix("Gunung ")}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Soft top fade behind the minimal header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to PureBlack,
                            0.58f to PureBlack.copy(alpha = 0.86f),
                            1.0f to Color.Transparent
                        )
                    )
                )
        )

        // Minimal Panora Header: ONLY "2026 ▾" left + Calendar icon right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showYearMenu = true }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("profile_year_dropdown"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$selectedYear",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.8).sp
                        ),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Pilih tahun jurnal",
                        tint = Color.White.copy(alpha = 0.82f),
                        modifier = Modifier.size(22.dp)
                    )
                }

                DropdownMenu(
                    expanded = showYearMenu,
                    onDismissRequest = { showYearMenu = false },
                    containerColor = ElevatedSurface
                ) {
                    availableYears.forEach { yr ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "$yr",
                                    color = if (yr == selectedYear) Color.White else TextSecondary,
                                    fontWeight = if (yr == selectedYear) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                selectedYear = yr
                                showYearMenu = false
                            }
                        )
                    }
                }
            }

            IconButton(
                onClick = { showYearMenu = true },
                modifier = Modifier.testTag("profile_calendar_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = "Kalender jurnal",
                    tint = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }

    // Create Couple Summit Card sheet
    if (showCoupleSheet) {
        var nameOne by remember { mutableStateOf("") }
        var nameTwo by remember { mutableStateOf("") }
        var pickedSlug by remember { mutableStateOf(summaries.firstOrNull { it.meta.slug == "merbabu" }?.meta?.slug ?: summaries.firstOrNull()?.meta?.slug ?: "merbabu") }

        ModalBottomSheet(
            onDismissRequest = { showCoupleSheet = false },
            containerColor = ElevatedSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Buat Kartu Barengan", style = MaterialTheme.typography.titleLarge, color = Color.White)

                LiquidGlass(cornerRadius = 16.dp, contentPadding = PaddingValues(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Box {
                        if (nameOne.isEmpty()) Text("Nama Pendaki 1", color = TextSecondary)
                        BasicTextField(
                            value = nameOne,
                            onValueChange = { nameOne = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                            cursorBrush = SolidColor(Color.White),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                LiquidGlass(cornerRadius = 16.dp, contentPadding = PaddingValues(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Box {
                        if (nameTwo.isEmpty()) Text("Nama Pendaki 2", color = TextSecondary)
                        BasicTextField(
                            value = nameTwo,
                            onValueChange = { nameTwo = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                            cursorBrush = SolidColor(Color.White),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(summaries, key = { "couple_${it.meta.slug}" }) { item ->
                        val active = item.meta.slug == pickedSlug
                        LiquidGlass(
                            cornerRadius = 50.dp,
                            tint = if (active) GlassTint.LIGHT else GlassTint.DARK,
                            modifier = Modifier.clickable { pickedSlug = item.meta.slug },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(item.meta.name, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = Color.White)
                        }
                    }
                }
                LiquidGlass(
                    cornerRadius = 50.dp,
                    tint = GlassTint.LIGHT,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable(enabled = nameOne.isNotBlank() && nameTwo.isNotBlank()) {
                            onCreateCoupleCard(nameOne, nameTwo, pickedSlug)
                            showCoupleSheet = false
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Simpan Kartu", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    }
                }
            }
        }
    }

    // Quiet Journal Detail Modal triggered by top-right "•••" button
    activeJournalDetail?.let { entry ->
        ModalBottomSheet(
            onDismissRequest = { activeJournalDetail = null },
            containerColor = ElevatedSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${entry.monthName} ${entry.year} • ${entry.mountainName}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = "${entry.peaksCount} Puncak • ${entry.totalKm} km • ${entry.mdpl} MDPL",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                    color = TextSecondary
                )
                Text(
                    text = entry.highlightNote,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f)
                )
                LiquidGlass(
                    cornerRadius = 20.dp,
                    tint = GlassTint.LIGHT,
                    elevated = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable {
                            activeJournalDetail = null
                            onOpenMountain(entry.mountainSlug)
                        },
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Lihat Detail ${entry.mountainName}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PanoraMonthlyCard(
    journal: MonthlyJournalEntry,
    onCardClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(228.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(ElevatedSurface)
            .clickable(onClick = onCardClick)
            .testTag("journal_card_${journal.id}")
    ) {
        MountainPhoto(
            imageUrl = MountainMeta.imageUrlForSlug(journal.mountainSlug),
            contentDescription = journal.mountainName,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.32f))
                    )
                )
        )

        LiquidGlass(
            cornerRadius = 50.dp,
            tint = GlassTint.LIGHT,
            elevated = false,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "${journal.peaksCount} Puncak",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 0.2.sp
                ),
                color = Color.White
            )
        }

        LiquidGlass(
            cornerRadius = 50.dp,
            tint = GlassTint.LIGHT,
            elevated = false,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            IconButton(
                onClick = onMoreClick,
                modifier = Modifier.testTag("journal_more_${journal.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "Opsi jurnal ${journal.monthName}",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Text(
            text = journal.monthName,
            style = TextStyle(
                fontFamily = OswaldDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 68.sp,
                lineHeight = 68.sp,
                letterSpacing = (-1.0).sp,
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = 0.96f),
                        0.52f to Color.White.copy(alpha = 0.68f),
                        1.0f to Color.White.copy(alpha = 0.22f)
                    )
                ),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.28f),
                    offset = Offset(0f, 3f),
                    blurRadius = 16f
                )
            ),
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 10.dp)
        )
    }
}

@Composable
private fun CompactCoupleSummitCard(
    coupleCard: CoupleSummitCard,
    onShare: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        MountainPhoto(
            imageUrl = MountainMeta.imageUrlForSlug(coupleCard.mountainSlug),
            contentDescription = coupleCard.mountainName,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.78f))
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = TrailOrange,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "BARENGAN SUMMIT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp
                        ),
                        color = Color.White.copy(alpha = 0.84f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${coupleCard.hikerOne} & ${coupleCard.hikerTwo}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${coupleCard.mountainName} • ${coupleCard.dateLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.76f)
                )
            }

            LiquidGlass(
                cornerRadius = 50.dp,
                tint = GlassTint.LIGHT,
                modifier = Modifier
                    .clickable(onClick = onShare)
                    .testTag("profile_share_couple_card")
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Bagikan Barengan Summit Card",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
