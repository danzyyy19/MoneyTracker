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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.danzyyy.moneytracker.ui.components.CloseVector
import com.danzyyy.moneytracker.ui.components.FilterTagChip
import com.danzyyy.moneytracker.ui.components.GuidedEmptyState
import com.danzyyy.moneytracker.ui.components.HeaderPeriodDropdownPill
import com.danzyyy.moneytracker.ui.components.HeaderWatermark
import com.danzyyy.moneytracker.ui.components.SearchVector
import com.danzyyy.moneytracker.ui.components.SecondaryActionButton
import com.danzyyy.moneytracker.ui.components.SectionBand
import com.danzyyy.moneytracker.ui.components.SegmentedToggleRow
import com.danzyyy.moneytracker.ui.components.TransactionRow
import com.danzyyy.moneytracker.ui.components.YearMonthDayPickerDialog
import com.danzyyy.moneytracker.ui.theme.MoneyTheme

@Composable
fun RiwayatScreen(
    state: MoneyTrackerUiState,
    onSelectPeriod: (year: Int, month: Int, dayOfMonth: Int?) -> Unit,
    onClearSelectedDate: () -> Unit,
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
    var showPeriodPicker by remember { mutableStateOf(false) }

    val activePeriodLabel = state.riwayatSelectedDate
        ?.let { MoneyCalculator.formatFullDate(it) }
        ?: state.activeCycle.titleLabel

    val hasActiveFilters = state.riwayatQuery.isNotBlank() ||
        state.riwayatTypeFilter != RiwayatTypeFilter.SEMUA ||
        state.riwayatAccountFilter != "semua" ||
        state.riwayatCategoryFilter != "semua" ||
        state.riwayatSelectedDate != null

    if (showPeriodPicker) {
        val anchorDate = state.riwayatSelectedDate ?: state.activeCycle.startDate
        YearMonthDayPickerDialog(
            title = "Pilih Tahun, Bulan & Hari",
            initialYear = anchorDate.year,
            initialMonth = anchorDate.monthValue,
            initialDay = state.riwayatSelectedDate?.dayOfMonth,
            includeDayPicker = true,
            allowAllDaysOption = true,
            onDismiss = { showPeriodPicker = false },
            onConfirm = { yr, mo, day ->
                showPeriodPicker = false
                onSelectPeriod(yr, mo, day)
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surfaceLowest),
        contentPadding = PaddingValues(bottom = 24.dp)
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
                        .padding(top = 12.dp, bottom = 16.dp),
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
                                text = state.riwayatSelectedDate?.let { "Filter tanggal · ${MoneyCalculator.formatFullDate(it)}" }
                                    ?: state.activeCycle.rangeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.headerMuted
                            )
                        }

                        HeaderPeriodDropdownPill(
                            label = activePeriodLabel,
                            onClick = { showPeriodPicker = true }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.headerChip)
                            .border(1.dp, c.headerBorder, RoundedCornerShape(14.dp))
                            .height(IntrinsicSize.Min)
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CycleKpiCol(
                            label = "Pemasukan",
                            value = MoneyCalculator.formatMoney(state.viewedCycleStats.totalIncome, sym, masked = state.hideAmounts),
                            color = c.headerIncome,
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
                    .padding(horizontal = 16.dp, vertical = 14.dp),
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
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.surfaceLow)
                            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SearchVector(color = c.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (state.riwayatQuery.isEmpty()) {
                                Text(
                                    text = "Cari mutasi atau kategori",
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
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onUpdateQuery("") },
                                contentAlignment = Alignment.Center
                            ) {
                                CloseVector(color = c.onSurfaceVariant, modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    SecondaryActionButton(
                        text = "CSV",
                        onClick = onExportCsv,
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }

                SegmentedToggleRow(
                    options = RiwayatTypeFilter.entries.map { it.label },
                    selectedIndex = RiwayatTypeFilter.entries.indexOf(state.riwayatTypeFilter),
                    onSelect = { onSelectType(RiwayatTypeFilter.entries[it]) },
                    modifier = Modifier.fillMaxWidth()
                )

                // Account & Date Filter Strip
                if (state.riwayatSelectedDate != null || state.accounts.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.riwayatSelectedDate?.let { d ->
                            FilterTagChip(
                                label = "${MoneyCalculator.formatFullDate(d)} ×",
                                selected = true,
                                onClick = onClearSelectedDate
                            )
                        }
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
                    }
                }

                // Separate Category Filter Strip (prevents accounts and categories from blending together)
                if (state.categories.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
            SectionBand()
        }

        // Grouped Ledger List with Daily Net Totals
        if (state.filteredRiwayatGroups.isEmpty()) {
            item(key = "riwayat_empty") {
                Box(modifier = Modifier.padding(16.dp)) {
                    if (hasActiveFilters) {
                        GuidedEmptyState(
                            title = "Tidak ada mutasi yang cocok",
                            subtitle = "Coba ubah kata kunci atau bersihkan filter aktif untuk melihat seluruh mutasi",
                            actionLabel = "Reset Filter",
                            onAction = {
                                onUpdateQuery("")
                                onSelectType(RiwayatTypeFilter.SEMUA)
                                onSelectAccount("semua")
                                onSelectCategory("semua")
                                onClearSelectedDate()
                            }
                        )
                    } else {
                        GuidedEmptyState(
                            title = "Belum ada mutasi pada periode ini",
                            subtitle = "Catat pemasukan, pengeluaran, atau transfer untuk mulai mengisi buku kas",
                            actionLabel = "Catat Transaksi",
                            onAction = onAddTransaction
                        )
                    }
                }
            }
        } else {
            state.filteredRiwayatGroups.forEach { (dateLabel, items) ->
                item(key = "grp_$dateLabel") {
                    val dayNet = remember(items) { MoneyCalculator.computeDayNetTotal(items) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(c.surfaceLowest)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(c.surfaceLow)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = c.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${items.size} mutasi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.onSurfaceVariant
                                )
                                if (dayNet != 0L) {
                                    Text(
                                        text = MoneyCalculator.formatMoney(dayNet, sym, signed = true, masked = state.hideAmounts),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFeatureSettings = "tnum",
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (dayNet > 0L) c.income else c.onSurface
                                    )
                                }
                            }
                        }
                        items.forEachIndexed { idx, tx ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = c.outlineVariant,
                                    thickness = 1.dp
                                )
                            }
                            val accLabel = if (tx.toAccountId != null) {
                                val from = state.accountsById[tx.accountId]?.shortName ?: "?"
                                val to = state.accountsById[tx.toAccountId]?.shortName ?: "?"
                                "$from → $to"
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
            style = MaterialTheme.typography.labelMedium.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold
            ),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
