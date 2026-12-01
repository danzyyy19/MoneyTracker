package com.servvo.moneytracker

import android.app.Application
import com.servvo.moneytracker.data.AppUpdateManager
import com.servvo.moneytracker.data.MoneyRepository
import com.servvo.moneytracker.data.local.AppPreferences
import com.servvo.moneytracker.data.local.MoneyTrackerDatabase

class MoneyTrackerApp : Application() {

    lateinit var repository: MoneyRepository
        private set

    lateinit var updateManager: AppUpdateManager
        private set

    override fun onCreate() {
        super.onCreate()
        val database = MoneyTrackerDatabase.build(this)
        val preferences = AppPreferences(this)
        repository = MoneyRepository(database, preferences)
        updateManager = AppUpdateManager(this)
    }
}
