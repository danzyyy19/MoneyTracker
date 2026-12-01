package com.servvo.moneytracker.domain

import java.time.LocalDate

enum class AppPalette(val label: String) {
    ONYX("Onyx"),
    ZAMRUD("Zamrud"),
    MARUN("Marun"),
    ESPRESSO("Kopi")
}

enum class ThemePreference(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Terang"),
    DARK("Gelap")
}

enum class MainTab(val label: String) {
    BERANDA("Beranda"),
    RIWAYAT("Riwayat"),
    CATATAN("Catatan"),
    AKUN("Akun")
}

enum class TxType {
    EXPENSE,
    INCOME,
    TRANSFER
}

enum class AccountKind(val label: String) {
    BANK("Bank"),
    EWALLET("E-Wallet"),
    CASH("Tunai")
}

enum class CategoryIconKey(val label: String) {
    MAKAN("Makan"),
    TAGIHAN("Tagihan"),
    TRANSPORT("Transport"),
    BELANJA("Belanja"),
    HIBURAN("Kopi/Santai"),
    KESEHATAN("Kesehatan"),
    PENDIDIKAN("Edukasi"),
    INVESTASI("Investasi"),
    HADIAH("Hadiah"),
    GAJI("Gaji"),
    PROYEK("Proyek"),
    LAINNYA("Lainnya"),
    TRANSFER("Transfer");

    companion object {
        val selectable: List<CategoryIconKey> = listOf(
            MAKAN, TAGIHAN, TRANSPORT, BELANJA, HIBURAN,
            KESEHATAN, PENDIDIKAN, INVESTASI, HADIAH, GAJI, PROYEK, LAINNYA
        )
    }
}

enum class QuickActionId(val label: String) {
    KELUAR("Keluar"),
    MASUK("Masuk"),
    TRANSFER("Transfer"),
    ANGGARAN("Anggaran"),
    TAGIHAN("Tagihan"),
    TARGET("Target"),
    HUTANG("Hutang"),
    EKSPOR("Ekspor")
}

data class Account(
    val id: String,
    val name: String,
    val shortName: String,
    val hint: String,
    val kind: AccountKind,
    val balance: Long,
    val sortOrder: Int
)

data class CategoryItem(
    val id: String,
    val name: String,
    val isIncome: Boolean,
    val iconKey: CategoryIconKey,
    val budgetCap: Long,
    val sortOrder: Int
)

data class TransactionRecord(
    val id: Long = 0L,
    val type: TxType,
    val amount: Long,
    val categoryId: String,
    val categoryName: String,
    val iconKey: CategoryIconKey,
    val accountId: String,
    val toAccountId: String? = null,
    val title: String,
    val occurredAtMillis: Long
) {
    val signedAmount: Long
        get() = when (type) {
            TxType.EXPENSE -> -amount
            TxType.INCOME -> amount
            TxType.TRANSFER -> amount
        }
}

data class BudgetEnvelope(
    val category: CategoryItem,
    val spentAmount: Long
) {
    val capAmount: Long get() = category.budgetCap
    val remainingAmount: Long get() = capAmount - spentAmount
    val progressRatio: Float
        get() = if (capAmount <= 0L) 0f else (spentAmount.toFloat() / capAmount.toFloat()).coerceIn(0f, 1f)
    val percentInt: Int
        get() = if (capAmount <= 0L) 0 else ((spentAmount.toDouble() / capAmount.toDouble()) * 100.0).toInt()
    val isOver: Boolean get() = capAmount > 0L && remainingAmount < 0L
    val isWarning: Boolean get() = !isOver && capAmount > 0L && (spentAmount.toDouble() / capAmount.toDouble()) >= 0.8
}

data class SavingsGoal(
    val id: String,
    val name: String,
    val savedAmount: Long,
    val targetAmount: Long,
    val etaLabel: String
) {
    val progressRatio: Float
        get() = if (targetAmount <= 0L) 0f else (savedAmount.toFloat() / targetAmount.toFloat()).coerceIn(0f, 1f)
    val percentInt: Int
        get() = if (targetAmount <= 0L) 0 else ((savedAmount.toDouble() / targetAmount.toDouble()) * 100.0).toInt().coerceIn(0, 100)
}

data class RecurringBill(
    val id: String,
    val title: String,
    val dueLabel: String,
    val amount: Long,
    val accountId: String,
    val paid: Boolean
)

data class DebtRecord(
    val id: String,
    val personName: String,
    val note: String,
    val isReceivable: Boolean,
    val amount: Long,
    val settled: Boolean
)

data class ChartPoint(
    val shortLabel: String,
    val fullLabel: String,
    val income: Long,
    val expense: Long
)

data class CyclePeriod(
    val monthOffset: Int,
    val titleLabel: String,
    val rangeLabel: String,
    val startDate: LocalDate,
    val endDate: LocalDate
)

data class CycleStats(
    val cycleTransactions: List<TransactionRecord>,
    val totalIncome: Long,
    val totalExpense: Long,
    val totalBudgetCap: Long,
    val remainingBudget: Long,
    val daysRemaining: Int,
    val dailySafeAllowance: Long,
    val envelopes: List<BudgetEnvelope>
) {
    val netCashflow: Long get() = totalIncome - totalExpense
}
