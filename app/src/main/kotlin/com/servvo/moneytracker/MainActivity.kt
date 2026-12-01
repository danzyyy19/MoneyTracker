package com.servvo.moneytracker

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.servvo.moneytracker.domain.Account
import com.servvo.moneytracker.domain.AccountKind
import com.servvo.moneytracker.domain.AppPalette
import com.servvo.moneytracker.domain.CategoryIconKey
import com.servvo.moneytracker.domain.CategoryItem
import com.servvo.moneytracker.domain.DebtRecord
import com.servvo.moneytracker.domain.MainTab
import com.servvo.moneytracker.domain.MoneyCalculator
import com.servvo.moneytracker.domain.QuickActionId
import com.servvo.moneytracker.domain.RecurringBill
import com.servvo.moneytracker.domain.SavingsGoal
import com.servvo.moneytracker.domain.ThemePreference
import com.servvo.moneytracker.domain.TransactionRecord
import com.servvo.moneytracker.domain.TxType
import com.servvo.moneytracker.ui.ActiveSheet
import com.servvo.moneytracker.ui.ChartPeriodMode
import com.servvo.moneytracker.ui.MoneyTrackerUiState
import com.servvo.moneytracker.ui.MoneyTrackerViewModel
import com.servvo.moneytracker.ui.RiwayatTypeFilter
import com.servvo.moneytracker.ui.UiEvent
import com.servvo.moneytracker.ui.components.BrandLogoMark
import com.servvo.moneytracker.ui.components.MoneyBottomSheets
import com.servvo.moneytracker.ui.components.NavTabVector
import com.servvo.moneytracker.ui.components.PlusVector
import com.servvo.moneytracker.ui.components.PrimaryActionButton
import com.servvo.moneytracker.ui.screens.AkunScreen
import com.servvo.moneytracker.ui.screens.BerandaScreen
import com.servvo.moneytracker.ui.screens.CatatanScreen
import com.servvo.moneytracker.ui.screens.RiwayatScreen
import com.servvo.moneytracker.ui.theme.MoneyTheme
import com.servvo.moneytracker.ui.theme.MoneyTrackerTheme
import java.time.LocalDate

@Immutable
data class MoneyActions(
    val onSelectTab: (MainTab) -> Unit = {},
    val onSelectPocket: (String) -> Unit = {},
    val onTogglePrivacy: () -> Unit = {},
    val onQuickAction: (QuickActionId) -> Unit = {},
    val onOpenAddTransaction: (TxType) -> Unit = {},
    val onStepCycle: (Int) -> Unit = {},
    val onUpdateQuery: (String) -> Unit = {},
    val onSelectRiwayatType: (RiwayatTypeFilter) -> Unit = {},
    val onSelectRiwayatAccount: (String) -> Unit = {},
    val onSelectChartMode: (ChartPeriodMode) -> Unit = {},
    val onSelectBar: (Int) -> Unit = {},
    val onOpenSheet: (ActiveSheet) -> Unit = {},
    val onCloseSheet: () -> Unit = {},
    val onSaveAccount: (String?, String, String, String, AccountKind, Long) -> Unit = { _, _, _, _, _, _ -> },
    val onDeleteAccount: (Account) -> Unit = {},
    val onSaveCategory: (String?, String, Boolean, CategoryIconKey, Long, Boolean) -> Unit = { _, _, _, _, _, _ -> },
    val onDeleteCategory: (CategoryItem) -> Unit = {},
    val onAddBasicCategories: () -> Unit = {},
    val onUpdateBudgetCap: (String, String, Long) -> Unit = { _, _, _ -> },
    val onSaveTransaction: (TransactionRecord?, TxType, Long, CategoryItem?, String, String, Long) -> Unit = { _, _, _, _, _, _, _ -> },
    val onDeleteTransaction: (TransactionRecord) -> Unit = {},
    val onTransfer: (String, String, Long) -> Unit = { _, _, _ -> },
    val onSaveGoal: (String?, String, Long, Long, String) -> Unit = { _, _, _, _, _ -> },
    val onTopUpGoal: (SavingsGoal, String, Long) -> Unit = { _, _, _ -> },
    val onDeleteGoal: (SavingsGoal) -> Unit = {},
    val onSaveBill: (String?, String, String, Long, String) -> Unit = { _, _, _, _, _ -> },
    val onPayBill: (RecurringBill, String?) -> Unit = { _, _ -> },
    val onResetAllBills: () -> Unit = {},
    val onDeleteBill: (RecurringBill) -> Unit = {},
    val onSaveDebt: (String?, String, String, Boolean, Long) -> Unit = { _, _, _, _, _ -> },
    val onSettleDebt: (DebtRecord) -> Unit = {},
    val onDeleteDebt: (DebtRecord) -> Unit = {},
    val onSaveProfile: (String, String) -> Unit = { _, _ -> },
    val onSaveCurrency: (String) -> Unit = {},
    val onSelectPalette: (AppPalette) -> Unit = {},
    val onSelectTheme: (ThemePreference) -> Unit = {},
    val onSetCycleDay: (Int) -> Unit = {},
    val onToggleBiometric: (Boolean) -> Unit = {},
    val onToggleQuickActionsHome: (Boolean) -> Unit = {},
    val onToggleBudgetHome: (Boolean) -> Unit = {},
    val onResetAllData: () -> Unit = {},
    val onShareCsv: () -> Unit = {}
)

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as MoneyTrackerApp

        setContent {
            val vm: MoneyTrackerViewModel = viewModel(
                factory = MoneyTrackerViewModel.factory(app.repository)
            )
            val state by vm.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (state.themePreference) {
                ThemePreference.SYSTEM -> systemDark
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }

            LaunchedEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
            }

            var isUnlocked by remember { mutableStateOf(false) }
            var lockEvaluated by remember { mutableStateOf(false) }

            LaunchedEffect(state.isReady, state.biometricLockEnabled) {
                if (state.isReady && !lockEvaluated) {
                    lockEvaluated = true
                    if (!state.biometricLockEnabled || !canAuthenticateWithBiometrics()) {
                        isUnlocked = true
                    } else {
                        launchBiometricPrompt(onSuccess = { isUnlocked = true })
                    }
                }
            }

            LaunchedEffect(Unit) {
                vm.events.collect { event ->
                    when (event) {
                        is UiEvent.ShowMessage -> {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val res = snackbarHostState.showSnackbar(
                                message = event.message,
                                actionLabel = if (event.undoTx != null) "Urungkan" else null,
                                duration = SnackbarDuration.Short
                            )
                            if (res == SnackbarResult.ActionPerformed && event.undoTx != null) {
                                vm.restoreTransaction(event.undoTx)
                            }
                        }
                        is UiEvent.ShareCsv -> shareCsvText(event.csvContent)
                    }
                }
            }

            val actions = remember(vm) {
                MoneyActions(
                    onSelectTab = vm::selectTab,
                    onSelectPocket = vm::selectPocket,
                    onTogglePrivacy = vm::togglePrivacyMask,
                    onQuickAction = { action ->
                        when (action) {
                            QuickActionId.KELUAR -> vm.openAddTransactionOrAccount(TxType.EXPENSE)
                            QuickActionId.MASUK -> vm.openAddTransactionOrAccount(TxType.INCOME)
                            QuickActionId.TRANSFER -> vm.openSheet(ActiveSheet.Transfer)
                            QuickActionId.ANGGARAN -> vm.selectTab(MainTab.CATATAN)
                            QuickActionId.TAGIHAN -> vm.openSheet(ActiveSheet.RecurringBills)
                            QuickActionId.TARGET -> vm.selectTab(MainTab.AKUN)
                            QuickActionId.HUTANG -> vm.openSheet(ActiveSheet.Debts)
                            QuickActionId.EKSPOR -> vm.openSheet(ActiveSheet.CsvExport)
                        }
                    },
                    onOpenAddTransaction = vm::openAddTransactionOrAccount,
                    onStepCycle = vm::stepCycle,
                    onUpdateQuery = vm::updateRiwayatQuery,
                    onSelectRiwayatType = vm::selectRiwayatType,
                    onSelectRiwayatAccount = vm::selectRiwayatAccount,
                    onSelectChartMode = vm::selectChartMode,
                    onSelectBar = vm::selectChartBar,
                    onOpenSheet = vm::openSheet,
                    onCloseSheet = vm::closeSheet,
                    onSaveAccount = vm::saveAccount,
                    onDeleteAccount = vm::deleteAccount,
                    onSaveCategory = vm::saveCategory,
                    onDeleteCategory = vm::deleteCategory,
                    onAddBasicCategories = vm::addBasicCategories,
                    onUpdateBudgetCap = vm::updateBudgetCap,
                    onSaveTransaction = vm::saveTransaction,
                    onDeleteTransaction = vm::deleteTransaction,
                    onTransfer = vm::transferBalance,
                    onSaveGoal = vm::saveGoal,
                    onTopUpGoal = vm::topUpGoal,
                    onDeleteGoal = vm::deleteGoal,
                    onSaveBill = vm::saveBill,
                    onPayBill = vm::payBill,
                    onResetAllBills = vm::resetAllBills,
                    onDeleteBill = vm::deleteBill,
                    onSaveDebt = vm::saveDebt,
                    onSettleDebt = vm::settleDebt,
                    onDeleteDebt = vm::deleteDebt,
                    onSaveProfile = vm::saveProfile,
                    onSaveCurrency = vm::saveCurrency,
                    onSelectPalette = vm::setPalette,
                    onSelectTheme = vm::setThemePreference,
                    onSetCycleDay = vm::setCycleStartDay,
                    onToggleBiometric = vm::setBiometricLock,
                    onToggleQuickActionsHome = vm::setShowQuickActionsOnHome,
                    onToggleBudgetHome = vm::setShowBudgetOnHome,
                    onResetAllData = vm::resetAllData,
                    onShareCsv = vm::shareCsv
                )
            }

            MoneyTrackerTheme(
                palette = state.palette,
                themePreference = state.themePreference
            ) {
                if (state.isReady && state.biometricLockEnabled && !isUnlocked && canAuthenticateWithBiometrics()) {
                    BiometricLockGate(
                        onUnlockClick = { launchBiometricPrompt(onSuccess = { isUnlocked = true }) }
                    )
                } else {
                    MoneyTrackerScaffold(
                        state = state,
                        snackbarHostState = snackbarHostState,
                        actions = actions
                    )
                }
            }
        }
    }

    private fun canAuthenticateWithBiometrics(): Boolean {
        val manager = BiometricManager.from(this)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        return manager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
    }

    private fun launchBiometricPrompt(onSuccess: () -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Buka MoneyTracker")
            .setSubtitle("Konfirmasi identitas untuk membuka catatan kas Anda")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()
        prompt.authenticate(info)
    }

    private fun shareCsvText(csv: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "Mutasi MoneyTracker")
            putExtra(Intent.EXTRA_TEXT, csv)
        }
        startActivity(Intent.createChooser(intent, "Ekspor Mutasi CSV"))
    }
}

@Composable
private fun BiometricLockGate(onUnlockClick: () -> Unit) {
    val c = MoneyTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.headerBg)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BrandLogoMark(modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(16.dp))
        Text(
            text = "MoneyTracker Terkunci",
            style = MaterialTheme.typography.titleMedium,
            color = c.headerFg
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Verifikasi sidik jari atau kunci perangkat",
            style = MaterialTheme.typography.bodySmall,
            color = c.headerMuted
        )
        Spacer(Modifier.height(24.dp))
        PrimaryActionButton(
            text = "Buka Kunci",
            onClick = onUnlockClick
        )
    }
}

@Composable
fun MoneyTrackerScaffold(
    state: MoneyTrackerUiState,
    snackbarHostState: SnackbarHostState,
    actions: MoneyActions
) {
    val c = MoneyTheme.colors

    BackHandler(enabled = state.activeTab != MainTab.BERANDA && state.activeSheet == null) {
        actions.onSelectTab(MainTab.BERANDA)
    }

    Scaffold(
        containerColor = c.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = c.onSurface,
                    contentColor = c.surface,
                    actionColor = c.headerArc,
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        bottomBar = {
            MoneyBottomNavBar(
                activeTab = state.activeTab,
                onSelectTab = actions.onSelectTab,
                onAddClick = { actions.onOpenAddTransaction(TxType.EXPENSE) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (state.activeTab) {
                MainTab.BERANDA -> BerandaScreen(
                    state = state,
                    onSelectPocket = actions.onSelectPocket,
                    onTogglePrivacy = actions.onTogglePrivacy,
                    onQuickAction = actions.onQuickAction,
                    onNavigateTab = actions.onSelectTab,
                    onOpenTransaction = { tx -> actions.onOpenSheet(ActiveSheet.TransactionDetail(tx)) },
                    onOpenBills = { actions.onOpenSheet(ActiveSheet.RecurringBills) },
                    onAddAccount = { actions.onOpenSheet(ActiveSheet.AddOrEditAccount(null)) },
                    onEditAccount = { acc -> actions.onOpenSheet(ActiveSheet.AddOrEditAccount(acc)) },
                    onEditBudget = { env -> actions.onOpenSheet(ActiveSheet.EditBudget(env)) },
                    onOpenCategories = { actions.onOpenSheet(ActiveSheet.ManageCategories) },
                    onOpenProfile = { actions.onOpenSheet(ActiveSheet.EditProfile) },
                    onAddTransaction = { actions.onOpenAddTransaction(TxType.EXPENSE) }
                )
                MainTab.RIWAYAT -> RiwayatScreen(
                    state = state,
                    onStepCycle = actions.onStepCycle,
                    onUpdateQuery = actions.onUpdateQuery,
                    onSelectType = actions.onSelectRiwayatType,
                    onSelectAccount = actions.onSelectRiwayatAccount,
                    onOpenTransaction = { tx -> actions.onOpenSheet(ActiveSheet.TransactionDetail(tx)) },
                    onAddTransaction = { actions.onOpenAddTransaction(TxType.EXPENSE) }
                )
                MainTab.CATATAN -> CatatanScreen(
                    state = state,
                    onSelectChartMode = actions.onSelectChartMode,
                    onSelectBar = actions.onSelectBar,
                    onStepCycle = actions.onStepCycle,
                    onEditBudget = { env -> actions.onOpenSheet(ActiveSheet.EditBudget(env)) },
                    onManageCategories = { actions.onOpenSheet(ActiveSheet.ManageCategories) },
                    onAddCategory = {
                        actions.onOpenSheet(
                            ActiveSheet.AddOrEditCategory(editing = null, defaultIncome = false, returnToManage = false)
                        )
                    },
                    onOpenBills = { actions.onOpenSheet(ActiveSheet.RecurringBills) },
                    onOpenDebts = { actions.onOpenSheet(ActiveSheet.Debts) }
                )
                MainTab.AKUN -> AkunScreen(
                    state = state,
                    onOpenSheet = actions.onOpenSheet,
                    onSelectPalette = actions.onSelectPalette,
                    onSelectTheme = actions.onSelectTheme,
                    onToggleBiometric = actions.onToggleBiometric,
                    onToggleQuickActionsHome = actions.onToggleQuickActionsHome,
                    onToggleBudgetHome = actions.onToggleBudgetHome,
                    onTogglePrivacy = actions.onTogglePrivacy
                )
            }
        }
    }

    MoneyBottomSheets(
        state = state,
        onDismiss = actions.onCloseSheet,
        onOpenSheet = actions.onOpenSheet,
        onSaveAccount = actions.onSaveAccount,
        onDeleteAccount = actions.onDeleteAccount,
        onSaveCategory = actions.onSaveCategory,
        onDeleteCategory = actions.onDeleteCategory,
        onAddBasicCategories = actions.onAddBasicCategories,
        onUpdateBudgetCap = actions.onUpdateBudgetCap,
        onSaveTransaction = actions.onSaveTransaction,
        onDeleteTransaction = actions.onDeleteTransaction,
        onTransfer = actions.onTransfer,
        onSaveGoal = actions.onSaveGoal,
        onTopUpGoal = actions.onTopUpGoal,
        onDeleteGoal = actions.onDeleteGoal,
        onSaveBill = actions.onSaveBill,
        onPayBill = actions.onPayBill,
        onResetAllBills = actions.onResetAllBills,
        onDeleteBill = actions.onDeleteBill,
        onSaveDebt = actions.onSaveDebt,
        onSettleDebt = actions.onSettleDebt,
        onDeleteDebt = actions.onDeleteDebt,
        onSaveProfile = actions.onSaveProfile,
        onSaveCurrency = actions.onSaveCurrency,
        onSetCycleDay = actions.onSetCycleDay,
        onResetAllData = actions.onResetAllData,
        onShareCsv = actions.onShareCsv
    )
}

@Composable
private fun MoneyBottomNavBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onAddClick: () -> Unit
) {
    val c = MoneyTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(78.dp)
    ) {
        // Base navigation strip anchored at bottom (leaves 14.dp overhang zone for circular dome)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(64.dp)
                .background(c.surfaceLowest)
        ) {
            HorizontalDivider(thickness = 1.dp, color = c.outlineVariant.copy(alpha = if (c.isDark) 1f else 0.7f))
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavSlotItem(
                    tab = MainTab.BERANDA,
                    active = activeTab == MainTab.BERANDA,
                    onClick = { onSelectTab(MainTab.BERANDA) },
                    modifier = Modifier.weight(1f)
                )
                NavSlotItem(
                    tab = MainTab.RIWAYAT,
                    active = activeTab == MainTab.RIWAYAT,
                    onClick = { onSelectTab(MainTab.RIWAYAT) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.weight(1f))
                NavSlotItem(
                    tab = MainTab.CATATAN,
                    active = activeTab == MainTab.CATATAN,
                    onClick = { onSelectTab(MainTab.CATATAN) },
                    modifier = Modifier.weight(1f)
                )
                NavSlotItem(
                    tab = MainTab.AKUN,
                    active = activeTab == MainTab.AKUN,
                    onClick = { onSelectTab(MainTab.AKUN) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Raised circular banking center action button (myBCA QRIS-style circular dock)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxHeight()
                .width(74.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onAddClick
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(c.surfaceLowest)
                    .border(1.dp, c.outlineVariant.copy(alpha = if (c.isDark) 1f else 0.7f), CircleShape)
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(c.primary),
                    contentAlignment = Alignment.Center
                ) {
                    PlusVector(color = c.onPrimary, modifier = Modifier.size(21.dp))
                }
            }
            Text(
                text = "Catat",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = c.primary,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun NavSlotItem(
    tab: MainTab,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (active) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .width(26.dp)
                    .height(2.5.dp)
                    .background(c.primary)
            )
        }
        NavTabVector(
            tab = tab,
            active = active,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .size(20.dp)
        )
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            color = if (active) c.primary else c.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 860)
@Composable
private fun MoneyTrackerEmptyPreview() {
    val today = LocalDate.of(2026, 11, 30)
    val cycle = MoneyCalculator.computeCyclePeriod(today, 1, 0)
    val stats = MoneyCalculator.computeCycleStats(emptyList(), emptyList(), cycle, today)
    val state = MoneyTrackerUiState(
        isReady = true,
        activeCycle = cycle,
        currentCycleStats = stats,
        viewedCycleStats = stats
    )
    MoneyTrackerTheme(palette = AppPalette.ONYX, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            actions = MoneyActions()
        )
    }
}
