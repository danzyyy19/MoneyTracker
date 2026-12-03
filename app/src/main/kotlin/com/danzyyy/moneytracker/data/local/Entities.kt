package com.danzyyy.moneytracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.danzyyy.moneytracker.domain.Account
import com.danzyyy.moneytracker.domain.AccountKind
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.BillingContact
import com.danzyyy.moneytracker.domain.CategoryIconKey
import com.danzyyy.moneytracker.domain.CategoryItem
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPaymentRecord
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.DebtRecord
import com.danzyyy.moneytracker.domain.RecurringBill
import com.danzyyy.moneytracker.domain.SavingsGoal
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortName: String,
    val hint: String,
    val kind: String,
    val balance: Long,
    val sortOrder: Int
) {
    fun toDomain() = Account(
        id = id,
        name = name,
        shortName = shortName,
        hint = hint,
        kind = runCatching { AccountKind.valueOf(kind) }.getOrDefault(AccountKind.BANK),
        balance = balance,
        sortOrder = sortOrder
    )
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val isIncome: Boolean,
    val iconKey: String,
    val budgetCap: Long,
    val sortOrder: Int
) {
    fun toDomain() = CategoryItem(
        id = id,
        name = name,
        isIncome = isIncome,
        iconKey = runCatching { CategoryIconKey.valueOf(iconKey) }.getOrDefault(CategoryIconKey.LAINNYA),
        budgetCap = budgetCap,
        sortOrder = sortOrder
    )
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String,
    val amount: Long,
    val categoryId: String,
    val categoryName: String,
    val iconKey: String,
    val accountId: String,
    val toAccountId: String?,
    val title: String,
    val occurredAtMillis: Long,
    val isCreditPayment: Boolean = false
) {
    fun toDomain() = TransactionRecord(
        id = id,
        type = runCatching { TxType.valueOf(type) }.getOrDefault(TxType.EXPENSE),
        amount = amount,
        categoryId = categoryId,
        categoryName = categoryName,
        iconKey = runCatching { CategoryIconKey.valueOf(iconKey) }.getOrDefault(CategoryIconKey.LAINNYA),
        accountId = accountId,
        toAccountId = toAccountId,
        title = title,
        occurredAtMillis = occurredAtMillis,
        isCreditPayment = isCreditPayment
    )
}

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    val savedAmount: Long,
    val targetAmount: Long,
    val etaLabel: String
) {
    fun toDomain() = SavingsGoal(
        id = id,
        name = name,
        savedAmount = savedAmount,
        targetAmount = targetAmount,
        etaLabel = etaLabel
    )
}

@Entity(tableName = "recurring_bills")
data class RecurringBillEntity(
    @PrimaryKey val id: String,
    val title: String,
    val dueLabel: String,
    val amount: Long,
    val accountId: String,
    val paid: Boolean,
    val paymentFacilityId: String = ""
) {
    fun toDomain() = RecurringBill(
        id = id,
        title = title,
        dueLabel = dueLabel,
        amount = amount,
        accountId = accountId,
        paid = paid,
        paymentFacilityId = paymentFacilityId
    )
}

@Entity(tableName = "debt_records")
data class DebtRecordEntity(
    @PrimaryKey val id: String,
    val personName: String,
    val note: String,
    val isReceivable: Boolean,
    val amount: Long,
    val paidAmount: Long = 0L,
    val dueDateLabel: String = "",
    val settled: Boolean
) {
    fun toDomain() = DebtRecord(
        id = id,
        personName = personName,
        note = note,
        isReceivable = isReceivable,
        amount = amount,
        paidAmount = paidAmount,
        dueDateLabel = dueDateLabel,
        settled = settled
    )
}

@Entity(tableName = "credit_facilities")
data class CreditFacilityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val kind: String,
    val creditLimit: Long,
    val statementDay: Int,
    val dueDaysAfterStatement: Int,
    val monthlyFee: Long,
    val feeLabel: String,
    val initialCarryBalance: Long,
    val sortOrder: Int
) {
    fun toDomain() = CreditFacility(
        id = id,
        name = name,
        kind = runCatching { CreditFacilityKind.valueOf(kind) }.getOrDefault(CreditFacilityKind.CREDIT_CARD),
        creditLimit = creditLimit,
        statementDay = statementDay,
        dueDaysAfterStatement = dueDaysAfterStatement,
        monthlyFee = monthlyFee,
        feeLabel = feeLabel,
        initialCarryBalance = initialCarryBalance,
        sortOrder = sortOrder
    )
}

@Entity(tableName = "credit_plans")
data class CreditPlanEntity(
    @PrimaryKey val id: String,
    val facilityId: String,
    val kind: String,
    val title: String,
    val principalAmount: Long,
    val tenorMonths: Int,
    val interestRateMonthlyPct: Double,
    val adminFee: Long,
    val adminFeeMode: String,
    val startYearMonth: String,
    val createdAtMillis: Long,
    val responsiblePerson: String = "",
    val isPreExisting: Boolean = false,
    val startingInstallmentNumber: Int = 1,
    val purchaseDateMillis: Long = 0L,
    val note: String = "",
    val fixedMonthlyAmount: Long = 0L
) {
    fun toDomain() = CreditPlan(
        id = id,
        facilityId = facilityId,
        kind = runCatching { CreditPlanKind.valueOf(kind) }.getOrDefault(CreditPlanKind.CICILAN_BARANG),
        title = title,
        principalAmount = principalAmount,
        tenorMonths = tenorMonths,
        interestRateMonthlyPct = interestRateMonthlyPct,
        adminFee = adminFee,
        adminFeeMode = runCatching { AdminFeeMode.valueOf(adminFeeMode) }.getOrDefault(AdminFeeMode.FIRST_BILL),
        startYearMonth = startYearMonth,
        createdAtMillis = createdAtMillis,
        responsiblePerson = responsiblePerson,
        isPreExisting = isPreExisting,
        startingInstallmentNumber = startingInstallmentNumber.coerceIn(1, tenorMonths.coerceAtLeast(1)),
        purchaseDateMillis = purchaseDateMillis,
        note = note,
        fixedMonthlyAmount = fixedMonthlyAmount
    )
}

@Entity(tableName = "credit_payments")
data class CreditPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val facilityId: String,
    val cycleYearMonth: String,
    val amount: Long,
    val fromAccountId: String,
    val transactionId: Long?,
    val paidAtMillis: Long
) {
    fun toDomain() = CreditPaymentRecord(
        id = id,
        facilityId = facilityId,
        cycleYearMonth = cycleYearMonth,
        amount = amount,
        fromAccountId = fromAccountId,
        transactionId = transactionId,
        paidAtMillis = paidAtMillis
    )
}

@Entity(tableName = "billing_contacts")
data class BillingContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String = "",
    val email: String = "",
    val note: String = ""
) {
    fun toDomain() = BillingContact(
        id = id,
        name = name,
        phone = phone,
        email = email,
        note = note
    )
}
