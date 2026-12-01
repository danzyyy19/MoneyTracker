package com.danzyyy.moneytracker

import androidx.compose.ui.text.AnnotatedString
import com.danzyyy.moneytracker.domain.Account
import com.danzyyy.moneytracker.domain.AccountKind
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.AppUpdateParser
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
import com.danzyyy.moneytracker.domain.RecurringBill
import com.danzyyy.moneytracker.domain.SavingsGoal
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType
import com.danzyyy.moneytracker.ui.components.ThousandSeparatorTransformation
import com.danzyyy.moneytracker.ui.components.sanitizeDecimalInput
import com.danzyyy.moneytracker.ui.components.sanitizeNumericInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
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
    fun thousandSeparatorTransformation_formatsAndMapsOffsetsSafely() {
        val tf = ThousandSeparatorTransformation()

        assertEquals("1234567890", sanitizeNumericInput("1.234.567.890"))
        assertEquals("-1500000", sanitizeNumericInput("-1.500.000", allowNegative = true))
        assertEquals("1500000", sanitizeNumericInput("-1.500.000", allowNegative = false))

        val samples = listOf("", "1", "12", "123", "1234", "123456", "1234567", "15000000", "-1", "-1234", "-1500000")
        val expected = listOf("", "1", "12", "123", "1.234", "123.456", "1.234.567", "15.000.000", "-1", "-1.234", "-1.500.000")

        samples.forEachIndexed { idx, raw ->
            val res = tf.filter(AnnotatedString(raw))
            assertEquals(expected[idx], res.text.text)

            var prevTrans = -1
            for (i in 0..raw.length) {
                val mapped = res.offsetMapping.originalToTransformed(i)
                assertTrue("orig->trans out of bounds for '$raw' at $i", mapped in 0..res.text.text.length)
                assertTrue("orig->trans non-monotonic for '$raw'", mapped >= prevTrans)
                prevTrans = mapped
            }

            var prevOrig = -1
            for (j in 0..res.text.text.length) {
                val mapped = res.offsetMapping.transformedToOriginal(j)
                assertTrue("trans->orig out of bounds for '${res.text.text}' at $j", mapped in 0..raw.length)
                assertTrue("trans->orig non-monotonic for '${res.text.text}'", mapped >= prevOrig)
                prevOrig = mapped
            }
        }
    }

    @Test
    fun appUpdateParser_parsesReleaseAndComparesVersions() {
        val json = """
            {
              "tag_name": "v2.2.0",
              "name": "MoneyTracker v2.2.0",
              "body": "Fitur baru",
              "html_url": "https://github.com/danzyyy19/MoneyTracker/releases/tag/v2.2.0",
              "assets": [
                {
                  "name": "MoneyTracker-v2.2.0.apk",
                  "size": 2500000,
                  "browser_download_url": "https://github.com/danzyyy19/MoneyTracker/releases/download/v2.2.0/MoneyTracker-v2.2.0.apk"
                }
              ]
            }
        """.trimIndent()

        val release = AppUpdateParser.parseReleaseJson(json)
        assertNotNull(release)
        assertEquals("v2.2.0", release!!.tagName)
        assertEquals(2_500_000L, release.apkSizeBytes)
        assertTrue(release.apkDownloadUrl!!.endsWith("MoneyTracker-v2.2.0.apk"))

        assertTrue(AppUpdateParser.isNewerVersion("v2.2.0", "2.1.0"))
        assertTrue(AppUpdateParser.isNewerVersion("2.1.1", "2.1.0"))
        assertTrue(AppUpdateParser.isNewerVersion("v3.0.0", "2.9.9"))
        assertFalse(AppUpdateParser.isNewerVersion("v2.1.0", "2.1.0"))
        assertFalse(AppUpdateParser.isNewerVersion("v2.0.0", "2.1.0"))
    }

    @Test
    fun appUpdateParser_extractsTagAndApkFromWebFallbackResponses() {
        assertEquals(
            "v2.4.2",
            AppUpdateParser.extractTagFromReleaseUrl("https://github.com/danzyyy19/MoneyTracker/releases/tag/v2.4.2")
        )
        assertEquals(
            "v2.4.2",
            AppUpdateParser.extractTagFromReleaseUrl("/danzyyy19/MoneyTracker/releases/tag/v2.4.2?ref=latest")
        )
        assertEquals(null, AppUpdateParser.extractTagFromReleaseUrl("https://github.com/danzyyy19/MoneyTracker/releases"))

        val html = """
            <ul>
              <li><a href="/danzyyy19/MoneyTracker/archive/refs/tags/v2.4.2.zip">Source</a></li>
              <li><a href="/danzyyy19/MoneyTracker/releases/download/v2.4.2/MoneyTracker-v2.4.2.apk" rel="nofollow">MoneyTracker-v2.4.2.apk</a></li>
            </ul>
        """.trimIndent()
        val asset = AppUpdateParser.extractApkAssetFromExpandedAssetsHtml(html)
        assertNotNull(asset)
        assertEquals(
            "https://github.com/danzyyy19/MoneyTracker/releases/download/v2.4.2/MoneyTracker-v2.4.2.apk",
            asset!!.first
        )
        assertEquals("MoneyTracker-v2.4.2.apk", asset.second)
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

        val payments = listOf(
            CreditPaymentRecord(1L, "cc_bca", "2026-10", 1_205_000L, "acc_1", null, 1L),
            CreditPaymentRecord(2L, "cc_bca", "2026-11", 500_000L, "acc_1", null, 2L)
        )

        val octStmt = CreditCalculator.buildStatementForFacility(card, listOf(plan), payments, "2026-10")
        assertEquals(200_000L, octStmt.overpaymentCredit)
        assertEquals(0L, octStmt.remainingToPay)
        assertEquals(1_800_000L, octStmt.usedPrincipalLimit)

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
    fun backupSerializer_roundTripsValidAndRejectsForeignJson() {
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
            ),
            billingContacts = listOf(
                BillingContact("bc_1", "Suhendrik", "081234567890", "suhendrik@example.com", "Rekan kantor")
            )
        )

        val json = BackupSerializer.encode(original)
        val restored = BackupSerializer.decode(json)
        assertNotNull(restored)
        assertEquals(original, restored)

        try {
            BackupSerializer.decode("{\"hello\":\"world\"}")
            fail("Expected foreign JSON to fail validation")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.contains("MoneyTracker"))
        }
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

    @Test
    fun computeOffsetForYearMonthAndDate_handlesCalendarAndCustomPayday() {
        val dec1 = LocalDate.of(2026, 12, 1)

        assertEquals(3, MoneyCalculator.computeOffsetForYearMonth(dec1, 1, YearMonth.of(2027, 3)))
        assertEquals(-11, MoneyCalculator.computeOffsetForYearMonth(dec1, 1, YearMonth.of(2026, 1)))
        assertEquals(0, MoneyCalculator.computeOffsetForDate(dec1, 1, LocalDate.of(2026, 12, 24)))
        assertEquals(1, MoneyCalculator.computeOffsetForDate(dec1, 1, LocalDate.of(2027, 1, 5)))

        // With cycleStartDay=25 on Dec 1, current anchor is Nov (25 Nov - 24 Des).
        assertEquals(0, MoneyCalculator.computeOffsetForDate(dec1, 25, LocalDate.of(2026, 12, 10)))
        assertEquals(1, MoneyCalculator.computeOffsetForDate(dec1, 25, LocalDate.of(2026, 12, 28)))
        val decPeriod = MoneyCalculator.computeCyclePeriod(dec1, 25, MoneyCalculator.computeOffsetForDate(dec1, 25, LocalDate.of(2026, 12, 28)))
        assertTrue(!LocalDate.of(2026, 12, 28).isBefore(decPeriod.startDate))
        assertTrue(!LocalDate.of(2026, 12, 28).isAfter(decPeriod.endDate))
    }

    @Test
    fun sanitizeDecimalInput_normalizesCommaAndBlocksMultipleDots() {
        assertEquals("1.5", sanitizeDecimalInput("1,5"))
        assertEquals("1.52", sanitizeDecimalInput("1.5.29", maxDigitsBeforeDot = 3, maxDecimals = 2))
        assertEquals("0.75", sanitizeDecimalInput(".75"))
        assertEquals("", sanitizeDecimalInput("abc"))
    }

    @Test
    fun creditCalculator_tracksPersonResponsibilitySummariesAndRemainingDebt() {
        val cc = CreditFacility("cc1", "Tokopedia Card", CreditFacilityKind.CREDIT_CARD, 10_000_000L, 18, 15, 0L, "Materai", 0L, 0)
        val paylater = CreditFacility("pl1", "SPayLater", CreditFacilityKind.PAYLATER, 5_000_000L, 25, 10, 0L, "Admin", 0L, 1)

        val personalPlan = CreditPlan("p1", "cc1", CreditPlanKind.CICILAN_BARANG, "Meja", 1_200_000L, 3, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-11", 1L, "")
        val parentPlan1 = CreditPlan("p2", "cc1", CreditPlanKind.CICILAN_BARANG, "Blender", 900_000L, 3, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-11", 2L, "Suhendrik")
        val parentPlan2 = CreditPlan("p3", "pl1", CreditPlanKind.CICILAN_BARANG, "Beras", 600_000L, 2, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-12", 3L, "Suhendrik")

        val plans = listOf(personalPlan, parentPlan1, parentPlan2)
        // Pay SPayLater full bill in 2026-12 (300_000); leave Tokopedia Card unpaid (700_000)
        val payments = listOf(CreditPaymentRecord(1L, "pl1", "2026-12", 300_000L, "acc1", null, 1L))
        val stmts = listOf(
            CreditCalculator.buildStatementForFacility(cc, plans, payments, "2026-12"),
            CreditCalculator.buildStatementForFacility(paylater, plans, payments, "2026-12")
        )

        val summaries = CreditCalculator.computePersonCreditSummaries(plans, stmts, "2026-12")
        assertEquals(2, summaries.size)
        assertEquals("Saya", summaries[0].personName)
        assertEquals(true, summaries[0].isPersonal)
        assertEquals(400_000L, summaries[0].currentMonthDue)
        assertEquals(800_000L, summaries[0].totalRemainingObligation) // Dec (400k) + Jan (400k) since cc1 unpaid

        assertEquals("Suhendrik", summaries[1].personName)
        assertEquals(false, summaries[1].isPersonal)
        assertEquals(600_000L, summaries[1].currentMonthDue) // Dec: 300k (cc1) + 300k (pl1)
        // Remaining for Suhendrik: Blender Dec(300k)+Jan(300k)=600k (unpaid cc1), Beras Jan(300k) only (pl1 Dec already paid!) = 900k
        assertEquals(900_000L, summaries[1].totalRemainingObligation)

        // Blank, "Saya", and legacy "Pribadi" all normalize to default "Saya"
        assertEquals("Saya", personalPlan.copy(responsiblePerson = "Saya").ownerDisplayLabel)
        assertEquals("Saya", personalPlan.copy(responsiblePerson = "Pribadi").ownerDisplayLabel)
        assertEquals("Eneng", personalPlan.copy(responsiblePerson = " Eneng ").ownerDisplayLabel)
    }

    @Test
    fun backupSerializer_handlesLegacyCreditPlanWithoutResponsiblePerson() {
        val legacyJson = """
            {
              "formatVersion": 3,
              "exportedAtMillis": 1764500000000,
              "displayName": "Budi",
              "ledgerSubtitle": "Kas",
              "currencySymbol": "Rp",
              "cycleStartDay": 1,
              "accounts": [],
              "categories": [],
              "transactions": [],
              "goals": [],
              "bills": [],
              "debts": [],
              "facilities": [
                {"id":"f1","name":"BCA","kind":"CREDIT_CARD","creditLimit":5000000,"statementDay":15,"dueDaysAfterStatement":15,"monthlyFee":5000,"feeLabel":"Materai","initialCarryBalance":0,"sortOrder":0}
              ],
              "creditPlans": [
                {"id":"cp1","facilityId":"f1","kind":"CICILAN_BARANG","title":"HP","principalAmount":3000000,"tenorMonths":3,"interestRateMonthlyPct":0,"adminFee":0,"adminFeeMode":"FIRST_BILL","startYearMonth":"2026-12","createdAtMillis":1}
              ],
              "creditPayments": []
            }
        """.trimIndent()
        val decoded = BackupSerializer.decode(legacyJson)
        assertEquals(1, decoded.creditPlans.size)
        assertEquals("", decoded.creditPlans.first().responsiblePerson)
    }

    @Test
    fun creditCalculator_computesPlanProgressAndDueUrgencyBadge() {
        val activePlan = CreditPlan(
            id = "cp_active",
            facilityId = "f1",
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "Sepatu Lari",
            principalAmount = 1_200_000L,
            tenorMonths = 4,
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-10",
            createdAtMillis = 1L
        )
        val decYm = YearMonth.of(2026, 12)

        // Dec 2026 is month 3/4; unpaid -> Dec & Jan remain (2 months = 600_000)
        val unpaidProgress = CreditCalculator.computePlanProgress(activePlan, decYm, facilitySettledForViewedMonth = false)
        assertEquals(3, unpaidProgress.currentInstallmentIndex)
        assertEquals(false, unpaidProgress.isCompleted)
        assertEquals(false, unpaidProgress.isUpcoming)
        assertEquals(2, unpaidProgress.remainingInstallmentsCount)
        assertEquals(600_000L, unpaidProgress.remainingTotalAmount)
        assertEquals(300_000L, unpaidProgress.nextInstallmentAmount)

        // When Dec statement is settled, only Jan (1 month = 300_000) remains
        val settledProgress = CreditCalculator.computePlanProgress(activePlan, decYm, facilitySettledForViewedMonth = true)
        assertEquals(1, settledProgress.remainingInstallmentsCount)
        assertEquals(300_000L, settledProgress.remainingTotalAmount)

        // Past plan (2026-07, tenor 3 -> ends 2026-09) is completed in Dec 2026
        val pastPlan = activePlan.copy(id = "cp_past", startYearMonth = "2026-07", tenorMonths = 3)
        val completedProgress = CreditCalculator.computePlanProgress(pastPlan, decYm)
        assertEquals(true, completedProgress.isCompleted)
        assertEquals(0, completedProgress.remainingInstallmentsCount)
        assertEquals(0L, completedProgress.remainingTotalAmount)
        assertEquals(1f, completedProgress.progressRatio, 0.001f)

        // Future plan (starts 2027-02) is upcoming in Dec 2026
        val futurePlan = activePlan.copy(id = "cp_future", startYearMonth = "2027-02")
        val upcomingProgress = CreditCalculator.computePlanProgress(futurePlan, decYm)
        assertEquals(true, upcomingProgress.isUpcoming)
        assertEquals(false, upcomingProgress.isCompleted)
        assertEquals(4, upcomingProgress.remainingInstallmentsCount)
        assertEquals(1_200_000L, upcomingProgress.remainingTotalAmount)

        val today = LocalDate.of(2026, 12, 10)
        assertEquals("Lunas", CreditCalculator.formatDueUrgencyBadge(today.plusDays(3), today, isSettled = true))
        assertEquals("Tempo hari ini", CreditCalculator.formatDueUrgencyBadge(today, today, isSettled = false))
        assertEquals("H-1", CreditCalculator.formatDueUrgencyBadge(today.plusDays(1), today, isSettled = false))
        assertEquals("H-5", CreditCalculator.formatDueUrgencyBadge(today.plusDays(5), today, isSettled = false))
        assertEquals("Tempo 20 Des", CreditCalculator.formatDueUrgencyBadge(today.plusDays(10), today, isSettled = false))
        assertEquals("Lewat 2 hr", CreditCalculator.formatDueUrgencyBadge(today.minusDays(2), today, isSettled = false))
    }

    @Test
    fun creditCalculator_buildsPersonBillingStatementAcrossMultipleFacilities() {
        val cc = CreditFacility("cc1", "Tokopedia Card", CreditFacilityKind.CREDIT_CARD, 10_000_000L, 18, 15, 0L, "Materai", 0L, 0)
        val paylater = CreditFacility("pl1", "SPayLater", CreditFacilityKind.PAYLATER, 5_000_000L, 25, 10, 0L, "Admin", 0L, 1)

        val pSaya = CreditPlan("p1", "cc1", CreditPlanKind.CICILAN_BARANG, "Meja Kerja", 1_200_000L, 3, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-11", 1L, "")
        val pSuhendrik1 = CreditPlan("p2", "cc1", CreditPlanKind.CICILAN_BARANG, "Blender", 900_000L, 3, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-11", 2L, "Suhendrik")
        val pSuhendrik2 = CreditPlan("p3", "pl1", CreditPlanKind.LOAN_ON_APP, "Pinjaman Tunai", 600_000L, 2, 0.0, 0L, AdminFeeMode.FIRST_BILL, "2026-12", 3L, "Suhendrik")

        val plans = listOf(pSaya, pSuhendrik1, pSuhendrik2)
        val payments = listOf(CreditPaymentRecord(1L, "pl1", "2026-12", 300_000L, "acc1", null, 1L))
        val stmts = listOf(
            CreditCalculator.buildStatementForFacility(cc, plans, payments, "2026-12"),
            CreditCalculator.buildStatementForFacility(paylater, plans, payments, "2026-12")
        )
        val contacts = listOf(
            BillingContact("bc1", "Suhendrik", "0812-8888-9999", "suhendrik@mail.com", "Teman")
        )

        val suhendrikStmt = CreditCalculator.buildPersonBillingStatement(
            personFilter = "Suhendrik",
            plans = plans,
            facilitiesById = mapOf(cc.id to cc, paylater.id to paylater),
            statements = stmts,
            contacts = contacts,
            targetYearMonth = "2026-12",
            issuerName = "Dani",
            today = LocalDate.of(2026, 12, 2)
        )

        assertEquals("Suhendrik", suhendrikStmt.personName)
        assertFalse(suhendrikStmt.isAllPeople)
        assertEquals("0812-8888-9999", suhendrikStmt.contact?.phone)
        assertEquals("Desember 2026", suhendrikStmt.periodLabel)
        assertEquals(2, suhendrikStmt.items.size)
        assertEquals(600_000L, suhendrikStmt.totalDueThisMonth)
        assertEquals(300_000L, suhendrikStmt.totalPaidThisMonth) // SPayLater paid
        assertEquals(300_000L, suhendrikStmt.totalUnpaidThisMonth) // Tokopedia Card unpaid
        assertEquals(900_000L, suhendrikStmt.totalRemainingObligation)

        val allStmt = CreditCalculator.buildPersonBillingStatement(
            personFilter = "semua",
            plans = plans,
            facilitiesById = mapOf(cc.id to cc, paylater.id to paylater),
            statements = stmts,
            contacts = contacts,
            targetYearMonth = "2026-12",
            issuerName = "Dani",
            today = LocalDate.of(2026, 12, 2)
        )
        assertTrue(allStmt.isAllPeople)
        assertEquals(3, allStmt.items.size)
        assertEquals(1_000_000L, allStmt.totalDueThisMonth)

        val shareText = CreditCalculator.buildShareableStatementText(suhendrikStmt, "Rp")
        assertTrue(shareText.contains("Suhendrik"))
        assertTrue(shareText.contains("Blender"))
        assertTrue(shareText.contains("Cicilan ke-2/3"))
        assertTrue(shareText.contains("MoneyTracker"))
    }
}
