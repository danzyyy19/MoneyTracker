package com.danzyyy.moneytracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPaymentRecord
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.CreditPlanScheduleRow
import com.danzyyy.moneytracker.domain.CreditPlanScheduleStatus
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PeriodResolver
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.MoneyTrackerTheme
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreditPlanDetailSheet(
    plan: CreditPlan,
    facility: CreditFacility?,
    payments: List<CreditPaymentRecord>,
    currencySymbol: String,
    viewedYm: YearMonth,
    masked: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val viewedYmStr = viewedYm.toString()
    val viewedMonthSettled = remember(payments, plan.facilityId, viewedYmStr) {
        payments.any {
            it.facilityId == plan.facilityId &&
                it.cycleYearMonth == viewedYmStr &&
                it.amount > 0L
        }
    }
    val progress = remember(plan, viewedYm, viewedMonthSettled) {
        CreditCalculator.computePlanProgress(
            plan = plan,
            viewedYm = viewedYm,
            facilitySettledForViewedMonth = viewedMonthSettled
        )
    }
    val scheduleRows = remember(plan, facility, viewedYm, viewedMonthSettled) {
        CreditCalculator.buildPlanScheduleRows(
            plan = plan,
            facility = facility,
            viewedYm = viewedYm,
            facilitySettledForViewedMonth = viewedMonthSettled
        )
    }
    val startYmParsed = remember(plan.startYearMonth) {
        CreditCalculator.parseYearMonth(plan.startYearMonth)
    }
    val monthlyInstallment = remember(plan, startYmParsed) {
        CreditCalculator.computeInstallmentForMonth(
            plan = plan,
            targetYm = startYmParsed
        )?.totalDue ?: progress.nextInstallmentAmount
    }
    val estimatedTotalPayable = remember(scheduleRows, monthlyInstallment) {
        scheduleRows.sumOf { it.totalDue }.takeIf { it > 0L } ?: monthlyInstallment
    }
    val scheduledTotalPayable = remember(scheduleRows, monthlyInstallment) {
        scheduleRows
            .filter { it.status != CreditPlanScheduleStatus.PAID_PRE_APP }
            .sumOf { it.totalDue }
            .takeIf { it > 0L } ?: monthlyInstallment
    }
    val totalInterestAndAdmin = (scheduledTotalPayable - plan.principalAmount).coerceAtLeast(0L)
    val startBillingCycle = remember(facility, startYmParsed) {
        facility?.let { PeriodResolver.resolveCardBillingCycle(it, startYmParsed) }
    }
    val purchaseDateText = remember(plan.purchaseDateMillis, plan.createdAtMillis) {
        val localDate = MoneyCalculator.toLocalDate(plan.effectiveDisplayDateMillis)
        CreditCalculator.formatShortDate(localDate)
    }

    val statusText = when {
        progress.isCompleted -> "Lunas (${progress.totalTenorMonths}/${progress.totalTenorMonths})"
        plan.kind == CreditPlanKind.BELANJA_RETAIL -> "Tagihan 1x"
        else -> "Ke-${progress.completedInstallmentsCount}/${progress.totalTenorMonths}"
    }
    val statusBg = when {
        progress.isCompleted -> c.incomeContainer
        plan.kind == CreditPlanKind.BELANJA_RETAIL -> c.warningContainer
        else -> c.primaryContainer
    }
    val statusFg = when {
        progress.isCompleted -> c.onIncomeContainer
        plan.kind == CreditPlanKind.BELANJA_RETAIL -> c.onWarningContainer
        else -> c.onPrimaryContainer
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = MoneySpacing.screenHorizontal, vertical = MoneySpacing.md),
        verticalArrangement = Arrangement.spacedBy(MoneySpacing.md)
    ) {
        SheetHeader(
            title = "Detail ${plan.kind.label}",
            subtitle = facility?.name ?: "Kartu / PayLater",
            onClose = onClose
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MoneyRadius.lgShape)
                .background(c.surfaceLow)
                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
                .padding(MoneySpacing.md),
            verticalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = plan.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = MoneySpacing.sm),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                StatusPill(text = statusText, containerColor = statusBg, contentColor = statusFg)
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs),
                verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)
            ) {
                PlanKindBadge(kind = plan.kind)
                if (plan.responsiblePerson.isNotBlank()) {
                    StatusPill(
                        text = plan.responsiblePerson,
                        containerColor = c.surfaceContainer,
                        contentColor = c.onSurfaceVariant
                    )
                }
                if (plan.purchaseDateMillis > 0L) {
                    StatusPill(
                        text = "Tgl $purchaseDateText",
                        containerColor = c.surfaceContainer,
                        contentColor = c.onSurfaceVariant
                    )
                }
            }

            if (plan.note.isNotBlank()) {
                Text(
                    text = plan.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (plan.kind == CreditPlanKind.BELANJA_RETAIL) {
                            "Status tagihan"
                        } else {
                            "Progres ${progress.completedInstallmentsCount} dari ${progress.totalTenorMonths} bln (${(progress.progressRatio * 100f).toInt()}%)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = c.onSurfaceVariant
                    )
                    Text(
                        text = "Sisa ${MoneyCalculator.formatMoney(progress.remainingTotalAmount, currencySymbol, masked = masked)}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (progress.isCompleted) c.income else c.onSurface
                    )
                }
                FlatProgressTrack(
                    progress = progress.progressRatio,
                    fillColor = if (progress.isCompleted) c.income else c.primary,
                    trackColor = c.barTrack
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MoneyRadius.lgShape)
                .background(c.surfaceLowest)
                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
                .padding(MoneySpacing.md),
            verticalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
        ) {
            Text(
                text = "Rincian Transaksi",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = c.onSurface
            )
            Spacer(Modifier.height(2.dp))

            DetailMetricRow(
                label = if (plan.kind == CreditPlanKind.LOAN_ON_APP) "Tgl Pencairan / Pengajuan" else "Tgl Transaksi / Beli",
                value = if (plan.purchaseDateMillis > 0L) {
                    purchaseDateText
                } else {
                    "Dicatat $purchaseDateText"
                }
            )
            DetailMetricRow(
                label = "Masuk Tagihan Awal (App)",
                value = buildString {
                    append(CreditCalculator.formatYearMonthLabel(plan.startYearMonth))
                    if (startBillingCycle != null) {
                        append(" (${startBillingCycle.rangeLabel})")
                    }
                }
            )
            DetailMetricRow(
                label = "Atas Nama",
                value = plan.ownerDisplayLabel
            )
            HorizontalDivider(color = c.outlineVariant)
            DetailMetricRow(
                label = when {
                    plan.isPreExisting -> "Sisa Pokok Terjadwal (${plan.scheduledInstallmentCount}x)"
                    plan.kind == CreditPlanKind.LOAN_ON_APP -> "Dana Pinjaman Pokok"
                    else -> "Harga / Pokok"
                },
                value = MoneyCalculator.formatMoney(plan.principalAmount, currencySymbol, masked = masked)
            )
            DetailMetricRow(
                label = if (plan.kind == CreditPlanKind.BELANJA_RETAIL) "Nominal Tagihan" else "Tagihan per Bulan",
                value = buildString {
                    append(MoneyCalculator.formatMoney(monthlyInstallment, currencySymbol, masked = masked))
                    if (plan.fixedMonthlyAmount > 0L) append(" (tetap)")
                },
                emphasizeValue = true
            )
            DetailMetricRow(
                label = "Bunga & Admin",
                value = buildString {
                    if (plan.interestRateMonthlyPct > 0.0) {
                        append(String.format(Locale.US, "%.2f%%/bln", plan.interestRateMonthlyPct))
                    } else {
                        append("0%/bln")
                    }
                    if (plan.adminFee > 0L) {
                        append(" • Admin ${MoneyCalculator.formatMoney(plan.adminFee, currencySymbol, masked = masked)}")
                    }
                }
            )
            if (totalInterestAndAdmin > 0L) {
                DetailMetricRow(
                    label = "Total Bunga & Admin (${plan.scheduledInstallmentCount} bln)",
                    value = MoneyCalculator.formatMoney(totalInterestAndAdmin, currencySymbol, masked = masked)
                )
            }
            DetailMetricRow(
                label = if (plan.isPreExisting) {
                    "Total Nilai Tenor (${progress.totalTenorMonths} bln)"
                } else {
                    "Total Pembayaran"
                },
                value = MoneyCalculator.formatMoney(estimatedTotalPayable, currencySymbol, masked = masked),
                emphasizeValue = true
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MoneyRadius.lgShape)
                .background(c.surfaceLowest)
                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
                .padding(MoneySpacing.md),
            verticalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jadwal Tagihan Bulanan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )
                Text(
                    text = "${scheduleRows.size} periode",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.onSurfaceVariant
                )
            }

            if (scheduleRows.isEmpty()) {
                Text(
                    text = "Belum ada rincian jadwal yang dapat ditampilkan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            } else {
                scheduleRows.forEach { row ->
                    ScheduleRowItem(
                        row = row,
                        totalTenor = progress.totalTenorMonths,
                        currencySymbol = currencySymbol,
                        masked = masked
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
        ) {
            OutlinedButton(
                onClick = onDelete,
                shape = MoneyRadius.mdShape,
                border = BorderStroke(MoneySpacing.borderWidth, c.negative.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = c.negative),
                modifier = Modifier
                    .weight(0.9f)
                    .heightIn(min = MoneySpacing.touchTarget)
            ) {
                AppIcon(
                    resId = AppIcons.Trash,
                    tint = c.negative,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Hapus",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onEdit,
                shape = MoneyRadius.mdShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = c.primary,
                    contentColor = c.onPrimary
                ),
                modifier = Modifier
                    .weight(1.3f)
                    .heightIn(min = MoneySpacing.touchTarget)
            ) {
                Text(
                    text = "Ubah Cicilan",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DetailMetricRow(
    label: String,
    value: String,
    emphasizeValue: Boolean = false
) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant,
            modifier = Modifier
                .weight(0.95f)
                .padding(end = MoneySpacing.sm)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFeatureSettings = "tnum",
                fontWeight = if (emphasizeValue) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = if (emphasizeValue) c.onSurface else c.onSurface.copy(alpha = 0.88f)
        )
    }
}

@Composable
private fun ScheduleRowItem(
    row: CreditPlanScheduleRow,
    totalTenor: Int,
    currencySymbol: String,
    masked: Boolean
) {
    val c = MoneyTheme.colors
    val isPaid = row.status == CreditPlanScheduleStatus.PAID_PRE_APP ||
        row.status == CreditPlanScheduleStatus.PAID_THIS_CYCLE
    val isCurrent = row.status == CreditPlanScheduleStatus.DUE_CURRENT
    val bg = when {
        isPaid -> c.incomeContainer.copy(alpha = 0.45f)
        isCurrent -> c.primaryContainer.copy(alpha = 0.55f)
        else -> c.surfaceLow
    }
    val border = when {
        isPaid -> c.income.copy(alpha = 0.25f)
        isCurrent -> c.primary.copy(alpha = 0.35f)
        else -> c.outlineVariant
    }
    val statusLabel = when (row.status) {
        CreditPlanScheduleStatus.PAID_PRE_APP -> "Sudah dibayar"
        CreditPlanScheduleStatus.PAID_THIS_CYCLE -> "Lunas siklus ini"
        CreditPlanScheduleStatus.DUE_CURRENT -> "Tagihan periode ini"
        CreditPlanScheduleStatus.UPCOMING -> "Akan datang"
    }
    val statusFg = when (row.status) {
        CreditPlanScheduleStatus.PAID_PRE_APP,
        CreditPlanScheduleStatus.PAID_THIS_CYCLE -> c.income
        CreditPlanScheduleStatus.DUE_CURRENT -> c.onPrimaryContainer
        CreditPlanScheduleStatus.UPCOMING -> c.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MoneyRadius.mdShape)
            .background(bg)
            .border(MoneySpacing.borderWidth, border, MoneyRadius.mdShape)
            .padding(horizontal = MoneySpacing.sm, vertical = MoneySpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ke-${row.installmentNumber}/$totalTenor",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold
                    ),
                    color = c.onSurface
                )
                Text(
                    text = CreditCalculator.formatYearMonthLabel(row.yearMonth.toString()),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurface
                )
            }
            Text(
                text = buildString {
                    row.dueDate?.let {
                        append("Tempo ")
                        append(CreditCalculator.formatShortDate(it))
                        append(" • ")
                    }
                    append(statusLabel)
                },
                style = MaterialTheme.typography.labelSmall,
                color = statusFg
            )
        }
        Text(
            text = MoneyCalculator.formatMoney(row.totalDue, currencySymbol, masked = masked),
            style = MaterialTheme.typography.titleSmall.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold
            ),
            color = if (isPaid) c.income else c.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CreditPlanDetailSheetPreview() {
    val sampleFacility = CreditFacility(
        id = "fac_1",
        name = "Tokopedia Card",
        kind = CreditFacilityKind.CREDIT_CARD,
        creditLimit = 17_010_000L,
        statementDay = 15,
        dueDaysAfterStatement = 17,
        monthlyFee = 5_000L,
        feeLabel = "E-Statement Fee",
        initialCarryBalance = 0L,
        sortOrder = 0
    )
    val samplePlan = CreditPlan(
        id = "plan_1",
        facilityId = "fac_1",
        title = "Asbes Gagal",
        kind = CreditPlanKind.CICILAN_BARANG,
        principalAmount = 316_393L,
        tenorMonths = 6,
        interestRateMonthlyPct = 0.0,
        adminFee = 0L,
        adminFeeMode = AdminFeeMode.FIRST_BILL,
        startYearMonth = "2026-12",
        createdAtMillis = 0L,
        responsiblePerson = "",
        isPreExisting = true,
        startingInstallmentNumber = 6,
        purchaseDateMillis = MoneyCalculator.epochMillisFor(LocalDate.of(2026, 6, 23), 12, 0),
        note = "Tokopedia • Material renovasi",
        fixedMonthlyAmount = 316_393L
    )
    MoneyTrackerTheme {
        CreditPlanDetailSheet(
            plan = samplePlan,
            facility = sampleFacility,
            payments = emptyList(),
            currencySymbol = "Rp",
            viewedYm = YearMonth.of(2026, 11),
            masked = false,
            onEdit = {},
            onDelete = {},
            onClose = {}
        )
    }
}
