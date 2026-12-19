package com.example.data.catalog

import com.example.data.model.CityNode
import com.example.data.model.ContractEntity
import com.example.data.model.DriverEntity
import com.example.data.model.EventChoice
import com.example.data.model.RoadEventType
import com.example.data.model.TruckBodyType
import com.example.data.model.TruckSpec
import kotlin.math.roundToInt
import kotlin.random.Random

object NusantaraCatalog {
    const val FUEL_PRICE_PER_LITER = 6_800L // Harga Solar subsidi/industri simulasi
    const val WASH_TRUCK_COST = 55_000L // Biaya cuci truk di doorsmeer

    // Leasing / Kredit Truk constants
    const val LOAN_DP_RATE = 0.30
    const val LOAN_FEE_RATE = 0.12
    const val LOAN_INSTALLMENTS = 6
    const val MAX_ACTIVE_LOANS = 2

    val cities: List<CityNode> = listOf(
        // Sumatera
        CityNode("BTJ", "Banda Aceh", "BTJ", "Sumatera", 0.09f, 0.17f, 180),
        CityNode("MDN", "Medan", "MDN", "Sumatera", 0.14f, 0.27f, 120),
        CityNode("PKU", "Pekanbaru", "PKU", "Sumatera", 0.20f, 0.39f, 100),
        CityNode("PDG", "Padang", "PDG", "Sumatera", 0.17f, 0.49f, 90),
        CityNode("PLB", "Palembang", "PLB", "Sumatera", 0.26f, 0.57f, 60),
        CityNode("BKL", "Lampung", "LPG", "Sumatera", 0.30f, 0.67f, 0),
        // Jawa
        CityNode("JKT", "Jakarta", "JKT", "Jawa", 0.34f, 0.72f, 0),
        CityNode("CRB", "Cirebon", "CRB", "Jawa", 0.39f, 0.72f, 0),
        CityNode("BDG", "Bandung", "BDG", "Jawa", 0.38f, 0.77f, 0),
        CityNode("SMG", "Semarang", "SMG", "Jawa", 0.44f, 0.74f, 0),
        CityNode("SOC", "Solo", "SOC", "Jawa", 0.46f, 0.78f, 0),
        CityNode("YGY", "Yogyakarta", "YGY", "Jawa", 0.44f, 0.81f, 0),
        CityNode("SBY", "Surabaya", "SBY", "Jawa", 0.52f, 0.76f, 0),
        CityNode("MLG", "Malang", "MLG", "Jawa", 0.52f, 0.82f, 0),
        CityNode("BWX", "Banyuwangi", "BWX", "Jawa", 0.56f, 0.80f, 20),
        // Bali & Nusa Tenggara
        CityNode("DPS", "Denpasar", "DPS", "Bali", 0.60f, 0.80f, 40),
        CityNode("LOP", "Mataram", "LOP", "Nusa Tenggara", 0.65f, 0.82f, 110),
        CityNode("KOE", "Kupang", "KOE", "Nusa Tenggara", 0.74f, 0.84f, 210),
        // Kalimantan
        CityNode("PTK", "Pontianak", "PTK", "Kalimantan", 0.42f, 0.43f, 150),
        CityNode("BJM", "Banjarmasin", "BJM", "Kalimantan", 0.55f, 0.55f, 180),
        CityNode("BPN", "Balikpapan", "BPN", "Kalimantan", 0.60f, 0.44f, 220),
        CityNode("SMD", "Samarinda", "SMD", "Kalimantan", 0.62f, 0.36f, 240),
        // Sulawesi
        CityNode("MKS", "Makassar", "MKS", "Sulawesi", 0.67f, 0.62f, 170),
        CityNode("PLW", "Palu", "PLW", "Sulawesi", 0.68f, 0.49f, 230),
        CityNode("MDC", "Manado", "MDC", "Sulawesi", 0.74f, 0.37f, 260),
        // Maluku & Papua (Tol Laut)
        CityNode("AMQ", "Ambon", "AMQ", "Maluku", 0.82f, 0.59f, 300),
        CityNode("DJJ", "Jayapura", "DJJ", "Papua", 0.94f, 0.57f, 360),
    )

    val cityById: Map<String, CityNode> = cities.associateBy { it.id }

    // Visual road/ferry links drawn on the Nusantara Map
    val corridors: List<Pair<String, String>> = listOf(
        "BTJ" to "MDN",
        "MDN" to "PKU",
        "MDN" to "PDG",
        "PKU" to "PLB",
        "PDG" to "PLB",
        "PLB" to "BKL",
        "BKL" to "JKT",
        "JKT" to "CRB",
        "JKT" to "BDG",
        "CRB" to "SMG",
        "BDG" to "YGY",
        "SMG" to "SOC",
        "SOC" to "SBY",
        "SMG" to "YGY",
        "YGY" to "MLG",
        "SBY" to "MLG",
        "SBY" to "BWX",
        "BWX" to "DPS",
        "DPS" to "LOP",
        "LOP" to "KOE",
        "JKT" to "PTK",
        "PTK" to "BJM",
        "BJM" to "BPN",
        "BPN" to "SMD",
        "SBY" to "BJM",
        "SBY" to "MKS",
        "BPN" to "PLW",
        "MKS" to "PLW",
        "PLW" to "MDC",
        "MKS" to "AMQ",
        "AMQ" to "DJJ",
        "KOE" to "AMQ",
    )

    val truckCatalog: List<TruckSpec> = listOf(
        TruckSpec(
            catalogId = "colt_bekas",
            modelName = "Colt Diesel 100PS",
            classLabel = "Lokal • Bekas",
            bodyType = TruckBodyType.BAK_KAYU,
            capacityTon = 4.0,
            maxFuelLiters = 85.0,
            baseSpeedKmh = 54.0,
            fuelBurnPer100Km = 13.5,
            price = 22_000_000L,
            minReputation = 0,
            colorHex = 0xFFD9820B,
            description = "Armada legendaris andalan merintis usaha dari jalur Pantura.",
        ),
        TruckSpec(
            catalogId = "canter_kayu",
            modelName = "Canter FE74 Bak Kayu",
            classLabel = "Lokal • Favorit",
            bodyType = TruckBodyType.BAK_KAYU,
            capacityTon = 6.5,
            maxFuelLiters = 100.0,
            baseSpeedKmh = 62.0,
            fuelBurnPer100Km = 14.8,
            price = 36_000_000L,
            minReputation = 0,
            colorHex = 0xFFEAB308,
            description = "Lincah di tanjakan & kuat angkut hasil bumi antar-kota.",
        ),
        TruckSpec(
            catalogId = "giga_box",
            modelName = "Elf Giga Box",
            classLabel = "Regional • Tertutup",
            bodyType = TruckBodyType.BOX,
            capacityTon = 8.5,
            maxFuelLiters = 135.0,
            baseSpeedKmh = 68.0,
            fuelBurnPer100Km = 17.0,
            price = 64_000_000L,
            minReputation = 60,
            colorHex = 0xFFF1F5F9,
            description = "Muatan elektronik & sembako aman terlindung dari hujan deras.",
        ),
        TruckSpec(
            catalogId = "hino_ranger",
            modelName = "Hino Ranger Engkel",
            classLabel = "Regional • Berat",
            bodyType = TruckBodyType.BOX,
            capacityTon = 12.5,
            maxFuelLiters = 190.0,
            baseSpeedKmh = 72.0,
            fuelBurnPer100Km = 21.5,
            price = 112_000_000L,
            minReputation = 140,
            colorHex = 0xFF15803D,
            description = "Mesin bandel tahan panas untuk rute Jawa–Bali & Lintas Sumatera.",
        ),
        TruckSpec(
            catalogId = "fuso_wingbox",
            modelName = "Fuso Tronton Wingbox",
            classLabel = "Nasional • Kargo",
            bodyType = TruckBodyType.WINGBOX,
            capacityTon = 18.0,
            maxFuelLiters = 260.0,
            baseSpeedKmh = 76.0,
            fuelBurnPer100Km = 26.0,
            price = 185_000_000L,
            minReputation = 260,
            colorHex = 0xFFB91C1C,
            description = "Bongkar muat cepat dengan kapasitas besar untuk kontrak pabrik.",
        ),
        TruckSpec(
            catalogId = "actros_trailer",
            modelName = "Actros Trailer Nusantara",
            classLabel = "Nasional • Flagship",
            bodyType = TruckBodyType.TRAILER,
            capacityTon = 28.0,
            maxFuelLiters = 360.0,
            baseSpeedKmh = 82.0,
            fuelBurnPer100Km = 31.0,
            price = 295_000_000L,
            minReputation = 420,
            colorHex = 0xFF0F766E,
            description = "Raja jalur lintas pulau dengan tangki jumbo & kabin nyaman.",
        ),
    )

    val starterDriver: DriverEntity = DriverEntity(
        name = "Pak Budi Santoso",
        originCity = "Surabaya",
        staminaPct = 96.0,
        skillLevel = 2,
        cautionLevel = 2,
        dailyWage = 180_000L,
        hired = true,
        hireCost = 0L,
    )

    val candidateDrivers: List<DriverEntity> = listOf(
        DriverEntity(
            name = "Mas Hendra Wijaya",
            originCity = "Semarang",
            staminaPct = 100.0,
            skillLevel = 2,
            cautionLevel = 1,
            dailyWage = 200_000L,
            hired = false,
            hireCost = 2_800_000L,
        ),
        DriverEntity(
            name = "Kang Asep Suryana",
            originCity = "Bandung",
            staminaPct = 100.0,
            skillLevel = 3,
            cautionLevel = 3,
            dailyWage = 240_000L,
            hired = false,
            hireCost = 4_500_000L,
        ),
        DriverEntity(
            name = "Bang Roni Siregar",
            originCity = "Medan",
            staminaPct = 100.0,
            skillLevel = 4,
            cautionLevel = 3,
            dailyWage = 310_000L,
            hired = false,
            hireCost = 7_500_000L,
        ),
        DriverEntity(
            name = "Pak Slamet Riyadi",
            originCity = "Yogyakarta",
            staminaPct = 100.0,
            skillLevel = 3,
            cautionLevel = 4,
            dailyWage = 270_000L,
            hired = false,
            hireCost = 6_200_000L,
        ),
        DriverEntity(
            name = "Mas Dimas Pratama",
            originCity = "Jakarta",
            staminaPct = 100.0,
            skillLevel = 5,
            cautionLevel = 4,
            dailyWage = 390_000L,
            hired = false,
            hireCost = 12_000_000L,
        ),
    )

    private data class RouteTemplate(
        val from: String,
        val to: String,
        val distanceKm: Int,
        val region: String,
        val minRep: Int,
        val riskBase: Int,
    )

    private val routeTemplates = listOf(
        // Koridor Jawa & Pantura
        RouteTemplate("SBY", "SMG", 350, "JAWA", 0, 1),
        RouteTemplate("SMG", "JKT", 440, "JAWA", 0, 2),
        RouteTemplate("JKT", "CRB", 220, "JAWA", 0, 1),
        RouteTemplate("CRB", "SMG", 230, "JAWA", 0, 1),
        RouteTemplate("JKT", "BDG", 155, "JAWA", 0, 1),
        RouteTemplate("SMG", "SOC", 105, "JAWA", 0, 1),
        RouteTemplate("SOC", "SBY", 265, "JAWA", 0, 1),
        RouteTemplate("SMG", "YGY", 130, "JAWA", 0, 1),
        RouteTemplate("SBY", "MLG", 95, "JAWA", 0, 1),
        RouteTemplate("SBY", "BWX", 295, "JAWA", 20, 2),
        RouteTemplate("YGY", "SBY", 325, "JAWA", 0, 2),
        RouteTemplate("JKT", "SBY", 780, "JAWA", 40, 2),
        RouteTemplate("BDG", "YGY", 425, "JAWA", 20, 2),
        // Lintas Sumatera
        RouteTemplate("BKL", "JKT", 230, "LINTAS", 0, 2),
        RouteTemplate("PLB", "BKL", 365, "LINTAS", 60, 2),
        RouteTemplate("PKU", "PLB", 610, "LINTAS", 100, 2),
        RouteTemplate("MDN", "PKU", 640, "LINTAS", 120, 3),
        RouteTemplate("BTJ", "MDN", 600, "LINTAS", 180, 3),
        RouteTemplate("MDN", "PDG", 760, "LINTAS", 140, 3),
        RouteTemplate("PDG", "PLB", 890, "LINTAS", 130, 3),
        // Bali & Nusa Tenggara
        RouteTemplate("BWX", "DPS", 135, "LINTAS", 40, 1),
        RouteTemplate("SBY", "DPS", 415, "LINTAS", 60, 2),
        RouteTemplate("DPS", "LOP", 190, "LINTAS", 110, 2),
        RouteTemplate("LOP", "KOE", 920, "LINTAS", 210, 3),
        // Trans-Kalimantan & Sulawesi
        RouteTemplate("JKT", "PTK", 820, "LINTAS", 150, 3),
        RouteTemplate("SBY", "BJM", 560, "LINTAS", 180, 3),
        RouteTemplate("BJM", "BPN", 490, "LINTAS", 220, 3),
        RouteTemplate("BPN", "SMD", 115, "LINTAS", 240, 1),
        RouteTemplate("SBY", "MKS", 880, "LINTAS", 170, 3),
        RouteTemplate("MKS", "PLW", 740, "LINTAS", 230, 3),
        RouteTemplate("PLW", "MDC", 810, "LINTAS", 260, 3),
        // Tol Laut Maluku & Papua
        RouteTemplate("MKS", "AMQ", 1050, "LINTAS", 300, 3),
        RouteTemplate("AMQ", "DJJ", 1280, "LINTAS", 360, 3),
    )

    private data class CargoTemplate(
        val label: String,
        val titlePrefix: String,
        val minWeight: Double,
        val maxWeight: Double,
        val ratePerKm: Long,
        val expressChance: Double,
    )

    private val cargoTemplates = listOf(
        CargoTemplate("Sembako", "Pasokan Beras & Gula", 2.8, 5.5, 9_500L, 0.15),
        CargoTemplate("Hasil Bumi", "Panen Kopi & Rempah", 3.2, 6.2, 10_800L, 0.25),
        CargoTemplate("Cabai Segar", "Cabai Rawit Pasar Induk", 2.4, 4.8, 13_500L, 0.70),
        CargoTemplate("Material", "Semen & Baja Ringan", 4.5, 11.5, 11_800L, 0.10),
        CargoTemplate("Sawit & CPO", "Tandan & Minyak Sawit", 5.5, 12.5, 12_400L, 0.15),
        CargoTemplate("Elektronik", "Kargo Elektronik Retail", 3.5, 8.5, 14_200L, 0.35),
        CargoTemplate("Ikan Segar", "Cold-Box Hasil Laut", 3.0, 7.2, 15_800L, 0.65),
        CargoTemplate("Suku Cadang", "Onderdil Pabrik Otomotif", 5.0, 14.0, 15_500L, 0.30),
        CargoTemplate("Rempah Maluku", "Pala & Cengkeh Pilihan", 4.0, 9.5, 16_800L, 0.35),
        CargoTemplate("Ternak & Pakan", "Konsentrat Peternakan", 6.0, 15.0, 14_900L, 0.20),
        CargoTemplate("Logistik IKN", "Besi & Modul Proyek", 8.0, 22.0, 18_400L, 0.25),
        CargoTemplate("Ekspor Pelabuhan", "Kontainer Ekspor", 11.0, 25.0, 19_500L, 0.40),
        CargoTemplate("Tol Laut", "Kargo Bantuan & Pangan", 9.0, 20.0, 20_800L, 0.30),
    )

    fun generateContracts(count: Int, currentRep: Int, currentDay: Int): List<ContractEntity> {
        val eligibleStops = IndonesiaRegions.allStops.filter { it.minRep <= currentRep + 90 }
        val pool = if (eligibleStops.size >= 4) eligibleStops else IndonesiaRegions.allStops.filter { it.island == "Jawa" }
        val result = mutableListOf<ContractEntity>()
        repeat(count) {
            val useRegionalWide = Random.nextDouble() < 0.78
            val maxCargoIndex = when {
                currentRep >= 260 -> cargoTemplates.lastIndex
                currentRep >= 120 -> 7
                currentRep >= 40 -> 5
                else -> 3
            }
            val cargo = cargoTemplates[Random.nextInt(maxCargoIndex + 1)]
            val rawWeight = cargo.minWeight + Random.nextDouble() * (cargo.maxWeight - cargo.minWeight)
            val weight = (rawWeight * 10.0).roundToInt() / 10.0
            val express = Random.nextDouble() < cargo.expressChance

            if (useRegionalWide) {
                val originStop = pool[Random.nextInt(pool.size)]
                val destCandidates = pool.filter { it.id != originStop.id }
                val destStop = if (destCandidates.isNotEmpty()) destCandidates[Random.nextInt(destCandidates.size)] else pool.first()
                val dx = (destStop.normX - originStop.normX).toDouble()
                val dy = (destStop.normY - originStop.normY).toDouble()
                val mapDist = kotlin.math.sqrt(dx * dx + dy * dy)
                val distKm = when {
                    originStop.province == destStop.province -> Random.nextInt(55, 195)
                    originStop.island == destStop.island -> (mapDist * 2800.0 + 110.0).roundToInt().coerceIn(95, 1150)
                    else -> (mapDist * 3100.0 + 240.0).roundToInt().coerceIn(220, 2200)
                }
                val regionTag = if (originStop.island == "Jawa" && destStop.island == "Jawa") "JAWA" else "LINTAS"
                val minRep = maxOf(originStop.minRep, destStop.minRep)
                val riskLevel = when {
                    regionTag == "LINTAS" && distKm >= 700 -> 3
                    regionTag == "LINTAS" || express -> 2
                    else -> 1
                }
                val weightMultiplier = 0.85 + (weight / 10.0)
                val expressMultiplier = if (express) 1.32 else 1.0
                val basePayout = (distKm * cargo.ratePerKm * weightMultiplier * expressMultiplier).toLong()
                val payout = ((basePayout + 50_000L) / 100_000L) * 100_000L
                val timeBonus = if (express) (payout * 0.22).toLong() else (payout * 0.12).toLong()
                val roundedBonus = ((timeBonus + 25_000L) / 50_000L) * 50_000L

                result.add(
                    ContractEntity(
                        title = "${cargo.titlePrefix} (${originStop.province} → ${destStop.province})",
                        cargoType = cargo.label,
                        originCityId = originStop.id,
                        destinationCityId = destStop.id,
                        distanceKm = distKm,
                        weightTon = weight,
                        payout = payout.coerceAtLeast(1_500_000L),
                        timeBonus = roundedBonus.coerceAtLeast(250_000L),
                        regionTag = regionTag,
                        isExpress = express,
                        riskLevel = riskLevel,
                        minReputation = if (currentRep >= minRep) minRep else 0,
                        expiresDay = currentDay + Random.nextInt(2, 5),
                    ),
                )
            } else {
                val eligibleRoutes = routeTemplates.filter { it.minRep <= currentRep + 80 }
                val rPool = if (eligibleRoutes.isNotEmpty()) eligibleRoutes else routeTemplates.take(6)
                val route = rPool[Random.nextInt(rPool.size)]
                val reverse = Random.nextBoolean()
                val origin = if (reverse) route.to else route.from
                val dest = if (reverse) route.from else route.to
                val weightMultiplier = 0.85 + (weight / 10.0)
                val expressMultiplier = if (express) 1.30 else 1.0
                val basePayout = (route.distanceKm * cargo.ratePerKm * weightMultiplier * expressMultiplier).toLong()
                val payout = ((basePayout + 50_000L) / 100_000L) * 100_000L
                val timeBonus = if (express) (payout * 0.22).toLong() else (payout * 0.12).toLong()
                val roundedBonus = ((timeBonus + 25_000L) / 50_000L) * 50_000L
                val destName = cityById[dest]?.name ?: dest
                result.add(
                    ContractEntity(
                        title = "${cargo.titlePrefix} ke $destName",
                        cargoType = cargo.label,
                        originCityId = origin,
                        destinationCityId = dest,
                        distanceKm = route.distanceKm,
                        weightTon = weight,
                        payout = payout.coerceAtLeast(1_600_000L),
                        timeBonus = roundedBonus.coerceAtLeast(250_000L),
                        regionTag = route.region,
                        isExpress = express,
                        riskLevel = (route.riskBase + if (express) 1 else 0).coerceIn(1, 3),
                        minReputation = route.minRep,
                        expiresDay = currentDay + Random.nextInt(2, 5),
                    ),
                )
            }
        }
        return result
    }

    fun choicesForEvent(type: RoadEventType, isOverload: Boolean): List<EventChoice> {
        return when (type) {
            RoadEventType.RAZIA_ODOL -> listOf(
                EventChoice(
                    id = "denda_resmi",
                    label = if (isOverload) "Bayar Denda Tilang" else "Tunjukkan Surat Resmi",
                    sublabel = if (isOverload) "-Rp 1.250.000 • Lanjut aman" else "Aman! +5 Reputasi",
                    cashDelta = if (isOverload) -1_250_000L else 0L,
                    reputationDelta = if (isOverload) -2 else 5,
                    progressDelta = 2.0,
                ),
                EventChoice(
                    id = "kurangi_muatan",
                    label = if (isOverload) "Oper Sebagian Muatan" else "Minta Pengawalan Jalur",
                    sublabel = if (isOverload) "-Rp 650.000 • Mesin lebih adem" else "-Rp 250.000 • Bebas hambatan",
                    cashDelta = if (isOverload) -650_000L else -250_000L,
                    tempDelta = -10.0,
                    reputationDelta = 4,
                    progressDelta = 4.0,
                ),
                EventChoice(
                    id = "jalur_tikus",
                    label = "Putar Jalur Tikus",
                    sublabel = "Hemat tilang • Boros solar & kondisi -6%",
                    fuelDelta = -12.0,
                    conditionDelta = -6.0,
                    staminaDelta = -8.0,
                    reputationDelta = -4,
                ),
            )

            RoadEventType.OVERHEAT -> listOf(
                EventChoice(
                    id = "dinginkan",
                    label = "Berhenti Dinginkan Radiator",
                    sublabel = "Suhu -26°C • Aman untuk mesin",
                    tempDelta = -26.0,
                    staminaDelta = 8.0,
                    progressDelta = -2.0,
                    switchToHemat = true,
                ),
                EventChoice(
                    id = "air_cadangan",
                    label = "Beli Coolant & Air Dingin",
                    sublabel = "-Rp 180.000 • Suhu -30°C & Kondisi +2%",
                    cashDelta = -180_000L,
                    tempDelta = -30.0,
                    conditionDelta = 2.0,
                ),
                EventChoice(
                    id = "paksa_gas",
                    label = "Paksa Jalan Terus",
                    sublabel = "Cepat +4% • Risiko mesin -12%",
                    conditionDelta = -12.0,
                    tempDelta = 4.0,
                    progressDelta = 4.0,
                ),
            )

            RoadEventType.HUJAN_DERAS -> listOf(
                EventChoice(
                    id = "pelan_hazard",
                    label = "Mode Hemat & Lampu Hazard",
                    sublabel = "Aman & +4 Reputasi • Suhu turun",
                    reputationDelta = 4,
                    tempDelta = -8.0,
                    switchToHemat = true,
                ),
                EventChoice(
                    id = "terobos",
                    label = "Terobos Hujan Sedang",
                    sublabel = "Progres +4% • Kondisi ban/rem -5%",
                    conditionDelta = -5.0,
                    staminaDelta = -7.0,
                    progressDelta = 4.0,
                ),
                EventChoice(
                    id = "berteduh",
                    label = "Berteduh & Ngopi Sebentar",
                    sublabel = "-Rp 60.000 • Stamina sopir +18%",
                    cashDelta = -60_000L,
                    staminaDelta = 18.0,
                    tempDelta = -12.0,
                ),
            )

            RoadEventType.SOPIR_NGANTUK -> listOf(
                EventChoice(
                    id = "warung_kopi",
                    label = "Istirahat di Warung Kopi",
                    sublabel = "-Rp 75.000 • Stamina +35% & Reputasi +3",
                    cashDelta = -75_000L,
                    staminaDelta = 35.0,
                    tempDelta = -10.0,
                    reputationDelta = 3,
                ),
                EventChoice(
                    id = "cuci_muka",
                    label = "Berhenti Cuci Muka di SPBU",
                    sublabel = "Gratis • Stamina +18% • Lambat sedikit",
                    staminaDelta = 18.0,
                    progressDelta = -2.0,
                    switchToHemat = true,
                ),
                EventChoice(
                    id = "paksa_jalan",
                    label = "Tahan Sampai Kota Berikut",
                    sublabel = "Progres +5% • Stamina -14% & rawan aus",
                    staminaDelta = -14.0,
                    conditionDelta = -4.0,
                    progressDelta = 5.0,
                ),
            )

            RoadEventType.BAN_BOCOR -> listOf(
                EventChoice(
                    id = "tambal_keliling",
                    label = "Panggil Tambal Ban Keliling",
                    sublabel = "-Rp 320.000 • Kondisi kembali stabil",
                    cashDelta = -320_000L,
                    conditionDelta = 2.0,
                    progressDelta = 1.0,
                ),
                EventChoice(
                    id = "ganti_serep",
                    label = "Pasang Ban Serep Sendiri",
                    sublabel = "Gratis • Stamina -12% & kondisi -3%",
                    staminaDelta = -12.0,
                    conditionDelta = -3.0,
                ),
                EventChoice(
                    id = "ban_baru",
                    label = "Ganti Ban Baru di Bengkel",
                    sublabel = "-Rp 900.000 • Kondisi +10% & aman",
                    cashDelta = -900_000L,
                    conditionDelta = 10.0,
                    reputationDelta = 3,
                ),
            )

            RoadEventType.MACET_TOTAL -> listOf(
                EventChoice(
                    id = "antre_sabar",
                    label = "Antre Sabar di Jalur Utama",
                    sublabel = "Hemat solar • Mesin sedikit hangat",
                    tempDelta = 4.0,
                    staminaDelta = -6.0,
                    switchToHemat = true,
                ),
                EventChoice(
                    id = "tol_alternatif",
                    label = "Masuk Tol / Jalan Alternatif",
                    sublabel = "-Rp 280.000 • Progres +9%",
                    cashDelta = -280_000L,
                    progressDelta = 9.0,
                    fuelDelta = -4.0,
                ),
                EventChoice(
                    id = "jalan_kampung",
                    label = "Potong Jalan Lingkar",
                    sublabel = "Gratis • Progres +5% • Solar -10L",
                    progressDelta = 5.0,
                    fuelDelta = -10.0,
                    conditionDelta = -4.0,
                ),
            )

            RoadEventType.MUATAN_BALIKAN -> listOf(
                EventChoice(
                    id = "ambil_bonus",
                    label = "Angkut Titipan Kilat!",
                    sublabel = "+Rp 950.000 & +8 Reputasi • Suhu +4°C",
                    cashDelta = 950_000L,
                    reputationDelta = 8,
                    tempDelta = 4.0,
                    fuelDelta = -4.0,
                ),
                EventChoice(
                    id = "tolak_sopan",
                    label = "Fokus Pengiriman Utama",
                    sublabel = "Aman tepat waktu • +4 Reputasi",
                    reputationDelta = 4,
                    progressDelta = 3.0,
                ),
            )
        }
    }
}
