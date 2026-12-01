package com.servvo.moneytracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.servvo.moneytracker.domain.Account
import com.servvo.moneytracker.domain.AccountKind
import com.servvo.moneytracker.domain.BudgetEnvelope
import com.servvo.moneytracker.domain.CategoryIconKey
import com.servvo.moneytracker.domain.CategoryItem
import com.servvo.moneytracker.domain.DebtRecord
import com.servvo.moneytracker.domain.MoneyCalculator
import com.servvo.moneytracker.domain.RecurringBill
import com.servvo.moneytracker.domain.SavingsGoal
import com.servvo.moneytracker.domain.TransactionRecord
import com.servvo.moneytracker.domain.TxType
import com.servvo.moneytracker.ui.ActiveSheet
import com.servvo.moneytracker.ui.MoneyTrackerUiState
import com.servvo.moneytracker.ui.theme.MoneyTheme
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneyBottomSheets(
    state: MoneyTrackerUiState,
    onDismiss: () -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onSaveAccount: (String?, String, String, String, AccountKind, Long) -> Unit,
    onDeleteAccount: (Account) -> Unit,
    onSaveCategory: (String?, String, Boolean, CategoryIconKey, Long, Boolean) -> Unit,
    onDeleteCategory: (CategoryItem) -> Unit,
    onAddBasicCategories: () -> Unit,
    onUpdateBudgetCap: (String, String, Long) -> Unit,
    onSaveTransaction: (TransactionRecord?, TxType, Long, CategoryItem?, String, String, Long) -> Unit,
    onDeleteTransaction: (TransactionRecord) -> Unit,
    onTransfer: (String, String, Long) -> Unit,
    onSaveGoal: (String?, String, Long, Long, String) -> Unit,
    onTopUpGoal: (SavingsGoal, String, Long) -> Unit,
    onDeleteGoal: (SavingsGoal) -> Unit,
    onSaveBill: (String?, String, String, Long, String) -> Unit,
    onPayBill: (RecurringBill, String?) -> Unit,
    onResetAllBills: () -> Unit,
    onDeleteBill: (RecurringBill) -> Unit,
    onSaveDebt: (String?, String, String, Boolean, Long) -> Unit,
    onSettleDebt: (DebtRecord) -> Unit,
    onDeleteDebt: (DebtRecord) -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onSaveCurrency: (String) -> Unit,
    onSetCycleDay: (Int) -> Unit,
    onResetAllData: () -> Unit,
    onShareCsv: () -> Unit
) {
    val active = state.activeSheet ?: return
    val c = MoneyTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.surfaceLowest,
        contentColor = c.onSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 18.dp)
        ) {
            when (active) {
                is ActiveSheet.AddOrEditTransaction -> AddOrEditTransactionSheet(
                    sheet = active,
                    state = state,
                    onSave = { type, amount, cat, accId, title, occurredAt ->
                        onSaveTransaction(active.editing, type, amount, cat, accId, title, occurredAt)
                    },
                    onAddAccount = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) },
                    onAddCategory = { isIncome ->
                        onOpenSheet(ActiveSheet.AddOrEditCategory(editing = null, defaultIncome = isIncome, returnToManage = false))
                    },
                    onClose = onDismiss
                )
                is ActiveSheet.TransactionDetail -> TransactionDetailSheet(
                    tx = active.tx,
                    state = state,
                    onEdit = {
                        onOpenSheet(ActiveSheet.AddOrEditTransaction(initialType = active.tx.type, editing = active.tx))
                    },
                    onDelete = { onDeleteTransaction(active.tx) },
                    onClose = onDismiss
                )
                ActiveSheet.Transfer -> TransferSheet(
                    state = state,
                    onTransfer = onTransfer,
                    onAddAccount = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) },
                    onClose = onDismiss
                )
                is ActiveSheet.AddOrEditAccount -> AddOrEditAccountSheet(
                    editing = active.editing,
                    currencySymbol = state.currencySymbol,
                    onSave = { name, shortName, hint, kind, bal ->
                        onSaveAccount(active.editing?.id, name, shortName, hint, kind, bal)
                    },
                    onDelete = { active.editing?.let(onDeleteAccount) },
                    onClose = onDismiss
                )
                ActiveSheet.ManageCategories -> ManageCategoriesSheet(
                    state = state,
                    onAdd = { isInc ->
                        onOpenSheet(ActiveSheet.AddOrEditCategory(editing = null, defaultIncome = isInc, returnToManage = true))
                    },
                    onEdit = { cat ->
                        onOpenSheet(ActiveSheet.AddOrEditCategory(editing = cat, defaultIncome = cat.isIncome, returnToManage = true))
                    },
                    onDelete = onDeleteCategory,
                    onAddStarter = onAddBasicCategories,
                    onClose = onDismiss
                )
                is ActiveSheet.AddOrEditCategory -> AddOrEditCategorySheet(
                    sheet = active,
                    currencySymbol = state.currencySymbol,
                    onSave = { name, isIncome, iconKey, cap ->
                        onSaveCategory(active.editing?.id, name, isIncome, iconKey, cap, active.returnToManage)
                    },
                    onDelete = {
                        active.editing?.let {
                            onDeleteCategory(it)
                            if (active.returnToManage) onOpenSheet(ActiveSheet.ManageCategories) else onDismiss()
                        }
                    },
                    onClose = {
                        if (active.returnToManage) onOpenSheet(ActiveSheet.ManageCategories) else onDismiss()
                    }
                )
                is ActiveSheet.EditBudget -> EditBudgetSheet(
                    envelope = active.envelope,
                    currencySymbol = state.currencySymbol,
                    onSave = { cap ->
                        onUpdateBudgetCap(active.envelope.category.id, active.envelope.category.name, cap)
                    },
                    onClose = onDismiss
                )
                is ActiveSheet.AddOrEditGoal -> AddOrEditGoalSheet(
                    editing = active.editing,
                    currencySymbol = state.currencySymbol,
                    onSave = { name, target, saved, eta ->
                        onSaveGoal(active.editing?.id, name, target, saved, eta)
                    },
                    onDelete = { active.editing?.let(onDeleteGoal) },
                    onClose = onDismiss
                )
                is ActiveSheet.TopUpGoal -> TopUpGoalSheet(
                    goal = active.goal,
                    state = state,
                    onTopUp = { accId, amt -> onTopUpGoal(active.goal, accId, amt) },
                    onAddAccount = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) },
                    onClose = onDismiss
                )
                ActiveSheet.RecurringBills -> RecurringBillsSheet(
                    state = state,
                    onAddBill = { onOpenSheet(ActiveSheet.AddOrEditBill(null)) },
                    onEditBill = { bill -> onOpenSheet(ActiveSheet.AddOrEditBill(bill)) },
                    onPayBill = onPayBill,
                    onResetAll = onResetAllBills,
                    onDeleteBill = onDeleteBill,
                    onClose = onDismiss
                )
                is ActiveSheet.AddOrEditBill -> AddOrEditBillSheet(
                    editing = active.editing,
                    state = state,
                    onSave = { title, due, amt, accId ->
                        onSaveBill(active.editing?.id, title, due, amt, accId)
                    },
                    onDelete = {
                        active.editing?.let(onDeleteBill)
                        onOpenSheet(ActiveSheet.RecurringBills)
                    },
                    onClose = { onOpenSheet(ActiveSheet.RecurringBills) }
                )
                ActiveSheet.Debts -> DebtsSheet(
                    state = state,
                    onAddDebt = { onOpenSheet(ActiveSheet.AddOrEditDebt(null)) },
                    onEditDebt = { debt -> onOpenSheet(ActiveSheet.AddOrEditDebt(debt)) },
                    onSettleDebt = onSettleDebt,
                    onDeleteDebt = onDeleteDebt,
                    onClose = onDismiss
                )
                is ActiveSheet.AddOrEditDebt -> AddOrEditDebtSheet(
                    editing = active.editing,
                    currencySymbol = state.currencySymbol,
                    onSave = { person, note, isRec, amt ->
                        onSaveDebt(active.editing?.id, person, note, isRec, amt)
                    },
                    onDelete = {
                        active.editing?.let(onDeleteDebt)
                        onOpenSheet(ActiveSheet.Debts)
                    },
                    onClose = { onOpenSheet(ActiveSheet.Debts) }
                )
                ActiveSheet.EditProfile -> EditProfileSheet(
                    currentName = state.displayName,
                    currentSubtitle = state.ledgerSubtitle,
                    onSave = onSaveProfile,
                    onClose = onDismiss
                )
                ActiveSheet.PickCycleDay -> PickCycleDaySheet(
                    currentDay = state.cycleStartDay,
                    onSelect = onSetCycleDay,
                    onClose = onDismiss
                )
                ActiveSheet.EditCurrency -> EditCurrencySheet(
                    currentSymbol = state.currencySymbol,
                    onSave = onSaveCurrency,
                    onClose = onDismiss
                )
                ActiveSheet.ConfirmResetData -> ConfirmResetDataSheet(
                    onConfirm = onResetAllData,
                    onClose = onDismiss
                )
                ActiveSheet.CsvExport -> CsvExportSheet(
                    state = state,
                    onShare = onShareCsv,
                    onClose = onDismiss
                )
            }
        }
    }
}

@Composable
private fun SheetHeader(
    title: String,
    subtitle: String? = null,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = c.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            }
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(c.surfaceLow)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(10.dp))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            CloseVector(color = c.onSurfaceVariant, modifier = Modifier.size(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddOrEditTransactionSheet(
    sheet: ActiveSheet.AddOrEditTransaction,
    state: MoneyTrackerUiState,
    onSave: (TxType, Long, CategoryItem?, String, String, Long) -> Unit,
    onAddAccount: () -> Unit,
    onAddCategory: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val editing = sheet.editing
    val initialIncome = (editing?.type ?: sheet.initialType) == TxType.INCOME
    var isIncome by remember(sheet) { mutableStateOf(initialIncome) }
    var rawDigits by remember(sheet) { mutableStateOf(editing?.amount?.toString() ?: "") }
    val matchingCategories = remember(state.categories, isIncome) {
        state.categories.filter { it.isIncome == isIncome }
    }
    var selectedCategoryId by remember(sheet, isIncome, matchingCategories) {
        val current = editing?.categoryId?.takeIf { id -> matchingCategories.any { it.id == id } }
        mutableStateOf(current ?: matchingCategories.firstOrNull()?.id)
    }
    var selectedAccountId by remember(sheet, state.accounts) {
        val preferred = editing?.accountId?.takeIf { id -> state.accounts.any { it.id == id } }
            ?: state.selectedPocketId.takeIf { id -> state.accounts.any { it.id == id } }
            ?: state.accounts.firstOrNull()?.id.orEmpty()
        mutableStateOf(preferred)
    }
    var note by remember(sheet) { mutableStateOf(editing?.title ?: "") }

    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    var selectedDate by remember(sheet) {
        mutableStateOf(editing?.let { MoneyCalculator.toLocalDate(it.occurredAtMillis, zone) } ?: today)
    }
    val selectedTime = remember(sheet) {
        editing?.let { Instant.ofEpochMilli(it.occurredAtMillis).atZone(zone).toLocalTime() } ?: LocalTime.now(zone)
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val numericAmount = rawDigits.toLongOrNull() ?: 0L
    val selectedCategory = matchingCategories.firstOrNull { it.id == selectedCategoryId }

    SheetHeader(
        title = if (editing == null) "Catat Transaksi" else "Ubah Transaksi",
        subtitle = state.ledgerSubtitle,
        onClose = onClose
    )

    if (state.accounts.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.surfaceLow)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Belum ada rekening atau dompet",
                    style = MaterialTheme.typography.titleSmall,
                    color = c.onSurface
                )
                Text(
                    text = "Tambahkan rekening bank, e-wallet, atau kas tunai terlebih dahulu sebelum mencatat mutasi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                PrimaryActionButton(
                    text = "Tambah Rekening Pertama",
                    onClick = onAddAccount,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        return
    }

    SegmentedToggleRow(
        options = listOf("Pengeluaran", "Pemasukan"),
        selectedIndex = if (isIncome) 1 else 0,
        onSelect = { isIncome = (it == 1) },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(10.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isIncome) "NOMINAL MASUK" else "NOMINAL KELUAR",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.onSurfaceVariant
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = MoneyCalculator.formatMoney(numericAmount, sym),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isIncome) c.income else c.onSurface
                )
            }
            if (rawDigits.isNotEmpty()) {
                Text(
                    text = "Hapus",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.error,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { rawDigits = "" }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }
    }

    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val presets = listOf(10_000L, 25_000L, 50_000L, 100_000L, 250_000L, 500_000L)
        presets.forEach { preset ->
            SelectableChip(
                label = "+${MoneyCalculator.formatCompact(preset)}",
                selected = false,
                onClick = {
                    val next = (numericAmount + preset).coerceAtMost(999_999_999_999L)
                    rawDigits = next.toString()
                }
            )
        }
    }

    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SelectableChip(
            label = "Hari ini",
            selected = selectedDate == today,
            onClick = { selectedDate = today }
        )
        SelectableChip(
            label = "Kemarin",
            selected = selectedDate == today.minusDays(1),
            onClick = { selectedDate = today.minusDays(1) }
        )
        SelectableChip(
            label = if (selectedDate != today && selectedDate != today.minusDays(1)) {
                MoneyCalculator.formatDateGroupLabel(selectedDate, today)
            } else {
                "Pilih Tanggal"
            },
            selected = selectedDate != today && selectedDate != today.minusDays(1),
            onClick = { showDatePicker = true }
        )
    }

    Spacer(Modifier.height(10.dp))
    Text(
        text = "REKENING / DOMPET",
        style = MaterialTheme.typography.labelSmall,
        color = c.onSurfaceVariant
    )
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        state.accounts.forEach { acc ->
            SelectableChip(
                label = "${acc.shortName} · ${MoneyCalculator.formatCompact(acc.balance)}",
                selected = acc.id == selectedAccountId,
                onClick = { selectedAccountId = acc.id }
            )
        }
        SelectableChip(
            label = "+ Rekening",
            selected = false,
            onClick = onAddAccount
        )
    }

    Spacer(Modifier.height(10.dp))
    Text(
        text = "KATEGORI",
        style = MaterialTheme.typography.labelSmall,
        color = c.onSurfaceVariant
    )
    Spacer(Modifier.height(6.dp))
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        matchingCategories.forEach { cat ->
            val selected = cat.id == selectedCategoryId
            Row(
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) c.primary else c.surfaceLow)
                    .border(1.dp, if (selected) c.primary else c.outlineVariant, RoundedCornerShape(8.dp))
                    .clickable { selectedCategoryId = cat.id }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CategoryVector(iconKey = cat.iconKey, modifier = Modifier.size(16.dp))
                Text(
                    text = cat.name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (selected) c.onPrimary else c.onSurface
                )
            }
        }
        SelectableChip(
            label = "+ Buat Kategori",
            selected = false,
            onClick = { onAddCategory(isIncome) }
        )
    }

    Spacer(Modifier.height(10.dp))
    OutlinedTextField(
        value = note,
        onValueChange = { if (it.length <= 48) note = it },
        label = { Text("Catatan transaksi (opsional)") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = outlinedFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(10.dp))
    CompactKeypad(
        onKey = { key ->
            rawDigits = when (key) {
                "⌫" -> rawDigits.dropLast(1)
                "000" -> if (rawDigits.isEmpty()) "" else (rawDigits + "000").take(11)
                else -> if (rawDigits.isEmpty() && key == "0") "" else (rawDigits + key).take(11)
            }
        }
    )

    Spacer(Modifier.height(12.dp))
    PrimaryActionButton(
        text = if (editing == null) "Simpan Catatan" else "Simpan Perubahan",
        enabled = numericAmount > 0L && selectedAccountId.isNotEmpty(),
        onClick = {
            val timestamp = selectedDate.atTime(selectedTime).atZone(zone).toInstant().toEpochMilli()
            onSave(
                if (isIncome) TxType.INCOME else TxType.EXPENSE,
                numericAmount,
                selectedCategory,
                selectedAccountId,
                note,
                timestamp
            )
        },
        modifier = Modifier.fillMaxWidth()
    )

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { utcMillis ->
                            selectedDate = Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun CompactKeypad(onKey: (String) -> Unit) {
    val c = MoneyTheme.colors
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("000", "0", "⌫")
    )
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                row.forEach { key ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(c.surfaceLow)
                            .border(1.dp, c.outlineVariant, RoundedCornerShape(8.dp))
                            .clickable { onKey(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = c.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionDetailSheet(
    tx: TransactionRecord,
    state: MoneyTrackerUiState,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val fromAcc = state.accountsById[tx.accountId]?.name ?: "Rekening terhapus"
    val toAcc = tx.toAccountId?.let { state.accountsById[it]?.name ?: "Rekening terhapus" }
    val date = MoneyCalculator.toLocalDate(tx.occurredAtMillis)
    val signedText = when (tx.type) {
        TxType.TRANSFER -> MoneyCalculator.formatMoney(tx.amount, sym)
        else -> MoneyCalculator.formatMoney(tx.signedAmount, sym, signed = true)
    }

    SheetHeader(title = "Rincian Transaksi", onClose = onClose)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(c.icoBg)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            CategoryVector(iconKey = tx.iconKey, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tx.title,
                style = MaterialTheme.typography.titleSmall,
                color = c.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = signedText,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = when (tx.type) {
                    TxType.INCOME -> c.income
                    TxType.EXPENSE -> c.error
                    TxType.TRANSFER -> c.onSurface
                }
            )
        }
    }

    Spacer(Modifier.height(10.dp))
    DetailRow(
        label = "Jenis",
        value = when (tx.type) {
            TxType.EXPENSE -> "Pengeluaran"
            TxType.INCOME -> "Pemasukan"
            TxType.TRANSFER -> "Pindah Saldo"
        }
    )
    DetailRow(label = "Kategori", value = tx.categoryName)
    DetailRow(label = if (toAcc != null) "Dari Rekening" else "Rekening", value = fromAcc)
    if (toAcc != null) {
        DetailRow(label = "Ke Rekening", value = toAcc)
    }
    DetailRow(
        label = "Waktu",
        value = "${MoneyCalculator.formatDateGroupLabel(date, LocalDate.now())}, ${MoneyCalculator.formatTime(tx.occurredAtMillis)}"
    )

    Spacer(Modifier.height(16.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (tx.type != TxType.TRANSFER) {
            SecondaryActionButton(
                text = "Ubah Catatan",
                onClick = onEdit,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 46.dp)
            )
        }
        DangerButton(
            text = "Hapus Catatan",
            onClick = onDelete,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 46.dp)
        )
    }
}

@Composable
private fun TransferSheet(
    state: MoneyTrackerUiState,
    onTransfer: (String, String, Long) -> Unit,
    onAddAccount: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    SheetHeader(
        title = "Pindah Saldo Antar Rekening",
        subtitle = "Pemindahan saldo tidak dihitung sebagai pengeluaran",
        onClose = onClose
    )

    if (state.accounts.size < 2) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.surfaceLow)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Minimal 2 rekening diperlukan",
                    style = MaterialTheme.typography.titleSmall,
                    color = c.onSurface
                )
                Text(
                    text = "Anda saat ini memiliki ${state.accounts.size} rekening. Tambahkan rekening tujuan agar bisa memindahkan saldo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                PrimaryActionButton(
                    text = "Tambah Rekening Baru",
                    onClick = onAddAccount,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        return
    }

    var fromId by remember(state.accounts) { mutableStateOf(state.accounts.first().id) }
    var toId by remember(state.accounts) { mutableStateOf(state.accounts.getOrElse(1) { state.accounts.first() }.id) }
    var digits by remember { mutableStateOf("") }
    val amount = digits.toLongOrNull() ?: 0L

    Text(text = "DARI REKENING", style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        state.accounts.forEach { acc ->
            SelectableChip(
                label = "${acc.shortName} · ${MoneyCalculator.formatMoney(acc.balance, sym)}",
                selected = acc.id == fromId,
                onClick = {
                    fromId = acc.id
                    if (toId == fromId) {
                        toId = state.accounts.firstOrNull { it.id != fromId }?.id ?: toId
                    }
                }
            )
        }
    }

    Spacer(Modifier.height(10.dp))
    Text(text = "KE REKENING", style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        state.accounts.forEach { acc ->
            SelectableChip(
                label = "${acc.shortName} · ${MoneyCalculator.formatMoney(acc.balance, sym)}",
                selected = acc.id == toId,
                onClick = {
                    toId = acc.id
                    if (fromId == toId) {
                        fromId = state.accounts.firstOrNull { it.id != toId }?.id ?: fromId
                    }
                }
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    MoneyAmountField(
        label = "Nominal Transfer",
        digits = digits,
        onDigitsChange = { digits = it },
        currencySymbol = sym
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(100_000L, 250_000L, 500_000L, 1_000_000L).forEach { preset ->
            SelectableChip(
                label = MoneyCalculator.formatCompact(preset),
                selected = amount == preset,
                onClick = { digits = preset.toString() }
            )
        }
    }

    Spacer(Modifier.height(14.dp))
    PrimaryActionButton(
        text = "Pindahkan Saldo",
        enabled = amount > 0L && fromId != toId,
        onClick = { onTransfer(fromId, toId, amount) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun AddOrEditAccountSheet(
    editing: Account?,
    currencySymbol: String,
    onSave: (String, String, String, AccountKind, Long) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var kind by remember(editing) { mutableStateOf(editing?.kind ?: AccountKind.BANK) }
    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var shortName by remember(editing) { mutableStateOf(editing?.shortName ?: "") }
    var shortNameEdited by remember(editing) { mutableStateOf(editing != null) }
    var hint by remember(editing) { mutableStateOf(editing?.hint ?: "") }
    var balanceDigits by remember(editing) { mutableStateOf(editing?.balance?.toString() ?: "0") }
    var confirmDelete by remember { mutableStateOf(false) }

    SheetHeader(
        title = if (editing == null) "Tambah Rekening / Dompet" else "Ubah Rekening",
        subtitle = "Nama bank, e-wallet, atau kas bebas diatur sendiri",
        onClose = onClose
    )

    SegmentedToggleRow(
        options = AccountKind.entries.map { it.label },
        selectedIndex = AccountKind.entries.indexOf(kind),
        onSelect = { idx -> kind = AccountKind.entries[idx] },
        modifier = Modifier.fillMaxWidth()
    )

    if (editing == null) {
        Spacer(Modifier.height(8.dp))
        val quickNames = when (kind) {
            AccountKind.BANK -> listOf("BCA", "Mandiri", "BRI", "BNI", "SeaBank", "Jago", "BSI")
            AccountKind.EWALLET -> listOf("GoPay", "OVO", "DANA", "ShopeePay", "LinkAja")
            AccountKind.CASH -> listOf("Dompet Tunai", "Brankas", "Kas Harian")
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickNames.forEach { preset ->
                SelectableChip(
                    label = preset,
                    selected = name == preset,
                    onClick = {
                        name = preset
                        if (!shortNameEdited) shortName = preset.take(10)
                    }
                )
            }
        }
    }

    Spacer(Modifier.height(10.dp))
    OutlinedTextField(
        value = name,
        onValueChange = {
            if (it.length <= 36) {
                name = it
                if (!shortNameEdited) {
                    shortName = it.trim().substringBefore(" ").ifEmpty { it.trim() }.take(10)
                }
            }
        },
        label = { Text("Nama Rekening / Bank / Dompet") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = outlinedFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = shortName,
            onValueChange = {
                if (it.length <= 10) {
                    shortNameEdited = true
                    shortName = it
                }
            },
            label = { Text("Label Tab") },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = outlinedFieldColors(),
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = hint,
            onValueChange = { if (it.length <= 16) hint = it },
            label = { Text("Info Singkat (opsional)") },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = outlinedFieldColors(),
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(8.dp))
    MoneyAmountField(
        label = if (editing == null) "Saldo Awal" else "Saldo Terkini",
        digits = balanceDigits,
        onDigitsChange = { balanceDigits = it },
        currencySymbol = currencySymbol,
        allowZero = true
    )

    Spacer(Modifier.height(14.dp))
    PrimaryActionButton(
        text = if (editing == null) "Simpan Rekening" else "Simpan Perubahan",
        enabled = name.trim().isNotEmpty(),
        onClick = {
            val bal = balanceDigits.toLongOrNull() ?: 0L
            onSave(name, shortName, hint, kind, bal)
        },
        modifier = Modifier.fillMaxWidth()
    )

    if (editing != null) {
        Spacer(Modifier.height(8.dp))
        if (!confirmDelete) {
            DangerButton(
                text = "Hapus Rekening Ini",
                onClick = { confirmDelete = true },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryActionButton(
                    text = "Batal",
                    onClick = { confirmDelete = false },
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                )
                DangerButton(
                    text = "Ya, Hapus Rekening",
                    onClick = onDelete,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ManageCategoriesSheet(
    state: MoneyTrackerUiState,
    onAdd: (Boolean) -> Unit,
    onEdit: (CategoryItem) -> Unit,
    onDelete: (CategoryItem) -> Unit,
    onAddStarter: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var showIncome by remember { mutableStateOf(false) }
    val list = state.categories.filter { it.isIncome == showIncome }

    SheetHeader(
        title = "Kelola Kategori & Anggaran",
        subtitle = "Tambah, ubah ikon, atau atur pagu pengeluaran sendiri",
        onClose = onClose
    )

    SegmentedToggleRow(
        options = listOf("Pengeluaran", "Pemasukan"),
        selectedIndex = if (showIncome) 1 else 0,
        onSelect = { showIncome = (it == 1) },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(10.dp))

    if (state.categories.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.surfaceLow)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Belum ada kategori", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                Text(
                    text = "Buat kategori kustom sesuai kebutuhan Anda, atau isi cepat 5 kategori dasar jika ingin langsung mulai.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryActionButton(
                        text = "Isi 5 Kategori Dasar",
                        onClick = onAddStarter,
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                    )
                    PrimaryActionButton(
                        text = "+ Buat Sendiri",
                        onClick = { onAdd(showIncome) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        return
    }

    if (list.isEmpty()) {
        Text(
            text = if (showIncome) "Belum ada kategori pemasukan." else "Belum ada kategori pengeluaran.",
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 12.dp)
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.surfaceLow)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            list.forEachIndexed { idx, cat ->
                if (idx > 0) HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEdit(cat) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(c.icoBg)
                            .border(1.dp, c.outlineVariant, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        CategoryVector(iconKey = cat.iconKey, modifier = Modifier.size(18.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cat.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = c.onSurface)
                        Text(
                            text = if (cat.isIncome) {
                                "Kategori pemasukan"
                            } else if (cat.budgetCap > 0L) {
                                "Pagu ${MoneyCalculator.formatMoney(cat.budgetCap, state.currencySymbol)}"
                            } else {
                                "Tanpa pagu batas"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Ubah",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = c.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onEdit(cat) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                    Text(
                        text = "Hapus",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = c.error,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onDelete(cat) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    PrimaryActionButton(
        text = if (showIncome) "+ Tambah Kategori Pemasukan" else "+ Tambah Kategori Pengeluaran",
        onClick = { onAdd(showIncome) },
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddOrEditCategorySheet(
    sheet: ActiveSheet.AddOrEditCategory,
    currencySymbol: String,
    onSave: (String, Boolean, CategoryIconKey, Long) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val editing = sheet.editing
    var isIncome by remember(sheet) { mutableStateOf(editing?.isIncome ?: sheet.defaultIncome) }
    var name by remember(sheet) { mutableStateOf(editing?.name ?: "") }
    var iconKey by remember(sheet) {
        mutableStateOf(
            editing?.iconKey?.takeIf { it != CategoryIconKey.TRANSFER }
                ?: if (sheet.defaultIncome) CategoryIconKey.GAJI else CategoryIconKey.MAKAN
        )
    }
    var budgetDigits by remember(sheet) { mutableStateOf(editing?.budgetCap?.toString() ?: "0") }

    SheetHeader(
        title = if (editing == null) "Buat Kategori Baru" else "Ubah Kategori",
        subtitle = "Pilih nama, ikon, dan batas anggaran opsional",
        onClose = onClose
    )

    SegmentedToggleRow(
        options = listOf("Pengeluaran", "Pemasukan"),
        selectedIndex = if (isIncome) 1 else 0,
        onSelect = { isIncome = (it == 1) },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(10.dp))
    OutlinedTextField(
        value = name,
        onValueChange = { if (it.length <= 28) name = it },
        label = { Text("Nama Kategori") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = outlinedFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(10.dp))
    Text(text = "PILIH IKON", style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CategoryIconKey.selectable.forEach { key ->
            val selected = key == iconKey
            Column(
                modifier = Modifier
                    .width(72.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) c.primaryContainer else c.surfaceLow)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) c.primary else c.outlineVariant,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { iconKey = key }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CategoryVector(iconKey = key, modifier = Modifier.size(20.dp))
                Text(
                    text = key.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = c.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    if (!isIncome) {
        Spacer(Modifier.height(10.dp))
        MoneyAmountField(
            label = "Pagu Anggaran Siklus (0 = tanpa batas)",
            digits = budgetDigits,
            onDigitsChange = { budgetDigits = it },
            currencySymbol = currencySymbol,
            allowZero = true
        )
    }

    Spacer(Modifier.height(14.dp))
    PrimaryActionButton(
        text = if (editing == null) "Simpan Kategori" else "Simpan Perubahan",
        enabled = name.trim().isNotEmpty(),
        onClick = {
            val cap = if (isIncome) 0L else (budgetDigits.toLongOrNull() ?: 0L)
            onSave(name, isIncome, iconKey, cap)
        },
        modifier = Modifier.fillMaxWidth()
    )

    if (editing != null) {
        Spacer(Modifier.height(8.dp))
        DangerButton(
            text = "Hapus Kategori",
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun EditBudgetSheet(
    envelope: BudgetEnvelope,
    currencySymbol: String,
    onSave: (Long) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var digits by remember(envelope.category.id) { mutableStateOf(envelope.capAmount.toString()) }
    val cap = digits.toLongOrNull() ?: 0L

    SheetHeader(
        title = "Pagu ${envelope.category.name}",
        subtitle = "Terpakai siklus ini: ${MoneyCalculator.formatMoney(envelope.spentAmount, currencySymbol)}",
        onClose = onClose
    )

    MoneyAmountField(
        label = "Batas Anggaran per Siklus (0 = tanpa batas)",
        digits = digits,
        onDigitsChange = { digits = it },
        currencySymbol = currencySymbol,
        allowZero = true
    )

    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        SelectableChip(
            label = "Tanpa Batas",
            selected = cap == 0L,
            onClick = { digits = "0" }
        )
        SelectableChip(
            label = "-100rb",
            selected = false,
            onClick = { digits = (cap - 100_000L).coerceAtLeast(0L).toString() }
        )
        SelectableChip(
            label = "+100rb",
            selected = false,
            onClick = { digits = (cap + 100_000L).toString() }
        )
        SelectableChip(
            label = "+500rb",
            selected = false,
            onClick = { digits = (cap + 500_000L).toString() }
        )
    }

    Spacer(Modifier.height(14.dp))
    PrimaryActionButton(
        text = "Simpan Pagu Anggaran",
        onClick = { onSave(cap) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun AddOrEditGoalSheet(
    editing: SavingsGoal?,
    currencySymbol: String,
    onSave: (String, Long, Long, String) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var targetDigits by remember(editing) { mutableStateOf(editing?.targetAmount?.toString() ?: "") }
    var savedDigits by remember(editing) { mutableStateOf(editing?.savedAmount?.toString() ?: "0") }
    var eta by remember(editing) { mutableStateOf(editing?.etaLabel ?: "") }

    SheetHeader(
        title = if (editing == null) "Tambah Target Tabungan" else "Ubah Target Tabungan",
        subtitle = "Atur target dana impian atau dana darurat Anda",
        onClose = onClose
    )

    OutlinedTextField(
        value = name,
        onValueChange = { if (it.length <= 36) name = it },
        label = { Text("Nama Target (misal: Dana Darurat)") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = outlinedFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    MoneyAmountField(
        label = "Nominal Target",
        digits = targetDigits,
        onDigitsChange = { targetDigits = it },
        currencySymbol = currencySymbol
    )
    Spacer(Modifier.height(8.dp))
    MoneyAmountField(
        label = "Dana Terkumpul Saat Ini",
        digits = savedDigits,
        onDigitsChange = { savedDigits = it },
        currencySymbol = currencySymbol,
        allowZero = true
    )
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = eta,
        onValueChange = { if (it.length <= 24) eta = it },
        label = { Text("Target Waktu / Catatan (opsional)") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = outlinedFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(14.dp))
    val targetVal = targetDigits.toLongOrNull() ?: 0L
    val savedVal = savedDigits.toLongOrNull() ?: 0L
    PrimaryActionButton(
        text = if (editing == null) "Simpan Target" else "Simpan Perubahan",
        enabled = name.trim().isNotEmpty() && targetVal > 0L,
        onClick = { onSave(name, targetVal, savedVal, eta) },
        modifier = Modifier.fillMaxWidth()
    )

    if (editing != null) {
        Spacer(Modifier.height(8.dp))
        DangerButton(
            text = "Hapus Target",
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TopUpGoalSheet(
    goal: SavingsGoal,
    state: MoneyTrackerUiState,
    onTopUp: (String, Long) -> Unit,
    onAddAccount: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val remaining = (goal.targetAmount - goal.savedAmount).coerceAtLeast(0L)

    SheetHeader(
        title = "Sisihkan ke ${goal.name}",
        subtitle = "Terkumpul ${MoneyCalculator.formatMoney(goal.savedAmount, sym)} / ${MoneyCalculator.formatMoney(goal.targetAmount, sym)}",
        onClose = onClose
    )

    if (state.accounts.isEmpty()) {
        Text(
            text = "Tambahkan rekening terlebih dahulu agar saldo dapat disisihkan ke target.",
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        PrimaryActionButton(text = "Tambah Rekening", onClick = onAddAccount, modifier = Modifier.fillMaxWidth())
        return
    }

    var selectedAccountId by remember(state.accounts) { mutableStateOf(state.accounts.first().id) }
    var digits by remember(goal.id) { mutableStateOf("") }

    Text(text = "AMBIL DARI REKENING", style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        state.accounts.forEach { acc ->
            SelectableChip(
                label = "${acc.shortName} · ${MoneyCalculator.formatCompact(acc.balance)}",
                selected = acc.id == selectedAccountId,
                onClick = { selectedAccountId = acc.id }
            )
        }
    }

    Spacer(Modifier.height(10.dp))
    MoneyAmountField(
        label = "Nominal Setoran",
        digits = digits,
        onDigitsChange = { digits = it },
        currencySymbol = sym
    )
    if (remaining > 0L) {
        Spacer(Modifier.height(6.dp))
        SelectableChip(
            label = "Lunasi Sisa (${MoneyCalculator.formatMoney(remaining, sym)})",
            selected = (digits.toLongOrNull() ?: 0L) == remaining,
            onClick = { digits = remaining.toString() }
        )
    }

    Spacer(Modifier.height(14.dp))
    val amount = digits.toLongOrNull() ?: 0L
    PrimaryActionButton(
        text = "Setor ke Target",
        enabled = amount > 0L,
        onClick = { onTopUp(selectedAccountId, amount) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun RecurringBillsSheet(
    state: MoneyTrackerUiState,
    onAddBill: () -> Unit,
    onEditBill: (RecurringBill) -> Unit,
    onPayBill: (RecurringBill, String?) -> Unit,
    onResetAll: () -> Unit,
    onDeleteBill: (RecurringBill) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    SheetHeader(
        title = "Tagihan Berulang",
        subtitle = "Catat tagihan rutin bulanan agar pembayaran terjaga",
        onClose = onClose
    )

    if (state.recurringBills.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.surfaceLow)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Belum ada daftar tagihan", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                Text(
                    text = "Tambahkan tagihan listrik, internet, cicilan, atau langganan Anda di sini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.recurringBills.forEach { bill ->
                val accName = state.accountsById[bill.accountId]?.shortName ?: "Rekening belum dipilih"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.surfaceLow)
                        .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                        .clickable { onEditBill(bill) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bill.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = c.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${bill.dueLabel} · $accName · ${MoneyCalculator.formatMoney(bill.amount, sym)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = c.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (bill.paid) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(c.incomeContainer)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Terbayar", style = MaterialTheme.typography.labelMedium, color = c.onIncomeContainer, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        SecondaryActionButton(
                            text = "Bayar",
                            onClick = {
                                val fallbackAcc = state.accountsById[bill.accountId]?.id ?: state.accounts.firstOrNull()?.id
                                onPayBill(bill, fallbackAcc)
                            }
                        )
                    }
                    Text(
                        text = "Hapus",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.error,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onDeleteBill(bill) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.recurringBills.any { it.paid }) {
            SecondaryActionButton(
                text = "Reset Siklus",
                onClick = onResetAll,
                modifier = Modifier.weight(1f).heightIn(min = 46.dp)
            )
        }
        PrimaryActionButton(
            text = "+ Tambah Tagihan",
            onClick = onAddBill,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AddOrEditBillSheet(
    editing: RecurringBill?,
    state: MoneyTrackerUiState,
    onSave: (String, String, Long, String) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
    var dueLabel by remember(editing) { mutableStateOf(editing?.dueLabel ?: "") }
    var digits by remember(editing) { mutableStateOf(editing?.amount?.toString() ?: "") }
    var accountId by remember(editing, state.accounts) {
        val current = editing?.accountId?.takeIf { id -> state.accounts.any { it.id == id } }
        mutableStateOf(current ?: state.accounts.firstOrNull()?.id.orEmpty())
    }

    SheetHeader(
        title = if (editing == null) "Tambah Tagihan Rutin" else "Ubah Tagihan",
        onClose = onClose
    )

    OutlinedTextField(
        value = title,
        onValueChange = { if (it.length <= 36) title = it },
        label = { Text("Nama Tagihan (misal: Listrik, WiFi)") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = outlinedFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = dueLabel,
        onValueChange = { if (it.length <= 24) dueLabel = it },
        label = { Text("Jatuh Tempo (misal: Tgl 15)") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = outlinedFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    MoneyAmountField(
        label = "Nominal Tagihan",
        digits = digits,
        onDigitsChange = { digits = it },
        currencySymbol = state.currencySymbol
    )

    if (state.accounts.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        Text(text = "REKENING PEMBAYAR", style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            state.accounts.forEach { acc ->
                SelectableChip(
                    label = acc.shortName,
                    selected = acc.id == accountId,
                    onClick = { accountId = acc.id }
                )
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    val amount = digits.toLongOrNull() ?: 0L
    PrimaryActionButton(
        text = if (editing == null) "Simpan Tagihan" else "Simpan Perubahan",
        enabled = title.trim().isNotEmpty() && amount > 0L,
        onClick = { onSave(title, dueLabel, amount, accountId) },
        modifier = Modifier.fillMaxWidth()
    )
    if (editing != null) {
        Spacer(Modifier.height(8.dp))
        DangerButton(text = "Hapus Tagihan", onClick = onDelete, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun DebtsSheet(
    state: MoneyTrackerUiState,
    onAddDebt: () -> Unit,
    onEditDebt: (DebtRecord) -> Unit,
    onSettleDebt: (DebtRecord) -> Unit,
    onDeleteDebt: (DebtRecord) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    SheetHeader(
        title = "Hutang & Piutang",
        subtitle = "Pantau pinjaman dan dana yang harus diterima",
        onClose = onClose
    )

    if (state.debts.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.surfaceLow)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Belum ada catatan hutang/piutang", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                Text(
                    text = "Catat pinjaman pribadi atau tagihan teman agar tidak terlewat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.debts.forEach { debt ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.surfaceLow)
                        .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                        .clickable { onEditDebt(debt) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = debt.personName,
                            style = MaterialTheme.typography.titleSmall,
                            color = c.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val typeLabel = if (debt.isReceivable) "Piutang" else "Hutang"
                        val notePart = if (debt.note.isNotBlank()) " · ${debt.note}" else ""
                        Text(
                            text = "$typeLabel · ${MoneyCalculator.formatMoney(debt.amount, sym)}$notePart",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = if (debt.isReceivable) c.income else c.error,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    SecondaryActionButton(
                        text = if (debt.settled) "Lunas" else "Tandai Lunas",
                        onClick = { onSettleDebt(debt) }
                    )
                    Text(
                        text = "Hapus",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.error,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onDeleteDebt(debt) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    PrimaryActionButton(
        text = "+ Tambah Catatan",
        onClick = onAddDebt,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun AddOrEditDebtSheet(
    editing: DebtRecord?,
    currencySymbol: String,
    onSave: (String, String, Boolean, Long) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    var personName by remember(editing) { mutableStateOf(editing?.personName ?: "") }
    var note by remember(editing) { mutableStateOf(editing?.note ?: "") }
    var isReceivable by remember(editing) { mutableStateOf(editing?.isReceivable ?: true) }
    var digits by remember(editing) { mutableStateOf(editing?.amount?.toString() ?: "") }

    SheetHeader(
        title = if (editing == null) "Tambah Hutang / Piutang" else "Ubah Catatan",
        onClose = onClose
    )

    SegmentedToggleRow(
        options = listOf("Piutang (Masuk)", "Hutang (Keluar)"),
        selectedIndex = if (isReceivable) 0 else 1,
        onSelect = { isReceivable = (it == 0) },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(10.dp))
    OutlinedTextField(
        value = personName,
        onValueChange = { if (it.length <= 36) personName = it },
        label = { Text("Nama Orang / Pihak") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = outlinedFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    MoneyAmountField(
        label = "Nominal",
        digits = digits,
        onDigitsChange = { digits = it },
        currencySymbol = currencySymbol
    )
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = note,
        onValueChange = { if (it.length <= 48) note = it },
        label = { Text("Keterangan (opsional)") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = outlinedFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(14.dp))
    val amount = digits.toLongOrNull() ?: 0L
    PrimaryActionButton(
        text = if (editing == null) "Simpan Catatan" else "Simpan Perubahan",
        enabled = personName.trim().isNotEmpty() && amount > 0L,
        onClick = { onSave(personName, note, isReceivable, amount) },
        modifier = Modifier.fillMaxWidth()
    )
    if (editing != null) {
        Spacer(Modifier.height(8.dp))
        DangerButton(text = "Hapus Catatan", onClick = onDelete, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun EditProfileSheet(
    currentName: String,
    currentSubtitle: String,
    onSave: (String, String) -> Unit,
    onClose: () -> Unit
) {
    var displayName by remember(currentName) { mutableStateOf(currentName) }
    var subtitle by remember(currentSubtitle) { mutableStateOf(currentSubtitle) }

    SheetHeader(
        title = "Ubah Profil & Buku Kas",
        subtitle = "Ditampilkan pada header utama dan halaman akun",
        onClose = onClose
    )

    OutlinedTextField(
        value = displayName,
        onValueChange = { if (it.length <= 28) displayName = it },
        label = { Text("Nama Pengguna") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = outlinedFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        value = subtitle,
        onValueChange = { if (it.length <= 28) subtitle = it },
        label = { Text("Nama Buku Kas (misal: Kas Pribadi, Kas Usaha)") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = outlinedFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(14.dp))
    PrimaryActionButton(
        text = "Simpan Profil",
        onClick = { onSave(displayName, subtitle) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PickCycleDaySheet(
    currentDay: Int,
    onSelect: (Int) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    SheetHeader(
        title = "Tanggal Awal Siklus",
        subtitle = "Pilih tanggal mulai pencatatan bulanan (1 - 28)",
        onClose = onClose
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (week in 0 until 4) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (col in 1..7) {
                    val day = week * 7 + col
                    val selected = day == currentDay
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) c.primary else c.surfaceLow)
                            .border(1.dp, if (selected) c.primary else c.outlineVariant, RoundedCornerShape(9.dp))
                            .clickable { onSelect(day) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day.toString(),
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) c.onPrimary else c.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditCurrencySheet(
    currentSymbol: String,
    onSave: (String) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var symbol by remember(currentSymbol) { mutableStateOf(currentSymbol) }
    val presets = listOf("Rp", "IDR", "$", "S$", "RM", "€")

    SheetHeader(
        title = "Simbol Mata Uang",
        subtitle = "Tampil di seluruh ringkasan saldo & riwayat",
        onClose = onClose
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        presets.forEach { preset ->
            SelectableChip(
                label = preset,
                selected = symbol == preset,
                onClick = { symbol = preset }
            )
        }
    }
    Spacer(Modifier.height(10.dp))
    OutlinedTextField(
        value = symbol,
        onValueChange = { if (it.length <= 6) symbol = it },
        label = { Text("Simbol Kustom") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = outlinedFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Pratinjau: ${MoneyCalculator.formatMoney(1_250_000L, symbol)}",
        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
        color = c.onSurfaceVariant
    )
    Spacer(Modifier.height(14.dp))
    PrimaryActionButton(
        text = "Terapkan Mata Uang",
        enabled = symbol.trim().isNotEmpty(),
        onClick = { onSave(symbol) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ConfirmResetDataSheet(
    onConfirm: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    SheetHeader(
        title = "Kosongkan Seluruh Data?",
        subtitle = "Semua data keuangan di perangkat akan dihapus permanen",
        onClose = onClose
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.errorContainer)
            .padding(14.dp)
    ) {
        Text(
            text = "Rekening, kategori, riwayat transaksi, target tabungan, tagihan berulang, serta catatan hutang/piutang akan dikosongkan. Preferensi tema & mata uang tetap tersimpan.",
            style = MaterialTheme.typography.bodySmall,
            color = c.onErrorContainer
        )
    }

    Spacer(Modifier.height(14.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SecondaryActionButton(
            text = "Batal",
            onClick = onClose,
            modifier = Modifier.weight(1f).heightIn(min = 46.dp)
        )
        DangerButton(
            text = "Kosongkan Data",
            onClick = onConfirm,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CsvExportSheet(
    state: MoneyTrackerUiState,
    onShare: () -> Unit,
    onClose: () -> Unit
) {
    SheetHeader(
        title = "Ekspor Laporan CSV",
        subtitle = "${state.allTransactions.size} transaksi siap diekspor ke spreadsheet",
        onClose = onClose
    )
    DetailRow(label = "Cakupan", value = "Seluruh riwayat transaksi tersimpan")
    DetailRow(label = "Kolom", value = "tanggal, waktu, jenis, kategori, rekening, keterangan, nominal")
    Spacer(Modifier.height(14.dp))
    PrimaryActionButton(
        text = if (state.allTransactions.isEmpty()) "Belum Ada Data untuk Diekspor" else "Ekspor & Bagikan CSV",
        enabled = state.allTransactions.isNotEmpty(),
        onClick = onShare,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun MoneyAmountField(
    label: String,
    digits: String,
    onDigitsChange: (String) -> Unit,
    currencySymbol: String,
    allowZero: Boolean = false
) {
    val c = MoneyTheme.colors
    val parsed = digits.toLongOrNull() ?: 0L
    Column {
        OutlinedTextField(
            value = digits,
            onValueChange = { input ->
                val filtered = input.filter { it.isDigit() }.take(12)
                onDigitsChange(filtered)
            },
            label = { Text(label) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(10.dp),
            colors = outlinedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (!allowZero && parsed == 0L) {
                "Masukkan angka nominal"
            } else {
                "= ${MoneyCalculator.formatMoney(parsed, currencySymbol)}"
            },
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = c.onSurfaceVariant
        )
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    Box(
        modifier = Modifier
            .heightIn(min = 34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) c.primary else c.surfaceLow)
            .border(1.dp, if (selected) c.primary else c.outlineVariant, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = if (selected) c.onPrimary else c.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, c.error.copy(alpha = 0.45f)),
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
            containerColor = c.errorContainer,
            contentColor = c.onErrorContainer
        ),
        modifier = modifier.heightIn(min = 46.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = c.onSurface,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

@Composable
private fun outlinedFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MoneyTheme.colors.primary,
    unfocusedBorderColor = MoneyTheme.colors.outlineVariant,
    focusedLabelColor = MoneyTheme.colors.primary,
    unfocusedLabelColor = MoneyTheme.colors.onSurfaceVariant,
    focusedTextColor = MoneyTheme.colors.onSurface,
    unfocusedTextColor = MoneyTheme.colors.onSurface,
    cursorColor = MoneyTheme.colors.primary
)
