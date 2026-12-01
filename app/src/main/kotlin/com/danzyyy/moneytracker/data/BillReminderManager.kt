package com.danzyyy.moneytracker.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.util.Calendar

data class BillReminderSummary(
    val urgentCount: Int,
    val title: String,
    val bodyLines: List<String>,
    val posted: Boolean
)

class BillReminderManager(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "moneytracker_bill_reminders"
        const val ACTION_BILL_REMINDER = "com.danzyyy.moneytracker.ACTION_BILL_REMINDER"
        private const val NOTIFICATION_ID = 2501
        private const val ALARM_REQUEST_CODE = 2502
        const val EXTRA_OPEN_DUE_ALERTS = "open_due_alerts"
    }

    fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = nm.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Pengingat Tagihan & Cicilan",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifikasi pengingat jatuh tempo kartu kredit, PayLater, dan tagihan bulanan rutin"
                    enableVibration(true)
                }
                nm.createNotificationChannel(channel)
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
            val channel = nm?.getNotificationChannel(CHANNEL_ID)
            if (channel != null && channel.importance == NotificationManager.IMPORTANCE_NONE) {
                return false
            }
        }
        return true
    }

    /**
     * Ordered OEM-safe redirect cascade directly into MoneyTracker's Notification permission screen.
     */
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

    private fun buildAlarmPendingIntent(): PendingIntent {
        val intent = Intent(context, BillReminderReceiver::class.java).apply {
            action = ACTION_BILL_REMINDER
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, ALARM_REQUEST_CODE, intent, flags)
    }

    fun scheduleDailyReminder() {
        ensureNotificationChannel()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val pi = buildAlarmPendingIntent()
        alarmManager.cancel(pi)
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    fun cancelDailyReminder() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(buildAlarmPendingIntent())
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
        val currentYm = YearMonth.from(today).toString()

        val facilities = db.creditFacilityDao().getAll().map { it.toDomain() }
        val plans = db.creditPlanDao().getAll().map { it.toDomain() }
        val payments = db.creditPaymentDao().getAll().map { it.toDomain() }
        val bills = db.recurringBillDao().getAll().map { it.toDomain() }

        val statements = facilities.map { fac ->
            CreditCalculator.buildStatementForFacility(fac, plans, payments, currentYm)
        }

        val lines = mutableListOf<String>()
        var urgentCount = 0

        statements
            .filter { it.remainingToPay > 0L }
            .sortedBy { it.dueDate }
            .forEach { stmt ->
                val days = ChronoUnit.DAYS.between(today, stmt.dueDate).toInt()
                if (days <= 5 || manualCheck) {
                    val badge = CreditCalculator.formatDueUrgencyBadge(stmt.dueDate, today, isSettled = false)
                    val amt = MoneyCalculator.formatMoney(stmt.remainingToPay, sym)
                    lines.add("• ${stmt.facility.name}: $amt ($badge)")
                    urgentCount++
                }
            }

        bills.filter { !it.paid }.forEach { bill ->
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

        val title = when {
            urgentCount == 0 -> "Semua Tagihan Sudah Aman"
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
            NOTIFICATION_ID,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_moneytracker)
            .setContentTitle(title)
            .setContentText(shortBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(tapPending)
            .build()

        val posted = runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)

        BillReminderSummary(urgentCount, title, lines, posted)
    }
}
