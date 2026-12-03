package com.danzyyy.moneytracker.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.danzyyy.moneytracker.MoneyTrackerApp
import com.danzyyy.moneytracker.data.local.AppPreferences
import com.danzyyy.moneytracker.data.local.MoneyTrackerDatabase
import com.danzyyy.moneytracker.widget.NearestBillWidgetUpdater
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
                val app = appCtx as? MoneyTrackerApp
                val preferences = app?.preferences ?: AppPreferences(appCtx)
                val prefs = preferences.prefsFlow.first()
                val manager = BillReminderManager(appCtx)

                when (action) {
                    Intent.ACTION_BOOT_COMPLETED,
                    Intent.ACTION_MY_PACKAGE_REPLACED,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED -> {
                        if (prefs.billRemindersEnabled) {
                            manager.scheduleDailyReminder()
                        } else {
                            manager.cancelDailyReminder()
                        }
                        NearestBillWidgetUpdater.refresh(appCtx)
                    }
                    BillReminderManager.ACTION_BILL_REMINDER -> {
                        if (!prefs.billRemindersEnabled) {
                            manager.cancelDailyReminder()
                            return@launch
                        }
                        val db = app?.database ?: MoneyTrackerDatabase.build(appCtx)
                        try {
                            manager.checkAndPostReminder(db, preferences, manualCheck = false)
                            NearestBillWidgetUpdater.refresh(appCtx)
                        } finally {
                            if (app == null) runCatching { db.close() }
                        }
                    }
                    BillReminderManager.ACTION_MARK_BILL_PAID -> {
                        val notifId = intent.getIntExtra(BillReminderManager.EXTRA_NOTIFICATION_ID, 2501)
                        val facilityId = intent.getStringExtra(BillReminderManager.EXTRA_FACILITY_ID)
                        val cycleYm = intent.getStringExtra(BillReminderManager.EXTRA_CYCLE_YM)
                        val amountDue = intent.getLongExtra(BillReminderManager.EXTRA_AMOUNT_DUE, 0L)
                        val recurringBillId = intent.getStringExtra(BillReminderManager.EXTRA_RECURRING_BILL_ID)

                        val db = app?.database ?: MoneyTrackerDatabase.build(appCtx)
                        val repo = app?.repository ?: MoneyRepository(db, preferences)
                        try {
                            val defaultAccountId = db.accountDao().getAll().firstOrNull()?.id
                            if (!facilityId.isNullOrBlank() && !cycleYm.isNullOrBlank() && amountDue > 0L && defaultAccountId != null) {
                                repo.payFacilityStatement(
                                    facilityId = facilityId,
                                    cycleYearMonth = cycleYm,
                                    amount = amountDue,
                                    fromAccountId = defaultAccountId
                                )
                            } else if (!recurringBillId.isNullOrBlank()) {
                                val targetBill = db.recurringBillDao().getById(recurringBillId)
                                if (targetBill != null && targetBill.paymentFacilityId.isNotBlank()) {
                                    repo.payRecurringBill(
                                        billId = recurringBillId,
                                        overrideFacilityId = targetBill.paymentFacilityId
                                    )
                                } else {
                                    repo.payRecurringBill(
                                        billId = recurringBillId,
                                        overrideAccountId = targetBill?.accountId?.ifBlank { defaultAccountId } ?: defaultAccountId
                                    )
                                }
                            }
                            runCatching { NotificationManagerCompat.from(appCtx).cancel(notifId) }
                            NearestBillWidgetUpdater.refresh(appCtx)
                        } finally {
                            if (app == null) runCatching { db.close() }
                        }
                    }
                    BillReminderManager.ACTION_SNOOZE_BILL -> {
                        val notifId = intent.getIntExtra(BillReminderManager.EXTRA_NOTIFICATION_ID, 2501)
                        runCatching { NotificationManagerCompat.from(appCtx).cancel(notifId) }
                        BillReminderScheduler.scheduleSnooze(appCtx, delayHours = 4L)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
