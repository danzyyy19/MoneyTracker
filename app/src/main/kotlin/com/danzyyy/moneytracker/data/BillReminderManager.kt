package com.danzyyy.moneytracker.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.danzyyy.moneytracker.MainActivity
import com.danzyyy.moneytracker.R
import com.danzyyy.moneytracker.data.local.AppPreferences
import com.danzyyy.moneytracker.data.local.MoneyTrackerDatabase
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PeriodResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class BillReminderSummary(
    val urgentCount: Int,
    val title: String,
    val bodyLines: List<String>,
    val posted: Boolean
)

class BillReminderManager(private val context: Context) {

    companion object {
        /** Channel terpisah untuk pengingat H-7 & H-3 (Fase 5). */
        const val CHANNEL_UPCOMING = "moneytracker_bill_upcoming"
        /** Channel terpisah untuk pengingat mendesak H-1, Hari H, dan terlambat (Fase 5). */
        const val CHANNEL_URGENT = "moneytracker_bill_urgent"
        const val CHANNEL_ID = CHANNEL_URGENT

        const val ACTION_BILL_REMINDER = "com.danzyyy.moneytracker.ACTION_BILL_REMINDER"
        const val ACTION_MARK_BILL_PAID = "com.danzyyy.moneytracker.ACTION_MARK_BILL_PAID"
        const val ACTION_SNOOZE_BILL = "com.danzyyy.moneytracker.ACTION_SNOOZE_BILL"

        const val EXTRA_OPEN_DUE_ALERTS = "open_due_alerts"
        const val EXTRA_FACILITY_ID = "extra_facility_id"
        const val EXTRA_CYCLE_YM = "extra_cycle_ym"
        const val EXTRA_AMOUNT_DUE = "extra_amount_due"
        const val EXTRA_RECURRING_BILL_ID = "extra_recurring_bill_id"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

        private const val NOTIFICATION_ID_BASE = 2501
        private const val ACTION_REQ_MARK_PAID = 2601
        private const val ACTION_REQ_SNOOZE = 2602

        /**
         * Jadwal milestone notifikasi jatuh tempo (Fase 5): H-7, H-3, H-1, Hari H, dan terlambat.
         */
        fun shouldNotifyForMilestone(daysRemaining: Int): Boolean {
            return daysRemaining <= 0 || daysRemaining == 1 || daysRemaining == 3 || daysRemaining == 7
        }

        fun channelForDaysRemaining(daysRemaining: Int): String {
            return if (daysRemaining <= 1) CHANNEL_URGENT else CHANNEL_UPCOMING
        }
    }

    fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(CHANNEL_UPCOMING) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_UPCOMING,
                        "Tagihan Akan Jatuh Tempo (H-7 & H-3)",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "Pengingat awal 7 hari dan 3 hari sebelum tanggal jatuh tempo tagihan"
                    }
                )
            }
            if (nm.getNotificationChannel(CHANNEL_URGENT) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_URGENT,
                        "Tagihan Mendesak (H-1 & Hari H)",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Pengingat prioritas tinggi 1 hari sebelum, pada hari H, atau tagihan terlambat"
                        enableVibration(true)
                    }
                )
            }
        }
    }

    fun hasNotificationPermission(): Boolean {
        val osEnabled = runCatching {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }.getOrDefault(false)
        if (!osEnabled) return false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val urgentCh = nm?.getNotificationChannel(CHANNEL_URGENT)
            if (urgentCh != null && urgentCh.importance == NotificationManager.IMPORTANCE_NONE) {
                return false
            }
        }
        return true
    }

    fun buildNotificationSettingsIntents(): List<Intent> {
        val pkg = context.packageName
        val pkgUri = Uri.parse("package:$pkg")
        return buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                add(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, pkg)
                    }
                )
            }
            add(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri))
        }
    }

    fun scheduleDailyReminder() {
        ensureNotificationChannel()
        BillReminderScheduler.sync(context, enabled = true)
    }

    fun cancelDailyReminder() {
        BillReminderScheduler.sync(context, enabled = false)
    }

    @SuppressLint("MissingPermission")
    suspend fun checkAndPostReminder(
        db: MoneyTrackerDatabase,
        preferences: AppPreferences,
        manualCheck: Boolean = false
    ): BillReminderSummary = withContext(Dispatchers.IO) {
        ensureNotificationChannel()
        val prefs = preferences.prefsFlow.first()
        val sym = prefs.currencySymbol
        val today = LocalDate.now()
        val currentYm = PeriodResolver.currentCardBillingMonth(today).toString()

        val facilities = db.creditFacilityDao().getAll().map { it.toDomain() }
        val plans = db.creditPlanDao().getAll().map { it.toDomain() }
        val payments = db.creditPaymentDao().getAll().map { it.toDomain() }
        val bills = db.recurringBillDao().getAll().map { it.toDomain() }

        val statements = facilities.map { fac ->
            CreditCalculator.buildStatementForFacility(fac, plans, payments, currentYm)
        }

        val lines = mutableListOf<String>()
        var urgentCount = 0
        var minDays = Int.MAX_VALUE
        var primaryFacilityId: String? = null
        var primaryAmountDue = 0L
        var primaryRecurringBillId: String? = null

        statements
            .filter { it.remainingToPay > 0L }
            .sortedBy { it.dueDate }
            .forEach { stmt ->
                val days = ChronoUnit.DAYS.between(today, stmt.dueDate).toInt()
                if (shouldNotifyForMilestone(days) || manualCheck) {
                    if (days < minDays) {
                        minDays = days
                        primaryFacilityId = stmt.facility.id
                        primaryAmountDue = stmt.remainingToPay
                    }
                    val badge = CreditCalculator.formatDueUrgencyBadge(stmt.dueDate, today, isSettled = false)
                    val amt = MoneyCalculator.formatMoney(stmt.remainingToPay, sym)
                    lines.add("• ${stmt.facility.name}: $amt ($badge)")
                    urgentCount++
                }
            }

        bills.filter { !it.paid }.forEach { bill ->
            if (primaryFacilityId == null && primaryRecurringBillId == null) {
                primaryRecurringBillId = bill.id
            }
            val amt = MoneyCalculator.formatMoney(bill.amount, sym)
            val due = bill.dueLabel.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
            lines.add("• ${bill.title}: $amt$due")
            urgentCount++
        }

        if (lines.isEmpty() && !manualCheck) {
            return@withContext BillReminderSummary(0, "", emptyList(), posted = false)
        }

        if (!hasNotificationPermission()) {
            return@withContext BillReminderSummary(urgentCount, "Izin Notifikasi Belum Aktif", lines, posted = false)
        }

        val effectiveChannel = if (minDays != Int.MAX_VALUE) {
            channelForDaysRemaining(minDays)
        } else {
            CHANNEL_UPCOMING
        }
        val title = when {
            urgentCount == 0 -> "Semua Tagihan Sudah Aman"
            minDays <= 0 -> "Tagihan Jatuh Tempo Hari Ini"
            minDays == 1 -> "Tagihan Jatuh Tempo Besok (H-1)"
            minDays == 3 -> "Tagihan 3 Hari Lagi (H-3)"
            minDays == 7 -> "Tagihan 7 Hari Lagi (H-7)"
            urgentCount == 1 -> "Pengingat Tagihan Jatuh Tempo"
            else -> "$urgentCount Tagihan Perlu Diperhatikan"
        }
        val shortBody = if (lines.isEmpty()) {
            "Tidak ada tagihan jatuh tempo atau belum lunas saat ini."
        } else {
            lines.first() + if (lines.size > 1) " (+${lines.size - 1} lainnya)" else ""
        }
        val expandedBody = if (lines.isEmpty()) shortBody else lines.joinToString("\n")

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_DUE_ALERTS, true)
        }
        val tapPending = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_BASE,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, effectiveChannel)
            .setSmallIcon(R.drawable.ic_stat_moneytracker)
            .setContentTitle(title)
            .setContentText(shortBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedBody))
            .setPriority(
                if (effectiveChannel == CHANNEL_URGENT) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(tapPending)

        // Tambahkan aksi langsung "Tandai lunas" & "Tunda" saat ada tagihan aktif (Fase 5)
        if (urgentCount > 0 && (primaryFacilityId != null || primaryRecurringBillId != null)) {
            val markPaidIntent = Intent(context, BillReminderReceiver::class.java).apply {
                action = ACTION_MARK_BILL_PAID
                putExtra(EXTRA_NOTIFICATION_ID, NOTIFICATION_ID_BASE)
                primaryFacilityId?.let {
                    putExtra(EXTRA_FACILITY_ID, it)
                    putExtra(EXTRA_CYCLE_YM, currentYm)
                    putExtra(EXTRA_AMOUNT_DUE, primaryAmountDue)
                }
                primaryRecurringBillId?.let {
                    putExtra(EXTRA_RECURRING_BILL_ID, it)
                }
            }
            val markPaidPending = PendingIntent.getBroadcast(
                context,
                ACTION_REQ_MARK_PAID,
                markPaidIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "Tandai lunas", markPaidPending)

            val snoozeIntent = Intent(context, BillReminderReceiver::class.java).apply {
                action = ACTION_SNOOZE_BILL
                putExtra(EXTRA_NOTIFICATION_ID, NOTIFICATION_ID_BASE)
            }
            val snoozePending = PendingIntent.getBroadcast(
                context,
                ACTION_REQ_SNOOZE,
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "Tunda", snoozePending)
        }

        val posted = runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_BASE, builder.build())
            true
        }.getOrDefault(false)

        BillReminderSummary(urgentCount, title, lines, posted)
    }
}
