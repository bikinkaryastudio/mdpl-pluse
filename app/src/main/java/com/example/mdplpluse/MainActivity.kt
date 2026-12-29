package com.example.mdplpluse

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mdplpluse.ui.MdplViewModel
import com.example.mdplpluse.ui.components.AppTab
import com.example.mdplpluse.ui.components.FloatingGlassNavBar
import com.example.mdplpluse.ui.components.LocalGlassBackdrop
import com.example.mdplpluse.ui.components.LocalLowPowerGlassMode
import com.example.mdplpluse.ui.components.PureBlackBackdrop
import com.example.mdplpluse.ui.components.liquidGlassBackdropSource
import com.example.mdplpluse.ui.components.rememberLiquidGlassBackdropState
import com.example.mdplpluse.ui.screens.HomeScreen
import com.example.mdplpluse.ui.screens.HunterScreen
import com.example.mdplpluse.ui.screens.LiveCctvScreen
import com.example.mdplpluse.ui.screens.MapScreen
import com.example.mdplpluse.ui.screens.MountainDetailScreen
import com.example.mdplpluse.ui.screens.ProfileScreen
import com.example.mdplpluse.ui.theme.MdplPluseTheme
import com.example.mdplpluse.ui.theme.StatusClosed
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent {
            MdplPluseTheme {
                MdplAppRoot()
            }
        }
    }
}

@Composable
fun MdplAppRoot(vm: MdplViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val backdropState = rememberLiquidGlassBackdropState()
    var currentTab by remember { mutableStateOf(AppTab.JELAJAH) }
    var detailSlug by remember { mutableStateOf<String?>(null) }
    var showLiveCctv by remember { mutableStateOf(false) }

    // Real system battery observer for automatic <20% heavy-blur pause
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
                if (level >= 0 && scale > 0) {
                    vm.updateBatteryLevel((level * 100) / scale)
                }
            }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
                // Already unregistered
            }
        }
    }

    val openDetail: (String) -> Unit = { slug ->
        showLiveCctv = false
        detailSlug = slug
        vm.openMountainDetail(slug)
    }

    val openLiveCctv: (String) -> Unit = { slug ->
        val match = state.cctvStations.firstOrNull { it.mountainSlug == slug }
        if (match != null) {
            vm.selectCctvStation(match.id)
        }
        showLiveCctv = true
    }

    val startHikeFromDetail: (String, String) -> Unit = { slug, trailId ->
        detailSlug = null
        currentTab = AppTab.PETA_3D
        vm.startLiveTracking(slug, trailId)
    }

    CompositionLocalProvider(
        LocalLowPowerGlassMode provides state.effectiveLowPowerMode,
        LocalGlassBackdrop provides backdropState
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            PureBlackBackdrop()

            when {
                state.isLoading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Color.White)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Memuat 30 gunung Indonesia...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                state.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = StatusClosed,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = state.errorMessage ?: "Terjadi kesalahan",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { vm.retry() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.16f),
                                contentColor = TextPrimary
                            )
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }

                showLiveCctv -> {
                    LiveCctvScreen(
                        stations = state.cctvStations,
                        selectedStationId = state.selectedCctvId,
                        feedbackMessage = state.cctvFeedbackMessage,
                        onSelectStation = vm::selectCctvStation,
                        onReportVisualCondition = vm::submitVisualCctvReport,
                        onBack = { showLiveCctv = false }
                    )
                }

                detailSlug != null -> {
                    MountainDetailScreen(
                        detail = state.activeDetail,
                        geoData = state.detailGeoData,
                        selectedTrailId = state.selectedTrailId,
                        isLoading = state.detailLoading,
                        isFavorite = detailSlug in state.favorites,
                        onBack = { detailSlug = null },
                        onToggleFavorite = vm::toggleFavorite,
                        onSelectTrail = vm::selectTrailForDetail,
                        onStartHike = startHikeFromDetail
                    )
                }

                else -> {
                    // Screen content sibling recorded into backdropState so FloatingGlassNavBar
                    // renders real-time RenderEffect blur over actual scrolled pixels on Android 12+
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .liquidGlassBackdropSource(backdropState)
                    ) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tabSwitch"
                        ) { tab ->
                            when (tab) {
                                AppTab.JELAJAH -> HomeScreen(
                                    summaries = state.summaries,
                                    selectedRegion = state.selectedRegion,
                                    searchQuery = state.searchQuery,
                                    exploreSubTab = state.exploreSubTab,
                                    nusantaraLoading = state.nusantaraLoading,
                                    nusantaraPeaks = state.nusantaraPeaks,
                                    nusantaraVolcanoOnly = state.nusantaraVolcanoOnly,
                                    onRegionChange = vm::setRegionFilter,
                                    onSearchChange = vm::setSearchQuery,
                                    onSubTabChange = vm::setExploreSubTab,
                                    onToggleVolcanoOnly = vm::toggleNusantaraVolcanoOnly,
                                    onOpenMountain = openDetail,
                                    onOpenLiveCctv = openLiveCctv,
                                    onOpenProfile = { currentTab = AppTab.PROFIL }
                                )

                                AppTab.PETA_3D -> MapScreen(
                                    summaries = state.summaries,
                                    selectedSlug = state.selectedMapSlug,
                                    trackingTrailId = state.trackingTrailId,
                                    geoData = state.mapGeoData,
                                    positions = state.mapPositions,
                                    tileLayer = state.mapTileLayer,
                                    isTrackingActive = state.isTrackingActive,
                                    trackingElapsedSec = state.trackingElapsedSec,
                                    trackedDistanceKm = state.trackedDistanceKm,
                                    liveLocation = state.liveLocation,
                                    batteryLevelPct = state.batteryLevelPct,
                                    lowPowerMode = state.effectiveLowPowerMode,
                                    syncQueue = state.syncQueue,
                                    myPapasanCode = state.myPapasanCode,
                                    stempelTodayCount = state.stempelTodayCount,
                                    feedbackMessage = state.trackFeedbackMessage,
                                    onSelectMountain = { slug -> vm.selectMapMountain(slug) },
                                    onSelectTileLayer = vm::setMapTileLayer,
                                    onSetTrackingActive = vm::setTrackingActive,
                                    onSaveHikeToJournal = vm::finishAndSaveHikeToJournal,
                                    onToggleLowPowerMode = vm::toggleLowBatteryMode,
                                    onTrackFeedback = vm::setTrackFeedback,
                                    onEnqueueReport = vm::enqueueTrailReport,
                                    onConfirmReport = vm::confirmTrailReport,
                                    onSyncNow = vm::syncPendingQueueNow,
                                    onExchangeStempel = vm::exchangeStempelPapasan
                                )

                                AppTab.HUNTER -> HunterScreen(
                                    confirmedXp = state.confirmedXp,
                                    pendingXp = state.pendingXp,
                                    verifiedTrailReportsCount = state.verifiedTrailReportsCount,
                                    dailyWeatherClaimed = state.dailyWeatherClaimed,
                                    streak7Claimed = state.streak7Claimed,
                                    claimedTierIds = state.claimedTierIds,
                                    feedbackMessage = state.hunterFeedbackMessage,
                                    onClaimDailyWeather = vm::claimDailyWeatherQuest,
                                    onClaimStreak7 = vm::claimStreak7Quest,
                                    onClaimTier = vm::claimRewardTier,
                                    onOpenLiveTrackForQuest = { currentTab = AppTab.PETA_3D }
                                )

                                AppTab.PROFIL -> ProfileScreen(
                                    confirmedXp = state.confirmedXp,
                                    pendingXp = state.pendingXp,
                                    journals = state.journals,
                                    coupleCard = state.coupleSummitCard,
                                    stempels = state.stempels,
                                    summaries = state.summaries,
                                    onOpenMountain = openDetail,
                                    onStartFirstHike = { currentTab = AppTab.PETA_3D },
                                    onCreateCoupleCard = vm::createCoupleSummitCard
                                )
                            }
                        }
                    }

                    FloatingGlassNavBar(
                        currentTab = currentTab,
                        isTrackingActive = state.isTrackingActive,
                        onSelect = {
                            vm.clearFeedbackMessages()
                            currentTab = it
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}
