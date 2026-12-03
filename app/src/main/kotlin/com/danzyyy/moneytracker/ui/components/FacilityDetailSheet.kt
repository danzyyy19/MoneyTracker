package com.danzyyy.moneytracker.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditPaymentRecord
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PlanProgressInfo
import com.danzyyy.moneytracker.ui.ActiveSheet
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.theme.AnimatedCurrencyText
import com.danzyyy.moneytracker.ui.theme.MoneyMotion
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.tactileClickable
import java.time.LocalDate
import kotlin.math.abs

@Composable
internal fun FacilityDetailSheet(
    facilityId: String,
    state: MoneyTrackerUiState,
    onOpenSheet: (ActiveSheet) -> Unit,
    onDeleteFacility: (CreditFacility) -> Unit,
    onDeleteCreditPlan: (CreditPlan) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val masked = state.hideAmounts
    val statement = state.viewedFacilityStatements.firstOrNull { it.facility.id == facilityId }
        ?: state.currentFacilityStatements.firstOrNull { it.facility.id == facilityId }
    val facility = statement?.facility ?: state.facilitiesById[facilityId]

    if (facility == null || statement == null) {
        LaunchedEffect(facilityId) { onClose() }
        return
    }

    val viewedYm = remember(statement.cycleYearMonth) {
        CreditCalculator.parseYearMonth(statement.cycleYearMonth)
    }
    val nextYm = remember(viewedYm) { viewedYm.plusMonths(1) }
    val nextStatement = remember(facility, state.creditPlans, state.creditPayments, nextYm) {
        CreditCalculator.buildStatementForFacility(
            facility = facility,
            allPlans = state.creditPlans,
            allPayments = state.creditPayments,
            targetYearMonth = nextYm.toString()
        )
    }
    val planProgressList = remember(statement.allFacilityPlans, viewedYm, statement.isSettledThisCycle) {
        statement.allFacilityPlans.map { plan ->
            CreditCalculator.computePlanProgress(
                plan = plan,
                viewedYm = viewedYm,
                facilitySettledForViewedMonth = statement.isSettledThisCycle
            )
        }
    }
    val runningPlans = remember(planProgressList) {
        planProgressList
            .filter { !it.isCompleted }
            .sortedWith(
                compareBy<PlanProgressInfo> { it.plan.kind == com.danzyyy.moneytracker.domain.CreditPlanKind.BELANJA_RETAIL }
                    .thenBy { it.isUpcoming }
                    .thenBy { it.remainingInstallmentsCount }
                    .thenByDescending { it.remainingTotalAmount }
            )
    }
    val runningInstallments = remember(runningPlans) {
        runningPlans.filter {
            it.plan.kind != com.danzyyy.moneytracker.domain.CreditPlanKind.BELANJA_RETAIL &&
                it.totalTenorMonths > 1
        }
    }
    val runningOneTime = remember(runningPlans) {
        runningPlans.filter {
            it.plan.kind == com.danzyyy.moneytracker.domain.CreditPlanKind.BELANJA_RETAIL ||
                it.totalTenorMonths <= 1
        }
    }
    val completedPlans = remember(planProgressList) {
        planProgressList
            .filter { it.isCompleted }
            .sortedByDescending { it.endYearMonth }
    }
    val cardPayments = remember(state.creditPayments, facility.id) {
        state.creditPayments
            .filter { it.facilityId == facility.id }
            .sortedByDescending { it.paidAtMillis }
    }
    val billingCycle = remember(facility, viewedYm) {
        com.danzyyy.moneytracker.domain.PeriodResolver.resolveCardBillingCycle(facility, viewedYm)
    }
    val totalRemainingDebt = remember(runningPlans) {
        runningPlans.sumOf { it.remainingTotalAmount }
    }
    val latestEndYm = remember(runningPlans) {
        runningPlans.maxOfOrNull { it.endYearMonth }
    }
    val dueBadge = CreditCalculator.formatDueUrgencyBadge(
        dueDate = statement.dueDate,
        today = LocalDate.now(),
        isSettled = statement.isSettledThisCycle
    )

    var selectedTab by remember(facilityId) { mutableIntStateOf(0) }

    val openPlanDetail: (CreditPlan) -> Unit = { plan ->
        onOpenSheet(ActiveSheet.CreditPlanDetail(planId = plan.id))
    }

    SheetHeader(
        title = facility.name,
        subtitle = "${facility.kind.label} · ${runningPlans.size} aktif · ${completedPlans.size} lunas",
        onClose = onClose
    )

    // Focal Moment: Matte Banking Card Hero Plate
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.headerBg)
            .border(1.dp, c.headerBorder, RoundedCornerShape(16.dp))
    ) {
        HeaderWatermark(modifier = Modifier.matchParentSize())

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (statement.overpaymentCredit > 0L) {
                            "Saldo Lebih Bayar · ${CreditCalculator.formatYearMonthLabel(statement.cycleYearMonth)}"
                        } else {
                            "Tagihan ${CreditCalculator.formatYearMonthLabel(statement.cycleYearMonth)}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = c.headerMuted
                    )
                    AnimatedCurrencyText(
                        text = when {
                            statement.overpaymentCredit > 0L -> MoneyCalculator.formatMoney(statement.overpaymentCredit, sym, masked = masked)
                            statement.remainingToPay > 0L -> MoneyCalculator.formatMoney(statement.remainingToPay, sym, masked = masked)
                            else -> "Lunas · $sym 0"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (statement.overpaymentCredit > 0L || statement.remainingToPay == 0L) c.headerIncome else c.headerFg
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.headerSecondaryBg)
                            .border(1.dp, c.headerSecondaryBorder, RoundedCornerShape(12.dp))
                            .tactileClickable(onClick = {
                                onOpenSheet(ActiveSheet.AddOrEditFacility(editing = facility, defaultKind = facility.kind))
                            })
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Ubah",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = c.headerSecondaryFg
                        )
                    }
                    Text(
                        text = dueBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = c.headerArc
                    )
                }
            }

            if (facility.creditLimit > 0L) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlatProgressTrack(
                        progress = statement.limitUsageRatio,
                        fillColor = if (statement.limitUsageRatio > 0.85f) c.error else c.headerArc,
                        trackColor = c.headerBorder
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Sisa kredit", style = MaterialTheme.typography.labelSmall, color = c.headerMuted)
                            Text(
                                text = MoneyCalculator.formatMoney(statement.availableLimit, sym, masked = masked),
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                                color = c.headerArc
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Terpakai", style = MaterialTheme.typography.labelSmall, color = c.headerMuted)
                            Text(
                                text = MoneyCalculator.formatMoney(statement.usedPrincipalLimit, sym, masked = masked),
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.SemiBold),
                                color = c.headerFg
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total limit", style = MaterialTheme.typography.labelSmall, color = c.headerMuted)
                            Text(
                                text = MoneyCalculator.formatMoney(facility.creditLimit, sym, masked = masked),
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.SemiBold),
                                color = c.headerFg
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DetailHeroPill("Periode ${billingCycle.rangeLabel}")
                DetailHeroPill("Cetak Tgl ${facility.statementDay}")
                DetailHeroPill("Tempo ${CreditCalculator.formatShortDate(statement.dueDate)}")
                DetailHeroPill(
                    if (facility.monthlyFee > 0L) {
                        "${facility.feeLabel} ${MoneyCalculator.formatMoney(facility.monthlyFee, sym, masked = masked)}"
                    } else {
                        "Tanpa biaya bulanan"
                    }
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SecondaryActionButton(
            text = "+ Tambah Cicilan",
            onClick = {
                onOpenSheet(
                    ActiveSheet.AddOrEditCreditPlan(
                        defaultFacilityId = facility.id,
                        defaultKind = CreditPlanKind.CICILAN_BARANG
                    )
                )
            },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
        )
        PrimaryActionButton(
            text = if (statement.remainingToPay > 0L) "Bayar Tagihan" else "Bayar / Deposit",
            onClick = { onOpenSheet(ActiveSheet.PayFacilityBill(statement)) },
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(12.dp))
    SegmentedToggleRow(
        options = listOf("Tagihan", "Berjalan", "Lunas", "Bayar"),
        selectedIndex = selectedTab,
        onSelect = { selectedTab = it },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(12.dp))
    AnimatedContent(
        targetState = selectedTab,
        transitionSpec = {
            fadeIn(MoneyMotion.fastTween()) togetherWith fadeOut(MoneyMotion.fastTween())
        },
        label = "facilityDetailTab"
    ) { tabIdx ->
        Column(modifier = Modifier.fillMaxWidth()) {
            when (tabIdx) {
                0 -> {
                    // Summary strip for total obligation & payoff target
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.surfaceLow)
                            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                            .padding(14.dp)
                            .height(IntrinsicSize.Min)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Total sisa cicilan", style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
                            Text(
                                text = MoneyCalculator.formatMoney(totalRemainingDebt, sym, masked = masked),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                                color = c.onSurface
                            )
                        }
                        VerticalDivider(modifier = Modifier.fillMaxHeight(), color = c.outlineVariant, thickness = 1.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text("Target lunas semua", style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
                            Text(
                                text = latestEndYm?.let { CreditCalculator.formatYearMonthLabel(it.toString()) } ?: "Sudah Lunas",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (latestEndYm == null) c.income else c.primary
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.surfaceLow)
                            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Rincian ${CreditCalculator.formatYearMonthLabel(statement.cycleYearMonth)} (${statement.activeDues.size} item)",
                            style = MaterialTheme.typography.titleSmall,
                            color = c.onSurface
                        )

                        if (statement.previousCarry > 0L) {
                            StatementBreakdownRow(
                                label = "Sisa tagihan bulan lalu",
                                amountText = MoneyCalculator.formatMoney(statement.previousCarry, sym, masked = masked),
                                amountColor = c.error
                            )
                        } else if (statement.previousCarry < 0L) {
                            StatementBreakdownRow(
                                label = "Kelebihan bayar bulan lalu",
                                amountText = "-${MoneyCalculator.formatMoney(abs(statement.previousCarry), sym, masked = masked)}",
                                amountColor = c.income
                            )
                        }

                        if (statement.activeDues.isEmpty()) {
                            Text(
                                text = "Tidak ada angsuran jatuh tempo pada periode ini",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant
                            )
                        } else {
                            statement.activeDues.forEach { due ->
                                HorizontalDivider(color = c.outlineVariant)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { openPlanDetail(due.plan) }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = due.plan.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = c.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            PlanKindBadge(kind = due.plan.kind)
                                            Text(
                                                text = buildString {
                                                    if (due.plan.kind == com.danzyyy.moneytracker.domain.CreditPlanKind.BELANJA_RETAIL) {
                                                        append("Bayar 1x")
                                                    } else {
                                                        append("Ke-${due.installmentNumber}/${due.tenorMonths}")
                                                    }
                                                    if (due.plan.responsiblePerson.isNotBlank()) {
                                                        append(" · ${due.plan.responsiblePerson}")
                                                    }
                                                    if (due.interestPart > 0L) append(" · bunga")
                                                    if (due.adminPart > 0L) append(" · admin")
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = c.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = MoneyCalculator.formatMoney(due.totalDue, sym, masked = masked),
                                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                                            color = c.onSurface
                                        )
                                        Text(
                                            text = "Detail",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.primary
                                        )
                                    }
                                }
                            }
                        }

                        if (statement.statementFee > 0L) {
                            HorizontalDivider(color = c.outlineVariant)
                            StatementBreakdownRow(
                                label = facility.feeLabel,
                                amountText = MoneyCalculator.formatMoney(statement.statementFee, sym, masked = masked),
                                amountColor = c.onSurface
                            )
                        }

                        if (statement.paidThisCycle > 0L) {
                            StatementBreakdownRow(
                                label = "Sudah dibayar periode ini",
                                amountText = "-${MoneyCalculator.formatMoney(statement.paidThisCycle, sym, masked = masked)}",
                                amountColor = c.income
                            )
                        }

                        HorizontalDivider(color = c.outlineVariant)
                        StatementBreakdownRow(
                            label = if (statement.overpaymentCredit > 0L) "Saldo lebih bayar" else "Sisa harus dibayar",
                            amountText = if (statement.overpaymentCredit > 0L) {
                                MoneyCalculator.formatMoney(statement.overpaymentCredit, sym, masked = masked)
                            } else {
                                MoneyCalculator.formatMoney(statement.remainingToPay, sym, masked = masked)
                            },
                            amountColor = if (statement.overpaymentCredit > 0L || statement.remainingToPay == 0L) c.income else c.primary,
                            bold = true
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.surfaceLow)
                            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Perkiraan ${CreditCalculator.formatYearMonthLabel(nextYm.toString())}",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.onSurface
                            )
                            Text(
                                text = "${nextStatement.activeDues.size} cicilan jatuh tempo",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onSurfaceVariant
                            )
                        }
                        Text(
                            text = if (nextStatement.overpaymentCredit > 0L) {
                                "Saldo +${MoneyCalculator.formatMoney(nextStatement.overpaymentCredit, sym, masked = masked)}"
                            } else {
                                MoneyCalculator.formatMoney(nextStatement.remainingToPay, sym, masked = masked)
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                            color = if (nextStatement.overpaymentCredit > 0L) c.income else c.onSurface
                        )
                    }
                }

                1 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Item Aktif (${runningPlans.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = c.onSurface
                        )
                        Text(
                            text = "Sisa ${MoneyCalculator.formatMoney(totalRemainingDebt, sym, masked = masked)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                            color = c.primary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    if (runningPlans.isEmpty()) {
                        EmptyTabNotice("Belum ada cicilan atau tagihan yang sedang berjalan di kartu ini")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (runningInstallments.isNotEmpty()) {
                                Text(
                                    text = "Cicilan Multi-Bulan (${runningInstallments.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.onSurfaceVariant
                                )
                                runningInstallments.forEach { info ->
                                    CreditPlanProgressRow(
                                        info = info,
                                        currencySymbol = sym,
                                        masked = masked,
                                        onClick = { openPlanDetail(info.plan) }
                                    )
                                }
                            }
                            if (runningOneTime.isNotEmpty()) {
                                if (runningInstallments.isNotEmpty()) {
                                    Spacer(Modifier.height(2.dp))
                                }
                                Text(
                                    text = "Tagihan & Belanja 1x (${runningOneTime.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.onSurfaceVariant
                                )
                                runningOneTime.forEach { info ->
                                    CreditPlanProgressRow(
                                        info = info,
                                        currencySymbol = sym,
                                        masked = masked,
                                        onClick = { openPlanDetail(info.plan) }
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Text(
                        text = "Cicilan Sudah Lunas (${completedPlans.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = c.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    if (completedPlans.isEmpty()) {
                        EmptyTabNotice("Belum ada cicilan yang selesai lunas di kartu ini")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            completedPlans.forEach { info ->
                                CreditPlanProgressRow(
                                    info = info,
                                    currencySymbol = sym,
                                    masked = masked,
                                    onClick = { openPlanDetail(info.plan) }
                                )
                            }
                        }
                    }
                }

                else -> {
                    Text(
                        text = "Riwayat Pembayaran (${cardPayments.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = c.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    if (cardPayments.isEmpty()) {
                        EmptyTabNotice("Belum ada pembayaran tagihan tercatat untuk kartu ini")
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.surfaceLow)
                                .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            cardPayments.forEachIndexed { idx, rec: CreditPaymentRecord ->
                                if (idx > 0) HorizontalDivider(color = c.outlineVariant)
                                val paidDate = MoneyCalculator.formatFullDate(MoneyCalculator.toLocalDate(rec.paidAtMillis))
                                val accountName = state.accountsById[rec.fromAccountId]?.name ?: "Rekening"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Tagihan ${CreditCalculator.formatYearMonthLabel(rec.cycleYearMonth)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = c.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$paidDate · Dari $accountName",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = MoneyCalculator.formatMoney(rec.amount, sym, masked = masked),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFeatureSettings = "tnum",
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = c.income
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    TextButton(
        onClick = { onDeleteFacility(facility) },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Text("Hapus ${facility.name}", color = c.error, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DetailHeroPill(text: String) {
    val c = MoneyTheme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(c.headerChip)
            .border(1.dp, c.headerBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = c.headerFg,
            maxLines = 1
        )
    }
}

@Composable
private fun StatementBreakdownRow(
    label: String,
    amountText: String,
    amountColor: Color,
    bold: Boolean = false
) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = if (bold) c.onSurface else c.onSurfaceVariant
        )
        Text(
            text = amountText,
            style = (if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall).copy(
                fontFeatureSettings = "tnum",
                fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = amountColor
        )
    }
}

@Composable
private fun CreditPlanProgressRow(
    info: PlanProgressInfo,
    currencySymbol: String,
    masked: Boolean,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    val plan = info.plan
    val isOneTime = plan.kind == com.danzyyy.moneytracker.domain.CreditPlanKind.BELANJA_RETAIL || info.totalTenorMonths <= 1
    val progressPct = (info.progressRatio * 100f).toInt()
    val pillText = when {
        info.isCompleted -> "Lunas"
        isOneTime -> "1x"
        else -> "${info.completedInstallmentsCount}/${info.totalTenorMonths}"
    }
    val pillBg = when {
        info.isCompleted -> c.incomeContainer
        isOneTime -> c.warningContainer
        else -> c.primaryContainer
    }
    val pillFg = when {
        info.isCompleted -> c.onIncomeContainer
        isOneTime -> c.onWarningContainer
        else -> c.onPrimaryContainer
    }
    val dateLabel = if (plan.purchaseDateMillis > 0L) {
        "Tgl ${CreditCalculator.formatShortDate(MoneyCalculator.toLocalDate(plan.purchaseDateMillis))}"
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = plan.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = c.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlanKindBadge(kind = plan.kind)
                    if (plan.responsiblePerson.isNotBlank()) {
                        StatusPill(
                            text = plan.responsiblePerson,
                            containerColor = c.icoBg,
                            contentColor = c.primary
                        )
                    }
                    Text(
                        text = buildString {
                            if (dateLabel != null) {
                                append(dateLabel)
                                append(" · ")
                            }
                            when {
                                info.isCompleted -> append("Selesai ${info.totalTenorMonths}/${info.totalTenorMonths}")
                                isOneTime -> append("Tagihan ${CreditCalculator.formatYearMonthLabel(plan.startYearMonth)}")
                                info.isUpcoming -> append("$progressPct% · Tagihan ${CreditCalculator.formatYearMonthLabel(plan.startYearMonth)}")
                                else -> append("$progressPct% · Sisa ${info.remainingInstallmentsCount} bln")
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            StatusPill(
                text = pillText,
                containerColor = pillBg,
                contentColor = pillFg
            )
        }

        if (!isOneTime || info.isCompleted) {
            FlatProgressTrack(
                progress = info.progressRatio,
                fillColor = if (info.isCompleted) c.income else c.primary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when {
                    info.isCompleted -> "Pokok ${MoneyCalculator.formatMoney(plan.principalAmount, currencySymbol, masked = masked)}"
                    isOneTime -> "Sekali bayar ${MoneyCalculator.formatMoney(info.nextInstallmentAmount, currencySymbol, masked = masked)}"
                    else -> "Angsuran ${MoneyCalculator.formatMoney(info.nextInstallmentAmount, currencySymbol, masked = masked)}/bln"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = c.onSurfaceVariant
            )
            Text(
                text = if (info.isCompleted) {
                    "Lunas"
                } else {
                    "Sisa ${MoneyCalculator.formatMoney(info.remainingTotalAmount, currencySymbol, masked = masked)}"
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.Bold
                ),
                color = if (info.isCompleted) c.income else c.onSurface
            )
        }
    }
}

@Composable
private fun DeleteIconPill(onClick: () -> Unit) {
    val c = MoneyTheme.colors
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(c.errorContainer)
            .tactileClickable(haptic = true, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        TrashVector(color = c.error, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun EmptyTabNotice(text: String) {
    val c = MoneyTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant
        )
    }
}
