package com.danzyyy.moneytracker.ui.components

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
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPaymentRecord
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.FacilityStatement
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PlanProgressInfo
import com.danzyyy.moneytracker.ui.ActiveSheet
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.abs

@Composable
internal fun AddOrEditFacilitySheet(
    editing: CreditFacility?,
    defaultKind: CreditFacilityKind,
    currencySymbol: String,
    onSave: (
        name: String,
        kind: CreditFacilityKind,
        creditLimit: Long,
        statementDay: Int,
        dueDaysAfterStatement: Int,
        monthlyFee: Long,
        feeLabel: String,
        initialCarryBalance: Long
    ) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var kind by remember(editing, defaultKind) { mutableStateOf(editing?.kind ?: defaultKind) }
    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var limitInput by remember(editing) {
        mutableStateOf(if (editing != null && editing.creditLimit > 0L) editing.creditLimit.toString() else "")
    }
    var statementDayInput by remember(editing) {
        mutableStateOf(editing?.statementDay?.toString() ?: "")
    }
    var dueDaysInput by remember(editing) {
        mutableStateOf(editing?.dueDaysAfterStatement?.toString() ?: "")
    }
    var monthlyFeeInput by remember(editing) {
        mutableStateOf(if (editing != null && editing.monthlyFee > 0L) editing.monthlyFee.toString() else "")
    }
    var feeLabel by remember(editing) {
        mutableStateOf(editing?.feeLabel ?: "")
    }
    // 0 = Normal (0), 1 = Kurang Bayar (+), 2 = Lebih Bayar (-)
    var carryMode by remember(editing) {
        mutableIntStateOf(
            when {
                editing == null || editing.initialCarryBalance == 0L -> 0
                editing.initialCarryBalance > 0L -> 1
                else -> 2
            }
        )
    }
    var carryAmountInput by remember(editing) {
        mutableStateOf(
            if (editing != null && editing.initialCarryBalance != 0L) {
                abs(editing.initialCarryBalance).toString()
            } else {
                ""
            }
        )
    }

    SheetHeader(
        title = if (editing == null) "Tambah Kartu Kredit / PayLater" else "Atur ${editing.name}",
        subtitle = "Isi data kartu atau PayLater secara manual",
        onClose = onClose
    )

    SegmentedToggleRow(
        options = CreditFacilityKind.entries.map { it.label },
        selectedIndex = CreditFacilityKind.entries.indexOf(kind),
        onSelect = { idx -> kind = CreditFacilityKind.entries[idx] },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(12.dp))
    CleanTextField(
        value = name,
        onValueChange = { name = it },
        label = "Nama Kartu Kredit / PayLater"
    )

    Spacer(Modifier.height(10.dp))
    AmountTextField(
        value = limitInput,
        onValueChange = { limitInput = it },
        label = "Limit Kredit ($currencySymbol)",
        currencySymbol = currencySymbol
    )

    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CleanTextField(
            value = statementDayInput,
            onValueChange = { statementDayInput = sanitizeNumericInput(it, maxDigits = 2) },
            label = "Tanggal Cetak (1–28)",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )
        CleanTextField(
            value = dueDaysInput,
            onValueChange = { dueDaysInput = sanitizeNumericInput(it, maxDigits = 2) },
            label = "Jatuh Tempo (+Hari)",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )
    }

    val stmtDayVal = statementDayInput.toIntOrNull()
    val dueDaysVal = dueDaysInput.toIntOrNull()
    if (stmtDayVal != null && dueDaysVal != null && stmtDayVal in 1..28 && dueDaysVal in 1..60) {
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Tagihan terbit tgl $stmtDayVal, jatuh tempo $dueDaysVal hari setelah tagihan muncul.",
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant
        )
    }

    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AmountTextField(
            value = monthlyFeeInput,
            onValueChange = { monthlyFeeInput = it },
            label = "Biaya Bulanan ($currencySymbol)",
            currencySymbol = currencySymbol,
            modifier = Modifier.weight(1f)
        )
        CleanTextField(
            value = feeLabel,
            onValueChange = { feeLabel = it },
            label = "Nama Biaya Bulanan",
            modifier = Modifier.weight(1f)
        )
    }
    Spacer(Modifier.height(4.dp))
    Text(
        text = "Biaya bulanan (seperti materai Rp 5.000 pada kartu kredit) ditagihkan tiap ada tagihan aktif.",
        style = MaterialTheme.typography.bodySmall,
        color = c.onSurfaceVariant
    )

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Saldo Bawaan Awal (Opsional)")
    Spacer(Modifier.height(6.dp))
    SegmentedToggleRow(
        options = listOf("Nol", "Kurang Bayar", "Lebih Bayar"),
        selectedIndex = carryMode,
        onSelect = { carryMode = it },
        modifier = Modifier.fillMaxWidth()
    )

    if (carryMode != 0) {
        Spacer(Modifier.height(8.dp))
        AmountTextField(
            value = carryAmountInput,
            onValueChange = { carryAmountInput = it },
            label = if (carryMode == 1) "Sisa Tagihan Lalu ($currencySymbol)" else "Deposit Lebih Bayar ($currencySymbol)",
            currencySymbol = currencySymbol
        )
    }

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = if (editing == null) "Simpan ${kind.label}" else "Perbarui ${kind.label}",
        onClick = {
            val rawCarry = carryAmountInput.toLongOrNull() ?: 0L
            val signedCarry = when (carryMode) {
                1 -> rawCarry
                2 -> -rawCarry
                else -> 0L
            }
            onSave(
                name,
                kind,
                limitInput.toLongOrNull() ?: 0L,
                statementDayInput.toIntOrNull() ?: 0,
                dueDaysInput.toIntOrNull() ?: 0,
                monthlyFeeInput.toLongOrNull() ?: 0L,
                feeLabel.trim(),
                signedCarry
            )
        },
        modifier = Modifier.fillMaxWidth()
    )

    if (editing != null) {
        Spacer(Modifier.height(6.dp))
        TextButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Hapus ${editing.name}", color = c.error, fontWeight = FontWeight.Bold)
        }
    }
}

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
                compareBy<PlanProgressInfo> { it.isUpcoming }
                    .thenBy { it.remainingInstallmentsCount }
                    .thenByDescending { it.remainingTotalAmount }
            )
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

    val openEditPlan: (CreditPlan) -> Unit = { plan ->
        onOpenSheet(
            ActiveSheet.AddOrEditCreditPlan(
                defaultFacilityId = plan.facilityId,
                defaultKind = plan.kind,
                editing = plan
            )
        )
    }

    SheetHeader(
        title = facility.name,
        subtitle = "${facility.kind.label} · ${runningPlans.size} aktif · ${completedPlans.size} lunas",
        onClose = onClose
    )

    // Banking Card Hero Summary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.headerBg)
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = if (statement.overpaymentCredit > 0L) {
                            "Saldo Lebih Bayar (${CreditCalculator.formatYearMonthLabel(statement.cycleYearMonth)})"
                        } else {
                            "Tagihan ${CreditCalculator.formatYearMonthLabel(statement.cycleYearMonth)}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = c.headerMuted
                    )
                    Text(
                        text = when {
                            statement.overpaymentCredit > 0L -> MoneyCalculator.formatMoney(statement.overpaymentCredit, sym, masked = masked)
                            statement.remainingToPay > 0L -> MoneyCalculator.formatMoney(statement.remainingToPay, sym, masked = masked)
                            else -> "Lunas · $sym 0"
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (statement.overpaymentCredit > 0L || statement.remainingToPay == 0L) c.headerArc else c.headerFg
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(c.headerChip)
                            .border(1.dp, c.headerBorder, RoundedCornerShape(7.dp))
                            .clickable {
                                onOpenSheet(ActiveSheet.AddOrEditFacility(editing = facility, defaultKind = facility.kind))
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Ubah",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = c.headerFg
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
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FlatProgressTrack(
                        progress = statement.limitUsageRatio,
                        fillColor = if (statement.limitUsageRatio > 0.85f) c.error else c.headerArc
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
                                text = MoneyCalculator.formatCompact(facility.creditLimit),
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
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DetailHeroPill("Cetak Tgl ${facility.statementDay}")
                DetailHeroPill("Tempo ${CreditCalculator.formatShortDate(statement.dueDate)}")
                DetailHeroPill(
                    if (facility.monthlyFee > 0L) {
                        "${facility.feeLabel} ${MoneyCalculator.formatCompact(facility.monthlyFee)}"
                    } else {
                        "Tanpa biaya bulanan"
                    }
                )
            }
        }
    }

    Spacer(Modifier.height(10.dp))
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
                .heightIn(min = 46.dp)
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
    when (selectedTab) {
        0 -> {
            // Summary strip for total obligation & payoff target
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surfaceLow)
                    .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                    .padding(12.dp)
                    .height(IntrinsicSize.Min)
            ) {
                Column(modifier = Modifier.weight(1f)) {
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
                        .padding(start = 12.dp)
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

            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surfaceLow)
                    .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        text = "Tidak ada angsuran jatuh tempo pada periode ini.",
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
                                .clickable { openEditPlan(due.plan) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val tag = if (due.plan.kind == CreditPlanKind.LOAN_ON_APP) "[Loan]" else "[Barang]"
                                Text(
                                    text = "$tag ${due.plan.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append("Bln ${due.installmentNumber}/${due.tenorMonths}")
                                        if (due.plan.responsiblePerson.isNotBlank()) {
                                            append(" · ${due.plan.responsiblePerson}")
                                        }
                                        if (due.interestPart > 0L) append(" + bunga")
                                        if (due.adminPart > 0L) append(" + admin")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = MoneyCalculator.formatMoney(due.totalDue, sym, masked = masked),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                                color = c.onSurface
                            )
                            DeleteIconPill(onClick = { onDeleteCreditPlan(due.plan) })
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

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surfaceLow)
                    .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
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
                    text = "Cicilan Berjalan (${runningPlans.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = c.onSurface
                )
                Text(
                    text = "Sisa ${MoneyCalculator.formatMoney(totalRemainingDebt, sym, masked = masked)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                    color = c.primary
                )
            }
            Spacer(Modifier.height(8.dp))
            if (runningPlans.isEmpty()) {
                EmptyTabNotice("Belum ada cicilan yang sedang berjalan di kartu ini.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    runningPlans.forEach { info ->
                        CreditPlanProgressRow(
                            info = info,
                            currencySymbol = sym,
                            masked = masked,
                            onEdit = { openEditPlan(info.plan) },
                            onDelete = { onDeleteCreditPlan(info.plan) }
                        )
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
            Spacer(Modifier.height(8.dp))
            if (completedPlans.isEmpty()) {
                EmptyTabNotice("Belum ada cicilan yang selesai lunas di kartu ini.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    completedPlans.forEach { info ->
                        CreditPlanProgressRow(
                            info = info,
                            currencySymbol = sym,
                            masked = masked,
                            onEdit = { openEditPlan(info.plan) },
                            onDelete = { onDeleteCreditPlan(info.plan) }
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
            Spacer(Modifier.height(8.dp))
            if (cardPayments.isEmpty()) {
                EmptyTabNotice("Belum ada pembayaran tagihan tercatat untuk kartu ini.")
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.surfaceLow)
                        .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                        .padding(12.dp),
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
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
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

    Spacer(Modifier.height(12.dp))
    TextButton(
        onClick = { onDeleteFacility(facility) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Hapus ${facility.name}", color = c.error, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DetailHeroPill(text: String) {
    val c = MoneyTheme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(c.headerChip)
            .border(1.dp, c.headerBorder, RoundedCornerShape(7.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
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
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val c = MoneyTheme.colors
    val plan = info.plan
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onEdit)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = plan.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = c.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(c.surfaceContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (plan.kind == CreditPlanKind.LOAN_ON_APP) "Loan" else "Barang",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.onSurfaceVariant
                        )
                    }
                    if (plan.responsiblePerson.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(c.icoBg)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = plan.responsiblePerson,
                                style = MaterialTheme.typography.labelSmall,
                                color = c.primary,
                                maxLines = 1
                            )
                        }
                    }
                }
                Text(
                    text = when {
                        info.isCompleted -> "Lunas ${info.totalTenorMonths}/${info.totalTenorMonths} · Selesai ${CreditCalculator.formatYearMonthLabel(info.endYearMonth.toString())}"
                        info.isUpcoming -> "Mulai ${CreditCalculator.formatYearMonthLabel(plan.startYearMonth)} · Tenor ${info.totalTenorMonths} bln"
                        else -> "Cicilan ${info.currentInstallmentIndex}/${info.totalTenorMonths} · Sisa ${info.remainingInstallmentsCount} bln · Lunas ${CreditCalculator.formatYearMonthLabel(info.endYearMonth.toString())}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            DeleteIconPill(onClick = onDelete)
        }

        FlatProgressTrack(
            progress = info.progressRatio,
            fillColor = if (info.isCompleted) c.income else c.primary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (info.isCompleted) {
                    "Pokok ${MoneyCalculator.formatMoney(plan.principalAmount, currencySymbol, masked = masked)}"
                } else {
                    "Angsuran ${MoneyCalculator.formatMoney(info.nextInstallmentAmount, currencySymbol, masked = masked)}/bln"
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
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(c.error.copy(alpha = 0.09f))
            .clickable(onClick = onClick),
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

@Composable
internal fun AddOrEditCreditPlanSheet(
    sheet: ActiveSheet.AddOrEditCreditPlan,
    state: MoneyTrackerUiState,
    onSave: (
        facilityId: String,
        kind: CreditPlanKind,
        title: String,
        principalAmount: Long,
        tenorMonths: Int,
        interestRateMonthlyPct: Double,
        adminFee: Long,
        adminFeeMode: AdminFeeMode,
        startYearMonth: String,
        responsiblePerson: String,
        disburseToAccountId: String?
    ) -> Unit,
    onDelete: () -> Unit,
    onAddFacility: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val editing = sheet.editing

    if (state.facilities.isEmpty()) {
        SheetHeader(
            title = "Belum Ada Kartu / PayLater",
            subtitle = "Buat Kartu Kredit atau PayLater terlebih dahulu untuk mencatat cicilan",
            onClose = onClose
        )
        PrimaryActionButton(
            text = "+ Tambah Kartu Kredit / PayLater",
            onClick = onAddFacility,
            modifier = Modifier.fillMaxWidth()
        )
        return
    }

    var selectedFacilityId by remember(editing, sheet.defaultFacilityId, state.facilities) {
        mutableStateOf(
            editing?.facilityId
                ?: sheet.defaultFacilityId
                ?: state.facilities.first().id
        )
    }
    var kind by remember(editing, sheet.defaultKind) {
        mutableStateOf(editing?.kind ?: sheet.defaultKind)
    }
    var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
    var responsiblePersonInput by remember(editing) { mutableStateOf(editing?.responsiblePerson ?: "") }
    var principalInput by remember(editing) {
        mutableStateOf(editing?.principalAmount?.toString() ?: "")
    }
    var tenorInput by remember(editing) {
        mutableStateOf(editing?.tenorMonths?.toString() ?: "")
    }
    var interestInput by remember(editing) {
        mutableStateOf(
            if (editing != null && editing.interestRateMonthlyPct > 0.0) {
                editing.interestRateMonthlyPct.toString()
            } else {
                ""
            }
        )
    }
    var adminFeeInput by remember(editing) {
        mutableStateOf(
            if (editing != null && editing.adminFee > 0L) editing.adminFee.toString() else ""
        )
    }
    var adminFeeMode by remember(editing) {
        mutableStateOf(editing?.adminFeeMode ?: AdminFeeMode.FIRST_BILL)
    }

    val nowYm = remember { YearMonth.now() }
    var startYm by remember(editing) {
        mutableStateOf(editing?.startYearMonth ?: nowYm.toString())
    }
    var showStartMonthPicker by remember { mutableStateOf(false) }
    var disburseAccountId by remember(state.accounts) {
        mutableStateOf<String?>(null)
    }

    if (showStartMonthPicker) {
        val parsedStart = CreditCalculator.parseYearMonth(startYm)
        YearMonthDayPickerDialog(
            title = "Mulai Masuk Tagihan",
            initialYear = parsedStart.year,
            initialMonth = parsedStart.monthValue,
            includeDayPicker = false,
            onDismiss = { showStartMonthPicker = false },
            onConfirm = { yr, mo, _ ->
                startYm = YearMonth.of(yr, mo).toString()
                showStartMonthPicker = false
            }
        )
    }

    SheetHeader(
        title = if (editing == null) "Tambah ${kind.label}" else "Ubah ${editing.title}",
        subtitle = "Isi data pokok, tenor, bunga bulanan, dan biaya admin",
        onClose = onClose
    )

    SegmentedToggleRow(
        options = CreditPlanKind.entries.map { it.label },
        selectedIndex = CreditPlanKind.entries.indexOf(kind),
        onSelect = { idx -> kind = CreditPlanKind.entries[idx] },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Pilih Kartu Kredit / PayLater")
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        state.facilities.forEach { fac ->
            SelectableChip(
                label = fac.name,
                selected = fac.id == selectedFacilityId,
                onClick = { selectedFacilityId = fac.id }
            )
        }
    }

    Spacer(Modifier.height(10.dp))
    CleanTextField(
        value = title,
        onValueChange = { title = it },
        label = if (kind == CreditPlanKind.CICILAN_BARANG) "Nama Barang / Marketplace" else "Keperluan Loan on App"
    )

    Spacer(Modifier.height(10.dp))
    CleanTextField(
        value = responsiblePersonInput,
        onValueChange = { responsiblePersonInput = it },
        label = "Penanggung Jawab (Kosongkan jika Pribadi)"
    )

    Spacer(Modifier.height(10.dp))
    AmountTextField(
        value = principalInput,
        onValueChange = { principalInput = it },
        label = if (kind == CreditPlanKind.CICILAN_BARANG) "Harga Pokok Barang ($sym)" else "Nominal Pencairan Pokok ($sym)",
        currencySymbol = sym
    )

    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CleanTextField(
            value = tenorInput,
            onValueChange = { tenorInput = sanitizeNumericInput(it, maxDigits = 3) },
            label = "Tenor (Bulan)",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )
        CleanTextField(
            value = interestInput,
            onValueChange = { raw ->
                interestInput = sanitizeDecimalInput(raw, maxDigitsBeforeDot = 3, maxDecimals = 2)
            },
            label = "Bunga / Bulan (%) Opsional",
            keyboardType = KeyboardType.Decimal,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(10.dp))
    AmountTextField(
        value = adminFeeInput,
        onValueChange = { adminFeeInput = it },
        label = "Biaya Admin Opsional ($sym)",
        currencySymbol = sym
    )

    val parsedAdmin = adminFeeInput.toLongOrNull() ?: 0L
    if (parsedAdmin > 0L) {
        Spacer(Modifier.height(8.dp))
        SheetFieldLabel("Cara Pembebanan Biaya Admin")
        Spacer(Modifier.height(6.dp))
        SegmentedToggleRow(
            options = AdminFeeMode.entries.map { it.label },
            selectedIndex = AdminFeeMode.entries.indexOf(adminFeeMode),
            onSelect = { idx -> adminFeeMode = AdminFeeMode.entries[idx] },
            modifier = Modifier.fillMaxWidth()
        )
    }

    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(c.surfaceLow)
            .clickable { showStartMonthPicker = true }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Mulai Masuk Tagihan",
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = CreditCalculator.formatYearMonthLabel(startYm),
                style = MaterialTheme.typography.titleSmall,
                color = c.onSurface
            )
            ChevronDownVector(color = c.onSurfaceVariant, sizeDp = 14.dp)
        }
    }

    if (kind == CreditPlanKind.LOAN_ON_APP && editing == null && state.accounts.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        SheetFieldLabel("Cairkan Dana Tunai ke Rekening (Opsional)")
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SelectableChip(
                label = "Tanpa Pencairan Kas",
                selected = disburseAccountId == null,
                onClick = { disburseAccountId = null }
            )
            state.accounts.forEach { acc ->
                SelectableChip(
                    label = acc.name,
                    selected = disburseAccountId == acc.id,
                    onClick = { disburseAccountId = acc.id }
                )
            }
        }
    }

    val principalVal = principalInput.toLongOrNull() ?: 0L
    val rawTenor = tenorInput.toIntOrNull() ?: 0
    val rateVal = interestInput.toDoubleOrNull() ?: 0.0
    if (principalVal > 0L && rawTenor in 1..120) {
        val (firstBill, nextBill) = CreditCalculator.previewMonthlyInstallment(
            principalAmount = principalVal,
            tenorMonths = rawTenor,
            interestRateMonthlyPct = rateVal,
            adminFee = parsedAdmin,
            adminFeeMode = adminFeeMode
        )
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(c.surfaceLow)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Estimasi Tagihan Ke-1", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                Text(
                    text = MoneyCalculator.formatMoney(firstBill, sym),
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                    color = c.onSurface
                )
            }
            if (rawTenor > 1 && nextBill != firstBill) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tagihan Bulan Ke-2 s/d $rawTenor", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                    Text(
                        text = "${MoneyCalculator.formatMoney(nextBill, sym)}/bln",
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        color = c.onSurface
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = if (editing == null) "Simpan ${kind.label}" else "Perbarui ${kind.label}",
        onClick = {
            onSave(
                selectedFacilityId,
                kind,
                title,
                principalVal,
                rawTenor,
                rateVal,
                parsedAdmin,
                adminFeeMode,
                startYm,
                responsiblePersonInput,
                if (kind == CreditPlanKind.LOAN_ON_APP && editing == null) disburseAccountId else null
            )
        },
        modifier = Modifier.fillMaxWidth()
    )

    if (editing != null) {
        Spacer(Modifier.height(6.dp))
        TextButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Hapus Cicilan Ini", color = c.error, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun PayFacilityBillSheet(
    statement: FacilityStatement,
    state: MoneyTrackerUiState,
    onPay: (amount: Long, fromAccountId: String) -> Unit,
    onAddAccount: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    SheetHeader(
        title = "Bayar ${statement.facility.name}",
        subtitle = "Periode ${CreditCalculator.formatYearMonthLabel(statement.cycleYearMonth)} • Jatuh tempo ${CreditCalculator.formatShortDate(statement.dueDate)}",
        onClose = onClose
    )

    if (state.accounts.isEmpty()) {
        Text(
            text = "Tambahkan rekening sumber dana terlebih dahulu untuk membayar tagihan kartu.",
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        PrimaryActionButton(
            text = "+ Tambah Rekening / Dompet",
            onClick = onAddAccount,
            modifier = Modifier.fillMaxWidth()
        )
        return
    }

    var selectedAccountId by remember(state.accounts) {
        mutableStateOf(state.accounts.first().id)
    }
    var amountInput by remember(statement) { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (statement.previousCarry != 0L) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = if (statement.previousCarry > 0L) "Kurang Bayar Bulan Lalu" else "Lebih Bayar Bulan Lalu",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (statement.previousCarry > 0L) c.error else c.income
                )
                Text(
                    text = MoneyCalculator.formatMoney(statement.previousCarry, sym, signed = true),
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.SemiBold),
                    color = if (statement.previousCarry > 0L) c.error else c.income
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Cicilan & Loan (${statement.activeDues.size} item)", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            Text(
                text = MoneyCalculator.formatMoney(statement.installmentsSubtotal, sym),
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.SemiBold),
                color = c.onSurface
            )
        }
        if (statement.statementFee > 0L) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(statement.facility.feeLabel, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                Text(
                    text = MoneyCalculator.formatMoney(statement.statementFee, sym),
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.SemiBold),
                    color = c.onSurface
                )
            }
        }
        if (statement.paidThisCycle > 0L) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Sudah Dibayar Bulan Ini", style = MaterialTheme.typography.bodySmall, color = c.income)
                Text(
                    text = "-${MoneyCalculator.formatMoney(statement.paidThisCycle, sym)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.SemiBold),
                    color = c.income
                )
            }
        }
        HorizontalDivider(color = c.outlineVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Sisa Tagihan Bulan Ini", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
            Text(
                text = MoneyCalculator.formatMoney(statement.remainingToPay, sym),
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = c.onSurface
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Sumber Dana Pembayaran")
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        state.accounts.forEach { acc ->
            SelectableChip(
                label = "${acc.name} (${MoneyCalculator.formatMoney(acc.balance, sym, masked = state.hideAmounts)})",
                selected = acc.id == selectedAccountId,
                onClick = { selectedAccountId = acc.id }
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    AmountTextField(
        value = amountInput,
        onValueChange = { amountInput = it },
        label = "Nominal Pembayaran ($sym)",
        currencySymbol = sym
    )

    val typedAmount = amountInput.toLongOrNull() ?: 0L
    if (typedAmount > 0L) {
        val diff = statement.remainingToPay - typedAmount
        val (statusBg, statusColor, statusMsg) = when {
            diff == 0L -> Triple(
                c.incomeContainer,
                c.income,
                "Tagihan bulan ini lunas penuh dan tercatat di Pengeluaran Cicilan."
            )
            diff < 0L -> Triple(
                c.incomeContainer,
                c.income,
                "Lebih bayar ${MoneyCalculator.formatMoney(-diff, sym)} otomatis memotong tagihan bulan berikutnya."
            )
            else -> Triple(
                c.goldSoft,
                c.onSurface,
                "Kurang bayar ${MoneyCalculator.formatMoney(diff, sym)} otomatis ditambahkan ke tagihan bulan berikutnya."
            )
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(statusBg)
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Text(
                text = statusMsg,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = statusColor
            )
        }
    }

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = "Konfirmasi Pembayaran",
        onClick = { onPay(typedAmount, selectedAccountId) },
        modifier = Modifier.fillMaxWidth()
    )
}
