package com.danzyyy.moneytracker.data

import androidx.room.withTransaction
import com.danzyyy.moneytracker.data.local.AccountEntity
import com.danzyyy.moneytracker.data.local.AppPreferences
import com.danzyyy.moneytracker.data.local.BillingContactEntity
import com.danzyyy.moneytracker.data.local.CategoryEntity
import com.danzyyy.moneytracker.data.local.CreditFacilityEntity
import com.danzyyy.moneytracker.data.local.CreditPaymentEntity
import com.danzyyy.moneytracker.data.local.CreditPlanEntity
import com.danzyyy.moneytracker.data.local.DebtRecordEntity
import com.danzyyy.moneytracker.data.local.MoneyTrackerDatabase
import com.danzyyy.moneytracker.data.local.RecurringBillEntity
import com.danzyyy.moneytracker.data.local.SavingsGoalEntity
import com.danzyyy.moneytracker.data.local.TransactionEntity
import com.danzyyy.moneytracker.data.local.UserPrefs
import com.danzyyy.moneytracker.domain.Account
import com.danzyyy.moneytracker.domain.AccountKind
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.BackupPayload
import com.danzyyy.moneytracker.domain.BackupSerializer
import com.danzyyy.moneytracker.domain.BillingContact
import com.danzyyy.moneytracker.domain.CategoryIconKey
import com.danzyyy.moneytracker.domain.CategoryItem
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPaymentRecord
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.DebtRecord
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PeriodResolver
import com.danzyyy.moneytracker.domain.QuickActionId
import com.danzyyy.moneytracker.domain.RecurringBill
import com.danzyyy.moneytracker.domain.SavingsGoal
import com.danzyyy.moneytracker.domain.ThemePreference
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

sealed interface ActionResult {
    data object Success : ActionResult
    data class Failure(val message: String) : ActionResult
}

class MoneyRepository(
    private val db: MoneyTrackerDatabase,
    private val preferences: AppPreferences
) {
    val accounts: Flow<List<Account>> = db.accountDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val categories: Flow<List<CategoryItem>> = db.categoryDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val transactions: Flow<List<TransactionRecord>> = db.transactionDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val goals: Flow<List<SavingsGoal>> = db.goalDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val recurringBills: Flow<List<RecurringBill>> = db.recurringBillDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val debts: Flow<List<DebtRecord>> = db.debtDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val creditFacilities: Flow<List<CreditFacility>> = db.creditFacilityDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val creditPlans: Flow<List<CreditPlan>> = db.creditPlanDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val creditPayments: Flow<List<CreditPaymentRecord>> = db.creditPaymentDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val billingContacts: Flow<List<BillingContact>> = db.billingContactDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val userPrefs: Flow<UserPrefs> = preferences.prefsFlow

    // ---------- ACCOUNTS CRUD ----------
    suspend fun saveAccount(
        existingId: String?,
        name: String,
        shortName: String,
        hint: String,
        kind: AccountKind,
        balance: Long
    ): ActionResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return ActionResult.Failure("Nama rekening tidak boleh kosong.")
        val cleanShort = shortName.trim().ifEmpty { cleanName.take(8) }
        val cleanHint = hint.trim().let { raw ->
            if (raw.equals(kind.label, ignoreCase = true)) "" else raw
        }

        db.withTransaction {
            val id = existingId ?: "acc_${UUID.randomUUID().toString().take(8)}"
            val sortOrder = existingId?.let { db.accountDao().getById(it)?.sortOrder } ?: db.accountDao().count()
            db.accountDao().upsert(
                AccountEntity(
                    id = id,
                    name = cleanName,
                    shortName = cleanShort,
                    hint = cleanHint,
                    kind = kind.name,
                    balance = balance,
                    sortOrder = sortOrder
                )
            )
        }
        return ActionResult.Success
    }

    suspend fun deleteAccount(accountId: String) {
        db.accountDao().deleteById(accountId)
    }

    // ---------- CATEGORIES CRUD ----------
    suspend fun saveCategory(
        existingId: String?,
        name: String,
        isIncome: Boolean,
        iconKey: CategoryIconKey,
        budgetCap: Long
    ): ActionResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return ActionResult.Failure("Nama kategori tidak boleh kosong.")
        val safeCap = if (isIncome) 0L else budgetCap.coerceAtLeast(0L)

        db.withTransaction {
            val id = existingId ?: "cat_${UUID.randomUUID().toString().take(8)}"
            val sortOrder = existingId?.let { db.categoryDao().getById(it)?.sortOrder } ?: db.categoryDao().count()
            db.categoryDao().upsert(
                CategoryEntity(
                    id = id,
                    name = cleanName,
                    isIncome = isIncome,
                    iconKey = iconKey.name,
                    budgetCap = safeCap,
                    sortOrder = sortOrder
                )
            )
        }
        return ActionResult.Success
    }

    suspend fun updateBudgetCap(categoryId: String, newCap: Long) {
        db.categoryDao().updateBudgetCap(categoryId, newCap.coerceAtLeast(0L))
    }

    suspend fun deleteCategory(categoryId: String) {
        db.categoryDao().deleteById(categoryId)
    }

    suspend fun addBasicCategories() {
        db.withTransaction {
            val existingCount = db.categoryDao().count()
            val starters = listOf(
                CategoryEntity("cat_makan", "Makan & Minum", false, CategoryIconKey.MAKAN.name, 0L, existingCount),
                CategoryEntity("cat_transport", "Transportasi", false, CategoryIconKey.TRANSPORT.name, 0L, existingCount + 1),
                CategoryEntity("cat_tagihan", "Tagihan Rutin", false, CategoryIconKey.TAGIHAN.name, 0L, existingCount + 2),
                CategoryEntity("cat_cicilan", "Cicilan & Kartu", false, CategoryIconKey.CICILAN.name, 0L, existingCount + 3),
                CategoryEntity("cat_belanja", "Belanja", false, CategoryIconKey.BELANJA.name, 0L, existingCount + 4),
                CategoryEntity("cat_gaji", "Gaji / Pemasukan", true, CategoryIconKey.GAJI.name, 0L, existingCount + 5),
                CategoryEntity("cat_loan", "Pencairan Loan", true, CategoryIconKey.PINJAMAN.name, 0L, existingCount + 6)
            )
            db.categoryDao().upsertAll(starters)
        }
    }

    // ---------- TRANSACTIONS CRUD ----------
    suspend fun recordTransaction(
        type: TxType,
        amount: Long,
        category: CategoryItem?,
        accountId: String,
        title: String,
        occurredAtMillis: Long = System.currentTimeMillis()
    ): ActionResult {
        if (amount <= 0L) return ActionResult.Failure("Nominal harus lebih dari 0.")
        val acc = db.accountDao().getById(accountId)
            ?: return ActionResult.Failure("Tambahkan rekening terlebih dahulu.")
        val catId = category?.id ?: if (type == TxType.INCOME) "uncat_in" else "uncat_out"
        val catName = category?.name ?: if (type == TxType.INCOME) "Pemasukan" else "Pengeluaran"
        val iconKey = category?.iconKey ?: if (type == TxType.INCOME) CategoryIconKey.GAJI else CategoryIconKey.LAINNYA
        val cleanTitle = title.trim().ifEmpty { catName }

        return db.withTransaction {
            val delta = if (type == TxType.EXPENSE) -amount else amount
            db.accountDao().adjustBalance(acc.id, delta)
            db.transactionDao().insert(
                TransactionEntity(
                    type = type.name,
                    amount = amount,
                    categoryId = catId,
                    categoryName = catName,
                    iconKey = iconKey.name,
                    accountId = acc.id,
                    toAccountId = null,
                    title = cleanTitle,
                    occurredAtMillis = occurredAtMillis,
                    isCreditPayment = false
                )
            )
            ActionResult.Success
        }
    }

    suspend fun updateTransaction(
        original: TransactionRecord,
        newType: TxType,
        newAmount: Long,
        newCategory: CategoryItem?,
        newAccountId: String,
        newTitle: String,
        newOccurredAtMillis: Long
    ): ActionResult {
        if (newAmount <= 0L) return ActionResult.Failure("Nominal harus lebih dari 0.")
        if (original.type == TxType.TRANSFER) {
            return ActionResult.Failure("Transaksi transfer tidak bisa diubah jenisnya.")
        }
        val newAcc = db.accountDao().getById(newAccountId)
            ?: return ActionResult.Failure("Pilih rekening aktif yang valid.")

        val catId = newCategory?.id ?: original.categoryId
        val catName = newCategory?.name ?: original.categoryName
        val iconKey = newCategory?.iconKey ?: original.iconKey
        val cleanTitle = newTitle.trim().ifEmpty { catName }

        return db.withTransaction {
            if (db.accountDao().getById(original.accountId) != null) {
                val oldDelta = if (original.type == TxType.EXPENSE) original.amount else -original.amount
                db.accountDao().adjustBalance(original.accountId, oldDelta)
            }

            val newDelta = if (newType == TxType.EXPENSE) -newAmount else newAmount
            db.accountDao().adjustBalance(newAcc.id, newDelta)

            db.transactionDao().insert(
                TransactionEntity(
                    id = original.id,
                    type = newType.name,
                    amount = newAmount,
                    categoryId = catId,
                    categoryName = catName,
                    iconKey = iconKey.name,
                    accountId = newAcc.id,
                    toAccountId = null,
                    title = cleanTitle,
                    occurredAtMillis = newOccurredAtMillis,
                    isCreditPayment = original.isCreditPayment
                )
            )
            if (original.isCreditPayment) {
                db.creditPaymentDao().updateByTransactionId(original.id, newAmount, newAcc.id)
            }
            ActionResult.Success
        }
    }

    suspend fun transferBetweenAccounts(
        fromAccountId: String,
        toAccountId: String,
        amount: Long,
        occurredAtMillis: Long = System.currentTimeMillis()
    ): ActionResult {
        if (fromAccountId == toAccountId) return ActionResult.Failure("Pilih rekening tujuan berbeda.")
        if (amount <= 0L) return ActionResult.Failure("Nominal transfer harus lebih dari 0.")

        return db.withTransaction {
            val src = db.accountDao().getById(fromAccountId)
                ?: return@withTransaction ActionResult.Failure("Rekening asal tidak ditemukan.")
            val dst = db.accountDao().getById(toAccountId)
                ?: return@withTransaction ActionResult.Failure("Rekening tujuan tidak ditemukan.")
            if (src.balance < amount) {
                return@withTransaction ActionResult.Failure("Saldo ${src.shortName} tidak mencukupi.")
            }

            db.accountDao().adjustBalance(fromAccountId, -amount)
            db.accountDao().adjustBalance(toAccountId, amount)
            db.transactionDao().insert(
                TransactionEntity(
                    type = TxType.TRANSFER.name,
                    amount = amount,
                    categoryId = "transfer",
                    categoryName = "Transfer",
                    iconKey = CategoryIconKey.TRANSFER.name,
                    accountId = fromAccountId,
                    toAccountId = toAccountId,
                    title = "Transfer ${src.shortName} ke ${dst.shortName}",
                    occurredAtMillis = occurredAtMillis
                )
            )
            ActionResult.Success
        }
    }

    suspend fun deleteTransaction(tx: TransactionRecord) {
        db.withTransaction {
            when (tx.type) {
                TxType.EXPENSE -> db.accountDao().adjustBalance(tx.accountId, tx.amount)
                TxType.INCOME -> db.accountDao().adjustBalance(tx.accountId, -tx.amount)
                TxType.TRANSFER -> {
                    db.accountDao().adjustBalance(tx.accountId, tx.amount)
                    tx.toAccountId?.let { db.accountDao().adjustBalance(it, -tx.amount) }
                }
            }
            if (tx.isCreditPayment) {
                db.creditPaymentDao().deleteByTransactionId(tx.id)
            }
            db.transactionDao().deleteById(tx.id)
        }
    }

    suspend fun restoreTransaction(tx: TransactionRecord) {
        db.withTransaction {
            when (tx.type) {
                TxType.EXPENSE -> db.accountDao().adjustBalance(tx.accountId, -tx.amount)
                TxType.INCOME -> db.accountDao().adjustBalance(tx.accountId, tx.amount)
                TxType.TRANSFER -> {
                    db.accountDao().adjustBalance(tx.accountId, -tx.amount)
                    tx.toAccountId?.let { db.accountDao().adjustBalance(it, tx.amount) }
                }
            }
            db.transactionDao().insert(
                TransactionEntity(
                    id = tx.id,
                    type = tx.type.name,
                    amount = tx.amount,
                    categoryId = tx.categoryId,
                    categoryName = tx.categoryName,
                    iconKey = tx.iconKey.name,
                    accountId = tx.accountId,
                    toAccountId = tx.toAccountId,
                    title = tx.title,
                    occurredAtMillis = tx.occurredAtMillis,
                    isCreditPayment = tx.isCreditPayment
                )
            )
        }
    }

    // ---------- GOALS CRUD ----------
    suspend fun saveGoal(
        existingId: String?,
        name: String,
        targetAmount: Long,
        savedAmount: Long,
        etaLabel: String
    ): ActionResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return ActionResult.Failure("Nama target tidak boleh kosong.")
        if (targetAmount <= 0L) return ActionResult.Failure("Nominal target harus lebih dari 0.")

        val id = existingId ?: "goal_${UUID.randomUUID().toString().take(8)}"
        db.goalDao().upsert(
            SavingsGoalEntity(
                id = id,
                name = cleanName,
                savedAmount = savedAmount.coerceAtLeast(0L),
                targetAmount = targetAmount,
                etaLabel = etaLabel.trim()
            )
        )
        return ActionResult.Success
    }

    suspend fun topUpGoal(goalId: String, fromAccountId: String, amount: Long): ActionResult {
        if (amount <= 0L) return ActionResult.Failure("Nominal setor harus lebih dari 0.")
        return db.withTransaction {
            val goal = db.goalDao().getById(goalId)
                ?: return@withTransaction ActionResult.Failure("Target tabungan tidak ditemukan.")
            val acc = db.accountDao().getById(fromAccountId)
                ?: return@withTransaction ActionResult.Failure("Rekening sumber tidak ditemukan.")
            if (acc.balance < amount) {
                return@withTransaction ActionResult.Failure("Saldo ${acc.shortName} tidak mencukupi.")
            }
            val matchedCat = db.categoryDao().getAll().firstOrNull {
                !it.isIncome && (it.iconKey == CategoryIconKey.INVESTASI.name || it.name.contains("tabung", ignoreCase = true))
            }
            db.accountDao().adjustBalance(fromAccountId, -amount)
            db.goalDao().addSaved(goalId, amount)
            db.transactionDao().insert(
                TransactionEntity(
                    type = TxType.EXPENSE.name,
                    amount = amount,
                    categoryId = matchedCat?.id ?: "cat_goal",
                    categoryName = matchedCat?.name ?: "Target Tabungan",
                    iconKey = matchedCat?.iconKey ?: CategoryIconKey.INVESTASI.name,
                    accountId = acc.id,
                    toAccountId = null,
                    title = "Tabungan: ${goal.name}",
                    occurredAtMillis = System.currentTimeMillis()
                )
            )
            ActionResult.Success
        }
    }

    suspend fun deleteGoal(goalId: String) {
        db.goalDao().deleteById(goalId)
    }

    // ---------- RECURRING BILLS CRUD ----------
    suspend fun saveBill(
        existingId: String?,
        title: String,
        dueLabel: String,
        amount: Long,
        accountId: String,
        paymentFacilityId: String = ""
    ): ActionResult {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return ActionResult.Failure("Nama tagihan tidak boleh kosong.")
        if (amount <= 0L) return ActionResult.Failure("Nominal tagihan harus lebih dari 0.")

        val existing = existingId?.let { db.recurringBillDao().getById(it) }
        val id = existingId ?: "bill_${UUID.randomUUID().toString().take(8)}"
        db.recurringBillDao().upsert(
            RecurringBillEntity(
                id = id,
                title = cleanTitle,
                dueLabel = dueLabel.trim().ifEmpty { "Bulanan" },
                amount = amount,
                accountId = accountId,
                paid = existing?.paid ?: false,
                paymentFacilityId = paymentFacilityId.trim()
            )
        )
        return ActionResult.Success
    }

    suspend fun payRecurringBill(
        billId: String,
        overrideAccountId: String? = null,
        overrideFacilityId: String? = null,
        overrideAmount: Long? = null,
        paidAtMillis: Long = System.currentTimeMillis()
    ): ActionResult {
        return db.withTransaction {
            val bill = db.recurringBillDao().getById(billId)
                ?: return@withTransaction ActionResult.Failure("Tagihan tidak ditemukan.")
            if (bill.paid) return@withTransaction ActionResult.Failure("Tagihan sudah lunas.")

            val finalAmount = (overrideAmount ?: bill.amount).coerceAtLeast(0L)
            if (finalAmount <= 0L) {
                return@withTransaction ActionResult.Failure("Nominal tagihan bulan ini harus lebih dari 0.")
            }

            // Prioritas pembayar: overrideFacilityId -> bill.paymentFacilityId (jika overrideAccountId kosong) -> Rekening Kas
            val targetFacilityId = when {
                !overrideFacilityId.isNullOrBlank() -> overrideFacilityId.trim()
                !overrideAccountId.isNullOrBlank() -> ""
                else -> bill.paymentFacilityId.trim()
            }

            if (targetFacilityId.isNotEmpty()) {
                val facility = db.creditFacilityDao().getById(targetFacilityId)
                    ?: return@withTransaction ActionResult.Failure("Kartu Kredit / PayLater pembayar tidak ditemukan.")
                val paidDate = MoneyCalculator.toLocalDate(paidAtMillis)
                val targetYm = PeriodResolver.resolveStatementYearMonthForDate(facility.statementDay, paidDate)
                val cycleLabel = CreditCalculator.formatYearMonthLabel(targetYm.toString())

                db.recurringBillDao().markPaidWithAmount(billId, true, finalAmount)
                db.creditPlanDao().upsert(
                    CreditPlanEntity(
                        id = "plan_bill_${UUID.randomUUID().toString().take(8)}",
                        facilityId = facility.id,
                        kind = CreditPlanKind.BELANJA_RETAIL.name,
                        title = "${bill.title} ($cycleLabel)",
                        principalAmount = finalAmount,
                        tenorMonths = 1,
                        interestRateMonthlyPct = 0.0,
                        adminFee = 0L,
                        adminFeeMode = AdminFeeMode.FIRST_BILL.name,
                        startYearMonth = targetYm.toString(),
                        createdAtMillis = System.currentTimeMillis(),
                        responsiblePerson = "",
                        isPreExisting = false,
                        startingInstallmentNumber = 1,
                        purchaseDateMillis = paidAtMillis,
                        note = "Tagihan rutin otomatis via ${facility.name}",
                        fixedMonthlyAmount = finalAmount
                    )
                )
                return@withTransaction ActionResult.Success
            }

            val payAccId = overrideAccountId?.takeIf { it.isNotBlank() } ?: bill.accountId
            val acc = db.accountDao().getById(payAccId)
                ?: return@withTransaction ActionResult.Failure("Pilih rekening pembayar yang valid.")
            if (acc.balance < finalAmount) {
                return@withTransaction ActionResult.Failure("Saldo ${acc.shortName} tidak mencukupi.")
            }

            val matchedCat = db.categoryDao().getAll().firstOrNull {
                !it.isIncome && (it.iconKey == CategoryIconKey.TAGIHAN.name || it.name.contains("tagih", ignoreCase = true))
            }

            db.recurringBillDao().markPaidWithAmount(billId, true, finalAmount)
            db.accountDao().adjustBalance(acc.id, -finalAmount)
            db.transactionDao().insert(
                TransactionEntity(
                    type = TxType.EXPENSE.name,
                    amount = finalAmount,
                    categoryId = matchedCat?.id ?: "cat_tagihan",
                    categoryName = matchedCat?.name ?: "Tagihan",
                    iconKey = matchedCat?.iconKey ?: CategoryIconKey.TAGIHAN.name,
                    accountId = acc.id,
                    toAccountId = null,
                    title = bill.title,
                    occurredAtMillis = paidAtMillis
                )
            )
            ActionResult.Success
        }
    }

    suspend fun resetAllBillsPaid() {
        db.recurringBillDao().resetAllPaid()
    }

    suspend fun deleteBill(billId: String) {
        db.recurringBillDao().deleteById(billId)
    }

    // ---------- DEBTS CRUD & INSTALLMENTS ----------
    suspend fun saveDebt(
        existingId: String?,
        personName: String,
        note: String,
        isReceivable: Boolean,
        amount: Long,
        dueDateLabel: String = ""
    ): ActionResult {
        val cleanName = personName.trim()
        if (cleanName.isEmpty()) return ActionResult.Failure("Nama pihak tidak boleh kosong.")
        if (amount <= 0L) return ActionResult.Failure("Nominal harus lebih dari 0.")

        val existing = existingId?.let { db.debtDao().getById(it) }
        val id = existingId ?: "debt_${UUID.randomUUID().toString().take(8)}"
        val preservedPaid = (existing?.paidAmount ?: 0L).coerceAtMost(amount)
        val isSettled = preservedPaid >= amount
        val finalPaid = if (isSettled) amount else preservedPaid

        db.debtDao().upsert(
            DebtRecordEntity(
                id = id,
                personName = cleanName,
                note = note.trim(),
                isReceivable = isReceivable,
                amount = amount,
                paidAmount = finalPaid,
                dueDateLabel = dueDateLabel.trim(),
                settled = isSettled
            )
        )
        return ActionResult.Success
    }

    suspend fun payDebtInstallment(debtId: String, paymentDelta: Long): ActionResult {
        if (paymentDelta <= 0L) return ActionResult.Failure("Nominal cicilan harus lebih dari 0.")
        val existing = db.debtDao().getById(debtId)
            ?: return ActionResult.Failure("Catatan tidak ditemukan.")
        val nextPaid = (existing.paidAmount + paymentDelta).coerceAtMost(existing.amount)
        val nextSettled = nextPaid >= existing.amount
        db.debtDao().updatePaymentState(debtId, nextPaid, nextSettled)
        return ActionResult.Success
    }

    suspend fun settleDebt(debtId: String, settled: Boolean) {
        val existing = db.debtDao().getById(debtId) ?: return
        val nextPaid = if (settled) existing.amount else 0L
        db.debtDao().updatePaymentState(debtId, nextPaid, settled)
    }

    suspend fun deleteDebt(debtId: String) {
        db.debtDao().deleteById(debtId)
    }

    // ---------- CREDIT CARDS, PAYLATER & LOAN ON APP ----------
    suspend fun saveCreditFacility(
        existingId: String?,
        name: String,
        kind: CreditFacilityKind,
        creditLimit: Long,
        statementDay: Int,
        dueDaysAfterStatement: Int,
        monthlyFee: Long,
        feeLabel: String,
        initialCarryBalance: Long
    ): ActionResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return ActionResult.Failure("Nama kartu atau PayLater tidak boleh kosong.")
        if (statementDay !in 1..28) return ActionResult.Failure("Tanggal cetak tagihan wajib diisi antara 1 sampai 28.")
        if (dueDaysAfterStatement !in 1..60) return ActionResult.Failure("Jatuh tempo wajib diisi antara 1 sampai 60 hari.")
        val cleanFeeLabel = feeLabel.trim().ifEmpty {
            if (kind == CreditFacilityKind.CREDIT_CARD) "Biaya Materai / Tagihan" else "Biaya Layanan"
        }

        db.withTransaction {
            val id = existingId ?: "cf_${UUID.randomUUID().toString().take(8)}"
            val sortOrder = existingId?.let { db.creditFacilityDao().getById(it)?.sortOrder }
                ?: db.creditFacilityDao().count()
            db.creditFacilityDao().upsert(
                CreditFacilityEntity(
                    id = id,
                    name = cleanName,
                    kind = kind.name,
                    creditLimit = creditLimit.coerceAtLeast(0L),
                    statementDay = statementDay.coerceIn(1, 28),
                    dueDaysAfterStatement = dueDaysAfterStatement.coerceIn(1, 60),
                    monthlyFee = monthlyFee.coerceAtLeast(0L),
                    feeLabel = cleanFeeLabel,
                    initialCarryBalance = initialCarryBalance,
                    sortOrder = sortOrder
                )
            )
        }
        return ActionResult.Success
    }

    suspend fun deleteCreditFacility(facilityId: String) {
        db.withTransaction {
            db.creditPlanDao().deleteByFacilityId(facilityId)
            db.creditPaymentDao().deleteByFacilityId(facilityId)
            db.creditFacilityDao().deleteById(facilityId)
        }
    }

    suspend fun saveCreditPlan(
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
        responsiblePerson: String = "",
        disburseToAccountId: String? = null,
        isPreExisting: Boolean = false,
        startingInstallmentNumber: Int = 1,
        purchaseDateMillis: Long = 0L,
        note: String = "",
        fixedMonthlyAmount: Long = 0L
    ): ActionResult {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return ActionResult.Failure("Nama transaksi, barang, atau pinjaman wajib diisi.")
        if (principalAmount <= 0L) return ActionResult.Failure("Nominal harus lebih dari 0.")
        val safeTenor = if (kind == CreditPlanKind.BELANJA_RETAIL) 1 else tenorMonths
        if (safeTenor !in 1..120) return ActionResult.Failure("Tenor harus antara 1 sampai 120 bulan.")
        if (startingInstallmentNumber !in 1..safeTenor) {
            return ActionResult.Failure("Cicilan ke- harus antara 1 sampai $safeTenor.")
        }
        val facility = db.creditFacilityDao().getById(facilityId)
            ?: return ActionResult.Failure("Pilih kartu kredit atau PayLater terlebih dahulu.")

        return db.withTransaction {
            val existing = existingId?.let { db.creditPlanDao().getById(it) }
            val id = existingId ?: "plan_${UUID.randomUUID().toString().take(8)}"
            val now = System.currentTimeMillis()
            val safePreExisting = if (kind == CreditPlanKind.BELANJA_RETAIL) false else isPreExisting
            val safeStartNum = if (safePreExisting) startingInstallmentNumber.coerceIn(1, safeTenor) else 1
            val finalPurchaseMillis = if (purchaseDateMillis > 0L) purchaseDateMillis else (existing?.purchaseDateMillis ?: now)

            db.creditPlanDao().upsert(
                CreditPlanEntity(
                    id = id,
                    facilityId = facility.id,
                    kind = kind.name,
                    title = cleanTitle,
                    principalAmount = principalAmount,
                    tenorMonths = safeTenor,
                    interestRateMonthlyPct = if (safePreExisting || kind == CreditPlanKind.BELANJA_RETAIL) 0.0 else interestRateMonthlyPct.coerceAtLeast(0.0),
                    adminFee = if (safePreExisting || kind == CreditPlanKind.BELANJA_RETAIL) 0L else adminFee.coerceAtLeast(0L),
                    adminFeeMode = adminFeeMode.name,
                    startYearMonth = startYearMonth.trim(),
                    createdAtMillis = existing?.createdAtMillis ?: now,
                    responsiblePerson = responsiblePerson.trim(),
                    isPreExisting = safePreExisting,
                    startingInstallmentNumber = safeStartNum,
                    purchaseDateMillis = finalPurchaseMillis,
                    note = note.trim(),
                    fixedMonthlyAmount = fixedMonthlyAmount.coerceAtLeast(0L)
                )
            )

            // Cicilan yang sudah berjalan sebelum pakai aplikasi TIDAK membuat transaksi dan tidak mengubah saldo.
            if (!safePreExisting && existing == null && kind == CreditPlanKind.LOAN_ON_APP && !disburseToAccountId.isNullOrBlank()) {
                val targetAcc = db.accountDao().getById(disburseToAccountId)
                if (targetAcc != null) {
                    val netCash = if (adminFeeMode == AdminFeeMode.DEDUCT_DISBURSEMENT) {
                        (principalAmount - adminFee.coerceAtLeast(0L)).coerceAtLeast(0L)
                    } else {
                        principalAmount
                    }
                    if (netCash > 0L) {
                        val loanCat = db.categoryDao().getAll().firstOrNull {
                            it.isIncome && (it.iconKey == CategoryIconKey.PINJAMAN.name || it.name.contains("loan", ignoreCase = true))
                        }
                        db.accountDao().adjustBalance(targetAcc.id, netCash)
                        db.transactionDao().insert(
                            TransactionEntity(
                                type = TxType.INCOME.name,
                                amount = netCash,
                                categoryId = loanCat?.id ?: "cat_loan_in",
                                categoryName = loanCat?.name ?: "Loan on App",
                                iconKey = loanCat?.iconKey ?: CategoryIconKey.PINJAMAN.name,
                                accountId = targetAcc.id,
                                toAccountId = null,
                                title = "Cair Loan (${facility.name}): $cleanTitle",
                                occurredAtMillis = finalPurchaseMillis
                            )
                        )
                    }
                }
            }
            ActionResult.Success
        }
    }

    suspend fun deleteCreditPlan(planId: String) {
        db.creditPlanDao().deleteById(planId)
    }

    suspend fun restoreCreditPlan(plan: CreditPlan) {
        db.creditPlanDao().upsert(
            CreditPlanEntity(
                id = plan.id,
                facilityId = plan.facilityId,
                kind = plan.kind.name,
                title = plan.title,
                principalAmount = plan.principalAmount,
                tenorMonths = plan.tenorMonths,
                interestRateMonthlyPct = plan.interestRateMonthlyPct,
                adminFee = plan.adminFee,
                adminFeeMode = plan.adminFeeMode.name,
                startYearMonth = plan.startYearMonth,
                createdAtMillis = plan.createdAtMillis,
                responsiblePerson = plan.responsiblePerson,
                isPreExisting = plan.isPreExisting,
                startingInstallmentNumber = plan.safeStartInstallment,
                purchaseDateMillis = plan.purchaseDateMillis,
                note = plan.note,
                fixedMonthlyAmount = plan.fixedMonthlyAmount
            )
        )
    }

    suspend fun payFacilityStatement(
        facilityId: String,
        cycleYearMonth: String,
        amount: Long,
        fromAccountId: String
    ): ActionResult {
        if (amount <= 0L) return ActionResult.Failure("Nominal pembayaran harus lebih dari 0.")
        return db.withTransaction {
            val facility = db.creditFacilityDao().getById(facilityId)
                ?: return@withTransaction ActionResult.Failure("Kartu atau PayLater tidak ditemukan.")
            val acc = db.accountDao().getById(fromAccountId)
                ?: return@withTransaction ActionResult.Failure("Pilih rekening pembayar terlebih dahulu.")
            if (acc.balance < amount) {
                return@withTransaction ActionResult.Failure("Saldo ${acc.shortName} tidak mencukupi.")
            }

            val cicilanCat = db.categoryDao().getAll().firstOrNull {
                !it.isIncome && (it.iconKey == CategoryIconKey.CICILAN.name || it.name.contains("cicil", ignoreCase = true))
            }

            val now = System.currentTimeMillis()
            db.accountDao().adjustBalance(acc.id, -amount)
            val txId = db.transactionDao().insert(
                TransactionEntity(
                    type = TxType.EXPENSE.name,
                    amount = amount,
                    categoryId = cicilanCat?.id ?: "cat_cicilan",
                    categoryName = cicilanCat?.name ?: "Cicilan & Kartu",
                    iconKey = cicilanCat?.iconKey ?: CategoryIconKey.CICILAN.name,
                    accountId = acc.id,
                    toAccountId = null,
                    title = "Bayar ${facility.name} · ${CreditCalculator.formatYearMonthLabel(cycleYearMonth)}",
                    occurredAtMillis = now,
                    isCreditPayment = true
                )
            )
            db.creditPaymentDao().insert(
                CreditPaymentEntity(
                    facilityId = facility.id,
                    cycleYearMonth = cycleYearMonth,
                    amount = amount,
                    fromAccountId = acc.id,
                    transactionId = txId,
                    paidAtMillis = now
                )
            )
            ActionResult.Success
        }
    }

    // ---------- BILLING CONTACTS (DAFTAR ORANG CICILAN) ----------
    suspend fun saveBillingContact(
        existingId: String?,
        name: String,
        phone: String,
        email: String,
        note: String
    ): ActionResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return ActionResult.Failure("Nama orang tidak boleh kosong.")
        val id = existingId ?: "bc_${UUID.randomUUID().toString().take(8)}"
        db.billingContactDao().upsert(
            BillingContactEntity(
                id = id,
                name = cleanName,
                phone = phone.trim(),
                email = email.trim(),
                note = note.trim()
            )
        )
        return ActionResult.Success
    }

    suspend fun deleteBillingContact(contactId: String) {
        db.billingContactDao().deleteById(contactId)
    }

    // ---------- JSON BACKUP & RESTORE ----------
    suspend fun exportBackupJson(): String {
        val prefs = userPrefs.first()
        val payload = db.withTransaction {
            BackupPayload(
                exportedAtMillis = System.currentTimeMillis(),
                displayName = prefs.displayName,
                ledgerSubtitle = prefs.ledgerSubtitle,
                currencySymbol = prefs.currencySymbol,
                cycleStartDay = prefs.cycleStartDay,
                accounts = db.accountDao().getAll().map { it.toDomain() },
                categories = db.categoryDao().getAll().map { it.toDomain() },
                transactions = db.transactionDao().getAll().map { it.toDomain() },
                goals = db.goalDao().getAll().map { it.toDomain() },
                bills = db.recurringBillDao().getAll().map { it.toDomain() },
                debts = db.debtDao().getAll().map { it.toDomain() },
                facilities = db.creditFacilityDao().getAll().map { it.toDomain() },
                creditPlans = db.creditPlanDao().getAll().map { it.toDomain() },
                creditPayments = db.creditPaymentDao().getAll().map { it.toDomain() },
                billingContacts = db.billingContactDao().getAll().map { it.toDomain() }
            )
        }
        return BackupSerializer.encode(payload)
    }

    suspend fun restoreBackupJson(jsonText: String): ActionResult {
        val payload = try {
            BackupSerializer.decode(jsonText)
        } catch (e: Exception) {
            return ActionResult.Failure("File backup rusak atau tidak sesuai: ${e.message}")
        }

        db.withTransaction {
            db.billingContactDao().deleteAll()
            db.creditPaymentDao().deleteAll()
            db.creditPlanDao().deleteAll()
            db.creditFacilityDao().deleteAll()
            db.transactionDao().deleteAll()
            db.accountDao().deleteAll()
            db.categoryDao().deleteAll()
            db.goalDao().deleteAll()
            db.recurringBillDao().deleteAll()
            db.debtDao().deleteAll()

            db.accountDao().upsertAll(
                payload.accounts.map {
                    AccountEntity(it.id, it.name, it.shortName, it.hint, it.kind.name, it.balance, it.sortOrder)
                }
            )
            db.categoryDao().upsertAll(
                payload.categories.map {
                    CategoryEntity(it.id, it.name, it.isIncome, it.iconKey.name, it.budgetCap, it.sortOrder)
                }
            )
            db.transactionDao().insertAll(
                payload.transactions.map {
                    TransactionEntity(
                        id = it.id,
                        type = it.type.name,
                        amount = it.amount,
                        categoryId = it.categoryId,
                        categoryName = it.categoryName,
                        iconKey = it.iconKey.name,
                        accountId = it.accountId,
                        toAccountId = it.toAccountId,
                        title = it.title,
                        occurredAtMillis = it.occurredAtMillis,
                        isCreditPayment = it.isCreditPayment
                    )
                }
            )
            db.goalDao().upsertAll(
                payload.goals.map {
                    SavingsGoalEntity(it.id, it.name, it.savedAmount, it.targetAmount, it.etaLabel)
                }
            )
            db.recurringBillDao().upsertAll(
                payload.bills.map {
                    RecurringBillEntity(it.id, it.title, it.dueLabel, it.amount, it.accountId, it.paid, it.paymentFacilityId)
                }
            )
            db.debtDao().upsertAll(
                payload.debts.map {
                    DebtRecordEntity(
                        it.id, it.personName, it.note, it.isReceivable,
                        it.amount, it.paidAmount, it.dueDateLabel, it.settled
                    )
                }
            )
            db.creditFacilityDao().upsertAll(
                payload.facilities.map {
                    CreditFacilityEntity(
                        it.id, it.name, it.kind.name, it.creditLimit,
                        it.statementDay, it.dueDaysAfterStatement,
                        it.monthlyFee, it.feeLabel, it.initialCarryBalance, it.sortOrder
                    )
                }
            )
            db.creditPlanDao().upsertAll(
                payload.creditPlans.map {
                    CreditPlanEntity(
                        it.id, it.facilityId, it.kind.name, it.title,
                        it.principalAmount, it.tenorMonths, it.interestRateMonthlyPct,
                        it.adminFee, it.adminFeeMode.name, it.startYearMonth, it.createdAtMillis,
                        it.responsiblePerson, it.isPreExisting, it.safeStartInstallment,
                        it.purchaseDateMillis, it.note, it.fixedMonthlyAmount
                    )
                }
            )
            db.creditPaymentDao().insertAll(
                payload.creditPayments.map {
                    CreditPaymentEntity(
                        id = it.id, facilityId = it.facilityId, cycleYearMonth = it.cycleYearMonth,
                        amount = it.amount, fromAccountId = it.fromAccountId,
                        transactionId = it.transactionId, paidAtMillis = it.paidAtMillis
                    )
                }
            )
            db.billingContactDao().upsertAll(
                payload.billingContacts.map {
                    BillingContactEntity(
                        id = it.id,
                        name = it.name,
                        phone = it.phone,
                        email = it.email,
                        note = it.note
                    )
                }
            )
        }

        preferences.setProfile(payload.displayName, payload.ledgerSubtitle)
        preferences.setCurrencySymbol(payload.currencySymbol)
        preferences.setCycleStartDay(payload.cycleStartDay)
        return ActionResult.Success
    }

    // ---------- PREFERENCES & RESET ----------
    suspend fun setProfile(displayName: String, ledgerSubtitle: String) =
        preferences.setProfile(displayName, ledgerSubtitle)

    suspend fun setCurrencySymbol(symbol: String) = preferences.setCurrencySymbol(symbol)
    suspend fun setPalette(palette: AppPalette) = preferences.setPalette(palette)
    suspend fun setThemePreference(theme: ThemePreference) = preferences.setThemePreference(theme)
    suspend fun setCycleStartDay(day: Int) = preferences.setCycleStartDay(day)
    suspend fun setHideAmounts(hidden: Boolean) = preferences.setHideAmounts(hidden)
    suspend fun setBiometricLock(enabled: Boolean) = preferences.setBiometricLock(enabled)
    suspend fun setBiometricPromptShown() = preferences.setBiometricPromptShown()
    suspend fun setHomeQuickActions(actions: List<QuickActionId>) = preferences.setHomeQuickActions(actions)
    suspend fun setHomePinnedFacilityIds(facilityIds: List<String>) = preferences.setHomePinnedFacilityIds(facilityIds)
    suspend fun setHomeBudgetCategoryIds(categoryIds: List<String>) = preferences.setHomeBudgetCategoryIds(categoryIds)
    suspend fun setWeeklyAutoBackupEnabled(enabled: Boolean) = preferences.setWeeklyAutoBackupEnabled(enabled)
    suspend fun setShowQuickActionsOnHome(show: Boolean) = preferences.setShowQuickActionsOnHome(show)
    suspend fun setShowBudgetOnHome(show: Boolean) = preferences.setShowBudgetOnHome(show)
    suspend fun setAutoCheckUpdates(enabled: Boolean) = preferences.setAutoCheckUpdates(enabled)
    suspend fun setAutoDownloadUpdates(enabled: Boolean) = preferences.setAutoDownloadUpdates(enabled)
    suspend fun setBillRemindersEnabled(enabled: Boolean) = preferences.setBillRemindersEnabled(enabled)

    suspend fun resetAllData() {
        db.withTransaction {
            db.billingContactDao().deleteAll()
            db.creditPaymentDao().deleteAll()
            db.creditPlanDao().deleteAll()
            db.creditFacilityDao().deleteAll()
            db.transactionDao().deleteAll()
            db.accountDao().deleteAll()
            db.categoryDao().deleteAll()
            db.goalDao().deleteAll()
            db.recurringBillDao().deleteAll()
            db.debtDao().deleteAll()
        }
    }
}
