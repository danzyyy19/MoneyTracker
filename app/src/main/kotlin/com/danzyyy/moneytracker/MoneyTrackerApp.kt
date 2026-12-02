package com.danzyyy.moneytracker

import android.app.Application
import com.danzyyy.moneytracker.data.AppUpdateManager
import com.danzyyy.moneytracker.data.BillReminderManager
import com.danzyyy.moneytracker.data.BillingStatementExporter
import com.danzyyy.moneytracker.data.ExportFileManager
import com.danzyyy.moneytracker.data.MoneyRepository
import com.danzyyy.moneytracker.data.local.AppPreferences
import com.danzyyy.moneytracker.data.local.MoneyTrackerDatabase

class MoneyTrackerApp : Application() {

    lateinit var database: MoneyTrackerDatabase
        private set

    lateinit var preferences: AppPreferences
        private set

    lateinit var repository: MoneyRepository
        private set

    lateinit var updateManager: AppUpdateManager
        private set

    lateinit var statementExporter: BillingStatementExporter
        private set

    lateinit var billReminderManager: BillReminderManager
        private set

    lateinit var exportFileManager: ExportFileManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = MoneyTrackerDatabase.build(this)
        preferences = AppPreferences(this)
        repository = MoneyRepository(database, preferences)
        updateManager = AppUpdateManager(this)
        statementExporter = BillingStatementExporter(this)
        billReminderManager = BillReminderManager(this).apply {
            ensureNotificationChannel()
        }
        exportFileManager = ExportFileManager(this).apply {
            ensureBackupChannel()
        }
    }
}
