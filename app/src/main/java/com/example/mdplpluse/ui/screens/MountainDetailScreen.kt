package com.example.mdplpluse.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mdplpluse.data.WeatherFormatter
import com.example.mdplpluse.data.catalog.MdplContentCatalog
import com.example.mdplpluse.data.model.FeatureFlags
import com.example.mdplpluse.data.model.MountainDetail
import com.example.mdplpluse.data.model.TrailGeoData
import com.example.mdplpluse.data.model.TrailRouteOption
import com.example.mdplpluse.data.model.TrailStatus
import com.example.mdplpluse.data.rental.RentalMarketplaceSheetContent
import com.example.mdplpluse.ui.components.GlassTint
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.components.MapTileLayer
import com.example.mdplpluse.ui.components.RealTopoMapView
import com.example.mdplpluse.ui.components.TrailStatusBadge
import com.example.mdplpluse.ui.theme.ElevatedSurface
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.PureBlack
import com.example.mdplpluse.ui.theme.StatusWarning
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary
import com.example.mdplpluse.ui.theme.TrailOrange
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Screen 2 — Detail Gunung, Real 3D Satellite/Topo Map & Cuaca Per Pos
 * Displays strictly real GeoJSON trail data, real Open-Meteo/BMKG timestamps, and honest
 * fallbacks when BMKG JSON or weather fields are unavailable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MountainDetailScreen(
    detail: MountainDetail?,
    geoData: TrailGeoData?,
    selectedTrailId: String,
    isLoading: Boolean,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectTrail: (String) -> Unit,
    onStartHike: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    if (isLoading || detail == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(PureBlack),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    val context = LocalContext.current
    val meta = detail.summary.meta
    val routes = remember(meta.slug) { MdplContentCatalog.routesForMountain(meta) }
    val activeRoute = routes.firstOrNull { it.id == selectedTrailId } ?: routes.first()
    val trailStatus = if (detail.summary.activeWarningsCount > 0) TrailStatus.DITUTUP else activeRoute.status

    val totalGeoKm = remember(geoData) {
        geoData?.lines?.sumOf { it.lengthKm }?.takeIf { it > 0.1 }
    }

    var showCompareSheet by remember { mutableStateOf(false) }
    var showRentalSheet by remember { mutableStateOf(false) }
    var tileLayer by remember { mutableStateOf(MapTileLayer.SATELLITE) }
    var selectedPosIdx by remember(meta.slug) {
        mutableIntStateOf((detail.positions.size - 1).coerceAtLeast(0))
    }

    val isStale = remember(detail.updatedAt) {
        WeatherFormatter.isDataStale(detail.updatedAt)
    }
    val ageHours = remember(detail.updatedAt) {
        WeatherFormatter.hoursSinceUpdate(detail.updatedAt)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        val topHeight = maxHeight * 0.56f
        val bottomHeight = maxHeight * 0.47f

        // TOP 56%: Real Interactive Satellite/Topographic Map with actual jalur.geojson
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(topHeight)
                .align(Alignment.TopCenter)
        ) {
            RealTopoMapView(
                centerLat = meta.lat,
                centerLon = meta.lon,
                geoData = geoData,
                positions = detail.positions,
                selectedPosIdx = selectedPosIdx,
                tileLayer = tileLayer,
                pitchDegrees = 48.0,
                interactive = true,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, PureBlack)
                        )
                    )
            )

            // Top floating glass controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlass(cornerRadius = 50.dp, tint = GlassTint.DARK) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                }

                LiquidGlass(
                    cornerRadius = 50.dp,
                    tint = GlassTint.DARK,
                    modifier = Modifier.clickable {
                        tileLayer = if (tileLayer == MapTileLayer.SATELLITE) MapTileLayer.TOPO else MapTileLayer.SATELLITE
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${activeRoute.name} · ${tileLayer.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }

                LiquidGlass(cornerRadius = 50.dp, tint = GlassTint.DARK) {
                    IconButton(
                        onClick = { onToggleFavorite(meta.slug) },
                        modifier = Modifier.testTag("detail_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Simpan favorit",
                            tint = if (isFavorite) TrailOrange else Color.White
                        )
                    }
                }
            }
        }

        // BOTTOM 47%: Translucent Liquid Glass detail sheet
        LiquidGlass(
            cornerRadius = 28.dp,
            tint = GlassTint.DARK,
            elevated = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(bottomHeight)
                .align(Alignment.BottomCenter),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gunung ${meta.name}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val mdplFormatted = String.format("%,d", meta.mdpl).replace(',', '.')
                            val geoMeta = if (geoData != null && totalGeoKm != null) {
                                String.format(Locale.US, " · %.1f km data jalur OSM", totalGeoKm)
                            } else {
                                " · ${detail.positions.size} pos cuaca"
                            }
                            Text(
                                text = "$mdplFormatted MDPL$geoMeta",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        TrailStatusBadge(status = trailStatus)
                    }

                    // Real JSON timestamp + BMKG fallback disclosure
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isStale) Icons.Rounded.WarningAmber else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (isStale) StatusWarning else TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        val sourceNote = if (detail.summary.hasBmkg) "BMKG & Open-Meteo" else "Open-Meteo (BMKG tidak tersedia)"
                        Text(
                            text = if (detail.updatedAt.isBlank()) {
                                "Update: Data tidak tersedia • $sourceNote"
                            } else if (isStale) {
                                "Update: ${WeatherFormatter.formatTimestamp(detail.updatedAt)} (${ageHours}j lalu) • $sourceNote"
                            } else {
                                "Update: ${WeatherFormatter.formatTimestamp(detail.updatedAt)} • $sourceNote"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isStale) StatusWarning else TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Horizontal Per-Post Weather Strip (real openmeteo_per_pos.json)
                    if (detail.positions.isEmpty()) {
                        LiquidGlass(
                            cornerRadius = 18.dp,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text(
                                text = "Data prakiraan per pos tidak tersedia.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(detail.positions) { idx, pos ->
                                val selected = idx == selectedPosIdx
                                val refHour = pos.hourly.firstOrNull { it.isoTime.endsWith("T10:00") }
                                    ?: pos.hourly.firstOrNull()
                                LiquidGlass(
                                    cornerRadius = 18.dp,
                                    tint = if (selected) GlassTint.LIGHT else GlassTint.DARK,
                                    elevated = selected,
                                    modifier = Modifier
                                        .width(124.dp)
                                        .clickable { selectedPosIdx = idx }
                                        .testTag("pos_weather_$idx"),
                                    contentPadding = PaddingValues(10.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = pos.name,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (selected) Color.White else TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (pos.elevationM > 0) "${pos.elevationM}m" else "—",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMono,
                                                fontSize = 9.sp
                                            ),
                                            color = TextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = WeatherFormatter.iconForWmo(refHour?.weatherCode),
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = refHour?.tempC?.let { "${it.roundToInt()}°C" } ?: "—",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = JetBrainsMono,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = Color.White
                                            )
                                        }
                                        Text(
                                            text = refHour?.windKmh?.let { "Angin ${it.roundToInt()} km/j" } ?: "Angin —",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Action Pills: Bandingkan Jalur, Booking Resmi, (gated) Rental Terdekat
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            LiquidGlass(
                                cornerRadius = 50.dp,
                                tint = GlassTint.SUBTLE,
                                modifier = Modifier
                                    .clickable { showCompareSheet = true }
                                    .testTag("detail_compare_routes"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CompareArrows,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Pilih Jalur",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        item {
                            LiquidGlass(
                                cornerRadius = 50.dp,
                                tint = GlassTint.SUBTLE,
                                modifier = Modifier
                                    .clickable {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(activeRoute.officialBookingUrl))
                                        context.startActivity(intent)
                                    }
                                    .testTag("detail_official_booking"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.ConfirmationNumber,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Booking Resmi",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        if (FeatureFlags.ENABLE_RENTAL_MODULE) {
                            item {
                                LiquidGlass(
                                    cornerRadius = 50.dp,
                                    tint = GlassTint.SUBTLE,
                                    modifier = Modifier.clickable { showRentalSheet = true },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Storefront,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Rental Terdekat",
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quiet frosted Liquid Glass CTA (consistent monochrome iOS Liquid Glass)
                LiquidGlass(
                    cornerRadius = 50.dp,
                    tint = GlassTint.LIGHT,
                    elevated = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clickable { onStartHike(meta.slug, activeRoute.id) }
                        .testTag("detail_start_hike_cta")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Mulai Pendakian",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    if (showCompareSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCompareSheet = false },
            sheetState = sheetState,
            containerColor = ElevatedSurface,
            contentColor = TextPrimary
        ) {
            CompareRoutesSheetContent(
                mountainName = meta.name,
                routes = routes,
                selectedTrailId = activeRoute.id,
                onSelectRoute = { route ->
                    onSelectTrail(route.id)
                    showCompareSheet = false
                }
            )
        }
    }

    if (showRentalSheet && FeatureFlags.ENABLE_RENTAL_MODULE) {
        ModalBottomSheet(
            onDismissRequest = { showRentalSheet = false },
            containerColor = ElevatedSurface,
            contentColor = TextPrimary
        ) {
            RentalMarketplaceSheetContent(
                mountainName = meta.name,
                onDismiss = { showRentalSheet = false }
            )
        }
    }
}

@Composable
private fun CompareRoutesSheetContent(
    mountainName: String,
    routes: List<TrailRouteOption>,
    selectedTrailId: String,
    onSelectRoute: (TrailRouteOption) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Jalur Resmi • $mountainName",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        routes.forEach { route ->
            val selected = route.id == selectedTrailId
            LiquidGlass(
                cornerRadius = 20.dp,
                tint = if (selected) GlassTint.LIGHT else GlassTint.DARK,
                elevated = selected,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectRoute(route) },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = route.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = route.officialBookingName,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TrailStatusBadge(status = route.status)
                }
            }
        }
    }
}
