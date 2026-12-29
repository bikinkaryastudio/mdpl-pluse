package com.example.mdplpluse.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mdplpluse.data.model.CctvStation
import com.example.mdplpluse.data.model.MountainMeta
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.components.MountainPhoto
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.LiveRed
import com.example.mdplpluse.ui.theme.PureBlack
import com.example.mdplpluse.ui.theme.StatusOpen
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary
import com.example.mdplpluse.ui.theme.TrailOrange

/**
 * Screen 3 — Live CCTV Gunung (BMKG / PVMBG)
 * Clean 16:9 live feed player on pure #000000, subtle red "LIVE" dot + station name,
 * camera switcher pills below, and quiet glass button "Laporkan Kondisi Visual (+25 XP)".
 */
@Composable
fun LiveCctvScreen(
    stations: List<CctvStation>,
    selectedStationId: String,
    feedbackMessage: String?,
    onSelectStation: (String) -> Unit,
    onReportVisualCondition: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val activeStation = stations.firstOrNull { it.id == selectedStationId } ?: stations.first()

    val pulseTransition = rememberInfiniteTransition(label = "liveDot")
    val liveAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "liveAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Minimal Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlass(cornerRadius = 50.dp) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("cctv_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextPrimary
                        )
                    }
                }
                Text(
                    text = "Live CCTV Gunung",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.size(48.dp))
            }

            // 16:9 Live Feed Player
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0A0A0C))
            ) {
                MountainPhoto(
                    imageUrl = MountainMeta.imageUrlForSlug(activeStation.mountainSlug),
                    contentDescription = activeStation.stationName,
                    modifier = Modifier.fillMaxSize()
                )

                // Subtle telemetry scanline overlay
                Canvas(modifier = Modifier.fillMaxSize()) {
                    var y = 0f
                    val step = 6.dp.toPx()
                    while (y < size.height) {
                        drawLine(
                            color = Color.Black.copy(alpha = 0.16f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f
                        )
                        y += step
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    PureBlack.copy(alpha = 0.55f),
                                    Color.Transparent,
                                    PureBlack.copy(alpha = 0.72f)
                                )
                            )
                        )
                )

                // Top-left subtle red LIVE dot + station name
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(PureBlack.copy(alpha = 0.65f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .alpha(liveAlpha)
                            .background(LiveRed, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LIVE • ${activeStation.stationName}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.4.sp
                        ),
                        color = TextPrimary
                    )
                }

                // Bottom-left camera metadata
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "${activeStation.agency} • ${activeStation.elevationM} MDPL",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                        color = TextPrimary
                    )
                    Text(
                        text = "${activeStation.visibilityNote} • ${activeStation.windNote}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            // Camera switcher pills
            Text(
                text = "Pilih Stasiun Pengamatan",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(stations, key = { it.id }) { st ->
                    val selected = st.id == activeStation.id
                    LiquidGlass(
                        cornerRadius = 50.dp,
                        elevated = selected,
                        accentBorder = if (selected) TrailOrange else null,
                        modifier = Modifier
                            .clickable { onSelectStation(st.id) }
                            .testTag("cctv_pill_${st.id}"),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column {
                            Text(
                                text = st.mountainName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) TextPrimary else TextSecondary
                            )
                            Text(
                                text = st.cameraLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            if (feedbackMessage != null) {
                LiquidGlass(
                    cornerRadius = 18.dp,
                    accentBorder = StatusOpen,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = StatusOpen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = feedbackMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Quiet glass button: "Laporkan Kondisi Visual (+25 XP)"
        LiquidGlass(
            cornerRadius = 22.dp,
            elevated = true,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onReportVisualCondition("Visual puncak terpantau dari CCTV") }
                .testTag("cctv_report_visual_button"),
            contentPadding = PaddingValues(vertical = 16.dp, horizontal = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Laporkan Kondisi Visual (+25 XP)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
            }
        }
    }
}
