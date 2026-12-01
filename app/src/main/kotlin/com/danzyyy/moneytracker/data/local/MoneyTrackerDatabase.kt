package com.danzyyy.moneytracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        SavingsGoalEntity::class,
        RecurringBillEntity::class,
        DebtRecordEntity::class,
        CreditFacilityEntity::class,
        CreditPlanEntity::class,
        CreditPaymentEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MoneyTrackerDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun goalDao(): GoalDao
    abstract fun recurringBillDao(): RecurringBillDao
    abstract fun debtDao(): DebtDao
    abstract fun creditFacilityDao(): CreditFacilityDao
    abstract fun creditPlanDao(): CreditPlanDao
    abstract fun creditPaymentDao(): CreditPaymentDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN isCreditPayment INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE debt_records ADD COLUMN paidAmount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE debt_records ADD COLUMN dueDateLabel TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE debt_records SET paidAmount = amount WHERE settled = 1")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS credit_facilities (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        kind TEXT NOT NULL,
                        creditLimit INTEGER NOT NULL,
                        statementDay INTEGER NOT NULL,
                        dueDaysAfterStatement INTEGER NOT NULL,
                        monthlyFee INTEGER NOT NULL,
                        feeLabel TEXT NOT NULL,
                        initialCarryBalance INTEGER NOT NULL,
                        sortOrder INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS credit_plans (
                        id TEXT NOT NULL PRIMARY KEY,
                        facilityId TEXT NOT NULL,
                        kind TEXT NOT NULL,
                        title TEXT NOT NULL,
                        principalAmount INTEGER NOT NULL,
                        tenorMonths INTEGER NOT NULL,
                        interestRateMonthlyPct REAL NOT NULL,
                        adminFee INTEGER NOT NULL,
                        adminFeeMode TEXT NOT NULL,
                        startYearMonth TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS credit_payments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        facilityId TEXT NOT NULL,
                        cycleYearMonth TEXT NOT NULL,
                        amount INTEGER NOT NULL,
                        fromAccountId TEXT NOT NULL,
                        transactionId INTEGER,
                        paidAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun build(context: Context): MoneyTrackerDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                MoneyTrackerDatabase::class.java,
                "money_tracker.db"
            )
                .addMigrations(MIGRATION_2_3)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
    }
}
