package com.danzyyy.moneytracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.danzyyy.moneytracker.data.ActionResult
import com.danzyyy.moneytracker.data.ApkDownloadResult
import com.danzyyy.moneytracker.data.AppUpdateManager
import com.danzyyy.moneytracker.data.MoneyRepository
import com.danzyyy.moneytracker.data.UpdateCheckResult
import com.danzyyy.moneytracker.data.local.UserPrefs
import com.danzyyy.moneytracker.domain.Account
import com.danzyyy.moneytracker.domain.AccountKind
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.AppReleaseInfo
import com.danzyyy.moneytracker.domain.BillingContact
import com.danzyyy.moneytracker.domain.BudgetEnvelope
import com.danzyyy.moneytracker.domain.CategoryIconKey
import com.danzyyy.moneytracker.domain.CategoryItem
import com.danzyyy.moneytracker.domain.ChartPoint
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPaymentRecord
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.CyclePeriod
import com.danzyyy.moneytracker.domain.CycleStats
import com.danzyyy.moneytracker.domain.DebtRecord
import com.danzyyy.moneytracker.domain.FacilityStatement
import com.danzyyy.moneytracker.domain.MainTab
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PeriodResolver
import com.danzyyy.moneytracker.domain.PersonBillingStatement
import com.danzyyy.moneytracker.domain.PersonCreditSummary
import com.danzyyy.moneytracker.domain.QuickActionId
import com.danzyyy.moneytracker.domain.RecurringBill
import com.danzyyy.moneytracker.domain.SavingsGoal
import com.danzyyy.moneytracker.domain.ThemePreference
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType
import com.danzyyy.moneytracker.domain.UpcomingBillSummary
import com.danzyyy.moneytracker.domain.WhatsAppAttachmentMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

enum class RiwayatTypeFilter(val label: String) {
    SEMUA("Semua Jenis"),
    KELUAR("Pengeluaran"),
    MASUK("Pemasukan"),
    CICILAN("Bayar Cicilan"),
    TRANSFER("Transfer")
}

enum class ChartPeriodMode(val label: String) {
    SEVEN_DAYS("7 Hari"),
    SIX_CYCLES("6 Bulan")
}

enum class NotifyKind {
    SUCCESS,
    ERROR,
    INFO,
    DOWNLOADING
}

data class OverlayNotification(
    val id: Long,
    val kind: NotifyKind,
    val title: String,
    val message: String,
    val actionLabel: String? = null,
    val progressPct: Int? = null,
    val undoTx: TransactionRecord? = null,
    val undoPlan: CreditPlan? = null,
    val isUpdateInstall: Boolean = false,
    val isUpdateDownload: Boolean = false
)

data class UpdateUiState(
    val currentVersionName: String = "2.5.1",
    val isChecking: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgressPct: Int = 0,
    val availableRelease: AppReleaseInfo? = null,
    val downloadedApkPath: String? = null,
    val statusText: String = "Belum diperiksa"
)

data class CreditPlanSaveRequest(
    val existingId: String? = null,
    val facilityId: String,
    val kind: CreditPlanKind,
    val title: String,
    val principalAmount: Long,
    val tenorMonths: Int,
    val interestRateMonthlyPct: Double = 0.0,
    val adminFee: Long = 0L,
    val adminFeeMode: AdminFeeMode = AdminFeeMode.FIRST_BILL,
    val startYearMonth: String,
    val responsiblePerson: String = "",
    val disburseToAccountId: String? = null,
    val isPreExisting: Boolean = false,
    val startingInstallmentNumber: Int = 1,
    val purchaseDateMillis: Long = 0L,
    val note: String = "",
    val fixedMonthlyAmount: Long = 0L,
    val keepSheetOpen: Boolean = false
)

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
    data object DueAlerts : ActiveSheet
    data object RecurringBills : ActiveSheet
    data class AddOrEditBill(val editing: RecurringBill? = null) : ActiveSheet
    data class PayRecurringBill(val bill: RecurringBill) : ActiveSheet
    data object Debts : ActiveSheet
    data class AddOrEditDebt(val editing: DebtRecord? = null) : ActiveSheet
    data class PayDebtInstallment(val debt: DebtRecord) : ActiveSheet

    data class AddOrEditFacility(
        val editing: CreditFacility? = null,
        val defaultKind: CreditFacilityKind = CreditFacilityKind.CREDIT_CARD
    ) : ActiveSheet
    data class FacilityDetail(val facilityId: String) : ActiveSheet
    data class CreditPlanDetail(val planId: String) : ActiveSheet
    data class AddOrEditCreditPlan(
        val defaultFacilityId: String? = null,
        val defaultKind: CreditPlanKind = CreditPlanKind.CICILAN_BARANG,
        val editing: CreditPlan? = null
    ) : ActiveSheet
    data class PayFacilityBill(val statement: FacilityStatement) : ActiveSheet
    data object BillingContacts : ActiveSheet
    data class AddOrEditBillingContact(
        val editing: BillingContact? = null,
        val prefillName: String = ""
    ) : ActiveSheet
    data class ExportBillingStatement(
        val initialPersonFilter: String = "semua"
    ) : ActiveSheet

    data object EditProfile : ActiveSheet
    data object CustomizeQuickActions : ActiveSheet
    data object CustomizeHomeCards : ActiveSheet
    data object CustomizeHomeBudgets : ActiveSheet
    data object PickCycleDay : ActiveSheet
    data object EditCurrency : ActiveSheet
    data object BackupRestore : ActiveSheet
    data object ConfirmResetData : ActiveSheet
    data object CsvExport : ActiveSheet
    data object ManualBook : ActiveSheet
    data object AppUpdate : ActiveSheet
    data object AboutApp : ActiveSheet
}

sealed interface UiEvent {
    data class SaveCsvFile(val suggestedFileName: String) : UiEvent
    data class SaveBackupFile(val suggestedFileName: String) : UiEvent
    data object PickRestoreFile : UiEvent
    data class InstallApkFile(val apkPath: String) : UiEvent
    data class ExportStatementPdf(val statement: PersonBillingStatement, val share: Boolean) : UiEvent
    data class ExportStatementImage(val statement: PersonBillingStatement, val share: Boolean) : UiEvent
    data class ShareStatementText(
        val text: String,
        val phone: String?,
        val email: String?,
        val subject: String
    ) : UiEvent
    data class ShareStatementWhatsApp(
        val statement: PersonBillingStatement,
        val text: String,
        val phone: String?,
        val attachmentMode: WhatsAppAttachmentMode
    ) : UiEvent
    data object RequestNotificationPermission : UiEvent
    data object OpenNotificationSettings : UiEvent
    data object OpenInstallPermissionSettings : UiEvent
    data object TriggerManualBillReminder : UiEvent
    data class SyncWeeklyAutoBackup(val enabled: Boolean) : UiEvent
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
    val biometricPromptShown: Boolean = false,
    val showQuickActionsOnHome: Boolean = true,
    val showBudgetOnHome: Boolean = true,
    val homeQuickActions: List<QuickActionId> = QuickActionId.DEFAULT_HOME,
    val homePinnedFacilityIds: List<String> = emptyList(),
    val homeBudgetCategoryIds: List<String> = emptyList(),
    val weeklyAutoBackupEnabled: Boolean = false,
    val autoCheckUpdates: Boolean = true,
    val autoDownloadUpdates: Boolean = false,
    val billRemindersEnabled: Boolean = true,
    val notificationPermissionGranted: Boolean = false,
    val installPermissionGranted: Boolean = false,
    val accounts: List<Account> = emptyList(),
    val categories: List<CategoryItem> = emptyList(),
    val selectedPocketId: String = "semua",
    val currentCycle: CyclePeriod = PeriodResolver.resolveBudgetPeriod(LocalDate.now(), 1, 0),
    val activeCycle: CyclePeriod = PeriodResolver.resolveBudgetPeriod(LocalDate.now(), 1, 0),
    val currentCycleStats: CycleStats = CycleStats(emptyList(), 0L, 0L, 0L, 0L, 0L, 1, 0L, emptyList()),
    val viewedCycleStats: CycleStats = CycleStats(emptyList(), 0L, 0L, 0L, 0L, 0L, 1, 0L, emptyList()),
    val viewedCreditYearMonth: String = PeriodResolver.currentCardBillingMonth().toString(),
    val cycleOffset: Int = 0,
    val riwayatSelectedDate: LocalDate? = null,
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
    val creditPayments: List<CreditPaymentRecord> = emptyList(),
    val currentFacilityStatements: List<FacilityStatement> = emptyList(),
    val viewedFacilityStatements: List<FacilityStatement> = emptyList(),
    val nearestUpcomingBill: UpcomingBillSummary? = null,
    val creditPersonFilter: String = "semua",
    val creditPersonSummaries: List<PersonCreditSummary> = emptyList(),
    val personBillingStatementsByKey: Map<String, PersonBillingStatement> = emptyMap(),
    val billingContacts: List<BillingContact> = emptyList(),
    val activeSheet: ActiveSheet? = null,
    val overlayNotification: OverlayNotification? = null,
    val updateState: UpdateUiState = UpdateUiState()
) {
    val totalCashBalance: Long get() = accounts.sumOf { it.balance }
    val unpaidBillsCount: Int get() = recurringBills.count { !it.paid }
    val unpaidCreditStatementsCount: Int get() = currentFacilityStatements.count { it.remainingToPay > 0L }
    val totalAlertCount: Int get() = unpaidBillsCount + unpaidCreditStatementsCount
    val totalUnpaidCreditThisCycle: Long get() = currentFacilityStatements.sumOf { it.remainingToPay }
    val totalViewedCreditRemaining: Long get() = viewedFacilityStatements.sumOf { it.remainingToPay }
    val totalViewedCreditPaid: Long get() = viewedFacilityStatements.sumOf { it.paidThisCycle }
    val totalViewedOverpaymentCredit: Long get() = viewedFacilityStatements.sumOf { it.overpaymentCredit }
    val accountsById: Map<String, Account> get() = accounts.associateBy { it.id }
    val categoriesById: Map<String, CategoryItem> get() = categories.associateBy { it.id }
    val facilitiesById: Map<String, CreditFacility> get() = facilities.associateBy { it.id }
}

private data class LocalNavState(
    val activeTab: MainTab = MainTab.BERANDA,
    val selectedPocketId: String = "semua",
    val cycleOffset: Int = 0,
    val creditMonthOffset: Int = 0,
    val creditPersonFilter: String = "semua",
    val riwayatSelectedDate: LocalDate? = null,
    val riwayatQuery: String = "",
    val riwayatTypeFilter: RiwayatTypeFilter = RiwayatTypeFilter.SEMUA,
    val riwayatAccountFilter: String = "semua",
    val riwayatCategoryFilter: String = "semua",
    val chartPeriodMode: ChartPeriodMode = ChartPeriodMode.SEVEN_DAYS,
    val selectedChartIndex: Int = 6,
    val activeSheet: ActiveSheet? = null,
    val notificationPermissionGranted: Boolean = false,
    val installPermissionGranted: Boolean = false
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
    val creditPayments: List<CreditPaymentRecord>,
    val billingContacts: List<BillingContact>
)

private data class CreditPack(
    val debts: List<DebtRecord>,
    val facilities: List<CreditFacility>,
    val plans: List<CreditPlan>,
    val payments: List<CreditPaymentRecord>,
    val billingContacts: List<BillingContact>
)

private data class UiOverlayPack(
    val notification: OverlayNotification?,
    val update: UpdateUiState
)

class MoneyTrackerViewModel(
    private val repository: MoneyRepository,
    private val updateManager: AppUpdateManager
) : ViewModel() {

    private val localState = MutableStateFlow(LocalNavState())
    private val overlayFlow = MutableStateFlow<OverlayNotification?>(null)
    private val updateStateFlow = MutableStateFlow(
        UpdateUiState(
            currentVersionName = updateManager.currentVersionName,
            statusText = "Versi terpasang v${updateManager.currentVersionName}"
        )
    )
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var notifySeq = 0L
    private var dismissJob: Job? = null
    private var startupUpdateChecked = false
    private var pendingBackupJson: String? = null
    private var pendingCsvContent: String? = null

    fun consumePendingBackupJson(): String? {
        val value = pendingBackupJson
        pendingBackupJson = null
        return value
    }

    fun consumePendingCsvContent(): String? {
        val value = pendingCsvContent
        pendingCsvContent = null
        return value
    }

    init {
        viewModelScope.launch {
            val existingApk = updateManager.findValidCachedApkAsync()
            if (existingApk != null) {
                updateStateFlow.value = updateStateFlow.value.copy(
                    downloadedApkPath = existingApk.absolutePath,
                    statusText = "Pembaruan siap dipasang (${existingApk.nameWithoutExtension})"
                )
            }
        }
    }

    private val coreDbFlow = combine(
        repository.accounts,
        repository.categories,
        repository.transactions,
        repository.goals,
        repository.recurringBills
    ) { accounts, categories, txs, goals, bills ->
        DbSnapshot(accounts, categories, txs, goals, bills, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
    }

    private val creditDbFlow = combine(
        repository.debts,
        repository.creditFacilities,
        repository.creditPlans,
        repository.creditPayments,
        repository.billingContacts
    ) { debts, facilities, plans, payments, contacts ->
        CreditPack(debts, facilities, plans, payments, contacts)
    }

    private val dbSnapshotFlow = combine(coreDbFlow, creditDbFlow) { snap, q ->
        snap.copy(
            debts = q.debts,
            facilities = q.facilities,
            creditPlans = q.plans,
            creditPayments = q.payments,
            billingContacts = q.billingContacts
        )
    }

    private val overlayPackFlow = combine(overlayFlow, updateStateFlow) { n, u ->
        UiOverlayPack(n, u)
    }

    private val persistedMetaFlow = combine(repository.userPrefs, overlayPackFlow) { prefs, pack ->
        prefs to pack
    }

    val uiState: StateFlow<MoneyTrackerUiState> = combine(
        localState,
        persistedMetaFlow,
        dbSnapshotFlow
    ) { local: LocalNavState, meta: Pair<UserPrefs, UiOverlayPack>, db: DbSnapshot ->
        val prefs = meta.first
        val overlayPack = meta.second
        val today = LocalDate.now()
        val currentCycle = PeriodResolver.resolveBudgetPeriod(today, prefs.cycleStartDay, 0)
        val viewedCycle = PeriodResolver.resolveBudgetPeriod(today, prefs.cycleStartDay, local.cycleOffset)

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

        val currentCardYm = PeriodResolver.currentCardBillingMonth(today)
        val currentYmKey = currentCardYm.toString()
        val viewedYmKey = currentCardYm.plusMonths(local.creditMonthOffset.toLong()).toString()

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
        val sourceTxs = if (local.riwayatSelectedDate != null) {
            db.transactions.filter { MoneyCalculator.toLocalDate(it.occurredAtMillis) == local.riwayatSelectedDate }
        } else {
            viewedStats.cycleTransactions
        }
        val filteredRiwayat = sourceTxs.filter { tx ->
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

        val facilitiesById = db.facilities.associateBy { it.id }
        val ownerKeys = LinkedHashSet<String>().apply {
            db.creditPlans.forEach { add(it.ownerDisplayLabel) }
        }
        val personStatementsByKey = LinkedHashMap<String, PersonBillingStatement>().apply {
            put(
                "semua",
                CreditCalculator.buildPersonBillingStatement(
                    personFilter = "semua",
                    plans = db.creditPlans,
                    facilitiesById = facilitiesById,
                    statements = viewedStatements,
                    contacts = db.billingContacts,
                    targetYearMonth = viewedYmKey,
                    issuerName = prefs.displayName,
                    paymentAccounts = db.accounts,
                    today = today
                )
            )
            ownerKeys.forEach { owner ->
                put(
                    owner,
                    CreditCalculator.buildPersonBillingStatement(
                        personFilter = owner,
                        plans = db.creditPlans,
                        facilitiesById = facilitiesById,
                        statements = viewedStatements,
                        contacts = db.billingContacts,
                        targetYearMonth = viewedYmKey,
                        issuerName = prefs.displayName,
                        paymentAccounts = db.accounts,
                        today = today
                    )
                )
            }
        }
        val personSummaries = ownerKeys.map { owner ->
            val stmt = personStatementsByKey.getValue(owner)
            PersonCreditSummary(
                personName = owner,
                isPersonal = owner == "Saya",
                activePlanCount = stmt.activeCount,
                currentMonthDue = stmt.totalDueThisMonth,
                totalRemainingObligation = stmt.totalRemainingObligation
            )
        }.sortedWith(compareBy<PersonCreditSummary> { !it.isPersonal }.thenBy { it.personName.lowercase() })

        val validCreditPerson = if (
            local.creditPersonFilter == "semua" ||
            personSummaries.any { it.personName == local.creditPersonFilter }
        ) {
            local.creditPersonFilter
        } else {
            "semua"
        }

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
            biometricPromptShown = prefs.biometricPromptShown,
            showQuickActionsOnHome = prefs.showQuickActionsOnHome,
            showBudgetOnHome = prefs.showBudgetOnHome,
            homeQuickActions = prefs.homeQuickActions,
            homePinnedFacilityIds = prefs.homePinnedFacilityIds,
            homeBudgetCategoryIds = prefs.homeBudgetCategoryIds,
            weeklyAutoBackupEnabled = prefs.weeklyAutoBackupEnabled,
            autoCheckUpdates = prefs.autoCheckUpdates,
            autoDownloadUpdates = prefs.autoDownloadUpdates,
            billRemindersEnabled = prefs.billRemindersEnabled,
            notificationPermissionGranted = local.notificationPermissionGranted,
            installPermissionGranted = local.installPermissionGranted,
            accounts = db.accounts,
            categories = db.categories,
            selectedPocketId = validPocket,
            currentCycle = currentCycle,
            activeCycle = viewedCycle,
            currentCycleStats = currentStats,
            viewedCycleStats = viewedStats,
            viewedCreditYearMonth = viewedYmKey,
            cycleOffset = local.cycleOffset,
            riwayatSelectedDate = local.riwayatSelectedDate,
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
            creditPayments = db.creditPayments,
            currentFacilityStatements = currentStatements,
            viewedFacilityStatements = viewedStatements,
            nearestUpcomingBill = CreditCalculator.findNearestUpcomingBill(currentStatements, today),
            creditPersonFilter = validCreditPerson,
            creditPersonSummaries = personSummaries,
            personBillingStatementsByKey = personStatementsByKey,
            billingContacts = db.billingContacts,
            activeSheet = local.activeSheet,
            overlayNotification = overlayPack.notification,
            updateState = overlayPack.update
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MoneyTrackerUiState()
    )

    // ---------- OVERLAY NOTIFICATION ENGINE ----------
    private fun postNotification(
        kind: NotifyKind,
        title: String,
        message: String,
        actionLabel: String? = null,
        progressPct: Int? = null,
        undoTx: TransactionRecord? = null,
        undoPlan: CreditPlan? = null,
        isUpdateInstall: Boolean = false,
        isUpdateDownload: Boolean = false,
        autoDismissMs: Long = 3_400L
    ) {
        dismissJob?.cancel()
        val id = ++notifySeq
        overlayFlow.value = OverlayNotification(
            id = id,
            kind = kind,
            title = title,
            message = message,
            actionLabel = actionLabel,
            progressPct = progressPct,
            undoTx = undoTx,
            undoPlan = undoPlan,
            isUpdateInstall = isUpdateInstall,
            isUpdateDownload = isUpdateDownload
        )
        if (autoDismissMs > 0L) {
            dismissJob = viewModelScope.launch {
                delay(autoDismissMs)
                if (overlayFlow.value?.id == id) {
                    overlayFlow.value = null
                }
            }
        }
    }

    fun dismissNotification() {
        dismissJob?.cancel()
        overlayFlow.value = null
    }

    fun handleNotificationAction(item: OverlayNotification) {
        dismissNotification()
        when {
            item.undoTx != null -> restoreTransaction(item.undoTx)
            item.undoPlan != null -> restoreCreditPlan(item.undoPlan)
            item.isUpdateInstall -> triggerInstallDownloadedApk()
            item.isUpdateDownload -> startDownloadAndInstall()
        }
    }

    fun notifySuccess(title: String, message: String) = postNotification(NotifyKind.SUCCESS, title, message)
    fun notifyError(title: String, message: String) = postNotification(NotifyKind.ERROR, title, message)
    fun notifyInfo(title: String, message: String) = postNotification(NotifyKind.INFO, title, message)

    // ---------- AUTO UPDATE CHECKER & DOWNLOADER ----------
    fun runStartupUpdateCheck(autoCheckEnabled: Boolean, autoDownloadEnabled: Boolean) {
        if (startupUpdateChecked || !autoCheckEnabled) return
        startupUpdateChecked = true
        viewModelScope.launch {
            // Let first frames settle cleanly before starting background network check
            delay(900L)
            checkForUpdates(manual = false, autoDownload = autoDownloadEnabled)
        }
    }

    fun checkForUpdates(manual: Boolean = true, autoDownload: Boolean = uiState.value.autoDownloadUpdates) {
        if (updateStateFlow.value.isChecking || updateStateFlow.value.isDownloading) {
            if (manual) postNotification(NotifyKind.INFO, "Proses Berjalan", "Sedang memeriksa atau mengunduh pembaruan.")
            return
        }
        viewModelScope.launch {
            updateStateFlow.value = updateStateFlow.value.copy(
                isChecking = true,
                statusText = "Memeriksa pembaruan terbaru..."
            )
            when (val res = updateManager.checkLatestRelease()) {
                is UpdateCheckResult.UpToDate -> {
                    updateStateFlow.value = updateStateFlow.value.copy(
                        isChecking = false,
                        availableRelease = null,
                        statusText = "Aplikasi sudah versi terbaru (v${res.currentVersion})"
                    )
                    if (manual) {
                        postNotification(NotifyKind.SUCCESS, "Sudah Terbaru", "Anda memakai MoneyTracker versi v${res.currentVersion}.")
                    }
                }
                is UpdateCheckResult.Available -> {
                    val rel = res.release
                    val cached = updateManager.getExistingCachedApkAsync(rel.tagName)
                    updateStateFlow.value = updateStateFlow.value.copy(
                        isChecking = false,
                        availableRelease = rel,
                        downloadedApkPath = cached?.absolutePath,
                        statusText = "Tersedia versi ${rel.tagName}"
                    )
                    if (cached != null) {
                        postNotification(
                            kind = NotifyKind.SUCCESS,
                            title = "Pembaruan Siap Dipasang",
                            message = "MoneyTracker ${rel.tagName} sudah terunduh dan siap dipasang.",
                            actionLabel = "Pasang",
                            isUpdateInstall = true,
                            autoDismissMs = 8_000L
                        )
                    } else if (autoDownload) {
                        startDownloadAndInstall(rel)
                    } else {
                        postNotification(
                            kind = NotifyKind.INFO,
                            title = "Versi Baru ${rel.tagName}",
                            message = "Pembaruan MoneyTracker tersedia untuk diunduh.",
                            actionLabel = "Unduh",
                            isUpdateDownload = true,
                            autoDismissMs = 7_500L
                        )
                    }
                }
                is UpdateCheckResult.Error -> {
                    updateStateFlow.value = updateStateFlow.value.copy(
                        isChecking = false,
                        statusText = res.message
                    )
                    if (manual) {
                        postNotification(NotifyKind.ERROR, "Gagal Cek Update", res.message)
                    }
                }
            }
        }
    }

    fun startDownloadAndInstall(releaseOverride: AppReleaseInfo? = null) {
        val release = releaseOverride ?: updateStateFlow.value.availableRelease
        if (release == null) {
            checkForUpdates(manual = true, autoDownload = true)
            return
        }
        if (updateStateFlow.value.isDownloading) return

        viewModelScope.launch {
            val cached = updateManager.getExistingCachedApkAsync(release.tagName)
            if (cached != null) {
                updateStateFlow.value = updateStateFlow.value.copy(downloadedApkPath = cached.absolutePath)
                triggerInstallDownloadedApk()
                return@launch
            }

            updateStateFlow.value = updateStateFlow.value.copy(
                isDownloading = true,
                downloadProgressPct = 0,
                statusText = "Mengunduh ${release.tagName} (0%)..."
            )
            postNotification(
                kind = NotifyKind.DOWNLOADING,
                title = "Mengunduh ${release.tagName}",
                message = "Sedang mengunduh installer APK terbaru...",
                progressPct = 0,
                autoDismissMs = 0L
            )

            when (val dl = updateManager.downloadReleaseApk(release) { pct ->
                // Always dispatch UI & notification mutations back to Main via viewModelScope
                viewModelScope.launch {
                    if (!updateStateFlow.value.isDownloading) return@launch
                    updateStateFlow.value = updateStateFlow.value.copy(
                        downloadProgressPct = pct,
                        statusText = "Mengunduh ${release.tagName} ($pct%)..."
                    )
                    postNotification(
                        kind = NotifyKind.DOWNLOADING,
                        title = "Mengunduh ${release.tagName}",
                        message = "Kemajuan unduhan: $pct%",
                        progressPct = pct,
                        autoDismissMs = 0L
                    )
                }
            }) {
                is ApkDownloadResult.Success -> {
                    val path = dl.apkFile.absolutePath
                    updateStateFlow.value = updateStateFlow.value.copy(
                        isDownloading = false,
                        downloadProgressPct = 100,
                        downloadedApkPath = path,
                        statusText = "${release.tagName} siap dipasang"
                    )
                    postNotification(
                        kind = NotifyKind.SUCCESS,
                        title = "Unduhan Selesai",
                        message = "MoneyTracker ${release.tagName} siap dipasang di perangkat.",
                        actionLabel = "Pasang",
                        isUpdateInstall = true,
                        autoDismissMs = 9_000L
                    )
                }
                is ApkDownloadResult.Error -> {
                    updateStateFlow.value = updateStateFlow.value.copy(
                        isDownloading = false,
                        statusText = dl.message
                    )
                    postNotification(NotifyKind.ERROR, "Unduhan Gagal", dl.message)
                }
            }
        }
    }

    fun triggerInstallDownloadedApk() {
        viewModelScope.launch {
            val currentPath = updateStateFlow.value.downloadedApkPath
            val currentFile = currentPath?.let(::File)
            val resolvedFile = if (currentFile != null && updateManager.isValidNewerMatchingApkAsync(currentFile)) {
                currentFile
            } else {
                updateManager.findValidCachedApkAsync()
            }
            if (resolvedFile == null) {
                updateStateFlow.value = updateStateFlow.value.copy(downloadedApkPath = null)
                postNotification(NotifyKind.ERROR, "File Tidak Ditemukan", "Unduhan belum tersedia atau versi sudah terpasang.")
                return@launch
            }
            updateStateFlow.value = updateStateFlow.value.copy(downloadedApkPath = resolvedFile.absolutePath)
            _events.send(UiEvent.InstallApkFile(resolvedFile.absolutePath))
        }
    }

    fun onApkInstallCompleted(success: Boolean, statusMessage: String?) {
        updateManager.savePendingInstallPath(null)
        if (success) {
            postNotification(NotifyKind.SUCCESS, "Pembaruan Terpasang", "MoneyTracker berhasil diperbarui.")
        } else if (!statusMessage.isNullOrBlank()) {
            postNotification(NotifyKind.ERROR, "Pemasangan Gagal", statusMessage)
        }
    }

    // ---------- NAVIGATION & FILTERS ----------
    fun selectTab(tab: MainTab) { localState.value = localState.value.copy(activeTab = tab) }
    fun selectPocket(pocketId: String) { localState.value = localState.value.copy(selectedPocketId = pocketId) }
    fun stepCycle(delta: Int) {
        val nextCycle = (localState.value.cycleOffset + delta).coerceIn(-120, 120)
        localState.value = localState.value.copy(
            cycleOffset = nextCycle,
            riwayatSelectedDate = null
        )
    }

    fun selectCyclePeriod(year: Int, month: Int, dayOfMonth: Int?) {
        val today = LocalDate.now()
        val targetYm = YearMonth.of(year, month.coerceIn(1, 12))
        val startDay = uiState.value.cycleStartDay
        if (dayOfMonth != null) {
            val pickedDate = targetYm.atDay(dayOfMonth.coerceIn(1, targetYm.lengthOfMonth()))
            val offset = PeriodResolver.budgetOffsetForDate(today, startDay, pickedDate).coerceIn(-120, 120)
            localState.value = localState.value.copy(
                cycleOffset = offset,
                riwayatSelectedDate = pickedDate
            )
        } else {
            val offset = PeriodResolver.budgetOffsetForMonthSelection(today, startDay, targetYm).coerceIn(-120, 120)
            localState.value = localState.value.copy(
                cycleOffset = offset,
                riwayatSelectedDate = null
            )
        }
    }

    fun clearRiwayatSelectedDate() {
        localState.value = localState.value.copy(riwayatSelectedDate = null)
    }

    fun selectCreditMonth(year: Int, month: Int) {
        val targetYm = YearMonth.of(year, month.coerceIn(1, 12))
        val offset = PeriodResolver.cardBillingOffsetForMonth(LocalDate.now(), targetYm).coerceIn(-120, 120)
        localState.value = localState.value.copy(creditMonthOffset = offset)
    }

    fun selectCreditPersonFilter(person: String) {
        localState.value = localState.value.copy(creditPersonFilter = person)
    }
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
            postNotification(NotifyKind.INFO, "Rekening Diperlukan", "Tambahkan rekening atau dompet pertama Anda.")
        } else {
            openSheet(ActiveSheet.AddOrEditTransaction(initialType = type))
        }
    }

    fun openAddCreditPlanOrFacility(kind: CreditPlanKind = CreditPlanKind.CICILAN_BARANG) {
        val facs = uiState.value.facilities
        if (facs.isEmpty()) {
            openSheet(ActiveSheet.AddOrEditFacility(null, CreditFacilityKind.CREDIT_CARD))
            postNotification(NotifyKind.INFO, "Kartu Diperlukan", "Tambahkan Kartu Kredit atau PayLater dahulu.")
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
                    postNotification(NotifyKind.SUCCESS, "Rekening Tersimpan", "Rekening \"${name.trim()}\" berhasil disimpan.")
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Gagal Menyimpan", res.message)
            }
        }
    }

    fun deleteAccount(account: Account) {
        viewModelScope.launch {
            repository.deleteAccount(account.id)
            closeSheet()
            postNotification(NotifyKind.SUCCESS, "Rekening Dihapus", "Rekening \"${account.name}\" telah dihapus.")
        }
    }

    // ---------- CATEGORIES ----------
    fun saveCategory(existingId: String?, name: String, isIncome: Boolean, iconKey: CategoryIconKey, budgetCap: Long, returnToManage: Boolean = true) {
        viewModelScope.launch {
            when (val res = repository.saveCategory(existingId, name, isIncome, iconKey, budgetCap)) {
                is ActionResult.Success -> {
                    if (returnToManage) openSheet(ActiveSheet.ManageCategories) else closeSheet()
                    postNotification(NotifyKind.SUCCESS, "Kategori Tersimpan", "Kategori \"${name.trim()}\" berhasil disimpan.")
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Gagal Menyimpan", res.message)
            }
        }
    }

    fun deleteCategory(category: CategoryItem) {
        viewModelScope.launch {
            repository.deleteCategory(category.id)
            postNotification(NotifyKind.SUCCESS, "Kategori Dihapus", "Kategori \"${category.name}\" telah dihapus.")
        }
    }

    fun updateBudgetCap(categoryId: String, categoryName: String, newCap: Long) {
        viewModelScope.launch {
            repository.updateBudgetCap(categoryId, newCap)
            closeSheet()
            val sym = uiState.value.currencySymbol
            val msg = if (newCap > 0L) {
                "Pagu $categoryName diatur ke ${MoneyCalculator.formatMoney(newCap, sym)}."
            } else {
                "Batas pagu $categoryName dihapus."
            }
            postNotification(NotifyKind.SUCCESS, "Pagu Diperbarui", msg)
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
                    val txDate = MoneyCalculator.toLocalDate(occurredAtMillis)
                    val targetOffset = MoneyCalculator.computeOffsetForDate(
                        referenceDate = LocalDate.now(),
                        cycleStartDay = uiState.value.cycleStartDay,
                        targetDate = txDate
                    ).coerceIn(-120, 120)
                    val currentSelectedDay = localState.value.riwayatSelectedDate
                    localState.value = localState.value.copy(
                        cycleOffset = targetOffset,
                        riwayatSelectedDate = if (currentSelectedDay != null && currentSelectedDay != txDate) txDate else currentSelectedDay
                    )
                    val note = title.trim().ifEmpty { category?.name ?: "Transaksi" }
                    val signed = if (type == TxType.EXPENSE) -amount else amount
                    val sym = uiState.value.currencySymbol
                    postNotification(
                        NotifyKind.SUCCESS,
                        if (editing == null) "Transaksi Tercatat" else "Transaksi Diperbarui",
                        "$note (${MoneyCalculator.formatMoney(signed, sym, signed = true)})"
                    )
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Transaksi Gagal", res.message)
            }
        }
    }

    fun transferBalance(fromAccountId: String, toAccountId: String, amount: Long) {
        viewModelScope.launch {
            when (val res = repository.transferBetweenAccounts(fromAccountId, toAccountId, amount)) {
                is ActionResult.Success -> {
                    closeSheet()
                    val sym = uiState.value.currencySymbol
                    postNotification(NotifyKind.SUCCESS, "Transfer Berhasil", "${MoneyCalculator.formatMoney(amount, sym)} berhasil dipindahkan.")
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Transfer Gagal", res.message)
            }
        }
    }

    fun deleteTransaction(tx: TransactionRecord) {
        viewModelScope.launch {
            repository.deleteTransaction(tx)
            closeSheet()
            postNotification(
                kind = NotifyKind.SUCCESS,
                title = "Transaksi Dihapus",
                message = "\"${tx.title}\" dihapus dan saldo disesuaikan.",
                actionLabel = if (!tx.isCreditPayment) "Urungkan" else null,
                undoTx = if (!tx.isCreditPayment) tx else null,
                autoDismissMs = 5_000L
            )
        }
    }

    fun restoreTransaction(tx: TransactionRecord) {
        viewModelScope.launch {
            repository.restoreTransaction(tx)
            postNotification(NotifyKind.SUCCESS, "Transaksi Dipulihkan", "\"${tx.title}\" dikembalikan ke riwayat.")
        }
    }

    fun deleteTransactionsBulk(txs: List<TransactionRecord>) {
        if (txs.isEmpty()) return
        viewModelScope.launch {
            txs.forEach { tx -> repository.deleteTransaction(tx) }
            postNotification(
                kind = NotifyKind.SUCCESS,
                title = "${txs.size} Transaksi Dihapus",
                message = "Saldo rekening telah disesuaikan secara otomatis."
            )
        }
    }

    // ---------- GOALS ----------
    fun saveGoal(existingId: String?, name: String, targetAmount: Long, savedAmount: Long, etaLabel: String) {
        viewModelScope.launch {
            when (val res = repository.saveGoal(existingId, name, targetAmount, savedAmount, etaLabel)) {
                is ActionResult.Success -> {
                    closeSheet()
                    postNotification(NotifyKind.SUCCESS, "Target Tersimpan", "Target \"${name.trim()}\" berhasil disimpan.")
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Gagal Menyimpan", res.message)
            }
        }
    }

    fun topUpGoal(goal: SavingsGoal, fromAccountId: String, amount: Long) {
        viewModelScope.launch {
            when (val res = repository.topUpGoal(goal.id, fromAccountId, amount)) {
                is ActionResult.Success -> {
                    closeSheet()
                    val sym = uiState.value.currencySymbol
                    postNotification(NotifyKind.SUCCESS, "Setoran Berhasil", "${MoneyCalculator.formatMoney(amount, sym)} disisihkan ke ${goal.name}.")
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Setoran Gagal", res.message)
            }
        }
    }

    fun deleteGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            repository.deleteGoal(goal.id)
            closeSheet()
            postNotification(NotifyKind.SUCCESS, "Target Dihapus", "Target \"${goal.name}\" telah dihapus.")
        }
    }

    // ---------- RECURRING BILLS ----------
    fun saveBill(
        existingId: String?,
        title: String,
        dueLabel: String,
        amount: Long,
        accountId: String,
        paymentFacilityId: String = ""
    ) {
        viewModelScope.launch {
            when (val res = repository.saveBill(existingId, title, dueLabel, amount, accountId, paymentFacilityId)) {
                is ActionResult.Success -> {
                    openSheet(ActiveSheet.RecurringBills)
                    postNotification(NotifyKind.SUCCESS, "Tagihan Tersimpan", "Tagihan \"${title.trim()}\" berhasil disimpan.")
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Gagal Menyimpan", res.message)
            }
        }
    }

    fun payBill(
        bill: RecurringBill,
        overrideAccountId: String? = null,
        overrideFacilityId: String? = null,
        overrideAmount: Long? = null,
        paidAtMillis: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            when (
                val res = repository.payRecurringBill(
                    billId = bill.id,
                    overrideAccountId = overrideAccountId,
                    overrideFacilityId = overrideFacilityId,
                    overrideAmount = overrideAmount,
                    paidAtMillis = paidAtMillis
                )
            ) {
                is ActionResult.Success -> {
                    if (uiState.value.activeSheet is ActiveSheet.PayRecurringBill) {
                        openSheet(ActiveSheet.RecurringBills)
                    }
                    val sym = uiState.value.currencySymbol
                    val paidAmt = overrideAmount ?: bill.amount
                    val facName = overrideFacilityId?.takeIf { it.isNotBlank() }
                        ?.let { fid -> uiState.value.facilitiesById[fid]?.name }
                    val msg = if (facName != null) {
                        "${bill.title} (${MoneyCalculator.formatMoney(paidAmt, sym)}) masuk tagihan $facName."
                    } else {
                        "${bill.title} (${MoneyCalculator.formatMoney(paidAmt, sym)}) berhasil dilunasi."
                    }
                    postNotification(NotifyKind.SUCCESS, "Tagihan Dibayar", msg)
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Pembayaran Gagal", res.message)
            }
        }
    }

    fun resetAllBills() {
        viewModelScope.launch {
            repository.resetAllBillsPaid()
            postNotification(NotifyKind.INFO, "Siklus Tagihan Direset", "Semua tagihan rutin kembali berstatus belum bayar.")
        }
    }

    fun deleteBill(bill: RecurringBill) {
        viewModelScope.launch {
            repository.deleteBill(bill.id)
            postNotification(NotifyKind.SUCCESS, "Tagihan Dihapus", "Tagihan \"${bill.title}\" dihapus.")
        }
    }

    // ---------- DEBTS ----------
    fun saveDebt(existingId: String?, personName: String, note: String, isReceivable: Boolean, amount: Long, dueDateLabel: String) {
        viewModelScope.launch {
            when (val res = repository.saveDebt(existingId, personName, note, isReceivable, amount, dueDateLabel)) {
                is ActionResult.Success -> {
                    openSheet(ActiveSheet.Debts)
                    postNotification(NotifyKind.SUCCESS, "Catatan Tersimpan", "Catatan \"${personName.trim()}\" berhasil disimpan.")
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Gagal Menyimpan", res.message)
            }
        }
    }

    fun payDebtInstallment(debt: DebtRecord, paymentDelta: Long) {
        viewModelScope.launch {
            when (val res = repository.payDebtInstallment(debt.id, paymentDelta)) {
                is ActionResult.Success -> {
                    openSheet(ActiveSheet.Debts)
                    val sym = uiState.value.currencySymbol
                    postNotification(NotifyKind.SUCCESS, "Cicilan Dicatat", "Pembayaran ${MoneyCalculator.formatMoney(paymentDelta, sym)} untuk ${debt.personName} tercatat.")
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Cicilan Gagal", res.message)
            }
        }
    }

    fun settleDebt(debt: DebtRecord) {
        viewModelScope.launch {
            repository.settleDebt(debt.id, !debt.settled)
            val msg = if (!debt.settled) "${debt.personName} ditandai lunas." else "${debt.personName} dibuka kembali."
            postNotification(NotifyKind.SUCCESS, "Status Diperbarui", msg)
        }
    }

    fun deleteDebt(debt: DebtRecord) {
        viewModelScope.launch {
            repository.deleteDebt(debt.id)
            postNotification(NotifyKind.SUCCESS, "Catatan Dihapus", "Catatan \"${debt.personName}\" dihapus.")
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
                    postNotification(NotifyKind.SUCCESS, "${kind.label} Tersimpan", "\"${name.trim()}\" berhasil disimpan.")
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Gagal Menyimpan", res.message)
            }
        }
    }

    fun deleteCreditFacility(facility: CreditFacility) {
        viewModelScope.launch {
            repository.deleteCreditFacility(facility.id)
            closeSheet()
            postNotification(NotifyKind.SUCCESS, "${facility.kind.label} Dihapus", "\"${facility.name}\" beserta cicilannya telah dihapus.")
        }
    }

    fun saveCreditPlan(request: CreditPlanSaveRequest) {
        viewModelScope.launch {
            when (
                val res = repository.saveCreditPlan(
                    existingId = request.existingId,
                    facilityId = request.facilityId,
                    kind = request.kind,
                    title = request.title,
                    principalAmount = request.principalAmount,
                    tenorMonths = request.tenorMonths,
                    interestRateMonthlyPct = request.interestRateMonthlyPct,
                    adminFee = request.adminFee,
                    adminFeeMode = request.adminFeeMode,
                    startYearMonth = request.startYearMonth,
                    responsiblePerson = request.responsiblePerson,
                    disburseToAccountId = request.disburseToAccountId,
                    isPreExisting = request.isPreExisting,
                    startingInstallmentNumber = request.startingInstallmentNumber,
                    purchaseDateMillis = request.purchaseDateMillis,
                    note = request.note,
                    fixedMonthlyAmount = request.fixedMonthlyAmount
                )
            ) {
                is ActionResult.Success -> {
                    if (!request.keepSheetOpen) {
                        closeSheet()
                    }
                    // Otomatis arahkan tampilan bulan di tab Cicilan jika tanggal/siklus item baru berbeda
                    runCatching { YearMonth.parse(request.startYearMonth) }.getOrNull()?.let { targetYm ->
                        val offset = PeriodResolver.cardBillingOffsetForMonth(LocalDate.now(), targetYm)
                        if (localState.value.activeTab == MainTab.CICILAN && request.existingId == null && offset in -24..24) {
                            localState.value = localState.value.copy(creditMonthOffset = offset)
                        }
                    }
                    postNotification(
                        NotifyKind.SUCCESS,
                        "${request.kind.label} Tersimpan",
                        if (request.keepSheetOpen) {
                            "\"${request.title.trim()}\" disimpan. Silakan tambah cicilan berikutnya."
                        } else {
                            "\"${request.title.trim()}\" berhasil ditambahkan ke tagihan kartu."
                        }
                    )
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Gagal Menyimpan", res.message)
            }
        }
    }

    fun deleteCreditPlan(plan: CreditPlan) {
        viewModelScope.launch {
            repository.deleteCreditPlan(plan.id)
            postNotification(
                kind = NotifyKind.SUCCESS,
                title = "Cicilan Dihapus",
                message = "\"${plan.title}\" dihapus dari daftar tagihan.",
                actionLabel = "Urungkan",
                undoPlan = plan,
                autoDismissMs = 5_000L
            )
        }
    }

    fun restoreCreditPlan(plan: CreditPlan) {
        viewModelScope.launch {
            repository.restoreCreditPlan(plan)
            postNotification(NotifyKind.SUCCESS, "Cicilan Dipulihkan", "\"${plan.title}\" dikembalikan ke tagihan kartu.")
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
                        diff < 0L -> "Lebih bayar ${MoneyCalculator.formatMoney(-diff, sym)} otomatis memotong tagihan bulan depan."
                        diff > 0L -> "Sisa ${MoneyCalculator.formatMoney(diff, sym)} otomatis berlanjut ke tagihan bulan depan."
                        else -> "Tagihan ${statement.facility.name} bulan ini lunas."
                    }
                    postNotification(NotifyKind.SUCCESS, "Pembayaran Berhasil", extraNote)
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Pembayaran Gagal", res.message)
            }
        }
    }

    // ---------- BILLING CONTACTS & STATEMENT EXPORT ----------
    fun saveBillingContact(
        existingId: String?,
        name: String,
        phone: String,
        email: String,
        note: String
    ) {
        viewModelScope.launch {
            when (val res = repository.saveBillingContact(existingId, name, phone, email, note)) {
                is ActionResult.Success -> {
                    openSheet(ActiveSheet.BillingContacts)
                    postNotification(NotifyKind.SUCCESS, "Kontak Tersimpan", "Data \"${name.trim()}\" berhasil disimpan.")
                }
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Gagal Menyimpan", res.message)
            }
        }
    }

    fun deleteBillingContact(contact: BillingContact) {
        viewModelScope.launch {
            repository.deleteBillingContact(contact.id)
            openSheet(ActiveSheet.BillingContacts)
            postNotification(NotifyKind.SUCCESS, "Kontak Dihapus", "Kontak \"${contact.name}\" dihapus dari daftar.")
        }
    }

    fun buildStatementForExport(personFilter: String): PersonBillingStatement {
        val st = uiState.value
        val normalizedKey = if (personFilter.isBlank() || personFilter.equals("semua", ignoreCase = true)) {
            "semua"
        } else {
            st.personBillingStatementsByKey.keys.firstOrNull { it.equals(personFilter.trim(), ignoreCase = true) }
                ?: personFilter.trim()
        }
        return st.personBillingStatementsByKey[normalizedKey]
            ?: CreditCalculator.buildPersonBillingStatement(
                personFilter = personFilter,
                plans = st.creditPlans,
                facilitiesById = st.facilitiesById,
                statements = st.viewedFacilityStatements,
                contacts = st.billingContacts,
                targetYearMonth = st.viewedCreditYearMonth,
                issuerName = st.displayName,
                paymentAccounts = st.accounts
            )
    }

    fun exportStatementPdf(personFilter: String, share: Boolean) {
        val stmt = buildStatementForExport(personFilter)
        viewModelScope.launch {
            _events.send(UiEvent.ExportStatementPdf(stmt, share))
        }
    }

    fun exportStatementImage(personFilter: String, share: Boolean) {
        val stmt = buildStatementForExport(personFilter)
        viewModelScope.launch {
            _events.send(UiEvent.ExportStatementImage(stmt, share))
        }
    }

    fun shareStatementText(personFilter: String) {
        val stmt = buildStatementForExport(personFilter)
        val text = CreditCalculator.buildShareableStatementText(stmt, uiState.value.currencySymbol)
        viewModelScope.launch {
            _events.send(
                UiEvent.ShareStatementText(
                    text = text,
                    phone = stmt.contact?.phone?.takeIf { it.isNotBlank() },
                    email = stmt.contact?.email?.takeIf { it.isNotBlank() },
                    subject = "Tagihan Cicilan ${stmt.periodLabel} - ${stmt.personName}"
                )
            )
        }
    }

    fun shareStatementWhatsApp(
        personFilter: String,
        attachmentMode: WhatsAppAttachmentMode = WhatsAppAttachmentMode.IMAGE
    ) {
        val stmt = buildStatementForExport(personFilter)
        val text = CreditCalculator.buildShareableStatementText(stmt, uiState.value.currencySymbol)
        viewModelScope.launch {
            _events.send(
                UiEvent.ShareStatementWhatsApp(
                    statement = stmt,
                    text = text,
                    phone = stmt.contact?.phone?.takeIf { it.isNotBlank() },
                    attachmentMode = attachmentMode
                )
            )
        }
    }

    // ---------- PREFERENCES, CSV & JSON BACKUP ----------
    fun saveProfile(displayName: String, ledgerSubtitle: String) {
        val cleanName = displayName.trim()
        if (cleanName.isEmpty()) {
            postNotification(NotifyKind.ERROR, "Gagal Menyimpan", "Nama tampilan tidak boleh kosong.")
            return
        }
        viewModelScope.launch {
            repository.setProfile(cleanName, ledgerSubtitle)
            closeSheet()
            postNotification(NotifyKind.SUCCESS, "Profil Diperbarui", "Nama buku kas diubah ke \"$cleanName\".")
        }
    }

    fun saveCurrency(symbol: String) {
        val clean = symbol.trim()
        if (clean.isEmpty()) {
            postNotification(NotifyKind.ERROR, "Gagal Menyimpan", "Simbol mata uang tidak boleh kosong.")
            return
        }
        viewModelScope.launch {
            repository.setCurrencySymbol(clean)
            closeSheet()
            postNotification(NotifyKind.SUCCESS, "Mata Uang Diubah", "Simbol mata uang aktif: $clean.")
        }
    }

    fun togglePrivacyMask() {
        val next = !uiState.value.hideAmounts
        viewModelScope.launch {
            repository.setHideAmounts(next)
            postNotification(
                NotifyKind.INFO,
                if (next) "Mode Privasi Aktif" else "Nominal Ditampilkan",
                if (next) "Seluruh angka saldo disamarkan." else "Seluruh angka saldo ditampilkan kembali."
            )
        }
    }

    fun setPalette(palette: AppPalette) {
        viewModelScope.launch {
            repository.setPalette(palette)
            postNotification(NotifyKind.SUCCESS, "Tema Warna Diubah", "Palet ${palette.label} diterapkan.")
        }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch {
            repository.setThemePreference(theme)
            postNotification(NotifyKind.SUCCESS, "Tampilan Diubah", "Mode ${theme.label} diterapkan.")
        }
    }

    fun setCycleStartDay(day: Int) {
        viewModelScope.launch {
            repository.setCycleStartDay(day)
            localState.value = localState.value.copy(cycleOffset = 0)
            closeSheet()
            postNotification(NotifyKind.SUCCESS, "Siklus Diperbarui", "Siklus bulanan dimulai tiap tanggal $day.")
        }
    }

    fun setBiometricLock(enabled: Boolean) {
        viewModelScope.launch {
            repository.setBiometricLock(enabled)
            postNotification(
                NotifyKind.SUCCESS,
                if (enabled) "Kunci Biometrik Aktif" else "Kunci Biometrik Mati",
                if (enabled) "Aplikasi akan meminta verifikasi saat dibuka kembali." else "Penguncian otomatis dimatikan."
            )
        }
    }

    fun setShowQuickActionsOnHome(show: Boolean) {
        viewModelScope.launch {
            repository.setShowQuickActionsOnHome(show)
            postNotification(
                NotifyKind.INFO,
                "Tata Letak Beranda",
                if (show) "Menu cepat Beranda ditampilkan." else "Menu cepat Beranda disembunyikan."
            )
        }
    }

    fun setShowBudgetOnHome(show: Boolean) {
        viewModelScope.launch {
            repository.setShowBudgetOnHome(show)
            postNotification(
                NotifyKind.INFO,
                "Tata Letak Beranda",
                if (show) "Ringkasan pagu anggaran ditampilkan di Beranda." else "Ringkasan pagu anggaran disembunyikan dari Beranda."
            )
        }
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoCheckUpdates(enabled)
            if (enabled) {
                startupUpdateChecked = false
                checkForUpdates(manual = false, autoDownload = uiState.value.autoDownloadUpdates)
                postNotification(NotifyKind.SUCCESS, "Cek Otomatis Aktif", "Pembaruan versi terbaru akan dicek saat aplikasi dibuka.")
            } else {
                postNotification(NotifyKind.INFO, "Cek Otomatis Mati", "Anda tetap bisa memeriksa update secara manual di menu Akun.")
            }
        }
    }

    fun setAutoDownloadUpdates(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoDownloadUpdates(enabled)
            if (enabled && !uiState.value.autoCheckUpdates) {
                repository.setAutoCheckUpdates(true)
            }
            if (enabled) {
                postNotification(
                    NotifyKind.SUCCESS,
                    "Unduh Otomatis Aktif",
                    "Jika ada rilis baru, berkas APK akan otomatis diunduh dan siap dipasang."
                )
                val available = updateStateFlow.value.availableRelease
                if (available != null && updateManager.getExistingCachedApkAsync(available.tagName) == null) {
                    startDownloadAndInstall(available)
                }
            } else {
                postNotification(
                    NotifyKind.INFO,
                    "Unduh Otomatis Mati",
                    "Pembaruan baru hanya akan memberi notifikasi tanpa mengunduh otomatis."
                )
            }
        }
    }

    fun updateSystemPermissions(notificationGranted: Boolean, installGranted: Boolean) {
        localState.value = localState.value.copy(
            notificationPermissionGranted = notificationGranted,
            installPermissionGranted = installGranted
        )
    }

    fun setBillRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                repository.setBillRemindersEnabled(true)
                if (!localState.value.notificationPermissionGranted) {
                    _events.send(UiEvent.RequestNotificationPermission)
                } else {
                    postNotification(
                        NotifyKind.SUCCESS,
                        "Pengingat Tagihan Aktif",
                        "Notifikasi pengingat jatuh tempo kartu & tagihan rutin aktif tiap pagi."
                    )
                }
            } else {
                repository.setBillRemindersEnabled(false)
                postNotification(
                    NotifyKind.INFO,
                    "Pengingat Tagihan Mati",
                    "Notifikasi pengingat tagihan dinonaktifkan."
                )
            }
        }
    }

    fun requestNotificationPermission() {
        viewModelScope.launch {
            _events.send(UiEvent.RequestNotificationPermission)
        }
    }

    fun openNotificationSettings() {
        viewModelScope.launch {
            _events.send(UiEvent.OpenNotificationSettings)
        }
    }

    fun openInstallPermissionSettings() {
        viewModelScope.launch {
            _events.send(UiEvent.OpenInstallPermissionSettings)
        }
    }

    fun triggerManualBillReminder() {
        viewModelScope.launch {
            _events.send(UiEvent.TriggerManualBillReminder)
        }
    }

    fun setHomeQuickActions(actions: List<QuickActionId>) {
        viewModelScope.launch {
            repository.setHomeQuickActions(actions)
            closeSheet()
            postNotification(NotifyKind.SUCCESS, "Menu Cepat Disimpan", "Susunan menu cepat Beranda diperbarui.")
        }
    }

    fun setHomePinnedFacilityIds(facilityIds: List<String>) {
        viewModelScope.launch {
            repository.setHomePinnedFacilityIds(facilityIds)
            closeSheet()
            postNotification(
                NotifyKind.SUCCESS,
                "Kartu Beranda Disimpan",
                "Maksimal 2 kartu pilihan akan tampil ringkas di Beranda."
            )
        }
    }

    fun setHomeBudgetCategoryIds(categoryIds: List<String>) {
        viewModelScope.launch {
            repository.setHomeBudgetCategoryIds(categoryIds)
            closeSheet()
            postNotification(
                NotifyKind.SUCCESS,
                "Prioritas Anggaran Disimpan",
                if (categoryIds.isEmpty()) {
                    "Anggaran Beranda kembali ke urutan otomatis."
                } else {
                    "${categoryIds.size} kategori anggaran prioritas ditampilkan di Beranda."
                }
            )
        }
    }

    fun markBiometricPromptShown() {
        viewModelScope.launch { repository.setBiometricPromptShown() }
    }

    fun setWeeklyAutoBackup(enabled: Boolean) {
        viewModelScope.launch {
            repository.setWeeklyAutoBackupEnabled(enabled)
            _events.send(UiEvent.SyncWeeklyAutoBackup(enabled))
            postNotification(
                kind = if (enabled) NotifyKind.SUCCESS else NotifyKind.INFO,
                title = if (enabled) "Auto-Backup Mingguan Aktif" else "Auto-Backup Mingguan Mati",
                message = if (enabled) {
                    "Salinan JSON akan dibuat otomatis tiap 7 hari di penyimpanan lokal."
                } else {
                    "Pencadangan otomatis mingguan dinonaktifkan."
                }
            )
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            localState.value = LocalNavState()
            postNotification(NotifyKind.SUCCESS, "Data Dikosongkan", "Seluruh data buku kas berhasil dihapus.")
        }
    }

    fun shareCsv(onlyActiveCycle: Boolean = false) {
        val state = uiState.value
        val list = if (onlyActiveCycle) state.viewedCycleStats.cycleTransactions else state.allTransactions
        if (list.isEmpty()) {
            postNotification(NotifyKind.ERROR, "Tidak Ada Data", "Belum ada mutasi transaksi untuk diekspor ke CSV.")
            return
        }
        viewModelScope.launch {
            try {
                val csv = MoneyCalculator.buildCsvReport(list, state.accountsById)
                pendingCsvContent = csv
                val ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm"))
                closeSheet()
                _events.send(UiEvent.SaveCsvFile("transaksi-$ts.csv"))
            } catch (e: Exception) {
                postNotification(NotifyKind.ERROR, "Ekspor CSV Gagal", "Gagal menyiapkan laporan CSV: ${e.message ?: "kesalahan sistem"}")
            }
        }
    }

    fun triggerExportBackup() {
        viewModelScope.launch {
            try {
                val json = repository.exportBackupJson()
                pendingBackupJson = json
                val ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm"))
                closeSheet()
                _events.send(UiEvent.SaveBackupFile("backup-$ts.json"))
            } catch (e: Exception) {
                postNotification(NotifyKind.ERROR, "Backup Gagal", "Gagal menyiapkan file backup: ${e.message ?: "kesalahan sistem"}")
            }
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
                is ActionResult.Success -> postNotification(NotifyKind.SUCCESS, "Pemulihan Berhasil", "Seluruh data dan pengaturan berhasil dipulihkan.")
                is ActionResult.Failure -> postNotification(NotifyKind.ERROR, "Pemulihan Gagal", res.message)
            }
        }
    }

    companion object {
        fun factory(
            repository: MoneyRepository,
            updateManager: AppUpdateManager
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MoneyTrackerViewModel(repository, updateManager) as T
                }
            }
    }
}
