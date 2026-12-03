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
        CreditPaymentEntity::class,
        BillingContactEntity::class
    ],
    version = 8,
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
    abstract fun billingContactDao(): BillingContactDao

    companion object {
        private fun hasColumn(db: SupportSQLiteDatabase, table: String, column: String): Boolean {
            db.query("PRAGMA table_info(`$table`)").use { cursor ->
                val nameIdx = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (nameIdx >= 0 && cursor.getString(nameIdx) == column) return true
                }
            }
            return false
        }

        private fun ensureV3TablesAndColumns(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS accounts (
                    id TEXT NOT NULL PRIMARY KEY,
                    name TEXT NOT NULL,
                    shortName TEXT NOT NULL,
                    hint TEXT NOT NULL,
                    kind TEXT NOT NULL,
                    balance INTEGER NOT NULL,
                    sortOrder INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS categories (
                    id TEXT NOT NULL PRIMARY KEY,
                    name TEXT NOT NULL,
                    isIncome INTEGER NOT NULL,
                    iconKey TEXT NOT NULL,
                    budgetCap INTEGER NOT NULL,
                    sortOrder INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS transactions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    type TEXT NOT NULL,
                    amount INTEGER NOT NULL,
                    categoryId TEXT NOT NULL,
                    categoryName TEXT NOT NULL,
                    iconKey TEXT NOT NULL,
                    accountId TEXT NOT NULL,
                    toAccountId TEXT,
                    title TEXT NOT NULL,
                    occurredAtMillis INTEGER NOT NULL,
                    isCreditPayment INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
            if (!hasColumn(db, "transactions", "isCreditPayment")) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN isCreditPayment INTEGER NOT NULL DEFAULT 0")
            }

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS savings_goals (
                    id TEXT NOT NULL PRIMARY KEY,
                    name TEXT NOT NULL,
                    savedAmount INTEGER NOT NULL,
                    targetAmount INTEGER NOT NULL,
                    etaLabel TEXT NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS recurring_bills (
                    id TEXT NOT NULL PRIMARY KEY,
                    title TEXT NOT NULL,
                    dueLabel TEXT NOT NULL,
                    amount INTEGER NOT NULL,
                    accountId TEXT NOT NULL,
                    paid INTEGER NOT NULL,
                    paymentFacilityId TEXT NOT NULL DEFAULT ''
                )
                """.trimIndent()
            )
            if (!hasColumn(db, "recurring_bills", "paymentFacilityId")) {
                db.execSQL("ALTER TABLE recurring_bills ADD COLUMN paymentFacilityId TEXT NOT NULL DEFAULT ''")
            }
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS debt_records (
                    id TEXT NOT NULL PRIMARY KEY,
                    personName TEXT NOT NULL,
                    note TEXT NOT NULL,
                    isReceivable INTEGER NOT NULL,
                    amount INTEGER NOT NULL,
                    paidAmount INTEGER NOT NULL DEFAULT 0,
                    dueDateLabel TEXT NOT NULL DEFAULT '',
                    settled INTEGER NOT NULL
                )
                """.trimIndent()
            )
            if (!hasColumn(db, "debt_records", "paidAmount")) {
                db.execSQL("ALTER TABLE debt_records ADD COLUMN paidAmount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE debt_records SET paidAmount = amount WHERE settled = 1")
            }
            if (!hasColumn(db, "debt_records", "dueDateLabel")) {
                db.execSQL("ALTER TABLE debt_records ADD COLUMN dueDateLabel TEXT NOT NULL DEFAULT ''")
            }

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
                    createdAtMillis INTEGER NOT NULL,
                    responsiblePerson TEXT NOT NULL DEFAULT '',
                    isPreExisting INTEGER NOT NULL DEFAULT 0,
                    startingInstallmentNumber INTEGER NOT NULL DEFAULT 1,
                    purchaseDateMillis INTEGER NOT NULL DEFAULT 0,
                    note TEXT NOT NULL DEFAULT '',
                    fixedMonthlyAmount INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
            if (!hasColumn(db, "credit_plans", "responsiblePerson")) {
                db.execSQL("ALTER TABLE credit_plans ADD COLUMN responsiblePerson TEXT NOT NULL DEFAULT ''")
            }
            if (!hasColumn(db, "credit_plans", "isPreExisting")) {
                db.execSQL("ALTER TABLE credit_plans ADD COLUMN isPreExisting INTEGER NOT NULL DEFAULT 0")
            }
            if (!hasColumn(db, "credit_plans", "startingInstallmentNumber")) {
                db.execSQL("ALTER TABLE credit_plans ADD COLUMN startingInstallmentNumber INTEGER NOT NULL DEFAULT 1")
            }
            if (!hasColumn(db, "credit_plans", "purchaseDateMillis")) {
                db.execSQL("ALTER TABLE credit_plans ADD COLUMN purchaseDateMillis INTEGER NOT NULL DEFAULT 0")
            }
            if (!hasColumn(db, "credit_plans", "note")) {
                db.execSQL("ALTER TABLE credit_plans ADD COLUMN note TEXT NOT NULL DEFAULT ''")
            }
            if (!hasColumn(db, "credit_plans", "fixedMonthlyAmount")) {
                db.execSQL("ALTER TABLE credit_plans ADD COLUMN fixedMonthlyAmount INTEGER NOT NULL DEFAULT 0")
            }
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
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS billing_contacts (
                    id TEXT NOT NULL PRIMARY KEY,
                    name TEXT NOT NULL,
                    phone TEXT NOT NULL DEFAULT '',
                    email TEXT NOT NULL DEFAULT '',
                    note TEXT NOT NULL DEFAULT ''
                )
                """.trimIndent()
            )
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_1_3 = object : Migration(1, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_1_4 = object : Migration(1, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_2_4 = object : Migration(2, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_1_5 = object : Migration(1, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_2_5 = object : Migration(2, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_3_5 = object : Migration(3, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_1_6 = object : Migration(1, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_2_6 = object : Migration(2, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_3_6 = object : Migration(3, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_4_6 = object : Migration(4, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_1_7 = object : Migration(1, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_2_7 = object : Migration(2, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_3_7 = object : Migration(3, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_4_7 = object : Migration(4, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_5_7 = object : Migration(5, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_1_8 = object : Migration(1, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_2_8 = object : Migration(2, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_3_8 = object : Migration(3, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_4_8 = object : Migration(4, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_5_8 = object : Migration(5, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        val MIGRATION_6_8 = object : Migration(6, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureV3TablesAndColumns(db)
            }
        }

        fun build(context: Context): MoneyTrackerDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                MoneyTrackerDatabase::class.java,
                "money_tracker.db"
            )
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_1_3,
                    MIGRATION_1_4,
                    MIGRATION_1_5,
                    MIGRATION_1_6,
                    MIGRATION_1_7,
                    MIGRATION_1_8,
                    MIGRATION_2_3,
                    MIGRATION_2_4,
                    MIGRATION_2_5,
                    MIGRATION_2_6,
                    MIGRATION_2_7,
                    MIGRATION_2_8,
                    MIGRATION_3_4,
                    MIGRATION_3_5,
                    MIGRATION_3_6,
                    MIGRATION_3_7,
                    MIGRATION_3_8,
                    MIGRATION_4_5,
                    MIGRATION_4_6,
                    MIGRATION_4_7,
                    MIGRATION_4_8,
                    MIGRATION_5_6,
                    MIGRATION_5_7,
                    MIGRATION_5_8,
                    MIGRATION_6_7,
                    MIGRATION_6_8,
                    MIGRATION_7_8
                )
                .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                .build()
        }
    }
}
