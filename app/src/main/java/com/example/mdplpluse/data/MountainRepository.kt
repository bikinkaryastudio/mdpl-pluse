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
import java.util.concurrent.ConcurrentHashMap

class MountainRepository(private val context: Context) {

    private var cachedSummaries: List<MountainSummary>? = null
    private var cachedWarnings: List<EarlyWarning>? = null
    private var cachedPeaks: List<NusantaraPeak>? = null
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

    suspend fun loadAllSummaries(): List<MountainSummary> = withContext(Dispatchers.IO) {
        cachedSummaries?.let { return@withContext it }

        val warningsCollector = mutableListOf<EarlyWarning>()
        val result = MountainCatalog.all.map { meta ->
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
        val meta = MountainCatalog.findBySlug(slug) ?: return@withContext null
        val detail = parseDetailInternal(meta)
        detailCache[slug] = detail
        detail
    }

    private fun parseDetailInternal(meta: MountainMeta): MountainDetail {
        val basePath = "hasil/${meta.slug}"

        // 1. Open-Meteo per pos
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
                    val elev = posObj.optDouble("elevation", meta.mdpl.toDouble()).toInt()
                    val lat = posObj.optDouble("latitude", meta.lat)
                    val lon = posObj.optDouble("longitude", meta.lon)
                    val tz = posObj.optString("timezone_abbreviation", "WIB")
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
        val bmkgEntries = if (hasBmkg) {
            val bmkgRaw = readAssetTextOrNull("$basePath/bmkg.json")
            if (bmkgRaw != null) parseBmkgEntries(JSONObject(bmkgRaw)) else emptyList()
        } else emptyList()

        // 3. Air Quality
        val aqRaw = readAssetTextOrNull("$basePath/air_quality.json")
        val aqPoints = if (aqRaw != null) parseAirQuality(JSONObject(aqRaw)) else emptyList()

        // 4. Early Warnings
        val warnRaw = readAssetTextOrNull("$basePath/peringatan_dini.json")
        val warnings = if (warnRaw != null) parseWarnings(JSONObject(warnRaw), meta) else emptyList()

        // Build current summary from summit pos (last pos, highest elevation) at midday/current slot (~index 10)
        val summitPos = positions.maxByOrNull { it.elevationM } ?: positions.lastOrNull()
        val refIndex = summitPos?.let { p ->
            p.hourly.indexOfFirst { it.isoTime.endsWith("T10:00") }.takeIf { it >= 0 }
                ?: (p.hourly.size / 12).coerceIn(0, (p.hourly.size - 1).coerceAtLeast(0))
        } ?: 0
        val currentHour = summitPos?.hourly?.getOrNull(refIndex)
        val currentAq = aqPoints.getOrNull(refIndex) ?: aqPoints.firstOrNull()

        val tempC = currentHour?.tempC ?: 15.0
        val apparentC = currentHour?.apparentTempC ?: tempC
        val windKmh = currentHour?.windKmh ?: 8.0
        val gustKmh = currentHour?.gustKmh ?: windKmh
        val rainProb = currentHour?.rainProbPct ?: 0
        val humidity = currentHour?.humidityPct ?: 80
        val wmoCode = currentHour?.weatherCode ?: 3
        val visibility = currentHour?.visibilityM ?: 10000.0
        val cloudCover = currentHour?.cloudCoverPct ?: 50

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
            hasBmkg = hasBmkg,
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
                tempC = temp.safeDouble(i, 14.0),
                apparentTempC = appTemp.safeDouble(i, temp.safeDouble(i, 14.0)),
                humidityPct = hum.safeInt(i, 80),
                dewPointC = dew.safeDouble(i, 10.0),
                precipitationMm = precip.safeDouble(i, 0.0),
                rainProbPct = rainP.safeInt(i, 0),
                weatherCode = wmo.safeInt(i, 3),
                cloudCoverPct = cloud.safeInt(i, 50),
                cloudLowPct = cloudL.safeInt(i, 30),
                cloudMidPct = cloudM.safeInt(i, 20),
                cloudHighPct = cloudH.safeInt(i, 10),
                visibilityM = vis.safeDouble(i, 10000.0),
                windKmh = ws.safeDouble(i, 8.0),
                gustKmh = gust.safeDouble(i, 12.0),
                windDirDeg = wdir.safeInt(i, 0),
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
                tempC = o.optInt("t", 20),
                cloudCoverPct = o.optInt("tcc", 0),
                weatherCode = o.optInt("weather", 3),
                weatherDesc = o.optString("weather_desc", "Berawan"),
                windDir = o.optString("wd", "-"),
                windSpeedKmh = o.optDouble("ws", 0.0),
                humidityPct = o.optInt("hu", 80)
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
                    val step = if (coords.length() > 140) coords.length() / 120 else 1
                    var j = 0
                    while (j < coords.length()) {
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
                            }
                        }
                        j += step
                    }
                    // ensure last vertex included
                    if (coords.length() > 1 && step > 1) {
                        val last = coords.optJSONArray(coords.length() - 1)
                        if (last != null && last.length() >= 2) {
                            val lon = last.optDouble(0, Double.NaN)
                            val lat = last.optDouble(1, Double.NaN)
                            if (!lon.isNaN() && !lat.isNaN()) pts += TrailPointCoord(lon, lat)
                        }
                    }
                    if (pts.size >= 2) {
                        lines += TrailLine(
                            name = props.optString("name", "Jalur Pendakian"),
                            highwayType = props.optString("highway", "path"),
                            points = pts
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
            maxLon = maxLon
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

    private fun JSONArray?.safeDouble(idx: Int, fallback: Double): Double {
        if (this == null || idx >= length() || isNull(idx)) return fallback
        val v = optDouble(idx, fallback)
        return if (v.isNaN()) fallback else v
    }

    private fun JSONArray?.safeNullableDouble(idx: Int): Double? {
        if (this == null || idx >= length() || isNull(idx)) return null
        val v = optDouble(idx, Double.NaN)
        return if (v.isNaN()) null else v
    }

    private fun JSONArray?.safeInt(idx: Int, fallback: Int): Int {
        if (this == null || idx >= length() || isNull(idx)) return fallback
        return optInt(idx, fallback)
    }

    private fun JSONArray?.safeNullableInt(idx: Int): Int? {
        if (this == null || idx >= length() || isNull(idx)) return null
        return optInt(idx)
    }
}
