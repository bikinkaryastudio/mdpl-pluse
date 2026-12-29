package com.example.mdplpluse.data

import android.content.Context
import android.util.JsonReader
import com.example.mdplpluse.data.catalog.MountainCatalog
import com.example.mdplpluse.data.model.AirQualityPoint
import com.example.mdplpluse.data.model.BmkgEntry
import com.example.mdplpluse.data.model.EarlyWarning
import com.example.mdplpluse.data.model.HourlyPoint
import com.example.mdplpluse.data.model.MountainDetail
import com.example.mdplpluse.data.model.MountainMeta
import com.example.mdplpluse.data.model.MountainSummary
import com.example.mdplpluse.data.model.NusantaraPeak
import com.example.mdplpluse.data.model.PosForecast
import com.example.mdplpluse.data.model.TrailGeoData
import com.example.mdplpluse.data.model.TrailLine
import com.example.mdplpluse.data.model.TrailPointCoord
import com.example.mdplpluse.data.model.TrailWaypoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class MountainRepository(private val context: Context) {

    private var cachedSummaries: List<MountainSummary>? = null
    private var cachedWarnings: List<EarlyWarning>? = null
    private var cachedPeaks: List<NusantaraPeak>? = null
    private var cachedResolvedMetas: Map<String, MountainMeta>? = null
    private val detailCache = ConcurrentHashMap<String, MountainDetail>()
    private val trailCache = ConcurrentHashMap<String, TrailGeoData>()

    private fun readAssetTextOrNull(path: String): String? {
        return try {
            context.assets.open(path).bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
        } catch (_: Exception) {
            null
        }
    }

    private fun assetExists(path: String): Boolean {
        val dir = path.substringBeforeLast('/')
        val name = path.substringAfterLast('/')
        return try {
            context.assets.list(dir)?.contains(name) == true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Resolves the 30 featured mountains' real coordinates, elevation (MDPL), and volcano flag
     * directly from app/src/main/assets/hasil/semua_gunung_indo.json, keeping only UI province/region
     * grouping metadata from MountainCatalog.
     */
    private suspend fun getResolvedMetas(): Map<String, MountainMeta> {
        cachedResolvedMetas?.let { return it }
        val peaks = loadNusantaraPeaks()
        val resolved = LinkedHashMap<String, MountainMeta>(MountainCatalog.all.size)

        for (base in MountainCatalog.all) {
            val targetName = base.name.lowercase(Locale.US)
            val candidates = peaks.filter { peak ->
                val pn = peak.name.lowercase(Locale.US)
                pn == "gunung $targetName" ||
                    pn == "bukit $targetName" ||
                    pn == targetName ||
                    pn.contains(targetName)
            }
            val matched = candidates
                .filter { haversineKm(it.lat, it.lon, base.lat, base.lon) < 40.0 }
                .minByOrNull { peak ->
                    val exactPenalty = if (peak.name.lowercase(Locale.US) == "gunung $targetName") 0 else 1
                    exactPenalty * 10000 - peak.mdpl
                }

            resolved[base.slug] = if (matched != null) {
                base.copy(
                    lat = matched.lat,
                    lon = matched.lon,
                    mdpl = if (matched.mdpl > 0) matched.mdpl else base.mdpl,
                    isActiveVolcano = matched.isVolcano || base.isActiveVolcano
                )
            } else {
                base
            }
        }
        cachedResolvedMetas = resolved
        return resolved
    }

    suspend fun loadAllSummaries(): List<MountainSummary> = withContext(Dispatchers.IO) {
        cachedSummaries?.let { return@withContext it }

        val resolvedMetas = getResolvedMetas()
        val warningsCollector = mutableListOf<EarlyWarning>()
        val result = MountainCatalog.all.mapNotNull { base ->
            val meta = resolvedMetas[base.slug] ?: base
            if (!assetExists("hasil/${meta.slug}/openmeteo_per_pos.json") &&
                !assetExists("hasil/${meta.slug}/jalur.geojson")
            ) {
                return@mapNotNull null
            }
            val detail = parseDetailInternal(meta)
            detailCache[meta.slug] = detail
            warningsCollector.addAll(detail.warnings)
            detail.summary
        }
        cachedWarnings = warningsCollector.sortedBy { it.mountainName }
        cachedSummaries = result
        result
    }

    suspend fun loadAllWarnings(): List<EarlyWarning> = withContext(Dispatchers.IO) {
        cachedWarnings?.let { return@withContext it }
        loadAllSummaries()
        cachedWarnings ?: emptyList()
    }

    suspend fun loadMountainDetail(slug: String): MountainDetail? = withContext(Dispatchers.IO) {
        detailCache[slug]?.let { return@withContext it }
        val meta = getResolvedMetas()[slug] ?: MountainCatalog.findBySlug(slug) ?: return@withContext null
        val detail = parseDetailInternal(meta)
        detailCache[slug] = detail
        detail
    }

    private fun parseDetailInternal(meta: MountainMeta): MountainDetail {
        val basePath = "hasil/${meta.slug}"

        // 1. Open-Meteo per pos (real JSON)
        val omRaw = readAssetTextOrNull("$basePath/openmeteo_per_pos.json")
        var updatedAt = ""
        val positions = mutableListOf<PosForecast>()
        if (omRaw != null) {
            val root = JSONObject(omRaw)
            updatedAt = root.optString("diambil", "")
            val dataObj = root.optJSONObject("data")
            if (dataObj != null) {
                val keys = dataObj.keys()
                while (keys.hasNext()) {
                    val posName = keys.next()
                    val posObj = dataObj.optJSONObject(posName) ?: continue
                    val elev = posObj.optDouble("elevation", Double.NaN).takeIf { !it.isNaN() }?.toInt() ?: 0
                    val lat = posObj.optDouble("latitude", Double.NaN)
                    val lon = posObj.optDouble("longitude", Double.NaN)
                    if (lat.isNaN() || lon.isNaN()) continue
                    val tz = posObj.optString("timezone_abbreviation", "GMT+7")
                    val hourlyObj = posObj.optJSONObject("hourly")
                    val hourlyList = if (hourlyObj != null) parseHourlyList(hourlyObj) else emptyList()
                    positions += PosForecast(
                        name = posName,
                        elevationM = elev,
                        lat = lat,
                        lon = lon,
                        timezoneAbbr = tz,
                        hourly = hourlyList
                    )
                }
            }
        }

        // 2. BMKG (optional — 25 of 30 mountains)
        val hasBmkg = assetExists("$basePath/bmkg.json")
        val bmkgRaw = if (hasBmkg) readAssetTextOrNull("$basePath/bmkg.json") else null
        val bmkgEntries = if (bmkgRaw != null) {
            val bmkgRoot = JSONObject(bmkgRaw)
            if (updatedAt.isBlank()) {
                updatedAt = bmkgRoot.optString("diambil", "")
            }
            parseBmkgEntries(bmkgRoot)
        } else {
            emptyList()
        }

        // 3. Air Quality
        val aqRaw = readAssetTextOrNull("$basePath/air_quality.json")
        val aqPoints = if (aqRaw != null) parseAirQuality(JSONObject(aqRaw)) else emptyList()

        // 4. Early Warnings
        val warnRaw = readAssetTextOrNull("$basePath/peringatan_dini.json")
        val warnings = if (warnRaw != null) parseWarnings(JSONObject(warnRaw), meta) else emptyList()

        // Build current summary from summit pos (highest elevation) — NO invented fake fallbacks!
        val summitPos = positions.maxByOrNull { it.elevationM } ?: positions.lastOrNull()
        val refIndex = summitPos?.let { p ->
            p.hourly.indexOfFirst { it.isoTime.endsWith("T10:00") }.takeIf { it >= 0 }
                ?: p.hourly.indices.firstOrNull()
        } ?: 0
        val currentHour = summitPos?.hourly?.getOrNull(refIndex)
        val currentBmkg = bmkgEntries.firstOrNull()
        val currentAq = aqPoints.getOrNull(refIndex) ?: aqPoints.firstOrNull()

        val tempC = currentHour?.tempC ?: currentBmkg?.tempC?.toDouble()
        val apparentC = currentHour?.apparentTempC ?: tempC
        val windKmh = currentHour?.windKmh ?: currentBmkg?.windSpeedKmh
        val gustKmh = currentHour?.gustKmh
        val rainProb = currentHour?.rainProbPct
        val humidity = currentHour?.humidityPct ?: currentBmkg?.humidityPct
        val wmoCode = currentHour?.weatherCode ?: currentBmkg?.weatherCode
        val visibility = currentHour?.visibilityM
        val cloudCover = currentHour?.cloudCoverPct ?: currentBmkg?.cloudCoverPct

        val safety = WeatherFormatter.computeSafety(
            weatherCode = wmoCode,
            windKmh = windKmh,
            gustKmh = gustKmh,
            rainProbPct = rainProb,
            visibilityM = visibility,
            activeWarnings = warnings.size
        )

        val summary = MountainSummary(
            meta = meta,
            currentTempC = tempC,
            apparentTempC = apparentC,
            windKmh = windKmh,
            gustKmh = gustKmh,
            rainProbPct = rainProb,
            humidityPct = humidity,
            weatherCode = wmoCode,
            visibilityM = visibility,
            cloudCoverPct = cloudCover,
            usAqi = currentAq?.usAqi,
            pm25 = currentAq?.pm25,
            activeWarningsCount = warnings.size,
            primaryWarningTitle = warnings.firstOrNull()?.title,
            hasBmkg = hasBmkg && bmkgEntries.isNotEmpty(),
            posCount = positions.size,
            updatedAt = updatedAt,
            safetyLevel = safety
        )

        return MountainDetail(
            summary = summary,
            positions = positions,
            bmkgEntries = bmkgEntries,
            airQuality = aqPoints,
            warnings = warnings,
            updatedAt = updatedAt
        )
    }

    private fun parseHourlyList(obj: JSONObject): List<HourlyPoint> {
        val times = obj.optJSONArray("time") ?: return emptyList()
        val temp = obj.optJSONArray("temperature_2m")
        val appTemp = obj.optJSONArray("apparent_temperature")
        val hum = obj.optJSONArray("relative_humidity_2m")
        val dew = obj.optJSONArray("dew_point_2m")
        val precip = obj.optJSONArray("precipitation")
        val rainP = obj.optJSONArray("precipitation_probability")
        val wmo = obj.optJSONArray("weather_code")
        val cloud = obj.optJSONArray("cloud_cover")
        val cloudL = obj.optJSONArray("cloud_cover_low")
        val cloudM = obj.optJSONArray("cloud_cover_mid")
        val cloudH = obj.optJSONArray("cloud_cover_high")
        val vis = obj.optJSONArray("visibility")
        val ws = obj.optJSONArray("wind_speed_10m")
        val gust = obj.optJSONArray("wind_gusts_10m")
        val wdir = obj.optJSONArray("wind_direction_10m")
        val w800 = obj.optJSONArray("wind_speed_800hPa")
        val w700 = obj.optJSONArray("wind_speed_700hPa")
        val t700 = obj.optJSONArray("temperature_700hPa")

        val limit = minOf(times.length(), 72)
        val out = ArrayList<HourlyPoint>(limit)
        for (i in 0 until limit) {
            out += HourlyPoint(
                isoTime = times.optString(i, ""),
                tempC = temp.safeNullableDouble(i),
                apparentTempC = appTemp.safeNullableDouble(i),
                humidityPct = hum.safeNullableInt(i),
                dewPointC = dew.safeNullableDouble(i),
                precipitationMm = precip.safeNullableDouble(i),
                rainProbPct = rainP.safeNullableInt(i),
                weatherCode = wmo.safeNullableInt(i),
                cloudCoverPct = cloud.safeNullableInt(i),
                cloudLowPct = cloudL.safeNullableInt(i),
                cloudMidPct = cloudM.safeNullableInt(i),
                cloudHighPct = cloudH.safeNullableInt(i),
                visibilityM = vis.safeNullableDouble(i),
                windKmh = ws.safeNullableDouble(i),
                gustKmh = gust.safeNullableDouble(i),
                windDirDeg = wdir.safeNullableInt(i),
                wind800Kmh = w800.safeNullableDouble(i),
                wind700Kmh = w700.safeNullableDouble(i),
                temp700C = t700.safeNullableDouble(i)
            )
        }
        return out
    }

    private fun parseBmkgEntries(root: JSONObject): List<BmkgEntry> {
        val arr = root.optJSONArray("data") ?: return emptyList()
        val out = ArrayList<BmkgEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out += BmkgEntry(
                localDateTime = o.optString("local_datetime", ""),
                tempC = if (o.isNull("t")) null else o.optInt("t"),
                cloudCoverPct = if (o.isNull("tcc")) null else o.optInt("tcc"),
                weatherCode = if (o.isNull("weather")) null else o.optInt("weather"),
                weatherDesc = o.optString("weather_desc", "Data tidak tersedia"),
                windDir = o.optString("wd", "—"),
                windSpeedKmh = if (o.isNull("ws")) null else o.optDouble("ws").takeIf { !it.isNaN() },
                humidityPct = if (o.isNull("hu")) null else o.optInt("hu")
            )
        }
        return out
    }

    private fun parseAirQuality(root: JSONObject): List<AirQualityPoint> {
        val hourly = root.optJSONObject("data")?.optJSONObject("hourly") ?: return emptyList()
        val times = hourly.optJSONArray("time") ?: return emptyList()
        val pm10 = hourly.optJSONArray("pm10")
        val pm25 = hourly.optJSONArray("pm2_5")
        val usAqi = hourly.optJSONArray("us_aqi")
        val euAqi = hourly.optJSONArray("european_aqi")

        val limit = minOf(times.length(), 48)
        val out = ArrayList<AirQualityPoint>(limit)
        for (i in 0 until limit) {
            out += AirQualityPoint(
                isoTime = times.optString(i, ""),
                pm10 = pm10.safeNullableDouble(i),
                pm25 = pm25.safeNullableDouble(i),
                usAqi = usAqi.safeNullableInt(i),
                euAqi = euAqi.safeNullableInt(i)
            )
        }
        return out
    }

    private fun parseWarnings(root: JSONObject, meta: MountainMeta): List<EarlyWarning> {
        val arr = root.optJSONArray("data") ?: return emptyList()
        val out = ArrayList<EarlyWarning>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out += EarlyWarning(
                title = o.optString("title", "Peringatan Cuaca"),
                description = o.optString("description", "").trim(),
                pubDate = o.optString("pubDate", ""),
                author = o.optString("author", "BMKG"),
                category = o.optString("category", "Met"),
                link = o.optString("link", ""),
                mountainSlug = meta.slug,
                mountainName = meta.name
            )
        }
        return out
    }

    suspend fun loadTrailGeoData(slug: String): TrailGeoData? = withContext(Dispatchers.IO) {
        trailCache[slug]?.let { return@withContext it }
        val raw = readAssetTextOrNull("hasil/$slug/jalur.geojson") ?: return@withContext null
        val root = JSONObject(raw)
        val features = root.optJSONArray("features") ?: return@withContext null

        val lines = mutableListOf<TrailLine>()
        val waypoints = mutableListOf<TrailWaypoint>()
        var minLat = Double.MAX_VALUE
        var maxLat = -Double.MAX_VALUE
        var minLon = Double.MAX_VALUE
        var maxLon = -Double.MAX_VALUE

        for (i in 0 until features.length()) {
            val f = features.optJSONObject(i) ?: continue
            val props = f.optJSONObject("properties") ?: JSONObject()
            val geom = f.optJSONObject("geometry") ?: continue
            val type = geom.optString("type", "")
            val coords = geom.optJSONArray("coordinates") ?: continue

            when (type) {
                "Point" -> {
                    if (coords.length() >= 2) {
                        val lon = coords.optDouble(0, Double.NaN)
                        val lat = coords.optDouble(1, Double.NaN)
                        if (!lon.isNaN() && !lat.isNaN()) {
                            minLat = minOf(minLat, lat)
                            maxLat = maxOf(maxLat, lat)
                            minLon = minOf(minLon, lon)
                            maxLon = maxOf(maxLon, lon)
                            val name = props.optString("name", "").ifBlank {
                                props.optString("tourism", "").ifBlank {
                                    props.optString("natural", "Titik")
                                }
                            }
                            val kind = when {
                                props.optString("natural") == "peak" -> "peak"
                                props.optString("tourism") == "camp_site" -> "camp"
                                props.optString("natural") == "spring" || props.optString("amenity") == "drinking_water" -> "water"
                                props.optString("tourism") == "alpine_hut" || props.optString("amenity") == "shelter" -> "shelter"
                                else -> "point"
                            }
                            val ele = props.optString("ele", "").takeIf { it.isNotBlank() }
                            waypoints += TrailWaypoint(
                                name = name,
                                kind = kind,
                                elevation = ele,
                                lon = lon,
                                lat = lat
                            )
                        }
                    }
                }
                "LineString" -> {
                    val pts = ArrayList<TrailPointCoord>(coords.length())
                    var totalKm = 0.0
                    var prevLat = Double.NaN
                    var prevLon = Double.NaN
                    for (j in 0 until coords.length()) {
                        val pair = coords.optJSONArray(j)
                        if (pair != null && pair.length() >= 2) {
                            val lon = pair.optDouble(0, Double.NaN)
                            val lat = pair.optDouble(1, Double.NaN)
                            if (!lon.isNaN() && !lat.isNaN()) {
                                pts += TrailPointCoord(lon, lat)
                                minLat = minOf(minLat, lat)
                                maxLat = maxOf(maxLat, lat)
                                minLon = minOf(minLon, lon)
                                maxLon = maxOf(maxLon, lon)
                                if (!prevLat.isNaN()) {
                                    totalKm += haversineKm(prevLat, prevLon, lat, lon)
                                }
                                prevLat = lat
                                prevLon = lon
                            }
                        }
                    }
                    if (pts.size >= 2) {
                        lines += TrailLine(
                            name = props.optString("name", "Jalur Pendakian"),
                            highwayType = props.optString("highway", "path"),
                            points = pts,
                            lengthKm = totalKm
                        )
                    }
                }
            }
        }

        if (minLat == Double.MAX_VALUE) return@withContext null

        val data = TrailGeoData(
            mountainSlug = slug,
            lines = lines,
            waypoints = waypoints,
            minLat = minLat,
            maxLat = maxLat,
            minLon = minLon,
            maxLon = maxLon,
            rawGeoJson = raw
        )
        trailCache[slug] = data
        data
    }

    suspend fun loadNusantaraPeaks(): List<NusantaraPeak> = withContext(Dispatchers.IO) {
        cachedPeaks?.let { return@withContext it }
        val out = ArrayList<NusantaraPeak>(24000)
        try {
            context.assets.open("hasil/semua_gunung_indo.json").use { stream ->
                JsonReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { reader ->
                    reader.beginArray()
                    while (reader.hasNext()) {
                        var id = ""
                        var name = ""
                        var lat = 0.0
                        var lon = 0.0
                        var mdpl = 0
                        var volcano = false
                        reader.beginObject()
                        while (reader.hasNext()) {
                            when (reader.nextName()) {
                                "id" -> id = reader.nextString()
                                "nama" -> name = reader.nextString()
                                "lat" -> lat = reader.nextDouble()
                                "lon" -> lon = reader.nextDouble()
                                "mdpl" -> mdpl = try {
                                    reader.nextInt()
                                } catch (_: Exception) {
                                    reader.skipValue(); 0
                                }
                                "gunung_api" -> volcano = try {
                                    reader.nextBoolean()
                                } catch (_: Exception) {
                                    reader.skipValue(); false
                                }
                                else -> reader.skipValue()
                            }
                        }
                        reader.endObject()
                        if (name.isNotBlank()) {
                            out += NusantaraPeak(id, name, lat, lon, mdpl, volcano)
                        }
                    }
                    reader.endArray()
                }
            }
        } catch (_: Exception) {
            // Leave empty if asset unavailable
        }
        cachedPeaks = out
        out
    }

    private fun JSONArray?.safeNullableDouble(idx: Int): Double? {
        if (this == null || idx >= length() || isNull(idx)) return null
        val v = optDouble(idx, Double.NaN)
        return if (v.isNaN()) null else v
    }

    private fun JSONArray?.safeNullableInt(idx: Int): Int? {
        if (this == null || idx >= length() || isNull(idx)) return null
        return optInt(idx)
    }

    companion object {
        fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val r = 6371.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2.0)
            val c = 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
            return r * c
        }
    }
}
