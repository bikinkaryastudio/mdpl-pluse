package com.example.mdplpluse.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mdplpluse.data.model.MountainSummary
import com.example.mdplpluse.data.model.TrailGeoData
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.components.safetyColor
import com.example.mdplpluse.ui.theme.FrostWhite
import com.example.mdplpluse.ui.theme.GlacierCyan
import com.example.mdplpluse.ui.theme.JetBrainsMono
import com.example.mdplpluse.ui.theme.MistGray
import com.example.mdplpluse.ui.theme.SafeEmerald
import com.example.mdplpluse.ui.theme.SummitAmber

@Composable
fun MapScreen(
    summaries: List<MountainSummary>,
    selectedSlug: String,
    geoData: TrailGeoData?,
    isLoading: Boolean,
    archipelagoMode: Boolean,
    onSelectMountain: (String) -> Unit,
    onToggleArchipelago: (Boolean) -> Unit,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSummary = remember(summaries, selectedSlug) {
        summaries.firstOrNull { it.meta.slug == selectedSlug } ?: summaries.firstOrNull()
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(selectedSlug, archipelagoMode) {
        scale = 1f
        offset = Offset.Zero
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed interactive topographic canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF060B13))
                .pointerInput(selectedSlug, archipelagoMode) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.8f, 6.0f)
                        offset += pan
                    }
                }
        ) {
            if (archipelagoMode) {
                ArchipelagoMapCanvas(
                    summaries = summaries,
                    selectedSlug = selectedSlug,
                    scale = scale,
                    offset = offset,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (geoData != null) {
                GeoJsonTrailCanvas(
                    geoData = geoData,
                    scale = scale,
                    offset = offset,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (isLoading && !archipelagoMode) {
                CircularProgressIndicator(
                    color = GlacierCyan,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        // Top Floating Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlass(
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (archipelagoMode) Icons.Rounded.Public else Icons.Rounded.Route,
                            contentDescription = null,
                            tint = GlacierCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (archipelagoMode) "Peta Nusantara" else "Jalur ${activeSummary?.meta?.name ?: ""}",
                                style = MaterialTheme.typography.titleMedium,
                                color = FrostWhite
                            )
                            Text(
                                text = if (archipelagoMode) {
                                    "30 gunung terpantau"
                                } else {
                                    "${geoData?.lines?.size ?: 0} segmen • ${geoData?.waypoints?.size ?: 0} titik"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MistGray
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlass(cornerRadius = 50.dp) {
                        IconButton(
                            onClick = { onToggleArchipelago(!archipelagoMode) },
                            modifier = Modifier.testTag("map_toggle_mode")
                        ) {
                            Icon(
                                imageVector = if (archipelagoMode) Icons.Rounded.Layers else Icons.Rounded.Public,
                                contentDescription = "Ganti mode peta",
                                tint = if (archipelagoMode) SummitAmber else GlacierCyan
                            )
                        }
                    }
                    LiquidGlass(cornerRadius = 50.dp) {
                        IconButton(
                            onClick = {
                                scale = 1f
                                offset = Offset.Zero
                            },
                            modifier = Modifier.testTag("map_reset_zoom")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CenterFocusStrong,
                                contentDescription = "Reset zoom",
                                tint = FrostWhite
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick mountain selector strip
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(summaries, key = { "map_chip_${it.meta.slug}" }) { item ->
                    val selected = item.meta.slug == selectedSlug && !archipelagoMode
                    LiquidGlass(
                        cornerRadius = 50.dp,
                        accentTint = if (selected) GlacierCyan else null,
                        modifier = Modifier
                            .clickable { onSelectMountain(item.meta.slug) }
                            .testTag("map_chip_${item.meta.slug}"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = item.meta.name,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = if (selected) FrostWhite else MistGray
                        )
                    }
                }
            }
        }

        // Bottom Floating Legend + Detail Jump Card
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!archipelagoMode) {
                LiquidGlass(
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendItem(color = SummitAmber, label = "Puncak")
                        LegendItem(color = SafeEmerald, label = "Pos / Camp")
                        LegendItem(color = GlacierCyan, label = "Jalur / Air")
                        LegendItem(color = FrostWhite, label = "Shelter")
                    }
                }
            }

            activeSummary?.let { s ->
                LiquidGlass(
                    cornerRadius = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDetail(s.meta.slug) }
                        .testTag("map_open_detail"),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = GlacierCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${s.meta.name} • ${s.meta.mdpl} mdpl",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FrostWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = String.format(
                                    "%.4f, %.4f  •  %s  •  Pinch untuk zoom",
                                    s.meta.lat, s.meta.lon, s.meta.province
                                ),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp
                                ),
                                color = MistGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(GlacierCyan.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = "Lihat detail cuaca",
                                tint = GlacierCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MistGray
        )
    }
}

@Composable
private fun GeoJsonTrailCanvas(
    geoData: TrailGeoData,
    scale: Float,
    offset: Offset,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Background topo grid
        val gridStep = 44.dp.toPx()
        var gx = 0f
        while (gx < w) {
            drawLine(Color.White.copy(alpha = 0.035f), Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
            gx += gridStep
        }
        var gy = 0f
        while (gy < h) {
            drawLine(Color.White.copy(alpha = 0.035f), Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
            gy += gridStep
        }

        // Subtle topographic rings around center
        val center = Offset(w / 2f, h / 2f)
        for (i in 1..4) {
            drawCircle(
                color = GlacierCyan.copy(alpha = 0.045f),
                radius = i * 95.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        val lonSpan = (geoData.maxLon - geoData.minLon).coerceAtLeast(0.005)
        val latSpan = (geoData.maxLat - geoData.minLat).coerceAtLeast(0.005)
        val pad = 42.dp.toPx()
        val drawW = (w - pad * 2).coerceAtLeast(10f)
        val drawH = (h - pad * 2 - 140.dp.toPx()).coerceAtLeast(10f)
        val mapScale = minOf(drawW / lonSpan.toFloat(), drawH / latSpan.toFloat())
        val cx = (geoData.minLon + geoData.maxLon) / 2.0
        val cy = (geoData.minLat + geoData.maxLat) / 2.0
        val anchor = Offset(w / 2f, h / 2f - 10.dp.toPx())

        fun project(lon: Double, lat: Double): Offset {
            val px = anchor.x + ((lon - cx) * mapScale).toFloat()
            val py = anchor.y - ((lat - cy) * mapScale).toFloat()
            return Offset(px, py)
        }

        withTransform({
            translate(left = offset.x, top = offset.y)
            scale(scaleX = scale, scaleY = scale, pivot = anchor)
        }) {
            // Trail glow pass
            geoData.lines.forEach { line ->
                val p = Path()
                line.points.forEachIndexed { idx, pt ->
                    val o = project(pt.lon, pt.lat)
                    if (idx == 0) p.moveTo(o.x, o.y) else p.lineTo(o.x, o.y)
                }
                drawPath(
                    path = p,
                    color = GlacierCyan.copy(alpha = 0.20f),
                    style = Stroke(width = (5.dp.toPx() / scale).coerceAtLeast(1.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = p,
                    color = if (line.highwayType == "path" || line.highwayType == "footway") GlacierCyan else Color(0xFF3E6888),
                    style = Stroke(width = (1.8.dp.toPx() / scale).coerceAtLeast(0.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Waypoints
            geoData.waypoints.forEach { wp ->
                val o = project(wp.lon, wp.lat)
                val color = when (wp.kind) {
                    "peak" -> SummitAmber
                    "camp" -> SafeEmerald
                    "water" -> GlacierCyan
                    "shelter" -> FrostWhite
                    else -> MistGray
                }
                val radius = when (wp.kind) {
                    "peak" -> 6.dp.toPx()
                    "camp" -> 5.dp.toPx()
                    else -> 3.5.dp.toPx()
                } / scale.coerceAtLeast(0.8f)

                drawCircle(color = color.copy(alpha = 0.28f), radius = radius * 2.1f, center = o)
                drawCircle(color = color, radius = radius, center = o)
                drawCircle(color = Color(0xFF060B13), radius = radius * 0.4f, center = o)
            }
        }
    }
}

@Composable
private fun ArchipelagoMapCanvas(
    summaries: List<MountainSummary>,
    selectedSlug: String,
    scale: Float,
    offset: Offset,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val gridStep = 48.dp.toPx()
        var gx = 0f
        while (gx < w) {
            drawLine(Color.White.copy(alpha = 0.04f), Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
            gx += gridStep
        }
        var gy = 0f
        while (gy < h) {
            drawLine(Color.White.copy(alpha = 0.04f), Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
            gy += gridStep
        }

        val minLon = 99.5
        val maxLon = 118.0
        val minLat = -9.5
        val maxLat = -0.5
        val anchor = Offset(w / 2f, h / 2f)

        withTransform({
            translate(left = offset.x, top = offset.y)
            scale(scaleX = scale, scaleY = scale, pivot = anchor)
        }) {
            val padX = 28.dp.toPx()
            val padY = 140.dp.toPx()
            val usableW = (w - padX * 2).coerceAtLeast(10f)
            val usableH = (h - padY * 2).coerceAtLeast(10f)

            summaries.forEach { s ->
                val nx = ((s.meta.lon - minLon) / (maxLon - minLon)).toFloat().coerceIn(0f, 1f)
                val ny = ((maxLat - s.meta.lat) / (maxLat - minLat)).toFloat().coerceIn(0f, 1f)
                val pt = Offset(padX + nx * usableW, padY + ny * usableH)
                val c = safetyColor(s.safetyLevel)
                val r = (if (s.meta.slug == selectedSlug) 9.dp.toPx() else 6.dp.toPx()) / scale.coerceAtLeast(0.8f)

                drawCircle(color = c.copy(alpha = 0.25f), radius = r * 2.2f, center = pt)
                drawCircle(color = c, radius = r, center = pt)
                if (s.meta.slug == selectedSlug) {
                    drawCircle(
                        color = FrostWhite,
                        radius = r * 1.45f,
                        center = pt,
                        style = Stroke(width = 1.5.dp.toPx() / scale)
                    )
                }
            }
        }
    }
}
