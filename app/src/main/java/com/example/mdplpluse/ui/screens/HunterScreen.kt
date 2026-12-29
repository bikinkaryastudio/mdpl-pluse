package com.example.mdplpluse.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mdplpluse.data.catalog.MdplContentCatalog
import com.example.mdplpluse.data.model.HunterQuest
import com.example.mdplpluse.data.model.HunterTier
import com.example.mdplpluse.data.model.RewardKind
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.theme.ForestBrand
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.PureBlack
import com.example.mdplpluse.ui.theme.StatusOpen
import com.example.mdplpluse.ui.theme.StatusWarning
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary
import com.example.mdplpluse.ui.theme.TrailOrange

/**
 * Screen 4 — Pos Hunter & Rewards (Freebuff-Style Winding Trail)
 * Bottom-to-top vertical winding trail connecting digital early tiers (250..5,000 XP)
 * and physical merch top rewards (12,500..75,000 XP) with Forest Green #1C3022 ONLY on merch previews.
 * Physical merch claims enforce >= 3 verified trail-data reports (not XP from Stempel Papasan alone).
 */
@Composable
fun HunterScreen(
    confirmedXp: Int,
    pendingXp: Int,
    verifiedTrailReportsCount: Int,
    dailyWeatherClaimed: Boolean,
    streak7Claimed: Boolean,
    claimedTierIds: Set<String>,
    feedbackMessage: String?,
    onClaimDailyWeather: () -> Unit,
    onClaimStreak7: () -> Unit,
    onClaimTier: (HunterTier) -> Unit,
    onOpenLiveTrackForQuest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tiersTopToBottom = remember { MdplContentCatalog.hunterTiers.reversed() }
    val nextTier = remember(confirmedXp) {
        MdplContentCatalog.hunterTiers.firstOrNull { confirmedXp < it.requiredXp }
            ?: MdplContentCatalog.hunterTiers.last()
    }
    val progressToNext = remember(confirmedXp, nextTier) {
        (confirmedXp.toFloat() / nextTier.requiredXp.toFloat()).coerceIn(0.03f, 1f)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 114.dp, start = 20.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + XP Progress Bar (#F07C1A)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Pos Hunter",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )

                LiquidGlass(
                    cornerRadius = 24.dp,
                    elevated = true,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "XP Terverifikasi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "${String.format("%,d", confirmedXp).replace(',', '.')} XP",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = TextPrimary
                                )
                            }
                            if (pendingXp > 0) {
                                LiquidGlass(
                                    cornerRadius = 50.dp,
                                    accentBorder = TrailOrange,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "+$pendingXp Pending",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = TrailOrange
                                    )
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progressToNext },
                            color = TrailOrange,
                            trackColor = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Target: ${nextTier.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "${String.format("%,d", nextTier.requiredXp).replace(',', '.')} XP",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                color = TrailOrange
                            )
                        }

                        // Physical Merch Gate indicator
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Syarat Klaim Merch Fisik",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "${verifiedTrailReportsCount.coerceAtMost(3)}/3 laporan jalur terverifikasi",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (verifiedTrailReportsCount >= 3) StatusOpen else StatusWarning
                            )
                        }
                    }
                }
            }
        }

        if (feedbackMessage != null) {
            item {
                LiquidGlass(
                    cornerRadius = 18.dp,
                    accentBorder = TrailOrange,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Text(
                        text = feedbackMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        // Daily Light Quests
        item {
            Text(
                text = "Misi Ringan Harian",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DailyQuestGlassCard(
                    quest = MdplContentCatalog.dailyQuests[0],
                    claimed = dailyWeatherClaimed,
                    onClick = onClaimDailyWeather,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quest_daily_weather")
                )
                DailyQuestGlassCard(
                    quest = MdplContentCatalog.dailyQuests[1],
                    claimed = streak7Claimed,
                    onClick = onClaimStreak7,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quest_streak_7")
                )
            }
        }

        // Trail-Data Quests
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Misi Data Jalur",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Lapor di Peta 3D",
                    style = MaterialTheme.typography.labelLarge,
                    color = TrailOrange,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenLiveTrackForQuest)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MdplContentCatalog.trailDataQuests.forEach { quest ->
                    LiquidGlass(
                        cornerRadius = 18.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenLiveTrackForQuest),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = quest.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = quest.subtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = "+${quest.xpReward} XP",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TrailOrange
                            )
                        }
                    }
                }
            }
        }

        // Freebuff-Style Vertical Winding Trail (Top = 75k XP Jacket -> Bottom = 250 XP Theme)
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Jalur Hadiah Pos Hunter",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "Naik dari basecamp (250 XP) menuju puncak (75.000 XP)",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        item {
            WindingTrailPathSection(
                tiersTopToBottom = tiersTopToBottom,
                currentXp = confirmedXp,
                verifiedTrailReportsCount = verifiedTrailReportsCount,
                claimedTierIds = claimedTierIds,
                onClaimTier = onClaimTier
            )
        }

        // Anti-cheat footer note
        item {
            LiquidGlass(
                cornerRadius = 18.dp,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Perlindungan Anti-Cheat: Klaim merch fisik (Patch, Slayer, Jaket) membutuhkan tinjauan manual dan minimal 3 laporan data jalur terverifikasi (GPS & kamera langsung), tidak dapat diklaim dari XP Stempel Papasan saja.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyQuestGlassCard(
    quest: HunterQuest,
    claimed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlass(
        cornerRadius = 20.dp,
        elevated = !claimed,
        accentBorder = if (claimed) StatusOpen else null,
        modifier = modifier.clickable(enabled = !claimed, onClick = onClick),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "+${quest.xpReward} XP",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (claimed) StatusOpen else TrailOrange
                )
                Icon(
                    imageVector = if (claimed) Icons.Rounded.CheckCircle else Icons.Rounded.MilitaryTech,
                    contentDescription = null,
                    tint = if (claimed) StatusOpen else TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = quest.title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (claimed) "Selesai hari ini" else quest.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WindingTrailPathSection(
    tiersTopToBottom: List<HunterTier>,
    currentXp: Int,
    verifiedTrailReportsCount: Int,
    claimedTierIds: Set<String>,
    onClaimTier: (HunterTier) -> Unit
) {
    val rowHeight = 118.dp
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight * tiersTopToBottom.size)
    ) {
        // S-curve winding trail spine connecting nodes from bottom to top
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val rowPx = rowHeight.toPx()
            val points = tiersTopToBottom.indices.map { idx ->
                val y = idx * rowPx + rowPx / 2f
                val x = when (idx % 2) {
                    0 -> w * 0.22f
                    else -> w * 0.78f
                }
                Offset(x, y)
            }

            for (i in points.size - 1 downTo 1) {
                val from = points[i]
                val to = points[i - 1]
                val tierUnlocked = currentXp >= tiersTopToBottom[i - 1].requiredXp
                val segPath = Path().apply {
                    moveTo(from.x, from.y)
                    val midY = (from.y + to.y) / 2f
                    cubicTo(from.x, midY, to.x, midY, to.x, to.y)
                }
                drawPath(
                    path = segPath,
                    color = if (tierUnlocked) TrailOrange else Color.White.copy(alpha = 0.16f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            tiersTopToBottom.forEachIndexed { idx, tier ->
                val xpReached = currentXp >= tier.requiredXp
                val isClaimed = tier.id in claimedTierIds
                val merchReportGateMet = !tier.isPhysicalMerch || verifiedTrailReportsCount >= 3
                val alignLeft = idx % 2 == 0
                val isMerchPreview = tier.kind == RewardKind.MERCH_SLAYER || tier.kind == RewardKind.MERCH_JACKET

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (alignLeft) Arrangement.Start else Arrangement.End
                ) {
                    LiquidGlass(
                        cornerRadius = 22.dp,
                        elevated = xpReached,
                        accentBorder = when {
                            isClaimed -> StatusOpen
                            xpReached && merchReportGateMet -> TrailOrange
                            else -> null
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.78f)
                            .clickable { onClaimTier(tier) }
                            .testTag("hunter_tier_${tier.id}"),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Node emblem — Forest Green #1C3022 ONLY on physical Slayer/Jacket merch previews
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            isMerchPreview -> ForestBrand
                                            isClaimed -> StatusOpen
                                            xpReached -> TrailOrange
                                            else -> Color.White.copy(alpha = 0.08f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        isMerchPreview -> Icons.Rounded.Checkroom
                                        isClaimed -> Icons.Rounded.CheckCircle
                                        xpReached -> Icons.Rounded.Verified
                                        else -> Icons.Rounded.Lock
                                    },
                                    contentDescription = null,
                                    tint = if (xpReached || isMerchPreview) TextPrimary else TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${String.format("%,d", tier.requiredXp).replace(',', '.')} XP",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (xpReached) TrailOrange else TextSecondary
                                    )
                                    Text(
                                        text = when {
                                            isClaimed -> "TERKLAIM"
                                            tier.isPhysicalMerch && !merchReportGateMet -> "MIN 3 LAPORAN"
                                            xpReached -> "KLAIM"
                                            tier.isPhysicalMerch -> "MERCH FISIK"
                                            else -> "DIGITAL"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = when {
                                            isClaimed -> StatusOpen
                                            xpReached && merchReportGateMet -> TrailOrange
                                            tier.isPhysicalMerch -> StatusWarning
                                            else -> TextSecondary
                                        }
                                    )
                                }
                                Text(
                                    text = tier.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tier.subtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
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
