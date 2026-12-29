package com.example.mdplpluse.data.catalog

import com.example.mdplpluse.data.model.CctvStation
import com.example.mdplpluse.data.model.CoupleSummitCard
import com.example.mdplpluse.data.model.HunterQuest
import com.example.mdplpluse.data.model.HunterTier
import com.example.mdplpluse.data.model.MonthlyJournalEntry
import com.example.mdplpluse.data.model.MountainMeta
import com.example.mdplpluse.data.model.RewardKind
import com.example.mdplpluse.data.model.StempelPapasan
import com.example.mdplpluse.data.model.TrailRouteOption
import com.example.mdplpluse.data.model.TrailStatus
import kotlin.math.roundToInt

object MdplContentCatalog {

    fun routesForMountain(meta: MountainMeta): List<TrailRouteOption> {
        val custom: List<TrailRouteOption>? = when (meta.slug) {
            "merbabu" -> listOf(
                TrailRouteOption("selo", "Jalur Selo", 11.4, 6.5, 1325, "Menengah", TrailStatus.DIBUKA, "TNGM Booking Resmi", "https://tngunungmerbabu.org"),
                TrailRouteOption("suwanting", "Jalur Suwanting", 10.2, 7.0, 1480, "Menantang", TrailStatus.DIBUKA, "TNGM Booking Resmi", "https://tngunungmerbabu.org"),
                TrailRouteOption("wekas", "Jalur Wekas", 8.8, 5.0, 1180, "Menengah", TrailStatus.DIBUKA, "TNGM Booking Resmi", "https://tngunungmerbabu.org"),
                TrailRouteOption("thekelan", "Jalur Thekelan", 12.6, 7.5, 1510, "Menantang", TrailStatus.DITUTUP, "TNGM Booking Resmi", "https://tngunungmerbabu.org")
            )
            "semeru" -> listOf(
                TrailRouteOption("ranupani", "Jalur Ranu Pani", 34.0, 18.0, 1570, "Ekstrem", TrailStatus.DIBUKA, "Bromo Tengger Semeru", "https://bookingsemeru.bromotenggersemeru.org"),
                TrailRouteOption("kalimati_batas", "Batas Kalimati (Rekomendasi PVMBG)", 26.4, 12.0, 960, "Menantang", TrailStatus.DIBUKA, "Bromo Tengger Semeru", "https://bookingsemeru.bromotenggersemeru.org")
            )
            "rinjani" -> listOf(
                TrailRouteOption("sembalun", "Jalur Sembalun", 24.5, 14.0, 2570, "Ekstrem", TrailStatus.DIBUKA, "eRinjani TNGR", "https://erinjani.id"),
                TrailRouteOption("senaru", "Jalur Senaru", 22.0, 13.5, 2050, "Menantang", TrailStatus.DIBUKA, "eRinjani TNGR", "https://erinjani.id"),
                TrailRouteOption("torean", "Jalur Torean", 26.2, 15.0, 2120, "Ekstrem", TrailStatus.DIBUKA, "eRinjani TNGR", "https://erinjani.id")
            )
            "gede" -> listOf(
                TrailRouteOption("cibodas", "Jalur Cibodas", 18.4, 8.5, 1620, "Menengah", TrailStatus.DIBUKA, "SIMAKSI TNGGP", "https://booking.gedepangrango.org"),
                TrailRouteOption("putri", "Jalur Gunung Putri", 14.8, 7.0, 1480, "Menantang", TrailStatus.DIBUKA, "SIMAKSI TNGGP", "https://booking.gedepangrango.org"),
                TrailRouteOption("selabintana", "Jalur Selabintana", 21.6, 10.5, 1850, "Ekstrem", TrailStatus.DITUTUP, "SIMAKSI TNGGP", "https://booking.gedepangrango.org")
            )
            "prau" -> listOf(
                TrailRouteOption("patakbanteng", "Jalur Patak Banteng", 5.8, 3.0, 690, "Pemula", TrailStatus.DIBUKA, "Tiket Basecamp Resmi", "https://gunungprau.id"),
                TrailRouteOption("dieng", "Jalur Dieng Kulon", 7.2, 3.5, 620, "Pemula", TrailStatus.DIBUKA, "Tiket Basecamp Resmi", "https://gunungprau.id"),
                TrailRouteOption("dwarawati", "Jalur Dwarawati", 6.4, 3.2, 650, "Pemula", TrailStatus.DIBUKA, "Tiket Basecamp Resmi", "https://gunungprau.id")
            )
            "ciremai" -> listOf(
                TrailRouteOption("palutungan", "Jalur Palutungan", 17.6, 9.0, 1940, "Menantang", TrailStatus.DIBUKA, "Booking TNGC", "https://tngciremai.menlhk.go.id"),
                TrailRouteOption("apuy", "Jalur Apuy", 15.2, 8.0, 1780, "Menantang", TrailStatus.DIBUKA, "Booking TNGC", "https://tngciremai.menlhk.go.id"),
                TrailRouteOption("linggarjati", "Jalur Linggarjati", 16.4, 10.5, 2410, "Ekstrem", TrailStatus.DIBUKA, "Booking TNGC", "https://tngciremai.menlhk.go.id")
            )
            "lawu" -> listOf(
                TrailRouteOption("cemoro_sewu", "Jalur Cemoro Sewu", 13.0, 7.0, 1445, "Menengah", TrailStatus.DIBUKA, "Registrasi Basecamp Lawu", "https://perhutani.co.id"),
                TrailRouteOption("cemoro_kandang", "Jalur Cemoro Kandang", 15.4, 7.5, 1410, "Menengah", TrailStatus.DIBUKA, "Registrasi Basecamp Lawu", "https://perhutani.co.id"),
                TrailRouteOption("cetho", "Jalur Candi Cetho", 18.2, 9.0, 1820, "Menantang", TrailStatus.DIBUKA, "Registrasi Basecamp Lawu", "https://perhutani.co.id")
            )
            else -> null
        }

        if (custom != null) return custom

        val gain = (meta.mdpl * 0.42).roundToInt().coerceAtLeast(520)
        val dist = ((gain / 120.0) * 1.1).coerceIn(4.2, 22.0)
        val hours = (dist * 0.58).coerceIn(2.4, 12.5)
        val diff = when {
            meta.mdpl >= 3200 -> "Ekstrem"
            meta.mdpl >= 2500 -> "Menantang"
            else -> "Menengah"
        }
        return listOf(
            TrailRouteOption(
                id = "${meta.slug}_utama",
                name = "Jalur Utama ${meta.name}",
                distanceKm = (dist * 10).roundToInt() / 10.0,
                durationHours = (hours * 10).roundToInt() / 10.0,
                elevationGainM = gain,
                difficulty = diff,
                status = TrailStatus.DIBUKA,
                officialBookingName = "Registrasi Basecamp ${meta.name}",
                officialBookingUrl = "https://www.google.com/search?q=booking+resmi+gunung+${meta.slug}"
            ),
            TrailRouteOption(
                id = "${meta.slug}_alternatif",
                name = "Jalur Punggungan Timur",
                distanceKm = ((dist * 1.15) * 10).roundToInt() / 10.0,
                durationHours = ((hours * 1.2) * 10).roundToInt() / 10.0,
                elevationGainM = (gain * 1.08).roundToInt(),
                difficulty = if (meta.mdpl >= 2800) "Ekstrem" else "Menantang",
                status = TrailStatus.DIBUKA,
                officialBookingName = "Registrasi Basecamp ${meta.name}",
                officialBookingUrl = "https://www.google.com/search?q=booking+resmi+gunung+${meta.slug}"
            )
        )
    }

    val cctvStations: List<CctvStation> = listOf(
        CctvStation(
            id = "cctv_merbabu_selo",
            mountainSlug = "merbabu",
            mountainName = "Gunung Merbabu",
            stationName = "Pos Pantau Selo — Sektor Utara",
            cameraLabel = "Selo Cam 01",
            agency = "BMKG Stasiun Klimatologi",
            elevationM = 1860,
            visibilityNote = "Sabana 1 & Kawah Terlihat Jelas",
            windNote = "14 km/j Barat Daya"
        ),
        CctvStation(
            id = "cctv_semeru_sawur",
            mountainSlug = "semeru",
            mountainName = "Gunung Semeru",
            stationName = "Pos Pengamatan Gunung Sawur",
            cameraLabel = "Sawur Thermal 02",
            agency = "PVMBG KESDM",
            elevationM = 1150,
            visibilityNote = "Puncak Mahameru Tertutup Awan Tipis",
            windNote = "22 km/j Timur"
        ),
        CctvStation(
            id = "cctv_rinjani_sembalun",
            mountainSlug = "rinjani",
            mountainName = "Gunung Rinjani",
            stationName = "Stasiun Sembalun Lawang",
            cameraLabel = "Sembalun Ridge 01",
            agency = "BMKG NTB",
            elevationM = 1220,
            visibilityNote = "Plawangan Terpantau Cerah Berawan",
            windNote = "19 km/j Tenggara"
        ),
        CctvStation(
            id = "cctv_ijen_kawah",
            mountainSlug = "ijen",
            mountainName = "Gunung Ijen",
            stationName = "Pos Pengamatan Paltuding",
            cameraLabel = "Kawah Cam 03",
            agency = "PVMBG Banyuwangi",
            elevationM = 1850,
            visibilityNote = "Asap Solfatara Tipis Mengarah Barat",
            windNote = "16 km/j Timur"
        ),
        CctvStation(
            id = "cctv_gede_cibodas",
            mountainSlug = "gede",
            mountainName = "Gunung Gede",
            stationName = "Pos Pangamatan Putri / Cibodas",
            cameraLabel = "Kawah Ratu 01",
            agency = "PVMBG & TNGGP",
            elevationM = 1480,
            visibilityNote = "Kabut Orgrafis di Atas 2.400 MDPL",
            windNote = "12 km/j Barat"
        ),
        CctvStation(
            id = "cctv_slamet_gambuhan",
            mountainSlug = "slamet",
            mountainName = "Gunung Slamet",
            stationName = "Pos Pengamatan Gambuhan",
            cameraLabel = "Gambuhan Peak 01",
            agency = "PVMBG Pemalang",
            elevationM = 1320,
            visibilityNote = "Visual Puncak Jelas Hingga Sore",
            windNote = "18 km/j Selatan"
        )
    )

    // Bottom-to-top Freebuff-style winding trail tiers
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

    val defaultMonthlyJournals: List<MonthlyJournalEntry> = listOf(
        MonthlyJournalEntry(
            id = "j_mei",
            monthName = "Mei",
            year = 2026,
            mountainSlug = "merbabu",
            mountainName = "Gunung Merbabu",
            mdpl = 3145,
            peaksCount = 2,
            totalKm = 21.8,
            highlightNote = "Sabana Selo cerah 11°C, sunrises Kenteng Songo tanpa kabut."
        ),
        MonthlyJournalEntry(
            id = "j_april",
            monthName = "April",
            year = 2026,
            mountainSlug = "prau",
            mountainName = "Gunung Prau",
            mdpl = 2590,
            peaksCount = 3,
            totalKm = 18.4,
            highlightNote = "Golden sunrise Dieng bersama 2 papasan hiker di Pos 3."
        ),
        MonthlyJournalEntry(
            id = "j_maret",
            monthName = "Maret",
            year = 2026,
            mountainSlug = "semeru",
            mountainName = "Gunung Semeru",
            mdpl = 3676,
            peaksCount = 1,
            totalKm = 26.4,
            highlightNote = "Ranu Kumbolo 8°C dini hari, trek tercatat rapi via Live Track."
        )
    )

    val defaultCoupleSummitCard = CoupleSummitCard(
        hikerOne = "Raka Pratama",
        hikerTwo = "Nadia Putri",
        mountainSlug = "merbabu",
        mountainName = "Gunung Merbabu",
        mdpl = 3145,
        dateLabel = "17 Mei 2026",
        routeName = "Via Selo",
        sharedCode = "4829"
    )

    val defaultStempels: List<StempelPapasan> = listOf(
        StempelPapasan(
            id = "st_1",
            code = "4829",
            partnerName = "@nadiaputri",
            mountainSlug = "merbabu",
            mountainName = "Gunung Merbabu",
            mdpl = 3145,
            xpEarned = 30,
            timestampLabel = "Pos 3 • 05:40",
            createdAtEpochMs = System.currentTimeMillis() - 3L * 24 * 60 * 60 * 1000
        ),
        StempelPapasan(
            id = "st_2",
            code = "1904",
            partnerName = "@dimas_trail",
            mountainSlug = "prau",
            mountainName = "Gunung Prau",
            mdpl = 2590,
            xpEarned = 30,
            timestampLabel = "Sunrise Camp • 04:55",
            createdAtEpochMs = System.currentTimeMillis() - 12L * 24 * 60 * 60 * 1000
        ),
        StempelPapasan(
            id = "st_3",
            code = "7731",
            partnerName = "@ariel_mdpl",
            mountainSlug = "gede",
            mountainName = "Gunung Gede",
            mdpl = 2958,
            xpEarned = 30,
            timestampLabel = "Kandang Badak • 14:20",
            createdAtEpochMs = System.currentTimeMillis() - 21L * 24 * 60 * 60 * 1000
        )
    )
}
