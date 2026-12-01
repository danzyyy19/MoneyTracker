package com.servvo.moneytracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.servvo.moneytracker.domain.MoneyCalculator
import com.servvo.moneytracker.domain.TransactionRecord
import com.servvo.moneytracker.ui.MoneyTrackerUiState
import com.servvo.moneytracker.ui.RiwayatTypeFilter
import com.servvo.moneytracker.ui.components.ChevronVector
import com.servvo.moneytracker.ui.components.CloseVector
import com.servvo.moneytracker.ui.components.HeaderWatermark
import com.servvo.moneytracker.ui.components.PrimaryActionButton
import com.servvo.moneytracker.ui.components.SearchVector
import com.servvo.moneytracker.ui.components.SegmentedToggleRow
import com.servvo.moneytracker.ui.components.SurfaceCard
import com.servvo.moneytracker.ui.components.TransactionRow
import com.servvo.moneytracker.ui.theme.MoneyTheme

@Composable
fun RiwayatScreen(
    state: MoneyTrackerUiState,
    onStepCycle: (Int) -> Unit,
    onUpdateQuery: (String) -> Unit,
    onSelectType: (RiwayatTypeFilter) -> Unit,
    onSelectAccount: (String) -> Unit,
    onOpenTransaction: (TransactionRecord) -> Unit,
    onAddTransaction: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surface),
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        item(key = "riwayat_header") {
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
                        .padding(top = 12.dp, bottom = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Riwayat Mutasi",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.headerFg
                            )
                            Text(
                                text = state.activeCycle.rangeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = c.headerMuted
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.headerChip)
                                    .border(1.dp, c.headerBorder, RoundedCornerShape(8.dp))
                                    .clickable { onStepCycle(-1) },
                                contentAlignment = Alignment.Center
                            ) {
                                ChevronVector(color = c.headerFg, pointingLeft = true, sizeDp = 14.dp)
                            }
                            Text(
                                text = state.activeCycle.titleLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = c.headerFg,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.headerChip)
                                    .border(1.dp, c.headerBorder, RoundedCornerShape(8.dp))
                                    .clickable(enabled = state.cycleOffset < 0) { onStepCycle(1) },
                                contentAlignment = Alignment.Center
                            ) {
                                ChevronVector(
                                    color = if (state.cycleOffset < 0) c.headerFg else c.headerMuted.copy(alpha = 0.35f),
                                    pointingLeft = false,
                                    sizeDp = 14.dp
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CycleKpiCell(
                            label = "MASUK",
                            value = MoneyCalculator.formatMoney(state.viewedCycleStats.totalIncome, sym, masked = state.hideAmounts),
                            color = c.headerFg,
                            modifier = Modifier.weight(1f)
                        )
                        CycleKpiCell(
                            label = "KELUAR",
                            value = MoneyCalculator.formatMoney(state.viewedCycleStats.totalExpense, sym, masked = state.hideAmounts),
                            color = c.headerArc,
                            modifier = Modifier.weight(1f)
                        )
                        CycleKpiCell(
                            label = "SELISIH",
                            value = MoneyCalculator.formatMoney(state.viewedCycleStats.netCashflow, sym, signed = true, masked = state.hideAmounts),
                            color = c.headerFg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item(key = "riwayat_filters") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.surfaceLowest)
                        .border(1.dp, c.outlineVariant, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SearchVector(color = c.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (state.riwayatQuery.isEmpty()) {
                            Text(
                                text = "Cari catatan atau kategori...",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = state.riwayatQuery,
                            onValueChange = onUpdateQuery,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = c.onSurface),
                            cursorBrush = SolidColor(c.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (state.riwayatQuery.isNotEmpty()) {
                        CloseVector(
                            color = c.onSurfaceVariant,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { onUpdateQuery("") }
                        )
                    }
                }

                SegmentedToggleRow(
                    options = RiwayatTypeFilter.entries.map { it.label },
                    selectedIndex = RiwayatTypeFilter.entries.indexOf(state.riwayatTypeFilter),
                    onSelect = { onSelectType(RiwayatTypeFilter.entries[it]) },
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.accounts.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AccountFilterChip(
                            label = "Semua",
                            selected = state.riwayatAccountFilter == "semua",
                            onClick = { onSelectAccount("semua") }
                        )
                        state.accounts.forEach { acc ->
                            AccountFilterChip(
                                label = acc.shortName,
                                selected = state.riwayatAccountFilter == acc.id,
                                onClick = { onSelectAccount(acc.id) }
                            )
                        }
                    }
                }
            }
        }

        if (state.filteredRiwayatGroups.isEmpty()) {
            item(key = "riwayat_empty") {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SurfaceCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Tidak ada transaksi pada periode ini",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.onSurface
                            )
                            Text(
                                text = "Catat pemasukan atau pengeluaran baru, atau ubah kata kunci pencarian.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            PrimaryActionButton(
                                text = "+ Catat Transaksi",
                                onClick = onAddTransaction
                            )
                        }
                    }
                }
            }
        } else {
            state.filteredRiwayatGroups.forEach { (dateLabel, items) ->
                item(key = "grp_$dateLabel") {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 10.dp)
                    ) {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = c.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
                        )
                        SurfaceCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                items.forEachIndexed { idx, tx ->
                                    if (idx > 0) HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                                    val accLabel = if (tx.toAccountId != null) {
                                        val from = state.accountsById[tx.accountId]?.shortName ?: "?"
                                        val to = state.accountsById[tx.toAccountId]?.shortName ?: "?"
                                        "$from -> $to"
                                    } else {
                                        state.accountsById[tx.accountId]?.shortName ?: "Rekening"
                                    }
                                    TransactionRow(
                                        tx = tx,
                                        accountLabel = accLabel,
                                        currencySymbol = sym,
                                        masked = state.hideAmounts,
                                        onClick = { onOpenTransaction(tx) }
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

@Composable
private fun CycleKpiCell(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(c.headerChip)
            .border(1.dp, c.headerBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = c.headerMuted
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold
            ),
            color = color,
            maxLines = 1
        )
    }
}

@Composable
private fun AccountFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    Box(
        modifier = Modifier
            .heightIn(min = 34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) c.primary else c.surfaceLowest)
            .border(1.dp, if (selected) c.primary else c.outlineVariant, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = if (selected) c.onPrimary else c.onSurface
        )
    }
}
