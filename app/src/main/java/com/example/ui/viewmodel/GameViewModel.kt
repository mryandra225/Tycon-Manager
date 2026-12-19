package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.IndonesiaRegions
import com.example.data.catalog.NusantaraCatalog
import com.example.data.local.GameRepository
import com.example.data.local.TrukDatabase
import com.example.data.model.CompanyEntity
import com.example.data.model.ContractEntity
import com.example.data.model.DriveMode
import com.example.data.model.DriverEntity
import com.example.data.model.EventChoice
import com.example.data.model.LedgerEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.RoadEventType
import com.example.data.model.TripEntity
import com.example.data.model.TruckEntity
import com.example.data.model.TruckLoanEntity
import com.example.data.model.TruckSpec
import com.example.data.model.TruckStatus
import com.example.data.model.WeatherCondition
import com.example.ui.audio.TeloletSoundPlayer
import com.example.ui.audio.TeloletTrack
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

data class GameUiState(
    val isReady: Boolean = false,
    val company: CompanyEntity = CompanyEntity(),
    val trucks: List<TruckEntity> = emptyList(),
    val drivers: List<DriverEntity> = emptyList(),
    val contracts: List<ContractEntity> = emptyList(),
    val activeTrips: List<TripEntity> = emptyList(),
    val completedTrips: List<TripEntity> = emptyList(),
    val ledger: List<LedgerEntity> = emptyList(),
    val activeLoans: List<TruckLoanEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val simSpeed: Int = 1, // 1, 2, or 4
    val selectedTripId: Int? = null,
    val bannerMessage: String? = null,
    val bannerIsAlert: Boolean = false,
    val teloletBurstToken: Int = 0,
    val arrivedSummaryTrip: TripEntity? = null,
    val isSoundMuted: Boolean = false,
    val selectedTeloletIndex: Int = -1, // -1 = Acak, 0..2 = specific TeloletTrack
) {
    val garageSlotCapacity: Int get() = 1 + company.garageLevel
    val serviceDiscountPct: Int get() = ((company.workshopLevel - 1) * 15).coerceAtMost(45)
    val activeEventCount: Int get() = activeTrips.count { it.activeEventType != null }
    val unreadNotificationCount: Int get() = notifications.count { !it.isRead }
    val idleTrucks: List<TruckEntity>
        get() = trucks.filter { it.statusEnum != TruckStatus.DI_JALAN && it.conditionPct >= 15.0 }
    val hiredDrivers: List<DriverEntity> get() = drivers.filter { it.hired }
    val candidateDrivers: List<DriverEntity> get() = drivers.filter { !it.hired }
    val idleDrivers: List<DriverEntity> get() = drivers.filter { it.hired && it.busyTruckId == null }
}

private data class LocalEphemeralState(
    val simSpeed: Int = 1,
    val selectedTripId: Int? = null,
    val bannerMessage: String? = null,
    val bannerIsAlert: Boolean = false,
    val teloletBurstToken: Int = 0,
    val arrivedSummaryTrip: TripEntity? = null,
    val isSoundMuted: Boolean = false,
    val selectedTeloletIndex: Int = -1,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(TrukDatabase.getInstance(application).gameDao())
    private val ephemeral = MutableStateFlow(LocalEphemeralState())

    private data class CoreDbSnapshot(
        val company: CompanyEntity?,
        val trucks: List<TruckEntity>,
        val drivers: List<DriverEntity>,
        val contracts: List<ContractEntity>,
        val activeTrips: List<TripEntity>,
        val completedTrips: List<TripEntity>,
        val ledger: List<LedgerEntity>,
        val activeLoans: List<TruckLoanEntity>,
        val notifications: List<NotificationEntity>,
    )

    private val dbSnapshot = combine(
        combine(repository.company, repository.trucks, repository.drivers) { c, t, d -> Triple(c, t, d) },
        combine(repository.contracts, repository.activeTrips, repository.completedTrips) { ct, at, cp -> Triple(ct, at, cp) },
        combine(repository.ledger, repository.activeLoans, repository.notifications) { l, loans, notifs -> Triple(l, loans, notifs) },
    ) { ctd, act, lln ->
        CoreDbSnapshot(
            company = ctd.first,
            trucks = ctd.second,
            drivers = ctd.third,
            contracts = act.first,
            activeTrips = act.second,
            completedTrips = act.third,
            ledger = lln.first,
            activeLoans = lln.second,
            notifications = lln.third,
        )
    }

    val uiState: StateFlow<GameUiState> = combine(dbSnapshot, ephemeral) { db, eph ->
        val validSelected = if (db.activeTrips.any { it.id == eph.selectedTripId }) {
            eph.selectedTripId
        } else {
            db.activeTrips.firstOrNull { it.activeEventType != null }?.id ?: db.activeTrips.firstOrNull()?.id
        }
        GameUiState(
            isReady = db.company != null,
            company = db.company ?: CompanyEntity(),
            trucks = db.trucks,
            drivers = db.drivers,
            contracts = db.contracts,
            activeTrips = db.activeTrips,
            completedTrips = db.completedTrips,
            ledger = db.ledger,
            activeLoans = db.activeLoans,
            notifications = db.notifications,
            simSpeed = eph.simSpeed,
            selectedTripId = validSelected,
            bannerMessage = eph.bannerMessage,
            bannerIsAlert = eph.bannerIsAlert,
            teloletBurstToken = eph.teloletBurstToken,
            arrivedSummaryTrip = eph.arrivedSummaryTrip,
            isSoundMuted = eph.isSoundMuted,
            selectedTeloletIndex = eph.selectedTeloletIndex,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameUiState(),
    )

    private var simTickCounter = 0

    init {
        TeloletSoundPlayer.init(application)
        viewModelScope.launch {
            repository.ensureSeeded()
            startSimulationLoop()
        }
    }

    private fun startSimulationLoop() {
        viewModelScope.launch {
            while (isActive) {
                delay(450L)
                val speed = ephemeral.value.simSpeed
                simTickCounter++
                processSimulationTick(speed)
            }
        }
    }

    private suspend fun processSimulationTick(speedMult: Int) {
        val currentState = uiState.value
        if (!currentState.isReady) return
        val company = repository.getCompany() ?: return
        var latestCompany = company

        // Periodic automation for idle trucks (auto-refuel, auto-workshop, auto-wash, auto-accept contract)
        if (simTickCounter % 4 == 0) {
            latestCompany = runAutoDriverCareAndContracts(latestCompany, currentState)
        }

        val trips = currentState.activeTrips
        if (trips.isEmpty()) return

        for (trip in trips) {
            if (trip.completed || trip.activeEventType != null) continue
            val truck = repository.getTruckById(trip.truckId) ?: continue
            val driver = repository.getDriverById(trip.driverId) ?: continue

            val mode = trip.driveModeEnum
            val weather = trip.weatherEnum
            val engineBonus = 1.0 + (truck.engineLevel - 1) * 0.08
            val radBonus = 1.0 - (truck.radiatorLevel - 1) * 0.16
            val tireBonus = 1.0 - (truck.tireLevel - 1) * 0.14
            val skillSpeed = 1.0 + (driver.skillLevel - 1) * 0.05
            val conditionPenalty = if (truck.conditionPct < 35.0) 0.72 else 1.0
            val overloadPenalty = if (trip.isOverload) 0.86 else 1.0
            val fuelPenalty = if (truck.fuelLiters <= 1.0) 0.35 else 1.0

            val speedKmh = (truck.baseSpeedKmh * mode.speedFactor * engineBonus * skillSpeed *
                weather.speedPenalty * conditionPenalty * overloadPenalty * fuelPenalty)
                .coerceIn(18.0, 110.0)

            // Progress increment scaled so a 350km trip takes ~42s at 1x, ~21s at 2x, ~10.5s at 4x
            val progressScale = 1.48 * speedMult
            val progressGain = (speedKmh / trip.distanceKm.coerceAtLeast(80)) * progressScale
            val newProgress = (trip.progressPct + progressGain).coerceAtMost(100.0)

            val kmDelta = (trip.distanceKm * (newProgress - trip.progressPct) / 100.0).coerceAtLeast(0.0)
            val burnRate = (truck.fuelBurnPer100Km / 100.0) * mode.fuelFactor * (if (trip.isOverload) 1.28 else 1.0)
            val fuelUsed = kmDelta * burnRate
            val newFuel = (truck.fuelLiters - fuelUsed).coerceAtLeast(0.0)

            // Engine temperature
            val ambientTarget = when (weather) {
                WeatherCondition.HUJAN -> 76.0
                WeatherCondition.MALAM -> 77.0
                else -> 82.0
            }
            val overloadHeat = if (trip.isOverload) 0.95 else 0.0
            val tempStep = (mode.heatDelta + overloadHeat) * radBonus * (0.45 * speedMult)
            val coolingDrift = (ambientTarget - trip.engineTempC) * 0.08
            val newTemp = (trip.engineTempC + tempStep + coolingDrift).coerceIn(68.0, 118.0)

            // Wear & driver stamina
            val wear = (kmDelta * 0.032 * mode.wearFactor * tireBonus * if (trip.isOverload) 1.45 else 1.0)
            val newCondition = (truck.conditionPct - wear).coerceAtLeast(5.0)
            val staminaDrain = (0.28 + if (mode == DriveMode.GAS_POL) 0.16 else 0.0) * speedMult
            val newStamina = (driver.staminaPct - staminaDrain).coerceAtLeast(5.0)

            // Weather shift occasionally
            var newWeather = weather
            if (Random.nextDouble() < 0.025) {
                newWeather = when (Random.nextInt(10)) {
                    0, 1 -> WeatherCondition.HUJAN
                    2, 3 -> WeatherCondition.BERAWAN
                    4 -> WeatherCondition.MALAM
                    else -> WeatherCondition.CERAH
                }
            }

            // Road event spawning (max 2 events per trip, between 18%..84%)
            var triggeredEvent: RoadEventType? = null
            val canSpawnEvent = trip.eventsResolved < 2 && newProgress in 18.0..84.0 && (trip.elapsedTicks >= 5)
            if (canSpawnEvent) {
                val cautionReduction = (driver.cautionLevel - 1) * 0.01
                val baseChance = (0.042 + weather.riskBonus - cautionReduction).coerceIn(0.02, 0.12)
                if (newTemp >= 106.0) {
                    triggeredEvent = RoadEventType.OVERHEAT
                } else if (newStamina <= 24.0) {
                    triggeredEvent = RoadEventType.SOPIR_NGANTUK
                } else if (Random.nextDouble() < baseChance) {
                    val pool = mutableListOf<RoadEventType>()
                    if (trip.isOverload) {
                        pool.add(RoadEventType.RAZIA_ODOL)
                        pool.add(RoadEventType.RAZIA_ODOL)
                    } else {
                        pool.add(RoadEventType.RAZIA_ODOL)
                    }
                    if (newWeather == WeatherCondition.HUJAN) {
                        pool.add(RoadEventType.HUJAN_DERAS)
                    }
                    pool.add(RoadEventType.MACET_TOTAL)
                    pool.add(RoadEventType.BAN_BOCOR)
                    pool.add(RoadEventType.MUATAN_BALIKAN)
                    if (newTemp >= 92.0) pool.add(RoadEventType.OVERHEAT)
                    if (newStamina <= 55.0) pool.add(RoadEventType.SOPIR_NGANTUK)
                    triggeredEvent = pool[Random.nextInt(pool.size)]
                }
            }

            // Dirt / cleanliness drops during travel (faster when raining!)
            val dirtRate = if (newWeather == WeatherCondition.HUJAN) 0.085 else 0.032
            var nextCleanliness = (truck.cleanlinessPct - kmDelta * dirtRate).coerceAtLeast(10.0)
            var nextFuel = newFuel
            var nextCondition = newCondition
            var autoRoadEventCost = 0L

            // On-road automatic driver fuel refill when below 30%
            if (latestCompany.autoRefuel && (nextFuel / truck.maxFuelLiters) < 0.30) {
                val addL = (truck.maxFuelLiters - nextFuel).coerceAtLeast(0.0)
                val cost = (addL * NusantaraCatalog.FUEL_PRICE_PER_LITER).toLong()
                if (addL >= 8.0 && latestCompany.cash >= cost) {
                    nextFuel = truck.maxFuelLiters
                    autoRoadEventCost += cost
                    latestCompany = latestCompany.copy(
                        cash = latestCompany.cash - cost,
                        totalExpenses = latestCompany.totalExpenses + cost,
                    )
                    repository.upsertCompany(latestCompany)
                    repository.addLedger("Solar Otomatis (${driver.name}): ${truck.nickname}", "SOLAR", -cost, latestCompany.dayCount)
                    repository.addNotification(
                        title = "Solar Diisi Otomatis",
                        message = "${driver.name} mengisi +${addL.roundToInt()}L solar untuk ${truck.nickname} (-Rp ${cost / 1000}rb).",
                        category = "SOLAR",
                        dayNumber = latestCompany.dayCount,
                        relatedTripId = trip.id,
                    )
                }
            }

            // On-road emergency workshop visit when condition critically low (< 24%)
            if (latestCompany.autoWorkshop && nextCondition < 24.0) {
                val discount = 1.0 - (((latestCompany.workshopLevel - 1) * 0.15).coerceAtMost(0.45))
                val cost = ((100.0 - nextCondition) * 42_000.0 * discount).toLong().coerceAtLeast(150_000L)
                if (latestCompany.cash >= cost) {
                    nextCondition = 100.0
                    autoRoadEventCost += cost
                    latestCompany = latestCompany.copy(
                        cash = latestCompany.cash - cost,
                        totalExpenses = latestCompany.totalExpenses + cost,
                    )
                    repository.upsertCompany(latestCompany)
                    repository.addLedger("Servis Darurat (${driver.name}): ${truck.nickname}", "SERVIS", -cost, latestCompany.dayCount)
                    repository.addNotification(
                        title = "Truk Masuk Bengkel Otomatis",
                        message = "${driver.name} menservis ${truck.nickname} di bengkel terdekat hingga 100% (-Rp ${cost / 1000}rb).",
                        category = "BENGKEL",
                        dayNumber = latestCompany.dayCount,
                        relatedTripId = trip.id,
                    )
                }
            }

            val updatedTruck = truck.copy(
                fuelLiters = nextFuel,
                conditionPct = nextCondition,
                cleanlinessPct = nextCleanliness,
                odometerKm = truck.odometerKm + kmDelta.roundToInt(),
            )
            repository.updateTruck(updatedTruck)

            val updatedDriver = driver.copy(staminaPct = newStamina)
            repository.updateDriver(updatedDriver)

            val updatedTrip = trip.copy(
                progressPct = newProgress,
                engineTempC = newTemp,
                currentSpeedKmh = speedKmh,
                fuelConsumedLiters = trip.fuelConsumedLiters + fuelUsed,
                eventCosts = trip.eventCosts + autoRoadEventCost,
                damageTakenPct = trip.damageTakenPct + wear,
                weather = newWeather.name,
                activeEventType = triggeredEvent?.name,
                elapsedTicks = trip.elapsedTicks + 1,
            )

            if (newProgress >= 100.0) {
                latestCompany = completeTrip(latestCompany, updatedTrip, updatedTruck, updatedDriver)
            } else {
                repository.updateTrip(updatedTrip)
                if (triggeredEvent != null) {
                    val isAlert = triggeredEvent != RoadEventType.MUATAN_BALIKAN
                    if (isAlert) TeloletSoundPlayer.playAlertBeep() else TeloletSoundPlayer.playArrivalChime()
                    val msg = "${truck.nickname}: ${triggeredEvent.title}!"
                    repository.addNotification(
                        title = triggeredEvent.title,
                        message = "${truck.nickname} (${driver.name}): ${triggeredEvent.description}",
                        category = "EVENT",
                        dayNumber = latestCompany.dayCount,
                        relatedTripId = trip.id,
                    )
                    showBanner(msg, isAlert = isAlert)
                }
            }
        }
    }

    private suspend fun runAutoDriverCareAndContracts(
        companyIn: CompanyEntity,
        state: GameUiState,
    ): CompanyEntity {
        var company = companyIn
        val hiredIdleDriver = state.idleDrivers.firstOrNull()

        // 1. Auto-care for idle trucks in garage (refuel, workshop service, truck wash)
        for (truck in state.trucks) {
            if (truck.statusEnum == TruckStatus.DI_JALAN) continue
            val actorName = hiredIdleDriver?.name ?: "Sopir Armada"
            var updatedTruck = truck
            var changed = false

            if (company.autoRefuel && (updatedTruck.fuelLiters / updatedTruck.maxFuelLiters) < 0.38) {
                val need = updatedTruck.maxFuelLiters - updatedTruck.fuelLiters
                val cost = (need * NusantaraCatalog.FUEL_PRICE_PER_LITER).toLong()
                if (need >= 5.0 && company.cash >= cost) {
                    company = company.copy(cash = company.cash - cost, totalExpenses = company.totalExpenses + cost)
                    updatedTruck = updatedTruck.copy(fuelLiters = updatedTruck.maxFuelLiters)
                    changed = true
                    repository.addLedger("Solar Otomatis ($actorName): ${updatedTruck.nickname}", "SOLAR", -cost, company.dayCount)
                    repository.addNotification(
                        title = "Solar Diisi Penuh",
                        message = "$actorName mengisi +${need.roundToInt()}L solar di SPBU untuk ${updatedTruck.nickname} (-Rp ${cost / 1000}rb).",
                        category = "SOLAR",
                        dayNumber = company.dayCount,
                    )
                }
            }

            if (company.autoWorkshop && updatedTruck.conditionPct < 50.0) {
                val discount = 1.0 - (((company.workshopLevel - 1) * 0.15).coerceAtMost(0.45))
                val cost = ((100.0 - updatedTruck.conditionPct) * 42_000.0 * discount).toLong().coerceAtLeast(150_000L)
                if (company.cash >= cost) {
                    company = company.copy(cash = company.cash - cost, totalExpenses = company.totalExpenses + cost)
                    updatedTruck = updatedTruck.copy(conditionPct = 100.0, status = TruckStatus.SIAP.name)
                    changed = true
                    repository.addLedger("Servis Bengkel Otomatis ($actorName): ${updatedTruck.nickname}", "SERVIS", -cost, company.dayCount)
                    repository.addNotification(
                        title = "Selesai Servis Bengkel",
                        message = "$actorName membawa ${updatedTruck.nickname} ke bengkel hingga kondisi 100% (-Rp ${cost / 1000}rb).",
                        category = "BENGKEL",
                        dayNumber = company.dayCount,
                    )
                }
            }

            if (company.autoWash && updatedTruck.cleanlinessPct < 48.0) {
                val cost = NusantaraCatalog.WASH_TRUCK_COST
                if (company.cash >= cost) {
                    company = company.copy(cash = company.cash - cost, totalExpenses = company.totalExpenses + cost)
                    updatedTruck = updatedTruck.copy(cleanlinessPct = 100.0)
                    changed = true
                    repository.addLedger("Cuci Truk Doorsmeer: ${updatedTruck.nickname}", "SERVIS", -cost, company.dayCount)
                    repository.addNotification(
                        title = "Truk Selesai Dicuci Bersih",
                        message = "$actorName mencuci ${updatedTruck.nickname} di doorsmeer hingga mengkilap (-Rp ${cost / 1000}rb).",
                        category = "CUCI",
                        dayNumber = company.dayCount,
                    )
                }
            }

            if (changed) {
                repository.upsertCompany(company)
                repository.updateTruck(updatedTruck)
            }
        }

        // 2. Auto-accept & auto-dispatch best eligible contract
        if (company.autoAcceptContracts) {
            val readyTruck = state.trucks.firstOrNull { it.statusEnum == TruckStatus.SIAP && it.conditionPct >= 25.0 }
            val readyDriver = state.idleDrivers.firstOrNull()
            if (readyTruck != null && readyDriver != null) {
                val eligible = state.contracts.filter { company.reputation >= it.minReputation }
                val bestNonOverload = eligible
                    .filter { it.weightTon <= readyTruck.capacityTon }
                    .maxByOrNull { it.payout }
                val chosen = bestNonOverload ?: eligible.maxByOrNull { it.payout }
                if (chosen != null) {
                    val oName = IndonesiaRegions.resolveNode(chosen.originCityId).name
                    val dName = IndonesiaRegions.resolveNode(chosen.destinationCityId).name
                    dispatchContractInternal(chosen, readyTruck, readyDriver, company.dayCount, isAuto = true)
                    repository.addNotification(
                        title = "Kontrak Diterima Otomatis",
                        message = "${readyTruck.nickname} & ${readyDriver.name} berangkat $oName → $dName (${chosen.cargoType}).",
                        category = "KONTRAK",
                        dayNumber = company.dayCount,
                    )
                }
            }
        }
        return company
    }

    private suspend fun completeTrip(
        company: CompanyEntity,
        trip: TripEntity,
        truck: TruckEntity,
        driver: DriverEntity,
    ): CompanyEntity {
        val gotTimeBonus = trip.elapsedTicks <= (trip.distanceKm / 12).coerceAtLeast(22)
        val totalTimeBonus = if (gotTimeBonus) trip.timeBonus else 0L
        val grossIncome = trip.payout + totalTimeBonus + trip.bonusEarned
        val driverWage = (driver.dailyWage * (trip.distanceKm / 260.0).coerceAtLeast(0.8)).toLong()
        val netProfit = grossIncome - trip.eventCosts - driverWage
        val repDelta = (if (trip.isExpress) 14 else 9) + (if (gotTimeBonus) 4 else 0) + (if (!trip.isOverload) 2 else 0)

        val finishedTrip = trip.copy(
            progressPct = 100.0,
            completed = true,
            activeEventType = null,
            bonusEarned = trip.bonusEarned + totalTimeBonus,
            arrivedNetProfit = netProfit,
            arrivedRepDelta = repDelta,
        )
        repository.updateTrip(finishedTrip)

        val nextStatus = if (truck.conditionPct < 20.0) TruckStatus.SERVIS_WAJIB else TruckStatus.SIAP
        repository.updateTruck(truck.copy(status = nextStatus.name))
        repository.updateDriver(driver.copy(busyTruckId = null, tripsCompleted = driver.tripsCompleted + 1))

        // Automatic credit installment deduction per completed trip
        var adjustedCash = (company.cash + grossIncome - driverWage).coerceAtLeast(0L)
        var adjustedExpenses = company.totalExpenses + driverWage
        var loanNotice = ""
        val activeLoans = repository.getActiveLoans()
        for (loan in activeLoans) {
            if (loan.isPaidOff) continue
            val due = min(loan.installmentAmount, loan.remainingBalance)
            if (adjustedCash >= due && due > 0L) {
                adjustedCash -= due
                adjustedExpenses += due
                val updatedLoan = loan.copy(installmentsPaid = loan.installmentsPaid + 1)
                repository.updateLoan(updatedLoan)
                repository.addLedger(
                    title = "Cicilan Kredit (${updatedLoan.installmentsPaid}/${updatedLoan.installmentsTotal}): ${loan.truckModelName}",
                    category = "KREDIT",
                    amount = -due,
                    dayNumber = company.dayCount,
                )
                if (updatedLoan.isPaidOff) {
                    loanNotice = " • Kredit ${loan.truckModelName} LUNAS!"
                }
            }
        }

        val newCompany = company.copy(
            cash = adjustedCash,
            reputation = (company.reputation + repDelta).coerceAtLeast(0),
            completedDeliveries = company.completedDeliveries + 1,
            totalDistanceKm = company.totalDistanceKm + trip.distanceKm,
            totalRevenue = company.totalRevenue + grossIncome,
            totalExpenses = adjustedExpenses,
            dayCount = company.dayCount + if (company.completedDeliveries % 2 == 1) 1 else 0,
        )
        repository.upsertCompany(newCompany)

        repository.addLedger(
            title = "Pengiriman: ${trip.originCityId} → ${trip.destinationCityId} (${trip.cargoType})",
            category = "PENDAPATAN",
            amount = grossIncome,
            dayNumber = newCompany.dayCount,
        )
        repository.addLedger(
            title = "Upah Sopir: ${driver.name}",
            category = "SOPIR",
            amount = -driverWage,
            dayNumber = newCompany.dayCount,
        )

        // Replenish contract board automatically
        if (repository.countContracts() < 6) {
            repository.insertContracts(
                NusantaraCatalog.generateContracts(
                    count = 4,
                    currentRep = newCompany.reputation,
                    currentDay = newCompany.dayCount,
                ),
            )
        }

        val destName = IndonesiaRegions.resolveNode(trip.destinationCityId).name
        val originName = IndonesiaRegions.resolveNode(trip.originCityId).name
        repository.addNotification(
            title = "Pengiriman Tiba di Tujuan!",
            message = "${truck.nickname} tiba di $destName dari $originName. Laba bersih ${if (netProfit >= 0) "+" else ""}Rp ${netProfit / 1000}rb$loanNotice",
            category = "TIBA",
            dayNumber = newCompany.dayCount,
        )

        TeloletSoundPlayer.playArrivalChime()
        ephemeral.update {
            it.copy(
                arrivedSummaryTrip = finishedTrip,
                bannerMessage = "${truck.nickname} tiba di $destName! Bersih ${if (netProfit >= 0) "+" else ""}Rp ${netProfit / 1000}rb$loanNotice",
                bannerIsAlert = false,
            )
        }
        return newCompany
    }

    fun dispatchContract(contract: ContractEntity, truckId: Int, driverId: Int) {
        viewModelScope.launch {
            val truck = repository.getTruckById(truckId) ?: return@launch
            val driver = repository.getDriverById(driverId) ?: return@launch
            if (truck.statusEnum == TruckStatus.DI_JALAN) {
                showBanner("Truk ini sedang di perjalanan.", true)
                return@launch
            }
            if (truck.conditionPct < 15.0) {
                showBanner("Kondisi truk terlalu rusak! Servis di Garasi dulu.", true)
                return@launch
            }
            if (driver.busyTruckId != null) {
                showBanner("Sopir ini sedang bertugas.", true)
                return@launch
            }
            val company = repository.getCompany()
            dispatchContractInternal(contract, truck, driver, company?.dayCount ?: 1, isAuto = false)
        }
    }

    private suspend fun dispatchContractInternal(
        contract: ContractEntity,
        truck: TruckEntity,
        driver: DriverEntity,
        dayCount: Int,
        isAuto: Boolean,
    ): Int {
        val isOverload = contract.weightTon > truck.capacityTon
        val tripId = repository.insertTrip(
            TripEntity(
                contractTitle = contract.title,
                cargoType = contract.cargoType,
                truckId = truck.id,
                driverId = driver.id,
                originCityId = contract.originCityId,
                destinationCityId = contract.destinationCityId,
                distanceKm = contract.distanceKm,
                weightTon = contract.weightTon,
                isOverload = isOverload,
                payout = contract.payout,
                timeBonus = contract.timeBonus,
                isExpress = contract.isExpress,
            ),
        ).toInt()
        repository.updateTruck(truck.copy(status = TruckStatus.DI_JALAN.name))
        repository.updateDriver(driver.copy(busyTruckId = truck.id))
        repository.deleteContractById(contract.id)

        // Keep market fresh
        val company = repository.getCompany()
        if (company != null && repository.countContracts() < 6) {
            repository.insertContracts(
                NusantaraCatalog.generateContracts(3, company.reputation, company.dayCount),
            )
        }

        val originName = IndonesiaRegions.resolveNode(contract.originCityId).name
        val destName = IndonesiaRegions.resolveNode(contract.destinationCityId).name

        if (!isAuto) {
            ephemeral.update { it.copy(selectedTripId = tripId) }
            repository.addNotification(
                title = "Armada Berangkat",
                message = "${truck.nickname} (${driver.name}) berangkat $originName → $destName (${contract.cargoType}).",
                category = "KONTRAK",
                dayNumber = dayCount,
                relatedTripId = tripId,
            )
            showBanner(
                if (isOverload) "${truck.nickname} berangkat OVERLOAD! Hati-hati razia ODOL!"
                else "${truck.nickname} berangkat $originName → $destName!",
                isAlert = isOverload,
            )
        } else {
            // Only select if user has no active selection
            ephemeral.update {
                if (it.selectedTripId == null) it.copy(selectedTripId = tripId) else it
            }
            showBanner(
                "Auto-Kontrak: ${truck.nickname} berangkat $originName → $destName!",
                isAlert = false,
            )
        }
        return tripId
    }

    fun resolveRoadEvent(trip: TripEntity, choice: EventChoice) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val truck = repository.getTruckById(trip.truckId) ?: return@launch
            val driver = repository.getDriverById(trip.driverId) ?: return@launch

            val nextCash = max(0L, company.cash + choice.cashDelta)
            val revAdd = if (choice.cashDelta > 0) choice.cashDelta else 0L
            val expAdd = if (choice.cashDelta < 0) -choice.cashDelta else 0L
            val nextCompany = company.copy(
                cash = nextCash,
                reputation = (company.reputation + choice.reputationDelta).coerceAtLeast(0),
                totalRevenue = company.totalRevenue + revAdd,
                totalExpenses = company.totalExpenses + expAdd,
            )
            repository.upsertCompany(nextCompany)

            if (choice.cashDelta != 0L) {
                repository.addLedger(
                    title = "${trip.eventEnum?.title ?: "Kejadian Jalan"}: ${choice.label}",
                    category = if (choice.cashDelta > 0) "BONUS" else "DENDA",
                    amount = choice.cashDelta,
                    dayNumber = company.dayCount,
                )
            }

            repository.updateTruck(
                truck.copy(
                    conditionPct = (truck.conditionPct + choice.conditionDelta).coerceIn(5.0, 100.0),
                    fuelLiters = (truck.fuelLiters + choice.fuelDelta).coerceIn(0.0, truck.maxFuelLiters),
                ),
            )
            repository.updateDriver(
                driver.copy(staminaPct = (driver.staminaPct + choice.staminaDelta).coerceIn(5.0, 100.0)),
            )

            val updatedTrip = trip.copy(
                activeEventType = null,
                eventsResolved = trip.eventsResolved + 1,
                engineTempC = (trip.engineTempC + choice.tempDelta).coerceIn(68.0, 115.0),
                progressPct = (trip.progressPct + choice.progressDelta).coerceIn(0.0, 99.0),
                driveMode = if (choice.switchToHemat) DriveMode.HEMAT.name else trip.driveMode,
                eventCosts = trip.eventCosts + if (choice.cashDelta < 0) -choice.cashDelta else 0L,
                bonusEarned = trip.bonusEarned + if (choice.cashDelta > 0) choice.cashDelta else 0L,
            )
            repository.updateTrip(updatedTrip)
            showBanner("Keputusan dijalankan: ${choice.label}", isAlert = false)
        }
    }

    fun setDriveMode(trip: TripEntity, mode: DriveMode) {
        viewModelScope.launch {
            repository.updateTrip(trip.copy(driveMode = mode.name))
        }
    }

    fun triggerTelolet(trip: TripEntity) {
        val played = TeloletSoundPlayer.playTelolet(ephemeral.value.selectedTeloletIndex)
        viewModelScope.launch {
            val driver = repository.getDriverById(trip.driverId) ?: return@launch
            repository.updateDriver(driver.copy(staminaPct = (driver.staminaPct + 4.0).coerceAtMost(100.0)))
            ephemeral.update {
                it.copy(
                    teloletBurstToken = it.teloletBurstToken + 1,
                    bannerMessage = "Om Telolet Om! ${played.label} berbunyi • Semangat sopir +4%",
                    bannerIsAlert = false,
                )
            }
        }
    }

    fun selectTeloletTrack(index: Int, preview: Boolean = true) {
        ephemeral.update { it.copy(selectedTeloletIndex = index) }
        if (preview) {
            val played = TeloletSoundPlayer.playTelolet(index)
            val label = if (index == -1) "Mode Acak (${played.label})" else played.label
            showBanner("Nada telolet dipilih: $label", isAlert = false)
        }
    }

    fun toggleSoundMute() {
        val nextMuted = !ephemeral.value.isSoundMuted
        TeloletSoundPlayer.isMuted = nextMuted
        if (nextMuted) {
            TeloletSoundPlayer.stopTelolet()
        }
        ephemeral.update {
            it.copy(
                isSoundMuted = nextMuted,
                bannerMessage = if (nextMuted) "Suara efek & telolet dibisukan." else "Suara efek & telolet aktif!",
                bannerIsAlert = false,
            )
        }
    }

    fun stopAtWarungKopi(trip: TripEntity) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val cost = 65_000L
            if (company.cash < cost) {
                showBanner("Kas tidak cukup untuk mampir warung kopi!", true)
                return@launch
            }
            val driver = repository.getDriverById(trip.driverId) ?: return@launch
            repository.upsertCompany(
                company.copy(cash = company.cash - cost, totalExpenses = company.totalExpenses + cost),
            )
            repository.updateDriver(driver.copy(staminaPct = (driver.staminaPct + 32.0).coerceAtMost(100.0)))
            repository.updateTrip(
                trip.copy(
                    engineTempC = (trip.engineTempC - 16.0).coerceAtLeast(70.0),
                    eventCosts = trip.eventCosts + cost,
                ),
            )
            repository.addLedger("Warung Kopi & Istirahat (${driver.name})", "SOPIR", -cost, company.dayCount)
            showBanner("Kopi tubruk & gorengan siap! Stamina +32%, mesin adem.", false)
        }
    }

    fun emergencyRefuelOnRoad(trip: TripEntity) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val truck = repository.getTruckById(trip.truckId) ?: return@launch
            val addLiters = min(30.0, truck.maxFuelLiters - truck.fuelLiters)
            if (addLiters < 1.0) {
                showBanner("Tangki solar sudah penuh.", false)
                return@launch
            }
            val cost = (addLiters * (NusantaraCatalog.FUEL_PRICE_PER_LITER + 1_200L)).toLong()
            if (company.cash < cost) {
                showBanner("Kas tidak cukup untuk isi solar eceran.", true)
                return@launch
            }
            repository.upsertCompany(company.copy(cash = company.cash - cost, totalExpenses = company.totalExpenses + cost))
            repository.updateTruck(truck.copy(fuelLiters = truck.fuelLiters + addLiters))
            repository.updateTrip(trip.copy(eventCosts = trip.eventCosts + cost))
            repository.addLedger("Solar SPBU Lintas (${truck.nickname})", "SOLAR", -cost, company.dayCount)
            showBanner("Isi +${addLiters.roundToInt()}L solar di SPBU jalur lintas.", false)
        }
    }

    fun refuelTruck(truck: TruckEntity) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val needed = truck.maxFuelLiters - truck.fuelLiters
            if (needed < 1.0) {
                showBanner("Tangki ${truck.nickname} sudah penuh!", false)
                return@launch
            }
            val cost = (needed * NusantaraCatalog.FUEL_PRICE_PER_LITER).toLong()
            if (company.cash < cost) {
                showBanner("Kas kurang untuk isi penuh solar!", true)
                return@launch
            }
            repository.upsertCompany(company.copy(cash = company.cash - cost, totalExpenses = company.totalExpenses + cost))
            repository.updateTruck(truck.copy(fuelLiters = truck.maxFuelLiters))
            repository.addLedger("Isi Solar Penuh: ${truck.nickname}", "SOLAR", -cost, company.dayCount)
            showBanner("${truck.nickname} terisi penuh solar!", false)
        }
    }

    fun serviceTruck(truck: TruckEntity) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val damage = 100.0 - truck.conditionPct
            if (damage < 2.0) {
                showBanner("${truck.nickname} masih prima!", false)
                return@launch
            }
            val discount = 1.0 - (((company.workshopLevel - 1) * 0.15).coerceAtMost(0.45))
            val cost = (damage * 42_000.0 * discount).toLong().coerceAtLeast(150_000L)
            if (company.cash < cost) {
                showBanner("Kas kurang untuk servis bengkel!", true)
                return@launch
            }
            repository.upsertCompany(company.copy(cash = company.cash - cost, totalExpenses = company.totalExpenses + cost))
            repository.updateTruck(truck.copy(conditionPct = 100.0, status = TruckStatus.SIAP.name))
            repository.addLedger("Servis Bengkel: ${truck.nickname}", "SERVIS", -cost, company.dayCount)
            showBanner("${truck.nickname} selesai diservis 100%!", false)
        }
    }

    fun upgradeTruckPart(truck: TruckEntity, part: String) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val currentLvl = when (part) {
                "MESIN" -> truck.engineLevel
                "RADIATOR" -> truck.radiatorLevel
                else -> truck.tireLevel
            }
            if (currentLvl >= 4) {
                showBanner("Komponen sudah level maksimal!", false)
                return@launch
            }
            val cost = (currentLvl * 3_500_000L)
            if (company.cash < cost) {
                showBanner("Kas belum cukup untuk upgrade $part.", true)
                return@launch
            }
            val updated = when (part) {
                "MESIN" -> truck.copy(engineLevel = currentLvl + 1)
                "RADIATOR" -> truck.copy(radiatorLevel = currentLvl + 1)
                else -> truck.copy(tireLevel = currentLvl + 1)
            }
            repository.upsertCompany(company.copy(cash = company.cash - cost, totalExpenses = company.totalExpenses + cost))
            repository.updateTruck(updated)
            repository.addLedger("Upgrade $part Lv.${currentLvl + 1}: ${truck.nickname}", "UPGRADE", -cost, company.dayCount)
            showBanner("Upgrade $part ${truck.nickname} ke Lv.${currentLvl + 1} berhasil!", false)
        }
    }

    fun buyTruck(spec: TruckSpec) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val trucksCount = uiState.value.trucks.size
            val slotCap = 1 + company.garageLevel
            if (trucksCount >= slotCap) {
                showBanner("Slot garasi penuh! Ekspansi garasi dulu.", true)
                return@launch
            }
            if (company.reputation < spec.minReputation) {
                showBanner("Reputasi belum cukup (${spec.minReputation}★ diperlukan).", true)
                return@launch
            }
            if (company.cash < spec.price) {
                showBanner("Kas belum cukup untuk membeli ${spec.modelName}.", true)
                return@launch
            }
            val plate = "B ${Random.nextInt(1000, 9999)} ${listOf("TN", "NJ", "XP", "KR").random()}"
            val nickname = when (spec.catalogId) {
                "canter_kayu" -> "Canter Cabai #${trucksCount + 1}"
                "giga_box" -> "Giga Express #${trucksCount + 1}"
                "hino_ranger" -> "Ranger Lintas #${trucksCount + 1}"
                "fuso_wingbox" -> "Wingbox Sultan #${trucksCount + 1}"
                "actros_trailer" -> "Actros Raja #${trucksCount + 1}"
                else -> "Colt Pekerja #${trucksCount + 1}"
            }
            repository.insertTruck(
                TruckEntity(
                    catalogId = spec.catalogId,
                    nickname = nickname,
                    modelName = spec.modelName,
                    plateNumber = plate,
                    bodyType = spec.bodyType.name,
                    capacityTon = spec.capacityTon,
                    maxFuelLiters = spec.maxFuelLiters,
                    fuelLiters = spec.maxFuelLiters,
                    conditionPct = 100.0,
                    odometerKm = 0,
                    baseSpeedKmh = spec.baseSpeedKmh,
                    fuelBurnPer100Km = spec.fuelBurnPer100Km,
                    colorHex = spec.colorHex,
                ),
            )
            repository.upsertCompany(
                company.copy(cash = company.cash - spec.price, totalExpenses = company.totalExpenses + spec.price),
            )
            repository.addLedger("Pembelian Armada: ${spec.modelName}", "ARMADA", -spec.price, company.dayCount)
            TeloletSoundPlayer.playArrivalChime()
            showBanner("${spec.modelName} masuk garasi! Siap jalan.", false)
        }
    }

    fun buyTruckOnCredit(spec: TruckSpec) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val trucksCount = uiState.value.trucks.size
            val slotCap = 1 + company.garageLevel
            if (trucksCount >= slotCap) {
                showBanner("Slot garasi penuh! Ekspansi garasi dulu.", true)
                return@launch
            }
            if (company.reputation < spec.minReputation) {
                showBanner("Reputasi belum cukup (${spec.minReputation}★ diperlukan).", true)
                return@launch
            }
            val activeLoans = repository.getActiveLoans()
            if (activeLoans.size >= NusantaraCatalog.MAX_ACTIVE_LOANS) {
                showBanner("Maksimal ${NusantaraCatalog.MAX_ACTIVE_LOANS} kredit aktif! Lunasi dulu salah satunya.", true)
                return@launch
            }
            val dp = (spec.price * NusantaraCatalog.LOAN_DP_RATE).toLong()
            if (company.cash < dp) {
                showBanner("Kas belum cukup untuk DP 30% (${dp / 1_000_000}jt).", true)
                return@launch
            }
            val principal = spec.price - dp
            val totalWithFee = (principal * (1.0 + NusantaraCatalog.LOAN_FEE_RATE)).toLong()
            val installment = (totalWithFee + NusantaraCatalog.LOAN_INSTALLMENTS - 1) / NusantaraCatalog.LOAN_INSTALLMENTS

            val plate = "B ${Random.nextInt(1000, 9999)} ${listOf("TN", "NJ", "XP", "KR").random()}"
            val nickname = when (spec.catalogId) {
                "canter_kayu" -> "Canter Kredit #${trucksCount + 1}"
                "giga_box" -> "Giga Leasing #${trucksCount + 1}"
                "hino_ranger" -> "Ranger Kredit #${trucksCount + 1}"
                "fuso_wingbox" -> "Wingbox Leasing #${trucksCount + 1}"
                "actros_trailer" -> "Actros Sultan #${trucksCount + 1}"
                else -> "Colt Kredit #${trucksCount + 1}"
            }
            val newTruckId = repository.insertTruck(
                TruckEntity(
                    catalogId = spec.catalogId,
                    nickname = nickname,
                    modelName = spec.modelName,
                    plateNumber = plate,
                    bodyType = spec.bodyType.name,
                    capacityTon = spec.capacityTon,
                    maxFuelLiters = spec.maxFuelLiters,
                    fuelLiters = spec.maxFuelLiters,
                    conditionPct = 100.0,
                    odometerKm = 0,
                    baseSpeedKmh = spec.baseSpeedKmh,
                    fuelBurnPer100Km = spec.fuelBurnPer100Km,
                    colorHex = spec.colorHex,
                ),
            ).toInt()
            repository.insertLoan(
                TruckLoanEntity(
                    truckId = newTruckId,
                    truckModelName = spec.modelName,
                    principalAmount = principal,
                    downPaymentPaid = dp,
                    totalLoanWithFee = totalWithFee,
                    installmentAmount = installment,
                    installmentsTotal = NusantaraCatalog.LOAN_INSTALLMENTS,
                    installmentsPaid = 0,
                ),
            )
            repository.upsertCompany(
                company.copy(cash = company.cash - dp, totalExpenses = company.totalExpenses + dp),
            )
            repository.addLedger("DP Kredit 30%: ${spec.modelName}", "KREDIT", -dp, company.dayCount)
            TeloletSoundPlayer.playArrivalChime()
            showBanner("${spec.modelName} diambil kredit! Cicilan otomatis per pengiriman selesai.", false)
        }
    }

    fun payLoanInstallment(loan: TruckLoanEntity) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val due = min(loan.installmentAmount, loan.remainingBalance)
            if (due <= 0L) return@launch
            if (company.cash < due) {
                showBanner("Kas belum cukup untuk membayar 1 cicilan.", true)
                return@launch
            }
            val updated = loan.copy(installmentsPaid = loan.installmentsPaid + 1)
            repository.updateLoan(updated)
            repository.upsertCompany(
                company.copy(cash = company.cash - due, totalExpenses = company.totalExpenses + due),
            )
            repository.addLedger(
                "Bayar Cicilan (${updated.installmentsPaid}/${updated.installmentsTotal}): ${loan.truckModelName}",
                "KREDIT",
                -due,
                company.dayCount,
            )
            if (updated.isPaidOff) {
                TeloletSoundPlayer.playArrivalChime()
                showBanner("Selamat! Kredit ${loan.truckModelName} LUNAS!", false)
            } else {
                showBanner("Cicilan dibayar! Sisa ${updated.installmentsRemaining}x lagi.", false)
            }
        }
    }

    fun payOffLoan(loan: TruckLoanEntity) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val remaining = loan.remainingBalance
            if (remaining <= 0L) return@launch
            if (company.cash < remaining) {
                showBanner("Kas belum cukup untuk melunasi seluruh sisa kredit.", true)
                return@launch
            }
            repository.updateLoan(loan.copy(installmentsPaid = loan.installmentsTotal))
            repository.upsertCompany(
                company.copy(cash = company.cash - remaining, totalExpenses = company.totalExpenses + remaining),
            )
            repository.addLedger("Pelunasan Kredit: ${loan.truckModelName}", "KREDIT", -remaining, company.dayCount)
            TeloletSoundPlayer.playArrivalChime()
            showBanner("Kredit ${loan.truckModelName} LUNAS sepenuhnya!", false)
        }
    }

    fun hireDriver(driver: DriverEntity) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            if (company.cash < driver.hireCost) {
                showBanner("Kas belum cukup untuk merekrut ${driver.name}.", true)
                return@launch
            }
            repository.updateDriver(driver.copy(hired = true))
            repository.upsertCompany(
                company.copy(cash = company.cash - driver.hireCost, totalExpenses = company.totalExpenses + driver.hireCost),
            )
            repository.addLedger("Rekrut Sopir: ${driver.name}", "SOPIR", -driver.hireCost, company.dayCount)
            showBanner("${driver.name} resmi bergabung dengan armada!", false)
        }
    }

    fun restDriver(driver: DriverEntity) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val cost = 90_000L
            if (driver.staminaPct >= 99.0) {
                showBanner("${driver.name} sudah sangat bugar.", false)
                return@launch
            }
            if (company.cash < cost) {
                showBanner("Kas tidak cukup.", true)
                return@launch
            }
            repository.updateDriver(driver.copy(staminaPct = 100.0))
            repository.upsertCompany(company.copy(cash = company.cash - cost, totalExpenses = company.totalExpenses + cost))
            repository.addLedger("Istirahat & Vitamin: ${driver.name}", "SOPIR", -cost, company.dayCount)
            showBanner("${driver.name} kembali fit 100%!", false)
        }
    }

    fun expandGarage() {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            if (company.garageLevel >= 6) {
                showBanner("Garasi sudah kapasitas maksimal!", false)
                return@launch
            }
            val cost = company.garageLevel * 14_000_000L
            if (company.cash < cost) {
                showBanner("Kas belum cukup untuk perluasan garasi.", true)
                return@launch
            }
            repository.upsertCompany(
                company.copy(
                    garageLevel = company.garageLevel + 1,
                    cash = company.cash - cost,
                    totalExpenses = company.totalExpenses + cost,
                ),
            )
            repository.addLedger("Ekspansi Garasi Lv.${company.garageLevel + 1}", "UPGRADE", -cost, company.dayCount)
            showBanner("Garasi diperluas! Kini muat ${company.garageLevel + 2} truk.", false)
        }
    }

    fun upgradeWorkshop() {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            if (company.workshopLevel >= 4) {
                showBanner("Bengkel mandiri sudah level maksimal!", false)
                return@launch
            }
            val cost = company.workshopLevel * 9_500_000L
            if (company.cash < cost) {
                showBanner("Kas belum cukup untuk upgrade bengkel.", true)
                return@launch
            }
            repository.upsertCompany(
                company.copy(
                    workshopLevel = company.workshopLevel + 1,
                    cash = company.cash - cost,
                    totalExpenses = company.totalExpenses + cost,
                ),
            )
            repository.addLedger("Upgrade Bengkel Mandiri Lv.${company.workshopLevel + 1}", "UPGRADE", -cost, company.dayCount)
            showBanner("Bengkel meningkat! Diskon servis kini ${company.workshopLevel * 15}%.", false)
        }
    }

    fun refreshContracts() {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            repository.clearContracts()
            repository.insertContracts(
                NusantaraCatalog.generateContracts(8, company.reputation, company.dayCount),
            )
            showBanner("Daftar kontrak baru dari 38 provinsi Nusantara dimuat!", false)
        }
    }

    fun washTruck(truck: TruckEntity) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            if (truck.cleanlinessPct >= 98.0) {
                showBanner("${truck.nickname} sudah bersih mengkilap!", false)
                return@launch
            }
            val cost = NusantaraCatalog.WASH_TRUCK_COST
            if (company.cash < cost) {
                showBanner("Kas belum cukup untuk cuci truk (Rp ${cost / 1000}rb).", true)
                return@launch
            }
            repository.upsertCompany(
                company.copy(cash = company.cash - cost, totalExpenses = company.totalExpenses + cost),
            )
            repository.updateTruck(truck.copy(cleanlinessPct = 100.0))
            repository.addLedger("Cuci Truk Doorsmeer: ${truck.nickname}", "SERVIS", -cost, company.dayCount)
            repository.addNotification(
                title = "Truk Selesai Dicuci",
                message = "${truck.nickname} sudah dicuci bersih mengkilap (-Rp ${cost / 1000}rb).",
                category = "CUCI",
                dayNumber = company.dayCount,
            )
            showBanner("${truck.nickname} bersih mengkilap 100%!", false)
        }
    }

    fun updateCompanyProfile(name: String, ownerName: String, hqCity: String) {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val cleanName = name.trim().ifBlank { company.name }
            val cleanOwner = ownerName.trim().ifBlank { company.ownerName }
            val cleanHq = hqCity.trim().ifBlank { company.hqCity }
            repository.upsertCompany(
                company.copy(
                    name = cleanName,
                    ownerName = cleanOwner,
                    hqCity = cleanHq,
                ),
            )
            repository.addNotification(
                title = "Profil Usaha Diperbarui",
                message = "Nama usaha kini \"$cleanName\" • Pemilik: $cleanOwner • Markas: $cleanHq.",
                category = "SISTEM",
                dayNumber = company.dayCount,
            )
            showBanner("Profil usaha \"$cleanName\" tersimpan!", false)
        }
    }

    fun toggleAutoAcceptContracts() {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val next = !company.autoAcceptContracts
            repository.upsertCompany(company.copy(autoAcceptContracts = next))
            showBanner(
                if (next) "Auto-Terima Kontrak AKTIF! Armada siap akan otomatis berangkat."
                else "Auto-Terima Kontrak dimatikan.",
                isAlert = false,
            )
        }
    }

    fun toggleAutoRefuel() {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val next = !company.autoRefuel
            repository.upsertCompany(company.copy(autoRefuel = next))
            showBanner(
                if (next) "Sopir otomatis isi solar AKTIF." else "Isi solar otomatis dimatikan.",
                isAlert = false,
            )
        }
    }

    fun toggleAutoWorkshop() {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val next = !company.autoWorkshop
            repository.upsertCompany(company.copy(autoWorkshop = next))
            showBanner(
                if (next) "Sopir otomatis ke bengkel AKTIF." else "Servis bengkel otomatis dimatikan.",
                isAlert = false,
            )
        }
    }

    fun toggleAutoWash() {
        viewModelScope.launch {
            val company = repository.getCompany() ?: return@launch
            val next = !company.autoWash
            repository.upsertCompany(company.copy(autoWash = next))
            showBanner(
                if (next) "Sopir otomatis cuci truk AKTIF." else "Cuci truk otomatis dimatikan.",
                isAlert = false,
            )
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotifications()
            showBanner("Semua notifikasi telah dibersihkan.", false)
        }
    }

    fun setSimSpeed(speed: Int) {
        ephemeral.update { it.copy(simSpeed = speed) }
    }

    fun selectTrip(tripId: Int) {
        ephemeral.update { it.copy(selectedTripId = tripId) }
    }

    fun dismissBanner() {
        ephemeral.update { it.copy(bannerMessage = null) }
    }

    fun dismissArrivedSummary() {
        ephemeral.update { it.copy(arrivedSummaryTrip = null) }
    }

    fun resetGame() {
        viewModelScope.launch {
            repository.resetGame()
            ephemeral.value = LocalEphemeralState(
                bannerMessage = "Permainan dimulai ulang dari awal.",
                bannerIsAlert = false,
            )
        }
    }

    private fun showBanner(message: String, isAlert: Boolean) {
        ephemeral.update { it.copy(bannerMessage = message, bannerIsAlert = isAlert) }
    }

    override fun onCleared() {
        super.onCleared()
        TeloletSoundPlayer.stopTelolet()
    }
}
