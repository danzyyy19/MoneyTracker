package com.danzyyy.moneytracker.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.danzyyy.moneytracker.domain.DueUrgency
import com.danzyyy.moneytracker.domain.FacilityStatement
import com.danzyyy.moneytracker.domain.MainTab
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.QuickActionId
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType
import com.danzyyy.moneytracker.domain.UpcomingBillSummary
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.components.AppIcon
import com.danzyyy.moneytracker.ui.components.AppIcons
import com.danzyyy.moneytracker.ui.components.BankCardDeck
import com.danzyyy.moneytracker.ui.components.BellVector
import com.danzyyy.moneytracker.ui.components.BrandLogoMark
import com.danzyyy.moneytracker.ui.components.CategoryVector
import com.danzyyy.moneytracker.ui.components.DarkHeaderDropdownPill
import com.danzyyy.moneytracker.ui.components.DropdownOption
import com.danzyyy.moneytracker.ui.components.EyeVector
import com.danzyyy.moneytracker.ui.components.FlatProgressTrack
import com.danzyyy.moneytracker.ui.components.GuidedEmptyState
import com.danzyyy.moneytracker.ui.components.HeaderIconButton
import com.danzyyy.moneytracker.ui.components.HeaderWatermark
import com.danzyyy.moneytracker.ui.components.PlusVector
import com.danzyyy.moneytracker.ui.components.PrimaryActionButton
import com.danzyyy.moneytracker.ui.components.QuickActionVector
import com.danzyyy.moneytracker.ui.components.SecondaryActionButton
import com.danzyyy.moneytracker.ui.components.SectionBand
import com.danzyyy.moneytracker.ui.components.SectionHeader
import com.danzyyy.moneytracker.ui.components.StatusPill
import com.danzyyy.moneytracker.ui.components.TransactionRow
import com.danzyyy.moneytracker.ui.theme.AnimatedCurrencyText
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.tabular
import com.danzyyy.moneytracker.ui.theme.tactileClickable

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
    onAddFacility: () -> Unit,
    onCustomizeQuickActions: () -> Unit = {},
    onCustomizeHomeCards: () -> Unit = {},
    onCustomizeHomeBudgets: () -> Unit = {}
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    var expandedHomeFacilityId by remember { mutableStateOf<String?>(null) }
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

    val (inflow, dailyOutflow, creditOutflow) = remember(cycleTxs, selectedAccount, state.currentCycleStats) {
        if (selectedAccount == null) {
            Triple(
                state.currentCycleStats.totalIncome,
                state.currentCycleStats.dailyExpense,
                state.currentCycleStats.installmentExpense
            )
        } else {
            var inc = 0L
            var dailyExp = 0L
            var creditExp = 0L
            for (tx in cycleTxs) {
                when (tx.type) {
                    TxType.INCOME -> if (tx.accountId == selectedAccount.id) inc += tx.amount
                    TxType.EXPENSE -> if (tx.accountId == selectedAccount.id) {
                        if (MoneyCalculator.isCreditOrInstallmentExpense(tx)) creditExp += tx.amount
                        else dailyExp += tx.amount
                    }
                    TxType.TRANSFER -> {
                        if (tx.toAccountId == selectedAccount.id) inc += tx.amount
                        if (tx.accountId == selectedAccount.id) dailyExp += tx.amount
                    }
                }
            }
            Triple(inc, dailyExp, creditExp)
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
        contentPadding = PaddingValues(bottom = 104.dp)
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
                                    text = "${state.ledgerSubtitle} · ${state.currentCycle.rangeLabel}",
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
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onEditAccount(selectedAccount) }
                                        .padding(horizontal = 10.dp, vertical = 12.dp)
                                )
                            } else if (state.currentCycleStats.totalBudgetCap > 0L) {
                                val safeDaily = state.currentCycleStats.dailySafeAllowance
                                val isTight = state.currentCycleStats.remainingBudget <= 0L
                                StatusPill(
                                    text = if (isTight) "Anggaran habis" else "Aman ${MoneyCalculator.formatMoney(safeDaily, sym, masked = state.hideAmounts)}/hr",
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

                        // 3-Column Metrics: Pemasukan | Pengeluaran harian | Cicilan & kartu (tanpa hitung dobel)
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
                                title = "Harian",
                                value = MoneyCalculator.formatMoney(dailyOutflow, sym, masked = state.hideAmounts),
                                valueColor = c.headerFg,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                            )
                            VerticalDivider(modifier = Modifier.fillMaxHeight(), color = c.headerBorder, thickness = 1.dp)
                            HeaderMetricCol(
                                title = "Cicilan & kartu",
                                value = MoneyCalculator.formatMoney(creditOutflow, sym, masked = state.hideAmounts),
                                valueColor = c.headerArc,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onNavigateTab(MainTab.CICILAN) }
                                    .padding(start = 8.dp)
                            )
                        }

                        // Primary Tactile Action Pair (compact)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(c.headerArc)
                                    .tactileClickable(
                                        haptic = true,
                                        onClick = if (state.accounts.isEmpty()) onAddAccount else onAddExpense
                                    )
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                PlusVector(color = c.onAccent, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (state.accounts.isEmpty()) "Rekening Baru" else "Catat Keluar",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = c.onAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(c.headerSecondaryBg)
                                    .border(1.dp, c.headerSecondaryBorder, RoundedCornerShape(10.dp))
                                    .tactileClickable(
                                        haptic = true,
                                        onClick = if (state.accounts.isEmpty()) onAddAccount else onAddIncome
                                    )
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                PlusVector(color = c.headerSecondaryFg, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Catat Masuk",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.headerSecondaryFg,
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

        // 1c. Kartu Tagihan Terdekat dengan Hitung Mundur & Warna Bertahap (Fase 3.1)
        state.nearestUpcomingBill?.let { upcoming ->
            item(key = "nearest_upcoming_bill") {
                val matchingStatement = state.currentFacilityStatements.firstOrNull { it.facility.id == upcoming.facilityId }
                NearestBillCardBand(
                    bill = upcoming,
                    currencySymbol = sym,
                    masked = state.hideAmounts,
                    onClick = {
                        if (matchingStatement != null) onPayFacility(matchingStatement)
                        else onOpenFacilityDetail(upcoming.facilityId)
                    }
                )
                SectionBand()
            }
        }

        // 2. Menu Cepat yang Dapat Dikustomisasi (Default: Catat, Transfer, Bayar Tagihan, Anggaran — Fase 3.1)
        if (state.showQuickActionsOnHome) {
            item(key = "quick_actions") {
                val actions = state.homeQuickActions.ifEmpty { QuickActionId.DEFAULT_HOME }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(horizontal = MoneySpacing.screenHorizontal, vertical = MoneySpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(MoneySpacing.rowGap)
                ) {
                    SectionHeader(
                        title = "Menu Cepat",
                        actionLabel = "Atur",
                        onAction = onCustomizeQuickActions
                    )
                    actions.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.rowGap)
                        ) {
                            row.forEach { action ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .clip(MoneyRadius.mdShape)
                                        .background(c.surfaceLow)
                                        .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.mdShape)
                                        .tactileClickable(onClick = { onQuickAction(action) })
                                        .padding(horizontal = MoneySpacing.sm, vertical = MoneySpacing.sm),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(MoneyRadius.smShape)
                                            .background(c.surfaceLowest),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        QuickActionVector(action = action, modifier = Modifier.size(18.dp))
                                    }
                                    Text(
                                        text = action.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = c.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            if (row.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
                SectionBand()
            }
        }

        // 3. Kartu Kredit & PayLater — Maksimal 2 Kartu Pilihan Compact di Beranda (Bisa Dikustom)
        item(key = "credit_band") {
            val homeCards = remember(state.currentFacilityStatements, state.homePinnedFacilityIds) {
                val all = state.currentFacilityStatements
                if (all.isEmpty()) emptyList()
                else {
                    val pinned = state.homePinnedFacilityIds.mapNotNull { id ->
                        all.firstOrNull { it.facility.id == id }
                    }
                    pinned.ifEmpty { all.take(2) }.take(2)
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.surfaceLowest)
                    .padding(bottom = MoneySpacing.md)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = MoneySpacing.screenHorizontal,
                            vertical = MoneySpacing.sm
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Kartu & PayLater",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (state.facilities.size > 1) {
                            SecondaryActionButton(
                                text = "Atur Kartu",
                                onClick = onCustomizeHomeCards
                            )
                        }
                        SecondaryActionButton(
                            text = if (state.facilities.isEmpty()) "+ Kartu" else "Semua",
                            onClick = {
                                if (state.facilities.isEmpty()) onAddFacility() else onNavigateTab(MainTab.CICILAN)
                            }
                        )
                    }
                }

                if (homeCards.isEmpty()) {
                    Box(modifier = Modifier.padding(horizontal = MoneySpacing.screenHorizontal)) {
                        GuidedEmptyState(
                            title = "Belum ada Kartu Kredit atau PayLater",
                            subtitle = "Tambahkan kartu untuk memantau sisa limit, jatuh tempo, dan cicilan bulanan",
                            actionLabel = "Tambah Kartu",
                            onAction = onAddFacility
                        )
                    }
                } else {
                    BankCardDeck(
                        statements = homeCards,
                        currencySymbol = sym,
                        masked = state.hideAmounts,
                        selectedFacilityId = expandedHomeFacilityId,
                        compact = true,
                        onCardClick = { tapped ->
                            expandedHomeFacilityId = if (expandedHomeFacilityId == tapped.facility.id) {
                                null
                            } else {
                                tapped.facility.id
                            }
                        }
                    )

                    val expandedStmt = homeCards.firstOrNull { it.facility.id == expandedHomeFacilityId }
                    AnimatedVisibility(visible = expandedStmt != null) {
                        expandedStmt?.let { stmt ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = MoneySpacing.screenHorizontal)
                                    .padding(top = MoneySpacing.md)
                                    .clip(MoneyRadius.lgShape)
                                    .background(c.surfaceLow)
                                    .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
                                    .padding(MoneySpacing.cardPadding),
                                verticalArrangement = Arrangement.spacedBy(MoneySpacing.rowGap)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Cicilan ${stmt.facility.name}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = c.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${stmt.activeDues.size} aktif",
                                        style = MaterialTheme.typography.labelMedium.tabular(),
                                        color = c.onSurfaceVariant
                                    )
                                }

                                if (stmt.activeDues.isEmpty()) {
                                    Text(
                                        text = "Tidak ada cicilan berjalan di siklus ini.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.onSurfaceVariant
                                    )
                                } else {
                                    stmt.activeDues.take(4).forEachIndexed { idx, due ->
                                        if (idx > 0) HorizontalDivider(color = c.outlineVariant)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = MoneySpacing.sm)) {
                                                Text(
                                                    text = due.plan.title,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = c.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${due.installmentNumber}/${due.tenorMonths}",
                                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                                    color = c.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = MoneyCalculator.formatMoney(due.totalDue, sym, masked = state.hideAmounts),
                                                style = MaterialTheme.typography.titleSmall.tabular(),
                                                fontWeight = FontWeight.Bold,
                                                color = c.onSurface
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
                                ) {
                                    SecondaryActionButton(
                                        text = "Detail Kartu",
                                        onClick = { onOpenFacilityDetail(stmt.facility.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (stmt.remainingToPay > 0L) {
                                        PrimaryActionButton(
                                            text = "Bayar",
                                            onClick = { onPayFacility(stmt) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            SectionBand()
        }

        // 4. Pagu Anggaran Band (Compact + bisa atur urutan prioritas)
        if (state.showBudgetOnHome) {
            item(key = "budget_band") {
                val envelopes = state.currentCycleStats.envelopes
                val hasConfiguredBudget = envelopes.any { it.capAmount > 0L }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MoneySpacing.screenHorizontal, vertical = MoneySpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Anggaran Bulanan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = c.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasConfiguredBudget) {
                                Box(
                                    modifier = Modifier
                                        .clip(MoneyRadius.smShape)
                                        .background(c.primaryContainer)
                                        .clickable(onClick = onCustomizeHomeBudgets)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Prioritas",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = c.onPrimaryContainer
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(MoneyRadius.smShape)
                                    .background(c.surfaceLow)
                                    .border(1.dp, c.outlineVariant, MoneyRadius.smShape)
                                    .clickable(onClick = onOpenCategories)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Kelola",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.onSurfaceVariant
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                    if (envelopes.isEmpty() || !hasConfiguredBudget) {
                        Box(modifier = Modifier.padding(MoneySpacing.screenHorizontal)) {
                            GuidedEmptyState(
                                title = "Anggaran bulanan belum diatur",
                                subtitle = "Tetapkan batas belanja per kategori agar pengeluaran harian tetap aman",
                                actionLabel = "Atur Anggaran",
                                onAction = onOpenCategories
                            )
                        }
                    } else {
                        val visibleBudgets = remember(envelopes, state.homeBudgetCategoryIds) {
                            val byId = envelopes.associateBy { it.category.id }
                            val custom = state.homeBudgetCategoryIds.mapNotNull { byId[it] }
                            if (custom.isNotEmpty()) {
                                custom
                            } else {
                                envelopes
                                    .filter { it.capAmount > 0L }
                                    .sortedWith(
                                        compareByDescending<BudgetEnvelope> { it.progressRatio }
                                            .thenByDescending { it.spentAmount }
                                    )
                                    .take(4)
                            }
                        }
                        visibleBudgets.forEachIndexed { idx, env ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = c.outlineVariant.copy(alpha = 0.75f),
                                    thickness = 0.75.dp
                                )
                            }
                            val barColor = when {
                                env.isOver -> c.error
                                env.isWarning -> c.warning
                                else -> c.primary
                            }
                            val pctLabel = if (env.capAmount > 0L) "${(env.progressRatio * 100f).toInt()}%" else null
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onEditBudget(env) }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(c.icoBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CategoryVector(iconKey = env.category.iconKey, modifier = Modifier.size(13.dp))
                                    }
                                    Text(
                                        text = env.category.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = c.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (state.hideAmounts) {
                                            "$sym •••"
                                        } else if (env.capAmount > 0L) {
                                            "${MoneyCalculator.formatCompact(env.spentAmount)} / ${MoneyCalculator.formatCompact(env.capAmount)}"
                                        } else {
                                            "$sym ${MoneyCalculator.formatCompact(env.spentAmount)}"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = if (env.isOver) c.error else c.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    if (pctLabel != null) {
                                        Text(
                                            text = pctLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFeatureSettings = "tnum",
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = barColor,
                                            maxLines = 1
                                        )
                                    }
                                }
                                if (env.capAmount > 0L) {
                                    FlatProgressTrack(
                                        progress = env.progressRatio,
                                        fillColor = barColor
                                    )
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

@Composable
private fun NearestBillCardBand(
    bill: UpcomingBillSummary,
    currencySymbol: String,
    masked: Boolean,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    val (cardBg, cardBorder, accentFg, iconBg) = when (bill.urgency) {
        DueUrgency.CRITICAL -> listOf(c.errorContainer, c.error.copy(alpha = 0.45f), c.onErrorContainer, c.error.copy(alpha = 0.16f))
        DueUrgency.WARNING -> listOf(c.warningContainer, c.warning.copy(alpha = 0.45f), c.onWarningContainer, c.warning.copy(alpha = 0.16f))
        DueUrgency.NORMAL -> listOf(c.surfaceLow, c.outlineVariant, c.onSurfaceVariant, c.icoBg)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.surfaceLowest)
            .padding(horizontal = MoneySpacing.screenHorizontal, vertical = MoneySpacing.md)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MoneyRadius.lgShape)
                .background(cardBg)
                .border(MoneySpacing.borderWidth, cardBorder, MoneyRadius.lgShape)
                .tactileClickable(onClick = onClick)
                .padding(MoneySpacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(MoneyRadius.mdShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                AppIcon(
                    resId = AppIcons.DueDate,
                    tint = accentFg,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Tagihan terdekat · ${bill.facilityName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (bill.urgency == DueUrgency.NORMAL) c.onSurface else accentFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = bill.countdownLabel,
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = accentFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = MoneyCalculator.formatMoney(bill.amountDue, currencySymbol, masked = masked),
                style = MaterialTheme.typography.titleSmall.tabular(),
                fontWeight = FontWeight.Bold,
                color = if (bill.urgency == DueUrgency.NORMAL) c.onSurface else accentFg,
                maxLines = 1
            )
        }
    }
}
