package com.servvo.moneytracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        SavingsGoalEntity::class,
        RecurringBillEntity::class,
        DebtRecordEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MoneyTrackerDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun goalDao(): GoalDao
    abstract fun recurringBillDao(): RecurringBillDao
    abstract fun debtDao(): DebtDao

    companion object {
        fun build(context: Context): MoneyTrackerDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                MoneyTrackerDatabase::class.java,
                "money_tracker.db"
            )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
    }
}
