package com.servvo.moneytracker.data

import androidx.room.withTransaction
import com.servvo.moneytracker.data.local.AccountEntity
import com.servvo.moneytracker.data.local.AppPreferences
import com.servvo.moneytracker.data.local.CategoryEntity
import com.servvo.moneytracker.data.local.DebtRecordEntity
import com.servvo.moneytracker.data.local.MoneyTrackerDatabase
import com.servvo.moneytracker.data.local.RecurringBillEntity
import com.servvo.moneytracker.data.local.SavingsGoalEntity
import com.servvo.moneytracker.data.local.TransactionEntity
import com.servvo.moneytracker.data.local.UserPrefs
import com.servvo.moneytracker.domain.Account
import com.servvo.moneytracker.domain.AccountKind
import com.servvo.moneytracker.domain.AppPalette
import com.servvo.moneytracker.domain.CategoryIconKey
import com.servvo.moneytracker.domain.CategoryItem
import com.servvo.moneytracker.domain.DebtRecord
import com.servvo.moneytracker.domain.RecurringBill
import com.servvo.moneytracker.domain.SavingsGoal
import com.servvo.moneytracker.domain.ThemePreference
import com.servvo.moneytracker.domain.TransactionRecord
import com.servvo.moneytracker.domain.TxType
import kotlinx.coroutines.flow.Flow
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
        val cleanHint = hint.trim().ifEmpty { kind.label }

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
                CategoryEntity("cat_tagihan", "Tagihan", false, CategoryIconKey.TAGIHAN.name, 0L, existingCount + 2),
                CategoryEntity("cat_belanja", "Belanja", false, CategoryIconKey.BELANJA.name, 0L, existingCount + 3),
                CategoryEntity("cat_gaji", "Gaji / Pemasukan", true, CategoryIconKey.GAJI.name, 0L, existingCount + 4)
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
                    occurredAtMillis = occurredAtMillis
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
        val catId = newCategory?.id ?: original.categoryId
        val catName = newCategory?.name ?: original.categoryName
        val iconKey = newCategory?.iconKey ?: original.iconKey
        val cleanTitle = newTitle.trim().ifEmpty { catName }

        return db.withTransaction {
            // Reverse original balance impact
            val oldDelta = if (original.type == TxType.EXPENSE) original.amount else -original.amount
            db.accountDao().adjustBalance(original.accountId, oldDelta)

            // Apply new balance impact
            val newDelta = if (newType == TxType.EXPENSE) -newAmount else newAmount
            db.accountDao().adjustBalance(newAccountId, newDelta)

            db.transactionDao().insert(
                TransactionEntity(
                    id = original.id,
                    type = newType.name,
                    amount = newAmount,
                    categoryId = catId,
                    categoryName = catName,
                    iconKey = iconKey.name,
                    accountId = newAccountId,
                    toAccountId = null,
                    title = cleanTitle,
                    occurredAtMillis = newOccurredAtMillis
                )
            )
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
                    title = "Transfer ${src.shortName} → ${dst.shortName}",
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
                    occurredAtMillis = tx.occurredAtMillis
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
                etaLabel = etaLabel.trim().ifEmpty { "Tanpa tenggat" }
            )
        )
        return ActionResult.Success
    }

    suspend fun topUpGoal(goalId: String, fromAccountId: String, amount: Long): ActionResult {
        if (amount <= 0L) return ActionResult.Failure("Nominal setor harus lebih dari 0.")
        return db.withTransaction {
            val acc = db.accountDao().getById(fromAccountId)
                ?: return@withTransaction ActionResult.Failure("Rekening sumber tidak ditemukan.")
            if (acc.balance < amount) {
                return@withTransaction ActionResult.Failure("Saldo ${acc.shortName} tidak mencukupi.")
            }
            db.accountDao().adjustBalance(fromAccountId, -amount)
            db.goalDao().addSaved(goalId, amount)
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
        accountId: String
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
                paid = existing?.paid ?: false
            )
        )
        return ActionResult.Success
    }

    suspend fun payRecurringBill(billId: String, overrideAccountId: String? = null): ActionResult {
        return db.withTransaction {
            val bill = db.recurringBillDao().getById(billId)
                ?: return@withTransaction ActionResult.Failure("Tagihan tidak ditemukan.")
            if (bill.paid) return@withTransaction ActionResult.Failure("Tagihan sudah lunas.")
            val payAccId = overrideAccountId ?: bill.accountId
            val acc = db.accountDao().getById(payAccId)
                ?: return@withTransaction ActionResult.Failure("Pilih rekening pembayar yang valid.")
            if (acc.balance < bill.amount) {
                return@withTransaction ActionResult.Failure("Saldo ${acc.shortName} tidak mencukupi.")
            }

            db.recurringBillDao().setPaid(billId, true)
            db.accountDao().adjustBalance(acc.id, -bill.amount)
            db.transactionDao().insert(
                TransactionEntity(
                    type = TxType.EXPENSE.name,
                    amount = bill.amount,
                    categoryId = "cat_tagihan",
                    categoryName = "Tagihan",
                    iconKey = CategoryIconKey.TAGIHAN.name,
                    accountId = acc.id,
                    toAccountId = null,
                    title = bill.title,
                    occurredAtMillis = System.currentTimeMillis()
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

    // ---------- DEBTS CRUD ----------
    suspend fun saveDebt(
        existingId: String?,
        personName: String,
        note: String,
        isReceivable: Boolean,
        amount: Long
    ): ActionResult {
        val cleanName = personName.trim()
        if (cleanName.isEmpty()) return ActionResult.Failure("Nama pihak tidak boleh kosong.")
        if (amount <= 0L) return ActionResult.Failure("Nominal harus lebih dari 0.")

        val id = existingId ?: "debt_${UUID.randomUUID().toString().take(8)}"
        db.debtDao().upsert(
            DebtRecordEntity(
                id = id,
                personName = cleanName,
                note = note.trim(),
                isReceivable = isReceivable,
                amount = amount,
                settled = false
            )
        )
        return ActionResult.Success
    }

    suspend fun settleDebt(debtId: String, settled: Boolean) {
        db.debtDao().setSettled(debtId, settled)
    }

    suspend fun deleteDebt(debtId: String) {
        db.debtDao().deleteById(debtId)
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
    suspend fun setShowQuickActionsOnHome(show: Boolean) = preferences.setShowQuickActionsOnHome(show)
    suspend fun setShowBudgetOnHome(show: Boolean) = preferences.setShowBudgetOnHome(show)

    suspend fun resetAllData() {
        db.withTransaction {
            db.transactionDao().deleteAll()
            db.accountDao().deleteAll()
            db.categoryDao().deleteAll()
            db.goalDao().deleteAll()
            db.recurringBillDao().deleteAll()
            db.debtDao().deleteAll()
        }
    }
}
