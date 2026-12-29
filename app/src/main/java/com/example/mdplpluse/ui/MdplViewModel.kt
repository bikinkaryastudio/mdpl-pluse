package com.example.mdplpluse.ui

import android.app.Application
import android.content.Context
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mdplpluse.data.MountainRepository
import com.example.mdplpluse.data.catalog.MdplContentCatalog
import com.example.mdplpluse.data.model.CctvStation
import com.example.mdplpluse.data.model.CoupleSummitCard
import com.example.mdplpluse.data.model.EarlyWarning
import com.example.mdplpluse.data.model.HunterTier
import com.example.mdplpluse.data.model.MonthlyJournalEntry
import com.example.mdplpluse.data.model.MountainDetail
import com.example.mdplpluse.data.model.MountainRegion
import com.example.mdplpluse.data.model.MountainSummary
import com.example.mdplpluse.data.model.NusantaraPeak
import com.example.mdplpluse.data.model.PosForecast
import com.example.mdplpluse.data.model.SafetyLevel
import com.example.mdplpluse.data.model.StempelPapasan
import com.example.mdplpluse.data.model.TrailGeoData
import com.example.mdplpluse.data.sync.OfflineSyncQueueRepository
import com.example.mdplpluse.data.sync.SyncStatus
import com.example.mdplpluse.data.sync.TrailReportEntity
import com.example.mdplpluse.data.sync.ValidationState
import com.example.mdplpluse.tracking.LiveLocationSnapshot
import com.example.mdplpluse.tracking.LiveTrackService
import com.example.mdplpluse.ui.components.MapTileLayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class MdplUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val summaries: List<MountainSummary> = emptyList(),
    val warnings: List<EarlyWarning> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val selectedRegion: MountainRegion = MountainRegion.ALL,
    val selectedSafety: SafetyLevel? = null,
    val searchQuery: String = "",
    val exploreSubTab: Int = 0,
    val nusantaraLoading: Boolean = false,
    val nusantaraPeaks: List<NusantaraPeak> = emptyList(),
    val nusantaraVolcanoOnly: Boolean = false,

    // Screen 2: Detail Gunung + Real 3D Map + Trail Selection
    val activeDetail: MountainDetail? = null,
    val detailGeoData: TrailGeoData? = null,
    val detailLoading: Boolean = false,
    val selectedTrailId: String = "selo",

    // Screen 3: Live CCTV (honestly empty when no verified streams are linked)
    val cctvStations: List<CctvStation> = MdplContentCatalog.cctvStations,
    val selectedCctvId: String = "",
    val cctvFeedbackMessage: String? = null,

    // Screen 4: Pos Hunter & Rewards (starts honestly at 0 XP)
    val confirmedXp: Int = 0,
    val dailyWeatherClaimed: Boolean = false,
    val streak7Claimed: Boolean = false,
    val claimedTierIds: Set<String> = emptySet(),
    val hunterFeedbackMessage: String? = null,

    // Screen 5: Live Track, Real Map, Offline Sync, Kompas, Stempel Papasan & Battery Guard
    val selectedMapSlug: String = "merbabu",
    val mapGeoData: TrailGeoData? = null,
    val mapPositions: List<PosForecast> = emptyList(),
    val mapTileLayer: MapTileLayer = MapTileLayer.SATELLITE,
    val mapLoading: Boolean = false,
    val isTrackingActive: Boolean = false,
    val trackingElapsedSec: Long = 0L,
    val trackedDistanceKm: Double = 0.0,
    val trackingTrailId: String = "selo",
    val liveLocation: LiveLocationSnapshot? = null,
    val batteryLevelPct: Int = 100,
    val lowBatteryOverride: Boolean? = null,
    val syncQueue: List<TrailReportEntity> = emptyList(),
    val stempels: List<StempelPapasan> = emptyList(),
    val stempelTodayCount: Int = 0,
    val myPapasanCode: String = "",
    val trackFeedbackMessage: String? = null,

    // Screen 6: Profile, Monthly Journals & Couple Summit Card (honest empty states)
    val journals: List<MonthlyJournalEntry> = emptyList(),
    val coupleSummitCard: CoupleSummitCard? = null
) {
    val pendingXp: Int
        get() = syncQueue.filter { it.status == SyncStatus.PENDING }.sumOf { it.xpAwarded }

    val totalDisplayXp: Int
        get() = confirmedXp + pendingXp

    val verifiedTrailReportsCount: Int
        get() = syncQueue.count { report ->
            report.category != "Kondisi Visual CCTV" &&
                (report.status == SyncStatus.SYNCED ||
                    report.validationState == ValidationState.COMMUNITY_VERIFIED)
        }

    val effectiveLowPowerMode: Boolean
        get() = lowBatteryOverride ?: (batteryLevelPct < 20)
}

class MdplViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MountainRepository(application.applicationContext)
    private val syncRepository = OfflineSyncQueueRepository(application.applicationContext)
    private val prefs = application.getSharedPreferences("mdpl_prefs", Context.MODE_PRIVATE)
    private var lastTrackPoint: LiveLocationSnapshot? = null

    private val _uiState = MutableStateFlow(
        MdplUiState(
            favorites = prefs.getStringSet("favorite_slugs", emptySet())?.toSet() ?: emptySet(),
            confirmedXp = prefs.getInt("confirmed_xp", 0),
            dailyWeatherClaimed = prefs.getBoolean("daily_weather_claimed", false),
            streak7Claimed = prefs.getBoolean("streak_7_claimed", false),
            claimedTierIds = prefs.getStringSet("claimed_tier_ids", emptySet())?.toSet() ?: emptySet(),
            batteryLevelPct = readBatteryPercent(application.applicationContext),
            syncQueue = syncRepository.loadQueue(),
            stempels = loadStempelsFromPrefs(),
            stempelTodayCount = countTodayStempels(loadStempelsFromPrefs()),
            myPapasanCode = getOrGeneratePapasanCode(),
            journals = loadJournalsFromPrefs(),
            coupleSummitCard = loadCoupleCardFromPrefs()
        )
    )
    val uiState: StateFlow<MdplUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
        startTrackTimerLoop()
        observeLiveLocation()
    }

    private fun getOrGeneratePapasanCode(): String {
        val existing = prefs.getString("my_papasan_code", null)
        if (!existing.isNullOrBlank() && existing.length == 4) return existing
        val generated = String.format(Locale.US, "%04d", Random.nextInt(1000, 9999))
        prefs.edit().putString("my_papasan_code", generated).apply()
        return generated
    }

    private fun readBatteryPercent(context: Context): Int {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 100
        return if (pct in 1..100) pct else 100
    }

    private fun observeLiveLocation() {
        viewModelScope.launch {
            LiveTrackService.latestLocation.collect { snapshot ->
                if (snapshot != null) {
                    val prev = lastTrackPoint
                    val deltaKm = if (_uiState.value.isTrackingActive && prev != null) {
                        val d = MountainRepository.haversineKm(
                            prev.latitude, prev.longitude,
                            snapshot.latitude, snapshot.longitude
                        )
                        if (d in 0.005..2.0) d else 0.0
                    } else {
                        0.0
                    }
                    lastTrackPoint = snapshot
                    _uiState.update {
                        it.copy(
                            liveLocation = snapshot,
                            trackedDistanceKm = it.trackedDistanceKm + deltaKm
                        )
                    }
                }
            }
        }
    }

    private fun startTrackTimerLoop() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                if (_uiState.value.isTrackingActive) {
                    _uiState.update { it.copy(trackingElapsedSec = it.trackingElapsedSec + 1L) }
                }
            }
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val summaries = repository.loadAllSummaries()
                val warnings = repository.loadAllWarnings()
                val initialSlug = summaries.firstOrNull { it.meta.slug == "merbabu" }?.meta?.slug
                    ?: summaries.firstOrNull()?.meta?.slug
                    ?: "merbabu"
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        summaries = summaries,
                        warnings = warnings,
                        selectedMapSlug = initialSlug
                    )
                }
                selectMapMountain(initialSlug)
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

    fun updateBatteryLevel(pct: Int) {
        val clamped = pct.coerceIn(0, 100)
        _uiState.update { it.copy(batteryLevelPct = clamped) }
    }

    fun toggleLowBatteryMode() {
        _uiState.update { state ->
            val next = !state.effectiveLowPowerMode
            state.copy(
                lowBatteryOverride = next,
                trackFeedbackMessage = if (next) {
                    "Mode Hemat Baterai aktif • Efek blur dijeda"
                } else {
                    "Efek Liquid Glass diaktifkan kembali"
                }
            )
        }
    }

    fun setMapTileLayer(layer: MapTileLayer) {
        _uiState.update { it.copy(mapTileLayer = layer) }
    }

    fun setTrackFeedback(message: String) {
        _uiState.update { it.copy(trackFeedbackMessage = message) }
    }

    fun toggleFavorite(slug: String) {
        _uiState.update { state ->
            val updated = if (slug in state.favorites) state.favorites - slug else state.favorites + slug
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
            _uiState.update { it.copy(detailLoading = true, detailGeoData = null) }
            val detail = repository.loadMountainDetail(slug)
            val geo = repository.loadTrailGeoData(slug)
            val firstTrailId = detail?.summary?.meta?.let {
                MdplContentCatalog.routesForMountain(it).firstOrNull()?.id
            } ?: "utama"
            _uiState.update {
                it.copy(
                    detailLoading = false,
                    activeDetail = detail,
                    detailGeoData = geo,
                    selectedTrailId = firstTrailId
                )
            }
        }
    }

    fun selectTrailForDetail(trailId: String) {
        _uiState.update { it.copy(selectedTrailId = trailId) }
    }

    fun selectMapMountain(slug: String, trailId: String? = null) {
        val defaultTrail = trailId ?: _uiState.value.summaries
            .firstOrNull { it.meta.slug == slug }
            ?.let { MdplContentCatalog.routesForMountain(it.meta).firstOrNull()?.id }
            ?: "utama"
        _uiState.update {
            it.copy(
                selectedMapSlug = slug,
                trackingTrailId = defaultTrail,
                mapLoading = true
            )
        }
        viewModelScope.launch {
            val geo = repository.loadTrailGeoData(slug)
            val detail = repository.loadMountainDetail(slug)
            _uiState.update {
                it.copy(
                    mapGeoData = geo,
                    mapPositions = detail?.positions ?: emptyList(),
                    mapLoading = false
                )
            }
        }
    }

    fun startLiveTracking(slug: String, trailId: String) {
        selectMapMountain(slug, trailId)
        lastTrackPoint = null
        _uiState.update {
            it.copy(
                isTrackingActive = true,
                trackingElapsedSec = 0L,
                trackedDistanceKm = 0.0,
                trackFeedbackMessage = "Live Track aktif (GPS adaptif 12d/15m)"
            )
        }
    }

    fun setTrackingActive(active: Boolean) {
        _uiState.update {
            it.copy(
                isTrackingActive = active,
                trackFeedbackMessage = if (active) {
                    "Live Track aktif (GPS adaptif 12d / 15m)"
                } else {
                    "Live Track dijeda"
                }
            )
        }
    }

    fun finishAndSaveHikeToJournal() {
        val state = _uiState.value
        val active = state.summaries.firstOrNull { it.meta.slug == state.selectedMapSlug } ?: return
        val cal = Calendar.getInstance()
        val monthNames = arrayOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        val monthName = monthNames[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        val roundedKm = Math.round(state.trackedDistanceKm * 10.0) / 10.0

        val newEntry = MonthlyJournalEntry(
            id = "j_${System.currentTimeMillis()}",
            monthName = monthName,
            year = year,
            mountainSlug = active.meta.slug,
            mountainName = "Gunung ${active.meta.name}",
            mdpl = active.meta.mdpl,
            peaksCount = 1,
            totalKm = roundedKm,
            highlightNote = "Durasi ${state.trackingElapsedSec / 60} menit • Jalur ${state.trackingTrailId}"
        )
        val updated = listOf(newEntry) + state.journals
        saveJournalsToPrefs(updated)
        lastTrackPoint = null
        _uiState.update {
            it.copy(
                isTrackingActive = false,
                journals = updated,
                trackFeedbackMessage = "Pendakian ${active.meta.name} tersimpan ke Jurnal $monthName."
            )
        }
    }

    fun createCoupleSummitCard(hikerOne: String, hikerTwo: String, mountainSlug: String) {
        val active = _uiState.value.summaries.firstOrNull { it.meta.slug == mountainSlug }
            ?: _uiState.value.summaries.firstOrNull()
            ?: return
        val route = MdplContentCatalog.routesForMountain(active.meta).firstOrNull()?.name ?: "Jalur Utama"
        val dateLabel = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())
        val card = CoupleSummitCard(
            hikerOne = hikerOne.trim(),
            hikerTwo = hikerTwo.trim(),
            mountainSlug = active.meta.slug,
            mountainName = "Gunung ${active.meta.name}",
            mdpl = active.meta.mdpl,
            dateLabel = dateLabel,
            routeName = route,
            sharedCode = _uiState.value.myPapasanCode
        )
        saveCoupleCardToPrefs(card)
        _uiState.update { it.copy(coupleSummitCard = card) }
    }

    fun selectCctvStation(stationId: String) {
        _uiState.update { it.copy(selectedCctvId = stationId, cctvFeedbackMessage = null) }
    }

    fun submitVisualCctvReport(conditionLabel: String) {
        val station = _uiState.value.cctvStations.firstOrNull { it.id == _uiState.value.selectedCctvId }
            ?: return
        val summary = _uiState.value.summaries.firstOrNull { it.meta.slug == station.mountainSlug } ?: return
        val updatedQueue = syncRepository.enqueueReport(
            mountainId = station.mountainSlug,
            trailId = station.id,
            category = "Kondisi Visual CCTV",
            note = "$conditionLabel — ${station.stationName}",
            latitude = summary.meta.lat,
            longitude = summary.meta.lon,
            mdpl = summary.meta.mdpl,
            compressedBytesSize = 0,
            xpAwarded = 25
        )
        _uiState.update {
            it.copy(
                syncQueue = updatedQueue,
                cctvFeedbackMessage = "Laporan visual masuk antrean (+25 XP Pending)"
            )
        }
    }

    fun claimDailyWeatherQuest() {
        if (_uiState.value.dailyWeatherClaimed) return
        val nextXp = _uiState.value.confirmedXp + 1
        prefs.edit()
            .putInt("confirmed_xp", nextXp)
            .putBoolean("daily_weather_claimed", true)
            .apply()
        _uiState.update {
            it.copy(
                confirmedXp = nextXp,
                dailyWeatherClaimed = true,
                hunterFeedbackMessage = "Cek cuaca hari ini selesai (+1 XP)"
            )
        }
    }

    fun claimStreak7Quest() {
        if (_uiState.value.streak7Claimed) return
        val nextXp = _uiState.value.confirmedXp + 10
        prefs.edit()
            .putInt("confirmed_xp", nextXp)
            .putBoolean("streak_7_claimed", true)
            .apply()
        _uiState.update {
            it.copy(
                confirmedXp = nextXp,
                streak7Claimed = true,
                hunterFeedbackMessage = "Streak 7 hari diklaim (+10 XP)"
            )
        }
    }

    fun claimRewardTier(tier: HunterTier) {
        val state = _uiState.value
        if (tier.id in state.claimedTierIds) {
            _uiState.update { it.copy(hunterFeedbackMessage = "${tier.title} sudah pernah diklaim.") }
            return
        }
        if (state.confirmedXp < tier.requiredXp) {
            _uiState.update {
                it.copy(
                    hunterFeedbackMessage = "Butuh ${tier.requiredXp} XP terverifikasi untuk ${tier.title}."
                )
            }
            return
        }
        if (tier.isPhysicalMerch && state.verifiedTrailReportsCount < 3) {
            _uiState.update {
                it.copy(
                    hunterFeedbackMessage = "Klaim merch fisik butuh min. 3 laporan jalur terverifikasi " +
                        "(${state.verifiedTrailReportsCount}/3). Stempel Papasan saja tidak cukup."
                )
            }
            return
        }

        val updatedClaimed = state.claimedTierIds + tier.id
        prefs.edit().putStringSet("claimed_tier_ids", updatedClaimed).apply()
        _uiState.update {
            it.copy(
                claimedTierIds = updatedClaimed,
                hunterFeedbackMessage = if (tier.isPhysicalMerch) {
                    "${tier.title} diajukan untuk tinjauan manual & pengiriman!"
                } else {
                    "${tier.title} berhasil diaktifkan!"
                }
            )
        }
    }

    fun enqueueTrailReport(
        category: String,
        note: String,
        compressedBytesSize: Int,
        xpReward: Int
    ) {
        val state = _uiState.value
        val activeMountain = state.summaries.firstOrNull { it.meta.slug == state.selectedMapSlug }
        val liveGps = state.liveLocation
        val lat = liveGps?.latitude ?: activeMountain?.meta?.lat ?: 0.0
        val lon = liveGps?.longitude ?: activeMountain?.meta?.lon ?: 0.0
        val mdpl = liveGps?.altitudeM?.takeIf { it > 0 } ?: activeMountain?.meta?.mdpl ?: 0
        val isMock = liveGps?.isMockLocation ?: false

        val updatedQueue = syncRepository.enqueueReport(
            mountainId = state.selectedMapSlug,
            trailId = state.trackingTrailId,
            category = category,
            note = note.ifBlank { "$category di jalur ${activeMountain?.meta?.name ?: state.selectedMapSlug}" },
            latitude = lat,
            longitude = lon,
            mdpl = mdpl,
            compressedBytesSize = compressedBytesSize,
            xpAwarded = xpReward,
            isMockLocation = isMock
        )
        _uiState.update {
            it.copy(
                syncQueue = updatedQueue,
                trackFeedbackMessage = "Tersimpan sebagai Laporan Terbaru • +$xpReward XP (Menunggu Sinyal)"
            )
        }
    }

    fun confirmTrailReport(reportId: String, confirmerHandle: String) {
        val (updated, added) = syncRepository.confirmReport(reportId, confirmerHandle)
        if (!added) {
            _uiState.update {
                it.copy(trackFeedbackMessage = "Pendaki ini sudah mengonfirmasi titik tersebut.")
            }
            return
        }
        val upgraded = updated.firstOrNull { it.id == reportId }
        val msg = if (upgraded?.validationState == ValidationState.COMMUNITY_VERIFIED) {
            "Titik naik status: Terverifikasi Komunitas (${upgraded.confirmationsCount} pendaki)"
        } else {
            "Konfirmasi ditambahkan (${upgraded?.confirmationsCount ?: 1}/2 untuk Terverifikasi Komunitas)"
        }
        _uiState.update {
            it.copy(
                syncQueue = updated,
                trackFeedbackMessage = msg
            )
        }
    }

    fun syncPendingQueueNow() {
        val pendingCount = _uiState.value.syncQueue.count { it.status == SyncStatus.PENDING }
        if (pendingCount == 0) return
        val pendingXpToConfirm = _uiState.value.pendingXp
        val updated = syncRepository.markAllSynced()
        val newConfirmed = _uiState.value.confirmedXp + pendingXpToConfirm
        prefs.edit().putInt("confirmed_xp", newConfirmed).apply()
        _uiState.update {
            it.copy(
                syncQueue = updated,
                confirmedXp = newConfirmed,
                trackFeedbackMessage = "$pendingCount laporan tersinkron • +$pendingXpToConfirm XP terverifikasi"
            )
        }
    }

    fun exchangeStempelPapasan(inputCode: String, partnerHandle: String) {
        val state = _uiState.value
        if (!state.isTrackingActive) {
            _uiState.update {
                it.copy(trackFeedbackMessage = "Aktifkan Live Track di jalur untuk menukar Stempel Papasan.")
            }
            return
        }
        if (state.stempelTodayCount >= 5) {
            _uiState.update {
                it.copy(trackFeedbackMessage = "Batas harian tercapai (maks 5 papasan / +150 XP per hari).")
            }
            return
        }
        val cleanCode = inputCode.trim()
        if (cleanCode.length != 4 || !cleanCode.all { it.isDigit() }) {
            _uiState.update { it.copy(trackFeedbackMessage = "Masukkan 4 digit kode Stempel Papasan.") }
            return
        }
        if (cleanCode == state.myPapasanCode) {
            _uiState.update { it.copy(trackFeedbackMessage = "Tidak bisa menukar kode milik sendiri.") }
            return
        }

        val resolvedHandle = partnerHandle.trim().ifBlank { "@pendaki_$cleanCode" }
        val normalizedHandle = resolvedHandle.lowercase(Locale.US)
        val nowMs = System.currentTimeMillis()
        val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000

        // Anti-farming: 1 unique hiker counts only once per mountain within 30 days
        val duplicateWithin30Days = state.stempels.any { existing ->
            existing.mountainSlug == state.selectedMapSlug &&
                (existing.partnerName.lowercase(Locale.US) == normalizedHandle || existing.code == cleanCode) &&
                (nowMs - existing.createdAtEpochMs) < thirtyDaysMs
        }
        if (duplicateWithin30Days) {
            _uiState.update {
                it.copy(
                    trackFeedbackMessage = "Anti-farming: $resolvedHandle sudah tercatat di gunung ini dalam 30 hari terakhir."
                )
            }
            return
        }

        val activeMountain = state.summaries.firstOrNull { it.meta.slug == state.selectedMapSlug }
        val timeLabel = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        val newStamp = StempelPapasan(
            id = "st_${System.currentTimeMillis()}",
            code = cleanCode,
            partnerName = resolvedHandle,
            mountainSlug = state.selectedMapSlug,
            mountainName = "Gunung ${activeMountain?.meta?.name ?: state.selectedMapSlug}",
            mdpl = activeMountain?.meta?.mdpl ?: 0,
            xpEarned = 30,
            timestampLabel = "On-Trail • $timeLabel",
            createdAtEpochMs = nowMs
        )
        val updatedStempels = listOf(newStamp) + state.stempels
        saveStempelsToPrefs(updatedStempels)
        val newConfirmed = state.confirmedXp + 30
        prefs.edit().putInt("confirmed_xp", newConfirmed).apply()
        _uiState.update {
            it.copy(
                stempels = updatedStempels,
                stempelTodayCount = countTodayStempels(updatedStempels),
                confirmedXp = newConfirmed,
                trackFeedbackMessage = "Stempel Papasan berhasil! +30 XP (${countTodayStempels(updatedStempels)}/5 hari ini)"
            )
        }
    }

    fun clearFeedbackMessages() {
        _uiState.update {
            it.copy(
                cctvFeedbackMessage = null,
                hunterFeedbackMessage = null,
                trackFeedbackMessage = null
            )
        }
    }

    fun retry() = loadInitialData()

    private fun countTodayStempels(list: List<StempelPapasan>): Int {
        val todayCal = Calendar.getInstance()
        val year = todayCal.get(Calendar.YEAR)
        val day = todayCal.get(Calendar.DAY_OF_YEAR)
        return list.count { s ->
            val c = Calendar.getInstance().apply { timeInMillis = s.createdAtEpochMs }
            c.get(Calendar.YEAR) == year && c.get(Calendar.DAY_OF_YEAR) == day
        }
    }

    private fun saveJournalsToPrefs(items: List<MonthlyJournalEntry>) {
        val arr = JSONArray()
        items.forEach { j ->
            arr.put(
                JSONObject().apply {
                    put("id", j.id)
                    put("monthName", j.monthName)
                    put("year", j.year)
                    put("mountainSlug", j.mountainSlug)
                    put("mountainName", j.mountainName)
                    put("mdpl", j.mdpl)
                    put("peaksCount", j.peaksCount)
                    put("totalKm", j.totalKm)
                    put("highlightNote", j.highlightNote)
                }
            )
        }
        prefs.edit().putString("real_journals", arr.toString()).apply()
    }

    private fun loadJournalsFromPrefs(): List<MonthlyJournalEntry> {
        val raw = prefs.getString("real_journals", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                MonthlyJournalEntry(
                    id = o.optString("id"),
                    monthName = o.optString("monthName"),
                    year = o.optInt("year"),
                    mountainSlug = o.optString("mountainSlug"),
                    mountainName = o.optString("mountainName"),
                    mdpl = o.optInt("mdpl"),
                    peaksCount = o.optInt("peaksCount"),
                    totalKm = o.optDouble("totalKm"),
                    highlightNote = o.optString("highlightNote")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveStempelsToPrefs(items: List<StempelPapasan>) {
        val arr = JSONArray()
        items.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("code", s.code)
                    put("partnerName", s.partnerName)
                    put("mountainSlug", s.mountainSlug)
                    put("mountainName", s.mountainName)
                    put("mdpl", s.mdpl)
                    put("xpEarned", s.xpEarned)
                    put("timestampLabel", s.timestampLabel)
                    put("createdAtEpochMs", s.createdAtEpochMs)
                }
            )
        }
        prefs.edit().putString("real_stempels", arr.toString()).apply()
    }

    private fun loadStempelsFromPrefs(): List<StempelPapasan> {
        val raw = prefs.getString("real_stempels", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                StempelPapasan(
                    id = o.optString("id"),
                    code = o.optString("code"),
                    partnerName = o.optString("partnerName"),
                    mountainSlug = o.optString("mountainSlug"),
                    mountainName = o.optString("mountainName"),
                    mdpl = o.optInt("mdpl"),
                    xpEarned = o.optInt("xpEarned"),
                    timestampLabel = o.optString("timestampLabel"),
                    createdAtEpochMs = o.optLong("createdAtEpochMs")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveCoupleCardToPrefs(card: CoupleSummitCard) {
        val obj = JSONObject().apply {
            put("hikerOne", card.hikerOne)
            put("hikerTwo", card.hikerTwo)
            put("mountainSlug", card.mountainSlug)
            put("mountainName", card.mountainName)
            put("mdpl", card.mdpl)
            put("dateLabel", card.dateLabel)
            put("routeName", card.routeName)
            put("sharedCode", card.sharedCode)
        }
        prefs.edit().putString("real_couple_card", obj.toString()).apply()
    }

    private fun loadCoupleCardFromPrefs(): CoupleSummitCard? {
        val raw = prefs.getString("real_couple_card", null) ?: return null
        return try {
            val o = JSONObject(raw)
            CoupleSummitCard(
                hikerOne = o.optString("hikerOne"),
                hikerTwo = o.optString("hikerTwo"),
                mountainSlug = o.optString("mountainSlug"),
                mountainName = o.optString("mountainName"),
                mdpl = o.optInt("mdpl"),
                dateLabel = o.optString("dateLabel"),
                routeName = o.optString("routeName"),
                sharedCode = o.optString("sharedCode")
            )
        } catch (_: Exception) {
            null
        }
    }
}
