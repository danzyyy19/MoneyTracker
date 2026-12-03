package com.danzyyy.moneytracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.danzyyy.moneytracker.domain.Account
import com.danzyyy.moneytracker.domain.AccountKind
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.BillingContact
import com.danzyyy.moneytracker.domain.BudgetEnvelope
import com.danzyyy.moneytracker.domain.CategoryIconKey
import com.danzyyy.moneytracker.domain.CategoryItem
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.DebtRecord
import com.danzyyy.moneytracker.domain.FacilityStatement
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PeriodResolver
import com.danzyyy.moneytracker.domain.QuickActionId
import com.danzyyy.moneytracker.domain.RecurringBill
import com.danzyyy.moneytracker.domain.SavingsGoal
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType
import com.danzyyy.moneytracker.domain.WhatsAppAttachmentMode
import com.danzyyy.moneytracker.ui.ActiveSheet
import com.danzyyy.moneytracker.ui.CreditPlanSaveRequest
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.OverlayNotification
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneyBottomSheets(
    state: MoneyTrackerUiState,
    onDismiss: () -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onDismissNotification: () -> Unit,
    onNotificationAction: (OverlayNotification) -> Unit,
    onSaveAccount: (String?, String, String, String, AccountKind, Long) -> Unit,
    onDeleteAccount: (Account) -> Unit,
    onSaveCategory: (String?, String, Boolean, CategoryIconKey, Long, Boolean) -> Unit,
    onDeleteCategory: (CategoryItem) -> Unit,
    onUpdateBudgetCap: (String, String, Long) -> Unit,
    onSaveTransaction: (TransactionRecord?, TxType, Long, CategoryItem?, String, String, Long) -> Unit,
    onDeleteTransaction: (TransactionRecord) -> Unit,
    onTransfer: (String, String, Long) -> Unit,
    onSaveGoal: (String?, String, Long, Long, String) -> Unit,
    onTopUpGoal: (SavingsGoal, String, Long) -> Unit,
    onDeleteGoal: (SavingsGoal) -> Unit,
    onSaveBill: (String?, String, String, Long, String, String) -> Unit,
    onPayBill: (RecurringBill, String?, String?, Long?, Long) -> Unit,
    onResetAllBills: () -> Unit,
    onDeleteBill: (RecurringBill) -> Unit,
    onSaveDebt: (String?, String, String, Boolean, Long, String) -> Unit,
    onPayDebtInstallment: (DebtRecord, Long) -> Unit,
    onSettleDebt: (DebtRecord) -> Unit,
    onDeleteDebt: (DebtRecord) -> Unit,
    onSaveFacility: (String?, String, CreditFacilityKind, Long, Int, Int, Long, String, Long) -> Unit,
    onDeleteFacility: (CreditFacility) -> Unit,
    onSaveCreditPlan: (CreditPlanSaveRequest) -> Unit,
    onDeleteCreditPlan: (CreditPlan) -> Unit,
    onPayFacilityStatement: (FacilityStatement, Long, String) -> Unit,
    onSaveBillingContact: (String?, String, String, String, String) -> Unit,
    onDeleteBillingContact: (BillingContact) -> Unit,
    onSaveStatementPdf: (String) -> Unit,
    onShareStatementPdf: (String) -> Unit,
    onSaveStatementImage: (String) -> Unit,
    onShareStatementImage: (String) -> Unit,
    onShareStatementText: (String) -> Unit,
    onShareStatementWhatsApp: (String, WhatsAppAttachmentMode) -> Unit = { _, _ -> },
    onSaveProfile: (String, String) -> Unit,
    onSaveCurrency: (String) -> Unit,
    onSetCycleDay: (Int) -> Unit,
    onResetAllData: () -> Unit,
    onShareCsv: (Boolean) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onInstallUpdate: () -> Unit,
    onToggleAutoCheckUpdates: (Boolean) -> Unit,
    onToggleAutoDownloadUpdates: (Boolean) -> Unit,
    onSaveHomeQuickActions: (List<QuickActionId>) -> Unit = {},
    onSaveHomePinnedFacilities: (List<String>) -> Unit = {},
    onSaveHomeBudgetCategories: (List<String>) -> Unit = {},
    onRequestNotificationPermission: () -> Unit = {}
) {
    val active = state.activeSheet ?: return
    val c = MoneyTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Identifikasi sheet formulir input: matikan swipe-dismiss & klik luar agar tidak getar & tidak kehilangan isian
    val isFormSheet = remember(active) {
        active is ActiveSheet.AddOrEditCreditPlan ||
            active is ActiveSheet.AddOrEditTransaction ||
            active is ActiveSheet.Transfer ||
            active is ActiveSheet.AddOrEditAccount ||
            active is ActiveSheet.AddOrEditCategory ||
            active is ActiveSheet.EditBudget ||
            active is ActiveSheet.AddOrEditGoal ||
            active is ActiveSheet.TopUpGoal ||
            active is ActiveSheet.AddOrEditBill ||
            active is ActiveSheet.PayRecurringBill ||
            active is ActiveSheet.AddOrEditDebt ||
            active is ActiveSheet.PayDebtInstallment ||
            active is ActiveSheet.AddOrEditFacility ||
            active is ActiveSheet.PayFacilityBill ||
            active is ActiveSheet.AddOrEditBillingContact ||
            active is ActiveSheet.EditProfile ||
            active is ActiveSheet.EditCurrency ||
            active is ActiveSheet.CustomizeQuickActions ||
            active is ActiveSheet.CustomizeHomeCards ||
            active is ActiveSheet.CustomizeHomeBudgets
    }

    var showDiscardFormConfirm by remember(active) { mutableStateOf(false) }
    var pendingDeleteTitle by remember(active) { mutableStateOf<String?>(null) }
    var pendingDeleteMessage by remember(active) { mutableStateOf("") }
    var pendingDeleteAction by remember(active) { mutableStateOf<(() -> Unit)?>(null) }

    fun requestDelete(title: String, message: String, action: () -> Unit) {
        pendingDeleteTitle = title
        pendingDeleteMessage = message
        pendingDeleteAction = action
    }

    ModalBottomSheet(
        onDismissRequest = {
            if (isFormSheet) {
                showDiscardFormConfirm = true
            } else {
                onDismiss()
            }
        },
        sheetState = sheetState,
        sheetGesturesEnabled = !isFormSheet,
        dragHandle = if (isFormSheet) null else {
            { BottomSheetDefaults.DragHandle() }
        },
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = true,
            shouldDismissOnClickOutside = !isFormSheet
        ),
        containerColor = c.surfaceLowest,
        contentColor = c.onSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (active is ActiveSheet.AddOrEditCreditPlan) {
                AddOrEditCreditPlanSheet(
                    sheet = active,
                    state = state,
                    onSave = onSaveCreditPlan,
                    onDelete = {
                        active.editing?.let { plan ->
                            requestDelete(
                                title = "Hapus cicilan ini?",
                                message = "Cicilan \"${plan.title}\" akan dihapus dari jadwal tagihan kartu ini.",
                                action = {
                                    onDeleteCreditPlan(plan)
                                    onDismiss()
                                }
                            )
                        }
                    },
                    onAddFacility = {
                        onOpenSheet(ActiveSheet.AddOrEditFacility(null, CreditFacilityKind.CREDIT_CARD))
                    },
                    onEditFacilityInitialBalance = { fac ->
                        onOpenSheet(ActiveSheet.AddOrEditFacility(editing = fac, defaultKind = fac.kind))
                    },
                    onClose = onDismiss
                )
            } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = if (isFormSheet) 14.dp else 0.dp, bottom = 22.dp)
            ) {
                when (active) {
                    is ActiveSheet.AddOrEditCreditPlan -> Unit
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
                        onDelete = {
                            requestDelete(
                                title = "Hapus transaksi ini?",
                                message = "Transaksi \"${active.tx.title}\" (${MoneyCalculator.formatMoney(active.tx.amount, state.currencySymbol)}) akan dihapus dan saldo rekening disesuaikan.",
                                action = { onDeleteTransaction(active.tx) }
                            )
                        },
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
                        onDelete = {
                            active.editing?.let { acc ->
                                requestDelete(
                                    title = "Hapus rekening ${acc.name}?",
                                    message = "Rekening ini akan dihapus dari daftar dompet Anda.",
                                    action = { onDeleteAccount(acc) }
                                )
                            }
                        },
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
                        onDelete = { cat ->
                            requestDelete(
                                title = "Hapus kategori ${cat.name}?",
                                message = "Kategori ini tidak akan muncul lagi saat mencatat transaksi baru.",
                                action = { onDeleteCategory(cat) }
                            )
                        },
                        onClose = onDismiss
                    )
                    is ActiveSheet.AddOrEditCategory -> AddOrEditCategorySheet(
                        sheet = active,
                        currencySymbol = state.currencySymbol,
                        onSave = { name, isIncome, iconKey, cap ->
                            onSaveCategory(active.editing?.id, name, isIncome, iconKey, cap, active.returnToManage)
                        },
                        onDelete = {
                            active.editing?.let { cat ->
                                requestDelete(
                                    title = "Hapus kategori ${cat.name}?",
                                    message = "Kategori ini tidak akan muncul lagi saat mencatat transaksi baru.",
                                    action = {
                                        onDeleteCategory(cat)
                                        if (active.returnToManage) onOpenSheet(ActiveSheet.ManageCategories) else onDismiss()
                                    }
                                )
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
                        onDelete = {
                            active.editing?.let { goal ->
                                requestDelete(
                                    title = "Hapus target ${goal.name}?",
                                    message = "Target tabungan ini akan dihapus dari daftar target Anda.",
                                    action = { onDeleteGoal(goal) }
                                )
                            }
                        },
                        onClose = onDismiss
                    )
                    is ActiveSheet.TopUpGoal -> TopUpGoalSheet(
                        goal = active.goal,
                        state = state,
                        onTopUp = { accId, amt -> onTopUpGoal(active.goal, accId, amt) },
                        onAddAccount = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) },
                        onClose = onDismiss
                    )
                    ActiveSheet.DueAlerts -> DueAlertsSheet(
                        state = state,
                        onPayFacility = { stmt -> onOpenSheet(ActiveSheet.PayFacilityBill(stmt)) },
                        onOpenPayBill = { bill -> onOpenSheet(ActiveSheet.PayRecurringBill(bill)) },
                        onManageBills = { onOpenSheet(ActiveSheet.RecurringBills) },
                        onEnableNotifications = onRequestNotificationPermission,
                        onClose = onDismiss
                    )
                    ActiveSheet.RecurringBills -> RecurringBillsSheet(
                        state = state,
                        onAddBill = { onOpenSheet(ActiveSheet.AddOrEditBill(null)) },
                        onEditBill = { bill -> onOpenSheet(ActiveSheet.AddOrEditBill(bill)) },
                        onOpenPayBill = { bill -> onOpenSheet(ActiveSheet.PayRecurringBill(bill)) },
                        onResetAll = onResetAllBills,
                        onDeleteBill = { bill ->
                            requestDelete(
                                title = "Hapus tagihan ${bill.title}?",
                                message = "Tagihan rutin ini akan dihapus dari daftar bulanan Anda.",
                                action = { onDeleteBill(bill) }
                            )
                        },
                        onClose = onDismiss
                    )
                    is ActiveSheet.AddOrEditBill -> AddOrEditBillSheet(
                        editing = active.editing,
                        state = state,
                        onSave = { title, due, amt, accId, facId ->
                            onSaveBill(active.editing?.id, title, due, amt, accId, facId)
                        },
                        onDelete = {
                            active.editing?.let { bill ->
                                requestDelete(
                                    title = "Hapus tagihan ${bill.title}?",
                                    message = "Tagihan rutin ini akan dihapus dari daftar bulanan Anda.",
                                    action = {
                                        onDeleteBill(bill)
                                        onOpenSheet(ActiveSheet.RecurringBills)
                                    }
                                )
                            }
                        },
                        onClose = { onOpenSheet(ActiveSheet.RecurringBills) }
                    )
                    is ActiveSheet.PayRecurringBill -> PayRecurringBillSheet(
                        bill = active.bill,
                        state = state,
                        onPay = { accId, facId, amt, paidMillis ->
                            onPayBill(active.bill, accId, facId, amt, paidMillis)
                        },
                        onClose = { onOpenSheet(ActiveSheet.RecurringBills) }
                    )
                    ActiveSheet.Debts -> DebtsSheet(
                        state = state,
                        onAddDebt = { onOpenSheet(ActiveSheet.AddOrEditDebt(null)) },
                        onEditDebt = { debt -> onOpenSheet(ActiveSheet.AddOrEditDebt(debt)) },
                        onInstallmentDebt = { debt -> onOpenSheet(ActiveSheet.PayDebtInstallment(debt)) },
                        onSettleDebt = onSettleDebt,
                        onDeleteDebt = { debt ->
                            requestDelete(
                                title = "Hapus catatan ${debt.personName}?",
                                message = "Catatan hutang/piutang ini akan dihapus permanen.",
                                action = { onDeleteDebt(debt) }
                            )
                        },
                        onClose = onDismiss
                    )
                    is ActiveSheet.AddOrEditDebt -> AddOrEditDebtSheet(
                        editing = active.editing,
                        currencySymbol = state.currencySymbol,
                        onSave = { person, note, isRec, amt, dueLabel ->
                            onSaveDebt(active.editing?.id, person, note, isRec, amt, dueLabel)
                        },
                        onDelete = {
                            active.editing?.let { debt ->
                                requestDelete(
                                    title = "Hapus catatan ${debt.personName}?",
                                    message = "Catatan hutang/piutang ini akan dihapus permanen.",
                                    action = {
                                        onDeleteDebt(debt)
                                        onOpenSheet(ActiveSheet.Debts)
                                    }
                                )
                            }
                        },
                        onClose = { onOpenSheet(ActiveSheet.Debts) }
                    )
                    is ActiveSheet.PayDebtInstallment -> PayDebtInstallmentSheet(
                        debt = active.debt,
                        currencySymbol = state.currencySymbol,
                        onPay = { amt -> onPayDebtInstallment(active.debt, amt) },
                        onClose = { onOpenSheet(ActiveSheet.Debts) }
                    )
                    is ActiveSheet.AddOrEditFacility -> AddOrEditFacilitySheet(
                        editing = active.editing,
                        defaultKind = active.defaultKind,
                        currencySymbol = state.currencySymbol,
                        onSave = { name, kind, limit, stmtDay, dueDays, fee, feeLabel, carry ->
                            onSaveFacility(active.editing?.id, name, kind, limit, stmtDay, dueDays, fee, feeLabel, carry)
                        },
                        onDelete = {
                            active.editing?.let { fac ->
                                requestDelete(
                                    title = "Hapus ${fac.name}?",
                                    message = "Seluruh jadwal cicilan dan riwayat tagihan pada ${fac.name} akan ikut terhapus.",
                                    action = { onDeleteFacility(fac) }
                                )
                            }
                        },
                        onClose = onDismiss
                    )
                    is ActiveSheet.FacilityDetail -> FacilityDetailSheet(
                        facilityId = active.facilityId,
                        state = state,
                        onOpenSheet = onOpenSheet,
                        onDeleteFacility = { fac ->
                            requestDelete(
                                title = "Hapus ${fac.name}?",
                                message = "Seluruh jadwal cicilan dan riwayat tagihan pada ${fac.name} akan ikut terhapus.",
                                action = { onDeleteFacility(fac) }
                            )
                        },
                        onDeleteCreditPlan = { plan ->
                            requestDelete(
                                title = "Hapus cicilan \"${plan.title}\"?",
                                message = "Cicilan ini akan dihapus dari jadwal tagihan kartu.",
                                action = { onDeleteCreditPlan(plan) }
                            )
                        },
                        onClose = onDismiss
                    )
                    is ActiveSheet.CreditPlanDetail -> {
                        val plan = state.creditPlans.firstOrNull { it.id == active.planId }
                        if (plan == null) {
                            SheetHeader(title = "Cicilan Tidak Ditemukan", onClose = onDismiss)
                        } else {
                            val facility = state.facilities.firstOrNull { it.id == plan.facilityId }
                            CreditPlanDetailSheet(
                                plan = plan,
                                facility = facility,
                                payments = state.creditPayments,
                                currencySymbol = state.currencySymbol,
                                viewedYm = CreditCalculator.parseYearMonth(state.viewedCreditYearMonth),
                                masked = state.hideAmounts,
                                onEdit = {
                                    onOpenSheet(
                                        ActiveSheet.AddOrEditCreditPlan(
                                            defaultFacilityId = plan.facilityId,
                                            defaultKind = plan.kind,
                                            editing = plan
                                        )
                                    )
                                },
                                onDelete = {
                                    requestDelete(
                                        title = "Hapus \"${plan.title}\"?",
                                        message = "Item ini akan dihapus dari jadwal tagihan kartu.",
                                        action = {
                                            onDeleteCreditPlan(plan)
                                            onOpenSheet(ActiveSheet.FacilityDetail(plan.facilityId))
                                        }
                                    )
                                },
                                onClose = {
                                    if (facility != null) {
                                        onOpenSheet(ActiveSheet.FacilityDetail(plan.facilityId))
                                    } else {
                                        onDismiss()
                                    }
                                }
                            )
                        }
                    }
                    is ActiveSheet.PayFacilityBill -> PayFacilityBillSheet(
                        statement = active.statement,
                        state = state,
                        onPay = { amt, fromAcc -> onPayFacilityStatement(active.statement, amt, fromAcc) },
                        onAddAccount = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) },
                        onClose = onDismiss
                    )
                    ActiveSheet.BillingContacts -> BillingContactsSheet(
                        state = state,
                        onAddContact = { onOpenSheet(ActiveSheet.AddOrEditBillingContact(null, "")) },
                        onEditContact = { existing, prefill ->
                            onOpenSheet(ActiveSheet.AddOrEditBillingContact(existing, prefill))
                        },
                        onExportForPerson = { person ->
                            onOpenSheet(ActiveSheet.ExportBillingStatement(person))
                        },
                        onClose = onDismiss
                    )
                    is ActiveSheet.AddOrEditBillingContact -> AddOrEditBillingContactSheet(
                        editing = active.editing,
                        prefillName = active.prefillName,
                        onSave = { name, phone, email, note ->
                            onSaveBillingContact(active.editing?.id, name, phone, email, note)
                        },
                        onDelete = {
                            active.editing?.let { contact ->
                                requestDelete(
                                    title = "Hapus kontak ${contact.name}?",
                                    message = "Nomor HP dan email kontak ini akan dihapus (cicilan tetap aman).",
                                    action = { onDeleteBillingContact(contact) }
                                )
                            }
                        },
                        onClose = { onOpenSheet(ActiveSheet.BillingContacts) }
                    )
                    is ActiveSheet.ExportBillingStatement -> ExportBillingStatementSheet(
                        initialPersonFilter = active.initialPersonFilter,
                        state = state,
                        onOpenEditContact = { existing, prefill ->
                            onOpenSheet(ActiveSheet.AddOrEditBillingContact(existing, prefill))
                        },
                        onSavePdf = onSaveStatementPdf,
                        onSharePdf = onShareStatementPdf,
                        onSaveImage = onSaveStatementImage,
                        onShareImage = onShareStatementImage,
                        onShareText = onShareStatementText,
                        onShareWhatsApp = onShareStatementWhatsApp,
                        onClose = onDismiss
                    )
                    ActiveSheet.EditProfile -> EditProfileSheet(
                        currentName = state.displayName,
                        currentSubtitle = state.ledgerSubtitle,
                        onSave = onSaveProfile,
                        onClose = onDismiss
                    )
                    ActiveSheet.CustomizeQuickActions -> CustomizeQuickActionsSheet(
                        currentActions = state.homeQuickActions,
                        onSave = onSaveHomeQuickActions,
                        onClose = onDismiss
                    )
                    ActiveSheet.CustomizeHomeCards -> CustomizeHomeCardsSheet(
                        facilities = state.facilities,
                        currentPinnedIds = state.homePinnedFacilityIds,
                        onSave = onSaveHomePinnedFacilities,
                        onClose = onDismiss
                    )
                    ActiveSheet.CustomizeHomeBudgets -> CustomizeHomeBudgetsSheet(
                        envelopes = state.currentCycleStats.envelopes,
                        currentPriorityIds = state.homeBudgetCategoryIds,
                        currencySymbol = state.currencySymbol,
                        onSave = onSaveHomeBudgetCategories,
                        onManageCategories = { onOpenSheet(ActiveSheet.ManageCategories) },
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
                    ActiveSheet.BackupRestore -> BackupRestoreSheet(
                        state = state,
                        onExportBackup = onExportBackup,
                        onImportBackup = onImportBackup,
                        onClose = onDismiss
                    )
                    ActiveSheet.ConfirmResetData -> ConfirmResetDataSheet(
                        onBackupFirst = {
                            onDismiss()
                            onExportBackup()
                        },
                        onConfirm = onResetAllData,
                        onClose = onDismiss
                    )
                    ActiveSheet.CsvExport -> CsvExportSheet(
                        state = state,
                        onShare = onShareCsv,
                        onClose = onDismiss
                    )
                    ActiveSheet.ManualBook -> ManualBookSheet(
                        onClose = onDismiss
                    )
                    ActiveSheet.AppUpdate -> AppUpdateSheet(
                        state = state,
                        onCheckNow = onCheckUpdates,
                        onDownload = onDownloadUpdate,
                        onInstall = onInstallUpdate,
                        onToggleAutoCheck = onToggleAutoCheckUpdates,
                        onToggleAutoDownload = onToggleAutoDownloadUpdates,
                        onClose = onDismiss
                    )
                    ActiveSheet.AboutApp -> AboutAppSheet(
                        versionName = state.updateState.currentVersionName,
                        onClose = onDismiss
                    )
                }
            }
            }
        }
    }

    if (showDiscardFormConfirm) {
        DeleteConfirmDialog(
            title = "Keluar dari formulir?",
            message = "Perubahan yang belum disimpan akan hilang jika Anda menutup formulir ini.",
            confirmLabel = "Tutup Formulir",
            onConfirm = {
                showDiscardFormConfirm = false
                onDismiss()
            },
            onDismiss = { showDiscardFormConfirm = false }
        )
    }

    pendingDeleteTitle?.let { delTitle ->
        DeleteConfirmDialog(
            title = delTitle,
            message = pendingDeleteMessage,
            confirmLabel = "Ya, Hapus",
            onConfirm = {
                val action = pendingDeleteAction
                pendingDeleteTitle = null
                pendingDeleteMessage = ""
                pendingDeleteAction = null
                action?.invoke()
            },
            onDismiss = {
                pendingDeleteTitle = null
                pendingDeleteMessage = ""
                pendingDeleteAction = null
            }
        )
    }

    if (state.overlayNotification != null) {
        Popup(
            alignment = Alignment.TopCenter,
            properties = PopupProperties(
                focusable = false,
                clippingEnabled = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            ActionOverlayBanner(
                notification = state.overlayNotification,
                onActionClick = onNotificationAction,
                onDismiss = onDismissNotification,
                applyStatusBarPadding = true
            )
        }
    }
}

// ============================================================================
// SHARED SHEET BUILDING BLOCKS -> Extracted to SheetPrimitives.kt
// ============================================================================

// ============================================================================
// TRANSACTIONS & TRANSFER SHEETS
// ============================================================================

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
    val editing = sheet.editing
    var txType by remember(editing, sheet.initialType) {
        mutableStateOf(
            when (editing?.type ?: sheet.initialType) {
                TxType.INCOME -> TxType.INCOME
                else -> TxType.EXPENSE
            }
        )
    }
    var amountInput by remember(editing) { mutableStateOf(editing?.amount?.toString() ?: "") }
    var titleInput by remember(editing) { mutableStateOf(editing?.title ?: "") }
    var selectedAccountId by remember(editing, state.accounts, state.selectedPocketId) {
        mutableStateOf(
            editing?.accountId
                ?: state.accounts.firstOrNull { it.id == state.selectedPocketId }?.id
                ?: state.accounts.firstOrNull()?.id.orEmpty()
        )
    }

    val matchingCategories = remember(state.categories, txType) {
        state.categories.filter { it.isIncome == (txType == TxType.INCOME) }
    }
    var selectedCategoryId by remember(editing, txType, matchingCategories) {
        val candidate = editing?.categoryId?.takeIf { id -> matchingCategories.any { it.id == id } }
        mutableStateOf(candidate ?: matchingCategories.firstOrNull()?.id.orEmpty())
    }
    var occurredMillis by remember(editing) {
        mutableLongStateOf(editing?.occurredAtMillis ?: System.currentTimeMillis())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    SheetHeader(
        title = if (editing == null) "Catat Transaksi" else "Ubah Transaksi",
        subtitle = "Saldo rekening diperbarui secara otomatis",
        onClose = onClose
    )

    if (state.accounts.isEmpty()) {
        Text(
            text = "Buat minimal satu rekening atau dompet sebelum mencatat transaksi.",
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        PrimaryActionButton(
            text = "+ Tambah Rekening Pertama",
            onClick = onAddAccount,
            modifier = Modifier.fillMaxWidth()
        )
        return
    }

    SegmentedToggleRow(
        options = listOf("Pengeluaran", "Pemasukan"),
        selectedIndex = if (txType == TxType.EXPENSE) 0 else 1,
        onSelect = { idx ->
            txType = if (idx == 0) TxType.EXPENSE else TxType.INCOME
        },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(12.dp))
    AmountTextField(
        value = amountInput,
        onValueChange = { amountInput = it },
        label = "Nominal (${state.currencySymbol})",
        currencySymbol = state.currencySymbol
    )

    Spacer(Modifier.height(10.dp))
    CleanTextField(
        value = titleInput,
        onValueChange = { titleInput = it },
        label = "Catatan / Judul Transaksi"
    )

    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SheetFieldLabel("Kategori")
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable { onAddCategory(txType == TxType.INCOME) }
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text("+ Kategori", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = c.primary)
        }
    }
    Spacer(Modifier.height(6.dp))

    if (matchingCategories.isEmpty()) {
        SecondaryActionButton(
            text = "+ Buat Kategori ${if (txType == TxType.INCOME) "Pemasukan" else "Pengeluaran"}",
            onClick = { onAddCategory(txType == TxType.INCOME) }
        )
    } else {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            matchingCategories.forEach { cat ->
                SelectableChip(
                    label = cat.name,
                    selected = cat.id == selectedCategoryId,
                    onClick = { selectedCategoryId = cat.id },
                    leadingIcon = {
                        CategoryVector(iconKey = cat.iconKey, modifier = Modifier.size(16.dp))
                    }
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Rekening / Dompet")
    Spacer(Modifier.height(6.dp))
    val txAccOptions = remember(state.accounts, state.currencySymbol, state.hideAmounts) {
        state.accounts.map { acc ->
            DropdownOption(
                value = acc.id,
                label = acc.name,
                subtitle = MoneyCalculator.formatMoney(acc.balance, state.currencySymbol, masked = state.hideAmounts)
            )
        }
    }
    FormDropdownField(
        selectedValue = selectedAccountId,
        options = txAccOptions,
        onSelect = { selectedAccountId = it }
    )

    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(c.surfaceLow)
            .clickable { showDatePicker = true }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Tanggal Transaksi", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        Text(
            text = MoneyCalculator.formatFullDate(MoneyCalculator.toLocalDate(occurredMillis)),
            style = MaterialTheme.typography.titleSmall,
            color = c.onSurface
        )
    }

    if (showDatePicker) {
        val currentPickedDate = MoneyCalculator.toLocalDate(occurredMillis)
        YearMonthDayPickerDialog(
            title = "Pilih Tanggal Transaksi",
            initialYear = currentPickedDate.year,
            initialMonth = currentPickedDate.monthValue,
            initialDay = currentPickedDate.dayOfMonth,
            includeDayPicker = true,
            allowAllDaysOption = false,
            onDismiss = { showDatePicker = false },
            onConfirm = { yr, mo, day ->
                val safeDay = (day ?: currentPickedDate.dayOfMonth)
                    .coerceIn(1, java.time.YearMonth.of(yr, mo).lengthOfMonth())
                val pickedDate = java.time.LocalDate.of(yr, mo, safeDay)
                val existingTime = Instant.ofEpochMilli(occurredMillis).atZone(ZoneId.systemDefault()).toLocalTime()
                occurredMillis = pickedDate.atTime(existingTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                showDatePicker = false
            }
        )
    }

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = if (editing == null) "Simpan Transaksi" else "Perbarui Transaksi",
        onClick = {
            val chosenCat = matchingCategories.firstOrNull { it.id == selectedCategoryId }
            onSave(
                txType,
                amountInput.toLongOrNull() ?: 0L,
                chosenCat,
                selectedAccountId,
                titleInput,
                occurredMillis
            )
        },
        modifier = Modifier.fillMaxWidth()
    )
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
    val accName = state.accountsById[tx.accountId]?.name ?: "Rekening"
    val dstName = tx.toAccountId?.let { state.accountsById[it]?.name ?: "Tujuan" }

    SheetHeader(
        title = tx.title,
        subtitle = MoneyCalculator.formatFullDate(MoneyCalculator.toLocalDate(tx.occurredAtMillis)) + " • " + MoneyCalculator.formatTime(tx.occurredAtMillis),
        onClose = onClose
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = when (tx.type) {
                TxType.TRANSFER -> MoneyCalculator.formatMoney(tx.amount, sym)
                else -> MoneyCalculator.formatMoney(tx.signedAmount, sym, signed = true)
            },
            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
            color = if (tx.type == TxType.INCOME) c.income else c.onSurface
        )
        HorizontalDivider(color = c.outlineVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Kategori", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            Text(tx.categoryName, style = MaterialTheme.typography.titleSmall, color = c.onSurface)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Rekening", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            Text(
                text = if (dstName != null) "$accName -> $dstName" else accName,
                style = MaterialTheme.typography.titleSmall,
                color = c.onSurface
            )
        }
        if (tx.isCreditPayment) {
            Text(
                text = "Transaksi pembayaran tagihan Kartu Kredit / PayLater",
                style = MaterialTheme.typography.labelSmall,
                color = c.primary
            )
        }
    }

    Spacer(Modifier.height(14.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (tx.type != TxType.TRANSFER && !tx.isCreditPayment) {
            SecondaryActionButton(
                text = "Ubah Data",
                onClick = onEdit,
                modifier = Modifier.weight(1f)
            )
        }
        PrimaryActionButton(
            text = "Hapus Transaksi",
            onClick = onDelete,
            modifier = Modifier.weight(1f)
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
    SheetHeader(
        title = "Transfer Antar Rekening",
        subtitle = "Pindahkan saldo antar Bank, E-Wallet, atau Tunai",
        onClose = onClose
    )

    if (state.accounts.size < 2) {
        Text(
            text = "Dibutuhkan minimal 2 rekening untuk melakukan transfer saldo.",
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        PrimaryActionButton(
            text = "+ Tambah Rekening",
            onClick = onAddAccount,
            modifier = Modifier.fillMaxWidth()
        )
        return
    }

    var fromId by remember(state.accounts) { mutableStateOf(state.accounts[0].id) }
    var toId by remember(state.accounts) { mutableStateOf(state.accounts[1].id) }
    var amountInput by remember { mutableStateOf("") }

    val transferAccOptions = remember(state.accounts, state.currencySymbol, state.hideAmounts) {
        state.accounts.map { acc ->
            DropdownOption(
                value = acc.id,
                label = acc.name,
                subtitle = MoneyCalculator.formatMoney(acc.balance, state.currencySymbol, masked = state.hideAmounts)
            )
        }
    }

    SheetFieldLabel("Dari Rekening Asal")
    Spacer(Modifier.height(6.dp))
    FormDropdownField(
        selectedValue = fromId,
        options = transferAccOptions,
        onSelect = { fromId = it }
    )

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Ke Rekening Tujuan")
    Spacer(Modifier.height(6.dp))
    FormDropdownField(
        selectedValue = toId,
        options = transferAccOptions,
        onSelect = { toId = it }
    )

    Spacer(Modifier.height(12.dp))
    AmountTextField(
        value = amountInput,
        onValueChange = { amountInput = it },
        label = "Nominal Transfer (${state.currencySymbol})",
        currencySymbol = state.currencySymbol
    )

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = "Proses Transfer",
        onClick = { onTransfer(fromId, toId, amountInput.toLongOrNull() ?: 0L) },
        modifier = Modifier.fillMaxWidth()
    )
}

// ============================================================================
// ACCOUNTS, CATEGORIES & BUDGETS SHEETS
// ============================================================================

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
    var hint by remember(editing) { mutableStateOf(editing?.hint ?: "") }
    var balanceInput by remember(editing) { mutableStateOf(editing?.balance?.toString() ?: "") }

    SheetHeader(
        title = if (editing == null) "Tambah Rekening / Dompet" else "Ubah ${editing.name}",
        subtitle = "Isi nama bank, dompet digital, atau kas tunai secara manual",
        onClose = onClose
    )

    SegmentedToggleRow(
        options = AccountKind.entries.map { it.label },
        selectedIndex = AccountKind.entries.indexOf(kind),
        onSelect = { idx -> kind = AccountKind.entries[idx] },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(10.dp))
    CleanTextField(
        value = name,
        onValueChange = { name = it },
        label = "Nama Rekening / Bank"
    )

    Spacer(Modifier.height(10.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CleanTextField(
            value = shortName,
            onValueChange = { shortName = it.take(8) },
            label = "Singkatan Tab (Opsional)",
            modifier = Modifier.weight(1f)
        )
        CleanTextField(
            value = hint,
            onValueChange = { hint = it },
            label = "Catatan / No. Belakang (Opsional)",
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(10.dp))
    AmountTextField(
        value = balanceInput,
        onValueChange = { balanceInput = it },
        label = "Saldo Saat Ini ($currencySymbol)",
        currencySymbol = currencySymbol,
        allowNegative = true
    )

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = if (editing == null) "Simpan Rekening" else "Perbarui Rekening",
        onClick = { onSave(name, shortName, hint, kind, balanceInput.toLongOrNull() ?: 0L) },
        modifier = Modifier.fillMaxWidth()
    )

    if (editing != null) {
        Spacer(Modifier.height(6.dp))
        TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
            Text("Hapus Rekening", color = c.error, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ManageCategoriesSheet(
    state: MoneyTrackerUiState,
    onAdd: (Boolean) -> Unit,
    onEdit: (CategoryItem) -> Unit,
    onDelete: (CategoryItem) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var tabIdx by remember { mutableStateOf(0) }
    val shown = state.categories.filter { it.isIncome == (tabIdx == 1) }

    SheetHeader(
        title = "Kategori & Pagu Anggaran",
        subtitle = "Buat dan kelola kategori belanja maupun pemasukan Anda",
        onClose = onClose
    )

    SegmentedToggleRow(
        options = listOf("Pengeluaran", "Pemasukan"),
        selectedIndex = tabIdx,
        onSelect = { tabIdx = it },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(10.dp))
    PrimaryActionButton(
        text = "+ Kategori Baru",
        onClick = { onAdd(tabIdx == 1) },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(12.dp))
    if (shown.isEmpty()) {
        Text(
            text = "Belum ada kategori pada kelompok ini.",
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant
        )
    } else {
        shown.forEachIndexed { idx, cat ->
            if (idx > 0) HorizontalDivider(color = c.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEdit(cat) }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.icoBg),
                    contentAlignment = Alignment.Center
                ) {
                    CategoryVector(iconKey = cat.iconKey, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(cat.name, style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                    if (!cat.isIncome) {
                        Text(
                            text = if (cat.budgetCap > 0L) "Pagu ${MoneyCalculator.formatMoney(cat.budgetCap, state.currencySymbol)}" else "Tanpa batas pagu",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = c.onSurfaceVariant
                        )
                    }
                }
                TextButton(onClick = { onDelete(cat) }) {
                    Text("Hapus", color = c.error)
                }
            }
        }
    }
}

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
    var isIncome by remember(editing, sheet.defaultIncome) { mutableStateOf(editing?.isIncome ?: sheet.defaultIncome) }
    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var iconKey by remember(editing) { mutableStateOf(editing?.iconKey ?: CategoryIconKey.MAKAN) }
    var capInput by remember(editing) {
        mutableStateOf(if (editing != null && editing.budgetCap > 0L) editing.budgetCap.toString() else "")
    }

    SheetHeader(
        title = if (editing == null) "Buat Kategori Baru" else "Ubah Kategori",
        onClose = onClose
    )

    SegmentedToggleRow(
        options = listOf("Pengeluaran", "Pemasukan"),
        selectedIndex = if (isIncome) 1 else 0,
        onSelect = { isIncome = (it == 1) },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(10.dp))
    CleanTextField(
        value = name,
        onValueChange = { name = it },
        label = "Nama Kategori"
    )

    if (!isIncome) {
        Spacer(Modifier.height(10.dp))
        AmountTextField(
            value = capInput,
            onValueChange = { capInput = it },
            label = "Pagu Anggaran Bulanan Opsional ($currencySymbol)",
            currencySymbol = currencySymbol
        )
    }

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Pilih Simbol Kategori")
    Spacer(Modifier.height(6.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CategoryIconKey.selectable.forEach { key ->
            SelectableChip(
                label = key.label,
                selected = iconKey == key,
                onClick = { iconKey = key },
                leadingIcon = { CategoryVector(iconKey = key, modifier = Modifier.size(16.dp)) }
            )
        }
    }

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = "Simpan Kategori",
        onClick = { onSave(name, isIncome, iconKey, if (isIncome) 0L else (capInput.toLongOrNull() ?: 0L)) },
        modifier = Modifier.fillMaxWidth()
    )

    if (editing != null) {
        Spacer(Modifier.height(6.dp))
        TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
            Text("Hapus Kategori", color = c.error, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EditBudgetSheet(
    envelope: BudgetEnvelope,
    currencySymbol: String,
    onSave: (Long) -> Unit,
    onClose: () -> Unit
) {
    var capInput by remember(envelope) {
        mutableStateOf(if (envelope.capAmount > 0L) envelope.capAmount.toString() else "")
    }

    SheetHeader(
        title = "Atur Pagu ${envelope.category.name}",
        subtitle = "Terpakai siklus ini: ${MoneyCalculator.formatMoney(envelope.spentAmount, currencySymbol)}",
        onClose = onClose
    )

    AmountTextField(
        value = capInput,
        onValueChange = { capInput = it },
        label = "Batas Pagu Bulanan ($currencySymbol)",
        currencySymbol = currencySymbol
    )

    Spacer(Modifier.height(16.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (envelope.capAmount > 0L) {
            SecondaryActionButton(
                text = "Hapus Pagu",
                onClick = { onSave(0L) },
                modifier = Modifier.weight(1f)
            )
        }
        PrimaryActionButton(
            text = "Simpan Pagu",
            onClick = { onSave(capInput.toLongOrNull() ?: 0L) },
            modifier = Modifier.weight(1f)
        )
    }
}

// ============================================================================
// GOALS, DUE ALERTS, RECURRING BILLS & DEBTS SHEETS
// ============================================================================

@Composable
private fun AddOrEditGoalSheet(
    editing: SavingsGoal?,
    currencySymbol: String,
    onSave: (String, Long, Long, String) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var targetInput by remember(editing) { mutableStateOf(editing?.targetAmount?.toString() ?: "") }
    var savedInput by remember(editing) {
        mutableStateOf(if (editing != null && editing.savedAmount > 0L) editing.savedAmount.toString() else "")
    }
    var eta by remember(editing) { mutableStateOf(editing?.etaLabel ?: "") }

    SheetHeader(
        title = if (editing == null) "Buat Target Tabungan" else "Ubah ${editing.name}",
        onClose = onClose
    )

    CleanTextField(value = name, onValueChange = { name = it }, label = "Nama Target")
    Spacer(Modifier.height(10.dp))
    AmountTextField(value = targetInput, onValueChange = { targetInput = it }, label = "Target Nominal ($currencySymbol)", currencySymbol = currencySymbol)
    Spacer(Modifier.height(10.dp))
    AmountTextField(value = savedInput, onValueChange = { savedInput = it }, label = "Dana Terkumpul Awal Opsional ($currencySymbol)", currencySymbol = currencySymbol)
    Spacer(Modifier.height(10.dp))
    CleanTextField(value = eta, onValueChange = { eta = it }, label = "Target Waktu Opsional")

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = "Simpan Target",
        onClick = { onSave(name, targetInput.toLongOrNull() ?: 0L, savedInput.toLongOrNull() ?: 0L, eta) },
        modifier = Modifier.fillMaxWidth()
    )
    if (editing != null) {
        Spacer(Modifier.height(6.dp))
        TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
            Text("Hapus Target", color = c.error, fontWeight = FontWeight.Bold)
        }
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
    SheetHeader(
        title = "Sisihkan ke ${goal.name}",
        subtitle = "Terkumpul ${MoneyCalculator.formatMoney(goal.savedAmount, state.currencySymbol)} dari ${MoneyCalculator.formatMoney(goal.targetAmount, state.currencySymbol)}",
        onClose = onClose
    )

    if (state.accounts.isEmpty()) {
        PrimaryActionButton(text = "+ Tambah Rekening Dahulu", onClick = onAddAccount, modifier = Modifier.fillMaxWidth())
        return
    }

    var selectedAccountId by remember(state.accounts) { mutableStateOf(state.accounts.first().id) }
    var amountInput by remember { mutableStateOf("") }

    SheetFieldLabel("Potong dari Rekening")
    Spacer(Modifier.height(6.dp))
    val topUpAccOptions = remember(state.accounts, state.currencySymbol, state.hideAmounts) {
        state.accounts.map { acc ->
            DropdownOption(
                value = acc.id,
                label = acc.name,
                subtitle = MoneyCalculator.formatMoney(acc.balance, state.currencySymbol, masked = state.hideAmounts)
            )
        }
    }
    FormDropdownField(
        selectedValue = selectedAccountId,
        options = topUpAccOptions,
        onSelect = { selectedAccountId = it }
    )

    Spacer(Modifier.height(12.dp))
    AmountTextField(
        value = amountInput,
        onValueChange = { amountInput = it },
        label = "Nominal Tabungan (${state.currencySymbol})",
        currencySymbol = state.currencySymbol
    )

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = "Sisihkan Sekarang",
        onClick = { onTopUp(selectedAccountId, amountInput.toLongOrNull() ?: 0L) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun DueAlertsSheet(
    state: MoneyTrackerUiState,
    onPayFacility: (FacilityStatement) -> Unit,
    onOpenPayBill: (RecurringBill) -> Unit,
    onManageBills: () -> Unit,
    onEnableNotifications: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val unpaidStatements = state.currentFacilityStatements.filter { it.remainingToPay > 0L }
    val unpaidBills = state.recurringBills.filter { !it.paid }

    SheetHeader(
        title = "Pengingat Jatuh Tempo",
        subtitle = "Ringkasan tagihan Kartu Kredit, PayLater & tagihan rutin yang belum dibayar",
        onClose = onClose
    )

    if (!state.notificationPermissionGranted) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.surfaceLow)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Notifikasi HP belum aktif",
                    style = MaterialTheme.typography.titleSmall,
                    color = c.onSurface
                )
                Text(
                    text = "Aktifkan izin agar HP otomatis mengingatkan tagihan",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.onSurfaceVariant
                )
            }
            SecondaryActionButton(
                text = "Aktifkan",
                onClick = onEnableNotifications
            )
        }
        Spacer(Modifier.height(12.dp))
    }

    if (unpaidStatements.isEmpty() && unpaidBills.isEmpty()) {
        Text(
            text = "Tidak ada tagihan yang belum dibayar saat ini.",
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        SecondaryActionButton(
            text = "Kelola Tagihan Rutin",
            onClick = onManageBills,
            modifier = Modifier.fillMaxWidth()
        )
        return
    }

    if (unpaidStatements.isNotEmpty()) {
        Text("Kartu Kredit & PayLater (${unpaidStatements.size})", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
        Spacer(Modifier.height(6.dp))
        unpaidStatements.forEachIndexed { idx, stmt ->
            if (idx > 0) HorizontalDivider(color = c.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(stmt.facility.name, style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                    Text(
                        text = "${MoneyCalculator.formatMoney(stmt.remainingToPay, sym, masked = state.hideAmounts)} • Tempo ${CreditCalculator.formatShortDate(stmt.dueDate)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = c.error
                    )
                }
                PrimaryActionButton(
                    text = "Bayar",
                    onClick = { onPayFacility(stmt) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    if (unpaidBills.isNotEmpty()) {
        Text("Tagihan Rutin Bulanan (${unpaidBills.size})", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
        Spacer(Modifier.height(6.dp))
        unpaidBills.forEachIndexed { idx, bill ->
            if (idx > 0) HorizontalDivider(color = c.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(bill.title, style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                    val billSourceLabel = if (bill.isPaidByCard) {
                        state.facilities.firstOrNull { it.id == bill.paymentFacilityId }?.name ?: "Kartu / PayLater"
                    } else {
                        state.accounts.firstOrNull { it.id == bill.accountId }?.name ?: "Rekening Kas"
                    }
                    Text(
                        text = buildString {
                            append(MoneyCalculator.formatMoney(bill.amount, sym))
                            append(" • $billSourceLabel")
                            if (bill.dueLabel.isNotBlank()) append(" • ${bill.dueLabel}")
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = c.onSurfaceVariant
                    )
                }
                SecondaryActionButton(
                    text = "Bayar",
                    onClick = { onOpenPayBill(bill) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    SecondaryActionButton(
        text = "Buka Semua Tagihan Rutin",
        onClick = onManageBills,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun RecurringBillsSheet(
    state: MoneyTrackerUiState,
    onAddBill: () -> Unit,
    onEditBill: (RecurringBill) -> Unit,
    onOpenPayBill: (RecurringBill) -> Unit,
    onResetAll: () -> Unit,
    onDeleteBill: (RecurringBill) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    SheetHeader(
        title = "Tagihan Rutin Bulanan",
        subtitle = "Listrik, air, internet, sewa, BPJS, atau langganan (nominal bisa diubah saat bayar)",
        onClose = onClose
    )

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PrimaryActionButton(text = "+ Tagihan Baru", onClick = onAddBill, modifier = Modifier.weight(1f))
        if (state.recurringBills.any { it.paid }) {
            SecondaryActionButton(text = "Reset Siklus", onClick = onResetAll)
        }
    }

    Spacer(Modifier.height(12.dp))
    if (state.recurringBills.isEmpty()) {
        Text("Belum ada tagihan rutin terdaftar.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
    } else {
        state.recurringBills.forEachIndexed { idx, bill ->
            if (idx > 0) HorizontalDivider(color = c.outlineVariant)
            val sourceName = if (bill.isPaidByCard) {
                state.facilities.firstOrNull { it.id == bill.paymentFacilityId }?.name ?: "Kartu Kredit"
            } else {
                state.accounts.firstOrNull { it.id == bill.accountId }?.name ?: "Rekening Kas"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEditBill(bill) }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(bill.title, style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                    Text(
                        text = buildString {
                            append("± ${MoneyCalculator.formatMoney(bill.amount, sym)}")
                            append(" • $sourceName")
                            if (bill.dueLabel.isNotBlank()) append(" • ${bill.dueLabel}")
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = c.onSurfaceVariant
                    )
                }
                if (bill.paid) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Lunas", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = c.income)
                        TextButton(onClick = { onDeleteBill(bill) }) { Text("Hapus", color = c.error) }
                    }
                } else {
                    SecondaryActionButton(
                        text = "Bayar",
                        onClick = { onOpenPayBill(bill) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AddOrEditBillSheet(
    editing: RecurringBill?,
    state: MoneyTrackerUiState,
    onSave: (String, String, Long, String, String) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
    var dueLabel by remember(editing) { mutableStateOf(editing?.dueLabel ?: "") }
    var amountInput by remember(editing) { mutableStateOf(editing?.amount?.takeIf { it > 0L }?.toString() ?: "") }
    var useCard by remember(editing, state.facilities) {
        mutableStateOf(editing?.isPaidByCard == true && state.facilities.isNotEmpty())
    }
    var accountId by remember(editing, state.accounts) {
        mutableStateOf(editing?.accountId?.takeIf { it.isNotBlank() } ?: state.accounts.firstOrNull()?.id.orEmpty())
    }
    var facilityId by remember(editing, state.facilities) {
        mutableStateOf(editing?.paymentFacilityId?.takeIf { it.isNotBlank() } ?: state.facilities.firstOrNull()?.id.orEmpty())
    }

    SheetHeader(
        title = if (editing == null) "Tambah Tagihan Rutin" else "Ubah Tagihan",
        subtitle = "Nominal dapat disesuaikan tiap bulan saat pembayaran",
        onClose = onClose
    )

    CleanTextField(value = title, onValueChange = { title = it }, label = "Nama Tagihan (mis. Token Listrik, Air)")
    Spacer(Modifier.height(10.dp))
    AmountTextField(value = amountInput, onValueChange = { amountInput = it }, label = "Perkiraan Nominal (${state.currencySymbol})", currencySymbol = state.currencySymbol)
    Spacer(Modifier.height(10.dp))
    CleanTextField(value = dueLabel, onValueChange = { dueLabel = it }, label = "Jadwal Jatuh Tempo (mis. Tgl 5)")

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Sumber Pembayar Default")
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SelectableChip(
            label = "Rekening Kas",
            selected = !useCard,
            onClick = { useCard = false }
        )
        if (state.facilities.isNotEmpty()) {
            SelectableChip(
                label = "Kartu / PayLater",
                selected = useCard,
                onClick = { useCard = true }
            )
        }
    }

    if (!useCard && state.accounts.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        val billAccOptions = remember(state.accounts) {
            state.accounts.map { acc -> DropdownOption(acc.id, acc.name, acc.kind.label) }
        }
        FormDropdownField(
            selectedValue = accountId,
            options = billAccOptions,
            onSelect = { accountId = it }
        )
    } else if (useCard && state.facilities.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        val billFacOptions = remember(state.facilities) {
            state.facilities.map { fac ->
                DropdownOption(fac.id, fac.name, "${fac.kind.label} • Cetak Tgl ${fac.statementDay}")
            }
        }
        FormDropdownField(
            selectedValue = facilityId,
            options = billFacOptions,
            onSelect = { facilityId = it }
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Saat tagihan dibayar dengan kartu ini, nominal bulan tersebut otomatis masuk ke lembar tagihan kartu sesuai tanggal transaksi (cut-off).",
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant
        )
    }

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = "Simpan Tagihan",
        onClick = {
            onSave(
                title,
                dueLabel,
                amountInput.toLongOrNull() ?: 0L,
                if (useCard) "" else accountId,
                if (useCard) facilityId else ""
            )
        },
        modifier = Modifier.fillMaxWidth()
    )
    if (editing != null) {
        Spacer(Modifier.height(6.dp))
        TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
            Text("Hapus Tagihan", color = c.error, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PayRecurringBillSheet(
    bill: RecurringBill,
    state: MoneyTrackerUiState,
    onPay: (overrideAccountId: String?, overrideFacilityId: String?, overrideAmount: Long?, paidAtMillis: Long) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    var amountInput by remember(bill.id) {
        mutableStateOf(bill.amount.takeIf { it > 0L }?.toString().orEmpty())
    }
    var useCard by remember(bill.id, state.facilities) {
        mutableStateOf(bill.isPaidByCard && state.facilities.isNotEmpty())
    }
    var selectedAccountId by remember(bill.id, state.accounts) {
        mutableStateOf(bill.accountId.takeIf { id -> state.accounts.any { it.id == id } } ?: state.accounts.firstOrNull()?.id.orEmpty())
    }
    var selectedFacilityId by remember(bill.id, state.facilities) {
        mutableStateOf(bill.paymentFacilityId.takeIf { id -> state.facilities.any { it.id == id } } ?: state.facilities.firstOrNull()?.id.orEmpty())
    }
    var paymentDate by remember(bill.id) { mutableStateOf(java.time.LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedAmount = amountInput.toLongOrNull() ?: 0L
    val selectedFacility = state.facilities.firstOrNull { it.id == selectedFacilityId }
    val cycleInfo = remember(selectedFacility, paymentDate) {
        selectedFacility?.let { PeriodResolver.resolveBillingCycleForTransactionDate(it, paymentDate) }
    }
    val canSubmit = parsedAmount > 0L && (if (useCard) selectedFacilityId.isNotBlank() else selectedAccountId.isNotBlank())

    SheetHeader(
        title = "Bayar ${bill.title}",
        subtitle = "Sesuaikan nominal bulan ini & sumber pembayar",
        onClose = onClose
    )

    AmountTextField(
        value = amountInput,
        onValueChange = { amountInput = it },
        label = "Nominal Bulan Ini ($sym)",
        currencySymbol = sym,
        errorText = if (amountInput.isNotEmpty() && parsedAmount <= 0L) "Nominal harus lebih dari 0" else null
    )

    Spacer(Modifier.height(10.dp))
    SheetFieldLabel("Tanggal Pembayaran")
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(com.danzyyy.moneytracker.ui.theme.MoneyRadius.mdShape)
            .background(c.surfaceLow)
            .border(
                com.danzyyy.moneytracker.ui.theme.MoneySpacing.borderWidth,
                c.outlineVariant,
                com.danzyyy.moneytracker.ui.theme.MoneyRadius.mdShape
            )
            .clickable { showDatePicker = true }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = CreditCalculator.formatShortDate(paymentDate),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = c.onSurface
            )
            Text(
                text = "Menentukan periode cut-off tagihan kartu",
                style = MaterialTheme.typography.labelSmall,
                color = c.onSurfaceVariant
            )
        }
        Text(
            text = "Ubah",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = c.primary
        )
    }

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Bayar Menggunakan")
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.accounts.isNotEmpty()) {
            SelectableChip(
                label = "Rekening Kas",
                selected = !useCard,
                onClick = { useCard = false }
            )
        }
        if (state.facilities.isNotEmpty()) {
            SelectableChip(
                label = "Kartu / PayLater",
                selected = useCard,
                onClick = { useCard = true }
            )
        }
    }

    if (!useCard && state.accounts.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        val accOptions = remember(state.accounts, sym) {
            state.accounts.map { acc ->
                DropdownOption(acc.id, acc.name, MoneyCalculator.formatMoney(acc.balance, sym))
            }
        }
        FormDropdownField(
            selectedValue = selectedAccountId,
            options = accOptions,
            onSelect = { selectedAccountId = it }
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Saldo rekening akan langsung berkurang dan tercatat di Riwayat Pengeluaran.",
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant
        )
    } else if (useCard && state.facilities.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        val facOptions = remember(state.facilities) {
            state.facilities.map { fac ->
                DropdownOption(fac.id, fac.name, "${fac.kind.label} • Cetak Tgl ${fac.statementDay}")
            }
        }
        FormDropdownField(
            selectedValue = selectedFacilityId,
            options = facOptions,
            onSelect = { selectedFacilityId = it }
        )
        if (cycleInfo != null) {
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(com.danzyyy.moneytracker.ui.theme.MoneyRadius.mdShape)
                    .background(c.primaryContainer.copy(alpha = 0.45f))
                    .border(
                        com.danzyyy.moneytracker.ui.theme.MoneySpacing.borderWidth,
                        c.primary.copy(alpha = 0.25f),
                        com.danzyyy.moneytracker.ui.theme.MoneyRadius.mdShape
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Masuk Tagihan ${CreditCalculator.formatYearMonthLabel(cycleInfo.cycleYearMonthKey)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.onPrimaryContainer
                )
                Text(
                    text = "Periode ${cycleInfo.rangeLabel} • Tempo ${CreditCalculator.formatShortDate(cycleInfo.dueDate)}. Saldo kas tidak terpotong sekarang sampai kartu dibayar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            }
        }
    } else {
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Belum ada rekening atau kartu/PayLater aktif. Tambahkan terlebih dahulu sebelum membayar.",
            style = MaterialTheme.typography.bodySmall,
            color = c.error
        )
    }

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = if (useCard) "Catat ke Tagihan Kartu" else "Bayar & Catat Pengeluaran",
        enabled = canSubmit,
        onClick = {
            onPay(
                if (useCard) null else selectedAccountId,
                if (useCard) selectedFacilityId else null,
                parsedAmount,
                MoneyCalculator.epochMillisFor(paymentDate, 12, 0)
            )
        },
        modifier = Modifier.fillMaxWidth()
    )

    if (showDatePicker) {
        YearMonthDayPickerDialog(
            title = "Tanggal Pembayaran",
            initialYear = paymentDate.year,
            initialMonth = paymentDate.monthValue,
            initialDay = paymentDate.dayOfMonth,
            onDismiss = { showDatePicker = false },
            onConfirm = { y, m, d ->
                val day = d ?: paymentDate.dayOfMonth
                paymentDate = java.time.LocalDate.of(y, m, day.coerceIn(1, java.time.YearMonth.of(y, m).lengthOfMonth()))
                showDatePicker = false
            }
        )
    }
}

@Composable
private fun DebtsSheet(
    state: MoneyTrackerUiState,
    onAddDebt: () -> Unit,
    onEditDebt: (DebtRecord) -> Unit,
    onInstallmentDebt: (DebtRecord) -> Unit,
    onSettleDebt: (DebtRecord) -> Unit,
    onDeleteDebt: (DebtRecord) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    SheetHeader(
        title = "Catatan Hutang & Piutang",
        subtitle = "Mendukung pembayaran cicilan bertahap maupun pelunasan penuh",
        onClose = onClose
    )

    PrimaryActionButton(text = "+ Catat Hutang / Piutang", onClick = onAddDebt, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(12.dp))

    if (state.debts.isEmpty()) {
        Text("Belum ada catatan hutang atau piutang.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
    } else {
        state.debts.forEachIndexed { idx, debt ->
            if (idx > 0) HorizontalDivider(color = c.outlineVariant)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEditDebt(debt) }
                    .padding(vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = "${debt.personName} (${if (debt.isReceivable) "Piutang" else "Hutang"})",
                            style = MaterialTheme.typography.titleSmall,
                            color = c.onSurface
                        )
                        val detail = buildString {
                            if (debt.note.isNotBlank()) append(debt.note)
                            if (debt.dueDateLabel.isNotBlank()) {
                                if (isNotEmpty()) append(" • ")
                                append("Tempo: ${debt.dueDateLabel}")
                            }
                        }
                        if (detail.isNotBlank()) {
                            Text(detail, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                        }
                    }

                    Text(
                        text = MoneyCalculator.formatMoney(debt.remainingAmount, sym),
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        color = if (debt.settled) c.income else c.onSurface
                    )
                }

                if (debt.paidAmount > 0L && !debt.settled) {
                    FlatProgressTrack(progress = debt.progressRatio, fillColor = c.primary)
                    Text(
                        text = "Tercicil ${MoneyCalculator.formatMoney(debt.paidAmount, sym)} dari ${MoneyCalculator.formatMoney(debt.amount, sym)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = c.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!debt.settled) {
                        SecondaryActionButton(text = "Cicil", onClick = { onInstallmentDebt(debt) })
                    }
                    SecondaryActionButton(
                        text = if (debt.settled) "Buka Lagi" else "Tandai Lunas",
                        onClick = { onSettleDebt(debt) }
                    )
                    TextButton(onClick = { onDeleteDebt(debt) }) {
                        Text("Hapus", color = c.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddOrEditDebtSheet(
    editing: DebtRecord?,
    currencySymbol: String,
    onSave: (String, String, Boolean, Long, String) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var isReceivable by remember(editing) { mutableStateOf(editing?.isReceivable ?: false) }
    var person by remember(editing) { mutableStateOf(editing?.personName ?: "") }
    var note by remember(editing) { mutableStateOf(editing?.note ?: "") }
    var dueLabel by remember(editing) { mutableStateOf(editing?.dueDateLabel ?: "") }
    var amountInput by remember(editing) { mutableStateOf(editing?.amount?.toString() ?: "") }

    SheetHeader(title = if (editing == null) "Catat Hutang / Piutang" else "Ubah Catatan", onClose = onClose)

    SegmentedToggleRow(
        options = listOf("Hutang Saya", "Piutang (Dipinjam)"),
        selectedIndex = if (isReceivable) 1 else 0,
        onSelect = { isReceivable = (it == 1) },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(10.dp))
    CleanTextField(value = person, onValueChange = { person = it }, label = "Nama Pihak / Orang")
    Spacer(Modifier.height(10.dp))
    AmountTextField(value = amountInput, onValueChange = { amountInput = it }, label = "Total Nominal ($currencySymbol)", currencySymbol = currencySymbol)
    Spacer(Modifier.height(10.dp))
    CleanTextField(value = note, onValueChange = { note = it }, label = "Keterangan Opsional")
    Spacer(Modifier.height(10.dp))
    CleanTextField(value = dueLabel, onValueChange = { dueLabel = it }, label = "Jatuh Tempo Opsional")

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = "Simpan Catatan",
        onClick = { onSave(person, note, isReceivable, amountInput.toLongOrNull() ?: 0L, dueLabel) },
        modifier = Modifier.fillMaxWidth()
    )
    if (editing != null) {
        Spacer(Modifier.height(6.dp))
        TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
            Text("Hapus Catatan", color = c.error, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PayDebtInstallmentSheet(
    debt: DebtRecord,
    currencySymbol: String,
    onPay: (Long) -> Unit,
    onClose: () -> Unit
) {
    var amountInput by remember(debt) { mutableStateOf("") }

    SheetHeader(
        title = "Cicil ${debt.personName}",
        subtitle = "Sisa saat ini: ${MoneyCalculator.formatMoney(debt.remainingAmount, currencySymbol)}",
        onClose = onClose
    )

    AmountTextField(
        value = amountInput,
        onValueChange = { amountInput = it },
        label = "Nominal Cicilan ($currencySymbol)",
        currencySymbol = currencySymbol
    )

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = "Catat Pembayaran Cicilan",
        onClick = { onPay(amountInput.toLongOrNull() ?: 0L) },
        modifier = Modifier.fillMaxWidth()
    )
}

// ============================================================================
// PROFILE, SETTINGS, BACKUP, UPDATE & ABOUT SHEETS
// ============================================================================

@Composable
private fun EditProfileSheet(
    currentName: String,
    currentSubtitle: String,
    onSave: (String, String) -> Unit,
    onClose: () -> Unit
) {
    var name by remember(currentName) { mutableStateOf(currentName) }
    var subtitle by remember(currentSubtitle) { mutableStateOf(currentSubtitle) }

    SheetHeader(title = "Profil Buku Kas", onClose = onClose)
    CleanTextField(value = name, onValueChange = { name = it }, label = "Nama Tampilan")
    Spacer(Modifier.height(10.dp))
    CleanTextField(value = subtitle, onValueChange = { subtitle = it }, label = "Subjudul Buku Kas")
    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(text = "Simpan Profil", onClick = { onSave(name, subtitle) }, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun PickCycleDaySheet(
    currentDay: Int,
    onSelect: (Int) -> Unit,
    onClose: () -> Unit
) {
    SheetHeader(
        title = "Tanggal Mulai Siklus Bulanan",
        subtitle = "Pilih tanggal awal perhitungan bulanan (1 s/d 28)",
        onClose = onClose
    )

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        (1..28).forEach { day ->
            SelectableChip(
                label = "$day",
                selected = day == currentDay,
                onClick = { onSelect(day) }
            )
        }
    }
}

@Composable
private fun EditCurrencySheet(
    currentSymbol: String,
    onSave: (String) -> Unit,
    onClose: () -> Unit
) {
    var symbol by remember(currentSymbol) { mutableStateOf(currentSymbol) }
    SheetHeader(
        title = "Simbol Mata Uang",
        subtitle = "Ketik simbol mata uang yang digunakan pada nominal (misal Rp, IDR, USD)",
        onClose = onClose
    )
    CleanTextField(value = symbol, onValueChange = { symbol = it.take(5) }, label = "Simbol Mata Uang")
    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(text = "Simpan Mata Uang", onClick = { onSave(symbol) }, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun BackupRestoreSheet(
    state: MoneyTrackerUiState,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    SheetHeader(
        title = "Backup & Pulihkan Data (.json)",
        subtitle = "Cadangkan seluruh rekening, transaksi, kartu kredit, cicilan & pengaturan ke file lokal",
        onClose = onClose
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("Ringkasan Data Saat Ini", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
        Text(
            text = "${state.accounts.size} rekening • ${state.allTransactions.size} transaksi • ${state.facilities.size} kartu/PayLater • ${state.creditPlans.size} cicilan",
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant
        )
    }

    Spacer(Modifier.height(14.dp))
    PrimaryActionButton(
        text = "Simpan File Backup (.json)",
        onClick = onExportBackup,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    SecondaryActionButton(
        text = "Pulihkan dari File Backup (.json)",
        onClick = onImportBackup,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CsvExportSheet(
    state: MoneyTrackerUiState,
    onShare: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    SheetHeader(
        title = "Ekspor Laporan CSV",
        subtitle = "Bagikan mutasi ke Excel, Google Sheets, atau WhatsApp",
        onClose = onClose
    )

    PrimaryActionButton(
        text = "Ekspor Siklus ${state.activeCycle.titleLabel} (${state.viewedCycleStats.cycleTransactions.size} data)",
        onClick = { onShare(true) },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    SecondaryActionButton(
        text = "Ekspor Seluruh Riwayat (${state.allTransactions.size} data)",
        onClick = { onShare(false) },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CustomizeQuickActionsSheet(
    currentActions: List<QuickActionId>,
    onSave: (List<QuickActionId>) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var selected by remember(currentActions) {
        mutableStateOf(currentActions.ifEmpty { QuickActionId.DEFAULT_HOME })
    }

    SheetHeader(
        title = "Atur Menu Cepat Beranda",
        subtitle = "Pilih 2 hingga 6 pintasan utama di Beranda",
        onClose = onClose
    )

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickActionId.CUSTOMIZABLE_HOME.forEach { action ->
            val isChosen = action in selected
            SelectableChip(
                label = action.label,
                selected = isChosen,
                leadingIcon = { QuickActionVector(action = action, modifier = Modifier.size(16.dp)) },
                onClick = {
                    selected = if (isChosen) {
                        if (selected.size > 2) selected - action else selected
                    } else {
                        if (selected.size < 6) selected + action else selected
                    }
                }
            )
        }
    }

    Spacer(Modifier.height(16.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SecondaryActionButton(
            text = "Reset Default",
            onClick = { selected = QuickActionId.DEFAULT_HOME },
            modifier = Modifier.weight(1f)
        )
        PrimaryActionButton(
            text = "Simpan (${selected.size})",
            onClick = { onSave(selected) },
            enabled = selected.size in 2..6,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Konfirmasi 2 langkah untuk "Kosongkan Seluruh Data" (Fase 3.6):
 * Langkah 1: Tawaran Backup dulu; Langkah 2: Ketik "HAPUS" secara persis.
 */
@Composable
private fun ConfirmResetDataSheet(
    onBackupFirst: () -> Unit,
    onConfirm: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var step by remember { mutableStateOf(1) }
    var typedKeyword by remember { mutableStateOf("") }
    val isKeywordValid = typedKeyword.trim() == "HAPUS"

    if (step == 1) {
        SheetHeader(
            title = "Kosongkan Seluruh Data?",
            subtitle = "Langkah 1 dari 2 · Seluruh rekening, transaksi, kartu kredit, cicilan, dan target akan dihapus permanen.",
            onClose = onClose
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.warningContainer)
                .border(1.dp, c.warning.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Sebaiknya buat cadangan dulu",
                style = MaterialTheme.typography.titleSmall,
                color = c.onWarningContainer
            )
            Text(
                text = "Data yang dihapus tidak bisa dikembalikan kecuali Anda menyimpan file backup (.json).",
                style = MaterialTheme.typography.bodySmall,
                color = c.onWarningContainer
            )
        }

        Spacer(Modifier.height(16.dp))
        PrimaryActionButton(
            text = "Backup Dulu (.json)",
            onClick = onBackupFirst,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SecondaryActionButton(text = "Batal", onClick = onClose, modifier = Modifier.weight(1f))
            SecondaryActionButton(
                text = "Lanjut Hapus",
                onClick = { step = 2 },
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        SheetHeader(
            title = "Konfirmasi Penghapusan",
            subtitle = "Langkah 2 dari 2 · Ketik HAPUS dengan huruf besar untuk melanjutkan.",
            onClose = onClose
        )

        CleanTextField(
            value = typedKeyword,
            onValueChange = { typedKeyword = it },
            label = "Ketik HAPUS"
        )

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SecondaryActionButton(
                text = "Kembali",
                onClick = {
                    step = 1
                    typedKeyword = ""
                },
                modifier = Modifier.weight(1f)
            )
            PrimaryActionButton(
                text = "Hapus Permanen",
                enabled = isKeywordValid,
                onClick = {
                    onConfirm()
                    onClose()
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AppUpdateSheet(
    state: MoneyTrackerUiState,
    onCheckNow: () -> Unit,
    onDownload: () -> Unit,
    onInstall: () -> Unit,
    onToggleAutoCheck: (Boolean) -> Unit,
    onToggleAutoDownload: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val up = state.updateState

    SheetHeader(
        title = "Pembaruan Aplikasi",
        subtitle = "Versi terpasang saat ini: v${up.currentVersionName}",
        onClose = onClose
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(up.statusText, style = MaterialTheme.typography.titleSmall, color = c.onSurface)

        if (up.isDownloading) {
            FlatProgressTrack(
                progress = up.downloadProgressPct / 100f,
                fillColor = c.primary
            )
            Text(
                text = "Mengunduh APK: ${up.downloadProgressPct}%",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = c.onSurfaceVariant
            )
        }

        val rel = up.availableRelease
        if (rel != null) {
            HorizontalDivider(color = c.outlineVariant)
            Text(
                text = "Rilis Terbaru: ${rel.title}",
                style = MaterialTheme.typography.titleSmall,
                color = c.primary
            )
            if (rel.changelog.isNotBlank()) {
                Text(
                    text = rel.changelog,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))
    if (up.downloadedApkPath != null) {
        PrimaryActionButton(
            text = "Pasang Versi Baru Sekarang",
            onClick = onInstall,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
    } else if (up.availableRelease != null) {
        PrimaryActionButton(
            text = if (up.isDownloading) "Mengunduh (${up.downloadProgressPct}%)..." else "Unduh & Pasang ${up.availableRelease.tagName}",
            enabled = !up.isDownloading,
            onClick = onDownload,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
    }

    SecondaryActionButton(
        text = if (up.isChecking) "Sedang Memeriksa..." else "Cek Pembaruan Sekarang",
        onClick = onCheckNow,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(14.dp))
    HorizontalDivider(color = c.outlineVariant)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleAutoCheck(!state.autoCheckUpdates) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text("Cek Pembaruan Otomatis", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
            Text(
                text = "Periksa rilis terbaru otomatis setiap kali aplikasi dibuka",
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant
            )
        }
        Switch(
            checked = state.autoCheckUpdates,
            onCheckedChange = onToggleAutoCheck,
            colors = SwitchDefaults.colors(checkedThumbColor = c.onPrimary, checkedTrackColor = c.primary)
        )
    }

    HorizontalDivider(color = c.outlineVariant)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleAutoDownload(!state.autoDownloadUpdates) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text("Unduh Otomatis Versi Baru", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
            Text(
                text = "Langsung unduh file APK terbaru ke cache jika ditemukan rilis lebih baru",
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant
            )
        }
        Switch(
            checked = state.autoDownloadUpdates,
            onCheckedChange = onToggleAutoDownload,
            colors = SwitchDefaults.colors(checkedThumbColor = c.onPrimary, checkedTrackColor = c.primary)
        )
    }
}

@Composable
private fun AboutAppSheet(
    versionName: String,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    SheetHeader(
        title = "MoneyTracker v$versionName",
        subtitle = "Manajemen Kas, Anggaran, Kartu Kredit, PayLater & Loan on App",
        onClose = onClose
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Data Keuangan 100% Lokal",
            style = MaterialTheme.typography.titleSmall,
            color = c.onSurface
        )
        Text(
            text = "Seluruh transaksi, saldo bank, dan catatan cicilan Anda disimpan sepenuhnya di SQLite/Room lokal perangkat tanpa server data pribadi, tanpa iklan, dan tanpa pelacak. Koneksi internet hanya digunakan bila Anda memeriksa atau mengunduh pembaruan aplikasi resmi.",
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant
        )
        HorizontalDivider(color = c.outlineVariant)
        Text(
            text = "Lisensi Aplikasi & Ikon",
            style = MaterialTheme.typography.titleSmall,
            color = c.onSurface
        )
        Text(
            text = "MoneyTracker: MIT License • Copyright (c) 2026 Danzyyy",
            style = MaterialTheme.typography.labelSmall,
            color = c.onSurfaceVariant
        )
        Text(
            text = "Ikon UI: ${AppIcons.LICENSE_NAME} (${AppIcons.LICENSE_TYPE}) • ${AppIcons.LICENSE_URL}",
            style = MaterialTheme.typography.labelSmall,
            color = c.onSurfaceVariant
        )
    }

    Spacer(Modifier.height(14.dp))
    PrimaryActionButton(text = "Tutup", onClick = onClose, modifier = Modifier.fillMaxWidth())
}

/**
 * Pilih maksimal 2 kartu Kredit / PayLater favorit yang tampil ringkas di Beranda.
 */
@Composable
private fun CustomizeHomeCardsSheet(
    facilities: List<CreditFacility>,
    currentPinnedIds: List<String>,
    onSave: (List<String>) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val validCurrent = remember(facilities, currentPinnedIds) {
        val idSet = facilities.map { it.id }.toSet()
        currentPinnedIds.filter { it in idSet }.take(2)
            .ifEmpty { facilities.take(2).map { it.id } }
    }
    var selected by remember(validCurrent) { mutableStateOf(validCurrent) }

    SheetHeader(
        title = "Kartu Tampil di Beranda",
        subtitle = "Pilih maksimal 2 kartu favorit agar Beranda tetap ringkas",
        onClose = onClose
    )

    if (facilities.isEmpty()) {
        Text(
            text = "Belum ada Kartu Kredit atau PayLater untuk dipilih.",
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            facilities.forEach { fac ->
                val isSelected = fac.id in selected
                val orderNum = if (isSelected) selected.indexOf(fac.id) + 1 else null
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) c.primaryContainer else c.surfaceLow)
                        .border(
                            1.dp,
                            if (isSelected) c.primary else c.outlineVariant,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            selected = when {
                                isSelected -> if (selected.size > 1) selected - fac.id else selected
                                selected.size < 2 -> selected + fac.id
                                else -> listOf(selected.last(), fac.id)
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = fac.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) c.onPrimaryContainer else c.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${fac.kind.label} · Cetak tgl ${fac.statementDay}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) c.onPrimaryContainer.copy(alpha = 0.8f) else c.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    if (orderNum != null) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(c.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$orderNum",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = c.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = "Simpan Pilihan (${selected.size}/2)",
        onClick = { onSave(selected) },
        enabled = facilities.isNotEmpty(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CustomizeHomeBudgetsSheet(
    envelopes: List<BudgetEnvelope>,
    currentPriorityIds: List<String>,
    currencySymbol: String,
    onSave: (List<String>) -> Unit,
    onManageCategories: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val byId = remember(envelopes) { envelopes.associateBy { it.category.id } }
    val initialSelected = remember(envelopes, currentPriorityIds) {
        val saved = currentPriorityIds.filter { it in byId }
        if (saved.isNotEmpty()) {
            saved
        } else {
            envelopes
                .filter { it.capAmount > 0L }
                .sortedWith(compareByDescending<BudgetEnvelope> { it.progressRatio }.thenByDescending { it.spentAmount })
                .take(4)
                .map { it.category.id }
        }
    }
    var selectedIds by remember(initialSelected) { mutableStateOf(initialSelected) }
    val unselectedEnvelopes = remember(envelopes, selectedIds) {
        val chosen = selectedIds.toSet()
        envelopes.filter { it.category.id !in chosen }
    }

    SheetHeader(
        title = "Prioritas Anggaran Beranda",
        subtitle = "Pilih kategori yang tampil di Beranda & atur urutan prioritasnya",
        onClose = onClose
    )

    if (envelopes.isEmpty()) {
        Text(
            text = "Belum ada kategori pengeluaran. Tambah kategori dan batas anggaran terlebih dahulu.",
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant
        )
    } else {
        SheetFieldLabel("Urutan Tampil di Beranda (${selectedIds.size} dipilih)")
        Spacer(Modifier.height(6.dp))
        if (selectedIds.isEmpty()) {
            Text(
                text = "Pilih minimal satu kategori di bawah atau simpan kosong untuk urutan otomatis.",
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                selectedIds.forEachIndexed { idx, catId ->
                    val env = byId[catId] ?: return@forEachIndexed
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.primaryContainer.copy(alpha = 0.5f))
                            .border(1.dp, c.primary.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(c.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = c.onPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = env.category.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = c.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (env.capAmount > 0L) {
                                    "Batas ${MoneyCalculator.formatMoney(env.capAmount, currencySymbol)}"
                                } else {
                                    "Belum ada batas anggaran"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = c.onSurfaceVariant
                            )
                        }
                        // Tombol naik prioritas
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (idx > 0) c.surfaceLowest else c.surfaceLow)
                                .border(1.dp, c.outlineVariant, RoundedCornerShape(8.dp))
                                .clickable(enabled = idx > 0) {
                                    val mutable = selectedIds.toMutableList()
                                    val item = mutable.removeAt(idx)
                                    mutable.add(idx - 1, item)
                                    selectedIds = mutable
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "↑",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (idx > 0) c.onSurface else c.onSurfaceVariant.copy(alpha = 0.35f)
                            )
                        }
                        // Tombol turun prioritas
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (idx < selectedIds.lastIndex) c.surfaceLowest else c.surfaceLow)
                                .border(1.dp, c.outlineVariant, RoundedCornerShape(8.dp))
                                .clickable(enabled = idx < selectedIds.lastIndex) {
                                    val mutable = selectedIds.toMutableList()
                                    val item = mutable.removeAt(idx)
                                    mutable.add(idx + 1, item)
                                    selectedIds = mutable
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "↓",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (idx < selectedIds.lastIndex) c.onSurface else c.onSurfaceVariant.copy(alpha = 0.35f)
                            )
                        }
                        // Tombol sembunyikan dari Beranda
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(c.errorContainer.copy(alpha = 0.6f))
                                .clickable { selectedIds = selectedIds - catId },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "×",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = c.error
                            )
                        }
                    }
                }
            }
        }

        if (unselectedEnvelopes.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            SheetFieldLabel("Tambahkan ke Beranda")
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                unselectedEnvelopes.forEach { env ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.surfaceLow)
                            .border(1.dp, c.outlineVariant, RoundedCornerShape(10.dp))
                            .clickable { selectedIds = selectedIds + env.category.id }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = env.category.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = c.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (env.capAmount > 0L) {
                                    "Batas ${MoneyCalculator.formatMoney(env.capAmount, currencySymbol)}"
                                } else {
                                    "Belum ada batas anggaran"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = c.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "+ Tampilkan",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = c.primary
                        )
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SecondaryActionButton(
            text = "Otomatis",
            onClick = { onSave(emptyList()) },
            modifier = Modifier.weight(0.85f)
        )
        PrimaryActionButton(
            text = "Simpan Prioritas",
            onClick = { onSave(selectedIds) },
            modifier = Modifier.weight(1.35f)
        )
    }
    Spacer(Modifier.height(6.dp))
    TextButton(onClick = onManageCategories, modifier = Modifier.fillMaxWidth()) {
        Text("Kelola Nominal Batas Anggaran", color = c.primary, fontWeight = FontWeight.SemiBold)
    }
}
