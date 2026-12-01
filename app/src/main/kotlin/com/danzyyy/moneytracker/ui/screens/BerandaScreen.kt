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
import com.danzyyy.moneytracker.ui.components.DarkHeaderDropdownPill
import com.danzyyy.moneytracker.ui.components.DropdownOption
import com.danzyyy.moneytracker.ui.components.EyeVector
import com.danzyyy.moneytracker.ui.components.FlatProgressTrack
import com.danzyyy.moneytracker.ui.components.GuidedEmptyState
import com.danzyyy.moneytracker.ui.components.HeaderIconButton
import com.danzyyy.moneytracker.ui.components.HeaderWatermark
import com.danzyyy.moneytracker.ui.components.PlusVector
import com.danzyyy.moneytracker.ui.components.QuickActionVector
import com.danzyyy.moneytracker.ui.components.SectionBand
import com.danzyyy.moneytracker.ui.components.SectionHeader
import com.danzyyy.moneytracker.ui.components.StatusPill
import com.danzyyy.moneytracker.ui.components.TransactionRow
import com.danzyyy.moneytracker.ui.theme.AnimatedCurrencyText
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.tactileClickable
import java.time.LocalDate

// Non-redundant shortcuts: Keluar & Masuk are already primary CTAs in the hero balance card.
private val HOME_QUICK_ACTIONS = listOf(
    QuickActionId.TRANSFER,
    QuickActionId.CICILAN,
    QuickActionId.TAGIHAN,
    QuickActionId.TARGET,
    QuickActionId.HUTANG,
    QuickActionId.BACKUP
)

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
    onOpenFacilityDetail: (String) -> Unit = {},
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

    val pocketOptions = remember(state.accounts, sym, state.hideAmounts) {
        buildList {
            add(
                DropdownOption(
                    value = "semua",
                    label = "Semua Rekening",
                    subtitle = MoneyCalculator.formatMoney(state.totalCashBalance, sym, masked = state.hideAmounts)
                )
            )
            state.accounts.forEach { acc ->
                add(
                    DropdownOption(
                        value = acc.id,
                        label = acc.shortName,
                        subtitle = "${acc.kind.label} · ${MoneyCalculator.formatMoney(acc.balance, sym, masked = state.hideAmounts)}"
                    )
                )
            }
            add(
                DropdownOption(
                    value = "__add__",
                    label = "+ Tambah Rekening",
                    isAccentAction = true
                )
            )
        }
    }

    val showOnboardingGuide = state.accounts.isEmpty() || (state.categories.isEmpty() && state.allTransactions.isEmpty())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surfaceLowest),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Authoritative Private-Banking Command Header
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
                        .padding(top = 12.dp, bottom = 16.dp)
                ) {
                    // Identity & Utility Icons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenProfile)
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BrandLogoMark(modifier = Modifier.size(40.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.headerFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${state.ledgerSubtitle} · ${state.activeCycle.rangeLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.headerMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HeaderIconButton(
                                onClick = onOpenBills,
                                contentDescriptionText = "Pengingat tagihan jatuh tempo",
                                showBadgeDot = state.totalAlertCount > 0
                            ) {
                                BellVector(color = c.headerFg, modifier = Modifier.size(18.dp))
                            }
                            HeaderIconButton(
                                onClick = onTogglePrivacy,
                                contentDescriptionText = if (state.hideAmounts) "Tampilkan nominal" else "Sembunyikan nominal"
                            ) {
                                EyeVector(
                                    hidden = state.hideAmounts,
                                    color = c.headerFg,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Focal Moment: Master Balance & 3-Metric Ledger Block with Account Dropdown
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.headerChip)
                            .border(1.dp, c.headerBorder, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DarkHeaderDropdownPill(
                                selectedValue = state.selectedPocketId,
                                options = pocketOptions,
                                onSelect = { id ->
                                    if (id == "__add__") onAddAccount() else onSelectPocket(id)
                                },
                                fallbackLabel = "Semua Rekening"
                            )
                            if (selectedAccount != null) {
                                Text(
                                    text = "Ubah",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.headerArc,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onEditAccount(selectedAccount) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            } else if (state.currentCycleStats.totalBudgetCap > 0L) {
                                val safeDaily = state.currentCycleStats.dailySafeAllowance
                                val isTight = state.currentCycleStats.remainingBudget <= 0L
                                StatusPill(
                                    text = if (isTight) "Anggaran habis" else "Aman ${MoneyCalculator.formatCompact(safeDaily)}/hr",
                                    containerColor = if (isTight) c.error.copy(alpha = 0.22f) else c.headerArc.copy(alpha = 0.16f),
                                    contentColor = if (isTight) c.error else c.headerArc
                                )
                            }
                        }

                        val shownBalance = selectedAccount?.balance ?: state.totalCashBalance
                        AnimatedCurrencyText(
                            text = MoneyCalculator.formatMoney(shownBalance, sym, masked = state.hideAmounts),
                            style = MaterialTheme.typography.displaySmall,
                            color = c.headerFg
                        )

                        HorizontalDivider(color = c.headerBorder, thickness = 1.dp)

                        // 3-Column Metrics: Pemasukan | Pengeluaran | Tagihan Cicilan
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeaderMetricCol(
                                title = "Pemasukan",
                                value = MoneyCalculator.formatMoney(inflow, sym, masked = state.hideAmounts),
                                valueColor = c.headerIncome,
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

                        // Primary Tactile Action Pair
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(c.headerArc)
                                    .tactileClickable(
                                        haptic = true,
                                        onClick = if (state.accounts.isEmpty()) onAddAccount else onAddExpense
                                    )
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                PlusVector(color = Color(0xFF171307), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (state.accounts.isEmpty()) "Rekening Baru" else "Catat Keluar",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF171307),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(c.headerBg)
                                    .border(1.dp, c.headerBorder, RoundedCornerShape(12.dp))
                                    .tactileClickable(
                                        haptic = true,
                                        onClick = if (state.accounts.isEmpty()) onAddAccount else onAddIncome
                                    )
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
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1b. Guided First-Run Setup Checklist (Only while fresh/empty; disappears automatically once set up)
        if (showOnboardingGuide) {
            item(key = "onboarding_checklist") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Siapkan Buku Kas Anda",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.onSurface
                        )
                        Text(
                            text = "Aplikasi dimulai bersih tanpa data contoh",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceVariant
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.surfaceLow)
                            .border(1.dp, c.outlineVariant, RoundedCornerShape(16.dp))
                    ) {
                        OnboardingStepRow(
                            stepNumber = 1,
                            title = "Tambah rekening kas",
                            subtitle = "Bank, E-Wallet, atau tunai",
                            done = state.accounts.isNotEmpty(),
                            onClick = onAddAccount
                        )
                        HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                        OnboardingStepRow(
                            stepNumber = 2,
                            title = "Buat kategori & batas belanja",
                            subtitle = "Pantau batas aman belanja harian Anda",
                            done = state.categories.isNotEmpty(),
                            onClick = onOpenCategories
                        )
                        HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                        OnboardingStepRow(
                            stepNumber = 3,
                            title = "Catat transaksi pertama",
                            subtitle = "Keluar, masuk, atau cicilan",
                            done = state.allTransactions.isNotEmpty(),
                            onClick = if (state.accounts.isEmpty()) onAddAccount else onAddExpense
                        )
                    }
                }
                SectionBand()
            }
        }

        // 2. Non-Redundant Quick Actions Grid (3x2)
        if (state.showQuickActionsOnHome) {
            item(key = "quick_actions") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HOME_QUICK_ACTIONS.chunked(3).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { action ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(c.surfaceLow)
                                        .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                                        .tactileClickable(onClick = { onQuickAction(action) })
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(c.surfaceLowest),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        QuickActionVector(action = action, modifier = Modifier.size(18.dp))
                                    }
                                    Text(
                                        text = action.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
                SectionBand()
            }
        }

        // 3. Credit Card & PayLater Active Billing Band
        item(key = "credit_band") {
            val today = remember { LocalDate.now() }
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
                    Box(modifier = Modifier.padding(16.dp)) {
                        GuidedEmptyState(
                            title = "Belum ada Kartu Kredit atau PayLater",
                            subtitle = "Gabungkan semua cicilan barang dan pinjaman tunai dalam satu tagihan bulanan per kartu",
                            actionLabel = "Tambah Kartu",
                            onAction = onAddFacility
                        )
                    }
                } else {
                    state.currentFacilityStatements.forEachIndexed { idx, stmt ->
                        if (idx > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = c.outlineVariant,
                                thickness = 1.dp
                            )
                        }
                        val dueBadge = CreditCalculator.formatDueUrgencyBadge(
                            dueDate = stmt.dueDate,
                            today = today,
                            isSettled = stmt.isSettledThisCycle
                        )
                        val isUrgent = !stmt.isSettledThisCycle && (
                            dueBadge.startsWith("Lewat") || dueBadge == "Tempo hari ini" ||
                                dueBadge == "H-1" || dueBadge == "H-2" || dueBadge == "H-3"
                            )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenFacilityDetail(stmt.facility.id) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(c.icoBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CreditFacilityVector(kind = stmt.facility.kind, modifier = Modifier.size(22.dp))
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = stmt.facility.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = c.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val metaSuffix = when {
                                        stmt.overpaymentCredit > 0L -> " · Lebih bayar"
                                        stmt.activeDues.isNotEmpty() -> " · ${stmt.activeDues.size} item"
                                        else -> ""
                                    }
                                    StatusPill(
                                        text = "$dueBadge$metaSuffix",
                                        containerColor = when {
                                            stmt.isSettledThisCycle -> c.incomeContainer
                                            isUrgent -> c.errorContainer
                                            else -> c.surfaceLow
                                        },
                                        contentColor = when {
                                            stmt.isSettledThisCycle -> c.onIncomeContainer
                                            isUrgent -> c.onErrorContainer
                                            else -> c.onSurfaceVariant
                                        }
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
                                            color = if (isUrgent) c.error else c.onSurface
                                        )
                                        Box(
                                            modifier = Modifier
                                                .heightIn(min = 40.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(c.primary)
                                                .tactileClickable(haptic = true, onClick = { onPayFacility(stmt) })
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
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
                                    StatusPill(
                                        text = if (stmt.overpaymentCredit > 0L) {
                                            "+${MoneyCalculator.formatCompact(stmt.overpaymentCredit)}"
                                        } else {
                                            "Lunas"
                                        },
                                        containerColor = c.incomeContainer,
                                        contentColor = c.onIncomeContainer
                                    )
                                }
                            }

                            if (stmt.facility.creditLimit > 0L) {
                                FlatProgressTrack(
                                    progress = stmt.limitUsageRatio,
                                    fillColor = when {
                                        stmt.limitUsageRatio >= 0.85f -> c.error
                                        stmt.limitUsageRatio >= 0.65f -> c.warning
                                        else -> c.primary
                                    },
                                    modifier = Modifier.height(6.dp)
                                )
                            }
                        }
                    }
                }
            }
            SectionBand()
        }

        // 4. Pagu Anggaran Band
        if (state.showBudgetOnHome) {
            item(key = "budget_band") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                ) {
                    SectionHeader(
                        title = "Anggaran Bulanan",
                        actionLabel = "Atur",
                        onAction = onOpenCategories,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                    val envelopes = state.currentCycleStats.envelopes
                    if (envelopes.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            GuidedEmptyState(
                                title = "Batas belanja belum diatur",
                                subtitle = "Atur batas belanja tiap kategori agar pengeluaran bulanan tetap terkendali",
                                actionLabel = "Atur Kategori & Batas",
                                onAction = onOpenCategories
                            )
                        }
                    } else {
                        val topFour = remember(envelopes) {
                            envelopes
                                .sortedWith(compareByDescending<BudgetEnvelope> { it.capAmount > 0L }.thenByDescending { it.spentAmount })
                                .take(4)
                        }
                        topFour.forEachIndexed { idx, env ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = c.outlineVariant,
                                    thickness = 1.dp
                                )
                            }
                            val barColor = when {
                                env.isOver -> c.error
                                env.isWarning -> c.warning
                                else -> c.primary
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onEditBudget(env) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(c.icoBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CategoryVector(iconKey = env.category.iconKey, modifier = Modifier.size(16.dp))
                                    }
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

        // 5. Mutasi Terbaru Ledger
        item(key = "recent_mutations") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.surfaceLowest)
            ) {
                SectionHeader(
                    title = if (selectedAccount == null) "Transaksi Terbaru" else "Transaksi ${selectedAccount.shortName}",
                    actionLabel = "Semua",
                    onAction = { onNavigateTab(MainTab.RIWAYAT) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
                HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                if (shownTxs.isEmpty()) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        GuidedEmptyState(
                            title = "Belum ada transaksi bulan ini",
                            subtitle = "Catat pengeluaran atau pemasukan untuk memantau uang Anda otomatis",
                            actionLabel = if (state.accounts.isEmpty()) "Tambah Rekening" else "Catat Transaksi",
                            onAction = if (state.accounts.isEmpty()) onAddAccount else onAddExpense
                        )
                    }
                } else {
                    shownTxs.take(6).forEachIndexed { idx, tx ->
                        if (idx > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = c.outlineVariant,
                                thickness = 1.dp
                            )
                        }
                        val accLabel = if (tx.toAccountId != null) {
                            val fromName = state.accountsById[tx.accountId]?.shortName ?: "?"
                            val toName = state.accountsById[tx.toAccountId]?.shortName ?: "?"
                            "$fromName → $toName"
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
private fun OnboardingStepRow(
    stepNumber: Int,
    title: String,
    subtitle: String,
    done: Boolean,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (done) c.incomeContainer else c.surfaceContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (done) "✓" else stepNumber.toString(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (done) c.onIncomeContainer else c.onSurface
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (done) c.onSurfaceVariant else c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        StatusPill(
            text = if (done) "Selesai" else "Mulai",
            containerColor = if (done) c.incomeContainer else c.surfaceLowest,
            contentColor = if (done) c.onIncomeContainer else c.primary
        )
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
            style = MaterialTheme.typography.labelMedium.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
