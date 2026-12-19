package com.example.data.local

import com.example.data.catalog.NusantaraCatalog
import com.example.data.model.CompanyEntity
import com.example.data.model.ContractEntity
import com.example.data.model.DriverEntity
import com.example.data.model.LedgerEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.TripEntity
import com.example.data.model.TruckEntity
import com.example.data.model.TruckLoanEntity
import com.example.data.model.TruckStatus
import kotlinx.coroutines.flow.Flow

class GameRepository(private val dao: GameDao) {
    val company: Flow<CompanyEntity?> = dao.observeCompany()
    val trucks: Flow<List<TruckEntity>> = dao.observeTrucks()
    val drivers: Flow<List<DriverEntity>> = dao.observeDrivers()
    val contracts: Flow<List<ContractEntity>> = dao.observeContracts()
    val activeTrips: Flow<List<TripEntity>> = dao.observeActiveTrips()
    val completedTrips: Flow<List<TripEntity>> = dao.observeCompletedTrips()
    val ledger: Flow<List<LedgerEntity>> = dao.observeLedger()
    val activeLoans: Flow<List<TruckLoanEntity>> = dao.observeActiveLoans()
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()

    suspend fun ensureSeeded() {
        if (dao.getCompany() != null) return
        seedFreshGame()
    }

    suspend fun resetGame() {
        dao.clearTrips()
        dao.clearContracts()
        dao.clearDrivers()
        dao.clearTrucks()
        dao.clearLedger()
        dao.clearLoans()
        dao.clearNotifications()
        seedFreshGame()
    }

    private suspend fun seedFreshGame() {
        val company = CompanyEntity(
            id = 1,
            name = "PT Nusantara Jaya",
            cash = 18_500_000L,
            reputation = 20,
            garageLevel = 1,
            workshopLevel = 1,
            completedDeliveries = 0,
            totalDistanceKm = 0,
            totalRevenue = 0L,
            totalExpenses = 0L,
            dayCount = 1,
        )
        dao.upsertCompany(company)

        val starterSpec = NusantaraCatalog.truckCatalog.first()
        dao.insertTruck(
            TruckEntity(
                catalogId = starterSpec.catalogId,
                nickname = "Si Kuning Pantura",
                modelName = starterSpec.modelName,
                plateNumber = "L 8421 NJ",
                bodyType = starterSpec.bodyType.name,
                capacityTon = starterSpec.capacityTon,
                maxFuelLiters = starterSpec.maxFuelLiters,
                fuelLiters = starterSpec.maxFuelLiters * 0.90,
                conditionPct = 86.0,
                odometerKm = 12_450,
                baseSpeedKmh = starterSpec.baseSpeedKmh,
                fuelBurnPer100Km = starterSpec.fuelBurnPer100Km,
                colorHex = starterSpec.colorHex,
                engineLevel = 1,
                radiatorLevel = 1,
                tireLevel = 1,
                status = TruckStatus.SIAP.name,
                isStarter = true,
            ),
        )

        dao.insertDriver(NusantaraCatalog.starterDriver)
        dao.insertDrivers(NusantaraCatalog.candidateDrivers)
        dao.insertContracts(NusantaraCatalog.generateContracts(count = 8, currentRep = 20, currentDay = 1))
        dao.insertLedger(
            LedgerEntity(
                title = "Modal Awal Usaha Ekspedisi",
                category = "PENDAPATAN",
                amount = 18_500_000L,
                dayNumber = 1,
            ),
        )
        dao.insertNotification(
            NotificationEntity(
                title = "Selamat Datang di Truk Nusantara!",
                message = "Jalur pengiriman kini mencakup ${com.example.data.catalog.IndonesiaRegions.provinceCount} provinsi & ${com.example.data.catalog.IndonesiaRegions.totalKotaKabupaten} kota/kabupaten. Sopir otomatis isi solar, servis & cuci truk!",
                category = "SISTEM",
                dayNumber = 1,
            ),
        )
    }

    suspend fun getCompany(): CompanyEntity? = dao.getCompany()
    suspend fun upsertCompany(company: CompanyEntity) = dao.upsertCompany(company)

    suspend fun getTruckById(id: Int): TruckEntity? = dao.getTruckById(id)
    suspend fun insertTruck(truck: TruckEntity): Long = dao.insertTruck(truck)
    suspend fun updateTruck(truck: TruckEntity) = dao.updateTruck(truck)

    suspend fun getDriverById(id: Int): DriverEntity? = dao.getDriverById(id)
    suspend fun updateDriver(driver: DriverEntity) = dao.updateDriver(driver)

    suspend fun insertContracts(contracts: List<ContractEntity>) = dao.insertContracts(contracts)
    suspend fun deleteContractById(id: Int) = dao.deleteContractById(id)
    suspend fun clearContracts() = dao.clearContracts()
    suspend fun countContracts(): Int = dao.countContracts()

    suspend fun getTripById(id: Int): TripEntity? = dao.getTripById(id)
    suspend fun insertTrip(trip: TripEntity): Long = dao.insertTrip(trip)
    suspend fun updateTrip(trip: TripEntity) = dao.updateTrip(trip)

    suspend fun addLedger(title: String, category: String, amount: Long, dayNumber: Int) {
        dao.insertLedger(
            LedgerEntity(
                title = title,
                category = category,
                amount = amount,
                dayNumber = dayNumber,
            ),
        )
    }

    suspend fun getActiveLoans(): List<TruckLoanEntity> = dao.getActiveLoans()
    suspend fun insertLoan(loan: TruckLoanEntity): Long = dao.insertLoan(loan)
    suspend fun updateLoan(loan: TruckLoanEntity) = dao.updateLoan(loan)

    suspend fun addNotification(
        title: String,
        message: String,
        category: String,
        dayNumber: Int,
        relatedTripId: Int? = null,
    ) {
        dao.insertNotification(
            NotificationEntity(
                title = title,
                message = message,
                category = category,
                dayNumber = dayNumber,
                relatedTripId = relatedTripId,
            ),
        )
    }

    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()
    suspend fun clearNotifications() = dao.clearNotifications()
}
