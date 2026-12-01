package com.servvo.moneytracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.servvo.moneytracker.data.ActionResult
import com.servvo.moneytracker.data.MoneyRepository
import com.servvo.moneytracker.data.local.UserPrefs
import com.servvo.moneytracker.domain.Account
import com.servvo.moneytracker.domain.AccountKind
import com.servvo.moneytracker.domain.AppPalette
import com.servvo.moneytracker.domain.BudgetEnvelope
import com.servvo.moneytracker.domain.CategoryIconKey
import com.servvo.moneytracker.domain.CategoryItem
import com.servvo.moneytracker.domain.ChartPoint
import com.servvo.moneytracker.domain.CyclePeriod
import com.servvo.moneytracker.domain.CycleStats
import com.servvo.moneytracker.domain.DebtRecord
import com.servvo.moneytracker.domain.MainTab
import com.servvo.moneytracker.domain.MoneyCalculator
import com.servvo.moneytracker.domain.RecurringBill
import com.servvo.moneytracker.domain.SavingsGoal
import com.servvo.moneytracker.domain.ThemePreference
import com.servvo.moneytracker.domain.TransactionRecord
import com.servvo.moneytracker.domain.TxType
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class RiwayatTypeFilter(val label: String) {
    SEMUA("Semua"),
    KELUAR("Keluar"),
    MASUK("Masuk")
}

enum class ChartPeriodMode(val label: String) {
    SEVEN_DAYS("7H"),
    SIX_CYCLES("6B")
}

sealed interface ActiveSheet {
    data class AddOrEditTransaction(
        val initialType: TxType = TxType.EXPENSE,
        val editing: TransactionRecord? = null
    ) : ActiveSheet

    data class TransactionDetail(val tx: TransactionRecord) : ActiveSheet
    data object Transfer : ActiveSheet
    data class AddOrEditAccount(val editing: Account? = null) : ActiveSheet
    data object ManageCategories : ActiveSheet
    data class AddOrEditCategory(
        val editing: CategoryItem? = null,
        val defaultIncome: Boolean = false,
        val returnToManage: Boolean = true
    ) : ActiveSheet
    data class EditBudget(val envelope: BudgetEnvelope) : ActiveSheet
    data class AddOrEditGoal(val editing: SavingsGoal? = null) : ActiveSheet
    data class TopUpGoal(val goal: SavingsGoal) : ActiveSheet
    data object RecurringBills : ActiveSheet
    data class AddOrEditBill(val editing: RecurringBill? = null) : ActiveSheet
    data object Debts : ActiveSheet
    data class AddOrEditDebt(val editing: DebtRecord? = null) : ActiveSheet
    data object EditProfile : ActiveSheet
    data object PickCycleDay : ActiveSheet
    data object EditCurrency : ActiveSheet
    data object ConfirmResetData : ActiveSheet
    data object CsvExport : ActiveSheet
}

sealed interface UiEvent {
    data class ShowMessage(val message: String, val undoTx: TransactionRecord? = null) : UiEvent
    data class ShareCsv(val csvContent: String) : UiEvent
}

data class MoneyTrackerUiState(
    val isReady: Boolean = false,
    val activeTab: MainTab = MainTab.BERANDA,
    val displayName: String = "Pengguna",
    val ledgerSubtitle: String = "Kas Pribadi",
    val currencySymbol: String = "Rp",
    val palette: AppPalette = AppPalette.ONYX,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val cycleStartDay: Int = 1,
    val hideAmounts: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val showQuickActionsOnHome: Boolean = true,
    val showBudgetOnHome: Boolean = true,
    val accounts: List<Account> = emptyList(),
    val categories: List<CategoryItem> = emptyList(),
    val selectedPocketId: String = "semua",
    val activeCycle: CyclePeriod = MoneyCalculator.computeCyclePeriod(LocalDate.now(), 1, 0),
    val currentCycleStats: CycleStats = CycleStats(emptyList(), 0L, 0L, 0L, 0L, 1, 0L, emptyList()),
    val viewedCycleStats: CycleStats = CycleStats(emptyList(), 0L, 0L, 0L, 0L, 1, 0L, emptyList()),
    val cycleOffset: Int = 0,
    val allTransactions: List<TransactionRecord> = emptyList(),
    val filteredRiwayatGroups: List<Pair<String, List<TransactionRecord>>> = emptyList(),
    val riwayatQuery: String = "",
    val riwayatTypeFilter: RiwayatTypeFilter = RiwayatTypeFilter.SEMUA,
    val riwayatAccountFilter: String = "semua",
    val chartPeriodMode: ChartPeriodMode = ChartPeriodMode.SEVEN_DAYS,
    val chartSeries: List<ChartPoint> = emptyList(),
    val selectedChartIndex: Int = 6,
    val goals: List<SavingsGoal> = emptyList(),
    val recurringBills: List<RecurringBill> = emptyList(),
    val debts: List<DebtRecord> = emptyList(),
    val activeSheet: ActiveSheet? = null
) {
    val totalCashBalance: Long get() = accounts.sumOf { it.balance }
    val unpaidBillsCount: Int get() = recurringBills.count { !it.paid }
    val accountsById: Map<String, Account> get() = accounts.associateBy { it.id }
    val categoriesById: Map<String, CategoryItem> get() = categories.associateBy { it.id }
}

private data class LocalNavState(
    val activeTab: MainTab = MainTab.BERANDA,
    val selectedPocketId: String = "semua",
    val cycleOffset: Int = 0,
    val riwayatQuery: String = "",
    val riwayatTypeFilter: RiwayatTypeFilter = RiwayatTypeFilter.SEMUA,
    val riwayatAccountFilter: String = "semua",
    val chartPeriodMode: ChartPeriodMode = ChartPeriodMode.SEVEN_DAYS,
    val selectedChartIndex: Int = 6,
    val activeSheet: ActiveSheet? = null
)

private data class DbSnapshot(
    val accounts: List<Account>,
    val categories: List<CategoryItem>,
    val transactions: List<TransactionRecord>,
    val goals: List<SavingsGoal>,
    val bills: List<RecurringBill>,
    val debts: List<DebtRecord>
)

class MoneyTrackerViewModel(
    private val repository: MoneyRepository
) : ViewModel() {

    private val localState = MutableStateFlow(LocalNavState())
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val dbSnapshotFlow = combine(
        repository.accounts,
        repository.categories,
        repository.transactions,
        repository.goals,
        repository.recurringBills
    ) { accounts, categories, txs, goals, bills ->
        DbSnapshot(accounts, categories, txs, goals, bills, emptyList())
    }.combine(repository.debts) { snap, debts ->
        snap.copy(debts = debts)
    }

    val uiState: StateFlow<MoneyTrackerUiState> = combine(
        localState,
        repository.userPrefs,
        dbSnapshotFlow
    ) { local: LocalNavState, prefs: UserPrefs, db: DbSnapshot ->
        val today = LocalDate.now()
        val currentCycle = MoneyCalculator.computeCyclePeriod(today, prefs.cycleStartDay, 0)
        val viewedCycle = MoneyCalculator.computeCyclePeriod(today, prefs.cycleStartDay, local.cycleOffset)

        val currentStats = MoneyCalculator.computeCycleStats(
            allTransactions = db.transactions,
            categories = db.categories,
            cycle = currentCycle,
            today = today
        )
        val viewedStats = MoneyCalculator.computeCycleStats(
            allTransactions = db.transactions,
            categories = db.categories,
            cycle = viewedCycle,
            today = today
        )

        val validPocket = if (local.selectedPocketId == "semua" || db.accounts.any { it.id == local.selectedPocketId }) {
            local.selectedPocketId
        } else {
            "semua"
        }

        val query = local.riwayatQuery.trim().lowercase()
        val filteredRiwayat = viewedStats.cycleTransactions.filter { tx ->
            val matchAccount = local.riwayatAccountFilter == "semua" ||
                tx.accountId == local.riwayatAccountFilter ||
                tx.toAccountId == local.riwayatAccountFilter
            val matchType = when (local.riwayatTypeFilter) {
                RiwayatTypeFilter.SEMUA -> true
                RiwayatTypeFilter.KELUAR -> tx.type == TxType.EXPENSE
                RiwayatTypeFilter.MASUK -> tx.type == TxType.INCOME
            }
            val matchQuery = query.isEmpty() ||
                tx.title.lowercase().contains(query) ||
                tx.categoryName.lowercase().contains(query)
            matchAccount && matchType && matchQuery
        }

        val grouped = filteredRiwayat
            .groupBy { MoneyCalculator.toLocalDate(it.occurredAtMillis) }
            .entries
            .sortedByDescending { it.key }
            .map { (date, items) ->
                MoneyCalculator.formatDateGroupLabel(date, today) to items
            }

        val chartSeries = when (local.chartPeriodMode) {
            ChartPeriodMode.SEVEN_DAYS -> MoneyCalculator.buildDailySeries(db.transactions, today, 7)
            ChartPeriodMode.SIX_CYCLES -> MoneyCalculator.buildCycleSeries(db.transactions, today, prefs.cycleStartDay, 6)
        }
        val safeBarIdx = local.selectedChartIndex.coerceIn(0, (chartSeries.size - 1).coerceAtLeast(0))

        MoneyTrackerUiState(
            isReady = true,
            activeTab = local.activeTab,
            displayName = prefs.displayName,
            ledgerSubtitle = prefs.ledgerSubtitle,
            currencySymbol = prefs.currencySymbol,
            palette = prefs.palette,
            themePreference = prefs.themePreference,
            cycleStartDay = prefs.cycleStartDay,
            hideAmounts = prefs.hideAmounts,
            biometricLockEnabled = prefs.biometricLockEnabled,
            showQuickActionsOnHome = prefs.showQuickActionsOnHome,
            showBudgetOnHome = prefs.showBudgetOnHome,
            accounts = db.accounts,
            categories = db.categories,
            selectedPocketId = validPocket,
            activeCycle = viewedCycle,
            currentCycleStats = currentStats,
            viewedCycleStats = viewedStats,
            cycleOffset = local.cycleOffset,
            allTransactions = db.transactions,
            filteredRiwayatGroups = grouped,
            riwayatQuery = local.riwayatQuery,
            riwayatTypeFilter = local.riwayatTypeFilter,
            riwayatAccountFilter = local.riwayatAccountFilter,
            chartPeriodMode = local.chartPeriodMode,
            chartSeries = chartSeries,
            selectedChartIndex = safeBarIdx,
            goals = db.goals,
            recurringBills = db.bills,
            debts = db.debts,
            activeSheet = local.activeSheet
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MoneyTrackerUiState()
    )

    fun selectTab(tab: MainTab) { localState.value = localState.value.copy(activeTab = tab) }
    fun selectPocket(pocketId: String) { localState.value = localState.value.copy(selectedPocketId = pocketId) }
    fun stepCycle(delta: Int) {
        val next = (localState.value.cycleOffset + delta).coerceIn(-11, 0)
        localState.value = localState.value.copy(cycleOffset = next)
    }
    fun updateRiwayatQuery(query: String) { localState.value = localState.value.copy(riwayatQuery = query) }
    fun selectRiwayatType(filter: RiwayatTypeFilter) { localState.value = localState.value.copy(riwayatTypeFilter = filter) }
    fun selectRiwayatAccount(accountId: String) { localState.value = localState.value.copy(riwayatAccountFilter = accountId) }
    fun selectChartMode(mode: ChartPeriodMode) {
        localState.value = localState.value.copy(
            chartPeriodMode = mode,
            selectedChartIndex = if (mode == ChartPeriodMode.SEVEN_DAYS) 6 else 5
        )
    }
    fun selectChartBar(index: Int) { localState.value = localState.value.copy(selectedChartIndex = index) }

    fun openSheet(sheet: ActiveSheet) { localState.value = localState.value.copy(activeSheet = sheet) }
    fun closeSheet() { localState.value = localState.value.copy(activeSheet = null) }

    fun openAddTransactionOrAccount(type: TxType = TxType.EXPENSE) {
        if (uiState.value.accounts.isEmpty()) {
            openSheet(ActiveSheet.AddOrEditAccount(null))
            viewModelScope.launch { _events.send(UiEvent.ShowMessage("Buat rekening atau dompet pertama Anda dahulu.")) }
        } else {
            openSheet(ActiveSheet.AddOrEditTransaction(initialType = type))
        }
    }

    // ---------- ACCOUNTS ----------
    fun saveAccount(existingId: String?, name: String, shortName: String, hint: String, kind: AccountKind, balance: Long) {
        viewModelScope.launch {
            when (val res = repository.saveAccount(existingId, name, shortName, hint, kind, balance)) {
                is ActionResult.Success -> {
                    closeSheet()
                    _events.send(UiEvent.ShowMessage("Rekening \"$name\" disimpan."))
                }
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    fun deleteAccount(account: Account) {
        viewModelScope.launch {
            repository.deleteAccount(account.id)
            closeSheet()
            _events.send(UiEvent.ShowMessage("Rekening \"${account.name}\" dihapus."))
        }
    }

    // ---------- CATEGORIES ----------
    fun saveCategory(existingId: String?, name: String, isIncome: Boolean, iconKey: CategoryIconKey, budgetCap: Long, returnToManage: Boolean = true) {
        viewModelScope.launch {
            when (val res = repository.saveCategory(existingId, name, isIncome, iconKey, budgetCap)) {
                is ActionResult.Success -> {
                    if (returnToManage) openSheet(ActiveSheet.ManageCategories) else closeSheet()
                    _events.send(UiEvent.ShowMessage("Kategori \"$name\" disimpan."))
                }
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    fun deleteCategory(category: CategoryItem) {
        viewModelScope.launch {
            repository.deleteCategory(category.id)
            _events.send(UiEvent.ShowMessage("Kategori \"${category.name}\" dihapus."))
        }
    }

    fun addBasicCategories() {
        viewModelScope.launch {
            repository.addBasicCategories()
            _events.send(UiEvent.ShowMessage("5 kategori dasar ditambahkan."))
        }
    }

    fun updateBudgetCap(categoryId: String, categoryName: String, newCap: Long) {
        viewModelScope.launch {
            repository.updateBudgetCap(categoryId, newCap)
            closeSheet()
            val sym = uiState.value.currencySymbol
            _events.send(UiEvent.ShowMessage("Pagu $categoryName: ${MoneyCalculator.formatMoney(newCap, sym)}"))
        }
    }

    // ---------- TRANSACTIONS ----------
    fun saveTransaction(
        editing: TransactionRecord?,
        type: TxType,
        amount: Long,
        category: CategoryItem?,
        accountId: String,
        title: String,
        occurredAtMillis: Long
    ) {
        viewModelScope.launch {
            val res = if (editing == null) {
                repository.recordTransaction(type, amount, category, accountId, title, occurredAtMillis)
            } else {
                repository.updateTransaction(editing, type, amount, category, accountId, title, occurredAtMillis)
            }
            when (res) {
                is ActionResult.Success -> {
                    closeSheet()
                    localState.value = localState.value.copy(cycleOffset = 0)
                    val note = title.trim().ifEmpty { category?.name ?: "Transaksi" }
                    val signed = if (type == TxType.EXPENSE) -amount else amount
                    val sym = uiState.value.currencySymbol
                    _events.send(UiEvent.ShowMessage("$note (${MoneyCalculator.formatMoney(signed, sym, signed = true)}) disimpan."))
                }
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    fun transferBalance(fromAccountId: String, toAccountId: String, amount: Long) {
        viewModelScope.launch {
            when (val res = repository.transferBetweenAccounts(fromAccountId, toAccountId, amount)) {
                is ActionResult.Success -> {
                    closeSheet()
                    val sym = uiState.value.currencySymbol
                    _events.send(UiEvent.ShowMessage("Transfer ${MoneyCalculator.formatMoney(amount, sym)} berhasil."))
                }
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    fun deleteTransaction(tx: TransactionRecord) {
        viewModelScope.launch {
            repository.deleteTransaction(tx)
            closeSheet()
            _events.send(UiEvent.ShowMessage("\"${tx.title}\" dihapus.", undoTx = tx))
        }
    }

    fun restoreTransaction(tx: TransactionRecord) {
        viewModelScope.launch {
            repository.restoreTransaction(tx)
            _events.send(UiEvent.ShowMessage("\"${tx.title}\" dipulihkan."))
        }
    }

    // ---------- GOALS ----------
    fun saveGoal(existingId: String?, name: String, targetAmount: Long, savedAmount: Long, etaLabel: String) {
        viewModelScope.launch {
            when (val res = repository.saveGoal(existingId, name, targetAmount, savedAmount, etaLabel)) {
                is ActionResult.Success -> {
                    closeSheet()
                    _events.send(UiEvent.ShowMessage("Target \"$name\" disimpan."))
                }
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    fun topUpGoal(goal: SavingsGoal, fromAccountId: String, amount: Long) {
        viewModelScope.launch {
            when (val res = repository.topUpGoal(goal.id, fromAccountId, amount)) {
                is ActionResult.Success -> {
                    closeSheet()
                    val sym = uiState.value.currencySymbol
                    _events.send(UiEvent.ShowMessage("${MoneyCalculator.formatMoney(amount, sym)} disisihkan ke ${goal.name}."))
                }
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    fun deleteGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            repository.deleteGoal(goal.id)
            closeSheet()
            _events.send(UiEvent.ShowMessage("Target \"${goal.name}\" dihapus."))
        }
    }

    // ---------- RECURRING BILLS ----------
    fun saveBill(existingId: String?, title: String, dueLabel: String, amount: Long, accountId: String) {
        viewModelScope.launch {
            when (val res = repository.saveBill(existingId, title, dueLabel, amount, accountId)) {
                is ActionResult.Success -> {
                    openSheet(ActiveSheet.RecurringBills)
                    _events.send(UiEvent.ShowMessage("Tagihan \"$title\" disimpan."))
                }
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    fun payBill(bill: RecurringBill, overrideAccountId: String?) {
        viewModelScope.launch {
            when (val res = repository.payRecurringBill(bill.id, overrideAccountId)) {
                is ActionResult.Success -> _events.send(UiEvent.ShowMessage("${bill.title} dibayar."))
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    fun resetAllBills() {
        viewModelScope.launch {
            repository.resetAllBillsPaid()
            _events.send(UiEvent.ShowMessage("Status seluruh tagihan direset untuk siklus baru."))
        }
    }

    fun deleteBill(bill: RecurringBill) {
        viewModelScope.launch {
            repository.deleteBill(bill.id)
            _events.send(UiEvent.ShowMessage("Tagihan \"${bill.title}\" dihapus."))
        }
    }

    // ---------- DEBTS ----------
    fun saveDebt(existingId: String?, personName: String, note: String, isReceivable: Boolean, amount: Long) {
        viewModelScope.launch {
            when (val res = repository.saveDebt(existingId, personName, note, isReceivable, amount)) {
                is ActionResult.Success -> {
                    openSheet(ActiveSheet.Debts)
                    _events.send(UiEvent.ShowMessage("Catatan \"$personName\" disimpan."))
                }
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    fun settleDebt(debt: DebtRecord) {
        viewModelScope.launch {
            repository.settleDebt(debt.id, !debt.settled)
            _events.send(UiEvent.ShowMessage(if (!debt.settled) "${debt.personName} ditandai lunas." else "${debt.personName} dibuka kembali."))
        }
    }

    fun deleteDebt(debt: DebtRecord) {
        viewModelScope.launch {
            repository.deleteDebt(debt.id)
            _events.send(UiEvent.ShowMessage("Catatan \"${debt.personName}\" dihapus."))
        }
    }

    // ---------- PREFERENCES & DATA ----------
    fun saveProfile(displayName: String, ledgerSubtitle: String) {
        viewModelScope.launch {
            repository.setProfile(displayName, ledgerSubtitle)
            closeSheet()
            _events.send(UiEvent.ShowMessage("Profil diperbarui."))
        }
    }

    fun saveCurrency(symbol: String) {
        viewModelScope.launch {
            repository.setCurrencySymbol(symbol)
            closeSheet()
            _events.send(UiEvent.ShowMessage("Simbol mata uang diubah ke ${symbol.trim().ifEmpty { "Rp" }}."))
        }
    }

    fun togglePrivacyMask() {
        val next = !uiState.value.hideAmounts
        viewModelScope.launch { repository.setHideAmounts(next) }
    }

    fun setPalette(palette: AppPalette) { viewModelScope.launch { repository.setPalette(palette) } }
    fun setThemePreference(theme: ThemePreference) { viewModelScope.launch { repository.setThemePreference(theme) } }
    fun setCycleStartDay(day: Int) {
        viewModelScope.launch {
            repository.setCycleStartDay(day)
            localState.value = localState.value.copy(cycleOffset = 0)
            closeSheet()
            _events.send(UiEvent.ShowMessage("Siklus gajian diatur mulai tanggal $day."))
        }
    }
    fun setBiometricLock(enabled: Boolean) {
        viewModelScope.launch {
            repository.setBiometricLock(enabled)
            _events.send(UiEvent.ShowMessage(if (enabled) "Kunci biometrik aktif." else "Kunci biometrik nonaktif."))
        }
    }
    fun setShowQuickActionsOnHome(show: Boolean) { viewModelScope.launch { repository.setShowQuickActionsOnHome(show) } }
    fun setShowBudgetOnHome(show: Boolean) { viewModelScope.launch { repository.setShowBudgetOnHome(show) } }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            localState.value = LocalNavState()
            _events.send(UiEvent.ShowMessage("Seluruh data kas telah dikosongkan."))
        }
    }

    fun shareCsv() {
        val state = uiState.value
        val csv = MoneyCalculator.buildCsvReport(state.allTransactions, state.accountsById)
        viewModelScope.launch {
            closeSheet()
            _events.send(UiEvent.ShareCsv(csv))
        }
    }

    companion object {
        fun factory(repository: MoneyRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MoneyTrackerViewModel(repository) as T
                }
            }
    }
}
