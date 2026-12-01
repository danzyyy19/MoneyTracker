package com.danzyyy.moneytracker

import android.app.Application
import com.danzyyy.moneytracker.data.AppUpdateManager
import com.danzyyy.moneytracker.data.BillingStatementExporter
import com.danzyyy.moneytracker.data.MoneyRepository
import com.danzyyy.moneytracker.data.local.AppPreferences
import com.danzyyy.moneytracker.data.local.MoneyTrackerDatabase

class MoneyTrackerApp : Application() {

    lateinit var repository: MoneyRepository
        private set

    lateinit var updateManager: AppUpdateManager
        private set

    lateinit var statementExporter: BillingStatementExporter
        private set

    override fun onCreate() {
        super.onCreate()
        val database = MoneyTrackerDatabase.build(this)
        val preferences = AppPreferences(this)
        repository = MoneyRepository(database, preferences)
        updateManager = AppUpdateManager(this)
        statementExporter = BillingStatementExporter(this)
    }
}
