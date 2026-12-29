package com.example.mdplpluse.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.mdplpluse.data.model.PosForecast
import com.example.mdplpluse.data.model.TrailGeoData
import com.example.mdplpluse.data.model.TrailRouteOption
import com.example.mdplpluse.data.model.TrailStatus
import com.example.mdplpluse.data.rental.RentalMarketplaceSheetContent
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.components.TrailStatusBadge
import com.example.mdplpluse.ui.theme.ElevatedSurface
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.PureBlack
import com.example.mdplpluse.ui.theme.StatusWarning
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary
import com.example.mdplpluse.ui.theme.TrailOrange
import kotlin.math.roundToInt

/**
 * Screen 2 — Detail Gunung, Cuaca Per Pos & Bandingkan Jalur
 * Top 58%: Interactive 3D topographic trail map with glowing #F07C1A trail line, checkpoint dots, and hiker avatar pins.
 * Bottom 42%: Airy Liquid Glass sheet with status, inline stats, per-post weather strip + stale check (>6h),
 * quick action pills ("Bandingkan Jalur", "Booking Resmi", gated "Rental Terdekat"), and full-width #F07C1A CTA.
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
            CircularProgressIndicator(color = TrailOrange)
        }
        return
    }

    val context = LocalContext.current
    val meta = detail.summary.meta
    val routes = remember(meta.slug) { MdplContentCatalog.routesForMountain(meta) }
    val activeRoute = routes.firstOrNull { it.id == selectedTrailId } ?: routes.first()
    val trailStatus = if (detail.summary.activeWarningsCount > 0) TrailStatus.DITUTUP else activeRoute.status

    var showCompareSheet by remember { mutableStateOf(false) }
    var showRentalSheet by remember { mutableStateOf(false) }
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
        val topHeight = maxHeight * 0.58f
        val bottomHeight = maxHeight * 0.45f

        // TOP 58%: Interactive 3D Topographic Trail Map
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(topHeight)
                .align(Alignment.TopCenter)
        ) {
            Interactive3DTopoCanvas(
                geoData = geoData,
                positions = detail.positions,
                selectedPosIdx = selectedPosIdx,
                modifier = Modifier.fillMaxSize()
            )

            // Smooth bottom edge blend into bottom sheet
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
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
                LiquidGlass(cornerRadius = 50.dp) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextPrimary
                        )
                    }
                }

                LiquidGlass(
                    cornerRadius = 50.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = activeRoute.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }

                LiquidGlass(cornerRadius = 50.dp) {
                    IconButton(
                        onClick = { onToggleFavorite(meta.slug) },
                        modifier = Modifier.testTag("detail_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Simpan favorit",
                            tint = if (isFavorite) TrailOrange else TextPrimary
                        )
                    }
                }
            }
        }

        // BOTTOM 42% (with soft 3% overlap for rounded liquid glass sheet)
        LiquidGlass(
            cornerRadius = 28.dp,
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
                    // Header: Mountain Name + Status Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gunung ${meta.name}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val mdplFormatted = String.format("%,d", meta.mdpl).replace(',', '.')
                            Text(
                                text = "$mdplFormatted MDPL • ${activeRoute.distanceKm} km • ${activeRoute.durationHours} jam",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        TrailStatusBadge(status = trailStatus)
                    }

                    // Last-updated timestamp + stale warning if >6h
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isStale) Icons.Rounded.WarningAmber else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (isStale) StatusWarning else TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isStale) {
                                "Data ${ageHours}j lalu • Mungkin kedaluwarsa (>6 jam)"
                            } else {
                                "Diperbarui ${WeatherFormatter.formatTimestamp(detail.updatedAt)}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isStale) StatusWarning else TextSecondary
                        )
                    }

                    // Horizontal Per-Post Weather Strip (Basecamp -> Pos 1..3 -> Puncak)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(detail.positions) { idx, pos ->
                            val selected = idx == selectedPosIdx
                            val refHour = pos.hourly.firstOrNull { it.isoTime.endsWith("T10:00") }
                                ?: pos.hourly.firstOrNull()
                            LiquidGlass(
                                cornerRadius = 18.dp,
                                elevated = selected,
                                accentBorder = if (selected) TrailOrange else null,
                                modifier = Modifier
                                    .width(120.dp)
                                    .clickable { selectedPosIdx = idx }
                                    .testTag("pos_weather_$idx"),
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = pos.name,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (selected) TextPrimary else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${pos.elevationM}m",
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
                                            imageVector = WeatherFormatter.iconForWmo(refHour?.weatherCode ?: 3),
                                            contentDescription = null,
                                            tint = TextPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${(refHour?.tempC ?: 14.0).roundToInt()}°C",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = TextPrimary
                                        )
                                    }
                                    Text(
                                        text = "Angin ${(refHour?.windKmh ?: 8.0).roundToInt()} km/j",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Quick Action Pills: Bandingkan Jalur, Booking Resmi, (gated) Rental Terdekat
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            LiquidGlass(
                                cornerRadius = 50.dp,
                                modifier = Modifier
                                    .clickable { showCompareSheet = true }
                                    .testTag("detail_compare_routes"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CompareArrows,
                                        contentDescription = null,
                                        tint = TextPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Bandingkan Jalur",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        item {
                            LiquidGlass(
                                cornerRadius = 50.dp,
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
                                        tint = TextPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Booking Resmi",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        if (FeatureFlags.ENABLE_RENTAL_MODULE) {
                            item {
                                LiquidGlass(
                                    cornerRadius = 50.dp,
                                    modifier = Modifier.clickable { showRentalSheet = true },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Storefront,
                                            contentDescription = null,
                                            tint = TextPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Rental Terdekat",
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Full-width #F07C1A CTA "Mulai Pendakian"
                Button(
                    onClick = { onStartHike(meta.slug, activeRoute.id) },
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TrailOrange,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("detail_start_hike_cta")
                ) {
                    Text(
                        text = "Mulai Pendakian",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    )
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
            text = "Bandingkan Jalur • $mountainName",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        routes.forEach { route ->
            val selected = route.id == selectedTrailId
            LiquidGlass(
                cornerRadius = 20.dp,
                elevated = selected,
                accentBorder = if (selected) TrailOrange else null,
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
                            text = "${route.distanceKm} km • ${route.durationHours} jam • +${route.elevationGainM}m • ${route.difficulty}",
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

/**
 * Interactive 3D-tilted Topographic Trail Map with glowing #F07C1A active trail line,
 * checkpoint dots (Basecamp, Pos 1-3, Puncak), and hiker avatar pins.
 */
@Composable
fun Interactive3DTopoCanvas(
    geoData: TrailGeoData?,
    positions: List<PosForecast>,
    selectedPosIdx: Int,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1.1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .background(PureBlack)
            .pointerInput(geoData?.mountainSlug) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.8f, 5.5f)
                    offset += pan
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val anchor = Offset(w / 2f, h * 0.52f)

            // 3D perspective topographic contour ellipses
            for (ring in 1..7) {
                val rx = ring * 44.dp.toPx()
                val ry = rx * 0.56f // 3D tilt foreshortening
                drawOval(
                    color = Color.White.copy(alpha = 0.055f),
                    topLeft = Offset(anchor.x - rx, anchor.y - ry),
                    size = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            withTransform({
                translate(left = offset.x, top = offset.y)
                scale(scaleX = scale, scaleY = scale, pivot = anchor)
            }) {
                if (geoData != null && geoData.lines.isNotEmpty()) {
                    val lonSpan = (geoData.maxLon - geoData.minLon).coerceAtLeast(0.005)
                    val latSpan = (geoData.maxLat - geoData.minLat).coerceAtLeast(0.005)
                    val drawW = w * 0.78f
                    val drawH = h * 0.56f // 3D oblique compression
                    val mapScale = minOf(drawW / lonSpan.toFloat(), drawH / latSpan.toFloat())
                    val cx = (geoData.minLon + geoData.maxLon) / 2.0
                    val cy = (geoData.minLat + geoData.maxLat) / 2.0

                    fun project3D(lon: Double, lat: Double): Offset {
                        val px = anchor.x + ((lon - cx) * mapScale).toFloat()
                        val py = anchor.y - ((lat - cy) * mapScale * 0.72f).toFloat()
                        return Offset(px, py)
                    }

                    // Secondary network trails in subtle hairline white
                    geoData.lines.drop(1).forEach { line ->
                        val p = Path()
                        line.points.forEachIndexed { idx, pt ->
                            val o = project3D(pt.lon, pt.lat)
                            if (idx == 0) p.moveTo(o.x, o.y) else p.lineTo(o.x, o.y)
                        }
                        drawPath(
                            path = p,
                            color = Color.White.copy(alpha = 0.22f),
                            style = Stroke(
                                width = (1.3.dp.toPx() / scale).coerceAtLeast(0.8f),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // Glowing #F07C1A active route line
                    val primaryLines = geoData.lines.take(3)
                    primaryLines.forEach { line ->
                        val p = Path()
                        line.points.forEachIndexed { idx, pt ->
                            val o = project3D(pt.lon, pt.lat)
                            if (idx == 0) p.moveTo(o.x, o.y) else p.lineTo(o.x, o.y)
                        }
                        drawPath(
                            path = p,
                            color = TrailOrange.copy(alpha = 0.28f),
                            style = Stroke(
                                width = (7.dp.toPx() / scale).coerceAtLeast(2.2f),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                        drawPath(
                            path = p,
                            color = TrailOrange,
                            style = Stroke(
                                width = (2.6.dp.toPx() / scale).coerceAtLeast(1.1f),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }

                // Checkpoint dots (Basecamp, Pos 1-3, Puncak) & Hiker Avatar Pins
                if (positions.isNotEmpty()) {
                    val posPoints = positions.mapIndexed { idx, _ ->
                        val t = if (positions.size == 1) 0.5f else idx.toFloat() / (positions.size - 1)
                        Offset(
                            x = w * (0.20f + 0.60f * t),
                            y = h * (0.76f - 0.50f * t)
                        )
                    }

                    if (geoData == null || geoData.lines.isEmpty()) {
                        val fallbackPath = Path()
                        posPoints.forEachIndexed { i, pt ->
                            if (i == 0) fallbackPath.moveTo(pt.x, pt.y) else fallbackPath.lineTo(pt.x, pt.y)
                        }
                        drawPath(
                            path = fallbackPath,
                            color = TrailOrange.copy(alpha = 0.25f),
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = fallbackPath,
                            color = TrailOrange,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    posPoints.forEachIndexed { idx, pt ->
                        val isSelected = idx == selectedPosIdx
                        val r = (if (isSelected) 7.dp.toPx() else 4.5.dp.toPx()) / scale
                        drawCircle(
                            color = if (isSelected) TrailOrange.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.22f),
                            radius = r * 2f,
                            center = pt
                        )
                        drawCircle(
                            color = if (isSelected) TrailOrange else Color.White,
                            radius = r,
                            center = pt
                        )
                    }

                    // Hiker avatar pins on trail
                    if (posPoints.size >= 2) {
                        val hikerPin = posPoints[posPoints.size / 2]
                        val pinR = 9.dp.toPx() / scale
                        drawCircle(color = Color.White, radius = pinR, center = hikerPin)
                        drawCircle(color = TrailOrange, radius = pinR * 0.62f, center = hikerPin)
                    }
                }
            }
        }
    }
}
