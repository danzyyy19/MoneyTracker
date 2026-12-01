package com.servvo.moneytracker

import com.servvo.moneytracker.domain.Account
import com.servvo.moneytracker.domain.AccountKind
import com.servvo.moneytracker.domain.AdminFeeMode
import com.servvo.moneytracker.domain.BackupPayload
import com.servvo.moneytracker.domain.BackupSerializer
import com.servvo.moneytracker.domain.CategoryIconKey
import com.servvo.moneytracker.domain.CategoryItem
import com.servvo.moneytracker.domain.CreditCalculator
import com.servvo.moneytracker.domain.CreditFacility
import com.servvo.moneytracker.domain.CreditFacilityKind
import com.servvo.moneytracker.domain.CreditPaymentRecord
import com.servvo.moneytracker.domain.CreditPlan
import com.servvo.moneytracker.domain.CreditPlanKind
import com.servvo.moneytracker.domain.DebtRecord
import com.servvo.moneytracker.domain.MoneyCalculator
import com.servvo.moneytracker.domain.RecurringBill
import com.servvo.moneytracker.domain.SavingsGoal
import com.servvo.moneytracker.domain.TransactionRecord
import com.servvo.moneytracker.domain.TxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class MoneyCalculatorTest {

    private val zone = ZoneId.of("Asia/Jakarta")

    @Test
    fun formatMoney_formatsDotsSignsAndCustomCurrency() {
        assertEquals("Rp 4.385.000", MoneyCalculator.formatMoney(4_385_000L))
        assertEquals("-Rp 28.000", MoneyCalculator.formatMoney(-28_000L, signed = true))
        assertEquals("+Rp 6.500.000", MoneyCalculator.formatMoney(6_500_000L, signed = true))
        assertEquals("Rp ••••••", MoneyCalculator.formatMoney(4_385_000L, masked = true))
        assertEquals("-Rp ••••••", MoneyCalculator.formatMoney(-28_000L, signed = true, masked = true))
        assertEquals("S$ 1.250", MoneyCalculator.formatMoney(1_250L, currencySymbol = "S$"))
        assertEquals("+$ 500", MoneyCalculator.formatMoney(500L, currencySymbol = "$", signed = true))
    }

    @Test
    fun formatCompact_formatsMillionsAndThousands() {
        assertEquals("4,5jt", MoneyCalculator.formatCompact(4_500_000L))
        assertEquals("6jt", MoneyCalculator.formatCompact(6_000_000L))
        assertEquals("28rb", MoneyCalculator.formatCompact(28_000L))
        assertEquals("0", MoneyCalculator.formatCompact(0L))
    }

    @Test
    fun computeCyclePeriod_calendarMonthAndCustomPayday() {
        val nov30 = LocalDate.of(2026, 11, 30)
        val calendarCycle = MoneyCalculator.computeCyclePeriod(nov30, cycleStartDay = 1, monthOffset = 0)
        assertEquals(LocalDate.of(2026, 11, 1), calendarCycle.startDate)
        assertEquals(LocalDate.of(2026, 11, 30), calendarCycle.endDate)

        val current = MoneyCalculator.computeCyclePeriod(nov30, cycleStartDay = 25, monthOffset = 0)
        assertEquals(LocalDate.of(2026, 11, 25), current.startDate)
        assertEquals(LocalDate.of(2026, 12, 24), current.endDate)
        assertEquals("25 Nov–24 Des", current.rangeLabel)
    }

    @Test
    fun computeCycleStats_tracksInstallmentExpenseAndExcludesTransfers() {
        val today = LocalDate.of(2026, 11, 30)
        val cycle = MoneyCalculator.computeCyclePeriod(today, cycleStartDay = 25, monthOffset = 0)
        val makanCat = CategoryItem("cat_makan", "Makan & Minum", false, CategoryIconKey.MAKAN, 1_500_000L, 0)
        val cicilanCat = CategoryItem("cat_cicilan", "Cicilan", false, CategoryIconKey.CICILAN, 2_000_000L, 1)
        val gajiCat = CategoryItem("cat_gaji", "Gaji", true, CategoryIconKey.GAJI, 0L, 2)

        val txs = listOf(
            TransactionRecord(1L, TxType.INCOME, 8_000_000L, gajiCat.id, gajiCat.name, gajiCat.iconKey, "acc_1", null, "Gaji", MoneyCalculator.epochMillisFor(today, 9, 0, zone)),
            TransactionRecord(2L, TxType.EXPENSE, 500_000L, makanCat.id, makanCat.name, makanCat.iconKey, "acc_2", null, "Makan", MoneyCalculator.epochMillisFor(today, 12, 0, zone)),
            TransactionRecord(3L, TxType.EXPENSE, 1_205_000L, cicilanCat.id, cicilanCat.name, cicilanCat.iconKey, "acc_1", null, "Bayar Tokopedia Card", MoneyCalculator.epochMillisFor(today, 15, 0, zone), isCreditPayment = true),
            TransactionRecord(4L, TxType.TRANSFER, 1_000_000L, "transfer", "Transfer", CategoryIconKey.TRANSFER, "acc_1", "acc_2", "Isi dompet", MoneyCalculator.epochMillisFor(today, 16, 0, zone))
        )

        val stats = MoneyCalculator.computeCycleStats(txs, listOf(makanCat, cicilanCat, gajiCat), cycle, today, zone)
        assertEquals(8_000_000L, stats.totalIncome)
        assertEquals(1_705_000L, stats.totalExpense)
        assertEquals(1_205_000L, stats.installmentExpense)
    }

    @Test
    fun creditCalculator_consolidatesMultipleItemsWithMonthlyFeeAndCustomDueDays() {
        val tokpedCard = CreditFacility(
            id = "cc_tokped",
            name = "Tokopedia Card",
            kind = CreditFacilityKind.CREDIT_CARD,
            creditLimit = 20_000_000L,
            statementDay = 18,
            dueDaysAfterStatement = 17,
            monthlyFee = 5_000L,
            feeLabel = "Biaya Materai",
            initialCarryBalance = 0L,
            sortOrder = 0
        )

        val plans = listOf(
            // Item 1: 3.000.000 / 3 bln = 1.000.000/bln, 0% bunga, admin 15.000 tagihan ke-1
            CreditPlan(
                id = "p1",
                facilityId = "cc_tokped",
                kind = CreditPlanKind.CICILAN_BARANG,
                title = "Laptop",
                principalAmount = 3_000_000L,
                tenorMonths = 3,
                interestRateMonthlyPct = 0.0,
                adminFee = 15_000L,
                adminFeeMode = AdminFeeMode.FIRST_BILL,
                startYearMonth = "2026-11",
                createdAtMillis = 1L
            ),
            // Item 2: Loan on App 2.400.000 / 6 bln = 400.000 pokok + 1% bunga (24.000) + admin 60.000/6 (10.000) = 434.000/bln
            CreditPlan(
                id = "p2",
                facilityId = "cc_tokped",
                kind = CreditPlanKind.LOAN_ON_APP,
                title = "Loan Tunai",
                principalAmount = 2_400_000L,
                tenorMonths = 6,
                interestRateMonthlyPct = 1.0,
                adminFee = 60_000L,
                adminFeeMode = AdminFeeMode.SPLIT_MONTHLY,
                startYearMonth = "2026-11",
                createdAtMillis = 2L
            )
        )

        val novStmt = CreditCalculator.buildStatementForFacility(tokpedCard, plans, emptyList(), "2026-11")
        assertEquals(2, novStmt.activeDues.size)
        // 1.015.000 + 434.000 = 1.449.000 + 5.000 biaya materai = 1.454.000
        assertEquals(1_449_000L, novStmt.installmentsSubtotal)
        assertEquals(5_000L, novStmt.statementFee)
        assertEquals(1_454_000L, novStmt.grossBill)
        assertEquals(LocalDate.of(2026, 11, 18), novStmt.statementDate)
        assertEquals(LocalDate.of(2026, 12, 5), novStmt.dueDate)
    }

    @Test
    fun creditCalculator_rollsOverpaymentAndUnderpaymentToNextMonths() {
        val card = CreditFacility(
            id = "cc_bca",
            name = "BCA Card",
            kind = CreditFacilityKind.CREDIT_CARD,
            creditLimit = 10_000_000L,
            statementDay = 20,
            dueDaysAfterStatement = 15,
            monthlyFee = 5_000L,
            feeLabel = "Biaya Tagihan",
            initialCarryBalance = 0L,
            sortOrder = 0
        )
        val plan = CreditPlan(
            id = "p1",
            facilityId = "cc_bca",
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "Kamera",
            principalAmount = 3_000_000L,
            tenorMonths = 3,
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-10",
            createdAtMillis = 1L
        )

        // Month 1 (2026-10): Gross = 1.000.000 + 5.000 = 1.005.000
        // User OVERPAYS 1.205.000 -> Overpayment credit = 200.000!
        // Month 2 (2026-11): Previous carry = -200.000, Installment = 1.000.000, Fee = 5.000 -> Gross = 805.000
        // User UNDERPAYS 500.000 -> Underpayment remaining = 305.000!
        // Month 3 (2026-12): Previous carry = +305.000, Installment = 1.000.000, Fee = 5.000 -> Gross = 1.310.000
        val payments = listOf(
            CreditPaymentRecord(1L, "cc_bca", "2026-10", 1_205_000L, "acc_1", null, 1L),
            CreditPaymentRecord(2L, "cc_bca", "2026-11", 500_000L, "acc_1", null, 2L)
        )

        val octStmt = CreditCalculator.buildStatementForFacility(card, listOf(plan), payments, "2026-10")
        assertEquals(200_000L, octStmt.overpaymentCredit)
        assertEquals(0L, octStmt.remainingToPay)

        val novStmt = CreditCalculator.buildStatementForFacility(card, listOf(plan), payments, "2026-11")
        assertEquals(-200_000L, novStmt.previousCarry)
        assertEquals(805_000L, novStmt.grossBill)
        assertEquals(305_000L, novStmt.remainingToPay)

        val decStmt = CreditCalculator.buildStatementForFacility(card, listOf(plan), payments, "2026-12")
        assertEquals(305_000L, decStmt.previousCarry)
        assertEquals(1_310_000L, decStmt.grossBill)
        assertEquals(1_310_000L, decStmt.remainingToPay)
    }

    @Test
    fun backupSerializer_roundTripsAllEntitiesCleanly() {
        val original = BackupPayload(
            formatVersion = 3,
            exportedAtMillis = 1764500000000L,
            displayName = "Andi \"Pratama\"",
            ledgerSubtitle = "Kas & Kartu",
            currencySymbol = "Rp",
            cycleStartDay = 25,
            accounts = listOf(Account("acc_1", "BCA", "BCA", "8899", AccountKind.BANK, 4_500_000L, 0)),
            categories = listOf(CategoryItem("cat_1", "Makan", false, CategoryIconKey.MAKAN, 1_200_000L, 0)),
            transactions = listOf(
                TransactionRecord(7L, TxType.EXPENSE, 505_000L, "cat_1", "Cicilan", CategoryIconKey.CICILAN, "acc_1", null, "Bayar Kartu", 1764500000000L, isCreditPayment = true)
            ),
            goals = listOf(SavingsGoal("g_1", "Dana Darurat", 2_000_000L, 10_000_000L, "2027")),
            bills = listOf(RecurringBill("b_1", "Listrik", "Tgl 20", 350_000L, "acc_1", false)),
            debts = listOf(DebtRecord("d_1", "Rudi", "Pinjam", true, 500_000L, paidAmount = 200_000L, dueDateLabel = "10 Jan", settled = false)),
            facilities = listOf(
                CreditFacility("f_1", "Tokopedia Card", CreditFacilityKind.CREDIT_CARD, 15_000_000L, 18, 15, 5_000L, "Biaya Materai", 0L, 0)
            ),
            creditPlans = listOf(
                CreditPlan("cp_1", "f_1", CreditPlanKind.LOAN_ON_APP, "Loan Tunai", 3_000_000L, 6, 0.99, 25_000L, AdminFeeMode.FIRST_BILL, "2026-11", 1764500000000L)
            ),
            creditPayments = listOf(
                CreditPaymentRecord(3L, "f_1", "2026-11", 505_000L, "acc_1", 7L, 1764500000000L)
            )
        )

        val json = BackupSerializer.encode(original)
        val restored = BackupSerializer.decode(json)
        assertNotNull(restored)
        assertEquals(original, restored)
    }

    @Test
    fun buildCsvReport_escapesNotesAndFormatsTransfers() {
        val today = LocalDate.of(2026, 11, 30)
        val accounts = mapOf(
            "acc_1" to Account("acc_1", "Bank Utama", "Bank1", "001", AccountKind.BANK, 1_000_000L, 0),
            "acc_2" to Account("acc_2", "Dompet", "Dompet", "", AccountKind.EWALLET, 200_000L, 1)
        )
        val txs = listOf(
            TransactionRecord(1L, TxType.EXPENSE, 25_000L, "cat_makan", "Konsumsi", CategoryIconKey.MAKAN, "acc_2", null, "Bakso \"Spesial\"", MoneyCalculator.epochMillisFor(today, 12, 0, zone)),
            TransactionRecord(2L, TxType.TRANSFER, 100_000L, "transfer", "Transfer", CategoryIconKey.TRANSFER, "acc_1", "acc_2", "Isi saldo", MoneyCalculator.epochMillisFor(today, 10, 0, zone))
        )

        val csv = MoneyCalculator.buildCsvReport(txs, accounts, zone)
        assertTrue(csv.contains("\"Konsumsi\",\"Dompet\",\"Bakso \"\"Spesial\"\"\",-25000"))
        assertTrue(csv.contains("\"Bank Utama -> Dompet\""))
    }
}
