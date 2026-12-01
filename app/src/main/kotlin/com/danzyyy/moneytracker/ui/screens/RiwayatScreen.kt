package com.danzyyy.moneytracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.RiwayatTypeFilter
import com.danzyyy.moneytracker.ui.components.ChevronVector
import com.danzyyy.moneytracker.ui.components.CloseVector
import com.danzyyy.moneytracker.ui.components.HeaderWatermark
import com.danzyyy.moneytracker.ui.components.PrimaryActionButton
import com.danzyyy.moneytracker.ui.components.SearchVector
import com.danzyyy.moneytracker.ui.components.SecondaryActionButton
import com.danzyyy.moneytracker.ui.components.SectionBand
import com.danzyyy.moneytracker.ui.components.SegmentedToggleRow
import com.danzyyy.moneytracker.ui.components.TransactionRow
import com.danzyyy.moneytracker.ui.theme.MoneyTheme

@Composable
fun RiwayatScreen(
    state: MoneyTrackerUiState,
    onStepCycle: (Int) -> Unit,
    onUpdateQuery: (String) -> Unit,
    onSelectType: (RiwayatTypeFilter) -> Unit,
    onSelectAccount: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenTransaction: (TransactionRecord) -> Unit,
    onAddTransaction: () -> Unit,
    onExportCsv: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surfaceLowest),
        contentPadding = PaddingValues(bottom = 18.dp)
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
                                text = "Riwayat Mutasi",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.headerFg
                            )
                            Text(
                                text = state.activeCycle.rangeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.headerMuted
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
                                text = state.activeCycle.titleLabel,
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

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.headerChip)
                            .border(1.dp, c.headerBorder, RoundedCornerShape(12.dp))
                            .height(IntrinsicSize.Min)
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CycleKpiCol(
                            label = "Pemasukan",
                            value = MoneyCalculator.formatMoney(state.viewedCycleStats.totalIncome, sym, masked = state.hideAmounts),
                            color = Color(0xFF6CE0B3),
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(modifier = Modifier.fillMaxHeight(), color = c.headerBorder, thickness = 1.dp)
                        CycleKpiCol(
                            label = "Pengeluaran",
                            value = MoneyCalculator.formatMoney(state.viewedCycleStats.totalExpense, sym, masked = state.hideAmounts),
                            color = c.headerFg,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                        )
                        VerticalDivider(modifier = Modifier.fillMaxHeight(), color = c.headerBorder, thickness = 1.dp)
                        CycleKpiCol(
                            label = "Selisih",
                            value = MoneyCalculator.formatMoney(state.viewedCycleStats.netCashflow, sym, signed = true, masked = state.hideAmounts),
                            color = c.headerArc,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp)
                        )
                    }
                }
            }
        }

        // Filter Bar
        item(key = "riwayat_filters") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.surfaceLowest)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.surfaceLow)
                            .border(1.dp, c.outlineVariant, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SearchVector(color = c.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (state.riwayatQuery.isEmpty()) {
                                Text(
                                    text = "Cari mutasi atau kategori...",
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

                    SecondaryActionButton(
                        text = "CSV",
                        onClick = onExportCsv,
                        modifier = Modifier.heightIn(min = 44.dp)
                    )
                }

                SegmentedToggleRow(
                    options = RiwayatTypeFilter.entries.map { it.label },
                    selectedIndex = RiwayatTypeFilter.entries.indexOf(state.riwayatTypeFilter),
                    onSelect = { onSelectType(RiwayatTypeFilter.entries[it]) },
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.accounts.isNotEmpty() || state.categories.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterTagChip(
                            label = "Semua Rekening",
                            selected = state.riwayatAccountFilter == "semua",
                            onClick = { onSelectAccount("semua") }
                        )
                        state.accounts.forEach { acc ->
                            FilterTagChip(
                                label = acc.shortName,
                                selected = state.riwayatAccountFilter == acc.id,
                                onClick = { onSelectAccount(acc.id) }
                            )
                        }
                        if (state.categories.isNotEmpty()) {
                            Spacer(Modifier.width(4.dp))
                            FilterTagChip(
                                label = "Semua Kategori",
                                selected = state.riwayatCategoryFilter == "semua",
                                onClick = { onSelectCategory("semua") }
                            )
                            state.categories.forEach { cat ->
                                FilterTagChip(
                                    label = cat.name,
                                    selected = state.riwayatCategoryFilter == cat.id,
                                    onClick = { onSelectCategory(cat.id) }
                                )
                            }
                        }
                    }
                }
            }
            SectionBand()
        }

        // Grouped Ledger List
        if (state.filteredRiwayatGroups.isEmpty()) {
            item(key = "riwayat_empty") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Tidak ada mutasi pada filter ini",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurfaceVariant
                    )
                    PrimaryActionButton(
                        text = "+ Catat",
                        onClick = onAddTransaction
                    )
                }
            }
        } else {
            state.filteredRiwayatGroups.forEach { (dateLabel, items) ->
                item(key = "grp_$dateLabel") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(c.surfaceLowest)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(c.surfaceLow)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = c.onSurface
                            )
                            Text(
                                text = "${items.size} mutasi",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onSurfaceVariant
                            )
                        }
                        items.forEachIndexed { idx, tx ->
                            if (idx > 0) HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                            val accLabel = if (tx.toAccountId != null) {
                                val from = state.accountsById[tx.accountId]?.shortName ?: "?"
                                val to = state.accountsById[tx.toAccountId]?.shortName ?: "?"
                                "$from ke $to"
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

@Composable
private fun CycleKpiCol(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.headerMuted,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold
            ),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FilterTagChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    Box(
        modifier = Modifier
            .heightIn(min = 36.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) c.primary else c.surfaceLow)
            .border(1.dp, if (selected) c.primary else c.outlineVariant, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) c.onPrimary else c.onSurface,
            maxLines = 1
        )
    }
}
