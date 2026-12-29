package com.example.mdplpluse.data.catalog

import com.example.mdplpluse.data.model.CctvStation
import com.example.mdplpluse.data.model.HunterQuest
import com.example.mdplpluse.data.model.HunterTier
import com.example.mdplpluse.data.model.MountainMeta
import com.example.mdplpluse.data.model.RewardKind
import com.example.mdplpluse.data.model.TrailRouteOption
import com.example.mdplpluse.data.model.TrailStatus

/**
 * Strictly real-data catalog:
 * - Zero fake user journals, zero fake couple cards, zero fake stamps, zero fake live CCTV feeds.
 * - Keeps official national-park booking portal URLs and app-defined Pos Hunter reward tier rules.
 */
object MdplContentCatalog {

    /**
     * Verified official booking portals (distance/duration intentionally 0.0 when not backed by
     * official agency stats — UI reads real trail geometry distance from jalur.geojson instead).
     */
    fun routesForMountain(meta: MountainMeta): List<TrailRouteOption> {
        return when (meta.slug) {
            "merbabu" -> listOf(
                TrailRouteOption("selo", "Jalur Selo", 0.0, 0.0, 0, "Resmi TNGM", TrailStatus.DIBUKA, "TNGM Booking Resmi", "https://tngunungmerbabu.org"),
                TrailRouteOption("suwanting", "Jalur Suwanting", 0.0, 0.0, 0, "Resmi TNGM", TrailStatus.DIBUKA, "TNGM Booking Resmi", "https://tngunungmerbabu.org"),
                TrailRouteOption("wekas", "Jalur Wekas", 0.0, 0.0, 0, "Resmi TNGM", TrailStatus.DIBUKA, "TNGM Booking Resmi", "https://tngunungmerbabu.org"),
                TrailRouteOption("thekelan", "Jalur Thekelan", 0.0, 0.0, 0, "Resmi TNGM", TrailStatus.DIBUKA, "TNGM Booking Resmi", "https://tngunungmerbabu.org")
            )
            "semeru" -> listOf(
                TrailRouteOption("ranupani", "Jalur Ranu Pani", 0.0, 0.0, 0, "Resmi TNBTS", TrailStatus.DIBUKA, "Booking Semeru TNBTS", "https://bookingsemeru.bromotenggersemeru.org")
            )
            "rinjani" -> listOf(
                TrailRouteOption("sembalun", "Jalur Sembalun", 0.0, 0.0, 0, "Resmi TNGR", TrailStatus.DIBUKA, "eRinjani TNGR", "https://erinjani.id"),
                TrailRouteOption("senaru", "Jalur Senaru", 0.0, 0.0, 0, "Resmi TNGR", TrailStatus.DIBUKA, "eRinjani TNGR", "https://erinjani.id"),
                TrailRouteOption("torean", "Jalur Torean", 0.0, 0.0, 0, "Resmi TNGR", TrailStatus.DIBUKA, "eRinjani TNGR", "https://erinjani.id")
            )
            "gede" -> listOf(
                TrailRouteOption("cibodas", "Jalur Cibodas", 0.0, 0.0, 0, "Resmi TNGGP", TrailStatus.DIBUKA, "SIMAKSI TNGGP", "https://booking.gedepangrango.org"),
                TrailRouteOption("putri", "Jalur Gunung Putri", 0.0, 0.0, 0, "Resmi TNGGP", TrailStatus.DIBUKA, "SIMAKSI TNGGP", "https://booking.gedepangrango.org"),
                TrailRouteOption("selabintana", "Jalur Selabintana", 0.0, 0.0, 0, "Resmi TNGGP", TrailStatus.DIBUKA, "SIMAKSI TNGGP", "https://booking.gedepangrango.org")
            )
            "ciremai" -> listOf(
                TrailRouteOption("palutungan", "Jalur Palutungan", 0.0, 0.0, 0, "Resmi TNGC", TrailStatus.DIBUKA, "Booking TNGC", "https://tngciremai.menlhk.go.id"),
                TrailRouteOption("apuy", "Jalur Apuy", 0.0, 0.0, 0, "Resmi TNGC", TrailStatus.DIBUKA, "Booking TNGC", "https://tngciremai.menlhk.go.id"),
                TrailRouteOption("linggarjati", "Jalur Linggarjati", 0.0, 0.0, 0, "Resmi TNGC", TrailStatus.DIBUKA, "Booking TNGC", "https://tngciremai.menlhk.go.id")
            )
            else -> listOf(
                TrailRouteOption(
                    id = "${meta.slug}_utama",
                    name = "Jalur Utama ${meta.name}",
                    distanceKm = 0.0,
                    durationHours = 0.0,
                    elevationGainM = 0,
                    difficulty = "Data OSM",
                    status = TrailStatus.DIBUKA,
                    officialBookingName = "Cari Registrasi Resmi ${meta.name}",
                    officialBookingUrl = "https://www.google.com/search?q=booking+resmi+gunung+${meta.slug}"
                )
            )
        }
    }

    /**
     * Only include stations with a verified live streamUrl.
     * Currently empty until official agency stream endpoints are connected.
     */
    val cctvStations: List<CctvStation> = emptyList()

    // App-defined Pos Hunter reward tier rules (zero fake user progress)
    val hunterTiers: List<HunterTier> = listOf(
        HunterTier("tier_1", "Custom Theme", "Tema gelap & aksen jalur eksklusif", 250, RewardKind.DIGITAL),
        HunterTier("tier_2", "Scout Badge", "Lencana Pos Hunter terverifikasi", 750, RewardKind.DIGITAL),
        HunterTier("tier_3", "Offline Map Unlock", "Unduh semua 30 jalur topo offline", 2000, RewardKind.DIGITAL),
        HunterTier("tier_4", "Partner Voucher", "Diskon sewa gear & basecamp 20%", 5000, RewardKind.DIGITAL),
        HunterTier("tier_5", "Patch & Sticker Pack", "Koleksi patch bordir MDPL Pluse+", 12500, RewardKind.MERCH_PATCH),
        HunterTier("tier_6", "Official Slayer MDPL Pluse+", "Slayer lapangan edisi Forest & Orange", 30000, RewardKind.MERCH_SLAYER),
        HunterTier("tier_7", "Official Mountain Jacket", "Jaket windproof pendakian eksklusif", 75000, RewardKind.MERCH_JACKET)
    )

    val dailyQuests: List<HunterQuest> = listOf(
        HunterQuest("dq_weather", "Cek cuaca hari ini", "Buka prakiraan per pos gunung", 1, true, "Harian"),
        HunterQuest("dq_streak", "Streak 7 hari", "Pantau kondisi puncak berturut-turut", 10, true, "Streak")
    )

    val trailDataQuests: List<HunterQuest> = listOf(
        HunterQuest("tq_pos", "Data Pos", "Catat elevasi & kondisi shelter pos", 120, false, "Data Pos"),
        HunterQuest("tq_water", "Sumber Air", "Verifikasi debit mata air di jalur", 80, false, "Sumber Air"),
        HunterQuest("tq_signal", "Tes Sinyal", "Laporkan bar sinyal operator di pos", 50, false, "Tes Sinyal"),
        HunterQuest("tq_camp", "Spot Camp", "Laporkan kapasitas tenda & angin", 100, false, "Spot Camp"),
        HunterQuest("tq_track", "Rekam Jalur", "Simpan jejak GPX aktif hingga puncak", 150, false, "Rekam Jalur")
    )
}
