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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.graphics.Brush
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
import com.example.mdplpluse.data.model.PosForecast
import com.example.mdplpluse.data.model.TrailGeoData
import com.example.mdplpluse.data.sync.SyncStatus
import com.example.mdplpluse.data.sync.TrailReportEntity
import com.example.mdplpluse.data.sync.ValidationState
import com.example.mdplpluse.tracking.LiveLocationSnapshot
import com.example.mdplpluse.tracking.LiveTrackService
import com.example.mdplpluse.ui.components.GlassTint
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.components.MapTileLayer
import com.example.mdplpluse.ui.components.RealTopoMapView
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
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Screen 5 — Peta 3D & Live Track (Polarsteps + Hiking App reference strictly)
 * - Full-bleed real satellite/topographic MapLibre GL JS map with authentic jalur.geojson
 * - Minimal top floating glass chrome: left menu pill, centered title + MDPL, right SOS icon
 * - Bottom translucent frosted Liquid Glass sheet: big white readout, elapsed time,
 *   minimalist circular compass dial wired to real SensorManager, and two quiet glass pills
 *   ("Papasan QR" & "Lapor Data Jalur"). Zero fake GPS coordinates!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    summaries: List<MountainSummary>,
    selectedSlug: String,
    trackingTrailId: String,
    geoData: TrailGeoData?,
    positions: List<PosForecast>,
    tileLayer: MapTileLayer,
    isTrackingActive: Boolean,
    trackingElapsedSec: Long,
    trackedDistanceKm: Double,
    liveLocation: LiveLocationSnapshot?,
    batteryLevelPct: Int,
    lowPowerMode: Boolean,
    syncQueue: List<TrailReportEntity>,
    myPapasanCode: String,
    stempelTodayCount: Int,
    feedbackMessage: String?,
    onSelectMountain: (String) -> Unit,
    onSelectTileLayer: (MapTileLayer) -> Unit,
    onSetTrackingActive: (Boolean) -> Unit,
    onSaveHikeToJournal: () -> Unit,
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
    val compassState = rememberCompassAzimuth()

    var showControlsSheet by remember { mutableStateOf(false) }
    var showReportSheet by remember { mutableStateOf(false) }
    var showEmergencySheet by remember { mutableStateOf(false) }
    var showPapasanSheet by remember { mutableStateOf(false) }
    var showValidationSheet by remember { mutableStateOf(false) }

    val pendingReports = remember(syncQueue) { syncQueue.filter { it.status == SyncStatus.PENDING } }
    val pendingXp = remember(pendingReports) { pendingReports.sumOf { it.xpAwarded } }

    val mapCenterLat = activeSummary?.meta?.lat ?: -7.4550
    val mapCenterLon = activeSummary?.meta?.lon ?: 110.4400
    val mountainMdpl = activeSummary?.meta?.mdpl ?: 0
    val mountainName = activeSummary?.meta?.name ?: "Gunung"
    val mdplFormatted = if (mountainMdpl > 0) String.format("%,d", mountainMdpl).replace(',', '.') else "—"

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
            onTrackFeedback("Izin lokasi belum diberikan — menunggu GPS di perangkat.")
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
        // Full-bleed REAL Satellite / Topographic MapLibre GL JS Map with actual jalur.geojson
        RealTopoMapView(
            centerLat = mapCenterLat,
            centerLon = mapCenterLon,
            geoData = geoData,
            positions = positions,
            tileLayer = tileLayer,
            liveLocation = liveLocation,
            pitchDegrees = 48.0,
            interactive = true,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle atmospheric top gradient for crisp floating header legibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(PureBlack.copy(alpha = 0.62f), Color.Transparent)
                    )
                )
        )

        // Minimal Polarsteps-style Top Floating Glass Chrome
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left compact menu/layers pill
                LiquidGlass(
                    cornerRadius = 50.dp,
                    tint = GlassTint.DARK,
                    elevated = true,
                    useBackdropBlur = true,
                    shadowElevation = 6.dp
                ) {
                    IconButton(
                        onClick = { showControlsSheet = true },
                        modifier = Modifier.testTag("map_controls_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Menu peta & gunung",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Centered Mountain Title + MDPL pill
                LiquidGlass(
                    cornerRadius = 50.dp,
                    tint = GlassTint.DARK,
                    elevated = true,
                    useBackdropBlur = true,
                    shadowElevation = 6.dp,
                    modifier = Modifier.clickable { showControlsSheet = true },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isTrackingActive) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(TrailOrange, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                        }
                        Text(
                            text = "$mountainName · $mdplFormatted MDPL",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right subtle circular glass SOS button
                LiquidGlass(
                    cornerRadius = 50.dp,
                    tint = GlassTint.DARK,
                    elevated = true,
                    useBackdropBlur = true,
                    shadowElevation = 6.dp
                ) {
                    IconButton(
                        onClick = { showEmergencySheet = true },
                        modifier = Modifier.testTag("track_sos_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sos,
                            contentDescription = "Darurat 115",
                            tint = StatusClosed.copy(alpha = 0.92f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Quiet feedback toast if present
            if (feedbackMessage != null) {
                LiquidGlass(
                    cornerRadius = 16.dp,
                    tint = GlassTint.DARK,
                    useBackdropBlur = true,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = feedbackMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }

        // Bottom Translucent Frosted Liquid Glass Sheet (above FloatingGlassNavBar)
        LiquidGlass(
            cornerRadius = 28.dp,
            tint = GlassTint.DARK,
            elevated = true,
            blurRadius = 28.dp,
            useBackdropBlur = true,
            shadowElevation = 14.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 96.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Large crisp white readout + honest GPS status
                    Column(modifier = Modifier.weight(1f)) {
                        val bigReadout = when {
                            isTrackingActive && trackedDistanceKm > 0.0 ->
                                String.format(Locale.US, "%.2f km", trackedDistanceKm)
                            liveLocation != null && liveLocation.altitudeM > 0 ->
                                "${liveLocation.altitudeM} m"
                            else -> "$mdplFormatted MDPL"
                        }
                        Text(
                            text = bigReadout,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                letterSpacing = (-0.8).sp
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val gpsSubtitle = if (liveLocation != null) {
                            String.format(
                                Locale.US,
                                "%.4f, %.4f • %s",
                                liveLocation.latitude,
                                liveLocation.longitude,
                                formatElapsed(trackingElapsedSec)
                            )
                        } else if (isTrackingActive) {
                            "Menunggu sinyal GPS... • ${formatElapsed(trackingElapsedSec)}"
                        } else {
                            "Menunggu sinyal GPS..."
                        }
                        Text(
                            text = gpsSubtitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp
                            ),
                            color = Color.White.copy(alpha = 0.68f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Right: Minimalist Circular Compass Dial + Heading
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (compassState.available) {
                                    "${compassState.azimuthDeg.roundToInt()}° ${WeatherFormatter.compassDirection(compassState.azimuthDeg.roundToInt())}"
                                } else {
                                    "—"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = if (compassState.available) "Kompas" else "Tanpa sensor",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White.copy(alpha = 0.56f)
                            )
                        }
                        CompassDial(
                            azimuthDeg = compassState.azimuthDeg,
                            sensorAvailable = compassState.available,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                // Two quiet translucent frosted glass action pills (NO loud solid orange CTA!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlass(
                        cornerRadius = 50.dp,
                        tint = GlassTint.SUBTLE,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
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
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Papasan QR",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }

                    LiquidGlass(
                        cornerRadius = 50.dp,
                        tint = GlassTint.LIGHT,
                        elevated = false,
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .clickable { showReportSheet = true }
                            .testTag("track_report_trail_cta"),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Lapor Data Jalur",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    // Controls Sheet: Mountain Switcher, Satellite/Topo Layer, Live Track, Battery Guard, Offline Sync
    if (showControlsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showControlsSheet = false },
            sheetState = sheetState,
            containerColor = ElevatedSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Kontrol Peta & Pelacakan",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )

                // Live Track Play / Pause & Save to Journal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlass(
                        cornerRadius = 18.dp,
                        tint = if (isTrackingActive) GlassTint.LIGHT else GlassTint.DARK,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable {
                                handleTrackingToggle()
                                showControlsSheet = false
                            }
                            .testTag("track_toggle_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isTrackingActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = if (isTrackingActive) TrailOrange else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isTrackingActive) "Jeda Live Track" else "Mulai Live Track",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }

                    if (trackingElapsedSec > 0L) {
                        LiquidGlass(
                            cornerRadius = 18.dp,
                            tint = GlassTint.DARK,
                            modifier = Modifier
                                .height(48.dp)
                                .clickable {
                                    onSaveHikeToJournal()
                                    showControlsSheet = false
                                },
                            contentPadding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkAdd,
                                    contentDescription = "Simpan ke Jurnal",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Simpan", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                        }
                    }
                }

                // Map Tile Layer Switcher (Satelit vs Topografi)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Lapisan Peta",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    MapTileLayer.entries.forEach { layer ->
                        val active = layer == tileLayer
                        LiquidGlass(
                            cornerRadius = 50.dp,
                            tint = if (active) GlassTint.LIGHT else GlassTint.DARK,
                            modifier = Modifier
                                .clickable { onSelectTileLayer(layer) }
                                .testTag("map_layer_${layer.id}"),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = layer.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = if (active) Color.White else TextSecondary
                            )
                        }
                    }
                }

                // Battery Guard Toggle
                LiquidGlass(
                    cornerRadius = 18.dp,
                    tint = GlassTint.DARK,
                    accentBorder = if (lowPowerMode) StatusWarning else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onToggleLowPowerMode)
                        .testTag("track_low_battery_toggle"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.BatterySaver,
                                contentDescription = null,
                                tint = if (lowPowerMode) StatusWarning else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (lowPowerMode) "Hemat Baterai (Blur Dijeda)" else "GPS Adaptif 12d/15m",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "$batteryLevelPct%",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                            color = if (lowPowerMode) StatusWarning else TextSecondary
                        )
                    }
                }

                // Offline Queue & Community Validation
                if (syncQueue.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiquidGlass(
                            cornerRadius = 16.dp,
                            tint = GlassTint.DARK,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    showControlsSheet = false
                                    showValidationSheet = true
                                }
                                .testTag("track_community_reports_pill"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Validasi Titik (${syncQueue.size})", style = MaterialTheme.typography.labelMedium, color = Color.White)
                            }
                        }

                        if (pendingReports.isNotEmpty()) {
                            LiquidGlass(
                                cornerRadius = 16.dp,
                                tint = GlassTint.LIGHT,
                                modifier = Modifier
                                    .clickable {
                                        onSyncNow()
                                        showControlsSheet = false
                                    }
                                    .testTag("track_sync_banner"),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sync +$pendingXp", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        }
                    }
                }

                // Mountain Switcher
                Text(
                    text = "Pilih Gunung (30 Jalur GeoJSON)",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(summaries, key = { "track_chip_${it.meta.slug}" }) { item ->
                        val selected = item.meta.slug == selectedSlug
                        LiquidGlass(
                            cornerRadius = 50.dp,
                            tint = if (selected) GlassTint.LIGHT else GlassTint.DARK,
                            elevated = selected,
                            modifier = Modifier.clickable {
                                onSelectMountain(item.meta.slug)
                                showControlsSheet = false
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = item.meta.name,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = if (selected) Color.White else TextSecondary
                            )
                        }
                    }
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
                liveLocation = liveLocation,
                fallbackMdpl = mountainMdpl,
                onSubmit = { category, note, bytes, xp ->
                    onEnqueueReport(category, note, bytes, xp)
                    showReportSheet = false
                }
            )
        }
    }

    // Crowdsourced Community Validation Bottom Sheet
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

    // Offline-Ready Emergency Alert Sheet (BASARNAS 115)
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
                            text = if (liveLocation != null) {
                                "KOORDINAT GPS PERANGKAT"
                            } else {
                                "TITIK PUNCAK REFERENSI ($mountainName)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val emergencyLat = liveLocation?.latitude ?: mapCenterLat
                        val emergencyLon = liveLocation?.longitude ?: mapCenterLon
                        val emergencyMdpl = liveLocation?.altitudeM?.takeIf { it > 0 } ?: mountainMdpl
                        Text(
                            text = String.format(Locale.US, "%.5f, %.5f", emergencyLat, emergencyLon),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "$emergencyMdpl MDPL • Jalur $trackingTrailId" +
                                if (liveLocation == null) " (GPS belum terkunci)" else "",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                            color = TextSecondary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val emergencyLat = liveLocation?.latitude ?: mapCenterLat
                            val emergencyLon = liveLocation?.longitude ?: mapCenterLon
                            val emergencyMdpl = liveLocation?.altitudeM?.takeIf { it > 0 } ?: mountainMdpl
                            val smsText = "DARURAT MDPL Pluse+: Butuh bantuan di Gunung $mountainName ($trackingTrailId), " +
                                "Koordinat: ${String.format(Locale.US, "%.5f, %.5f", emergencyLat, emergencyLon)}, Elevasi $emergencyMdpl MDPL."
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

    // Stempel Papasan Offline Exchange Sheet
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
    var peerHandle by remember { mutableStateOf("") }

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
            Box(modifier = Modifier.fillMaxWidth()) {
                if (peerHandle.isEmpty()) {
                    Text(
                        text = "Masukkan ID / @username konfirmator",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                BasicTextField(
                    value = peerHandle,
                    onValueChange = { peerHandle = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMono,
                        color = TextPrimary
                    ),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier.fillMaxWidth()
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
                                Locale.US,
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
                            enabled = peerHandle.isNotBlank(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.16f),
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
    liveLocation: LiveLocationSnapshot?,
    fallbackMdpl: Int,
    onSubmit: (category: String, note: String, compressedBytesSize: Int, xpReward: Int) -> Unit
) {
    val quests = MdplContentCatalog.trailDataQuests
    var selectedIdx by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("") }
    var compressedBytes by remember { mutableIntStateOf(0) }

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
            text = if (liveLocation != null) {
                "GPS: ${String.format(Locale.US, "%.4f, %.4f", liveLocation.latitude, liveLocation.longitude)} • ${liveLocation.altitudeM.takeIf { it > 0 } ?: fallbackMdpl} MDPL"
            } else {
                "Menunggu sinyal GPS... • $mountainId/$trailId"
            },
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
            color = TextSecondary
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quests.indices.toList()) { idx ->
                val q = quests[idx]
                val selected = idx == selectedIdx
                LiquidGlass(
                    cornerRadius = 50.dp,
                    tint = if (selected) GlassTint.LIGHT else GlassTint.DARK,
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
                        text = "Catatan singkat kondisi jalur",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                BasicTextField(
                    value = note,
                    onValueChange = { note = it },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                    cursorBrush = SolidColor(Color.White),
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

        LiquidGlass(
            cornerRadius = 20.dp,
            tint = GlassTint.LIGHT,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clickable { onSubmit(activeQuest.title, note, compressedBytes, activeQuest.xpReward) }
                .testTag("report_submit_queue_button")
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Simpan sebagai Laporan Terbaru (+${activeQuest.xpReward} XP)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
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
                        color = Color.White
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
                        cursorBrush = SolidColor(Color.White),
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
                        cursorBrush = SolidColor(Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        LiquidGlass(
            cornerRadius = 20.dp,
            tint = if (isTrackingActive && todayCount < 5) GlassTint.LIGHT else GlassTint.DARK,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clickable(enabled = isTrackingActive && todayCount < 5) {
                    onSubmitCode(partnerCode, partnerHandle)
                }
                .testTag("papasan_confirm_button")
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (!isTrackingActive) {
                        "Aktifkan Live Track Terlebih Dahulu"
                    } else {
                        "Catat Stempel (+30 XP)"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isTrackingActive && todayCount < 5) Color.White else TextSecondary
                )
            }
        }
    }
}

@Composable
private fun CompassDial(
    azimuthDeg: Float,
    sensorAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f - 2.dp.toPx()

        drawCircle(
            color = Color.White.copy(alpha = 0.22f),
            radius = r,
            center = c,
            style = Stroke(width = 1.dp.toPx())
        )

        // Minimalist perimeter ticks every 30°
        for (deg in 0 until 360 step 30) {
            val rad = Math.toRadians(deg.toDouble())
            val isMajor = deg % 90 == 0
            val innerR = r - if (isMajor) 5.dp.toPx() else 2.5.dp.toPx()
            val start = Offset(
                c.x + (innerR * sin(rad)).toFloat(),
                c.y - (innerR * cos(rad)).toFloat()
            )
            val end = Offset(
                c.x + (r * sin(rad)).toFloat(),
                c.y - (r * cos(rad)).toFloat()
            )
            drawLine(
                color = Color.White.copy(alpha = if (isMajor) 0.70f else 0.26f),
                start = start,
                end = end,
                strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        if (sensorAvailable) {
            rotate(degrees = -azimuthDeg, pivot = c) {
                drawLine(
                    color = TrailOrange,
                    start = c,
                    end = Offset(c.x, c.y - r * 0.62f),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.50f),
                    start = c,
                    end = Offset(c.x, c.y + r * 0.44f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        drawCircle(color = Color.White, radius = 2.2.dp.toPx(), center = c)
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
        val seed = seedCode.toIntOrNull() ?: 1001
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

private data class CompassReading(val azimuthDeg: Float, val available: Boolean)

@Composable
private fun rememberCompassAzimuth(): CompassReading {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(0f) }
    var available by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val useRot = rotSensor != null
        val useFallback = !useRot && accelSensor != null && magSensor != null
        available = useRot || useFallback

        val listener = object : SensorEventListener {
            private val rotMatrix = FloatArray(9)
            private val remappedMatrix = FloatArray(9)
            private val orientation = FloatArray(3)
            private val gravity = FloatArray(3)
            private val geomagnetic = FloatArray(3)
            private var hasGravity = false
            private var hasMag = false

            private fun updateOrientation(sourceMatrix: FloatArray) {
                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
                    ?: Surface.ROTATION_0
                when (rotation) {
                    Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(
                        sourceMatrix, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, remappedMatrix
                    )
                    Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(
                        sourceMatrix, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, remappedMatrix
                    )
                    Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(
                        sourceMatrix, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, remappedMatrix
                    )
                    else -> System.arraycopy(sourceMatrix, 0, remappedMatrix, 0, 9)
                }
                SensorManager.getOrientation(remappedMatrix, orientation)
                val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                azimuth = (deg + 360f) % 360f
            }

            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        updateOrientation(rotMatrix)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                        if (hasMag && SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                            updateOrientation(rotMatrix)
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                        if (hasGravity && SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                            updateOrientation(rotMatrix)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (useRot) {
            sensorManager?.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (useFallback) {
            sensorManager?.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager?.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    return CompassReading(azimuth, available)
}

private fun formatElapsed(sec: Long): String {
    val h = sec / 3600
    val m = (sec % 3600) / 60
    val s = sec % 60
    return if (h > 0) String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%02d:%02d", m, s)
}
