package com.servvo.moneytracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.servvo.moneytracker.domain.Account
import com.servvo.moneytracker.domain.BudgetEnvelope
import com.servvo.moneytracker.domain.MainTab
import com.servvo.moneytracker.domain.MoneyCalculator
import com.servvo.moneytracker.domain.QuickActionId
import com.servvo.moneytracker.domain.TransactionRecord
import com.servvo.moneytracker.domain.TxType
import com.servvo.moneytracker.ui.MoneyTrackerUiState
import com.servvo.moneytracker.ui.components.BellVector
import com.servvo.moneytracker.ui.components.BrandLogoMark
import com.servvo.moneytracker.ui.components.CategoryVector
import com.servvo.moneytracker.ui.components.EyeVector
import com.servvo.moneytracker.ui.components.FlatProgressTrack
import com.servvo.moneytracker.ui.components.HeaderWatermark
import com.servvo.moneytracker.ui.components.PocketTabStrip
import com.servvo.moneytracker.ui.components.PrimaryActionButton
import com.servvo.moneytracker.ui.components.QuickActionVector
import com.servvo.moneytracker.ui.components.SecondaryActionButton
import com.servvo.moneytracker.ui.components.SectionHeader
import com.servvo.moneytracker.ui.components.SurfaceCard
import com.servvo.moneytracker.ui.components.TransactionRow
import com.servvo.moneytracker.ui.theme.MoneyTheme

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
    onAddTransaction: () -> Unit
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
            add("semua" to "Semua")
            state.accounts.forEach { add(it.id to it.shortName) }
            add("__add__" to "+ Rekening")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surface),
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        item(key = "header_shelf") {
            Column(modifier = Modifier.fillMaxWidth()) {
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
                            .padding(top = 10.dp, bottom = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                BrandLogoMark(modifier = Modifier.size(32.dp))
                                Column {
                                    Text(
                                        text = state.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = c.headerFg,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = state.ledgerSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = c.headerMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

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
                                if (state.unpaidBillsCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(7.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(c.headerArc)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.headerChip)
                                .border(1.dp, c.headerBorder, RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val label = when {
                                        state.accounts.isEmpty() -> "SALDO KAS KOSONG"
                                        selectedAccount == null -> "TOTAL SALDO · ${state.accounts.size} REKENING"
                                        else -> {
                                            val suffix = if (selectedAccount.hint.isNotBlank()) " · ${selectedAccount.hint}" else ""
                                            "${selectedAccount.kind.label.uppercase()} · ${selectedAccount.name.uppercase()}$suffix"
                                        }
                                    }
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = c.headerMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (selectedAccount != null) {
                                    Text(
                                        text = "Ubah",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = c.headerArc,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { onEditAccount(selectedAccount) }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(c.headerBg)
                                        .clickable(onClick = onTogglePrivacy),
                                    contentAlignment = Alignment.Center
                                ) {
                                    EyeVector(
                                        hidden = state.hideAmounts,
                                        color = c.headerFg,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(4.dp))
                            val shownBalance = selectedAccount?.balance ?: state.totalCashBalance
                            Text(
                                text = MoneyCalculator.formatMoney(shownBalance, sym, masked = state.hideAmounts),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold
                                ),
                                color = c.headerFg
                            )

                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = c.headerBorder, thickness = 1.dp)
                            Spacer(Modifier.height(10.dp))

                            if (state.accounts.isEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Belum ada rekening atau dompet terdaftar",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.headerMuted,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(c.headerArc)
                                            .clickable(onClick = onAddAccount)
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "+ Tambah Rekening",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = c.headerBg
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "MASUK SIKLUS INI",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = c.headerMuted
                                        )
                                        Text(
                                            text = MoneyCalculator.formatMoney(inflow, sym, masked = state.hideAmounts),
                                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                            color = c.headerFg
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "KELUAR SIKLUS INI",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = c.headerMuted
                                        )
                                        Text(
                                            text = MoneyCalculator.formatMoney(outflow, sym, masked = state.hideAmounts),
                                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                            color = c.headerArc
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                PocketTabStrip(
                    tabs = pocketTabs,
                    selectedId = state.selectedPocketId,
                    onSelect = { id ->
                        if (id == "__add__") onAddAccount() else onSelectPocket(id)
                    }
                )
                HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
            }
        }

        if (state.showQuickActionsOnHome) {
            item(key = "quick_actions") {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    SurfaceCard {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val rows = QuickActionId.entries.chunked(4)
                            rows.forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    row.forEach { action ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onQuickAction(action) }
                                                .padding(vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(c.icoBg)
                                                    .border(1.dp, c.outlineVariant, RoundedCornerShape(11.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                QuickActionVector(action = action, modifier = Modifier.size(20.dp))
                                            }
                                            Text(
                                                text = action.label,
                                                style = MaterialTheme.typography.labelSmall,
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
                    }
                }
            }
        }

        if (state.showBudgetOnHome) {
            item(key = "home_budget") {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = if (state.showQuickActionsOnHome) 0.dp else 12.dp, bottom = 12.dp)
                ) {
                    SectionHeader(
                        title = "Pagu Anggaran",
                        actionLabel = "Kelola",
                        onAction = onOpenCategories
                    )
                    Spacer(Modifier.height(6.dp))
                    SurfaceCard {
                        val budgetEnvelopes = state.currentCycleStats.envelopes
                        if (budgetEnvelopes.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Belum ada kategori pengeluaran",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = c.onSurface
                                )
                                Text(
                                    text = "Tambahkan kategori kustom dan tentukan batas pagu bulanan sesuai kebutuhan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.onSurfaceVariant
                                )
                                SecondaryActionButton(
                                    text = "+ Atur Kategori",
                                    onClick = onOpenCategories
                                )
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                if (state.currentCycleStats.totalBudgetCap > 0L) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(c.surfaceLow)
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Batas aman harian (${state.currentCycleStats.daysRemaining} hari tersisa)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = c.onSurfaceVariant
                                        )
                                        Text(
                                            text = MoneyCalculator.formatMoney(
                                                state.currentCycleStats.dailySafeAllowance,
                                                sym,
                                                masked = state.hideAmounts
                                            ),
                                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            color = c.onSurface
                                        )
                                    }
                                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                                }

                                val topEnvelopes = budgetEnvelopes
                                    .sortedWith(compareByDescending<BudgetEnvelope> { it.capAmount > 0L }.thenByDescending { it.spentAmount })
                                    .take(4)

                                topEnvelopes.forEachIndexed { idx, env ->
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
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CategoryVector(iconKey = env.category.iconKey, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = env.category.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = c.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = if (env.capAmount > 0L) {
                                                    "${MoneyCalculator.formatMoney(env.spentAmount, sym, masked = state.hideAmounts)} / ${MoneyCalculator.formatMoney(env.capAmount, sym, masked = state.hideAmounts)}"
                                                } else {
                                                    "${MoneyCalculator.formatMoney(env.spentAmount, sym, masked = state.hideAmounts)} · Tanpa batas"
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                                color = if (env.isOver) c.error else c.onSurfaceVariant
                                            )
                                        }
                                        if (env.capAmount > 0L) {
                                            FlatProgressTrack(progress = env.progressRatio, fillColor = barColor)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "recent_transactions") {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = if (!state.showQuickActionsOnHome && !state.showBudgetOnHome) 12.dp else 0.dp)
            ) {
                SectionHeader(
                    title = if (selectedAccount == null) "Mutasi Terbaru" else "Mutasi ${selectedAccount.shortName}",
                    actionLabel = "Semua",
                    onAction = { onNavigateTab(MainTab.RIWAYAT) }
                )
                Spacer(Modifier.height(6.dp))
                SurfaceCard {
                    if (shownTxs.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Belum ada mutasi tercatat",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.onSurface
                            )
                            Text(
                                text = if (state.accounts.isEmpty()) {
                                    "Buat rekening atau dompet pertama Anda agar dapat mulai mencatat pemasukan dan pengeluaran."
                                } else {
                                    "Tekan tombol Catat di kanan bawah atau tombol di bawah ini untuk mencatat transaksi pertama."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            PrimaryActionButton(
                                text = if (state.accounts.isEmpty()) "+ Tambah Rekening" else "+ Catat Transaksi",
                                onClick = if (state.accounts.isEmpty()) onAddAccount else onAddTransaction
                            )
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            shownTxs.take(5).forEachIndexed { idx, tx ->
                                if (idx > 0) HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                                val accLabel = if (tx.toAccountId != null) {
                                    val fromName = state.accountsById[tx.accountId]?.shortName ?: "?"
                                    val toName = state.accountsById[tx.toAccountId]?.shortName ?: "?"
                                    "$fromName -> $toName"
                                } else {
                                    state.accountsById[tx.accountId]?.shortName ?: "Rekening"
                                }
                                TransactionRow(
                                    tx = tx,
                                    accountLabel = accLabel,
                                    currencySymbol = sym,
                                    masked = state.hideAmounts,
                                    onClick = { onOpenTransaction(tx) },
                                    compact = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
