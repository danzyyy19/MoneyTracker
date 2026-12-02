package com.danzyyy.moneytracker.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.danzyyy.moneytracker.MainActivity
import com.danzyyy.moneytracker.MoneyTrackerApp
import com.danzyyy.moneytracker.data.local.AppPreferences
import com.danzyyy.moneytracker.data.local.MoneyTrackerDatabase
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.DueUrgency
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PeriodResolver
import com.danzyyy.moneytracker.domain.UpcomingBillSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class NearestBillWidgetSnapshot(
    val bill: UpcomingBillSummary?,
    val currencySymbol: String
)

/**
 * Widget layar utama Jetpack Glance "Tagihan terdekat" (Fase 5).
 */
class NearestBillWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = loadSnapshot(context)
        provideContent {
            GlanceTheme {
                NearestBillWidgetContent(
                    context = context,
                    snapshot = snapshot
                )
            }
        }
    }

    private suspend fun loadSnapshot(context: Context): NearestBillWidgetSnapshot = withContext(Dispatchers.IO) {
        runCatching {
            val app = context.applicationContext as? MoneyTrackerApp
            val db = app?.database ?: MoneyTrackerDatabase.build(context.applicationContext)
            val prefs = (app?.preferences ?: AppPreferences(context.applicationContext)).prefsFlow.first()
            val today = LocalDate.now()
            val currentYm = PeriodResolver.currentCardBillingMonth(today).toString()

            val facilities = db.creditFacilityDao().getAll().map { it.toDomain() }
            val plans = db.creditPlanDao().getAll().map { it.toDomain() }
            val payments = db.creditPaymentDao().getAll().map { it.toDomain() }

            val statements = facilities.map { fac ->
                CreditCalculator.buildStatementForFacility(fac, plans, payments, currentYm)
            }
            val nearest = CreditCalculator.findNearestUpcomingBill(statements, today)
            if (app == null) {
                runCatching { db.close() }
            }
            NearestBillWidgetSnapshot(nearest, prefs.currencySymbol)
        }.getOrDefault(NearestBillWidgetSnapshot(null, "Rp"))
    }
}

@Composable
private fun NearestBillWidgetContent(
    context: Context,
    snapshot: NearestBillWidgetSnapshot
) {
    val openBillIntent = Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_SHORTCUT_PAY_BILL
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val openExpenseIntent = Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_SHORTCUT_EXPENSE
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    val bill = snapshot.bill
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(16.dp)
            .background(GlanceTheme.colors.widgetBackground)
            .clickable(actionStartActivity(if (bill != null) openBillIntent else openExpenseIntent))
            .padding(16.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(
                text = "Tagihan terdekat",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                ),
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 1
            )
            if (bill != null) {
                val badgeBg = when (bill.urgency) {
                    DueUrgency.CRITICAL -> GlanceTheme.colors.errorContainer
                    DueUrgency.WARNING -> GlanceTheme.colors.tertiaryContainer
                    DueUrgency.NORMAL -> GlanceTheme.colors.secondaryContainer
                }
                val badgeFg = when (bill.urgency) {
                    DueUrgency.CRITICAL -> GlanceTheme.colors.onErrorContainer
                    DueUrgency.WARNING -> GlanceTheme.colors.onTertiaryContainer
                    DueUrgency.NORMAL -> GlanceTheme.colors.onSecondaryContainer
                }
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(8.dp)
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when (bill.urgency) {
                            DueUrgency.CRITICAL -> "Mendesak"
                            DueUrgency.WARNING -> "Segera"
                            DueUrgency.NORMAL -> "Terjadwal"
                        },
                        style = TextStyle(
                            color = badgeFg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(GlanceModifier.height(8.dp))

        if (bill == null) {
            Text(
                text = "Semua tagihan lunas",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Spacer(GlanceModifier.height(4.dp))
            Text(
                text = "Ketuk untuk catat transaksi cepat",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 12.sp
                ),
                maxLines = 1
            )
        } else {
            Text(
                text = bill.facilityName,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Spacer(GlanceModifier.height(2.dp))
            Text(
                text = bill.countdownLabel,
                style = TextStyle(
                    color = if (bill.urgency == DueUrgency.CRITICAL) {
                        GlanceTheme.colors.error
                    } else {
                        GlanceTheme.colors.onSurfaceVariant
                    },
                    fontSize = 12.sp
                ),
                maxLines = 1
            )
            Spacer(GlanceModifier.height(8.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Text(
                    text = MoneyCalculator.formatMoney(bill.amountDue, snapshot.currencySymbol),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = GlanceModifier.defaultWeight(),
                    maxLines = 1
                )
                Spacer(GlanceModifier.width(8.dp))
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(10.dp)
                        .background(GlanceTheme.colors.primary)
                        .clickable(actionStartActivity(openBillIntent))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Bayar",
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

class NearestBillWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NearestBillWidget()
}

object NearestBillWidgetUpdater {
    suspend fun refresh(context: Context) {
        runCatching {
            NearestBillWidget().updateAll(context.applicationContext)
        }
    }
}
