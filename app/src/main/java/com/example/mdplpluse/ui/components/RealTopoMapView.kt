package com.example.mdplpluse.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.mdplpluse.data.model.PosForecast
import com.example.mdplpluse.data.model.TrailGeoData
import com.example.mdplpluse.tracking.LiveLocationSnapshot
import com.example.mdplpluse.ui.theme.PureBlack
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary
import org.json.JSONArray
import org.json.JSONObject

enum class MapTileLayer(val id: String, val label: String) {
    SATELLITE("satellite", "Satelit"),
    TOPO("topo", "Topografi")
}

/**
 * Real interactive 3D-tilted satellite & topographic map powered by WebView + MapLibre GL JS.
 * Renders real free raster tiles (Esri World Imagery / OpenTopoMap) and the authentic
 * GeoJSON trail geometry from app/src/main/assets/hasil/{slug}/jalur.geojson plus real
 * checkpoint pins extracted from openmeteo_per_pos.json.
 * Never fabricates fake contours or hardcoded coordinates.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RealTopoMapView(
    centerLat: Double,
    centerLon: Double,
    geoData: TrailGeoData?,
    positions: List<PosForecast>,
    selectedPosIdx: Int = -1,
    tileLayer: MapTileLayer = MapTileLayer.SATELLITE,
    liveLocation: LiveLocationSnapshot? = null,
    pitchDegrees: Double = 48.0,
    interactive: Boolean = true,
    modifier: Modifier = Modifier
) {
    var mapReady by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val baseHtml = remember { buildMapLibreHtml() }

    val pushSceneToMap: (WebView) -> Unit = { wv ->
        val payload = buildScenePayload(
            centerLat = centerLat,
            centerLon = centerLon,
            geoData = geoData,
            positions = positions,
            selectedPosIdx = selectedPosIdx,
            tileLayer = tileLayer,
            liveLocation = liveLocation,
            pitchDegrees = pitchDegrees
        )
        wv.evaluateJavascript("if (window.updateMdplScene) { window.updateMdplScene($payload); }", null)
    }

    LaunchedEffect(
        mapReady,
        centerLat,
        centerLon,
        geoData?.mountainSlug,
        geoData?.rawGeoJson?.length,
        positions,
        selectedPosIdx,
        tileLayer,
        liveLocation?.latitude,
        liveLocation?.longitude
    ) {
        if (mapReady) {
            webViewRef?.let(pushSceneToMap)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    setBackgroundColor(AndroidColor.BLACK)
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        allowFileAccess = false
                        allowContentAccess = false
                        setSupportZoom(interactive)
                    }
                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun onMapReady() {
                                post {
                                    mapReady = true
                                    loadError = false
                                    pushSceneToMap(this@apply)
                                }
                            }

                            @JavascriptInterface
                            fun onMapError() {
                                post {
                                    loadError = true
                                }
                            }
                        },
                        "MdplBridge"
                    )
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            // Keep map contained; block external navigation inside WebView
                            return true
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            if (request?.isForMainFrame == true ||
                                request?.url?.host?.contains("unpkg.com") == true
                            ) {
                                loadError = true
                            }
                        }
                    }
                    loadDataWithBaseURL(
                        "https://mdplpluse.local/",
                        baseHtml,
                        "text/html",
                        "UTF-8",
                        null
                    )
                    webViewRef = this
                }
            },
            update = { wv ->
                webViewRef = wv
                wv.isEnabled = interactive
            }
        )

        if (!mapReady && !loadError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PureBlack.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Memuat peta satelit & jalur...",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        if (loadError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PureBlack.copy(alpha = 0.90f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                LiquidGlass(
                    cornerRadius = 24.dp,
                    tint = GlassTint.DARK,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Peta satelit membutuhkan koneksi internet",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (geoData != null) {
                                "Data jalur lokal (${geoData.lines.size} segmen, ${geoData.waypoints.size} titik) tersimpan offline."
                            } else {
                                "Periksa koneksi internet untuk memuat citra satelit / topografi."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }
    }
}

private fun buildScenePayload(
    centerLat: Double,
    centerLon: Double,
    geoData: TrailGeoData?,
    positions: List<PosForecast>,
    selectedPosIdx: Int,
    tileLayer: MapTileLayer,
    liveLocation: LiveLocationSnapshot?,
    pitchDegrees: Double
): String {
    val root = JSONObject()
    root.put("centerLat", centerLat)
    root.put("centerLon", centerLon)
    root.put("layer", tileLayer.id)
    root.put("pitch", pitchDegrees)
    root.put("slug", geoData?.mountainSlug ?: "")

    if (geoData != null) {
        val bounds = JSONArray()
        bounds.put(geoData.minLon)
        bounds.put(geoData.minLat)
        bounds.put(geoData.maxLon)
        bounds.put(geoData.maxLat)
        root.put("bounds", bounds)

        if (!geoData.rawGeoJson.isNullOrBlank()) {
            root.put("geoJson", JSONObject(geoData.rawGeoJson))
        }
    }

    val posArr = JSONArray()
    positions.forEachIndexed { idx, pos ->
        val obj = JSONObject()
        obj.put("name", pos.name)
        obj.put("lat", pos.lat)
        obj.put("lon", pos.lon)
        obj.put("elevationM", pos.elevationM)
        obj.put("selected", idx == selectedPosIdx)
        posArr.put(obj)
    }
    root.put("positions", posArr)

    if (liveLocation != null) {
        val gps = JSONObject()
        gps.put("lat", liveLocation.latitude)
        gps.put("lon", liveLocation.longitude)
        gps.put("altitudeM", liveLocation.altitudeM)
        root.put("liveLocation", gps)
    } else {
        root.put("liveLocation", JSONObject.NULL)
    }

    return root.toString()
}

private fun buildMapLibreHtml(): String = """
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
<link href="https://unpkg.com/maplibre-gl@4.7.1/dist/maplibre-gl.css" rel="stylesheet" />
<style>
  html, body, #map { margin: 0; padding: 0; width: 100%; height: 100%; background: #000000; overflow: hidden; }
  .maplibregl-ctrl-attrib {
    background: rgba(0,0,0,0.48) !important;
    color: rgba(255,255,255,0.58) !important;
    font-size: 9px !important;
    border-radius: 8px !important;
    padding: 1px 6px !important;
    margin: 4px !important;
  }
  .maplibregl-ctrl-attrib a { color: rgba(255,255,255,0.72) !important; }
  .mdpl-pin {
    display: flex;
    flex-direction: column;
    align-items: center;
    pointer-events: none;
    transform: translateY(-4px);
  }
  .mdpl-pin-label {
    background: rgba(12, 14, 18, 0.72);
    border: 1px solid rgba(255, 255, 255, 0.28);
    color: #FFFFFF;
    font-family: -apple-system, Roboto, sans-serif;
    font-size: 10px;
    font-weight: 600;
    padding: 2px 7px;
    border-radius: 999px;
    white-space: nowrap;
    backdrop-filter: blur(8px);
    margin-bottom: 3px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.45);
  }
  .mdpl-pin-label.selected {
    background: rgba(255, 255, 255, 0.92);
    color: #000000;
    border-color: #FFFFFF;
  }
  .mdpl-pin-dot {
    width: 9px;
    height: 9px;
    border-radius: 50%;
    background: #FFFFFF;
    border: 2px solid rgba(0,0,0,0.65);
    box-shadow: 0 0 10px rgba(255,255,255,0.65);
  }
  .mdpl-pin-dot.selected {
    width: 11px;
    height: 11px;
    background: #F07C1A;
    border-color: #FFFFFF;
    box-shadow: 0 0 12px rgba(240,124,26,0.9);
  }
  .mdpl-gps-dot {
    width: 16px;
    height: 16px;
    border-radius: 50%;
    background: #F07C1A;
    border: 2.5px solid #FFFFFF;
    box-shadow: 0 0 0 6px rgba(240, 124, 26, 0.28), 0 0 16px rgba(240, 124, 26, 0.75);
  }
</style>
</head>
<body>
<div id="map"></div>
<script src="https://unpkg.com/maplibre-gl@4.7.1/dist/maplibre-gl.js" onerror="window.MdplBridge && window.MdplBridge.onMapError()"></script>
<script>
(function() {
  if (typeof maplibregl === 'undefined') {
    if (window.MdplBridge) window.MdplBridge.onMapError();
    return;
  }

  var satelliteTiles = ['https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}'];
  var topoTiles = ['https://tile.opentopomap.org/{z}/{x}/{y}.png'];

  var map = new maplibregl.Map({
    container: 'map',
    style: {
      version: 8,
      sources: {
        satellite: {
          type: 'raster',
          tiles: satelliteTiles,
          tileSize: 256,
          maxzoom: 17,
          attribution: '© Esri World Imagery'
        },
        topo: {
          type: 'raster',
          tiles: topoTiles,
          tileSize: 256,
          maxzoom: 17,
          attribution: '© OpenTopoMap'
        }
      },
      layers: [
        {
          id: 'bg',
          type: 'background',
          paint: { 'background-color': '#050608' }
        },
        {
          id: 'layer-satellite',
          type: 'raster',
          source: 'satellite',
          layout: { visibility: 'visible' },
          paint: {
            'raster-brightness-max': 0.88,
            'raster-saturation': -0.10,
            'raster-contrast': 0.10
          }
        },
        {
          id: 'layer-topo',
          type: 'raster',
          source: 'topo',
          layout: { visibility: 'none' },
          paint: {
            'raster-brightness-max': 0.82,
            'raster-contrast': 0.14
          }
        }
      ]
    },
    center: [110.44, -7.455],
    zoom: 12.2,
    pitch: 48,
    bearing: -16,
    attributionControl: true
  });

  var lastSlug = null;
  var posMarkers = [];
  var liveMarker = null;

  function ensureTrailLayers() {
    if (!map.getSource('mdpl-trail')) {
      map.addSource('mdpl-trail', {
        type: 'geojson',
        data: { type: 'FeatureCollection', features: [] }
      });
      map.addLayer({
        id: 'trail-glow',
        type: 'line',
        source: 'mdpl-trail',
        filter: ['in', ['geometry-type'], ['literal', ['LineString', 'MultiLineString']]],
        layout: { 'line-join': 'round', 'line-cap': 'round' },
        paint: {
          'line-color': 'rgba(255, 255, 255, 0.32)',
          'line-width': 7,
          'line-blur': 3
        }
      });
      map.addLayer({
        id: 'trail-line',
        type: 'line',
        source: 'mdpl-trail',
        filter: ['in', ['geometry-type'], ['literal', ['LineString', 'MultiLineString']]],
        layout: { 'line-join': 'round', 'line-cap': 'round' },
        paint: {
          'line-color': '#FFFFFF',
          'line-width': 2.6,
          'line-opacity': 0.96
        }
      });
      map.addLayer({
        id: 'trail-points',
        type: 'circle',
        source: 'mdpl-trail',
        filter: ['==', ['geometry-type'], 'Point'],
        paint: {
          'circle-radius': [
            'case',
            ['==', ['get', 'natural'], 'peak'], 5.5,
            ['==', ['get', 'tourism'], 'camp_site'], 4.2,
            3.2
          ],
          'circle-color': [
            'case',
            ['==', ['get', 'natural'], 'peak'], '#FFFFFF',
            ['==', ['get', 'tourism'], 'camp_site'], '#F07C1A',
            '#D4D4D8'
          ],
          'circle-stroke-width': 1.5,
          'circle-stroke-color': 'rgba(0,0,0,0.72)'
        }
      });
    }
  }

  map.on('load', function() {
    ensureTrailLayers();
    if (window.MdplBridge) window.MdplBridge.onMapReady();
  });

  window.updateMdplScene = function(payload) {
    if (!map || !map.isStyleLoaded()) {
      setTimeout(function() { window.updateMdplScene(payload); }, 180);
      return;
    }
    ensureTrailLayers();

    var isSat = payload.layer !== 'topo';
    if (map.getLayer('layer-satellite')) {
      map.setLayoutProperty('layer-satellite', 'visibility', isSat ? 'visible' : 'none');
    }
    if (map.getLayer('layer-topo')) {
      map.setLayoutProperty('layer-topo', 'visibility', isSat ? 'none' : 'visible');
    }

    var trailSource = map.getSource('mdpl-trail');
    if (trailSource) {
      if (payload.geoJson) {
        trailSource.setData(payload.geoJson);
      } else {
        trailSource.setData({ type: 'FeatureCollection', features: [] });
      }
    }

    var newSlug = payload.slug || (payload.centerLat + ',' + payload.centerLon);
    if (newSlug !== lastSlug) {
      lastSlug = newSlug;
      if (payload.bounds && payload.bounds.length === 4) {
        var minLon = payload.bounds[0], minLat = payload.bounds[1], maxLon = payload.bounds[2], maxLat = payload.bounds[3];
        if (Math.abs(maxLon - minLon) > 0.0005 && Math.abs(maxLat - minLat) > 0.0005) {
          map.fitBounds([[minLon, minLat], [maxLon, maxLat]], {
            padding: { top: 96, bottom: 180, left: 44, right: 44 },
            pitch: payload.pitch || 48,
            bearing: -16,
            duration: 650,
            maxZoom: 14.2
          });
        } else {
          map.flyTo({
            center: [payload.centerLon, payload.centerLat],
            zoom: 12.6,
            pitch: payload.pitch || 48,
            bearing: -16,
            duration: 650
          });
        }
      } else {
        map.flyTo({
          center: [payload.centerLon, payload.centerLat],
          zoom: 12.4,
          pitch: payload.pitch || 48,
          bearing: -16,
          duration: 650
        });
      }
    }

    // Clear old pos markers and draw real openmeteo_per_pos checkpoints
    for (var i = 0; i < posMarkers.length; i++) {
      posMarkers[i].remove();
    }
    posMarkers = [];
    var positions = payload.positions || [];
    for (var j = 0; j < positions.length; j++) {
      var p = positions[j];
      var el = document.createElement('div');
      el.className = 'mdpl-pin';
      var lbl = document.createElement('div');
      lbl.className = 'mdpl-pin-label' + (p.selected ? ' selected' : '');
      lbl.textContent = p.name + ' · ' + p.elevationM + 'm';
      var dot = document.createElement('div');
      dot.className = 'mdpl-pin-dot' + (p.selected ? ' selected' : '');
      el.appendChild(lbl);
      el.appendChild(dot);
      var m = new maplibregl.Marker({ element: el, anchor: 'bottom' })
        .setLngLat([p.lon, p.lat])
        .addTo(map);
      posMarkers.push(m);
    }

    // Real live GPS marker (only shown when real GPS fix exists)
    if (payload.liveLocation && payload.liveLocation.lat && payload.liveLocation.lon) {
      if (!liveMarker) {
        var gpsEl = document.createElement('div');
        gpsEl.className = 'mdpl-gps-dot';
        liveMarker = new maplibregl.Marker({ element: gpsEl, anchor: 'center' })
          .setLngLat([payload.liveLocation.lon, payload.liveLocation.lat])
          .addTo(map);
      } else {
        liveMarker.setLngLat([payload.liveLocation.lon, payload.liveLocation.lat]);
      }
    } else if (liveMarker) {
      liveMarker.remove();
      liveMarker = null;
    }
  };
})();
</script>
</body>
</html>
""".trimIndent()
