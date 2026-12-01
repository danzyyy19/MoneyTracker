package com.servvo.moneytracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.servvo.moneytracker.ui.components.SurfaceCard
import com.servvo.moneytracker.ui.components.TransactionRow
import com.servvo.moneytracker.ui.theme.MoneyTheme

@OptIn(ExperimentalLayoutApi::class)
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
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // 1. Header + Overlapping myBCA Portfolio Card
        item(key = "header_portfolio") {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.headerBg)
                ) {
                    HeaderWatermark(modifier = Modifier.matchParentSize())

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp)
                            .padding(top = 10.dp, bottom = 14.dp),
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
                            BrandLogoMark(modifier = Modifier.size(34.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = state.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = c.headerFg,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(c.headerChip)
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = state.activeCycle.rangeLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = c.headerMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Text(
                                    text = state.ledgerSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.headerMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(c.headerChip)
                                    .clickable(onClick = onOpenBills),
                                contentAlignment = Alignment.Center
                            ) {
                                BellVector(color = c.headerFg, modifier = Modifier.size(17.dp))
                                if (state.unpaidBillsCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(7.dp)
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(c.headerArc)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(c.headerChip)
                                    .clickable(onClick = onTogglePrivacy),
                                contentAlignment = Alignment.Center
                            ) {
                                EyeVector(
                                    hidden = state.hideAmounts,
                                    color = c.headerFg,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .background(c.headerBg)
                    )

                    SurfaceCard(
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        PocketTabStrip(
                            tabs = pocketTabs,
                            selectedId = state.selectedPocketId,
                            onSelect = { id ->
                                if (id == "__add__") onAddAccount() else onSelectPocket(id)
                            }
                        )
                        HorizontalDivider(
                            color = c.outlineVariant.copy(alpha = if (c.isDark) 1f else 0.7f),
                            thickness = 1.dp
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val caption = when {
                                    state.accounts.isEmpty() -> "Total Saldo"
                                    selectedAccount == null -> "Total Saldo · ${state.accounts.size} Rekening"
                                    else -> {
                                        val suffix = if (selectedAccount.hint.isNotBlank()) " · ${selectedAccount.hint}" else ""
                                        "${selectedAccount.name}$suffix"
                                    }
                                }
                                Text(
                                    text = caption,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (selectedAccount != null) {
                                    SecondaryActionButton(
                                        text = "Ubah",
                                        onClick = { onEditAccount(selectedAccount) }
                                    )
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val shownBalance = selectedAccount?.balance ?: state.totalCashBalance
                                Text(
                                    text = MoneyCalculator.formatMoney(shownBalance, sym, masked = state.hideAmounts),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFeatureSettings = "tnum",
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = c.onSurface
                                )

                                if (state.currentCycleStats.totalBudgetCap > 0L) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterVertically)
                                            .clip(CircleShape)
                                            .background(c.incomeContainer)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Jatah ${MoneyCalculator.formatMoney(state.currentCycleStats.dailySafeAllowance, sym, masked = state.hideAmounts)}/hr",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFeatureSettings = "tnum",
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = c.onIncomeContainer
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(
                                color = c.outlineVariant.copy(alpha = if (c.isDark) 1f else 0.7f),
                                thickness = 1.dp
                            )

                            if (state.accounts.isEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Belum ada rekening",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.onSurfaceVariant
                                    )
                                    PrimaryActionButton(
                                        text = "+ Rekening",
                                        onClick = onAddAccount
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Masuk",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.onSurfaceVariant
                                        )
                                        Text(
                                            text = MoneyCalculator.formatMoney(inflow, sym, masked = state.hideAmounts),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFeatureSettings = "tnum",
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = c.income,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    VerticalDivider(
                                        modifier = Modifier.fillMaxHeight(),
                                        thickness = 1.dp,
                                        color = c.outlineVariant.copy(alpha = if (c.isDark) 1f else 0.7f)
                                    )
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Keluar",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.onSurfaceVariant
                                        )
                                        Text(
                                            text = MoneyCalculator.formatMoney(outflow, sym, masked = state.hideAmounts),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFeatureSettings = "tnum",
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = c.error,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Quick Actions Grid (Circular Tonal myBCA Icons — Zero Box Borders)
        if (state.showQuickActionsOnHome) {
            item(key = "quick_actions") {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    SurfaceCard {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionId.entries.chunked(4).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                                    .size(46.dp)
                                                    .clip(CircleShape)
                                                    .background(c.icoBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                QuickActionVector(action = action, modifier = Modifier.size(21.dp))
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

        // 3. Compact Pagu Anggaran Card
        if (state.showBudgetOnHome) {
            item(key = "home_budget") {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .padding(top = if (state.showQuickActionsOnHome) 0.dp else 10.dp, bottom = 10.dp)
                ) {
                    SurfaceCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Anggaran",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.onSurface
                                )
                                if (state.currentCycleStats.totalBudgetCap > 0L) {
                                    Text(
                                        text = "Sisa ${MoneyCalculator.formatMoney(state.currentCycleStats.remainingBudget, sym, masked = state.hideAmounts)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = if (state.currentCycleStats.remainingBudget < 0L) c.error else c.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            SecondaryActionButton(
                                text = "Kelola",
                                onClick = onOpenCategories,
                                showTrailingChevron = true
                            )
                        }

                        HorizontalDivider(
                            color = c.outlineVariant.copy(alpha = if (c.isDark) 1f else 0.7f),
                            thickness = 1.dp
                        )

                        val envelopes = state.currentCycleStats.envelopes
                        if (envelopes.isEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Belum ada kategori",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.onSurfaceVariant
                                )
                                SecondaryActionButton(
                                    text = "+ Atur",
                                    onClick = onOpenCategories
                                )
                            }
                        } else {
                            val topFour = remember(envelopes) {
                                envelopes
                                    .sortedWith(compareByDescending<BudgetEnvelope> { it.capAmount > 0L }.thenByDescending { it.spentAmount })
                                    .take(4)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                topFour.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        pair.forEach { env ->
                                            val barColor = when {
                                                env.isOver -> c.error
                                                env.isWarning -> c.gold
                                                else -> c.primary
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { onEditBudget(env) }
                                                    .padding(vertical = 2.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    CategoryVector(iconKey = env.category.iconKey, modifier = Modifier.size(14.dp))
                                                    Text(
                                                        text = env.category.name,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Medium,
                                                        color = c.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text(
                                                        text = if (env.capAmount > 0L) "${env.percentInt}%" else MoneyCalculator.formatCompact(env.spentAmount),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                        color = if (env.isOver) c.error else c.onSurfaceVariant,
                                                        maxLines = 1
                                                    )
                                                }
                                                FlatProgressTrack(
                                                    progress = if (env.capAmount > 0L) env.progressRatio else 0f,
                                                    fillColor = if (env.capAmount > 0L) barColor else c.outlineVariant
                                                )
                                            }
                                        }
                                        if (pair.size == 1) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Compact Mutasi Terbaru Card
        item(key = "recent_transactions") {
            Column(
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .padding(top = if (!state.showQuickActionsOnHome && !state.showBudgetOnHome) 10.dp else 0.dp)
            ) {
                SurfaceCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (selectedAccount == null) "Mutasi Terbaru" else "Mutasi ${selectedAccount.shortName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = c.onSurface
                        )
                        SecondaryActionButton(
                            text = "Semua",
                            onClick = { onNavigateTab(MainTab.RIWAYAT) },
                            showTrailingChevron = true
                        )
                    }
                    HorizontalDivider(
                        color = c.outlineVariant.copy(alpha = if (c.isDark) 1f else 0.7f),
                        thickness = 1.dp
                    )

                    if (shownTxs.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Belum ada mutasi",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant
                            )
                            SecondaryActionButton(
                                text = "+ Catat",
                                onClick = onAddTransaction
                            )
                        }
                    } else {
                        shownTxs.take(5).forEachIndexed { idx, tx ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = c.outlineVariant.copy(alpha = if (c.isDark) 1f else 0.7f),
                                    thickness = 1.dp
                                )
                            }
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
