package com.example.mdplpluse.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Build
import android.view.Display
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.mdplpluse.data.WeatherFormatter
import com.example.mdplpluse.data.catalog.MdplContentCatalog
import com.example.mdplpluse.data.model.MountainSummary
import com.example.mdplpluse.data.model.TrailGeoData
import com.example.mdplpluse.data.sync.SyncStatus
import com.example.mdplpluse.data.sync.TrailReportEntity
import com.example.mdplpluse.data.sync.ValidationState
import com.example.mdplpluse.tracking.LiveLocationSnapshot
import com.example.mdplpluse.tracking.LiveTrackService
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.theme.ElevatedSurface
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.PureBlack
import com.example.mdplpluse.ui.theme.StatusClosed
import com.example.mdplpluse.ui.theme.StatusOpen
import com.example.mdplpluse.ui.theme.StatusWarning
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary
import com.example.mdplpluse.ui.theme.TrailOrange
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

/**
 * Screen 5 — Live Track, Offline Sync, Kompas, Crowdsourced Validation & Stempel Papasan
 * Includes Battery Guard Foreground Service (12s / 15m adaptive GPS) and low-battery blur toggle (<20%).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    summaries: List<MountainSummary>,
    selectedSlug: String,
    trackingTrailId: String,
    geoData: TrailGeoData?,
    isTrackingActive: Boolean,
    trackingElapsedSec: Long,
    liveLocation: LiveLocationSnapshot?,
    batteryLevelPct: Int,
    lowPowerMode: Boolean,
    syncQueue: List<TrailReportEntity>,
    myPapasanCode: String,
    stempelTodayCount: Int,
    feedbackMessage: String?,
    onSelectMountain: (String) -> Unit,
    onSetTrackingActive: (Boolean) -> Unit,
    onToggleLowPowerMode: () -> Unit,
    onTrackFeedback: (String) -> Unit,
    onEnqueueReport: (category: String, note: String, compressedBytesSize: Int, xpReward: Int) -> Unit,
    onConfirmReport: (reportId: String, confirmerHandle: String) -> Unit,
    onSyncNow: () -> Unit,
    onExchangeStempel: (code: String, handle: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeSummary = remember(summaries, selectedSlug) {
        summaries.firstOrNull { it.meta.slug == selectedSlug } ?: summaries.firstOrNull()
    }
    val azimuthDeg = rememberCompassAzimuth()

    var showReportSheet by remember { mutableStateOf(false) }
    var showEmergencySheet by remember { mutableStateOf(false) }
    var showPapasanSheet by remember { mutableStateOf(false) }
    var showValidationSheet by remember { mutableStateOf(false) }

    val pendingReports = remember(syncQueue) { syncQueue.filter { it.status == SyncStatus.PENDING } }
    val pendingXp = remember(pendingReports) { pendingReports.sumOf { it.xpAwarded } }

    val displayLat = liveLocation?.latitude ?: activeSummary?.meta?.lat ?: -7.4550
    val displayLon = liveLocation?.longitude ?: activeSummary?.meta?.lon ?: 110.4400
    val displayMdpl = liveLocation?.altitudeM?.takeIf { it > 0 } ?: activeSummary?.meta?.mdpl ?: 3145
    val mountainName = activeSummary?.meta?.name ?: "Merbabu"

    val requiredPermissions = remember {
        buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val hasLocation = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onSetTrackingActive(true)
        if (hasLocation) {
            LiveTrackService.startService(context, mountainName, trackingTrailId)
        } else {
            onTrackFeedback("Izin lokasi ditolak — Live Track berjalan dalam mode timer hemat.")
        }
    }

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
    }

    // Keep Foreground Service synced when tracking starts/stops from DetailScreen or toggle button
    LaunchedEffect(isTrackingActive, mountainName, trackingTrailId) {
        if (isTrackingActive) {
            if (hasLocationPermission()) {
                LiveTrackService.startService(context, mountainName, trackingTrailId)
            }
        } else {
            LiveTrackService.stopService(context)
        }
    }

    fun handleTrackingToggle() {
        if (isTrackingActive) {
            onSetTrackingActive(false)
            LiveTrackService.stopService(context)
        } else {
            val missingAny = requiredPermissions.any { perm ->
                ContextCompat.checkSelfPermission(context, perm) != PackageManager.PERMISSION_GRANTED
            }
            if (missingAny) {
                permissionLauncher.launch(requiredPermissions)
            } else {
                onSetTrackingActive(true)
                LiveTrackService.startService(context, mountainName, trackingTrailId)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        // Full-screen 3D Route Map
        Interactive3DTopoCanvas(
            geoData = geoData,
            positions = emptyList(),
            selectedPosIdx = 0,
            modifier = Modifier.fillMaxSize()
        )

        // Top Slim Pill (MDPL & Elapsed Time) + Battery Guard + Mountain Switcher + Offline Sync
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlass(
                    cornerRadius = 50.dp,
                    elevated = true,
                    accentBorder = if (isTrackingActive) TrailOrange else null,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    if (isTrackingActive) TrailOrange else TextSecondary,
                                    CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$displayMdpl MDPL • ${formatElapsed(trackingElapsedSec)}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlass(cornerRadius = 50.dp) {
                        IconButton(
                            onClick = ::handleTrackingToggle,
                            modifier = Modifier.testTag("track_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isTrackingActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isTrackingActive) "Jeda Live Track" else "Mulai Live Track",
                                tint = if (isTrackingActive) TrailOrange else TextPrimary
                            )
                        }
                    }

                    LiquidGlass(
                        cornerRadius = 50.dp,
                        accentBorder = StatusClosed.copy(alpha = 0.6f)
                    ) {
                        IconButton(
                            onClick = { showEmergencySheet = true },
                            modifier = Modifier.testTag("track_sos_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sos,
                                contentDescription = "Darurat 115",
                                tint = StatusClosed
                            )
                        }
                    }
                }
            }

            // Battery Guard Pill + Crowdsourced Validation Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlass(
                    cornerRadius = 50.dp,
                    elevated = lowPowerMode,
                    accentBorder = if (lowPowerMode) StatusWarning else null,
                    modifier = Modifier
                        .clickable(onClick = onToggleLowPowerMode)
                        .testTag("track_low_battery_toggle"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.BatterySaver,
                            contentDescription = "Mode hemat baterai",
                            tint = if (lowPowerMode) StatusWarning else TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (lowPowerMode) {
                                "Blur Dijeda • $batteryLevelPct%"
                            } else {
                                "GPS 12d/15m • $batteryLevelPct%"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Medium
                            ),
                            color = if (lowPowerMode) StatusWarning else TextSecondary
                        )
                    }
                }

                if (syncQueue.isNotEmpty()) {
                    LiquidGlass(
                        cornerRadius = 50.dp,
                        elevated = true,
                        modifier = Modifier
                            .clickable { showValidationSheet = true }
                            .testTag("track_community_reports_pill"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = "Validasi laporan komunitas",
                                tint = TrailOrange,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Titik (${syncQueue.size})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Quick Mountain Switcher
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(summaries, key = { "track_chip_${it.meta.slug}" }) { item ->
                    val selected = item.meta.slug == selectedSlug
                    LiquidGlass(
                        cornerRadius = 50.dp,
                        elevated = selected,
                        accentBorder = if (selected) TrailOrange else null,
                        modifier = Modifier.clickable { onSelectMountain(item.meta.slug) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = item.meta.name,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = if (selected) TextPrimary else TextSecondary
                        )
                    }
                }
            }

            // Offline Queue Banner (Menunggu Sinyal / Pending XP)
            if (pendingReports.isNotEmpty()) {
                LiquidGlass(
                    cornerRadius = 18.dp,
                    accentBorder = StatusWarning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onSyncNow)
                        .testTag("track_sync_banner"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudUpload,
                                contentDescription = null,
                                tint = StatusWarning,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Menunggu Sinyal • ${pendingReports.size} laporan (+$pendingXp XP Pending)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Sync",
                            style = MaterialTheme.typography.labelLarge,
                            color = TrailOrange
                        )
                    }
                }
            }

            if (feedbackMessage != null) {
                LiquidGlass(
                    cornerRadius = 16.dp,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = feedbackMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
            }
        }

        // Bottom Floating Compass Card + Action Buttons above Floating Nav
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Minimalist Dark Compass Card + Offline Coordinates
            LiquidGlass(
                cornerRadius = 22.dp,
                elevated = true,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompassDial(
                        azimuthDeg = azimuthDeg,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${azimuthDeg.roundToInt()}° ${WeatherFormatter.compassDirection(azimuthDeg.roundToInt())} • $mountainName",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                            color = TextPrimary
                        )
                        Text(
                            text = String.format(
                                "%.4f°, %.4f° • Jalur %s",
                                displayLat,
                                displayLon,
                                trackingTrailId
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp
                            ),
                            color = TextSecondary
                        )
                    }
                }
            }

            // Two Clean Bottom Actions: Stempel Papasan + Lapor Data Jalur
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlass(
                    cornerRadius = 20.dp,
                    elevated = true,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clickable { showPapasanSheet = true }
                        .testTag("track_papasan_button"),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Papasan ($stempelTodayCount/5)",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }

                Button(
                    onClick = { showReportSheet = true },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TrailOrange,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1.15f)
                        .height(50.dp)
                        .testTag("track_report_trail_cta")
                ) {
                    Text(
                        text = "Lapor Data Jalur",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }

    // Low-friction "Lapor Data Jalur" Glass Bottom Sheet
    if (showReportSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showReportSheet = false },
            sheetState = sheetState,
            containerColor = ElevatedSurface,
            contentColor = TextPrimary
        ) {
            TrailReportSheetContent(
                mountainName = mountainName,
                mountainId = selectedSlug,
                trailId = trackingTrailId,
                lat = displayLat,
                lon = displayLon,
                mdpl = displayMdpl,
                onSubmit = { category, note, bytes, xp ->
                    onEnqueueReport(category, note, bytes, xp)
                    showReportSheet = false
                }
            )
        }
    }

    // Crowdsourced Community Validation Bottom Sheet ("Laporan Terbaru" -> "Terverifikasi Komunitas")
    if (showValidationSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showValidationSheet = false },
            sheetState = sheetState,
            containerColor = ElevatedSurface,
            contentColor = TextPrimary
        ) {
            CommunityReportsSheetContent(
                reports = syncQueue,
                onConfirmReport = onConfirmReport
            )
        }
    }

    // Offline-Ready Emergency Alert Sheet (Large Lat/Lng + SMS/Call 115)
    if (showEmergencySheet) {
        ModalBottomSheet(
            onDismissRequest = { showEmergencySheet = false },
            containerColor = ElevatedSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Sos,
                        contentDescription = null,
                        tint = StatusClosed,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sinyal Darurat Offline (BASARNAS)",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }

                LiquidGlass(
                    cornerRadius = 20.dp,
                    accentBorder = StatusClosed,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column {
                        Text(
                            text = "KOORDINAT GPS TERAKHIR ($mountainName)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = String.format("%.5f, %.5f", displayLat, displayLon),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "$displayMdpl MDPL • Jalur $trackingTrailId",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                            color = TrailOrange
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val smsText = "DARURAT MDPL Pluse+: Butuh bantuan di Gunung $mountainName ($trackingTrailId), " +
                                "Koordinat: ${String.format("%.5f, %.5f", displayLat, displayLon)}, Elevasi $displayMdpl MDPL."
                            context.startActivity(
                                Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:115")).apply {
                                    putExtra("sms_body", smsText)
                                }
                            )
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.14f),
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SMS 115", style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:115")))
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StatusClosed,
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Panggil 115", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    // Stempel Papasan Offline StreetPass-Style Exchange Sheet
    if (showPapasanSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPapasanSheet = false },
            containerColor = ElevatedSurface,
            contentColor = TextPrimary
        ) {
            StempelPapasanSheetContent(
                myCode = myPapasanCode,
                isTrackingActive = isTrackingActive,
                todayCount = stempelTodayCount,
                onSubmitCode = { code, handle ->
                    onExchangeStempel(code, handle)
                    showPapasanSheet = false
                }
            )
        }
    }
}

@Composable
private fun CommunityReportsSheetContent(
    reports: List<TrailReportEntity>,
    onConfirmReport: (reportId: String, confirmerHandle: String) -> Unit
) {
    var peerHandle by remember { mutableStateOf("@pendaki_selo") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(520.dp)
            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Validasi Titik Komunitas",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        Text(
            text = "Laporan baru ditandai \"Laporan Terbaru\" dan otomatis menjadi \"Terverifikasi Komunitas\" setelah 2–3 pendaki berbeda mengonfirmasi titik yang sama.",
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = TextSecondary
        )

        LiquidGlass(
            cornerRadius = 16.dp,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ID Pendaki:",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = peerHandle,
                    onValueChange = { peerHandle = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMono,
                        color = TextPrimary
                    ),
                    cursorBrush = SolidColor(TrailOrange),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(reports, key = { it.id }) { report ->
                val isVerified = report.validationState == ValidationState.COMMUNITY_VERIFIED
                LiquidGlass(
                    cornerRadius = 20.dp,
                    elevated = isVerified,
                    accentBorder = if (isVerified) StatusOpen else StatusWarning,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isVerified) Icons.Rounded.Verified else Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = if (isVerified) StatusOpen else StatusWarning,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${report.validationState.label} (${report.confirmationsCount}/3)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isVerified) StatusOpen else StatusWarning
                                )
                            }
                            Text(
                                text = report.status.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                color = TextSecondary
                            )
                        }

                        Text(
                            text = "${report.category} • ${report.mountainId}/${report.trailId}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = report.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = String.format(
                                "%.4f, %.4f • %d MDPL • Konfirmasi: %s",
                                report.latitude,
                                report.longitude,
                                report.mdpl,
                                report.confirmedByHandles.joinToString(", ")
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = TextSecondary
                        )

                        Button(
                            onClick = { onConfirmReport(report.id, peerHandle) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isVerified) Color.White.copy(alpha = 0.14f) else TrailOrange,
                                contentColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("confirm_report_${report.id}")
                        ) {
                            Text(
                                text = if (isVerified) "Tambah Konfirmasi (${report.confirmationsCount}/3)" else "Konfirmasi Titik Ini",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrailReportSheetContent(
    mountainName: String,
    mountainId: String,
    trailId: String,
    lat: Double,
    lon: Double,
    mdpl: Int,
    onSubmit: (category: String, note: String, compressedBytesSize: Int, xpReward: Int) -> Unit
) {
    val quests = MdplContentCatalog.trailDataQuests
    var selectedIdx by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("") }
    var compressedBytes by remember { mutableIntStateOf(0) }

    // Live camera capture ONLY (no gallery picker) — compressed to JPEG bytes
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, out)
            compressedBytes = out.size()
        }
    }

    val activeQuest = quests[selectedIdx]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Lapor Data Jalur • $mountainName",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        Text(
            text = "Auto GPS: ${String.format("%.4f, %.4f", lat, lon)} • $mdpl MDPL • $mountainId/$trailId",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
            color = TextSecondary
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quests.indices.toList()) { idx ->
                val q = quests[idx]
                val selected = idx == selectedIdx
                LiquidGlass(
                    cornerRadius = 50.dp,
                    elevated = selected,
                    accentBorder = if (selected) TrailOrange else null,
                    modifier = Modifier.clickable { selectedIdx = idx },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = "${q.title} (+${q.xpReward} XP)",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = if (selected) TextPrimary else TextSecondary
                    )
                }
            }
        }

        LiquidGlass(
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (note.isEmpty()) {
                    Text(
                        text = "Catatan singkat (opsional, misal: air deras / sinyal 4G)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                BasicTextField(
                    value = note,
                    onValueChange = { note = it },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                    cursorBrush = SolidColor(TrailOrange),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        LiquidGlass(
            cornerRadius = 18.dp,
            elevated = compressedBytes > 0,
            accentBorder = if (compressedBytes > 0) StatusOpen else null,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { cameraLauncher.launch(null) }
                .testTag("report_live_camera_button"),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (compressedBytes > 0) Icons.Rounded.CheckCircle else Icons.Rounded.AddAPhoto,
                    contentDescription = null,
                    tint = if (compressedBytes > 0) StatusOpen else TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (compressedBytes > 0) {
                        "Foto Kamera Terkompresi (${compressedBytes / 1024} KB)"
                    } else {
                        "Ambil Foto Langsung (Kamera Saja)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
            }
        }

        Button(
            onClick = { onSubmit(activeQuest.title, note, compressedBytes, activeQuest.xpReward) },
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TrailOrange,
                contentColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("report_submit_queue_button")
        ) {
            Text(
                text = "Simpan sebagai Laporan Terbaru (+${activeQuest.xpReward} XP)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun StempelPapasanSheetContent(
    myCode: String,
    isTrackingActive: Boolean,
    todayCount: Int,
    onSubmitCode: (String, String) -> Unit
) {
    var partnerCode by remember { mutableStateOf("") }
    var partnerHandle by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Stempel Papasan Offline",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        Text(
            text = "Tukar kode 4-digit atau QR saat berpapasan di jalur (+30 XP/pendaki, maks 5/hari, 1 pendaki hanya dihitung sekali per gunung dalam 30 hari).",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        LiquidGlass(
            cornerRadius = 22.dp,
            elevated = true,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DeterministicQrMatrix(
                    seedCode = myCode,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "KODE PAPASAN KAMU",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = myCode,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp
                        ),
                        color = TrailOrange
                    )
                    Text(
                        text = "Hari ini: $todayCount / 5 papasan",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LiquidGlass(
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box {
                    if (partnerCode.isEmpty()) {
                        Text("4 Digit Kode", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    BasicTextField(
                        value = partnerCode,
                        onValueChange = { if (it.length <= 4) partnerCode = it.filter { c -> c.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMono,
                            color = TextPrimary
                        ),
                        cursorBrush = SolidColor(TrailOrange),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            LiquidGlass(
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                modifier = Modifier.weight(1.3f)
            ) {
                Box {
                    if (partnerHandle.isEmpty()) {
                        Text("@username (opsional)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    BasicTextField(
                        value = partnerHandle,
                        onValueChange = { partnerHandle = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                        cursorBrush = SolidColor(TrailOrange),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Button(
            onClick = { onSubmitCode(partnerCode, partnerHandle) },
            enabled = isTrackingActive && todayCount < 5,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TrailOrange,
                contentColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("papasan_confirm_button")
        ) {
            Text(
                text = if (!isTrackingActive) {
                    "Aktifkan Live Track Terlebih Dahulu"
                } else {
                    "Catat Stempel (+30 XP)"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun CompassDial(
    azimuthDeg: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f - 3.dp.toPx()

        drawCircle(
            color = Color.White.copy(alpha = 0.16f),
            radius = r,
            center = c,
            style = Stroke(width = 1.5.dp.toPx())
        )

        rotate(degrees = -azimuthDeg, pivot = c) {
            drawLine(
                color = TrailOrange,
                start = c,
                end = Offset(c.x, c.y - r * 0.72f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.45f),
                start = c,
                end = Offset(c.x, c.y + r * 0.55f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        drawCircle(color = TextPrimary, radius = 3.dp.toPx(), center = c)
    }
}

@Composable
fun DeterministicQrMatrix(
    seedCode: String,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(6.dp)
    ) {
        val cells = 7
        val cellW = size.width / cells
        val seed = seedCode.toIntOrNull() ?: 6418
        for (row in 0 until cells) {
            for (col in 0 until cells) {
                val isCorner = (row < 2 && col < 2) || (row < 2 && col >= cells - 2) || (row >= cells - 2 && col < 2)
                val bit = ((seed + row * 13 + col * 7) % 3) != 0
                if (isCorner || bit) {
                    drawRect(
                        color = PureBlack,
                        topLeft = Offset(col * cellW, row * cellW),
                        size = androidx.compose.ui.geometry.Size(cellW * 0.88f, cellW * 0.88f)
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberCompassAzimuth(): Float {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(24f) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        val listener = object : SensorEventListener {
            private val rotMatrix = FloatArray(9)
            private val remappedMatrix = FloatArray(9)
            private val orientation = FloatArray(3)

            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                    val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
                        ?: Surface.ROTATION_0
                    when (rotation) {
                        Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(
                            rotMatrix, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, remappedMatrix
                        )
                        Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(
                            rotMatrix, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, remappedMatrix
                        )
                        Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(
                            rotMatrix, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, remappedMatrix
                        )
                        else -> System.arraycopy(rotMatrix, 0, remappedMatrix, 0, 9)
                    }
                    SensorManager.getOrientation(remappedMatrix, orientation)
                    val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                    azimuth = (deg + 360f) % 360f
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotSensor != null) {
            sensorManager.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    return azimuth
}

private fun formatElapsed(sec: Long): String {
    val h = sec / 3600
    val m = (sec % 3600) / 60
    val s = sec % 60
    return if (h > 0) String.format("%02d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
}
