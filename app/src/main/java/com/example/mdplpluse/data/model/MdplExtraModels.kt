package com.example.mdplpluse.data.model

object FeatureFlags {
    const val ENABLE_RENTAL_MODULE = false
}

enum class TrailStatus(val label: String) {
    DIBUKA("DIBUKA"),
    DITUTUP("DITUTUP")
}

data class TrailRouteOption(
    val id: String,
    val name: String,
    val distanceKm: Double,
    val durationHours: Double,
    val elevationGainM: Int,
    val difficulty: String,
    val status: TrailStatus,
    val officialBookingName: String,
    val officialBookingUrl: String
)

data class CctvStation(
    val id: String,
    val mountainSlug: String,
    val mountainName: String,
    val stationName: String,
    val cameraLabel: String,
    val agency: String,
    val elevationM: Int,
    val visibilityNote: String,
    val windNote: String
)

enum class RewardKind {
    DIGITAL,
    MERCH_SLAYER,
    MERCH_JACKET,
    MERCH_PATCH
}

data class HunterTier(
    val id: String,
    val title: String,
    val subtitle: String,
    val requiredXp: Int,
    val kind: RewardKind
) {
    val isPhysicalMerch: Boolean
        get() = kind == RewardKind.MERCH_PATCH ||
            kind == RewardKind.MERCH_SLAYER ||
            kind == RewardKind.MERCH_JACKET
}

data class HunterQuest(
    val id: String,
    val title: String,
    val subtitle: String,
    val xpReward: Int,
    val isDailyLight: Boolean,
    val categoryTag: String
)

data class StempelPapasan(
    val id: String,
    val code: String,
    val partnerName: String,
    val mountainSlug: String,
    val mountainName: String,
    val mdpl: Int,
    val xpEarned: Int,
    val timestampLabel: String,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

data class MonthlyJournalEntry(
    val id: String,
    val monthName: String,
    val year: Int,
    val mountainSlug: String,
    val mountainName: String,
    val mdpl: Int,
    val peaksCount: Int,
    val totalKm: Double,
    val highlightNote: String
)

data class CoupleSummitCard(
    val hikerOne: String,
    val hikerTwo: String,
    val mountainSlug: String,
    val mountainName: String,
    val mdpl: Int,
    val dateLabel: String,
    val routeName: String,
    val sharedCode: String
)
