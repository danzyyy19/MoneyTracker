package com.danzyyy.moneytracker.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.Account
import com.danzyyy.moneytracker.domain.BudgetEnvelope
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.FacilityStatement
import com.danzyyy.moneytracker.domain.MainTab
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.QuickActionId
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.components.BellVector
import com.danzyyy.moneytracker.ui.components.BrandLogoMark
import com.danzyyy.moneytracker.ui.components.CategoryVector
import com.danzyyy.moneytracker.ui.components.CreditFacilityVector
import com.danzyyy.moneytracker.ui.components.EyeVector
import com.danzyyy.moneytracker.ui.components.FlatProgressTrack
import com.danzyyy.moneytracker.ui.components.HeaderWatermark
import com.danzyyy.moneytracker.ui.components.PlusVector
import com.danzyyy.moneytracker.ui.components.PocketTabStrip
import com.danzyyy.moneytracker.ui.components.PrimaryActionButton
import com.danzyyy.moneytracker.ui.components.QuickActionVector
import com.danzyyy.moneytracker.ui.components.SecondaryActionButton
import com.danzyyy.moneytracker.ui.components.SectionBand
import com.danzyyy.moneytracker.ui.components.SectionHeader
import com.danzyyy.moneytracker.ui.components.TransactionRow
import com.danzyyy.moneytracker.ui.theme.MoneyTheme

@Composable
fun BerandaScreen(
    state: MoneyTrackerUiState,
    onSelectPocket: (String) -> Unit,
    onTogglePrivacy: () -> Unit,
    onQuickAction: (QuickActionId) -> Unit,
    onNavigateTab: (MainTab) -> Unit,
    onOpenTransaction: (TransactionRecord) -> Unit,
    onOpenBills: () -> Unit,
    onAddAccount: () -> Unit,
    onEditAccount: (Account) -> Unit,
    onEditBudget: (BudgetEnvelope) -> Unit,
    onOpenCategories: () -> Unit,
    onOpenProfile: () -> Unit,
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit,
    onPayFacility: (FacilityStatement) -> Unit,
    onAddFacility: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val selectedAccount = remember(state.selectedPocketId, state.accounts) {
        state.accounts.firstOrNull { it.id == state.selectedPocketId }
    }

    val cycleTxs = state.currentCycleStats.cycleTransactions
    val shownTxs = remember(cycleTxs, selectedAccount) {
        if (selectedAccount == null) {
            cycleTxs
        } else {
            cycleTxs.filter { it.accountId == selectedAccount.id || it.toAccountId == selectedAccount.id }
        }
    }

    val (inflow, outflow) = remember(cycleTxs, selectedAccount, state.currentCycleStats) {
        if (selectedAccount == null) {
            state.currentCycleStats.totalIncome to state.currentCycleStats.totalExpense
        } else {
            var inc = 0L
            var exp = 0L
            for (tx in cycleTxs) {
                when (tx.type) {
                    TxType.INCOME -> if (tx.accountId == selectedAccount.id) inc += tx.amount
                    TxType.EXPENSE -> if (tx.accountId == selectedAccount.id) exp += tx.amount
                    TxType.TRANSFER -> {
                        if (tx.toAccountId == selectedAccount.id) inc += tx.amount
                        if (tx.accountId == selectedAccount.id) exp += tx.amount
                    }
                }
            }
            inc to exp
        }
    }

    val pocketTabs = remember(state.accounts) {
        buildList {
            add("semua" to "Semua Kas")
            state.accounts.forEach { add(it.id to it.shortName) }
            add("__add__" to "+ Rekening")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surfaceLowest),
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        // 1. Authoritative Integrated Banking Command Header
        item(key = "command_header") {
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
                        .padding(top = 10.dp, bottom = 14.dp)
                ) {
                    // Identity & Alert Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenProfile)
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BrandLogoMark(modifier = Modifier.size(36.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.headerFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${state.ledgerSubtitle} (${state.activeCycle.rangeLabel})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.headerMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(c.headerChip)
                                    .border(1.dp, c.headerBorder, RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenBills),
                                contentAlignment = Alignment.Center
                            ) {
                                BellVector(color = c.headerFg, modifier = Modifier.size(18.dp))
                                if (state.totalAlertCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(c.headerArc)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(c.headerChip)
                                    .border(1.dp, c.headerBorder, RoundedCornerShape(10.dp))
                                    .clickable(onClick = onTogglePrivacy),
                                contentAlignment = Alignment.Center
                            ) {
                                EyeVector(
                                    hidden = state.hideAmounts,
                                    color = c.headerFg,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Pocket Switcher Strip
                    PocketTabStrip(
                        tabs = pocketTabs,
                        selectedId = state.selectedPocketId,
                        onSelect = { id ->
                            if (id == "__add__") onAddAccount() else onSelectPocket(id)
                        }
                    )

                    Spacer(Modifier.height(6.dp))

                    // Master Balance & 3-Metric Ledger Block
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.headerChip)
                            .border(1.dp, c.headerBorder, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val label = when {
                                state.accounts.isEmpty() -> "Saldo kas belum diatur"
                                selectedAccount == null -> "Total saldo (${state.accounts.size} rekening)"
                                else -> "${selectedAccount.name} (${selectedAccount.kind.label})"
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.headerMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (selectedAccount != null) {
                                Text(
                                    text = "Ubah",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.headerArc,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onEditAccount(selectedAccount) }
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            } else if (state.currentCycleStats.totalBudgetCap > 0L) {
                                Text(
                                    text = "Jatah ${MoneyCalculator.formatCompact(state.currentCycleStats.dailySafeAllowance)}/hr",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                    color = c.headerArc
                                )
                            }
                        }

                        val shownBalance = selectedAccount?.balance ?: state.totalCashBalance
                        Text(
                            text = MoneyCalculator.formatMoney(shownBalance, sym, masked = state.hideAmounts),
                            style = MaterialTheme.typography.displaySmall,
                            color = c.headerFg
                        )

                        HorizontalDivider(color = c.headerBorder, thickness = 1.dp)

                        // Dense 3-Column Metrics: Masuk | Keluar | Cicilan
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeaderMetricCol(
                                title = "Pemasukan",
                                value = MoneyCalculator.formatMoney(inflow, sym, masked = state.hideAmounts),
                                valueColor = Color(0xFF6CE0B3),
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(modifier = Modifier.fillMaxHeight(), color = c.headerBorder, thickness = 1.dp)
                            HeaderMetricCol(
                                title = "Pengeluaran",
                                value = MoneyCalculator.formatMoney(outflow, sym, masked = state.hideAmounts),
                                valueColor = c.headerFg,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                            )
                            VerticalDivider(modifier = Modifier.fillMaxHeight(), color = c.headerBorder, thickness = 1.dp)
                            val cicilanFigure = if (state.totalUnpaidCreditThisCycle > 0L) {
                                state.totalUnpaidCreditThisCycle
                            } else {
                                state.currentCycleStats.installmentExpense
                            }
                            val cicilanTitle = if (state.totalUnpaidCreditThisCycle > 0L) "Tagihan Cicilan" else "Bayar Cicilan"
                            HeaderMetricCol(
                                title = cicilanTitle,
                                value = MoneyCalculator.formatMoney(cicilanFigure, sym, masked = state.hideAmounts),
                                valueColor = c.headerArc,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onNavigateTab(MainTab.CICILAN) }
                                    .padding(start = 8.dp)
                            )
                        }

                        // Instant Primary Transaction Buttons (Zero Floating FAB needed)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(c.headerArc)
                                    .clickable(onClick = if (state.accounts.isEmpty()) onAddAccount else onAddExpense)
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                PlusVector(color = Color(0xFF171307), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (state.accounts.isEmpty()) "Tambah Rekening" else "Catat Keluar",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF171307),
                                    maxLines = 1
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(c.headerBg)
                                    .border(1.dp, c.headerBorder, RoundedCornerShape(10.dp))
                                    .clickable(onClick = if (state.accounts.isEmpty()) onAddAccount else onAddIncome)
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                PlusVector(color = c.headerFg, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Catat Masuk",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.headerFg,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Dense Full-Width Service Matrix (4x2)
        if (state.showQuickActionsOnHome) {
            item(key = "quick_actions") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionId.entries.chunked(4).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            row.forEach { action ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onQuickAction(action) }
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(c.icoBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        QuickActionVector(action = action, modifier = Modifier.size(22.dp))
                                    }
                                    Text(
                                        text = action.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
                SectionBand()
            }
        }

        // 3. Dedicated Credit Card & PayLater Active Billing Band
        item(key = "credit_band") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.surfaceLowest)
            ) {
                SectionHeader(
                    title = "Kartu Kredit & PayLater",
                    actionLabel = if (state.facilities.isEmpty()) "+ Kartu" else "Kelola",
                    onAction = {
                        if (state.facilities.isEmpty()) onAddFacility() else onNavigateTab(MainTab.CICILAN)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
                HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                if (state.currentFacilityStatements.isEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onAddFacility)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pantau cicilan barang & Loan on App",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.onSurface
                            )
                            Text(
                                text = "Gabungkan tagihan bulanan per kartu atau PayLater",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        SecondaryActionButton(text = "+ Tambah", onClick = onAddFacility)
                    }
                } else {
                    state.currentFacilityStatements.forEachIndexed { idx, stmt ->
                        if (idx > 0) HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateTab(MainTab.CICILAN) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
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
                                CreditFacilityVector(kind = stmt.facility.kind, modifier = Modifier.size(22.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stmt.facility.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = c.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val statusLine = when {
                                    stmt.overpaymentCredit > 0L -> "Lebih bayar ${MoneyCalculator.formatMoney(stmt.overpaymentCredit, sym, masked = state.hideAmounts)}"
                                    stmt.remainingToPay > 0L -> "${stmt.activeDues.size} item, tempo ${CreditCalculator.formatShortDate(stmt.dueDate)}"
                                    else -> "Lunas bulan ini"
                                }
                                Text(
                                    text = statusLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (stmt.overpaymentCredit > 0L) c.income else c.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (stmt.remainingToPay > 0L) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = MoneyCalculator.formatMoney(stmt.remainingToPay, sym, masked = state.hideAmounts),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFeatureSettings = "tnum",
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = c.error
                                    )
                                    Box(
                                        modifier = Modifier
                                            .heightIn(min = 34.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(c.primary)
                                            .clickable { onPayFacility(stmt) }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Bayar",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = c.onPrimary
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "Lunas",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.income
                                )
                            }
                        }
                    }
                }
            }
            SectionBand()
        }

        // 4. Full-Width Pagu Anggaran Band
        if (state.showBudgetOnHome) {
            item(key = "budget_band") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                ) {
                    SectionHeader(
                        title = "Pagu Anggaran",
                        actionLabel = "Atur",
                        onAction = onOpenCategories,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                    val envelopes = state.currentCycleStats.envelopes
                    if (envelopes.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Belum ada kategori anggaran",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.onSurfaceVariant
                            )
                            SecondaryActionButton(text = "+ Kategori", onClick = onOpenCategories)
                        }
                    } else {
                        val topFour = remember(envelopes) {
                            envelopes
                                .sortedWith(compareByDescending<BudgetEnvelope> { it.capAmount > 0L }.thenByDescending { it.spentAmount })
                                .take(4)
                        }
                        topFour.forEachIndexed { idx, env ->
                            if (idx > 0) HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                            val barColor = when {
                                env.isOver -> c.error
                                env.isWarning -> c.gold
                                else -> c.primary
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onEditBudget(env) }
                                    .padding(horizontal = 16.dp, vertical = 11.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CategoryVector(iconKey = env.category.iconKey, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = env.category.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = c.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (env.capAmount > 0L) {
                                            "${MoneyCalculator.formatMoney(env.spentAmount, sym, masked = state.hideAmounts)} / ${MoneyCalculator.formatCompact(env.capAmount)}"
                                        } else {
                                            MoneyCalculator.formatMoney(env.spentAmount, sym, masked = state.hideAmounts)
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                        color = if (env.isOver) c.error else c.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                if (env.capAmount > 0L) {
                                    FlatProgressTrack(progress = env.progressRatio, fillColor = barColor)
                                }
                            }
                        }
                    }
                }
                SectionBand()
            }
        }

        // 5. Full-Bleed Mutasi Terbaru Ledger
        item(key = "recent_mutations") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.surfaceLowest)
            ) {
                SectionHeader(
                    title = if (selectedAccount == null) "Mutasi Terbaru" else "Mutasi ${selectedAccount.shortName}",
                    actionLabel = "Semua",
                    onAction = { onNavigateTab(MainTab.RIWAYAT) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
                HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                if (shownTxs.isEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Belum ada mutasi tercatat",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.onSurfaceVariant
                        )
                        PrimaryActionButton(
                            text = if (state.accounts.isEmpty()) "+ Rekening" else "+ Catat",
                            onClick = if (state.accounts.isEmpty()) onAddAccount else onAddExpense
                        )
                    }
                } else {
                    shownTxs.take(6).forEachIndexed { idx, tx ->
                        if (idx > 0) HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                        val accLabel = if (tx.toAccountId != null) {
                            val fromName = state.accountsById[tx.accountId]?.shortName ?: "?"
                            val toName = state.accountsById[tx.toAccountId]?.shortName ?: "?"
                            "$fromName ke $toName"
                        } else {
                            state.accountsById[tx.accountId]?.shortName ?: "Rekening"
                        }
                        TransactionRow(
                            tx = tx,
                            accountLabel = accLabel,
                            currencySymbol = sym,
                            masked = state.hideAmounts,
                            onClick = { onOpenTransaction(tx) },
                            compact = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderMetricCol(
    title: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = c.headerMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
