package com.example.mdplpluse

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mdplpluse.ui.MdplViewModel
import com.example.mdplpluse.ui.components.AlpineBackdrop
import com.example.mdplpluse.ui.components.AppTab
import com.example.mdplpluse.ui.components.FloatingGlassNavBar
import com.example.mdplpluse.ui.screens.AlertsScreen
import com.example.mdplpluse.ui.screens.ExploreScreen
import com.example.mdplpluse.ui.screens.HomeScreen
import com.example.mdplpluse.ui.screens.MapScreen
import com.example.mdplpluse.ui.screens.MountainDetailScreen
import com.example.mdplpluse.ui.theme.DangerCoral
import com.example.mdplpluse.ui.theme.FrostWhite
import com.example.mdplpluse.ui.theme.GlacierCyan
import com.example.mdplpluse.ui.theme.MdplPluseTheme
import com.example.mdplpluse.ui.theme.MistGray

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
    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var detailSlug by remember { mutableStateOf<String?>(null) }

    val openDetail: (String) -> Unit = { slug ->
        detailSlug = slug
        vm.openMountainDetail(slug)
    }

    val openMapForMountain: (String) -> Unit = { slug ->
        detailSlug = null
        currentTab = AppTab.MAP
        vm.selectMapMountain(slug)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AlpineBackdrop()

        when {
            state.isLoading -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = GlacierCyan)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Memuat data 30 gunung Indonesia...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistGray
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
                        tint = DangerCoral,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = state.errorMessage ?: "Terjadi kesalahan",
                        style = MaterialTheme.typography.bodyLarge,
                        color = FrostWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { vm.retry() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlacierCyan,
                            contentColor = Color(0xFF04131E)
                        )
                    ) {
                        Text("Coba Lagi")
                    }
                }
            }

            detailSlug != null -> {
                MountainDetailScreen(
                    detail = state.activeDetail,
                    isLoading = state.detailLoading,
                    isFavorite = detailSlug in state.favorites,
                    onBack = { detailSlug = null },
                    onToggleFavorite = { vm.toggleFavorite(it) },
                    onOpenMap = openMapForMountain
                )
            }

            else -> {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tabSwitch"
                ) { tab ->
                    when (tab) {
                        AppTab.HOME -> HomeScreen(
                            summaries = state.summaries,
                            warnings = state.warnings,
                            favorites = state.favorites,
                            onOpenMountain = openDetail,
                            onOpenAlerts = { currentTab = AppTab.ALERTS },
                            onOpenExplore = { currentTab = AppTab.EXPLORE }
                        )

                        AppTab.EXPLORE -> ExploreScreen(
                            summaries = state.summaries,
                            selectedRegion = state.selectedRegion,
                            selectedSafety = state.selectedSafety,
                            searchQuery = state.searchQuery,
                            exploreSubTab = state.exploreSubTab,
                            nusantaraLoading = state.nusantaraLoading,
                            nusantaraPeaks = state.nusantaraPeaks,
                            nusantaraVolcanoOnly = state.nusantaraVolcanoOnly,
                            onRegionChange = vm::setRegionFilter,
                            onSafetyChange = vm::setSafetyFilter,
                            onSearchChange = vm::setSearchQuery,
                            onSubTabChange = vm::setExploreSubTab,
                            onToggleVolcanoOnly = vm::toggleNusantaraVolcanoOnly,
                            onOpenMountain = openDetail
                        )

                        AppTab.MAP -> MapScreen(
                            summaries = state.summaries,
                            selectedSlug = state.selectedMapSlug,
                            geoData = state.mapGeoData,
                            isLoading = state.mapLoading,
                            archipelagoMode = state.archipelagoMode,
                            onSelectMountain = vm::selectMapMountain,
                            onToggleArchipelago = vm::toggleArchipelagoMode,
                            onOpenDetail = openDetail
                        )

                        AppTab.ALERTS -> AlertsScreen(
                            warnings = state.warnings,
                            summaries = state.summaries,
                            onOpenMountain = openDetail
                        )
                    }
                }

                FloatingGlassNavBar(
                    currentTab = currentTab,
                    alertBadgeCount = state.warnings.size,
                    onSelect = { currentTab = it },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
