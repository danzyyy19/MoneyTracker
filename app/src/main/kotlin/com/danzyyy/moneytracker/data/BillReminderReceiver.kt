package com.danzyyy.moneytracker.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.danzyyy.moneytracker.data.local.AppPreferences
import com.danzyyy.moneytracker.data.local.MoneyTrackerDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BillReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val appCtx = context.applicationContext
        val pendingResult = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val preferences = AppPreferences(appCtx)
                val prefs = preferences.prefsFlow.first()
                val manager = BillReminderManager(appCtx)

                if (!prefs.billRemindersEnabled) {
                    manager.cancelDailyReminder()
                    return@launch
                }

                when (action) {
                    Intent.ACTION_BOOT_COMPLETED,
                    Intent.ACTION_MY_PACKAGE_REPLACED,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED -> {
                        manager.scheduleDailyReminder()
                    }
                    BillReminderManager.ACTION_BILL_REMINDER -> {
                        val db = MoneyTrackerDatabase.build(appCtx)
                        try {
                            manager.checkAndPostReminder(db, preferences, manualCheck = false)
                        } finally {
                            runCatching { db.close() }
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
