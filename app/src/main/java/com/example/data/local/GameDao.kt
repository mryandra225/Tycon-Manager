package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CompanyEntity
import com.example.data.model.ContractEntity
import com.example.data.model.DriverEntity
import com.example.data.model.LedgerEntity
import com.example.data.model.TripEntity
import com.example.data.model.TruckEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    // Company
    @Query("SELECT * FROM company WHERE id = 1")
    fun observeCompany(): Flow<CompanyEntity?>

    @Query("SELECT * FROM company WHERE id = 1")
    suspend fun getCompany(): CompanyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompany(company: CompanyEntity)

    // Trucks
    @Query("SELECT * FROM trucks ORDER BY id ASC")
    fun observeTrucks(): Flow<List<TruckEntity>>

    @Query("SELECT * FROM trucks WHERE id = :id")
    suspend fun getTruckById(id: Int): TruckEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTruck(truck: TruckEntity): Long

    @Update
    suspend fun updateTruck(truck: TruckEntity)

    @Query("DELETE FROM trucks")
    suspend fun clearTrucks()

    // Drivers
    @Query("SELECT * FROM drivers ORDER BY hired DESC, id ASC")
    fun observeDrivers(): Flow<List<DriverEntity>>

    @Query("SELECT * FROM drivers WHERE id = :id")
    suspend fun getDriverById(id: Int): DriverEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriver(driver: DriverEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrivers(drivers: List<DriverEntity>)

    @Update
    suspend fun updateDriver(driver: DriverEntity)

    @Query("DELETE FROM drivers")
    suspend fun clearDrivers()

    // Contracts
    @Query("SELECT * FROM contracts ORDER BY id DESC")
    fun observeContracts(): Flow<List<ContractEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContracts(contracts: List<ContractEntity>)

    @Query("DELETE FROM contracts WHERE id = :id")
    suspend fun deleteContractById(id: Int)

    @Query("DELETE FROM contracts")
    suspend fun clearContracts()

    @Query("SELECT COUNT(*) FROM contracts")
    suspend fun countContracts(): Int

    // Trips
    @Query("SELECT * FROM trips WHERE completed = 0 ORDER BY id ASC")
    fun observeActiveTrips(): Flow<List<TripEntity>>

    @Query("SELECT * FROM trips WHERE completed = 1 ORDER BY id DESC LIMIT 20")
    fun observeCompletedTrips(): Flow<List<TripEntity>>

    @Query("SELECT * FROM trips WHERE id = :id")
    suspend fun getTripById(id: Int): TripEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripEntity): Long

    @Update
    suspend fun updateTrip(trip: TripEntity)

    @Query("DELETE FROM trips")
    suspend fun clearTrips()

    // Ledger
    @Query("SELECT * FROM ledger ORDER BY id DESC LIMIT 50")
    fun observeLedger(): Flow<List<LedgerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedger(entry: LedgerEntity)

    @Query("DELETE FROM ledger")
    suspend fun clearLedger()

    // Truck Loans (Leasing / Kredit)
    @Query("SELECT * FROM truck_loans WHERE installmentsPaid < installmentsTotal ORDER BY id ASC")
    fun observeActiveLoans(): Flow<List<com.example.data.model.TruckLoanEntity>>

    @Query("SELECT * FROM truck_loans WHERE installmentsPaid < installmentsTotal ORDER BY id ASC")
    suspend fun getActiveLoans(): List<com.example.data.model.TruckLoanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoan(loan: com.example.data.model.TruckLoanEntity): Long

    @Update
    suspend fun updateLoan(loan: com.example.data.model.TruckLoanEntity)

    @Query("DELETE FROM truck_loans")
    suspend fun clearLoans()

    // Persistent Bell Notifications
    @Query("SELECT * FROM notifications ORDER BY id DESC LIMIT 60")
    fun observeNotifications(): Flow<List<com.example.data.model.NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: com.example.data.model.NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE isRead = 0")
    suspend fun markAllNotificationsRead()

    @Query("DELETE FROM notifications")
    suspend fun clearNotifications()
}
