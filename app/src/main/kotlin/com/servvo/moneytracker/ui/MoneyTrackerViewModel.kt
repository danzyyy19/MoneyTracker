package com.servvo.moneytracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.servvo.moneytracker.data.ActionResult
import com.servvo.moneytracker.data.MoneyRepository
import com.servvo.moneytracker.data.local.UserPrefs
import com.servvo.moneytracker.domain.Account
import com.servvo.moneytracker.domain.AccountKind
import com.servvo.moneytracker.domain.AdminFeeMode
import com.servvo.moneytracker.domain.AppPalette
import com.servvo.moneytracker.domain.BudgetEnvelope
import com.servvo.moneytracker.domain.CategoryIconKey
import com.servvo.moneytracker.domain.CategoryItem
import com.servvo.moneytracker.domain.ChartPoint
import com.servvo.moneytracker.domain.CreditCalculator
import com.servvo.moneytracker.domain.CreditFacility
import com.servvo.moneytracker.domain.CreditFacilityKind
import com.servvo.moneytracker.domain.CreditPaymentRecord
import com.servvo.moneytracker.domain.CreditPlan
import com.servvo.moneytracker.domain.CreditPlanKind
import com.servvo.moneytracker.domain.CyclePeriod
import com.servvo.moneytracker.domain.CycleStats
import com.servvo.moneytracker.domain.DebtRecord
import com.servvo.moneytracker.domain.FacilityStatement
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
import java.time.YearMonth

enum class RiwayatTypeFilter(val label: String) {
    SEMUA("Semua"),
    KELUAR("Keluar"),
    MASUK("Masuk"),
    CICILAN("Cicilan"),
    TRANSFER("Transfer")
}

enum class ChartPeriodMode(val label: String) {
    SEVEN_DAYS("7 Hari"),
    SIX_CYCLES("6 Siklus")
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
    data class PayDebtInstallment(val debt: DebtRecord) : ActiveSheet

    // Kartu Kredit, PayLater & Loan on App Sheets
    data class AddOrEditFacility(
        val editing: CreditFacility? = null,
        val defaultKind: CreditFacilityKind = CreditFacilityKind.CREDIT_CARD
    ) : ActiveSheet
    data class FacilityDetail(val facilityId: String) : ActiveSheet
    data class AddOrEditCreditPlan(
        val defaultFacilityId: String? = null,
        val defaultKind: CreditPlanKind = CreditPlanKind.CICILAN_BARANG,
        val editing: CreditPlan? = null
    ) : ActiveSheet
    data class PayFacilityBill(val statement: FacilityStatement) : ActiveSheet

    // Settings, Backup & App Info
    data object EditProfile : ActiveSheet
    data object PickCycleDay : ActiveSheet
    data object EditCurrency : ActiveSheet
    data object BackupRestore : ActiveSheet
    data object ConfirmResetData : ActiveSheet
    data object CsvExport : ActiveSheet
    data object AboutApp : ActiveSheet
}

sealed interface UiEvent {
    data class ShowMessage(val message: String, val undoTx: TransactionRecord? = null) : UiEvent
    data class ShareCsv(val csvContent: String) : UiEvent
    data class SaveBackupFile(val jsonContent: String) : UiEvent
    data object PickRestoreFile : UiEvent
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
    val currentCycleStats: CycleStats = CycleStats(emptyList(), 0L, 0L, 0L, 0L, 0L, 1, 0L, emptyList()),
    val viewedCycleStats: CycleStats = CycleStats(emptyList(), 0L, 0L, 0L, 0L, 0L, 1, 0L, emptyList()),
    val cycleOffset: Int = 0,
    val allTransactions: List<TransactionRecord> = emptyList(),
    val filteredRiwayatGroups: List<Pair<String, List<TransactionRecord>>> = emptyList(),
    val riwayatQuery: String = "",
    val riwayatTypeFilter: RiwayatTypeFilter = RiwayatTypeFilter.SEMUA,
    val riwayatAccountFilter: String = "semua",
    val riwayatCategoryFilter: String = "semua",
    val chartPeriodMode: ChartPeriodMode = ChartPeriodMode.SEVEN_DAYS,
    val chartSeries: List<ChartPoint> = emptyList(),
    val selectedChartIndex: Int = 6,
    val goals: List<SavingsGoal> = emptyList(),
    val recurringBills: List<RecurringBill> = emptyList(),
    val debts: List<DebtRecord> = emptyList(),
    val facilities: List<CreditFacility> = emptyList(),
    val creditPlans: List<CreditPlan> = emptyList(),
    val currentFacilityStatements: List<FacilityStatement> = emptyList(),
    val viewedFacilityStatements: List<FacilityStatement> = emptyList(),
    val activeSheet: ActiveSheet? = null
) {
    val totalCashBalance: Long get() = accounts.sumOf { it.balance }
    val unpaidBillsCount: Int get() = recurringBills.count { !it.paid }
    val unpaidCreditStatementsCount: Int get() = currentFacilityStatements.count { it.remainingToPay > 0L }
    val totalAlertCount: Int get() = unpaidBillsCount + unpaidCreditStatementsCount
    val totalUnpaidCreditThisCycle: Long get() = currentFacilityStatements.sumOf { it.remainingToPay }
    val totalViewedCreditRemaining: Long get() = viewedFacilityStatements.sumOf { it.remainingToPay }
    val totalViewedCreditGross: Long get() = viewedFacilityStatements.sumOf { it.grossBill.coerceAtLeast(0L) }
    val accountsById: Map<String, Account> get() = accounts.associateBy { it.id }
    val categoriesById: Map<String, CategoryItem> get() = categories.associateBy { it.id }
    val facilitiesById: Map<String, CreditFacility> get() = facilities.associateBy { it.id }
}

private data class LocalNavState(
    val activeTab: MainTab = MainTab.BERANDA,
    val selectedPocketId: String = "semua",
    val cycleOffset: Int = 0,
    val riwayatQuery: String = "",
    val riwayatTypeFilter: RiwayatTypeFilter = RiwayatTypeFilter.SEMUA,
    val riwayatAccountFilter: String = "semua",
    val riwayatCategoryFilter: String = "semua",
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
    val debts: List<DebtRecord>,
    val facilities: List<CreditFacility>,
    val creditPlans: List<CreditPlan>,
    val creditPayments: List<CreditPaymentRecord>
)

class MoneyTrackerViewModel(
    private val repository: MoneyRepository
) : ViewModel() {

    private val localState = MutableStateFlow(LocalNavState())
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val coreDbFlow = combine(
        repository.accounts,
        repository.categories,
        repository.transactions,
        repository.goals,
        repository.recurringBills
    ) { accounts, categories, txs, goals, bills ->
        DbSnapshot(accounts, categories, txs, goals, bills, emptyList(), emptyList(), emptyList(), emptyList())
    }

    private val creditDbFlow = combine(
        repository.debts,
        repository.creditFacilities,
        repository.creditPlans,
        repository.creditPayments
    ) { debts, facilities, plans, payments ->
        Quad(debts, facilities, plans, payments)
    }

    private data class Quad(
        val debts: List<DebtRecord>,
        val facilities: List<CreditFacility>,
        val plans: List<CreditPlan>,
        val payments: List<CreditPaymentRecord>
    )

    private val dbSnapshotFlow = combine(coreDbFlow, creditDbFlow) { snap, q ->
        snap.copy(
            debts = q.debts,
            facilities = q.facilities,
            creditPlans = q.plans,
            creditPayments = q.payments
        )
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

        val currentYmKey = YearMonth.from(today).toString()
        val viewedYmKey = YearMonth.from(today).plusMonths(local.cycleOffset.toLong()).toString()

        val currentStatements = db.facilities.map { fac ->
            CreditCalculator.buildStatementForFacility(
                facility = fac,
                allPlans = db.creditPlans,
                allPayments = db.creditPayments,
                targetYearMonth = currentYmKey
            )
        }
        val viewedStatements = db.facilities.map { fac ->
            CreditCalculator.buildStatementForFacility(
                facility = fac,
                allPlans = db.creditPlans,
                allPayments = db.creditPayments,
                targetYearMonth = viewedYmKey
            )
        }

        val validPocket = if (local.selectedPocketId == "semua" || db.accounts.any { it.id == local.selectedPocketId }) {
            local.selectedPocketId
        } else {
            "semua"
        }
        val validRiwayatAccount = if (local.riwayatAccountFilter == "semua" || db.accounts.any { it.id == local.riwayatAccountFilter }) {
            local.riwayatAccountFilter
        } else {
            "semua"
        }
        val validRiwayatCategory = if (local.riwayatCategoryFilter == "semua" || db.categories.any { it.id == local.riwayatCategoryFilter }) {
            local.riwayatCategoryFilter
        } else {
            "semua"
        }

        val query = local.riwayatQuery.trim().lowercase()
        val filteredRiwayat = viewedStats.cycleTransactions.filter { tx ->
            val matchAccount = validRiwayatAccount == "semua" ||
                tx.accountId == validRiwayatAccount ||
                tx.toAccountId == validRiwayatAccount
            val matchCategory = validRiwayatCategory == "semua" || tx.categoryId == validRiwayatCategory
            val matchType = when (local.riwayatTypeFilter) {
                RiwayatTypeFilter.SEMUA -> true
                RiwayatTypeFilter.KELUAR -> tx.type == TxType.EXPENSE
                RiwayatTypeFilter.MASUK -> tx.type == TxType.INCOME
                RiwayatTypeFilter.CICILAN -> tx.isCreditPayment || tx.iconKey == CategoryIconKey.CICILAN || tx.iconKey == CategoryIconKey.PINJAMAN
                RiwayatTypeFilter.TRANSFER -> tx.type == TxType.TRANSFER
            }
            val matchQuery = query.isEmpty() ||
                tx.title.lowercase().contains(query) ||
                tx.categoryName.lowercase().contains(query)
            matchAccount && matchCategory && matchType && matchQuery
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
            riwayatAccountFilter = validRiwayatAccount,
            riwayatCategoryFilter = validRiwayatCategory,
            chartPeriodMode = local.chartPeriodMode,
            chartSeries = chartSeries,
            selectedChartIndex = safeBarIdx,
            goals = db.goals,
            recurringBills = db.bills,
            debts = db.debts,
            facilities = db.facilities,
            creditPlans = db.creditPlans,
            currentFacilityStatements = currentStatements,
            viewedFacilityStatements = viewedStatements,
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
        val next = (localState.value.cycleOffset + delta).coerceIn(-12, 6)
        localState.value = localState.value.copy(cycleOffset = next)
    }
    fun resetCycleToCurrent() { localState.value = localState.value.copy(cycleOffset = 0) }
    fun updateRiwayatQuery(query: String) { localState.value = localState.value.copy(riwayatQuery = query) }
    fun selectRiwayatType(filter: RiwayatTypeFilter) { localState.value = localState.value.copy(riwayatTypeFilter = filter) }
    fun selectRiwayatAccount(accountId: String) { localState.value = localState.value.copy(riwayatAccountFilter = accountId) }
    fun selectRiwayatCategory(categoryId: String) { localState.value = localState.value.copy(riwayatCategoryFilter = categoryId) }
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
            viewModelScope.launch { _events.send(UiEvent.ShowMessage("Tambahkan rekening atau dompet pertama Anda.")) }
        } else {
            openSheet(ActiveSheet.AddOrEditTransaction(initialType = type))
        }
    }

    fun openAddCreditPlanOrFacility(kind: CreditPlanKind = CreditPlanKind.CICILAN_BARANG) {
        val facs = uiState.value.facilities
        if (facs.isEmpty()) {
            openSheet(ActiveSheet.AddOrEditFacility(null, CreditFacilityKind.CREDIT_CARD))
            viewModelScope.launch { _events.send(UiEvent.ShowMessage("Tambahkan Kartu Kredit atau PayLater dahulu.")) }
        } else {
            openSheet(ActiveSheet.AddOrEditCreditPlan(defaultFacilityId = facs.first().id, defaultKind = kind))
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
            _events.send(UiEvent.ShowMessage("Kategori dasar berhasil ditambahkan."))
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
            _events.send(UiEvent.ShowMessage("\"${tx.title}\" dihapus.", undoTx = if (!tx.isCreditPayment) tx else null))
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
            _events.send(UiEvent.ShowMessage("Status tagihan direset untuk siklus baru."))
        }
    }

    fun deleteBill(bill: RecurringBill) {
        viewModelScope.launch {
            repository.deleteBill(bill.id)
            _events.send(UiEvent.ShowMessage("Tagihan \"${bill.title}\" dihapus."))
        }
    }

    // ---------- DEBTS ----------
    fun saveDebt(existingId: String?, personName: String, note: String, isReceivable: Boolean, amount: Long, dueDateLabel: String) {
        viewModelScope.launch {
            when (val res = repository.saveDebt(existingId, personName, note, isReceivable, amount, dueDateLabel)) {
                is ActionResult.Success -> {
                    openSheet(ActiveSheet.Debts)
                    _events.send(UiEvent.ShowMessage("Catatan \"$personName\" disimpan."))
                }
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    fun payDebtInstallment(debt: DebtRecord, paymentDelta: Long) {
        viewModelScope.launch {
            when (val res = repository.payDebtInstallment(debt.id, paymentDelta)) {
                is ActionResult.Success -> {
                    openSheet(ActiveSheet.Debts)
                    val sym = uiState.value.currencySymbol
                    _events.send(UiEvent.ShowMessage("Cicilan ${MoneyCalculator.formatMoney(paymentDelta, sym)} dicatat."))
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

    // ---------- CREDIT CARDS, PAYLATER & LOAN ON APP ----------
    fun saveCreditFacility(
        existingId: String?,
        name: String,
        kind: CreditFacilityKind,
        creditLimit: Long,
        statementDay: Int,
        dueDaysAfterStatement: Int,
        monthlyFee: Long,
        feeLabel: String,
        initialCarryBalance: Long
    ) {
        viewModelScope.launch {
            when (val res = repository.saveCreditFacility(
                existingId, name, kind, creditLimit, statementDay,
                dueDaysAfterStatement, monthlyFee, feeLabel, initialCarryBalance
            )) {
                is ActionResult.Success -> {
                    closeSheet()
                    _events.send(UiEvent.ShowMessage("${kind.label} \"$name\" disimpan."))
                }
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    fun deleteCreditFacility(facility: CreditFacility) {
        viewModelScope.launch {
            repository.deleteCreditFacility(facility.id)
            closeSheet()
            _events.send(UiEvent.ShowMessage("\"${facility.name}\" beserta daftar cicilannya dihapus."))
        }
    }

    fun saveCreditPlan(
        existingId: String?,
        facilityId: String,
        kind: CreditPlanKind,
        title: String,
        principalAmount: Long,
        tenorMonths: Int,
        interestRateMonthlyPct: Double,
        adminFee: Long,
        adminFeeMode: AdminFeeMode,
        startYearMonth: String,
        disburseToAccountId: String?
    ) {
        viewModelScope.launch {
            when (val res = repository.saveCreditPlan(
                existingId, facilityId, kind, title, principalAmount,
                tenorMonths, interestRateMonthlyPct, adminFee, adminFeeMode,
                startYearMonth, disburseToAccountId
            )) {
                is ActionResult.Success -> {
                    closeSheet()
                    _events.send(UiEvent.ShowMessage("${kind.label} \"$title\" disimpan."))
                }
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    fun deleteCreditPlan(plan: CreditPlan) {
        viewModelScope.launch {
            repository.deleteCreditPlan(plan.id)
            _events.send(UiEvent.ShowMessage("Cicilan \"${plan.title}\" dihapus."))
        }
    }

    fun payFacilityStatement(statement: FacilityStatement, amount: Long, fromAccountId: String) {
        viewModelScope.launch {
            when (val res = repository.payFacilityStatement(statement.facility.id, statement.cycleYearMonth, amount, fromAccountId)) {
                is ActionResult.Success -> {
                    closeSheet()
                    val sym = uiState.value.currencySymbol
                    val diff = statement.remainingToPay - amount
                    val extraNote = when {
                        diff < 0L -> " (Lebih bayar ${MoneyCalculator.formatMoney(-diff, sym)} otomatis memotong bulan depan)"
                        diff > 0L -> " (Sisa ${MoneyCalculator.formatMoney(diff, sym)} lanjut ke tagihan berikutnya)"
                        else -> " (Tagihan bulan ini lunas)"
                    }
                    _events.send(UiEvent.ShowMessage("Pembayaran ${statement.facility.name} berhasil$extraNote."))
                }
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
        }
    }

    // ---------- PREFERENCES, CSV & JSON BACKUP ----------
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
            _events.send(UiEvent.ShowMessage("Siklus diatur mulai tanggal $day."))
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

    fun shareCsv(onlyActiveCycle: Boolean = false) {
        val state = uiState.value
        val list = if (onlyActiveCycle) state.viewedCycleStats.cycleTransactions else state.allTransactions
        val csv = MoneyCalculator.buildCsvReport(list, state.accountsById)
        viewModelScope.launch {
            closeSheet()
            _events.send(UiEvent.ShareCsv(csv))
        }
    }

    fun triggerExportBackup() {
        viewModelScope.launch {
            val json = repository.exportBackupJson()
            closeSheet()
            _events.send(UiEvent.SaveBackupFile(json))
        }
    }

    fun triggerPickRestoreFile() {
        viewModelScope.launch {
            closeSheet()
            _events.send(UiEvent.PickRestoreFile)
        }
    }

    fun restoreFromJsonContent(jsonText: String) {
        viewModelScope.launch {
            when (val res = repository.restoreBackupJson(jsonText)) {
                is ActionResult.Success -> _events.send(UiEvent.ShowMessage("Data berhasil dipulihkan dari file backup."))
                is ActionResult.Failure -> _events.send(UiEvent.ShowMessage(res.message))
            }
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
