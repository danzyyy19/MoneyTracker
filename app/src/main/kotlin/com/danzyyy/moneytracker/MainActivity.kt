package com.danzyyy.moneytracker

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.core.content.IntentCompat
import kotlinx.coroutines.launch
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.danzyyy.moneytracker.ui.theme.MoneyMotion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.danzyyy.moneytracker.data.AppUpdateManager
import com.danzyyy.moneytracker.data.BillReminderManager
import com.danzyyy.moneytracker.data.ExportFileManager
import com.danzyyy.moneytracker.data.ExportSavedFile
import com.danzyyy.moneytracker.data.InstallCommitEvent
import com.danzyyy.moneytracker.data.InstallLaunchResult
import com.danzyyy.moneytracker.data.MoneyInstallResultReceiver
import com.danzyyy.moneytracker.data.StatementExportResult
import com.danzyyy.moneytracker.data.WeeklyAutoBackupScheduler
import com.danzyyy.moneytracker.domain.Account
import com.danzyyy.moneytracker.domain.AccountKind
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.BillingContact
import com.danzyyy.moneytracker.domain.CategoryIconKey
import com.danzyyy.moneytracker.domain.CategoryItem
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.DebtRecord
import com.danzyyy.moneytracker.domain.FacilityStatement
import com.danzyyy.moneytracker.domain.MainTab
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.QuickActionId
import com.danzyyy.moneytracker.domain.RecurringBill
import com.danzyyy.moneytracker.domain.SavingsGoal
import com.danzyyy.moneytracker.domain.ThemePreference
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType
import com.danzyyy.moneytracker.domain.WhatsAppAttachmentMode
import com.danzyyy.moneytracker.domain.WhatsAppShareHelper
import com.danzyyy.moneytracker.ui.ActiveSheet
import com.danzyyy.moneytracker.ui.ChartPeriodMode
import com.danzyyy.moneytracker.ui.CreditPlanSaveRequest
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.MoneyTrackerViewModel
import com.danzyyy.moneytracker.ui.OverlayNotification
import com.danzyyy.moneytracker.ui.RiwayatTypeFilter
import com.danzyyy.moneytracker.ui.UiEvent
import com.danzyyy.moneytracker.ui.components.ActionOverlayBanner
import com.danzyyy.moneytracker.ui.components.AppIcon
import com.danzyyy.moneytracker.ui.components.AppIcons
import com.danzyyy.moneytracker.ui.components.BrandLogoMark
import com.danzyyy.moneytracker.ui.components.ExportSavedFallbackDialog
import com.danzyyy.moneytracker.ui.components.MoneyBottomSheets
import com.danzyyy.moneytracker.ui.components.NavTabVector
import com.danzyyy.moneytracker.ui.components.PrimaryActionButton
import com.danzyyy.moneytracker.ui.components.StatusBarScrim
import com.danzyyy.moneytracker.ui.screens.AkunScreen
import com.danzyyy.moneytracker.ui.screens.BerandaScreen
import com.danzyyy.moneytracker.ui.screens.CatatanScreen
import com.danzyyy.moneytracker.ui.screens.CicilanScreen
import com.danzyyy.moneytracker.ui.screens.RiwayatScreen
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.MoneyTrackerTheme
import com.danzyyy.moneytracker.ui.theme.rememberAnimationsEnabled
import com.danzyyy.moneytracker.widget.NearestBillWidgetUpdater
import java.io.File
import java.time.LocalDate

@Immutable
data class MoneyActions(
    val onSelectTab: (MainTab) -> Unit = {},
    val onSelectPocket: (String) -> Unit = {},
    val onTogglePrivacy: () -> Unit = {},
    val onQuickAction: (QuickActionId) -> Unit = {},
    val onOpenAddTransaction: (TxType) -> Unit = {},
    val onOpenAddCreditPlan: (CreditPlanKind) -> Unit = {},
    val onStepCycle: (Int) -> Unit = {},
    val onSelectCyclePeriod: (Int, Int, Int?) -> Unit = { _, _, _ -> },
    val onClearRiwayatDate: () -> Unit = {},
    val onSelectCreditMonth: (Int, Int) -> Unit = { _, _ -> },
    val onSelectCreditPersonFilter: (String) -> Unit = {},
    val onUpdateQuery: (String) -> Unit = {},
    val onSelectRiwayatType: (RiwayatTypeFilter) -> Unit = {},
    val onSelectRiwayatAccount: (String) -> Unit = {},
    val onSelectRiwayatCategory: (String) -> Unit = {},
    val onSelectChartMode: (ChartPeriodMode) -> Unit = {},
    val onSelectBar: (Int) -> Unit = {},
    val onOpenSheet: (ActiveSheet) -> Unit = {},
    val onCloseSheet: () -> Unit = {},
    val onDismissNotification: () -> Unit = {},
    val onNotificationAction: (OverlayNotification) -> Unit = {},
    val onSaveAccount: (String?, String, String, String, AccountKind, Long) -> Unit = { _, _, _, _, _, _ -> },
    val onDeleteAccount: (Account) -> Unit = {},
    val onSaveCategory: (String?, String, Boolean, CategoryIconKey, Long, Boolean) -> Unit = { _, _, _, _, _, _ -> },
    val onDeleteCategory: (CategoryItem) -> Unit = {},
    val onUpdateBudgetCap: (String, String, Long) -> Unit = { _, _, _ -> },
    val onSaveTransaction: (TransactionRecord?, TxType, Long, CategoryItem?, String, String, Long) -> Unit = { _, _, _, _, _, _, _ -> },
    val onDeleteTransaction: (TransactionRecord) -> Unit = {},
    val onRestoreTransaction: (TransactionRecord) -> Unit = {},
    val onDeleteTransactionsBulk: (List<TransactionRecord>) -> Unit = {},
    val onTransfer: (String, String, Long) -> Unit = { _, _, _ -> },
    val onSaveGoal: (String?, String, Long, Long, String) -> Unit = { _, _, _, _, _ -> },
    val onTopUpGoal: (SavingsGoal, String, Long) -> Unit = { _, _, _ -> },
    val onDeleteGoal: (SavingsGoal) -> Unit = {},
    val onSaveBill: (String?, String, String, Long, String, String) -> Unit = { _, _, _, _, _, _ -> },
    val onPayBill: (RecurringBill, String?, String?, Long?, Long) -> Unit = { _, _, _, _, _ -> },
    val onResetAllBills: () -> Unit = {},
    val onDeleteBill: (RecurringBill) -> Unit = {},
    val onSaveDebt: (String?, String, String, Boolean, Long, String) -> Unit = { _, _, _, _, _, _ -> },
    val onPayDebtInstallment: (DebtRecord, Long) -> Unit = { _, _ -> },
    val onSettleDebt: (DebtRecord) -> Unit = {},
    val onDeleteDebt: (DebtRecord) -> Unit = {},
    val onSaveFacility: (String?, String, CreditFacilityKind, Long, Int, Int, Long, String, Long) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    val onDeleteFacility: (CreditFacility) -> Unit = {},
    val onSaveCreditPlan: (CreditPlanSaveRequest) -> Unit = {},
    val onDeleteCreditPlan: (CreditPlan) -> Unit = {},
    val onPayFacilityStatement: (FacilityStatement, Long, String) -> Unit = { _, _, _ -> },
    val onSaveBillingContact: (String?, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    val onDeleteBillingContact: (BillingContact) -> Unit = {},
    val onSaveStatementPdf: (String) -> Unit = {},
    val onShareStatementPdf: (String) -> Unit = {},
    val onSaveStatementImage: (String) -> Unit = {},
    val onShareStatementImage: (String) -> Unit = {},
    val onShareStatementText: (String) -> Unit = {},
    val onShareStatementWhatsApp: (String, WhatsAppAttachmentMode) -> Unit = { _, _ -> },
    val onSaveProfile: (String, String) -> Unit = { _, _ -> },
    val onSaveCurrency: (String) -> Unit = {},
    val onSelectPalette: (AppPalette) -> Unit = {},
    val onSelectTheme: (ThemePreference) -> Unit = {},
    val onSetCycleDay: (Int) -> Unit = {},
    val onToggleBiometric: (Boolean) -> Unit = {},
    val onToggleQuickActionsHome: (Boolean) -> Unit = {},
    val onToggleBudgetHome: (Boolean) -> Unit = {},
    val onSaveHomeQuickActions: (List<QuickActionId>) -> Unit = {},
    val onSaveHomePinnedFacilities: (List<String>) -> Unit = {},
    val onSaveHomeBudgetCategories: (List<String>) -> Unit = {},
    val onToggleWeeklyAutoBackup: (Boolean) -> Unit = {},
    val onToggleAutoCheckUpdates: (Boolean) -> Unit = {},
    val onToggleAutoDownloadUpdates: (Boolean) -> Unit = {},
    val onToggleBillReminders: (Boolean) -> Unit = {},
    val onRequestNotificationPermission: () -> Unit = {},
    val onOpenNotificationSettings: () -> Unit = {},
    val onOpenInstallPermissionSettings: () -> Unit = {},
    val onTestBillReminder: () -> Unit = {},
    val onCheckUpdates: () -> Unit = {},
    val onDownloadUpdate: () -> Unit = {},
    val onInstallUpdate: () -> Unit = {},
    val onResetAllData: () -> Unit = {},
    val onShareCsv: (Boolean) -> Unit = {},
    val onExportBackup: () -> Unit = {},
    val onImportBackup: () -> Unit = {}
)

class MainActivity : FragmentActivity() {

    companion object {
        const val ACTION_SHORTCUT_EXPENSE = "com.danzyyy.moneytracker.SHORTCUT_EXPENSE"
        const val ACTION_SHORTCUT_INCOME = "com.danzyyy.moneytracker.SHORTCUT_INCOME"
        const val ACTION_SHORTCUT_PAY_BILL = "com.danzyyy.moneytracker.SHORTCUT_PAY_BILL"
    }

    private var pendingShortcutAction by mutableStateOf<String?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureShortcutAction(intent)
    }

    private fun captureShortcutAction(src: Intent?) {
        val act = src?.action
        if (act == ACTION_SHORTCUT_EXPENSE || act == ACTION_SHORTCUT_INCOME || act == ACTION_SHORTCUT_PAY_BILL) {
            pendingShortcutAction = act
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        captureShortcutAction(intent)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        val app = application as MoneyTrackerApp

        setContent {
            val vm: MoneyTrackerViewModel = viewModel(
                factory = MoneyTrackerViewModel.factory(app.repository, app.updateManager)
            )
            val state by vm.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current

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
            var suppressRelock by remember { mutableStateOf(false) }
            var lastSuggestedBackupName by remember { mutableStateOf(ExportFileManager.buildBackupFileName()) }
            var lastSuggestedCsvName by remember { mutableStateOf(ExportFileManager.buildCsvFileName()) }
            var fallbackSavedFile by remember { mutableStateOf<ExportSavedFile?>(null) }
            val uiScope = rememberCoroutineScope()
            var waitingInstallPermission by remember { mutableStateOf(false) }

            fun refreshSystemPermissions() {
                vm.updateSystemPermissions(
                    notificationGranted = app.billReminderManager.hasNotificationPermission(),
                    installGranted = app.updateManager.canRequestPackageInstalls()
                )
            }

            fun openNotificationSettingsScreen() {
                suppressRelock = true
                val intents = app.billReminderManager.buildNotificationSettingsIntents()
                var launched = false
                for (intent in intents) {
                    if (runCatching { startActivity(intent) }.isSuccess) {
                        launched = true
                        break
                    }
                }
                if (!launched) {
                    vm.notifyError("Pengaturan Notifikasi", "Buka Pengaturan > Aplikasi > MoneyTracker > Notifikasi.")
                }
            }

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                refreshSystemPermissions()
                if (granted && app.billReminderManager.hasNotificationPermission()) {
                    app.billReminderManager.scheduleDailyReminder()
                    vm.notifySuccess(
                        "Notifikasi Aktif",
                        "Pengingat tagihan jatuh tempo otomatis aktif setiap pagi."
                    )
                } else {
                    // Automatically direct user straight to MoneyTracker's Android Notification Settings
                    vm.notifyInfo(
                        "Aktifkan Izin Notifikasi",
                        "Nyalakan izin notifikasi MoneyTracker di Pengaturan agar pengingat tagihan muncul."
                    )
                    openNotificationSettingsScreen()
                }
            }

            fun requestOrOpenNotificationPermission() {
                if (app.billReminderManager.hasNotificationPermission()) {
                    refreshSystemPermissions()
                    app.billReminderManager.scheduleDailyReminder()
                    vm.notifySuccess("Notifikasi Sudah Aktif", "Pengingat tagihan otomatis berjalan.")
                    return
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suppressRelock = true
                    runCatching {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }.onFailure {
                        openNotificationSettingsScreen()
                    }
                } else {
                    vm.notifyInfo(
                        "Buka Izin Notifikasi",
                        "Aktifkan notifikasi MoneyTracker di halaman pengaturan berikut."
                    )
                    openNotificationSettingsScreen()
                }
            }

            val installPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                waitingInstallPermission = false
                refreshSystemPermissions()
                val pendingPath = app.updateManager.consumePendingInstallPath() ?: return@rememberLauncherForActivityResult
                if (app.updateManager.canRequestPackageInstalls()) {
                    uiScope.launch {
                        when (val res = app.updateManager.prepareInstall(pendingPath)) {
                            is InstallLaunchResult.ViewIntent -> {
                                suppressRelock = true
                                runCatching {
                                    startActivity(res.intent)
                                }.onFailure {
                                    when (val fb = app.updateManager.startFallbackInstallSession(pendingPath)) {
                                        InstallLaunchResult.SessionStarted -> suppressRelock = true
                                        is InstallLaunchResult.Error -> vm.notifyError("Pemasangan Gagal", fb.message)
                                        else -> Unit
                                    }
                                }
                            }
                            InstallLaunchResult.SessionStarted -> suppressRelock = true
                            is InstallLaunchResult.Error -> vm.notifyError("Pemasangan Gagal", res.message)
                            is InstallLaunchResult.NeedPermission -> Unit
                        }
                    }
                } else {
                    vm.notifyError("Izin Belum Aktif", "Aktifkan 'Izinkan dari sumber ini' agar pembaruan dapat dipasang.")
                }
            }

            fun openUnknownSourcesPermissionSettings(forPendingInstall: Boolean) {
                suppressRelock = true
                waitingInstallPermission = forPendingInstall
                val intents = app.updateManager.buildInstallPermissionIntents()
                var launched = false
                for (intent in intents) {
                    val attempt = runCatching {
                        if (forPendingInstall) {
                            installPermissionLauncher.launch(intent)
                        } else {
                            startActivity(intent)
                        }
                    }
                    if (attempt.isSuccess) {
                        launched = true
                        break
                    }
                }
                if (launched) {
                    vm.notifyInfo(
                        "Izin Pasang Aplikasi",
                        "Aktifkan 'Izinkan dari sumber ini' untuk MoneyTracker lalu kembali ke aplikasi."
                    )
                } else {
                    waitingInstallPermission = false
                    vm.notifyError("Izin Pemasangan", "Buka Pengaturan > Aplikasi > MoneyTracker > Pasang aplikasi tidak dikenal.")
                }
            }

            fun launchApkInstall(apkPath: String) {
                uiScope.launch {
                    when (val res = app.updateManager.prepareInstall(apkPath)) {
                        is InstallLaunchResult.ViewIntent -> {
                            suppressRelock = true
                            runCatching {
                                startActivity(res.intent)
                            }.onFailure {
                                when (val fallback = app.updateManager.startFallbackInstallSession(apkPath)) {
                                    InstallLaunchResult.SessionStarted -> suppressRelock = true
                                    is InstallLaunchResult.Error -> vm.notifyError("Pemasangan Gagal", fallback.message)
                                    else -> Unit
                                }
                            }
                        }
                        InstallLaunchResult.SessionStarted -> {
                            suppressRelock = true
                        }
                        is InstallLaunchResult.NeedPermission -> {
                            openUnknownSourcesPermissionSettings(forPendingInstall = true)
                        }
                        is InstallLaunchResult.Error -> {
                            vm.notifyError("Pemasangan Gagal", res.message)
                        }
                    }
                }
            }

            LaunchedEffect(Unit) {
                MoneyInstallResultReceiver.events.collect { commitEvent ->
                    when (commitEvent) {
                        InstallCommitEvent.Succeeded -> vm.onApkInstallCompleted(true, null)
                        InstallCommitEvent.Aborted -> vm.notifyInfo("Pemasangan Dibatalkan", "Proses pemasangan pembaruan dibatalkan.")
                        is InstallCommitEvent.Failed -> vm.onApkInstallCompleted(false, commitEvent.message)
                    }
                }
            }

            fun handleExportSaved(saved: ExportSavedFile) {
                val posted = app.exportFileManager.postExportSavedNotification(saved)
                val title = if (saved.isBackup) "Backup Tersimpan" else "CSV Tersimpan"
                if (posted) {
                    vm.notifySuccess(title, "${saved.fileName} · ${saved.folderLocation}")
                } else {
                    fallbackSavedFile = saved
                }
            }

            fun openSavedExportFile(file: ExportSavedFile) {
                suppressRelock = true
                runCatching {
                    startActivity(app.exportFileManager.buildOpenFileIntent(file))
                }.onFailure {
                    vm.notifyError("Tidak Ada Aplikasi Pembuka", "File tersimpan di ${file.folderLocation} (${file.fileName}).")
                }
            }

            fun shareSavedExportFile(file: ExportSavedFile) {
                suppressRelock = true
                runCatching {
                    startActivity(app.exportFileManager.buildShareFileIntent(file))
                }.onFailure {
                    vm.notifyError("Gagal Membagikan", it.message ?: "Tidak dapat membuka menu bagikan.")
                }
            }

            val saveBackupLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json")
            ) { uri ->
                val json = vm.consumePendingBackupJson()
                if (uri == null) {
                    vm.notifyInfo("Backup Dibatalkan", "Penyimpanan file backup tidak jadi dilanjutkan.")
                    return@rememberLauncherForActivityResult
                }
                if (json.isNullOrBlank()) {
                    vm.notifyError("Backup Gagal", "Data backup kosong atau kadaluarsa. Coba ulangi backup.")
                    return@rememberLauncherForActivityResult
                }
                uiScope.launch {
                    val result = app.exportFileManager.writeTextToDocumentUri(
                        uri = uri,
                        content = json,
                        fallbackFileName = lastSuggestedBackupName,
                        mimeType = "application/json",
                        isBackup = true
                    )
                    result.onSuccess { saved ->
                        handleExportSaved(saved)
                    }.onFailure { err ->
                        vm.notifyError("Backup Gagal", err.message ?: "Gagal menulis file backup ke penyimpanan.")
                    }
                }
            }

            val saveCsvLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("text/csv")
            ) { uri ->
                val csv = vm.consumePendingCsvContent()
                if (uri == null) {
                    vm.notifyInfo("Ekspor CSV Dibatalkan", "Penyimpanan laporan CSV tidak jadi dilanjutkan.")
                    return@rememberLauncherForActivityResult
                }
                if (csv.isNullOrBlank()) {
                    vm.notifyError("Ekspor CSV Gagal", "Data CSV kosong atau kadaluarsa. Coba ulangi ekspor.")
                    return@rememberLauncherForActivityResult
                }
                uiScope.launch {
                    val result = app.exportFileManager.writeTextToDocumentUri(
                        uri = uri,
                        content = csv,
                        fallbackFileName = lastSuggestedCsvName,
                        mimeType = "text/csv",
                        isBackup = false
                    )
                    result.onSuccess { saved ->
                        handleExportSaved(saved)
                    }.onFailure { err ->
                        vm.notifyError("Ekspor CSV Gagal", err.message ?: "Gagal menyimpan file CSV.")
                    }
                }
            }

            val openBackupLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri == null) {
                    vm.notifyInfo("Pemulihan Dibatalkan", "Tidak ada file backup yang dipilih.")
                    return@rememberLauncherForActivityResult
                }
                uiScope.launch {
                    val contentRes = app.exportFileManager.readTextFromDocumentUri(uri)
                    contentRes.onSuccess { text ->
                        vm.restoreFromJsonContent(text)
                    }.onFailure { err ->
                        vm.notifyError("Gagal Membaca File", err.message ?: "File yang dipilih tidak dapat dibaca.")
                    }
                }
            }

            DisposableEffect(lifecycleOwner, state.biometricLockEnabled) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_STOP -> {
                            if (state.biometricLockEnabled && !isChangingConfigurations && !suppressRelock) {
                                isUnlocked = false
                                lockEvaluated = false
                            }
                        }
                        Lifecycle.Event.ON_RESUME -> {
                            suppressRelock = false
                            refreshSystemPermissions()
                            if (state.billRemindersEnabled && app.billReminderManager.hasNotificationPermission()) {
                                app.billReminderManager.scheduleDailyReminder()
                            }
                            if (!waitingInstallPermission && app.updateManager.canRequestPackageInstalls()) {
                                val pendingPath = app.updateManager.consumePendingInstallPath()
                                if (pendingPath != null) {
                                    launchApkInstall(pendingPath)
                                }
                            }
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            LaunchedEffect(state.isReady, state.biometricLockEnabled, lockEvaluated) {
                if (state.isReady && !lockEvaluated) {
                    lockEvaluated = true
                    if (!state.biometricLockEnabled || !canAuthenticateWithBiometrics()) {
                        isUnlocked = true
                    } else {
                        launchBiometricPrompt(onSuccess = { isUnlocked = true })
                    }
                }
            }

            LaunchedEffect(state.isReady, isUnlocked, state.autoCheckUpdates, state.autoDownloadUpdates) {
                if (state.isReady && isUnlocked) {
                    refreshSystemPermissions()
                    if (intent?.getBooleanExtra(BillReminderManager.EXTRA_OPEN_DUE_ALERTS, false) == true) {
                        intent?.removeExtra(BillReminderManager.EXTRA_OPEN_DUE_ALERTS)
                        vm.openSheet(ActiveSheet.DueAlerts)
                    }
                    if (state.autoCheckUpdates) {
                        vm.runStartupUpdateCheck(
                            autoCheckEnabled = state.autoCheckUpdates,
                            autoDownloadEnabled = state.autoDownloadUpdates
                        )
                    }
                }
            }

            LaunchedEffect(state.isReady, state.billRemindersEnabled, state.notificationPermissionGranted) {
                if (state.isReady) {
                    if (state.billRemindersEnabled && state.notificationPermissionGranted) {
                        app.billReminderManager.scheduleDailyReminder()
                    } else if (!state.billRemindersEnabled) {
                        app.billReminderManager.cancelDailyReminder()
                    }
                }
            }

            LaunchedEffect(state.isReady, state.weeklyAutoBackupEnabled) {
                if (state.isReady) {
                    WeeklyAutoBackupScheduler.sync(this@MainActivity, state.weeklyAutoBackupEnabled)
                }
            }

            // Sinkronkan widget Glance "Tagihan terdekat" saat status tagihan berubah (Fase 5)
            LaunchedEffect(state.isReady, state.nearestUpcomingBill, state.currencySymbol) {
                if (state.isReady) {
                    NearestBillWidgetUpdater.refresh(this@MainActivity)
                }
            }

            // Tangani App Shortcuts & ketukan widget Glance (Fase 5)
            LaunchedEffect(state.isReady, isUnlocked, pendingShortcutAction) {
                val act = pendingShortcutAction ?: return@LaunchedEffect
                if (state.isReady && isUnlocked) {
                    pendingShortcutAction = null
                    when (act) {
                        ACTION_SHORTCUT_EXPENSE -> vm.openAddTransactionOrAccount(TxType.EXPENSE)
                        ACTION_SHORTCUT_INCOME -> vm.openAddTransactionOrAccount(TxType.INCOME)
                        ACTION_SHORTCUT_PAY_BILL -> {
                            val nearestId = state.nearestUpcomingBill?.facilityId
                            val nearestStmt = state.currentFacilityStatements.firstOrNull { it.facility.id == nearestId }
                                ?: state.currentFacilityStatements.firstOrNull { it.remainingToPay > 0L }
                            if (nearestStmt != null) {
                                vm.openSheet(ActiveSheet.PayFacilityBill(nearestStmt))
                            } else {
                                vm.selectTab(MainTab.CICILAN)
                            }
                        }
                    }
                }
            }

            LaunchedEffect(Unit) {
                vm.events.collect { event ->
                    when (event) {
                        is UiEvent.SaveCsvFile -> {
                            suppressRelock = true
                            lastSuggestedCsvName = event.suggestedFileName
                            runCatching {
                                saveCsvLauncher.launch(event.suggestedFileName)
                            }.onFailure { err ->
                                vm.consumePendingCsvContent()
                                vm.notifyError(
                                    "Ekspor CSV Gagal",
                                    "Pemilih file tidak tersedia di perangkat ini (${err.message ?: "error sistem"})."
                                )
                            }
                        }
                        is UiEvent.SaveBackupFile -> {
                            suppressRelock = true
                            lastSuggestedBackupName = event.suggestedFileName
                            runCatching {
                                saveBackupLauncher.launch(event.suggestedFileName)
                            }.onFailure { err ->
                                vm.consumePendingBackupJson()
                                vm.notifyError(
                                    "Backup Gagal",
                                    "Pemilih file tidak tersedia di perangkat ini (${err.message ?: "error sistem"})."
                                )
                            }
                        }
                        UiEvent.PickRestoreFile -> {
                            suppressRelock = true
                            runCatching {
                                openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            }.onFailure { err ->
                                vm.notifyError(
                                    "Pemulihan Gagal",
                                    "Tidak dapat membuka pemilih file (${err.message ?: "error sistem"})."
                                )
                            }
                        }
                        is UiEvent.InstallApkFile -> {
                            launchApkInstall(event.apkPath)
                        }
                        is UiEvent.ExportStatementPdf -> {
                            uiScope.launch {
                                val sym = state.currencySymbol
                                val res = if (event.share) {
                                    app.statementExporter.createShareablePdf(event.statement, sym)
                                } else {
                                    app.statementExporter.savePdfToDownloads(event.statement, sym)
                                }
                                when (res) {
                                    is StatementExportResult.SharedFile -> {
                                        suppressRelock = true
                                        shareExportedFile(
                                            uri = res.uri,
                                            mimeType = res.mimeType,
                                            subject = "Tagihan ${event.statement.periodLabel} - ${event.statement.personName}",
                                            recipientEmail = event.statement.contact?.email?.takeIf { it.isNotBlank() },
                                            caption = "Lembar Tagihan Bulanan ${event.statement.periodLabel} atas nama ${event.statement.personName} (MoneyTracker)"
                                        )
                                    }
                                    is StatementExportResult.SavedToDevice -> {
                                        vm.notifySuccess("PDF Tersimpan", "Disimpan di ${res.displayLocation}")
                                    }
                                    is StatementExportResult.Failure -> {
                                        vm.notifyError("Gagal Membuat PDF", res.message)
                                    }
                                }
                            }
                        }
                        is UiEvent.ExportStatementImage -> {
                            uiScope.launch {
                                val sym = state.currencySymbol
                                val res = if (event.share) {
                                    app.statementExporter.createShareableImage(event.statement, sym)
                                } else {
                                    app.statementExporter.saveImageToGallery(event.statement, sym)
                                }
                                when (res) {
                                    is StatementExportResult.SharedFile -> {
                                        suppressRelock = true
                                        shareExportedFile(
                                            uri = res.uri,
                                            mimeType = res.mimeType,
                                            subject = "Tagihan ${event.statement.periodLabel} - ${event.statement.personName}",
                                            recipientEmail = event.statement.contact?.email?.takeIf { it.isNotBlank() },
                                            caption = "Lembar Tagihan Bulanan ${event.statement.periodLabel} atas nama ${event.statement.personName} (MoneyTracker)"
                                        )
                                    }
                                    is StatementExportResult.SavedToDevice -> {
                                        vm.notifySuccess("Foto Tersimpan", "Disimpan di ${res.displayLocation}")
                                    }
                                    is StatementExportResult.Failure -> {
                                        vm.notifyError("Gagal Menyimpan Foto", res.message)
                                    }
                                }
                            }
                        }
                        is UiEvent.ShareStatementText -> {
                            suppressRelock = true
                            shareStatementTextIntent(
                                text = event.text,
                                subject = event.subject,
                                recipientEmail = event.email
                            )
                        }
                        is UiEvent.ShareStatementWhatsApp -> {
                            uiScope.launch {
                                suppressRelock = true
                                when (event.attachmentMode) {
                                    WhatsAppAttachmentMode.IMAGE -> {
                                        when (val res = app.statementExporter.createShareableImage(event.statement, state.currencySymbol)) {
                                            is StatementExportResult.SharedFile -> {
                                                shareToWhatsAppDirect(
                                                    phone = event.phone,
                                                    text = event.text,
                                                    fileUri = res.uri,
                                                    mimeType = res.mimeType
                                                )
                                            }
                                            is StatementExportResult.Failure -> {
                                                vm.notifyError("Gagal Membuat Gambar", res.message)
                                            }
                                            is StatementExportResult.SavedToDevice -> Unit
                                        }
                                    }
                                    WhatsAppAttachmentMode.PDF -> {
                                        when (val res = app.statementExporter.createShareablePdf(event.statement, state.currencySymbol)) {
                                            is StatementExportResult.SharedFile -> {
                                                shareToWhatsAppDirect(
                                                    phone = event.phone,
                                                    text = event.text,
                                                    fileUri = res.uri,
                                                    mimeType = res.mimeType
                                                )
                                            }
                                            is StatementExportResult.Failure -> {
                                                vm.notifyError("Gagal Membuat PDF", res.message)
                                            }
                                            is StatementExportResult.SavedToDevice -> Unit
                                        }
                                    }
                                    WhatsAppAttachmentMode.TEXT_ONLY -> {
                                        shareToWhatsAppDirect(
                                            phone = event.phone,
                                            text = event.text,
                                            fileUri = null,
                                            mimeType = "text/plain"
                                        )
                                    }
                                }
                            }
                        }
                        UiEvent.RequestNotificationPermission -> {
                            requestOrOpenNotificationPermission()
                        }
                        UiEvent.OpenNotificationSettings -> {
                            openNotificationSettingsScreen()
                        }
                        UiEvent.OpenInstallPermissionSettings -> {
                            openUnknownSourcesPermissionSettings(forPendingInstall = false)
                        }
                        UiEvent.TriggerManualBillReminder -> {
                            if (!app.billReminderManager.hasNotificationPermission()) {
                                requestOrOpenNotificationPermission()
                            } else {
                                uiScope.launch {
                                    val res = app.billReminderManager.checkAndPostReminder(
                                        db = app.database,
                                        preferences = app.preferences,
                                        manualCheck = true
                                    )
                                    if (res.posted) {
                                        vm.notifySuccess("Notifikasi Terkirim", "Cek panel notifikasi HP Anda sekarang.")
                                    } else {
                                        openNotificationSettingsScreen()
                                    }
                                }
                            }
                        }
                        is UiEvent.SyncWeeklyAutoBackup -> {
                            WeeklyAutoBackupScheduler.sync(this@MainActivity, event.enabled)
                        }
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
                            QuickActionId.CICILAN -> vm.selectTab(MainTab.CICILAN)
                            QuickActionId.TAGIHAN -> vm.openSheet(ActiveSheet.RecurringBills)
                            QuickActionId.ANGGARAN -> vm.openSheet(ActiveSheet.ManageCategories)
                            QuickActionId.TARGET -> vm.openSheet(ActiveSheet.AddOrEditGoal(null))
                            QuickActionId.HUTANG -> vm.openSheet(ActiveSheet.Debts)
                            QuickActionId.BACKUP -> vm.openSheet(ActiveSheet.BackupRestore)
                        }
                    },
                    onOpenAddTransaction = vm::openAddTransactionOrAccount,
                    onOpenAddCreditPlan = vm::openAddCreditPlanOrFacility,
                    onStepCycle = vm::stepCycle,
                    onSelectCyclePeriod = vm::selectCyclePeriod,
                    onClearRiwayatDate = vm::clearRiwayatSelectedDate,
                    onSelectCreditMonth = vm::selectCreditMonth,
                    onSelectCreditPersonFilter = vm::selectCreditPersonFilter,
                    onUpdateQuery = vm::updateRiwayatQuery,
                    onSelectRiwayatType = vm::selectRiwayatType,
                    onSelectRiwayatAccount = vm::selectRiwayatAccount,
                    onSelectRiwayatCategory = vm::selectRiwayatCategory,
                    onSelectChartMode = vm::selectChartMode,
                    onSelectBar = vm::selectChartBar,
                    onOpenSheet = vm::openSheet,
                    onCloseSheet = vm::closeSheet,
                    onDismissNotification = vm::dismissNotification,
                    onNotificationAction = vm::handleNotificationAction,
                    onSaveAccount = vm::saveAccount,
                    onDeleteAccount = vm::deleteAccount,
                    onSaveCategory = vm::saveCategory,
                    onDeleteCategory = vm::deleteCategory,
                    onUpdateBudgetCap = vm::updateBudgetCap,
                    onSaveTransaction = vm::saveTransaction,
                    onDeleteTransaction = vm::deleteTransaction,
                    onRestoreTransaction = vm::restoreTransaction,
                    onDeleteTransactionsBulk = vm::deleteTransactionsBulk,
                    onTransfer = vm::transferBalance,
                    onSaveGoal = vm::saveGoal,
                    onTopUpGoal = vm::topUpGoal,
                    onDeleteGoal = vm::deleteGoal,
                    onSaveBill = vm::saveBill,
                    onPayBill = vm::payBill,
                    onResetAllBills = vm::resetAllBills,
                    onDeleteBill = vm::deleteBill,
                    onSaveDebt = vm::saveDebt,
                    onPayDebtInstallment = vm::payDebtInstallment,
                    onSettleDebt = vm::settleDebt,
                    onDeleteDebt = vm::deleteDebt,
                    onSaveFacility = vm::saveCreditFacility,
                    onDeleteFacility = vm::deleteCreditFacility,
                    onSaveCreditPlan = vm::saveCreditPlan,
                    onDeleteCreditPlan = vm::deleteCreditPlan,
                    onPayFacilityStatement = vm::payFacilityStatement,
                    onSaveBillingContact = vm::saveBillingContact,
                    onDeleteBillingContact = vm::deleteBillingContact,
                    onSaveStatementPdf = { person -> vm.exportStatementPdf(person, share = false) },
                    onShareStatementPdf = { person -> vm.exportStatementPdf(person, share = true) },
                    onSaveStatementImage = { person -> vm.exportStatementImage(person, share = false) },
                    onShareStatementImage = { person -> vm.exportStatementImage(person, share = true) },
                    onShareStatementText = vm::shareStatementText,
                    onShareStatementWhatsApp = vm::shareStatementWhatsApp,
                    onSaveProfile = vm::saveProfile,
                    onSaveCurrency = vm::saveCurrency,
                    onSelectPalette = vm::setPalette,
                    onSelectTheme = vm::setThemePreference,
                    onSetCycleDay = vm::setCycleStartDay,
                    onToggleBiometric = vm::setBiometricLock,
                    onToggleQuickActionsHome = vm::setShowQuickActionsOnHome,
                    onToggleBudgetHome = vm::setShowBudgetOnHome,
                    onSaveHomeQuickActions = vm::setHomeQuickActions,
                    onSaveHomePinnedFacilities = vm::setHomePinnedFacilityIds,
                    onSaveHomeBudgetCategories = vm::setHomeBudgetCategoryIds,
                    onToggleWeeklyAutoBackup = vm::setWeeklyAutoBackup,
                    onToggleAutoCheckUpdates = vm::setAutoCheckUpdates,
                    onToggleAutoDownloadUpdates = vm::setAutoDownloadUpdates,
                    onToggleBillReminders = vm::setBillRemindersEnabled,
                    onRequestNotificationPermission = vm::requestNotificationPermission,
                    onOpenNotificationSettings = vm::openNotificationSettings,
                    onOpenInstallPermissionSettings = vm::openInstallPermissionSettings,
                    onTestBillReminder = vm::triggerManualBillReminder,
                    onCheckUpdates = { vm.checkForUpdates(manual = true) },
                    onDownloadUpdate = { vm.startDownloadAndInstall() },
                    onInstallUpdate = vm::triggerInstallDownloadedApk,
                    onResetAllData = vm::resetAllData,
                    onShareCsv = vm::shareCsv,
                    onExportBackup = vm::triggerExportBackup,
                    onImportBackup = vm::triggerPickRestoreFile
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
                        actions = actions
                    )
                    // Tawarkan biometrik 1x saat pertama buka jika perangkat mendukung (Fase 3.6)
                    if (
                        state.isReady &&
                        isUnlocked &&
                        !state.biometricLockEnabled &&
                        !state.biometricPromptShown &&
                        canAuthenticateWithBiometrics()
                    ) {
                        val dialogColors = MoneyTheme.colors
                        AlertDialog(
                            onDismissRequest = { vm.markBiometricPromptShown() },
                            containerColor = dialogColors.surfaceLowest,
                            titleContentColor = dialogColors.onSurface,
                            textContentColor = dialogColors.onSurfaceVariant,
                            title = { Text("Lindungi Catatan Keuangan?") },
                            text = {
                                Text("Aktifkan kunci biometrik atau PIN perangkat agar saldo dan riwayat Anda tetap pribadi.")
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        vm.markBiometricPromptShown()
                                        launchBiometricPrompt(onSuccess = {
                                            vm.setBiometricLock(true)
                                        })
                                    }
                                ) {
                                    Text("Aktifkan", color = dialogColors.primary, fontWeight = FontWeight.Bold)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { vm.markBiometricPromptShown() }) {
                                    Text("Nanti Saja", color = dialogColors.onSurfaceVariant)
                                }
                            }
                        )
                    }
                    fallbackSavedFile?.let { saved ->
                        ExportSavedFallbackDialog(
                            title = if (saved.isBackup) "Backup Tersimpan" else "Laporan CSV Tersimpan",
                            fileName = saved.fileName,
                            folderLocation = saved.folderLocation,
                            onOpen = {
                                fallbackSavedFile = null
                                openSavedExportFile(saved)
                            },
                            onShare = {
                                fallbackSavedFile = null
                                shareSavedExportFile(saved)
                            },
                            onDismiss = { fallbackSavedFile = null }
                        )
                    }
                }
            }
        }
    }

    private fun canAuthenticateWithBiometrics(): Boolean {
        return runCatching {
            val manager = BiometricManager.from(this)
            val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
            manager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
        }.getOrDefault(false)
    }

    private fun launchBiometricPrompt(onSuccess: () -> Unit) {
        runCatching {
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
    }

    private fun shareExportedFile(
        uri: android.net.Uri,
        mimeType: String,
        subject: String,
        recipientEmail: String?,
        caption: String
    ) {
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, caption)
                if (!recipientEmail.isNullOrBlank()) {
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(recipientEmail))
                }
                clipData = android.content.ClipData.newRawUri(subject, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Bagikan Tagihan"))
        }
    }

    private fun resolveWhatsAppPackage(): String? {
        val candidates = listOf("com.whatsapp", "com.whatsapp.w4b")
        return candidates.firstOrNull { pkg ->
            runCatching { packageManager.getPackageInfo(pkg, 0) }.isSuccess
        }
    }

    private fun shareToWhatsAppDirect(
        phone: String?,
        text: String,
        fileUri: android.net.Uri?,
        mimeType: String
    ) {
        val waPkg = resolveWhatsAppPackage()
        val jid = WhatsAppShareHelper.buildWhatsAppJid(phone)

        if (fileUri != null) {
            if (waPkg != null) {
                runCatching {
                    grantUriPermission(waPkg, fileUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val waIntent = Intent(Intent.ACTION_SEND).apply {
                    type = mimeType
                    setPackage(waPkg)
                    putExtra(Intent.EXTRA_STREAM, fileUri)
                    putExtra(Intent.EXTRA_TEXT, text)
                    if (jid != null) {
                        putExtra("jid", jid)
                    }
                    clipData = android.content.ClipData.newRawUri("Tagihan MoneyTracker", fileUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                if (runCatching { startActivity(waIntent) }.isSuccess) return
            }
            shareExportedFile(
                uri = fileUri,
                mimeType = mimeType,
                subject = "Tagihan Cicilan MoneyTracker",
                recipientEmail = null,
                caption = text
            )
            return
        }

        // Teks langsung ke kontak WhatsApp via wa.me/<nomor>?text=...
        val directUrl = WhatsAppShareHelper.buildWhatsAppDirectUrl(phone, text)
        if (directUrl != null) {
            val viewIntent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(directUrl)).apply {
                if (waPkg != null) setPackage(waPkg)
            }
            if (runCatching { startActivity(viewIntent) }.isSuccess) return
            // Fallback ke browser / handler default untuk wa.me
            if (runCatching { startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(directUrl))) }.isSuccess) return
        }

        if (waPkg != null) {
            val waText = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage(waPkg)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            if (runCatching { startActivity(waText) }.isSuccess) return
        }
        shareStatementTextIntent(text = text, subject = "Tagihan Cicilan MoneyTracker", recipientEmail = null)
    }

    private fun shareStatementTextIntent(
        text: String,
        subject: String,
        recipientEmail: String?
    ) {
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, text)
                if (!recipientEmail.isNullOrBlank()) {
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(recipientEmail))
                }
            }
            startActivity(Intent.createChooser(intent, "Kirim Rincian Tagihan"))
        }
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
        BrandLogoMark(modifier = Modifier.size(58.dp))
        Spacer(Modifier.height(16.dp))
        Text(
            text = "MoneyTracker Terkunci",
            style = MaterialTheme.typography.titleLarge,
            color = c.headerFg
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Verifikasi sidik jari atau PIN perangkat",
            style = MaterialTheme.typography.bodyMedium,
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
    actions: MoneyActions
) {
    val c = MoneyTheme.colors
    val animationsEnabled = rememberAnimationsEnabled()
    val haptics = LocalHapticFeedback.current

    BackHandler(enabled = state.activeTab != MainTab.BERANDA && state.activeSheet == null) {
        actions.onSelectTab(MainTab.BERANDA)
    }

    val quickRecordFab: @Composable (Modifier) -> Unit = { fabModifier ->
        FloatingActionButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                actions.onOpenAddTransaction(TxType.EXPENSE)
            },
            shape = MoneyRadius.mdShape,
            containerColor = c.primary,
            contentColor = c.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 2.dp,
                pressedElevation = 4.dp
            ),
            modifier = fabModifier
                .size(48.dp)
                .semantics { contentDescription = "Catat cepat" }
        ) {
            AppIcon(
                resId = AppIcons.Plus,
                tint = c.onPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 600.dp

        val tabContent: @Composable (Modifier) -> Unit = { contentModifier ->
            Crossfade(
                targetState = state.activeTab,
                animationSpec = MoneyMotion.mediumTween(animationsEnabled),
                modifier = contentModifier,
                label = "mainTabCrossfade"
            ) { tab ->
                when (tab) {
                    MainTab.BERANDA -> BerandaScreen(
                        state = state,
                        onSelectPocket = actions.onSelectPocket,
                        onTogglePrivacy = actions.onTogglePrivacy,
                        onQuickAction = actions.onQuickAction,
                        onNavigateTab = actions.onSelectTab,
                        onOpenTransaction = { tx -> actions.onOpenSheet(ActiveSheet.TransactionDetail(tx)) },
                        onOpenBills = { actions.onOpenSheet(ActiveSheet.DueAlerts) },
                        onAddAccount = { actions.onOpenSheet(ActiveSheet.AddOrEditAccount(null)) },
                        onEditAccount = { acc -> actions.onOpenSheet(ActiveSheet.AddOrEditAccount(acc)) },
                        onEditBudget = { env -> actions.onOpenSheet(ActiveSheet.EditBudget(env)) },
                        onOpenCategories = { actions.onOpenSheet(ActiveSheet.ManageCategories) },
                        onOpenProfile = { actions.onOpenSheet(ActiveSheet.EditProfile) },
                        onAddExpense = { actions.onOpenAddTransaction(TxType.EXPENSE) },
                        onAddIncome = { actions.onOpenAddTransaction(TxType.INCOME) },
                        onPayFacility = { stmt -> actions.onOpenSheet(ActiveSheet.PayFacilityBill(stmt)) },
                        onOpenFacilityDetail = { facId -> actions.onOpenSheet(ActiveSheet.FacilityDetail(facId)) },
                        onAddFacility = { actions.onOpenSheet(ActiveSheet.AddOrEditFacility(null, CreditFacilityKind.CREDIT_CARD)) },
                        onCustomizeQuickActions = { actions.onOpenSheet(ActiveSheet.CustomizeQuickActions) },
                        onCustomizeHomeCards = { actions.onOpenSheet(ActiveSheet.CustomizeHomeCards) },
                        onCustomizeHomeBudgets = { actions.onOpenSheet(ActiveSheet.CustomizeHomeBudgets) }
                    )
                    MainTab.RIWAYAT -> RiwayatScreen(
                        state = state,
                        onSelectPeriod = actions.onSelectCyclePeriod,
                        onClearSelectedDate = actions.onClearRiwayatDate,
                        onUpdateQuery = actions.onUpdateQuery,
                        onSelectType = actions.onSelectRiwayatType,
                        onSelectAccount = actions.onSelectRiwayatAccount,
                        onSelectCategory = actions.onSelectRiwayatCategory,
                        onOpenTransaction = { tx -> actions.onOpenSheet(ActiveSheet.TransactionDetail(tx)) },
                        onEditTransaction = { tx -> actions.onOpenSheet(ActiveSheet.AddOrEditTransaction(initialType = tx.type, editing = tx)) },
                        onDeleteTransaction = actions.onDeleteTransaction,
                        onRestoreTransaction = actions.onRestoreTransaction,
                        onDeleteTransactionsBulk = actions.onDeleteTransactionsBulk,
                        onAddTransaction = { actions.onOpenAddTransaction(TxType.EXPENSE) },
                        onExportCsv = { actions.onOpenSheet(ActiveSheet.CsvExport) }
                    )
                    MainTab.CICILAN -> CicilanScreen(
                        state = state,
                        onSelectMonthYear = actions.onSelectCreditMonth,
                        onSelectPersonFilter = actions.onSelectCreditPersonFilter,
                        onAddFacility = { kind -> actions.onOpenSheet(ActiveSheet.AddOrEditFacility(null, kind)) },
                        onEditFacility = { fac -> actions.onOpenSheet(ActiveSheet.AddOrEditFacility(fac, fac.kind)) },
                        onOpenFacilityDetail = { facId -> actions.onOpenSheet(ActiveSheet.FacilityDetail(facId)) },
                        onAddPlan = { facId, kind ->
                            if (facId != null) {
                                actions.onOpenSheet(ActiveSheet.AddOrEditCreditPlan(defaultFacilityId = facId, defaultKind = kind))
                            } else {
                                actions.onOpenAddCreditPlan(kind)
                            }
                        },
                        onEditPlan = { plan ->
                            actions.onOpenSheet(ActiveSheet.CreditPlanDetail(planId = plan.id))
                        },
                        onPayStatement = { stmt -> actions.onOpenSheet(ActiveSheet.PayFacilityBill(stmt)) },
                        onOpenBillingContacts = { actions.onOpenSheet(ActiveSheet.BillingContacts) },
                        onOpenExportStatement = { person -> actions.onOpenSheet(ActiveSheet.ExportBillingStatement(person)) },
                        onShareWhatsApp = { person -> actions.onShareStatementWhatsApp(person, WhatsAppAttachmentMode.IMAGE) },
                        onOpenRecurringBills = { actions.onOpenSheet(ActiveSheet.RecurringBills) },
                        onOpenDebts = { actions.onOpenSheet(ActiveSheet.Debts) }
                    )
                    MainTab.ANALISIS -> CatatanScreen(
                        state = state,
                        onSelectChartMode = actions.onSelectChartMode,
                        onSelectBar = actions.onSelectBar,
                        onSelectPeriod = actions.onSelectCyclePeriod,
                        onEditBudget = { env -> actions.onOpenSheet(ActiveSheet.EditBudget(env)) },
                        onManageCategories = { actions.onOpenSheet(ActiveSheet.ManageCategories) },
                        onAddCategory = {
                            actions.onOpenSheet(
                                ActiveSheet.AddOrEditCategory(editing = null, defaultIncome = false, returnToManage = false)
                            )
                        }
                    )
                    MainTab.AKUN -> AkunScreen(
                        state = state,
                        onOpenSheet = actions.onOpenSheet,
                        onSelectPalette = actions.onSelectPalette,
                        onSelectTheme = actions.onSelectTheme,
                        onToggleBiometric = actions.onToggleBiometric,
                        onToggleQuickActionsHome = actions.onToggleQuickActionsHome,
                        onToggleBudgetHome = actions.onToggleBudgetHome,
                        onToggleAutoCheckUpdates = actions.onToggleAutoCheckUpdates,
                        onToggleAutoDownloadUpdates = actions.onToggleAutoDownloadUpdates,
                        onToggleBillReminders = actions.onToggleBillReminders,
                        onToggleWeeklyAutoBackup = actions.onToggleWeeklyAutoBackup,
                        onRequestNotificationPermission = actions.onRequestNotificationPermission,
                        onOpenNotificationSettings = actions.onOpenNotificationSettings,
                        onOpenInstallPermissionSettings = actions.onOpenInstallPermissionSettings,
                        onTestBillReminder = actions.onTestBillReminder,
                        onCheckUpdates = actions.onCheckUpdates,
                        onDownloadOrInstallUpdate = {
                            if (state.updateState.downloadedApkPath != null) actions.onInstallUpdate()
                            else actions.onDownloadUpdate()
                        },
                        onTogglePrivacy = actions.onTogglePrivacy
                    )
                }
            }
        }

        if (isExpandedWidth) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(c.surface)
            ) {
                MoneyNavigationRail(
                    activeTab = state.activeTab,
                    unpaidCreditCount = state.unpaidCreditStatementsCount,
                    onSelectTab = actions.onSelectTab
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .navigationBarsPadding()
                        .imePadding(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    tabContent(
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = 840.dp)
                            .fillMaxWidth()
                    )
                    quickRecordFab(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(MoneySpacing.lg)
                    )
                }
            }
        } else {
            val hasCicilanStickyBar = state.activeTab == MainTab.CICILAN &&
                state.viewedFacilityStatements.isNotEmpty() &&
                (state.totalViewedCreditRemaining > 0L || state.totalViewedOverpaymentCredit > 0L)
            Scaffold(
                containerColor = c.surfaceLowest,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                floatingActionButton = {
                    quickRecordFab(
                        Modifier.padding(bottom = if (hasCicilanStickyBar) 72.dp else 0.dp)
                    )
                },
                bottomBar = {
                    MoneyBottomNavBar(
                        activeTab = state.activeTab,
                        unpaidCreditCount = state.unpaidCreditStatementsCount,
                        onSelectTab = actions.onSelectTab
                    )
                }
            ) { innerPadding ->
                tabContent(
                    Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                        .consumeWindowInsets(innerPadding)
                        .imePadding()
                )
            }
        }

        // Scrim pelindung status bar agar konten yang digulir tidak menimpa ikon sistem
        StatusBarScrim(
            modifier = Modifier.align(Alignment.TopCenter),
            color = c.headerBg
        )

        if (state.activeSheet == null) {
            ActionOverlayBanner(
                notification = state.overlayNotification,
                onActionClick = actions.onNotificationAction,
                onDismiss = actions.onDismissNotification,
                applyStatusBarPadding = true,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }

    MoneyBottomSheets(
        state = state,
        onDismiss = actions.onCloseSheet,
        onOpenSheet = actions.onOpenSheet,
        onDismissNotification = actions.onDismissNotification,
        onNotificationAction = actions.onNotificationAction,
        onSaveAccount = actions.onSaveAccount,
        onDeleteAccount = actions.onDeleteAccount,
        onSaveCategory = actions.onSaveCategory,
        onDeleteCategory = actions.onDeleteCategory,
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
        onPayDebtInstallment = actions.onPayDebtInstallment,
        onSettleDebt = actions.onSettleDebt,
        onDeleteDebt = actions.onDeleteDebt,
        onSaveFacility = actions.onSaveFacility,
        onDeleteFacility = actions.onDeleteFacility,
        onSaveCreditPlan = actions.onSaveCreditPlan,
        onDeleteCreditPlan = actions.onDeleteCreditPlan,
        onPayFacilityStatement = actions.onPayFacilityStatement,
        onSaveBillingContact = actions.onSaveBillingContact,
        onDeleteBillingContact = actions.onDeleteBillingContact,
        onSaveStatementPdf = actions.onSaveStatementPdf,
        onShareStatementPdf = actions.onShareStatementPdf,
        onSaveStatementImage = actions.onSaveStatementImage,
        onShareStatementImage = actions.onShareStatementImage,
        onShareStatementText = actions.onShareStatementText,
        onShareStatementWhatsApp = actions.onShareStatementWhatsApp,
        onSaveProfile = actions.onSaveProfile,
        onSaveCurrency = actions.onSaveCurrency,
        onSetCycleDay = actions.onSetCycleDay,
        onResetAllData = actions.onResetAllData,
        onShareCsv = actions.onShareCsv,
        onExportBackup = actions.onExportBackup,
        onImportBackup = actions.onImportBackup,
        onCheckUpdates = actions.onCheckUpdates,
        onDownloadUpdate = actions.onDownloadUpdate,
        onInstallUpdate = actions.onInstallUpdate,
        onToggleAutoCheckUpdates = actions.onToggleAutoCheckUpdates,
        onToggleAutoDownloadUpdates = actions.onToggleAutoDownloadUpdates,
        onSaveHomeQuickActions = actions.onSaveHomeQuickActions,
        onSaveHomePinnedFacilities = actions.onSaveHomePinnedFacilities,
        onSaveHomeBudgetCategories = actions.onSaveHomeBudgetCategories,
        onRequestNotificationPermission = actions.onRequestNotificationPermission
    )
}

@Composable
private fun MoneyNavigationRail(
    activeTab: MainTab,
    unpaidCreditCount: Int,
    onSelectTab: (MainTab) -> Unit
) {
    val c = MoneyTheme.colors
    val haptics = LocalHapticFeedback.current
    Row(modifier = Modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(88.dp)
                .fillMaxHeight()
                .background(c.surfaceLowest)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrandLogoMark(modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(12.dp))
            MainTab.entries.forEach { tab ->
                val active = activeTab == tab
                val bg by animateColorAsState(
                    targetValue = if (active) c.primaryContainer else c.surfaceLowest,
                    animationSpec = MoneyMotion.fastTween(),
                    label = "railBg"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (active) c.primary else c.onSurfaceVariant,
                    animationSpec = MoneyMotion.fastTween(),
                    label = "railFg"
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg)
                        .clickable {
                            if (!active) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTab(tab)
                            }
                        }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box {
                        NavTabVector(tab = tab, active = active, modifier = Modifier.size(22.dp))
                        if (tab == MainTab.CICILAN && unpaidCreditCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(c.error)
                            )
                        }
                    }
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = labelColor,
                        maxLines = 1
                    )
                }
            }
        }
        VerticalDivider(thickness = 1.dp, color = c.outlineVariant)
    }
}

@Composable
private fun MoneyBottomNavBar(
    activeTab: MainTab,
    unpaidCreditCount: Int,
    onSelectTab: (MainTab) -> Unit
) {
    val c = MoneyTheme.colors
    val haptics = LocalHapticFeedback.current
    val animationsEnabled = rememberAnimationsEnabled()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.surfaceLowest)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 1.dp, color = c.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = MoneySpacing.xxs, vertical = MoneySpacing.xxs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val active = activeTab == tab
                val indicatorWidth by animateDpAsState(
                    targetValue = if (active) 28.dp else 0.dp,
                    animationSpec = MoneyMotion.crispSpring(animationsEnabled),
                    label = "navIndicator"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (active) c.primary else c.onSurfaceVariant,
                    animationSpec = MoneyMotion.fastTween(animationsEnabled),
                    label = "navLabel"
                )
                val tabDescription = buildString {
                    append(tab.label)
                    if (active) append(", aktif")
                    if (tab == MainTab.CICILAN && unpaidCreditCount > 0) {
                        append(", $unpaidCreditCount tagihan belum lunas")
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .clip(MoneyRadius.mdShape)
                        .semantics { contentDescription = tabDescription }
                        .clickable {
                            if (!active) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTab(tab)
                            }
                        }
                        .padding(vertical = MoneySpacing.xxs, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)
                ) {
                    Box(
                        modifier = Modifier
                            .width(indicatorWidth)
                            .height(3.dp)
                            .clip(RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                            .background(if (indicatorWidth > 0.dp) c.primary else c.surfaceLowest)
                    )
                    Box {
                        NavTabVector(
                            tab = tab,
                            active = active,
                            modifier = Modifier.size(22.dp)
                        )
                        if (tab == MainTab.CICILAN && unpaidCreditCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(c.error)
                            )
                        }
                    }
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview(name = "Scaffold - Font Scale 200%", showBackground = true, widthDp = 396, heightDp = 860, fontScale = 2.0f)
@Composable
private fun MoneyTrackerFontScale200Preview() {
    val today = LocalDate.of(2026, 12, 1)
    val cycle = MoneyCalculator.computeCyclePeriod(today, 1, 0)
    val stats = MoneyCalculator.computeCycleStats(emptyList(), emptyList(), cycle, today)
    val state = MoneyTrackerUiState(
        isReady = true,
        activeCycle = cycle,
        currentCycleStats = stats,
        viewedCycleStats = stats
    )
    MoneyTrackerTheme(palette = AppPalette.ONYX, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(state = state, actions = MoneyActions())
    }
}

@Preview(name = "Scaffold - Tablet Adaptive", showBackground = true, widthDp = 840, heightDp = 640)
@Composable
private fun MoneyTrackerTabletAdaptivePreview() {
    val today = LocalDate.of(2026, 12, 1)
    val cycle = MoneyCalculator.computeCyclePeriod(today, 1, 0)
    val stats = MoneyCalculator.computeCycleStats(emptyList(), emptyList(), cycle, today)
    val state = MoneyTrackerUiState(
        isReady = true,
        activeCycle = cycle,
        currentCycleStats = stats,
        viewedCycleStats = stats
    )
    MoneyTrackerTheme(palette = AppPalette.ZAMRUD, themePreference = ThemePreference.DARK) {
        MoneyTrackerScaffold(state = state, actions = MoneyActions())
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 860)
@Composable
private fun MoneyTrackerEmptyPreview() {
    val today = LocalDate.of(2026, 12, 1)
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
            actions = MoneyActions()
        )
    }
}
