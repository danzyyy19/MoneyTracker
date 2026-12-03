package com.danzyyy.moneytracker.domain

import java.time.LocalDate
import java.time.YearMonth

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
    CICILAN("Cicilan"),
    ANALISIS("Analisis"),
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

enum class CreditFacilityKind(val label: String) {
    CREDIT_CARD("Kartu Kredit"),
    PAYLATER("PayLater")
}

enum class CreditPlanKind(val label: String) {
    CICILAN_BARANG("Cicilan Barang"),
    LOAN_ON_APP("Pinjaman Tunai"),
    BELANJA_RETAIL("Belanja / Tagihan 1x")
}

enum class AdminFeeMode(val label: String) {
    FIRST_BILL("Tagihan Ke-1"),
    SPLIT_MONTHLY("Bagi per Bulan"),
    DEDUCT_DISBURSEMENT("Potong di Awal")
}

enum class CategoryIconKey(val label: String) {
    MAKAN("Makan"),
    TAGIHAN("Tagihan"),
    CICILAN("Cicilan"),
    PINJAMAN("Pinjaman"),
    TRANSPORT("Transport"),
    BELANJA("Belanja"),
    HIBURAN("Santai"),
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
            MAKAN, TAGIHAN, CICILAN, PINJAMAN, TRANSPORT, BELANJA, HIBURAN,
            KESEHATAN, PENDIDIKAN, INVESTASI, HADIAH, GAJI, PROYEK, LAINNYA
        )
    }
}

enum class QuickActionId(val label: String) {
    KELUAR("Catat"),
    MASUK("Masuk"),
    TRANSFER("Transfer"),
    CICILAN("Cicilan"),
    TAGIHAN("Bayar Tagihan"),
    ANGGARAN("Anggaran"),
    TARGET("Target"),
    HUTANG("Hutang"),
    BACKUP("Backup");

    companion object {
        /** Default 4 menu cepat di Beranda (Fase 3.1): Backup dipindah ke Akun. */
        val DEFAULT_HOME: List<QuickActionId> = listOf(KELUAR, TRANSFER, TAGIHAN, ANGGARAN)

        /** Pilihan aksi yang dapat dikustomisasi pengguna di Beranda. */
        val CUSTOMIZABLE_HOME: List<QuickActionId> = listOf(
            KELUAR, TRANSFER, TAGIHAN, ANGGARAN, MASUK, CICILAN, TARGET, HUTANG
        )
    }
}

enum class DueUrgency {
    NORMAL,
    WARNING,
    CRITICAL
}

data class UpcomingBillSummary(
    val facilityId: String,
    val facilityName: String,
    val kind: CreditFacilityKind,
    val dueDate: LocalDate,
    val amountDue: Long,
    val daysRemaining: Long,
    val countdownLabel: String,
    val urgency: DueUrgency
)

data class Account(
    val id: String,
    val name: String,
    val shortName: String,
    val hint: String,
    val kind: AccountKind,
    val balance: Long,
    val sortOrder: Int
) {
    /**
     * Keterangan rekening yang hanya ditampilkan jika berbeda dari label jenis rekening
     * (mencegah label ganda seperti "Bank Bank", "Tunai Tunai", "E-Wallet E-Wallet").
     */
    val distinctHint: String?
        get() = hint.trim().takeIf {
            it.isNotEmpty() && !it.equals(kind.label, ignoreCase = true)
        }
}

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
    val occurredAtMillis: Long,
    val isCreditPayment: Boolean = false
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
    val paid: Boolean,
    val paymentFacilityId: String = ""
) {
    val isPaidByCard: Boolean get() = paymentFacilityId.isNotBlank()
}

data class DebtRecord(
    val id: String,
    val personName: String,
    val note: String,
    val isReceivable: Boolean,
    val amount: Long,
    val paidAmount: Long = 0L,
    val dueDateLabel: String = "",
    val settled: Boolean
) {
    val remainingAmount: Long get() = (amount - paidAmount).coerceAtLeast(0L)
    val progressRatio: Float
        get() = if (amount <= 0L) 0f else (paidAmount.toFloat() / amount.toFloat()).coerceIn(0f, 1f)
}

data class CreditFacility(
    val id: String,
    val name: String,
    val kind: CreditFacilityKind,
    val creditLimit: Long,
    val statementDay: Int,
    val dueDaysAfterStatement: Int,
    val monthlyFee: Long,
    val feeLabel: String,
    val initialCarryBalance: Long,
    val sortOrder: Int
)

data class CreditPlan(
    val id: String,
    val facilityId: String,
    val kind: CreditPlanKind,
    val title: String,
    val principalAmount: Long,
    val tenorMonths: Int,
    val interestRateMonthlyPct: Double,
    val adminFee: Long,
    val adminFeeMode: AdminFeeMode,
    val startYearMonth: String,
    val createdAtMillis: Long,
    val responsiblePerson: String = "",
    /** True jika cicilan sudah berjalan sebelum pakai aplikasi (Fase 4). */
    val isPreExisting: Boolean = false,
    /** Nomor cicilan pertama yang mulai ditagihkan di aplikasi (1..tenorMonths). */
    val startingInstallmentNumber: Int = 1,
    /** Tanggal beli / transaksi / pencairan pinjaman (0 = belum diisi pada data lama). */
    val purchaseDateMillis: Long = 0L,
    /** Catatan tambahan / nama toko / referensi bank. */
    val note: String = "",
    /** Nominal angsuran tetap per bulan (jika > 0 digunakan presisi mengikuti angka bank). */
    val fixedMonthlyAmount: Long = 0L
) {
    val safeStartInstallment: Int
        get() = startingInstallmentNumber.coerceIn(1, tenorMonths.coerceAtLeast(1))

    /** Jumlah cicilan yang masuk jadwal tagihan di aplikasi (dari ke-N sampai tenor). */
    val scheduledInstallmentCount: Int
        get() = (tenorMonths.coerceAtLeast(1) - safeStartInstallment + 1).coerceAtLeast(1)

    val effectiveTenorMonths: Int
        get() = if (kind == CreditPlanKind.BELANJA_RETAIL) 1 else tenorMonths.coerceIn(1, 120)

    val effectiveDisplayDateMillis: Long
        get() = if (purchaseDateMillis > 0L) purchaseDateMillis else createdAtMillis

    val ownerDisplayLabel: String
        get() = responsiblePerson.trim().let { raw ->
            if (raw.isEmpty() || raw.equals("Saya", ignoreCase = true) || raw.equals("Pribadi", ignoreCase = true)) {
                "Saya"
            } else {
                raw
            }
        }
}

data class PersonCreditSummary(
    val personName: String,
    val isPersonal: Boolean,
    val activePlanCount: Int,
    val currentMonthDue: Long,
    val totalRemainingObligation: Long
)

data class BillingContact(
    val id: String,
    val name: String,
    val phone: String = "",
    val email: String = "",
    val note: String = ""
)

data class PersonStatementLineItem(
    val planId: String,
    val title: String,
    val kind: CreditPlanKind,
    val ownerName: String,
    val facilityName: String,
    val dueDateLabel: String,
    val installmentNumber: Int,
    val tenorMonths: Int,
    val currentMonthAmount: Long,
    val remainingInstallmentsCount: Int,
    val remainingTotalAmount: Long,
    val isSettledThisMonth: Boolean,
    val isUpcoming: Boolean
)

data class PersonBillingStatement(
    val filterKey: String,
    val personName: String,
    val isAllPeople: Boolean,
    val contact: BillingContact?,
    val issuerName: String,
    val periodYearMonth: String,
    val periodLabel: String,
    val generatedDateLabel: String,
    val statementRefNo: String,
    val items: List<PersonStatementLineItem>,
    val totalDueThisMonth: Long,
    val totalPaidThisMonth: Long,
    val totalUnpaidThisMonth: Long,
    val totalRemainingObligation: Long,
    val dueDateSummaryLine: String? = null,
    val paymentInstructions: List<String> = emptyList()
) {
    val activeCount: Int get() = items.size
    val isFullySettledThisMonth: Boolean get() = totalDueThisMonth > 0L && totalUnpaidThisMonth <= 0L
}

enum class CreditPlanScheduleStatus {
    PAID_PRE_APP,
    PAID_THIS_CYCLE,
    DUE_CURRENT,
    UPCOMING
}

data class CreditPlanScheduleRow(
    val installmentNumber: Int,
    val tenorMonths: Int,
    val yearMonth: YearMonth,
    val dueDate: LocalDate?,
    val principalPart: Long,
    val interestPart: Long,
    val adminPart: Long,
    val totalDue: Long,
    val status: CreditPlanScheduleStatus
)

data class PlanProgressInfo(
    val plan: CreditPlan,
    val startYearMonth: YearMonth,
    val endYearMonth: YearMonth,
    val currentInstallmentIndex: Int,
    val totalTenorMonths: Int,
    val isCompleted: Boolean,
    val isUpcoming: Boolean,
    val remainingInstallmentsCount: Int,
    val remainingTotalAmount: Long,
    val nextInstallmentAmount: Long
) {
    val completedInstallmentsCount: Int
        get() = (totalTenorMonths - remainingInstallmentsCount).coerceIn(0, totalTenorMonths)

    val progressRatio: Float
        get() = if (totalTenorMonths <= 0) 1f else {
            (completedInstallmentsCount.toFloat() / totalTenorMonths.toFloat()).coerceIn(0f, 1f)
        }
}

data class CreditPaymentRecord(
    val id: Long = 0L,
    val facilityId: String,
    val cycleYearMonth: String,
    val amount: Long,
    val fromAccountId: String,
    val transactionId: Long?,
    val paidAtMillis: Long
)

data class PlanInstallmentDue(
    val plan: CreditPlan,
    val installmentNumber: Int,
    val tenorMonths: Int,
    val principalPart: Long,
    val interestPart: Long,
    val adminPart: Long
) {
    val totalDue: Long get() = principalPart + interestPart + adminPart
}

data class FacilityStatement(
    val facility: CreditFacility,
    val cycleYearMonth: String,
    val statementDate: LocalDate,
    val dueDate: LocalDate,
    val activeDues: List<PlanInstallmentDue>,
    val allFacilityPlans: List<CreditPlan>,
    val previousCarry: Long,
    val installmentsSubtotal: Long,
    val statementFee: Long,
    val grossBill: Long,
    val paidThisCycle: Long,
    val closingBalance: Long,
    val usedPrincipalLimit: Long
) {
    val remainingToPay: Long get() = closingBalance.coerceAtLeast(0L)
    val overpaymentCredit: Long get() = if (closingBalance < 0L) -closingBalance else 0L
    val isSettledThisCycle: Boolean get() = grossBill <= 0L || closingBalance <= 0L
    val availableLimit: Long get() = (facility.creditLimit - usedPrincipalLimit).coerceAtLeast(0L)
    val limitUsageRatio: Float
        get() = if (facility.creditLimit <= 0L) 0f else (usedPrincipalLimit.toFloat() / facility.creditLimit.toFloat()).coerceIn(0f, 1f)
}

data class ChartPoint(
    val shortLabel: String,
    val fullLabel: String,
    val income: Long,
    val expense: Long,
    val dailyExpense: Long = expense,
    val creditExpense: Long = 0L
)

data class CyclePeriod(
    val monthOffset: Int,
    val titleLabel: String,
    val rangeLabel: String,
    val startDate: LocalDate,
    val endDate: LocalDate
) {
    val yearMonthKey: String
        get() = "%04d-%02d".format(endDate.year, endDate.monthValue)
}

data class CycleStats(
    val cycleTransactions: List<TransactionRecord>,
    val totalIncome: Long,
    val totalExpense: Long,
    val installmentExpense: Long,
    val totalBudgetCap: Long,
    val remainingBudget: Long,
    val daysRemaining: Int,
    val dailySafeAllowance: Long,
    val envelopes: List<BudgetEnvelope>
) {
    val dailyExpense: Long get() = (totalExpense - installmentExpense).coerceAtLeast(0L)
    val netCashflow: Long get() = totalIncome - totalExpense
}
