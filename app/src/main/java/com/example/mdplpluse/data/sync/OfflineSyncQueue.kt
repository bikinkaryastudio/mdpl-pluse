package com.example.mdplpluse.data.sync

import android.content.Context
import android.location.Location
import android.os.Build
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Serializable
enum class SyncStatus(val label: String) {
    PENDING("Menunggu Sinyal"),
    SYNCING("Mengirim..."),
    SYNCED("Tersinkron"),
    FAILED("Gagal Kirim")
}

@Serializable
enum class ValidationState(val label: String) {
    LATEST("Laporan Terbaru"),
    COMMUNITY_VERIFIED("Terverifikasi Komunitas")
}

@Serializable
data class TrailReportEntity(
    val id: String = UUID.randomUUID().toString(),
    val idempotencyKey: String = UUID.randomUUID().toString(),
    val mountainId: String,
    val trailId: String,
    val category: String,
    val note: String,
    val latitude: Double,
    val longitude: Double,
    val mdpl: Int,
    val hasCompressedPhoto: Boolean,
    val compressedBytesSize: Int,
    val xpAwarded: Int,
    val isMockLocationDetected: Boolean,
    val status: SyncStatus = SyncStatus.PENDING,
    val validationState: ValidationState = ValidationState.LATEST,
    val confirmationsCount: Int = 1,
    val confirmedByHandles: List<String> = listOf("@anda"),
    val createdAtIso: String
)

/**
 * Anti-cheat mock-location detection hook for Android Location objects.
 */
object MockLocationGuard {
    fun isMockLocation(location: Location?): Boolean {
        if (location == null) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            location.isMock
        } else {
            @Suppress("DEPRECATION")
            location.isFromMockProvider
        }
    }
}

/**
 * Room-ready Offline Sync Queue abstraction backed by local persistence + WorkManager stub.
 * Supports crowdsourced validation: reports start as "Laporan Terbaru" and upgrade to
 * "Terverifikasi Komunitas" once 2-3 different hikers confirm the same point.
 */
class OfflineSyncQueueRepository(context: Context) {

    private val prefs = context.getSharedPreferences("mdpl_sync_queue", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun loadQueue(): List<TrailReportEntity> {
        val raw = prefs.getString("queue_items", null) ?: return emptyList()
        return try {
            json.decodeFromString<List<TrailReportEntity>>(raw)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun enqueueReport(
        mountainId: String,
        trailId: String,
        category: String,
        note: String,
        latitude: Double,
        longitude: Double,
        mdpl: Int,
        compressedBytesSize: Int,
        xpAwarded: Int,
        isMockLocation: Boolean = false
    ): List<TrailReportEntity> {
        val timestamp = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date())
        val item = TrailReportEntity(
            mountainId = mountainId,
            trailId = trailId,
            category = category,
            note = note,
            latitude = latitude,
            longitude = longitude,
            mdpl = mdpl,
            hasCompressedPhoto = compressedBytesSize > 0,
            compressedBytesSize = compressedBytesSize,
            xpAwarded = xpAwarded,
            isMockLocationDetected = isMockLocation,
            status = SyncStatus.PENDING,
            validationState = ValidationState.LATEST,
            confirmationsCount = 1,
            confirmedByHandles = listOf("@anda"),
            createdAtIso = timestamp
        )
        val updated = listOf(item) + loadQueue()
        saveQueue(updated)
        TrailSyncWorkerStub.scheduleSync()
        return updated
    }

    /**
     * Crowdsourced peer validation: when 2-3 distinct hikers confirm a point,
     * upgrade validationState from "Laporan Terbaru" to "Terverifikasi Komunitas".
     */
    fun confirmReport(reportId: String, confirmerHandle: String): Pair<List<TrailReportEntity>, Boolean> {
        val cleanHandle = confirmerHandle.trim().ifBlank { "@pendaki_${System.currentTimeMillis() % 900 + 100}" }
        val normalized = cleanHandle.lowercase(Locale.US)
        var added = false
        val updated = loadQueue().map { report ->
            if (report.id != reportId) {
                report
            } else if (report.confirmedByHandles.any { it.lowercase(Locale.US) == normalized }) {
                report
            } else {
                added = true
                val nextHandles = report.confirmedByHandles + cleanHandle
                val nextCount = nextHandles.size
                val nextValidation = if (nextCount >= 2) {
                    ValidationState.COMMUNITY_VERIFIED
                } else {
                    ValidationState.LATEST
                }
                val nextStatus = if (nextValidation == ValidationState.COMMUNITY_VERIFIED) {
                    SyncStatus.SYNCED
                } else {
                    report.status
                }
                report.copy(
                    confirmedByHandles = nextHandles,
                    confirmationsCount = nextCount,
                    validationState = nextValidation,
                    status = nextStatus
                )
            }
        }
        if (added) {
            saveQueue(updated)
        }
        return updated to added
    }

    fun markAllSynced(): List<TrailReportEntity> {
        val updated = loadQueue().map {
            if (it.status == SyncStatus.PENDING || it.status == SyncStatus.FAILED) {
                it.copy(status = SyncStatus.SYNCED)
            } else {
                it
            }
        }
        saveQueue(updated)
        return updated
    }

    private fun saveQueue(items: List<TrailReportEntity>) {
        prefs.edit().putString("queue_items", json.encodeToString(items)).apply()
    }
}

/**
 * WorkManager sync stub ready to wire to androidx.work.CoroutineWorker when backend endpoint is live.
 */
object TrailSyncWorkerStub {
    const val UNIQUE_WORK_NAME = "mdpl_trail_report_sync_worker"

    fun scheduleSync(): String {
        // Stub: Enqueues background ExistingWorkPolicy.KEEP sync when NetworkType.CONNECTED
        return UNIQUE_WORK_NAME
    }
}
