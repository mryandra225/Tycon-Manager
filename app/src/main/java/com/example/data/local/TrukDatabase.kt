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
    ],
    version = 2,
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

        fun getInstance(context: Context): TrukDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TrukDatabase::class.java,
                    "truk_nusantara.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
