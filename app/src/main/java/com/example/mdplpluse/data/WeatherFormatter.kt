package com.example.mdplpluse.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.mdplpluse.data.model.SafetyLevel
import kotlin.math.roundToInt

object WeatherFormatter {

    fun describeWmo(code: Int?): String = when (code) {
        null -> "Data tidak tersedia"
        0 -> "Cerah"
        1 -> "Cerah Berawan"
        2 -> "Berawan Sebagian"
        3 -> "Berawan Tebal"
        45, 48 -> "Kabut Tebal"
        51 -> "Gerimis Ringan"
        53 -> "Gerimis Sedang"
        55 -> "Gerimis Lebat"
        56, 57 -> "Gerimis Dingin"
        61 -> "Hujan Ringan"
        63 -> "Hujan Sedang"
        65 -> "Hujan Lebat"
        66, 67 -> "Hujan Es Ringan"
        71, 73, 75, 77 -> "Butiran Es"
        80 -> "Hujan Lokal Ringan"
        81 -> "Hujan Lokal Sedang"
        82 -> "Hujan Deras"
        85, 86 -> "Hujan Salju"
        95 -> "Badai Petir"
        96, 99 -> "Petir & Hujan Es"
        else -> "Berawan"
    }

    fun iconForWmo(code: Int?): ImageVector = when (code) {
        0 -> Icons.Rounded.WbSunny
        1, 2 -> Icons.Rounded.WbCloudy
        3 -> Icons.Rounded.Cloud
        45, 48 -> Icons.Rounded.CloudQueue
        51, 53, 55, 56, 57 -> Icons.Rounded.Grain
        61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Rounded.WaterDrop
        95, 96, 99 -> Icons.Rounded.Thunderstorm
        else -> Icons.Rounded.Air
    }

    fun compassDirection(deg: Int): String {
        val dirs = listOf("U", "TL", "T", "TG", "S", "BD", "B", "BL")
        val idx = (((deg % 360) + 360) % 360 + 22) / 45 % 8
        return dirs[idx]
    }

    fun computeSafety(
        weatherCode: Int?,
        windKmh: Double?,
        gustKmh: Double?,
        rainProbPct: Int?,
        visibilityM: Double?,
        activeWarnings: Int
    ): SafetyLevel? {
        if (activeWarnings > 0) return SafetyLevel.DANGER
        if (weatherCode == null && windKmh == null && gustKmh == null && rainProbPct == null) {
            return null
        }
        if ((weatherCode ?: 0) >= 95 || (gustKmh ?: 0.0) >= 48.0 || (windKmh ?: 0.0) >= 35.0) {
            return SafetyLevel.DANGER
        }
        if ((weatherCode ?: 0) >= 61 || (rainProbPct ?: 0) >= 60 || (gustKmh ?: 0.0) >= 30.0 ||
            (visibilityM != null && visibilityM in 1.0..1500.0)
        ) {
            return SafetyLevel.CAUTION
        }
        return SafetyLevel.SAFE
    }

    fun aqiCategory(usAqi: Int?): Pair<String, Color> = when {
        usAqi == null -> "Belum tersedia" to Color(0xFF94A3B8)
        usAqi <= 50 -> "Baik" to Color(0xFF34D399)
        usAqi <= 100 -> "Sedang" to Color(0xFFFBBF24)
        usAqi <= 150 -> "Sensitif" to Color(0xFFFB923C)
        else -> "Tidak Sehat" to Color(0xFFF87171)
    }

    fun aqiAdvice(usAqi: Int?): String = when {
        usAqi == null -> "Pantau kondisi napas & hindari kepulan asap vulkanik."
        usAqi <= 50 -> "Udara pegunungan sangat bersih dan aman untuk aktivitas pendakian berat."
        usAqi <= 100 -> "Kualitas udara cukup baik. Pendaki sensitif disarankan tetap mengatur ritme."
        usAqi <= 150 -> "Gunakan masker/buff di area terbuka atau dekat kawah aktif."
        else -> "Kurangi aktivitas berat di puncak dan siapkan respirator masker."
    }

    fun formatTimestamp(raw: String): String {
        if (raw.isBlank()) return "Tidak tersedia"
        if (raw.length < 16) return raw
        val datePart = raw.substring(0, 10)
        val timePart = raw.substring(11, 16)
        val pieces = datePart.split("-")
        if (pieces.size != 3) return raw
        val months = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )
        val monthIdx = (pieces[1].toIntOrNull() ?: 1).coerceIn(1, 12) - 1
        return "${pieces[2]} ${months[monthIdx]} ${pieces[0]}, $timePart"
    }

    fun isDataStale(rawTimestamp: String, referenceEpochMillis: Long = System.currentTimeMillis()): Boolean {
        if (rawTimestamp.length < 16) return false
        return hoursSinceUpdate(rawTimestamp, referenceEpochMillis) > 6L
    }

    fun hoursSinceUpdate(rawTimestamp: String, referenceEpochMillis: Long = System.currentTimeMillis()): Long {
        if (rawTimestamp.length < 16) return 0L
        return try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm", java.util.Locale.US)
            val parsed = sdf.parse(rawTimestamp.substring(0, 16)) ?: return 0L
            val diffHours = (referenceEpochMillis - parsed.time) / (1000L * 60L * 60L)
            diffHours.coerceAtLeast(0L)
        } catch (_: Exception) {
            0L
        }
    }

    fun formatHourLabel(isoTime: String): String {
        return if (isoTime.length >= 16) isoTime.substring(11, 16) else isoTime
    }

    fun formatVisibility(meters: Double?): String {
        if (meters == null) return "—"
        return if (meters >= 1000.0) {
            val km = meters / 1000.0
            if (km >= 10.0) "${km.roundToInt()} km" else String.format("%.1f km", km)
        } else {
            "${meters.roundToInt()} m"
        }
    }

    fun formatTemp(value: Double?): String = if (value != null) "${value.roundToInt()}°" else "—"

    fun gearRecommendations(
        tempC: Double,
        windKmh: Double,
        rainProbPct: Int,
        visibilityM: Double,
        isVolcano: Boolean
    ): List<Pair<String, String>> {
        val list = mutableListOf<Pair<String, String>>()
        if (rainProbPct >= 45) {
            list += "Jas Hujan & Drybag" to "Peluang hujan $rainProbPct% — lindungi sleeping bag dan elektronik."
        }
        if (tempC <= 12.0 || windKmh >= 22.0) {
            list += "Jaket Insulasi & Layering" to "Suhu puncak ${tempC.roundToInt()}°C dengan angin ${windKmh.roundToInt()} km/j."
        }
        if (visibilityM in 1.0..4000.0) {
            list += "Headlamp & Navigasi GPX" to "Jarak pandang rendah (${formatVisibility(visibilityM)}), hindari jalur bercabang saat kabut."
        }
        if (isVolcano) {
            list += "Buff / Masker Vulkanik" to "Area puncak gunung api — antisipasi debu vulkanik & belerang."
        }
        if (list.isEmpty()) {
            list += "Perlengkapan Standar" to "Kondisi relatif cerah, tetap bawa jaket angin, P3K, dan air cukup."
        }
        return list
    }
}
