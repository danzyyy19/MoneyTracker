package com.servvo.moneytracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.servvo.moneytracker.domain.CreditCalculator
import com.servvo.moneytracker.domain.CreditFacility
import com.servvo.moneytracker.domain.CreditFacilityKind
import com.servvo.moneytracker.domain.CreditPlan
import com.servvo.moneytracker.domain.CreditPlanKind
import com.servvo.moneytracker.domain.FacilityStatement
import com.servvo.moneytracker.domain.MoneyCalculator
import com.servvo.moneytracker.domain.QuickActionId
import com.servvo.moneytracker.ui.MoneyTrackerUiState
import com.servvo.moneytracker.ui.components.ChevronVector
import com.servvo.moneytracker.ui.components.CreditFacilityVector
import com.servvo.moneytracker.ui.components.FlatProgressTrack
import com.servvo.moneytracker.ui.components.HeaderWatermark
import com.servvo.moneytracker.ui.components.PlusVector
import com.servvo.moneytracker.ui.components.PrimaryActionButton
import com.servvo.moneytracker.ui.components.QuickActionVector
import com.servvo.moneytracker.ui.components.SecondaryActionButton
import com.servvo.moneytracker.ui.components.SectionBand
import com.servvo.moneytracker.ui.components.SectionHeader
import com.servvo.moneytracker.ui.theme.MoneyTheme

@Composable
fun CicilanScreen(
    state: MoneyTrackerUiState,
    onStepCycle: (Int) -> Unit,
    onAddFacility: (CreditFacilityKind) -> Unit,
    onEditFacility: (CreditFacility) -> Unit,
    onOpenFacilityDetail: (String) -> Unit,
    onAddPlan: (String?, CreditPlanKind) -> Unit,
    onEditPlan: (CreditPlan) -> Unit,
    onPayStatement: (FacilityStatement) -> Unit,
    onOpenRecurringBills: () -> Unit,
    onOpenDebts: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val viewedMonthLabel = state.viewedFacilityStatements.firstOrNull()?.cycleYearMonth?.let {
        CreditCalculator.formatYearMonthLabel(it)
    } ?: state.activeCycle.titleLabel

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surfaceLowest),
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        // 1. Header & Consolidated Monthly Credit Summary
        item(key = "cicilan_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.headerBg)
            ) {
                HeaderWatermark(modifier = Modifier.matchParentSize())

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Cicilan & Kartu",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.headerFg
                            )
                            Text(
                                text = "Kartu Kredit, PayLater & Loan",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.headerMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(c.headerChip)
                                    .border(1.dp, c.headerBorder, RoundedCornerShape(9.dp))
                                    .clickable { onStepCycle(-1) },
                                contentAlignment = Alignment.Center
                            ) {
                                ChevronVector(color = c.headerFg, pointingLeft = true, sizeDp = 14.dp)
                            }
                            Text(
                                text = viewedMonthLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = c.headerFg,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(c.headerChip)
                                    .border(1.dp, c.headerBorder, RoundedCornerShape(9.dp))
                                    .clickable(enabled = state.cycleOffset < 6) { onStepCycle(1) },
                                contentAlignment = Alignment.Center
                            ) {
                                ChevronVector(
                                    color = if (state.cycleOffset < 6) c.headerFg else c.headerMuted.copy(alpha = 0.35f),
                                    pointingLeft = false,
                                    sizeDp = 14.dp
                                )
                            }
                        }
                    }

                    // Summary Panel
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.headerChip)
                            .border(1.dp, c.headerBorder, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Sisa tagihan $viewedMonthLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.headerMuted
                                )
                                Text(
                                    text = MoneyCalculator.formatMoney(state.totalViewedCreditRemaining, sym, masked = state.hideAmounts),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = c.headerFg
                                )
                            }
                            VerticalDivider(modifier = Modifier.fillMaxHeight(), color = c.headerBorder, thickness = 1.dp)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp)
                            ) {
                                Text(
                                    text = "Pengeluaran cicilan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.headerMuted
                                )
                                Text(
                                    text = MoneyCalculator.formatMoney(state.viewedCycleStats.installmentExpense, sym, masked = state.hideAmounts),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = c.headerArc
                                )
                            }
                        }

                        // 3 Direct Creation Shortcuts
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HeaderActionChip(
                                label = "+ Kartu / PayLater",
                                accent = true,
                                onClick = { onAddFacility(CreditFacilityKind.CREDIT_CARD) },
                                modifier = Modifier.weight(1.1f)
                            )
                            HeaderActionChip(
                                label = "+ Barang",
                                accent = false,
                                onClick = { onAddPlan(state.facilities.firstOrNull()?.id, CreditPlanKind.CICILAN_BARANG) },
                                modifier = Modifier.weight(0.95f)
                            )
                            HeaderActionChip(
                                label = "+ Loan",
                                accent = false,
                                onClick = { onAddPlan(state.facilities.firstOrNull()?.id, CreditPlanKind.LOAN_ON_APP) },
                                modifier = Modifier.weight(0.95f)
                            )
                        }
                    }
                }
            }
        }

        // 2. Statements per Credit Card / PayLater
        if (state.viewedFacilityStatements.isEmpty()) {
            item(key = "empty_facilities") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Belum ada Kartu Kredit atau PayLater",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.onSurface
                    )
                    Text(
                        text = "Tambahkan kartu kredit (misal Tokopedia Card, BCA, Mandiri) atau akun PayLater untuk menggabungkan banyak cicilan barang maupun Loan on App dalam satu tagihan bulanan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryActionButton(
                            text = "+ Kartu Kredit",
                            onClick = { onAddFacility(CreditFacilityKind.CREDIT_CARD) },
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryActionButton(
                            text = "+ PayLater",
                            onClick = { onAddFacility(CreditFacilityKind.PAYLATER) },
                            modifier = Modifier.weight(1f).heightIn(min = 46.dp)
                        )
                    }
                }
                SectionBand()
            }
        } else {
            state.viewedFacilityStatements.forEach { stmt ->
                item(key = "stmt_${stmt.facility.id}") {
                    FacilityStatementBlock(
                        stmt = stmt,
                        currencySymbol = sym,
                        masked = state.hideAmounts,
                        onOpenDetail = { onOpenFacilityDetail(stmt.facility.id) },
                        onEditFacility = { onEditFacility(stmt.facility) },
                        onAddBarang = { onAddPlan(stmt.facility.id, CreditPlanKind.CICILAN_BARANG) },
                        onAddLoan = { onAddPlan(stmt.facility.id, CreditPlanKind.LOAN_ON_APP) },
                        onEditPlan = onEditPlan,
                        onPayBill = { onPayStatement(stmt) }
                    )
                    SectionBand()
                }
            }
        }

        // 3. Tagihan Rutin & Hutang Pribadi Band
        item(key = "other_obligations") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.surfaceLowest)
            ) {
                SectionHeader(
                    title = "Tagihan Rutin & Hutang Pribadi",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
                HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenRecurringBills)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(c.icoBg),
                        contentAlignment = Alignment.Center
                    ) {
                        QuickActionVector(action = QuickActionId.TAGIHAN, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tagihan Bulanan Rutin", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                        Text(
                            text = if (state.recurringBills.isEmpty()) "Listrik, internet, langganan" else "${state.unpaidBillsCount} belum dibayar dari ${state.recurringBills.size} tagihan",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceVariant
                        )
                    }
                    ChevronVector(color = c.onSurfaceVariant, sizeDp = 15.dp)
                }

                HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenDebts)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(c.icoBg),
                        contentAlignment = Alignment.Center
                    ) {
                        QuickActionVector(action = QuickActionId.HUTANG, modifier = Modifier.size(20.dp))
                    }
                    val activeDebts = state.debts.count { !it.settled }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hutang & Piutang Pribadi", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                        Text(
                            text = if (state.debts.isEmpty()) "Catat pinjaman & cicilan bertahap" else "$activeDebts catatan belum lunas",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceVariant
                        )
                    }
                    ChevronVector(color = c.onSurfaceVariant, sizeDp = 15.dp)
                }
            }
        }
    }
}

@Composable
private fun HeaderActionChip(
    label: String,
    accent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (accent) c.headerArc else c.headerBg)
            .border(1.dp, if (accent) c.headerArc else c.headerBorder, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (accent) Color(0xFF171307) else c.headerFg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FacilityStatementBlock(
    stmt: FacilityStatement,
    currencySymbol: String,
    masked: Boolean,
    onOpenDetail: () -> Unit,
    onEditFacility: () -> Unit,
    onAddBarang: () -> Unit,
    onAddLoan: () -> Unit,
    onEditPlan: (CreditPlan) -> Unit,
    onPayBill: () -> Unit
) {
    val c = MoneyTheme.colors
    val fac = stmt.facility

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.surfaceLowest)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Card Title & Dates
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.icoBg)
                    .clickable(onClick = onEditFacility),
                contentAlignment = Alignment.Center
            ) {
                CreditFacilityVector(kind = fac.kind, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = fac.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = c.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(c.surfaceContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = fac.kind.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = c.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "Terbit ${CreditCalculator.formatShortDate(stmt.statementDate)} · Jatuh tempo ${CreditCalculator.formatShortDate(stmt.dueDate)} (+${fac.dueDaysAfterStatement} hr)",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SecondaryActionButton(text = "Atur", onClick = onOpenDetail)
        }

        // Limit bar if configured
        if (fac.creditLimit > 0L) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Limit tersedia ${MoneyCalculator.formatMoney(stmt.availableLimit, currencySymbol, masked = masked)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = c.onSurfaceVariant
                    )
                    Text(
                        text = "Total ${MoneyCalculator.formatCompact(fac.creditLimit)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = c.onSurfaceVariant
                    )
                }
                FlatProgressTrack(
                    progress = stmt.limitUsageRatio,
                    fillColor = if (stmt.limitUsageRatio >= 0.85f) c.error else c.primary
                )
            }
        }

        // Consolidated Items Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.surfaceLow)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (stmt.previousCarry != 0L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (stmt.previousCarry > 0L) "Kurang bayar bulan lalu" else "Potongan lebih bayar bulan lalu",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (stmt.previousCarry > 0L) c.error else c.income
                    )
                    Text(
                        text = MoneyCalculator.formatMoney(stmt.previousCarry, currencySymbol, signed = true, masked = masked),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (stmt.previousCarry > 0L) c.error else c.income
                    )
                }
            }

            if (stmt.activeDues.isEmpty()) {
                Text(
                    text = "Belum ada cicilan berjalan pada periode ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            } else {
                stmt.activeDues.take(6).forEach { due ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onEditPlan(due.plan) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val tag = if (due.plan.kind == CreditPlanKind.LOAN_ON_APP) "[Loan]" else "[Barang]"
                            Text(
                                text = "$tag ${due.plan.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val extra = buildString {
                                append("Bulan ${due.installmentNumber}/${due.tenorMonths}")
                                if (due.interestPart > 0L) append(" + bunga")
                                if (due.adminPart > 0L) append(" + admin")
                            }
                            Text(
                                text = extra,
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = MoneyCalculator.formatMoney(due.totalDue, currencySymbol, masked = masked),
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            color = c.onSurface
                        )
                    }
                }
                if (stmt.activeDues.size > 6) {
                    Text(
                        text = "+${stmt.activeDues.size - 6} cicilan lainnya di kartu ini (ketuk Atur)",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.primary,
                        modifier = Modifier.clickable(onClick = onOpenDetail)
                    )
                }
            }

            if (stmt.statementFee > 0L) {
                HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = fac.feeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant
                    )
                    Text(
                        text = MoneyCalculator.formatMoney(stmt.statementFee, currencySymbol, masked = masked),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = c.onSurface
                    )
                }
            }

            if (stmt.paidThisCycle > 0L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Sudah dibayar periode ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.income
                    )
                    Text(
                        text = "-${MoneyCalculator.formatMoney(stmt.paidThisCycle, currencySymbol, masked = masked)}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = c.income
                    )
                }
            }
        }

        // Total & Actions Footer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (stmt.overpaymentCredit > 0L) {
                    Text("Saldo lebih bayar (lanjut bln depan)", style = MaterialTheme.typography.labelSmall, color = c.income)
                    Text(
                        text = MoneyCalculator.formatMoney(stmt.overpaymentCredit, currencySymbol, masked = masked),
                        style = MaterialTheme.typography.titleLarge,
                        color = c.income
                    )
                } else {
                    Text(
                        text = if (stmt.remainingToPay > 0L) "Tagihan harus dibayar" else "Status tagihan",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant
                    )
                    Text(
                        text = if (stmt.remainingToPay > 0L) {
                            MoneyCalculator.formatMoney(stmt.remainingToPay, currencySymbol, masked = masked)
                        } else {
                            "Lunas / Rp 0"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = if (stmt.remainingToPay > 0L) c.onSurface else c.income
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SecondaryActionButton(text = "+ Barang", onClick = onAddBarang)
                if (fac.kind == CreditFacilityKind.CREDIT_CARD) {
                    SecondaryActionButton(text = "+ Loan", onClick = onAddLoan)
                }
                if (stmt.remainingToPay > 0L || stmt.activeDues.isNotEmpty()) {
                    PrimaryActionButton(
                        text = "Bayar",
                        onClick = onPayBill
                    )
                }
            }
        }
    }
}
