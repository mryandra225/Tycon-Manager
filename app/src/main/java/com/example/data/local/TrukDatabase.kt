package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CompanyEntity
import com.example.data.model.ContractEntity
import com.example.data.model.DriverEntity
import com.example.data.model.LedgerEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.TripEntity
import com.example.data.model.TruckEntity
import com.example.data.model.TruckLoanEntity

@Database(
    entities = [
        CompanyEntity::class,
        TruckEntity::class,
        DriverEntity::class,
        ContractEntity::class,
        TripEntity::class,
        LedgerEntity::class,
        TruckLoanEntity::class,
        NotificationEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class TrukDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: TrukDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `truck_loans` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `truckId` INTEGER NOT NULL,
                        `truckModelName` TEXT NOT NULL,
                        `principalAmount` INTEGER NOT NULL,
                        `downPaymentPaid` INTEGER NOT NULL,
                        `totalLoanWithFee` INTEGER NOT NULL,
                        `installmentAmount` INTEGER NOT NULL,
                        `installmentsTotal` INTEGER NOT NULL,
                        `installmentsPaid` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `company` ADD COLUMN `ownerName` TEXT NOT NULL DEFAULT 'Juragan Nusantara'")
                db.execSQL("ALTER TABLE `company` ADD COLUMN `hqCity` TEXT NOT NULL DEFAULT 'Kota Surabaya'")
                db.execSQL("ALTER TABLE `company` ADD COLUMN `autoAcceptContracts` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `company` ADD COLUMN `autoRefuel` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `company` ADD COLUMN `autoWorkshop` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `company` ADD COLUMN `autoWash` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `trucks` ADD COLUMN `cleanlinessPct` REAL NOT NULL DEFAULT 94.0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `notifications` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `message` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `isRead` INTEGER NOT NULL,
                        `relatedTripId` INTEGER,
                        `dayNumber` INTEGER NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        fun getInstance(context: Context): TrukDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TrukDatabase::class.java,
                    "truk_nusantara.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
