package com.danzyyy.moneytracker.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.danzyyy.moneytracker.MoneyTrackerApp
import com.danzyyy.moneytracker.data.local.AppPreferences
import com.danzyyy.moneytracker.data.local.MoneyTrackerDatabase
import com.danzyyy.moneytracker.widget.NearestBillWidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * Worker harian & tunda (WorkManager — Fase 5) untuk pengingat jatuh tempo H-7/H-3/H-1/Hari H
 * sekaligus memperbarui widget Glance "Tagihan terdekat".
 */
class BillReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val isSnoozedTrigger = inputData.getBoolean(KEY_IS_SNOOZE, false)
        val app = applicationContext as? MoneyTrackerApp
        val prefsStore = app?.preferences ?: AppPreferences(applicationContext)
        val prefs = prefsStore.prefsFlow.first()
        if (!prefs.billRemindersEnabled) {
            return@withContext Result.success()
        }

        val db = app?.database ?: MoneyTrackerDatabase.build(applicationContext)
        try {
            val manager = BillReminderManager(applicationContext)
            manager.checkAndPostReminder(
                db = db,
                preferences = prefsStore,
                manualCheck = isSnoozedTrigger
            )
            NearestBillWidgetUpdater.refresh(applicationContext)
            Result.success()
        } catch (_: Throwable) {
            Result.retry()
        } finally {
            if (app == null) {
                runCatching { db.close() }
            }
        }
    }

    companion object {
        const val PERIODIC_WORK_NAME = "moneytracker_daily_bill_reminders"
        const val SNOOZE_WORK_NAME = "moneytracker_snoozed_bill_reminder"
        const val KEY_IS_SNOOZE = "is_snooze"
    }
}

object BillReminderScheduler {
    fun sync(context: Context, enabled: Boolean) {
        val wm = WorkManager.getInstance(context.applicationContext)
        if (enabled) {
            val request = PeriodicWorkRequestBuilder<BillReminderWorker>(
                repeatInterval = 24,
                repeatIntervalTimeUnit = TimeUnit.HOURS
            ).build()
            wm.enqueueUniquePeriodicWork(
                BillReminderWorker.PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        } else {
            wm.cancelUniqueWork(BillReminderWorker.PERIODIC_WORK_NAME)
            wm.cancelUniqueWork(BillReminderWorker.SNOOZE_WORK_NAME)
        }
    }

    fun scheduleSnooze(context: Context, delayHours: Long = 4L) {
        val wm = WorkManager.getInstance(context.applicationContext)
        val data = Data.Builder()
            .putBoolean(BillReminderWorker.KEY_IS_SNOOZE, true)
            .build()
        val request = OneTimeWorkRequestBuilder<BillReminderWorker>()
            .setInitialDelay(delayHours.coerceAtLeast(1L), TimeUnit.HOURS)
            .setInputData(data)
            .build()
        wm.enqueueUniqueWork(
            BillReminderWorker.SNOOZE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
