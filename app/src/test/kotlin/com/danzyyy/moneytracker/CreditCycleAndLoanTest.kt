package com.danzyyy.moneytracker

import android.database.Cursor
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteQuery
import com.danzyyy.moneytracker.data.local.MoneyTrackerDatabase
import com.danzyyy.moneytracker.domain.Account
import com.danzyyy.moneytracker.domain.AccountKind
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.BackupPayload
import com.danzyyy.moneytracker.domain.BackupSerializer
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.CreditPlanScheduleStatus
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PeriodResolver
import com.danzyyy.moneytracker.domain.RecurringBill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy
import java.time.LocalDate
import java.time.YearMonth

class CreditCycleAndLoanTest {

    private fun tokopediaSampleCard(): CreditFacility = CreditFacility(
        id = "fac_tkp",
        name = "Tokopedia Card",
        kind = CreditFacilityKind.CREDIT_CARD,
        creditLimit = 17_010_000L,
        statementDay = 15,
        dueDaysAfterStatement = 17,
        monthlyFee = 5_000L,
        feeLabel = "E-Statement Fee",
        initialCarryBalance = 0L,
        sortOrder = 0
    )

    @Test
    fun loanCalculator_reverseComputesInterestPctAndPreservesExactFixedMonthlyInstallment() {
        val principal = 2_000_000L
        val tenor = 6
        val exactMonthly = 412_365L

        val pct = CreditCalculator.calculateMonthlyInterestPctFromInstallment(
            principalAmount = principal,
            tenorMonths = tenor,
            monthlyInstallment = exactMonthly
        )
        assertEquals(3.95, pct, 0.01)

        // Reverse check with invalid / zero inputs safely returns 0.0
        assertEquals(0.0, CreditCalculator.calculateMonthlyInterestPctFromInstallment(0L, 6, 412_365L), 0.0)
        assertEquals(0.0, CreditCalculator.calculateMonthlyInterestPctFromInstallment(2_000_000L, 0, 412_365L), 0.0)

        // Fixed monthly amount guarantees zero rounding drift across all 6 billing months
        val loanPlan = CreditPlan(
            id = "loan_1",
            facilityId = "fac_tkp",
            kind = CreditPlanKind.LOAN_ON_APP,
            title = "Pinjaman Dana Tunai",
            principalAmount = principal,
            tenorMonths = tenor,
            interestRateMonthlyPct = pct,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-11",
            createdAtMillis = MoneyCalculator.epochMillisFor(LocalDate.of(2026, 11, 1), 12, 0),
            responsiblePerson = "",
            isPreExisting = false,
            startingInstallmentNumber = 1,
            purchaseDateMillis = MoneyCalculator.epochMillisFor(LocalDate.of(2026, 11, 1), 12, 0),
            note = "Pencairan ke rekening utama",
            fixedMonthlyAmount = exactMonthly
        )

        var sumSixMonths = 0L
        for (offset in 0 until tenor) {
            val ym = YearMonth.of(2026, 11).plusMonths(offset.toLong())
            val due = CreditCalculator.computeInstallmentForMonth(loanPlan, ym)
            assertNotNull("Month $ym must be billed", due)
            assertEquals(exactMonthly, due!!.totalDue)
            sumSixMonths += due.totalDue
        }
        assertEquals(2_474_190L, sumSixMonths)
        assertNull(CreditCalculator.computeInstallmentForMonth(loanPlan, YearMonth.of(2027, 5)))
    }

    @Test
    fun periodResolver_mapsTransactionDatesUsingCardCutOffDay() {
        val card = tokopediaSampleCard()

        // 18 Okt 2026 (> tgl 15 Okt) -> masuk tagihan Nov 2026 (16 Okt–15 Nov)
        val oct18 = PeriodResolver.resolveBillingCycleForTransactionDate(card, LocalDate.of(2026, 10, 18))
        assertEquals(YearMonth.of(2026, 11), oct18.cycleYearMonth)
        assertEquals("16 Okt–15 Nov", oct18.rangeLabel)
        assertEquals(LocalDate.of(2026, 12, 2), oct18.dueDate)

        // 01 Nov 2026 (<= tgl 15 Nov) -> tetap masuk tagihan Nov 2026
        val nov01 = PeriodResolver.resolveBillingCycleForTransactionDate(card, LocalDate.of(2026, 11, 1))
        assertEquals(YearMonth.of(2026, 11), nov01.cycleYearMonth)

        // 15 Nov 2026 (tepat tgl cetak) -> masuk tagihan Nov 2026
        val nov15 = PeriodResolver.resolveBillingCycleForTransactionDate(card, LocalDate.of(2026, 11, 15))
        assertEquals(YearMonth.of(2026, 11), nov15.cycleYearMonth)

        // 16 Nov 2026 (> tgl 15 Nov) -> masuk tagihan Des 2026 (16 Nov–15 Des)
        val nov16 = PeriodResolver.resolveBillingCycleForTransactionDate(card, LocalDate.of(2026, 11, 16))
        assertEquals(YearMonth.of(2026, 12), nov16.cycleYearMonth)
        assertEquals("16 Nov–15 Des", nov16.rangeLabel)
    }

    @Test
    fun preExistingInstallment_keeps5Of6ProgressWhenScheduledForNextMonthAndBuildsFullSchedule() {
        val card = tokopediaSampleCard()
        // Kasus cicilan ke-5/6 pada tagihan Nov 2026 sudah lunas -> di app masuk ke-6/6 Des 2026
        val plan = CreditPlan(
            id = "asbes_1",
            facilityId = card.id,
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "Asbes Gagal",
            principalAmount = 316_393L,
            tenorMonths = 6,
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-12",
            createdAtMillis = MoneyCalculator.epochMillisFor(LocalDate.of(2026, 11, 16), 12, 0),
            responsiblePerson = "",
            isPreExisting = true,
            startingInstallmentNumber = 6,
            purchaseDateMillis = MoneyCalculator.epochMillisFor(LocalDate.of(2026, 6, 23), 12, 0),
            note = "Pembelian material",
            fixedMonthlyAmount = 316_393L
        )

        val progressAtNov = CreditCalculator.computePlanProgress(
            plan = plan,
            viewedYm = YearMonth.of(2026, 11),
            facilitySettledForViewedMonth = true
        )
        assertTrue(progressAtNov.isUpcoming)
        assertFalse(progressAtNov.isCompleted)
        assertEquals(6, progressAtNov.totalTenorMonths)
        assertEquals(5, progressAtNov.completedInstallmentsCount)
        assertEquals(1, progressAtNov.remainingInstallmentsCount)
        assertEquals(5f / 6f, progressAtNov.progressRatio, 0.001f)
        assertEquals(316_393L, progressAtNov.remainingTotalAmount)

        // Jadwal lengkap 1..6
        val rowsAtNov = CreditCalculator.buildPlanScheduleRows(plan, card, YearMonth.of(2026, 11), facilitySettledForViewedMonth = true)
        assertEquals(6, rowsAtNov.size)
        for (i in 0 until 5) {
            assertEquals(i + 1, rowsAtNov[i].installmentNumber)
            assertEquals(CreditPlanScheduleStatus.PAID_PRE_APP, rowsAtNov[i].status)
        }
        assertEquals(6, rowsAtNov[5].installmentNumber)
        assertEquals(YearMonth.of(2026, 12), rowsAtNov[5].yearMonth)
        assertEquals(CreditPlanScheduleStatus.UPCOMING, rowsAtNov[5].status)
        assertEquals(316_393L, rowsAtNov[5].totalDue)

        // Saat melihat Desember 2026 belum bayar -> DUE_CURRENT; setelah dibayar -> PAID_THIS_CYCLE & Completed
        val rowsDecUnpaid = CreditCalculator.buildPlanScheduleRows(plan, card, YearMonth.of(2026, 12), facilitySettledForViewedMonth = false)
        assertEquals(CreditPlanScheduleStatus.DUE_CURRENT, rowsDecUnpaid[5].status)

        val rowsDecPaid = CreditCalculator.buildPlanScheduleRows(plan, card, YearMonth.of(2026, 12), facilitySettledForViewedMonth = true)
        assertEquals(CreditPlanScheduleStatus.PAID_THIS_CYCLE, rowsDecPaid[5].status)

        val progressDecPaid = CreditCalculator.computePlanProgress(plan, YearMonth.of(2026, 12), facilitySettledForViewedMonth = true)
        assertTrue(progressDecPaid.isCompleted)
        assertEquals(1f, progressDecPaid.progressRatio, 0.001f)
        assertEquals(0L, progressDecPaid.remainingTotalAmount)
    }

    @Test
    fun oneTimeRetailPlanAndCardPaidRecurringBill_behaveAsSingleCycleItems() {
        val tokenBill = RecurringBill(
            id = "bill_token",
            title = "Token Listrik",
            dueLabel = "Tgl 1",
            amount = 102_100L,
            accountId = "",
            paid = false,
            paymentFacilityId = "fac_tkp"
        )
        assertTrue(tokenBill.isPaidByCard)

        val retailPlan = CreditPlan(
            id = "retail_1",
            facilityId = "fac_tkp",
            kind = CreditPlanKind.BELANJA_RETAIL,
            title = "Token Listrik",
            principalAmount = 102_600L,
            tenorMonths = 12, // must clamp cleanly to 1 via effectiveTenorMonths
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-11",
            createdAtMillis = MoneyCalculator.epochMillisFor(LocalDate.of(2026, 11, 1), 12, 0),
            purchaseDateMillis = MoneyCalculator.epochMillisFor(LocalDate.of(2026, 11, 1), 12, 0),
            note = "Pembayaran tagihan listrik bulanan",
            fixedMonthlyAmount = 0L
        )
        assertEquals(1, retailPlan.effectiveTenorMonths)
        val novDue = CreditCalculator.computeInstallmentForMonth(retailPlan, YearMonth.of(2026, 11))
        assertNotNull(novDue)
        assertEquals(102_600L, novDue!!.totalDue)
        assertNull(CreditCalculator.computeInstallmentForMonth(retailPlan, YearMonth.of(2026, 12)))
    }

    @Test
    fun backupSerializer_preservesV8FieldsAndDecodesLegacyPayloadsSafely() {
        val original = BackupPayload(
            formatVersion = 4,
            exportedAtMillis = 1764640000000L,
            displayName = "Pengguna",
            ledgerSubtitle = "Kas Pribadi",
            currencySymbol = "Rp",
            cycleStartDay = 1,
            accounts = listOf(Account("a1", "Rekening Utama", "Utama", "1001", AccountKind.BANK, 5_000_000L, 0)),
            categories = emptyList(),
            transactions = emptyList(),
            goals = emptyList(),
            bills = listOf(
                RecurringBill("b_token", "Token Listrik", "Tgl 1", 102_600L, "", false, paymentFacilityId = "fac_tkp"),
                RecurringBill("b_net", "Internet Rumah", "Tgl 10", 350_000L, "a1", true, paymentFacilityId = "")
            ),
            debts = emptyList(),
            facilities = listOf(tokopediaSampleCard()),
            creditPlans = listOf(
                CreditPlan(
                    id = "loan_1",
                    facilityId = "fac_tkp",
                    kind = CreditPlanKind.LOAN_ON_APP,
                    title = "Dana Tunai",
                    principalAmount = 2_000_000L,
                    tenorMonths = 6,
                    interestRateMonthlyPct = 3.95,
                    adminFee = 0L,
                    adminFeeMode = AdminFeeMode.FIRST_BILL,
                    startYearMonth = "2026-11",
                    createdAtMillis = 1764000000000L,
                    responsiblePerson = "",
                    isPreExisting = false,
                    startingInstallmentNumber = 1,
                    purchaseDateMillis = 1763910000000L,
                    note = "Pencairan ke Rekening Utama",
                    fixedMonthlyAmount = 412_365L
                ),
                CreditPlan(
                    id = "retail_2",
                    facilityId = "fac_tkp",
                    kind = CreditPlanKind.BELANJA_RETAIL,
                    title = "Belanja Harian",
                    principalAmount = 269_108L,
                    tenorMonths = 1,
                    interestRateMonthlyPct = 0.0,
                    adminFee = 0L,
                    adminFeeMode = AdminFeeMode.FIRST_BILL,
                    startYearMonth = "2026-11",
                    createdAtMillis = 1764000000000L,
                    purchaseDateMillis = 1762560000000L,
                    note = "Marketplace",
                    fixedMonthlyAmount = 0L
                )
            ),
            creditPayments = emptyList(),
            billingContacts = emptyList()
        )

        val json = BackupSerializer.encode(original)
        val decoded = BackupSerializer.decode(json)
        assertEquals(original, decoded)

        // Ensure legacy JSON missing v8 properties still decodes cleanly with defaults
        val legacyJson = json
            .replace(Regex("""\s*"paymentFacilityId"\s*:\s*"[^"]*",?"""), "")
            .replace(Regex("""\s*"purchaseDateMillis"\s*:\s*\d+,?"""), "")
            .replace(Regex("""\s*"note"\s*:\s*"[^"]*",?"""), "")
            .replace(Regex("""\s*"fixedMonthlyAmount"\s*:\s*\d+,?"""), "")
            .replace(Regex(""",(\s*[}\]])"""), "$1")
        val decodedLegacy = BackupSerializer.decode(legacyJson)
        assertEquals("", decodedLegacy.bills[0].paymentFacilityId)
        assertEquals(0L, decodedLegacy.creditPlans[0].purchaseDateMillis)
        assertEquals("", decodedLegacy.creditPlans[0].note)
        assertEquals(0L, decodedLegacy.creditPlans[0].fixedMonthlyAmount)
    }

    @Test
    fun roomMigration7To8_addsColumnsNonDestructivelyAndIdempotently() {
        val columnsByTable = mutableMapOf(
            "transactions" to mutableSetOf(
                "id", "type", "amount", "categoryId", "categoryName", "iconKey",
                "accountId", "toAccountId", "note", "createdAtMillis", "isCreditPayment"
            ),
            "debt_records" to mutableSetOf(
                "id", "personName", "note", "isReceivable", "amount", "paidAmount", "dueDateLabel", "settled"
            ),
            "recurring_bills" to mutableSetOf("id", "title", "dueLabel", "amount", "accountId", "paid"),
            "credit_plans" to mutableSetOf(
                "id", "facilityId", "kind", "title", "principalAmount", "tenorMonths",
                "interestRateMonthlyPct", "adminFee", "adminFeeMode", "startYearMonth",
                "createdAtMillis", "responsiblePerson", "isPreExisting", "startingInstallmentNumber"
            )
        )
        val executedSqls = mutableListOf<String>()

        fun makeTableInfoCursor(tableName: String): Cursor {
            val cols = columnsByTable[tableName]?.toList().orEmpty()
            var index = -1
            return Proxy.newProxyInstance(
                Cursor::class.java.classLoader,
                arrayOf(Cursor::class.java)
            ) { _, method, args ->
                when (method.name) {
                    "moveToFirst" -> {
                        index = if (cols.isNotEmpty()) 0 else -1
                        cols.isNotEmpty()
                    }
                    "moveToNext" -> {
                        index += 1
                        index < cols.size
                    }
                    "getColumnIndex" -> if (args?.firstOrNull() == "name") 1 else -1
                    "getString" -> if (index in cols.indices) cols[index] else ""
                    "close" -> Unit
                    "isClosed" -> false
                    else -> null
                }
            } as Cursor
        }

        val fakeDb = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            when (method.name) {
                "execSQL" -> {
                    val sql = args?.firstOrNull() as? String ?: ""
                    executedSqls += sql
                    val alterRegex = Regex(
                        """ALTER\s+TABLE\s+(\w+)\s+ADD\s+COLUMN\s+(\w+)""",
                        RegexOption.IGNORE_CASE
                    )
                    alterRegex.find(sql)?.let { match ->
                        val table = match.groupValues[1]
                        val col = match.groupValues[2]
                        columnsByTable.getOrPut(table) { mutableSetOf() }.add(col)
                    }
                    Unit
                }
                "query" -> {
                    val firstArg = args?.firstOrNull()
                    val querySql = when (firstArg) {
                        is String -> firstArg
                        is SupportSQLiteQuery -> firstArg.sql
                        else -> ""
                    }
                    val pragmaMatch = Regex("""PRAGMA\s+table_info\(([^)]+)\)""", RegexOption.IGNORE_CASE).find(querySql)
                    val table = pragmaMatch?.groupValues?.get(1)?.trim()?.trim('"', '`').orEmpty()
                    makeTableInfoCursor(table)
                }
                else -> null
            }
        } as SupportSQLiteDatabase

        // Run v7 -> v8 once: must add all 4 new columns
        MoneyTrackerDatabase.MIGRATION_7_8.migrate(fakeDb)
        assertTrue(columnsByTable["recurring_bills"]!!.contains("paymentFacilityId"))
        assertTrue(
            columnsByTable["credit_plans"]!!.containsAll(
                listOf("purchaseDateMillis", "note", "fixedMonthlyAmount")
            )
        )
        assertTrue(executedSqls.none { it.contains("DROP TABLE", ignoreCase = true) })

        val alterCountAfterFirstPass = executedSqls.count { it.contains("ALTER TABLE", ignoreCase = true) }
        assertEquals(4, alterCountAfterFirstPass)

        // Run a second time: idempotent, zero duplicate ALTER TABLE statements
        executedSqls.clear()
        MoneyTrackerDatabase.MIGRATION_7_8.migrate(fakeDb)
        assertEquals(0, executedSqls.count { it.contains("ALTER TABLE", ignoreCase = true) })
    }
}
