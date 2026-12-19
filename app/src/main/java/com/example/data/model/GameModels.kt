package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CompanyTier(val label: String, val minReputation: Int, val badge: String) {
    LOKAL("Usaha Lokal", 0, "LOKAL"),
    REGIONAL("Ekspedisi Regional", 150, "REGIONAL"),
    NASIONAL("Logistik Nasional", 450, "NASIONAL"),
    RAJA_PANTURA("Raja Pantura", 900, "JURAGAN"),
    ;

    companion object {
        fun fromReputation(rep: Int): CompanyTier {
            return entries.lastOrNull { rep >= it.minReputation } ?: LOKAL
        }

        fun nextTier(rep: Int): CompanyTier? {
            return entries.firstOrNull { rep < it.minReputation }
        }
    }
}

enum class TruckBodyType {
    BAK_KAYU,
    BOX,
    WINGBOX,
    TRAILER,
}

enum class TruckStatus {
    SIAP,
    DI_JALAN,
    SERVIS_WAJIB,
}

enum class DriveMode(
    val label: String,
    val shortLabel: String,
    val speedFactor: Double,
    val fuelFactor: Double,
    val heatDelta: Double,
    val wearFactor: Double,
) {
    HEMAT("Hemat Solar", "Hemat", 0.78, 0.76, -0.8, 0.75),
    NORMAL("Normal", "Normal", 1.0, 1.0, 0.15, 1.0),
    GAS_POL("Gas Pol!", "Gas Pol", 1.38, 1.38, 1.85, 1.55),
}

enum class WeatherCondition(val label: String, val speedPenalty: Double, val riskBonus: Double) {
    CERAH("Cerah", 1.0, 0.0),
    BERAWAN("Berawan", 0.96, 0.02),
    HUJAN("Hujan Deras", 0.80, 0.12),
    MALAM("Malam Hari", 0.90, 0.07),
}

enum class RoadEventType(
    val title: String,
    val severityLabel: String,
    val description: String,
) {
    RAZIA_ODOL(
        title = "Razia ODOL Dishub",
        severityLabel = "RAZIA",
        description = "Petugas Dishub menggelar pemeriksaan muatan & dimensi truk di jembatan timbang.",
    ),
    OVERHEAT(
        title = "Mesin Overheat!",
        severityLabel = "MESIN",
        description = "Jarum suhu radiator menembus zona merah akibat tanjakan panjang & beban berat.",
    ),
    HUJAN_DERAS(
        title = "Hujan Deras & Licin",
        severityLabel = "CUACA",
        description = "Jarak pandang menurun drastis di jalur lintas, aspal tergenang air dan licin.",
    ),
    SOPIR_NGANTUK(
        title = "Sopir Mengantuk",
        severityLabel = "STAMINA",
        description = "Sopir mulai menguap berat setelah berjam-jam melawan arus lalu lintas truk.",
    ),
    BAN_BOCOR(
        title = "Ban Bocor di Jalan",
        severityLabel = "DARURAT",
        description = "Ban belakang terkena paku di bahu jalan berlubang. Perlu tindakan segera.",
    ),
    MACET_TOTAL(
        title = "Macet Total Perbaikan Jalan",
        severityLabel = "LALU LINTAS",
        description = "Antrean kendaraan mengular panjang akibat perbaikan jembatan Pantura.",
    ),
    MUATAN_BALIKAN(
        title = "Tawaran Muatan Bonus!",
        severityLabel = "REZEKI",
        description = "Kenalan juragan menawarkan titipan paket kecil searah dengan tujuan pengiriman.",
    ),
}

data class EventChoice(
    val id: String,
    val label: String,
    val sublabel: String,
    val cashDelta: Long = 0L,
    val reputationDelta: Int = 0,
    val conditionDelta: Double = 0.0,
    val fuelDelta: Double = 0.0,
    val staminaDelta: Double = 0.0,
    val tempDelta: Double = 0.0,
    val progressDelta: Double = 0.0,
    val switchToHemat: Boolean = false,
)

enum class RegionFilter(val label: String) {
    SEMUA("Semua"),
    JAWA("Jawa"),
    LINTAS("Lintas Pulau"),
    KILAT("Kilat"),
}

@Entity(tableName = "company")
data class CompanyEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "PT Nusantara Jaya",
    val ownerName: String = "Juragan Nusantara",
    val hqCity: String = "Kota Surabaya",
    val cash: Long = 18_500_000L,
    val reputation: Int = 20,
    val garageLevel: Int = 1, // Slots = 1 + garageLevel (starts at 2 slots)
    val workshopLevel: Int = 1, // Discount on service & repair
    val completedDeliveries: Int = 0,
    val totalDistanceKm: Int = 0,
    val totalRevenue: Long = 0L,
    val totalExpenses: Long = 0L,
    val dayCount: Int = 1,
    val autoAcceptContracts: Boolean = false,
    val autoRefuel: Boolean = true,
    val autoWorkshop: Boolean = true,
    val autoWash: Boolean = true,
)

@Entity(tableName = "trucks")
data class TruckEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val catalogId: String,
    val nickname: String,
    val modelName: String,
    val plateNumber: String,
    val bodyType: String, // TruckBodyType.name
    val capacityTon: Double,
    val maxFuelLiters: Double,
    val fuelLiters: Double,
    val conditionPct: Double = 88.0, // 0..100
    val cleanlinessPct: Double = 94.0, // 0..100
    val odometerKm: Int = 0,
    val baseSpeedKmh: Double,
    val fuelBurnPer100Km: Double,
    val colorHex: Long,
    val engineLevel: Int = 1,
    val radiatorLevel: Int = 1,
    val tireLevel: Int = 1,
    val status: String = TruckStatus.SIAP.name,
    val isStarter: Boolean = false,
) {
    val bodyTypeEnum: TruckBodyType
        get() = TruckBodyType.entries.firstOrNull { it.name == bodyType } ?: TruckBodyType.BAK_KAYU

    val statusEnum: TruckStatus
        get() = TruckStatus.entries.firstOrNull { it.name == status } ?: TruckStatus.SIAP
}

@Entity(tableName = "drivers")
data class DriverEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val originCity: String,
    val staminaPct: Double = 95.0, // 0..100
    val skillLevel: Int = 1, // 1..5
    val cautionLevel: Int = 1, // reduces incident risk
    val dailyWage: Long,
    val hired: Boolean = true,
    val hireCost: Long = 0L,
    val busyTruckId: Int? = null,
    val tripsCompleted: Int = 0,
)

@Entity(tableName = "contracts")
data class ContractEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val cargoType: String,
    val originCityId: String,
    val destinationCityId: String,
    val distanceKm: Int,
    val weightTon: Double,
    val payout: Long,
    val timeBonus: Long,
    val regionTag: String, // JAWA, LINTAS
    val isExpress: Boolean = false,
    val riskLevel: Int = 1, // 1..3
    val minReputation: Int = 0,
    val expiresDay: Int = 3,
)

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val contractTitle: String,
    val cargoType: String,
    val truckId: Int,
    val driverId: Int,
    val originCityId: String,
    val destinationCityId: String,
    val distanceKm: Int,
    val weightTon: Double,
    val isOverload: Boolean,
    val payout: Long,
    val timeBonus: Long,
    val progressPct: Double = 0.0, // 0..100
    val engineTempC: Double = 78.0, // 65..118
    val currentSpeedKmh: Double = 55.0,
    val fuelConsumedLiters: Double = 0.0,
    val eventCosts: Long = 0L,
    val bonusEarned: Long = 0L,
    val damageTakenPct: Double = 0.0,
    val driveMode: String = DriveMode.NORMAL.name,
    val weather: String = WeatherCondition.CERAH.name,
    val activeEventType: String? = null,
    val eventsResolved: Int = 0,
    val elapsedTicks: Int = 0,
    val isExpress: Boolean = false,
    val completed: Boolean = false,
    val arrivedNetProfit: Long = 0L,
    val arrivedRepDelta: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val driveModeEnum: DriveMode
        get() = DriveMode.entries.firstOrNull { it.name == driveMode } ?: DriveMode.NORMAL

    val weatherEnum: WeatherCondition
        get() = WeatherCondition.entries.firstOrNull { it.name == weather } ?: WeatherCondition.CERAH

    val eventEnum: RoadEventType?
        get() = activeEventType?.let { name -> RoadEventType.entries.firstOrNull { it.name == name } }
}

@Entity(tableName = "ledger")
data class LedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // PENDAPATAN, SOLAR, SERVIS, DENDA, ARMADA, SOPIR, UPGRADE, BONUS, KREDIT
    val amount: Long, // positive for income, negative for expense
    val timestamp: Long = System.currentTimeMillis(),
    val dayNumber: Int = 1,
)

@Entity(tableName = "truck_loans")
data class TruckLoanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val truckId: Int,
    val truckModelName: String,
    val principalAmount: Long,
    val downPaymentPaid: Long,
    val totalLoanWithFee: Long,
    val installmentAmount: Long,
    val installmentsTotal: Int = 6,
    val installmentsPaid: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val installmentsRemaining: Int get() = (installmentsTotal - installmentsPaid).coerceAtLeast(0)
    val remainingBalance: Long get() = (totalLoanWithFee - (installmentsPaid * installmentAmount)).coerceAtLeast(0L)
    val isPaidOff: Boolean get() = installmentsPaid >= installmentsTotal || remainingBalance <= 0L
}

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val category: String, // EVENT, KONTRAK, SOLAR, BENGKEL, CUCI, KREDIT, TIBA, SISTEM
    val isRead: Boolean = false,
    val relatedTripId: Int? = null,
    val dayNumber: Int = 1,
    val timestamp: Long = System.currentTimeMillis(),
)

data class CityNode(
    val id: String,
    val name: String,
    val code: String,
    val island: String,
    val normX: Float, // 0..1 normalized coordinates on Nusantara map
    val normY: Float,
    val minRep: Int = 0,
)

data class TruckSpec(
    val catalogId: String,
    val modelName: String,
    val classLabel: String,
    val bodyType: TruckBodyType,
    val capacityTon: Double,
    val maxFuelLiters: Double,
    val baseSpeedKmh: Double,
    val fuelBurnPer100Km: Double,
    val price: Long,
    val minReputation: Int,
    val colorHex: Long,
    val description: String,
)
