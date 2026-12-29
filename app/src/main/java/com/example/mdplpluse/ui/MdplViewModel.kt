package com.example.mdplpluse.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mdplpluse.data.MountainRepository
import com.example.mdplpluse.data.model.EarlyWarning
import com.example.mdplpluse.data.model.MountainDetail
import com.example.mdplpluse.data.model.MountainRegion
import com.example.mdplpluse.data.model.MountainSummary
import com.example.mdplpluse.data.model.NusantaraPeak
import com.example.mdplpluse.data.model.SafetyLevel
import com.example.mdplpluse.data.model.TrailGeoData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MdplUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val summaries: List<MountainSummary> = emptyList(),
    val warnings: List<EarlyWarning> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val selectedRegion: MountainRegion = MountainRegion.ALL,
    val selectedSafety: SafetyLevel? = null,
    val searchQuery: String = "",
    val exploreSubTab: Int = 0, // 0 = 30 Gunung Utama, 1 = Direktori Nusantara
    val nusantaraLoading: Boolean = false,
    val nusantaraPeaks: List<NusantaraPeak> = emptyList(),
    val nusantaraVolcanoOnly: Boolean = false,
    val activeDetail: MountainDetail? = null,
    val detailLoading: Boolean = false,
    val selectedMapSlug: String = "merbabu",
    val mapGeoData: TrailGeoData? = null,
    val mapLoading: Boolean = false,
    val archipelagoMode: Boolean = false
)

class MdplViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MountainRepository(application.applicationContext)
    private val prefs = application.getSharedPreferences("mdpl_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        MdplUiState(
            favorites = prefs.getStringSet("favorite_slugs", setOf("semeru", "merbabu", "rinjani"))
                ?.toSet() ?: emptySet()
        )
    )
    val uiState: StateFlow<MdplUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val summaries = repository.loadAllSummaries()
                val warnings = repository.loadAllWarnings()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        summaries = summaries,
                        warnings = warnings
                    )
                }
                // Preload default trail map silently
                selectMapMountain("merbabu")
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Gagal memuat data gunung: ${e.message ?: "kesalahan tidak diketahui"}"
                    )
                }
            }
        }
    }

    fun toggleFavorite(slug: String) {
        _uiState.update { state ->
            val updated = if (slug in state.favorites) {
                state.favorites - slug
            } else {
                state.favorites + slug
            }
            prefs.edit().putStringSet("favorite_slugs", updated).apply()
            state.copy(favorites = updated)
        }
    }

    fun setRegionFilter(region: MountainRegion) {
        _uiState.update { it.copy(selectedRegion = region) }
    }

    fun setSafetyFilter(safety: SafetyLevel?) {
        _uiState.update { state ->
            state.copy(selectedSafety = if (state.selectedSafety == safety) null else safety)
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setExploreSubTab(index: Int) {
        _uiState.update { it.copy(exploreSubTab = index) }
        if (index == 1 && _uiState.value.nusantaraPeaks.isEmpty() && !_uiState.value.nusantaraLoading) {
            loadNusantaraIndex()
        }
    }

    fun toggleNusantaraVolcanoOnly() {
        _uiState.update { it.copy(nusantaraVolcanoOnly = !it.nusantaraVolcanoOnly) }
    }

    private fun loadNusantaraIndex() {
        viewModelScope.launch {
            _uiState.update { it.copy(nusantaraLoading = true) }
            val peaks = repository.loadNusantaraPeaks()
            _uiState.update { it.copy(nusantaraLoading = false, nusantaraPeaks = peaks) }
        }
    }

    fun openMountainDetail(slug: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(detailLoading = true) }
            val detail = repository.loadMountainDetail(slug)
            _uiState.update { it.copy(detailLoading = false, activeDetail = detail) }
        }
    }

    fun selectMapMountain(slug: String) {
        _uiState.update { it.copy(selectedMapSlug = slug, mapLoading = true, archipelagoMode = false) }
        viewModelScope.launch {
            val geo = repository.loadTrailGeoData(slug)
            _uiState.update { it.copy(mapGeoData = geo, mapLoading = false) }
        }
    }

    fun toggleArchipelagoMode(enabled: Boolean) {
        _uiState.update { it.copy(archipelagoMode = enabled) }
    }

    fun retry() = loadInitialData()
}
