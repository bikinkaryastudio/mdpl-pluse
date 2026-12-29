package com.example.mdplpluse.data.model

import androidx.annotation.DrawableRes

enum class MountainRegion(val label: String) {
    ALL("Semua"),
    JABAR("Jawa Barat"),
    JATENG("Jawa Tengah"),
    JATIM("Jawa Timur"),
    BALI_NTB("Bali & Lombok"),
    SUMATERA("Sumatera")
}

enum class MountainBackdrop {
    VOLCANO,
    SAVANNA,
    CRATER
}

enum class SafetyLevel(val label: String) {
    SAFE("Kondisi Kondusif"),
    CAUTION("Waspada Cuaca"),
    DANGER("Berisiko Tinggi")
}

data class MountainMeta(
    val slug: String,
    val name: String,
    val province: String,
    val region: MountainRegion,
    val mdpl: Int,
    val isActiveVolcano: Boolean,
    val backdrop: MountainBackdrop,
    val subtitle: String,
    val lat: Double,
    val lon: Double,
    @DrawableRes val imageRes: Int
) {
    val imageUrl: String
        get() = imageUrlForSlug(slug)

    companion object {
        private const val BASE_IMAGE_URL =
            "https://raw.githubusercontent.com/bikinkaryastudio/mdpl-pluse/main/assets/mountains"

        fun imageUrlForSlug(slug: String): String = "$BASE_IMAGE_URL/${slug.lowercase()}.jpg"
    }
}

data class MountainSummary(
    val meta: MountainMeta,
    val currentTempC: Double?,
    val apparentTempC: Double?,
    val windKmh: Double?,
    val gustKmh: Double?,
    val rainProbPct: Int?,
    val humidityPct: Int?,
    val weatherCode: Int?,
    val visibilityM: Double?,
    val cloudCoverPct: Int?,
    val usAqi: Int?,
    val pm25: Double?,
    val activeWarningsCount: Int,
    val primaryWarningTitle: String?,
    val hasBmkg: Boolean,
    val posCount: Int,
    val updatedAt: String,
    val safetyLevel: SafetyLevel?
)

data class HourlyPoint(
    val isoTime: String,
    val tempC: Double?,
    val apparentTempC: Double?,
    val humidityPct: Int?,
    val dewPointC: Double?,
    val precipitationMm: Double?,
    val rainProbPct: Int?,
    val weatherCode: Int?,
    val cloudCoverPct: Int?,
    val cloudLowPct: Int?,
    val cloudMidPct: Int?,
    val cloudHighPct: Int?,
    val visibilityM: Double?,
    val windKmh: Double?,
    val gustKmh: Double?,
    val windDirDeg: Int?,
    val wind800Kmh: Double?,
    val wind700Kmh: Double?,
    val temp700C: Double?
)

data class PosForecast(
    val name: String,
    val elevationM: Int,
    val lat: Double,
    val lon: Double,
    val timezoneAbbr: String,
    val hourly: List<HourlyPoint>
)

data class BmkgEntry(
    val localDateTime: String,
    val tempC: Int?,
    val cloudCoverPct: Int?,
    val weatherCode: Int?,
    val weatherDesc: String,
    val windDir: String,
    val windSpeedKmh: Double?,
    val humidityPct: Int?
)

data class AirQualityPoint(
    val isoTime: String,
    val pm10: Double?,
    val pm25: Double?,
    val usAqi: Int?,
    val euAqi: Int?
)

data class EarlyWarning(
    val title: String,
    val description: String,
    val pubDate: String,
    val author: String,
    val category: String,
    val link: String,
    val mountainSlug: String = "",
    val mountainName: String = ""
)

data class TrailPointCoord(
    val lon: Double,
    val lat: Double
)

data class TrailLine(
    val name: String,
    val highwayType: String,
    val points: List<TrailPointCoord>,
    val lengthKm: Double = 0.0
)

data class TrailWaypoint(
    val name: String,
    val kind: String,
    val elevation: String?,
    val lon: Double,
    val lat: Double
)

data class TrailGeoData(
    val mountainSlug: String,
    val lines: List<TrailLine>,
    val waypoints: List<TrailWaypoint>,
    val minLat: Double,
    val maxLat: Double,
    val minLon: Double,
    val maxLon: Double,
    val rawGeoJson: String? = null
)

data class MountainDetail(
    val summary: MountainSummary,
    val positions: List<PosForecast>,
    val bmkgEntries: List<BmkgEntry>,
    val airQuality: List<AirQualityPoint>,
    val warnings: List<EarlyWarning>,
    val updatedAt: String
)

data class NusantaraPeak(
    val id: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val mdpl: Int,
    val isVolcano: Boolean
)
