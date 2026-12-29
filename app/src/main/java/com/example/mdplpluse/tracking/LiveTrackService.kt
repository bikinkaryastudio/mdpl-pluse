package com.example.mdplpluse.tracking

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.mdplpluse.MainActivity
import com.example.mdplpluse.R
import com.example.mdplpluse.data.sync.MockLocationGuard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LiveLocationSnapshot(
    val latitude: Double,
    val longitude: Double,
    val altitudeM: Int,
    val isMockLocation: Boolean,
    val updatedAtMs: Long
)

/**
 * Battery-guarded Foreground Service for Live Track.
 * Uses adaptive GPS intervals (12s / 15m) within the 10–15s / 15–20m budget.
 */
class LiveTrackService : Service(), LocationListener {

    private var locationManager: LocationManager? = null
    private var currentMountain: String = "Gunung"
    private var currentTrail: String = "utama"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopTrackingUpdates()
                _isServiceRunning.value = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                } else {
                    @Suppress("DEPRECATION")
                    stopForeground(true)
                }
                stopSelf()
                return START_NOT_STICKY
            }

            else -> {
                currentMountain = intent?.getStringExtra(EXTRA_MOUNTAIN_NAME) ?: "Gunung Nusantara"
                currentTrail = intent?.getStringExtra(EXTRA_TRAIL_ID) ?: "utama"
                ensureChannel()
                val notification = buildNotification(
                    "$currentMountain • Jalur $currentTrail (GPS hemat 12d / 15m)"
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
                _isServiceRunning.value = true
                startAdaptiveLocationUpdates()
                return START_STICKY
            }
        }
    }

    private fun startAdaptiveLocationUpdates() {
        val manager = getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return
        locationManager = manager

        val hasFine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) return

        try {
            if (hasFine && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                manager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    ADAPTIVE_MIN_TIME_MS,
                    ADAPTIVE_MIN_DISTANCE_M,
                    this
                )
                manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let(::onLocationChanged)
            } else if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                manager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    ADAPTIVE_MIN_TIME_MS,
                    ADAPTIVE_MIN_DISTANCE_M,
                    this
                )
                manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)?.let(::onLocationChanged)
            }
        } catch (_: SecurityException) {
            // Permission revoked externally
        }
    }

    private fun stopTrackingUpdates() {
        try {
            locationManager?.removeUpdates(this)
        } catch (_: SecurityException) {
            // Ignore
        }
    }

    override fun onLocationChanged(location: Location) {
        val isMock = MockLocationGuard.isMockLocation(location)
        val alt = if (location.hasAltitude()) location.altitude.toInt() else 0
        _latestLocation.value = LiveLocationSnapshot(
            latitude = location.latitude,
            longitude = location.longitude,
            altitudeM = alt,
            isMockLocation = isMock,
            updatedAtMs = System.currentTimeMillis()
        )
    }

    override fun onDestroy() {
        stopTrackingUpdates()
        _isServiceRunning.value = false
        super.onDestroy()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                "MDPL Live Track",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Pelacakan jalur pendakian adaptif hemat baterai"
            }
            manager?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(text: String): Notification {
        val launchIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("MDPL Pluse+ Live Track")
            .setContentText(text)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "mdpl_live_track_channel"
        const val NOTIFICATION_ID = 11501
        const val ACTION_START = "com.example.mdplpluse.action.START_TRACK"
        const val ACTION_STOP = "com.example.mdplpluse.action.STOP_TRACK"
        const val EXTRA_MOUNTAIN_NAME = "mountain_name"
        const val EXTRA_TRAIL_ID = "trail_id"

        // Adaptive GPS interval: 12 seconds / 15 meters (within 10–15s / 15–20m)
        const val ADAPTIVE_MIN_TIME_MS = 12_000L
        const val ADAPTIVE_MIN_DISTANCE_M = 15f

        private val _latestLocation = MutableStateFlow<LiveLocationSnapshot?>(null)
        val latestLocation: StateFlow<LiveLocationSnapshot?> = _latestLocation.asStateFlow()

        private val _isServiceRunning = MutableStateFlow(false)
        val isServiceRunning: StateFlow<Boolean> = _isServiceRunning.asStateFlow()

        fun startService(context: Context, mountainName: String, trailId: String) {
            val intent = Intent(context, LiveTrackService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_MOUNTAIN_NAME, mountainName)
                putExtra(EXTRA_TRAIL_ID, trailId)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stopService(context: Context) {
            val intent = Intent(context, LiveTrackService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
