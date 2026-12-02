package com.danzyyy.moneytracker

import com.danzyyy.moneytracker.data.ExportFileManager
import com.danzyyy.moneytracker.domain.Account
import com.danzyyy.moneytracker.domain.AccountKind
import com.danzyyy.moneytracker.domain.AdminFeeMode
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
import com.danzyyy.moneytracker.domain.RecurringBill
import com.danzyyy.moneytracker.domain.SavingsGoal
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId

class Phase1DataConsistencyTest {

    private val zone = ZoneId.of("Asia/Jakarta")

    // ---------- 1.1 PERIOD RESOLVER & SYNC ----------

    @Test
    fun periodResolver_defaultBudgetPeriodContainsTodayAndMonthPickerDoesNotJumpForward() {
        val today = LocalDate.of(2026, 12, 2)
        val payday = 28

        val defaultPeriod = PeriodResolver.resolveBudgetPeriod(today, payday, monthOffset = 0)
        assertEquals(LocalDate.of(2026, 11, 28), defaultPeriod.startDate)
        assertEquals(LocalDate.of(2026, 12, 27), defaultPeriod.endDate)
        assertEquals("28 Nov–27 Des", defaultPeriod.rangeLabel)
        assertEquals("28 Nov–27 Des", defaultPeriod.titleLabel)
        assertTrue(!today.isBefore(defaultPeriod.startDate) && !today.isAfter(defaultPeriod.endDate))

        // Representative month for 28 Nov - 27 Des is December 2026
        assertEquals(YearMonth.of(2026, 12), PeriodResolver.representativeMonth(defaultPeriod))

        // Picking December 2026 in Riwayat/Analisis must stay at offset 0 (28 Nov - 27 Des), NOT jump to 28 Des - 27 Jan
        val decOffset = PeriodResolver.budgetOffsetForMonthSelection(today, payday, YearMonth.of(2026, 12))
        assertEquals(0, decOffset)
        val decPeriod = PeriodResolver.resolveBudgetPeriod(today, payday, decOffset)
        assertEquals("28 Nov–27 Des", decPeriod.rangeLabel)

        // Picking November 2026 -> 28 Okt - 27 Nov (-1); January 2027 -> 28 Des - 27 Jan (+1)
        assertEquals(-1, PeriodResolver.budgetOffsetForMonthSelection(today, payday, YearMonth.of(2026, 11)))
        assertEquals(1, PeriodResolver.budgetOffsetForMonthSelection(today, payday, YearMonth.of(2027, 1)))
    }

    @Test
    fun periodResolver_cardBillingCycleIsIndependentFromBudgetPeriodAndTracksPaidAmount() {
        val card = CreditFacility(
            id = "cc_1",
            name = "Mandiri Card",
            kind = CreditFacilityKind.CREDIT_CARD,
            creditLimit = 30_000_000L,
            statementDay = 18,
            dueDaysAfterStatement = 14,
            monthlyFee = 0L,
            feeLabel = "Materai",
            initialCarryBalance = 0L,
            sortOrder = 0
        )
        val cycle = PeriodResolver.resolveCardBillingCycle(card, YearMonth.of(2026, 12))
        assertEquals(LocalDate.of(2026, 11, 19), cycle.cycleStartDate)
        assertEquals(LocalDate.of(2026, 12, 18), cycle.statementDate)
        assertEquals(LocalDate.of(2027, 1, 1), cycle.dueDate)
        assertEquals("19 Nov–18 Des", cycle.rangeLabel)

        val plan = CreditPlan(
            id = "p1",
            facilityId = "cc_1",
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "Laptop",
            principalAmount = 12_557_983L,
            tenorMonths = 1,
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-12",
            createdAtMillis = 1L
        )
        val payment = CreditPaymentRecord(
            id = 1L,
            facilityId = "cc_1",
            cycleYearMonth = "2026-12",
            amount = 12_557_983L,
            fromAccountId = "acc_1",
            transactionId = 10L,
            paidAtMillis = MoneyCalculator.epochMillisFor(LocalDate.of(2026, 12, 2), 10, 0, zone)
        )
        val stmt = CreditCalculator.buildStatementForFacility(card, listOf(plan), listOf(payment), "2026-12")
        assertTrue(stmt.isSettledThisCycle)
        assertEquals(0L, stmt.remainingToPay)
        assertEquals(12_557_983L, stmt.paidThisCycle)
    }

    // ---------- 1.2 PERSON BILLING STATEMENT & EXPORT CONSISTENCY ----------

    @Test
    fun personBillingStatement_matchesScreenSummaryForSevenInstallmentsAndHidesEmptyContactFields() {
        val cc = CreditFacility("cc1", "BCA Card", CreditFacilityKind.CREDIT_CARD, 20_000_000L, 18, 14, 0L, "Materai", 0L, 0)
        val pl = CreditFacility("pl1", "SPayLater", CreditFacilityKind.PAYLATER, 10_000_000L, 25, 10, 0L, "Layanan", 0L, 1)
        val facilitiesById = mapOf(cc.id to cc, pl.id to pl)

        // 7 active plans for "Saya" across two cards
        val plans = listOf(
            CreditPlan("p1", "cc1", CreditPlanKind.CICILAN_BARANG, "Item 1", 600_000L, 3, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-11", 1L, ""),
            CreditPlan("p2", "cc1", CreditPlanKind.CICILAN_BARANG, "Item 2", 900_000L, 3, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-11", 2L, "Saya"),
            CreditPlan("p3", "cc1", CreditPlanKind.CICILAN_BARANG, "Item 3", 1_200_000L, 6, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-10", 3L, "Pribadi"),
            CreditPlan("p4", "cc1", CreditPlanKind.CICILAN_BARANG, "Item 4", 450_000L, 3, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-12", 4L, ""),
            CreditPlan("p5", "pl1", CreditPlanKind.CICILAN_BARANG, "Item 5", 500_000L, 2, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-11", 5L, ""),
            CreditPlan("p6", "pl1", CreditPlanKind.LOAN_ON_APP, "Item 6", 600_000L, 4, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-10", 6L, "Saya"),
            CreditPlan("p7", "pl1", CreditPlanKind.CICILAN_BARANG, "Item 7", 400_000L, 4, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-12", 7L, "")
        )
        // Pay prior months (Oct & Nov) plus full Dec 2026 dues so both cards are Lunas in Dec:
        // cc1: Oct=200k (p3), Nov=700k (p1 200k + p2 300k + p3 200k), Dec=850k (p1+p2+p3+p4)
        // pl1: Oct=150k (p6), Nov=400k (p5 250k + p6 150k), Dec=500k (p5+p6+p7)
        val payments = listOf(
            CreditPaymentRecord(1L, "cc1", "2026-10", 200_000L, "acc1", 90L, 1L),
            CreditPaymentRecord(2L, "cc1", "2026-11", 700_000L, "acc1", 91L, 2L),
            CreditPaymentRecord(3L, "cc1", "2026-12", 850_000L, "acc1", 100L, 3L),
            CreditPaymentRecord(4L, "pl1", "2026-10", 150_000L, "acc1", 92L, 4L),
            CreditPaymentRecord(5L, "pl1", "2026-11", 400_000L, "acc1", 93L, 5L),
            CreditPaymentRecord(6L, "pl1", "2026-12", 500_000L, "acc1", 101L, 6L)
        )
        val stmts = listOf(
            CreditCalculator.buildStatementForFacility(cc, plans, payments, "2026-12"),
            CreditCalculator.buildStatementForFacility(pl, plans, payments, "2026-12")
        )
        assertTrue(stmts.all { it.isSettledThisCycle })
        val accounts = listOf(
            Account("acc1", "BCA Utama", "BCA", "8821", AccountKind.BANK, 5_000_000L, 0),
            Account("acc2", "Kas Tunai", "Tunai", "Tunai", AccountKind.CASH, 200_000L, 1),
            Account("acc3", "GoPay", "GoPay", "E-Wallet", AccountKind.EWALLET, 300_000L, 2)
        )

        val summaries = CreditCalculator.computePersonCreditSummaries(
            plans = plans,
            statements = stmts,
            targetYearMonth = "2026-12",
            facilitiesById = facilitiesById,
            paymentAccounts = accounts
        )
        val exported = CreditCalculator.buildPersonBillingStatement(
            personFilter = "Saya",
            plans = plans,
            facilitiesById = facilitiesById,
            statements = stmts,
            contacts = emptyList(),
            targetYearMonth = "2026-12",
            issuerName = "Dani",
            paymentAccounts = accounts,
            today = LocalDate.of(2026, 12, 2)
        )

        val screenSummary = summaries.first { it.personName == "Saya" }
        assertEquals(7, screenSummary.activePlanCount)
        assertEquals(screenSummary.activePlanCount, exported.activeCount)
        assertEquals(1_350_000L, exported.totalDueThisMonth)
        assertEquals(screenSummary.currentMonthDue, exported.totalDueThisMonth)
        assertEquals(screenSummary.totalRemainingObligation, exported.totalRemainingObligation)
        assertTrue("Expected fully settled status when both cards are Lunas", exported.isFullySettledThisMonth)
        assertEquals(0L, exported.totalUnpaidThisMonth)

        // Due date summary line & Cara bayar instructions
        assertNotNull(exported.dueDateSummaryLine)
        assertTrue(exported.dueDateSummaryLine!!.startsWith("Jatuh tempo "))
        assertEquals(listOf("BCA Utama · 8821", "GoPay"), exported.paymentInstructions)

        // Shareable text hides blank phone/email and includes Cara bayar
        val text = CreditCalculator.buildShareableStatementText(exported, "Rp")
        assertFalse(text.contains("Belum diisi"))
        assertTrue(text.contains("Cara bayar"))
        assertTrue(text.contains("BCA Utama · 8821"))
        assertTrue(text.contains("Jatuh tempo"))
    }

    // ---------- 1.3 NO DOUBLE COUNTING & STACKED CHART ----------

    @Test
    fun cycleStatsAndChartSeries_separateDailyExpenseFromCreditPaymentWithoutDoubleCounting() {
        val day1 = LocalDate.of(2026, 12, 1)
        val day2 = LocalDate.of(2026, 12, 2)
        val cycle = PeriodResolver.resolveBudgetPeriod(day2, cycleStartDay = 28, monthOffset = 0)
        val makan = CategoryItem("c_makan", "Makan", false, CategoryIconKey.MAKAN, 1_000_000L, 0)
        val cicilan = CategoryItem("c_cicil", "Cicilan & Kartu", false, CategoryIconKey.CICILAN, 0L, 1)

        val txs = listOf(
            TransactionRecord(1L, TxType.EXPENSE, 150_000L, makan.id, makan.name, makan.iconKey, "a1", null, "Makan siang", MoneyCalculator.epochMillisFor(day1, 12, 0, zone), isCreditPayment = false),
            TransactionRecord(2L, TxType.EXPENSE, 12_557_983L, cicilan.id, cicilan.name, cicilan.iconKey, "a1", null, "Bayar Kartu Kredit", MoneyCalculator.epochMillisFor(day2, 10, 0, zone), isCreditPayment = true)
        )

        val stats = MoneyCalculator.computeCycleStats(txs, listOf(makan, cicilan), cycle, day2, zone)
        assertEquals(150_000L, stats.dailyExpense)
        assertEquals(12_557_983L, stats.installmentExpense)
        assertEquals(stats.dailyExpense + stats.installmentExpense, stats.totalExpense)

        val series = MoneyCalculator.buildDailySeries(txs, anchorDate = day2, days = 2, zoneId = zone)
        assertEquals(2, series.size)
        // Day 1: daily only
        assertEquals(150_000L, series[0].dailyExpense)
        assertEquals(0L, series[0].creditExpense)
        assertEquals(150_000L, series[0].expense)
        // Day 2: credit payment only (zero daily)
        assertEquals(0L, series[1].dailyExpense)
        assertEquals(12_557_983L, series[1].creditExpense)
        assertEquals(12_557_983L, series[1].expense)
    }

    // ---------- 1.4 DUPLICATE ACCOUNT LABELS ----------

    @Test
    fun accountDistinctHint_hidesDuplicateKindLabel() {
        assertNull(Account("1", "BCA", "BCA", "Bank", AccountKind.BANK, 0L, 0).distinctHint)
        assertNull(Account("2", "Dompet", "Tunai", "tunai", AccountKind.CASH, 0L, 1).distinctHint)
        assertNull(Account("3", "GoPay", "GoPay", "E-Wallet", AccountKind.EWALLET, 0L, 2).distinctHint)
        assertNull(Account("4", "Mandiri", "Mandiri", "   ", AccountKind.BANK, 0L, 3).distinctHint)
        assertEquals("8821", Account("5", "BCA", "BCA", "8821", AccountKind.BANK, 0L, 4).distinctHint)
    }

    // ---------- 1.6 BACKUP & CSV FILE NAMING, LOCATION & ROUND-TRIP ----------

    @Test
    fun exportFileManager_formatsFileNamesAndHumanReadableLocations() {
        val dt = LocalDateTime.of(2026, 12, 2, 9, 5)
        assertEquals("backup-2026-12-02-0905.json", ExportFileManager.buildBackupFileName(dt))
        assertEquals("transaksi-2026-12-02-0905.csv", ExportFileManager.buildCsvFileName(dt))

        assertEquals(
            "Penyimpanan Internal / Download / MoneyTracker",
            ExportFileManager.formatDocumentIdLocation(
                "primary:Download/MoneyTracker/backup-2026-12-02-0905.json",
                "backup-2026-12-02-0905.json"
            )
        )
        assertEquals(
            "Penyimpanan Internal",
            ExportFileManager.formatDocumentIdLocation("primary:backup-2026-12-02-0905.json", "backup-2026-12-02-0905.json")
        )
        assertEquals(
            "Penyimpanan Internal / Download",
            ExportFileManager.formatDocumentIdLocation("raw:/storage/emulated/0/Download/backup.json", "backup.json")
        )
        assertEquals(
            "Folder pilihan perangkat",
            ExportFileManager.formatDocumentIdLocation(null, "backup.json")
        )
    }

    @Test
    fun backupRoundTrip_preservesAllEntitiesIdentically() {
        val original = BackupPayload(
            formatVersion = 4,
            exportedAtMillis = 1764640000000L,
            displayName = "Dani \"Servvo\"",
            ledgerSubtitle = "Kas Keluarga\nUtama",
            currencySymbol = "Rp",
            cycleStartDay = 28,
            accounts = listOf(
                Account("a1", "BCA Utama", "BCA", "8821", AccountKind.BANK, 10_250_000L, 0),
                Account("a2", "Dompet", "Tunai", "", AccountKind.CASH, 450_000L, 1)
            ),
            categories = listOf(
                CategoryItem("c1", "Makan & Minum", false, CategoryIconKey.MAKAN, 2_000_000L, 0),
                CategoryItem("c2", "Gaji", true, CategoryIconKey.GAJI, 0L, 1)
            ),
            transactions = listOf(
                TransactionRecord(1L, TxType.INCOME, 15_000_000L, "c2", "Gaji", CategoryIconKey.GAJI, "a1", null, "Gaji Nov", 1764290000000L, false),
                TransactionRecord(2L, TxType.EXPENSE, 12_557_983L, "c_cc", "Cicilan & Kartu", CategoryIconKey.CICILAN, "a1", null, "Bayar Kartu", 1764640000000L, true),
                TransactionRecord(3L, TxType.TRANSFER, 500_000L, "transfer", "Transfer", CategoryIconKey.TRANSFER, "a1", "a2", "Tarik tunai", 1764641000000L, false)
            ),
            goals = listOf(SavingsGoal("g1", "Dana Darurat", 5_000_000L, 20_000_000L, "Des 2027")),
            bills = listOf(RecurringBill("b1", "Internet", "Tgl 10", 385_000L, "a1", true)),
            debts = listOf(DebtRecord("d1", "Rudi", "Titip beli", true, 750_000L, 250_000L, "20 Des", false)),
            facilities = listOf(
                CreditFacility("f1", "Mandiri Card", CreditFacilityKind.CREDIT_CARD, 25_000_000L, 18, 14, 5_000L, "Materai", -50_000L, 0)
            ),
            creditPlans = listOf(
                CreditPlan("cp1", "f1", CreditPlanKind.CICILAN_BARANG, "Monitor 27\"", 4_800_000L, 6, 0.0, 25_000L, AdminFeeMode.FIRST_BILL, "2026-10", 1760000000000L, ""),
                CreditPlan("cp2", "f1", CreditPlanKind.LOAN_ON_APP, "Dana Usaha", 6_000_000L, 12, 0.88, 60_000L, AdminFeeMode.SPLIT_MONTHLY, "2026-11", 1762000000000L, "Suhendrik")
            ),
            creditPayments = listOf(
                CreditPaymentRecord(1L, "f1", "2026-12", 12_557_983L, "a1", 2L, 1764640000000L)
            ),
            billingContacts = listOf(
                BillingContact("bc1", "Suhendrik", "081234567890", "suhendrik@mail.com", "Rekan")
            )
        )

        val encoded = BackupSerializer.encode(original)
        val decoded = BackupSerializer.decode(encoded)
        assertEquals(original, decoded)
    }
}
