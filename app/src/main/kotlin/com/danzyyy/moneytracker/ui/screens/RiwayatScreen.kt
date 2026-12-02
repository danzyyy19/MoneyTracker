package com.danzyyy.moneytracker.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PeriodResolver
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.RiwayatTypeFilter
import com.danzyyy.moneytracker.ui.components.AppIcon
import com.danzyyy.moneytracker.ui.components.AppIcons
import com.danzyyy.moneytracker.ui.components.CloseVector
import com.danzyyy.moneytracker.ui.components.DeleteConfirmDialog
import com.danzyyy.moneytracker.ui.components.DropdownOption
import com.danzyyy.moneytracker.ui.components.FilterDropdownButton
import com.danzyyy.moneytracker.ui.components.GuidedEmptyState
import com.danzyyy.moneytracker.ui.components.HeaderPeriodDropdownPill
import com.danzyyy.moneytracker.ui.components.HeaderWatermark
import com.danzyyy.moneytracker.ui.components.SearchVector
import com.danzyyy.moneytracker.ui.components.SecondaryActionButton
import com.danzyyy.moneytracker.ui.components.SectionBand
import com.danzyyy.moneytracker.ui.components.StatusPill
import com.danzyyy.moneytracker.ui.components.TransactionRow
import com.danzyyy.moneytracker.ui.components.YearMonthDayPickerDialog
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.tabular
import com.danzyyy.moneytracker.ui.theme.tactileClickable
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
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
    onEditTransaction: (TransactionRecord) -> Unit = onOpenTransaction,
    onDeleteTransaction: (TransactionRecord) -> Unit = {},
    onRestoreTransaction: (TransactionRecord) -> Unit = {},
    onDeleteTransactionsBulk: (List<TransactionRecord>) -> Unit = {},
    onAddTransaction: () -> Unit,
    onExportCsv: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showPeriodPicker by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var pendingSwipeDelete by remember { mutableStateOf<TransactionRecord?>(null) }
    var pendingBulkDelete by remember { mutableStateOf<List<TransactionRecord>?>(null) }
    val isSelectionMode = selectedIds.isNotEmpty()

    val activePeriodLabel = state.riwayatSelectedDate
        ?.let { MoneyCalculator.formatFullDate(it) }
        ?: state.activeCycle.titleLabel

    val hasActiveFilters = state.riwayatQuery.isNotBlank() ||
        state.riwayatTypeFilter != RiwayatTypeFilter.SEMUA ||
        state.riwayatAccountFilter != "semua" ||
        state.riwayatCategoryFilter != "semua" ||
        state.riwayatSelectedDate != null

    val allVisibleTxs = remember(state.filteredRiwayatGroups) {
        state.filteredRiwayatGroups.flatMap { it.second }
    }

    if (showPeriodPicker) {
        val repYm = PeriodResolver.representativeMonth(state.activeCycle)
        val initialYr = state.riwayatSelectedDate?.year ?: repYm.year
        val initialMo = state.riwayatSelectedDate?.monthValue ?: repYm.monthValue
        YearMonthDayPickerDialog(
            title = "Pilih Periode Anggaran",
            initialYear = initialYr,
            initialMonth = initialMo,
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

    pendingSwipeDelete?.let { txToDelete ->
        DeleteConfirmDialog(
            title = "Hapus transaksi ini?",
            message = "\"${txToDelete.title}\" (${MoneyCalculator.formatMoney(txToDelete.amount, sym)}) akan dihapus dan saldo rekening akan disesuaikan.",
            onConfirm = {
                pendingSwipeDelete = null
                onDeleteTransaction(txToDelete)
                if (!txToDelete.isCreditPayment) {
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        val res = snackbarHostState.showSnackbar(
                            message = "\"${txToDelete.title}\" dihapus",
                            actionLabel = "Urungkan",
                            duration = SnackbarDuration.Short
                        )
                        if (res == SnackbarResult.ActionPerformed) {
                            onRestoreTransaction(txToDelete)
                        }
                    }
                }
            },
            onDismiss = { pendingSwipeDelete = null }
        )
    }

    pendingBulkDelete?.let { bulkList ->
        DeleteConfirmDialog(
            title = "Hapus ${bulkList.size} transaksi?",
            message = "Sebanyak ${bulkList.size} transaksi yang dipilih akan dihapus dan saldo rekening terkait akan disesuaikan kembali.",
            confirmLabel = "Hapus ${bulkList.size} Item",
            onConfirm = {
                pendingBulkDelete = null
                selectedIds = emptySet()
                onDeleteTransactionsBulk(bulkList)
            },
            onDismiss = { pendingBulkDelete = null }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(c.surfaceLowest),
            contentPadding = PaddingValues(bottom = 96.dp)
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
                            .padding(horizontal = MoneySpacing.screenHorizontal)
                            .padding(top = MoneySpacing.sm, bottom = MoneySpacing.md),
                        verticalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
                    ) {
                        if (isSelectionMode) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = MoneySpacing.touchTarget),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${selectedIds.size} transaksi dipilih",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.headerFg
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)) {
                                    Box(
                                        modifier = Modifier
                                            .heightIn(min = MoneySpacing.touchTarget)
                                            .clip(MoneyRadius.mdShape)
                                            .background(c.headerSecondaryBg)
                                            .border(MoneySpacing.borderWidth, c.headerSecondaryBorder, MoneyRadius.mdShape)
                                            .tactileClickable(onClick = { selectedIds = emptySet() })
                                            .padding(horizontal = MoneySpacing.sm),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Batal",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = c.headerSecondaryFg
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .heightIn(min = MoneySpacing.touchTarget)
                                            .clip(MoneyRadius.mdShape)
                                            .background(c.negative)
                                            .tactileClickable(haptic = true, onClick = {
                                                val toDelete = allVisibleTxs.filter { it.id in selectedIds }
                                                if (toDelete.isNotEmpty()) {
                                                    pendingBulkDelete = toDelete
                                                }
                                            })
                                            .padding(horizontal = MoneySpacing.sm),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)
                                        ) {
                                            AppIcon(resId = AppIcons.Trash, tint = c.onNegative, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = "Hapus",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = c.onNegative
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Riwayat Transaksi",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = c.headerFg
                                    )
                                    Text(
                                        text = state.riwayatSelectedDate?.let { "Tanggal · ${MoneyCalculator.formatFullDate(it)}" }
                                            ?: "Periode Anggaran · ${state.activeCycle.rangeLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.headerMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                HeaderPeriodDropdownPill(
                                    label = activePeriodLabel,
                                    onClick = { showPeriodPicker = true }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MoneyRadius.lgShape)
                                .background(c.headerChip)
                                .border(MoneySpacing.borderWidth, c.headerBorder, MoneyRadius.lgShape)
                                .height(IntrinsicSize.Min)
                                .padding(vertical = MoneySpacing.sm, horizontal = MoneySpacing.sm),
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
                                    .padding(horizontal = MoneySpacing.xs)
                            )
                            VerticalDivider(modifier = Modifier.fillMaxHeight(), color = c.headerBorder, thickness = 1.dp)
                            CycleKpiCol(
                                label = "Selisih",
                                value = MoneyCalculator.formatMoney(state.viewedCycleStats.netCashflow, sym, signed = true, masked = state.hideAmounts),
                                color = c.headerArc,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = MoneySpacing.xs)
                            )
                        }
                    }
                }
            }

            // Search + Ikon Download CSV + Horizontal Filter Chips (Fase 3.4)
            item(key = "riwayat_filters") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(vertical = MoneySpacing.md),
                    verticalArrangement = Arrangement.spacedBy(MoneySpacing.rowGap)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MoneySpacing.screenHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = MoneySpacing.touchTarget)
                                .clip(MoneyRadius.mdShape)
                                .background(c.surfaceLow)
                                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.mdShape)
                                .padding(horizontal = MoneySpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
                        ) {
                            SearchVector(color = c.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (state.riwayatQuery.isEmpty()) {
                                    Text(
                                        text = "Cari transaksi atau kategori",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                                        .size(MoneySpacing.touchTarget)
                                        .clip(MoneyRadius.smShape)
                                        .semantics { contentDescription = "Hapus pencarian" }
                                        .clickable(role = Role.Button) { onUpdateQuery("") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    CloseVector(color = c.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        // "CSV" jadi ikon download 48dp (Fase 3.4)
                        Box(
                            modifier = Modifier
                                .size(MoneySpacing.touchTarget)
                                .clip(MoneyRadius.mdShape)
                                .background(c.surfaceContainer)
                                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.mdShape)
                                .semantics { contentDescription = "Ekspor CSV" }
                                .tactileClickable(haptic = true, onClick = onExportCsv),
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(
                                resId = AppIcons.Download,
                                tint = c.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Dropdown Filter Terstruktur (Jenis, Rekening, Kategori)
                    val typeOptions = remember {
                        RiwayatTypeFilter.entries.map { DropdownOption(it, it.label) }
                    }
                    val accountOptions = remember(state.accounts, sym, state.hideAmounts) {
                        buildList {
                            add(DropdownOption("semua", "Semua Rekening", "Gabungan seluruh dompet"))
                            state.accounts.forEach { acc ->
                                add(
                                    DropdownOption(
                                        value = acc.id,
                                        label = acc.shortName,
                                        subtitle = "${acc.kind.label} · ${MoneyCalculator.formatMoney(acc.balance, sym, masked = state.hideAmounts)}"
                                    )
                                )
                            }
                        }
                    }
                    val categoryOptions = remember(state.categories) {
                        buildList {
                            add(DropdownOption("semua", "Semua Kategori", "Seluruh pemasukan & pengeluaran"))
                            state.categories.forEach { cat ->
                                add(
                                    DropdownOption(
                                        value = cat.id,
                                        label = cat.name,
                                        subtitle = if (cat.isIncome) "Pemasukan" else "Pengeluaran"
                                    )
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MoneySpacing.screenHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
                    ) {
                        FilterDropdownButton(
                            selectedValue = state.riwayatTypeFilter,
                            options = typeOptions,
                            onSelect = onSelectType,
                            isFiltered = state.riwayatTypeFilter != RiwayatTypeFilter.SEMUA,
                            placeholder = "Jenis",
                            sheetTitle = "Filter Jenis Transaksi",
                            modifier = Modifier.weight(1f)
                        )
                        if (state.accounts.size > 1) {
                            FilterDropdownButton(
                                selectedValue = state.riwayatAccountFilter,
                                options = accountOptions,
                                onSelect = onSelectAccount,
                                isFiltered = state.riwayatAccountFilter != "semua",
                                placeholder = "Rekening",
                                sheetTitle = "Filter Rekening",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (state.categories.isNotEmpty()) {
                            FilterDropdownButton(
                                selectedValue = state.riwayatCategoryFilter,
                                options = categoryOptions,
                                onSelect = onSelectCategory,
                                isFiltered = state.riwayatCategoryFilter != "semua",
                                placeholder = "Kategori",
                                sheetTitle = "Filter Kategori",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (state.riwayatSelectedDate != null || hasActiveFilters) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MoneySpacing.screenHorizontal),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            state.riwayatSelectedDate?.let { d ->
                                StatusPill(
                                    text = "Tanggal: ${MoneyCalculator.formatFullDate(d)} ×",
                                    containerColor = c.primaryContainer,
                                    contentColor = c.onPrimaryContainer,
                                    modifier = Modifier.clickable(onClick = onClearSelectedDate)
                                )
                            } ?: Spacer(Modifier.width(1.dp))

                            if (hasActiveFilters) {
                                SecondaryActionButton(
                                    text = "Reset Filter",
                                    onClick = {
                                        onUpdateQuery("")
                                        onSelectType(RiwayatTypeFilter.SEMUA)
                                        onSelectAccount("semua")
                                        onSelectCategory("semua")
                                        onClearSelectedDate()
                                    }
                                )
                            }
                        }
                    }
                }
                SectionBand()
            }

            // Skeleton saat memuat awal, Empty state saat kosong, Sticky Date Headers + Swipe Edit/Hapus saat berisi
            if (!state.isReady) {
                item(key = "riwayat_skeleton") {
                    RiwayatSkeletonList()
                }
            } else if (state.filteredRiwayatGroups.isEmpty()) {
                item(key = "riwayat_empty") {
                    Box(modifier = Modifier.padding(MoneySpacing.screenHorizontal)) {
                        if (hasActiveFilters) {
                            GuidedEmptyState(
                                title = "Tidak ada transaksi yang cocok",
                                subtitle = "Ubah kata kunci atau bersihkan filter untuk melihat seluruh transaksi",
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
                                title = "Belum ada transaksi di periode ini",
                                subtitle = "Catat pemasukan, pengeluaran, atau transfer untuk mulai melihat riwayat",
                                actionLabel = "Catat Transaksi",
                                onAction = onAddTransaction
                            )
                        }
                    }
                }
            } else {
                state.filteredRiwayatGroups.forEach { (dateLabel, items) ->
                    stickyHeader(key = "hdr_$dateLabel") {
                        val dayNet = remember(items) { MoneyCalculator.computeDayNetTotal(items) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(c.surfaceLow)
                                .padding(horizontal = MoneySpacing.screenHorizontal, vertical = MoneySpacing.sm),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = c.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
                            ) {
                                Text(
                                    text = "${items.size} item",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.onSurfaceVariant
                                )
                                if (dayNet != 0L) {
                                    Text(
                                        text = MoneyCalculator.formatMoney(dayNet, sym, signed = true, masked = state.hideAmounts),
                                        style = MaterialTheme.typography.labelMedium.tabular(),
                                        fontWeight = FontWeight.Bold,
                                        color = if (dayNet > 0L) c.positive else c.onSurface
                                    )
                                }
                            }
                        }
                    }

                    itemsIndexed(
                        items = items,
                        key = { _, tx -> "tx_${tx.id}" }
                    ) { idx, tx ->
                        if (idx > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = MoneySpacing.screenHorizontal),
                                color = c.outlineVariant,
                                thickness = MoneySpacing.borderWidth
                            )
                        }
                        val accLabel = if (tx.toAccountId != null) {
                            val from = state.accountsById[tx.accountId]?.shortName ?: "?"
                            val to = state.accountsById[tx.toAccountId]?.shortName ?: "?"
                            "$from → $to"
                        } else {
                            state.accountsById[tx.accountId]?.shortName ?: "Rekening"
                        }
                        val isTxSelected = tx.id in selectedIds

                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { target ->
                                when (target) {
                                    SwipeToDismissBoxValue.StartToEnd -> {
                                        onEditTransaction(tx)
                                        false
                                    }
                                    SwipeToDismissBoxValue.EndToStart -> {
                                        if (!isSelectionMode) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            pendingSwipeDelete = tx
                                        }
                                        false
                                    }
                                    SwipeToDismissBoxValue.Settled -> true
                                }
                            }
                        )

                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = !isSelectionMode,
                            enableDismissFromEndToStart = !isSelectionMode,
                            backgroundContent = {
                                val direction = dismissState.dismissDirection
                                val bg = when (direction) {
                                    SwipeToDismissBoxValue.StartToEnd -> c.primaryContainer
                                    SwipeToDismissBoxValue.EndToStart -> c.errorContainer
                                    SwipeToDismissBoxValue.Settled -> c.surfaceLow
                                }
                                val align = if (direction == SwipeToDismissBoxValue.StartToEnd) {
                                    Alignment.CenterStart
                                } else {
                                    Alignment.CenterEnd
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(bg)
                                        .padding(horizontal = MoneySpacing.screenHorizontal),
                                    contentAlignment = align
                                ) {
                                    if (direction == SwipeToDismissBoxValue.StartToEnd) {
                                        Text(
                                            text = "Ubah",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = c.onPrimaryContainer
                                        )
                                    } else if (direction == SwipeToDismissBoxValue.EndToStart) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
                                        ) {
                                            AppIcon(resId = AppIcons.Trash, tint = c.onErrorContainer, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = "Hapus",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = c.onErrorContainer
                                            )
                                        }
                                    }
                                }
                            }
                        ) {
                            TransactionRow(
                                tx = tx,
                                accountLabel = accLabel,
                                currencySymbol = sym,
                                masked = state.hideAmounts,
                                isSelected = isTxSelected,
                                onClick = {
                                    if (isSelectionMode) {
                                        selectedIds = if (isTxSelected) selectedIds - tx.id else selectedIds + tx.id
                                    } else {
                                        onOpenTransaction(tx)
                                    }
                                },
                                onLongClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectedIds = if (isTxSelected) selectedIds - tx.id else selectedIds + tx.id
                                }
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(MoneySpacing.md)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = c.headerBg,
                contentColor = c.headerFg,
                actionColor = c.accent
            )
        }
    }
}

@Composable
private fun RiwayatSkeletonList() {
    val c = MoneyTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.surfaceLowest)
            .padding(horizontal = MoneySpacing.screenHorizontal, vertical = MoneySpacing.md),
        verticalArrangement = Arrangement.spacedBy(MoneySpacing.itemGap)
    ) {
        repeat(5) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(MoneyRadius.mdShape)
                        .background(c.surfaceContainer)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(14.dp)
                            .clip(MoneyRadius.smShape)
                            .background(c.surfaceContainer)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.35f)
                            .height(12.dp)
                            .clip(MoneyRadius.smShape)
                            .background(c.surfaceLow)
                    )
                }
                Box(
                    modifier = Modifier
                        .width(76.dp)
                        .height(14.dp)
                        .clip(MoneyRadius.smShape)
                        .background(c.surfaceContainer)
                )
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
            style = MaterialTheme.typography.labelMedium.tabular(),
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
