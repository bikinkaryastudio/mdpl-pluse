package com.example.mdplpluse.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mdplpluse.data.model.CctvStation
import com.example.mdplpluse.ui.components.GlassTint
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.theme.PureBlack
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary

/**
 * Screen 3 — Live CCTV Gunung
 * Strictly honest: displays no fake "LIVE" scanlines or static photos pretending to be live feeds.
 * Only renders a live stream link when a verified streamUrl is configured; otherwise shows
 * a clean empty state explaining no agency camera stream is connected yet.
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
    val context = LocalContext.current
    val activeStation = stations.firstOrNull { it.id == selectedStationId } ?: stations.firstOrNull()
    val hasVerifiedStream = !activeStation?.streamUrl.isNullOrBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlass(cornerRadius = 50.dp, tint = GlassTint.DARK) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("cctv_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
            }
            Text(
                text = "CCTV Gunung",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        // Honest Empty / Connected State
        LiquidGlass(
            cornerRadius = 28.dp,
            tint = GlassTint.DARK,
            elevated = true,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 36.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VideocamOff,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = if (hasVerifiedStream) {
                        activeStation?.stationName ?: "Kamera Terhubung"
                    } else {
                        "Kamera belum terhubung untuk gunung ini"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (hasVerifiedStream) {
                        "Stream resmi terverifikasi dari ${activeStation?.agency}."
                    } else {
                        "MDPL Pluse+ tidak menampilkan siaran palsu atau foto statis berlabel LIVE. " +
                            "Stream langsung hanya aktif jika URL kamera resmi BMKG / PVMBG telah terhubung."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                if (hasVerifiedStream && activeStation?.streamUrl != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LiquidGlass(
                        cornerRadius = 50.dp,
                        tint = GlassTint.LIGHT,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(activeStation.streamUrl))
                                )
                            }
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Buka Stream Resmi",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        LiquidGlass(
            cornerRadius = 50.dp,
            tint = GlassTint.LIGHT,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clickable(onClick = onBack)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Kembali",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
            }
        }
    }
}
