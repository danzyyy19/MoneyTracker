package com.danzyyy.moneytracker

import android.database.Cursor
import androidx.sqlite.db.SupportSQLiteDatabase
import com.danzyyy.moneytracker.data.local.CreditPlanEntity
import com.danzyyy.moneytracker.data.local.MoneyTrackerDatabase
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.BackupPayload
import com.danzyyy.moneytracker.domain.BackupSerializer
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy
import java.time.YearMonth

class Phase4InstallmentFormTest {

    private fun testFacility() = CreditFacility(
        id = "fac_1",
        name = "Kartu Utama",
        kind = CreditFacilityKind.CREDIT_CARD,
        creditLimit = 10_000_000L,
        statementDay = 15,
        dueDaysAfterStatement = 17,
        monthlyFee = 0L,
        feeLabel = "",
        initialCarryBalance = 0L,
        sortOrder = 0
    )

    @Test
    fun preExistingInstallment_ke10Of12_hasSisa3xAndZeroPastDebt() {
        // Contoh persis dari spesifikasi Fase 4: Ke-10/12 -> "Sisa 3x"
        val monthly = 500_000L
        val plan = CreditPlan(
            id = "plan_old_1",
            facilityId = "fac_1",
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "Kamera",
            principalAmount = monthly * 3L, // Sisa 3x (ke-10, ke-11, ke-12)
            tenorMonths = 12,
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-12",
            createdAtMillis = 1_000L,
            responsiblePerson = "",
            isPreExisting = true,
            startingInstallmentNumber = 10
        )

        // Bulan sebelum startYearMonth (ke-1..ke-9) TIDAK menghasilkan tagihan maupun tunggakan carry
        assertNull(CreditCalculator.computeInstallmentForMonth(plan, YearMonth.of(2026, 11)))
        assertNull(CreditCalculator.computeInstallmentForMonth(plan, YearMonth.of(2026, 3)))

        // Bulan berjalan (Des 2026) adalah cicilan ke-10/12
        val decDue = CreditCalculator.computeInstallmentForMonth(plan, YearMonth.of(2026, 12))
        assertNotNull(decDue)
        assertEquals(10, decDue!!.installmentNumber)
        assertEquals(12, decDue.tenorMonths)
        assertEquals(monthly, decDue.totalDue)

        val decProgress = CreditCalculator.computePlanProgress(plan, YearMonth.of(2026, 12), facilitySettledForViewedMonth = false)
        assertEquals(10, decProgress.currentInstallmentIndex)
        assertEquals(3, decProgress.remainingInstallmentsCount) // "Sisa 3x" (termasuk bulan ini!)
        assertEquals(1_500_000L, decProgress.remainingTotalAmount)
        assertFalse(decProgress.isCompleted)

        // Jadwal otomatis berlanjut ke-11 (Jan 2027) dan ke-12 (Feb 2027) lalu selesai di Mar 2027
        val janDue = CreditCalculator.computeInstallmentForMonth(plan, YearMonth.of(2027, 1))
        val febDue = CreditCalculator.computeInstallmentForMonth(plan, YearMonth.of(2027, 2))
        assertEquals(11, janDue!!.installmentNumber)
        assertEquals(12, febDue!!.installmentNumber)
        assertNull(CreditCalculator.computeInstallmentForMonth(plan, YearMonth.of(2027, 3)))

        val marProgress = CreditCalculator.computePlanProgress(plan, YearMonth.of(2027, 3))
        assertTrue(marProgress.isCompleted)
        assertEquals(0, marProgress.remainingInstallmentsCount)

        // Statement kartu di Des 2026 hanya menagih 1x (Rp 500.000), carry bulan lalu = 0!
        val stmt = CreditCalculator.buildStatementForFacility(
            facility = testFacility(),
            allPlans = listOf(plan),
            allPayments = emptyList(),
            targetYearMonth = "2026-12"
        )
        assertEquals(0L, stmt.previousCarry)
        assertEquals(500_000L, stmt.installmentsSubtotal)
        assertEquals(500_000L, stmt.remainingToPay)
        // Sisa limit terpakai = 3 x 500.000 (1 bulan tagihan berjalan + 2 bulan mendatang)
        assertEquals(1_500_000L, stmt.usedPrincipalLimit)
    }

    @Test
    fun preExistingPreview_formatsExactTwoLineSummary() {
        val lines = CreditCalculator.buildPreExistingPreviewLines(
            monthlyInstallment = 425_000L,
            tenorMonths = 12,
            startingInstallmentNumber = 9,
            currencySymbol = "Rp"
        )
        assertNotNull(lines)
        assertEquals("Cicilan ke-9 sampai ke-12 · 4x lagi", lines!!.first)
        assertEquals("Sisa total Rp 1.700.000", lines.second)

        // Validasi batas di luar 1..tenor menolak input
        assertNull(CreditCalculator.buildPreExistingPreviewLines(425_000L, 12, 13))
        assertNull(CreditCalculator.buildPreExistingPreviewLines(425_000L, 12, 0))
    }

    @Test
    fun backupRoundTrip_preservesPreExistingColumns() {
        val plan = CreditPlan(
            id = "plan_pre_rt",
            facilityId = "fac_1",
            kind = CreditPlanKind.LOAN_ON_APP,
            title = "Pinjaman Renovasi",
            principalAmount = 4_000_000L,
            tenorMonths = 12,
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-12",
            createdAtMillis = 9_999L,
            responsiblePerson = "Rina",
            isPreExisting = true,
            startingInstallmentNumber = 9
        )
        val payload = BackupPayload(
            exportedAtMillis = 123456L,
            displayName = "Pengguna",
            ledgerSubtitle = "Kas",
            currencySymbol = "Rp",
            cycleStartDay = 1,
            accounts = emptyList(),
            categories = emptyList(),
            transactions = emptyList(),
            goals = emptyList(),
            bills = emptyList(),
            debts = emptyList(),
            facilities = listOf(testFacility()),
            creditPlans = listOf(plan),
            creditPayments = emptyList(),
            billingContacts = emptyList()
        )

        val json = BackupSerializer.encode(payload)
        val restored = BackupSerializer.decode(json)
        val restoredPlan = restored.creditPlans.single()
        assertTrue(restoredPlan.isPreExisting)
        assertEquals(9, restoredPlan.startingInstallmentNumber)
        assertEquals(4, restoredPlan.scheduledInstallmentCount)
    }

    @Test
    fun roomMigration6To7_addsNewColumnsNonDestructivelyAndIdempotently() {
        val existingColumns = mutableMapOf(
            "transactions" to mutableListOf("id", "isCreditPayment"),
            "debt_records" to mutableListOf("id", "paidAmount", "dueDateLabel"),
            "credit_plans" to mutableListOf(
                "id", "facilityId", "kind", "title", "principalAmount",
                "tenorMonths", "interestRateMonthlyPct", "adminFee",
                "adminFeeMode", "startYearMonth", "createdAtMillis", "responsiblePerson"
            )
        )
        val executedSql = mutableListOf<String>()

        fun makeCursor(colNames: List<String>): Cursor {
            var idx = -1
            return Proxy.newProxyInstance(
                Cursor::class.java.classLoader,
                arrayOf(Cursor::class.java)
            ) { _, method, args ->
                when (method.name) {
                    "getColumnIndex" -> if (args?.firstOrNull() == "name") 0 else -1
                    "moveToNext" -> {
                        idx++
                        idx < colNames.size
                    }
                    "getString" -> colNames[idx]
                    "close" -> Unit
                    else -> null
                }
            } as Cursor
        }

        val fakeDb = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            when (method.name) {
                "query" -> {
                    val sql = args?.firstOrNull()?.toString().orEmpty()
                    val table = Regex("PRAGMA table_info\\(`?([^`)]+)`?\\)").find(sql)?.groupValues?.get(1).orEmpty()
                    makeCursor(existingColumns[table].orEmpty().toList())
                }
                "execSQL" -> {
                    val sql = args?.firstOrNull()?.toString().orEmpty()
                    executedSql += sql
                    val alterMatch = Regex("ALTER TABLE\\s+(\\w+)\\s+ADD COLUMN\\s+(\\w+)").find(sql)
                    if (alterMatch != null) {
                        val tbl = alterMatch.groupValues[1]
                        val col = alterMatch.groupValues[2]
                        existingColumns.getOrPut(tbl) { mutableListOf() }.add(col)
                    }
                    Unit
                }
                else -> null
            }
        } as SupportSQLiteDatabase

        // 1. Jalankan MIGRATION_6_7 pada database v6
        MoneyTrackerDatabase.MIGRATION_6_7.migrate(fakeDb)
        assertTrue(executedSql.none { it.contains("DROP TABLE", ignoreCase = true) })
        assertTrue(
            executedSql.any {
                it.contains("ALTER TABLE credit_plans ADD COLUMN isPreExisting INTEGER NOT NULL DEFAULT 0")
            }
        )
        assertTrue(
            executedSql.any {
                it.contains("ALTER TABLE credit_plans ADD COLUMN startingInstallmentNumber INTEGER NOT NULL DEFAULT 1")
            }
        )

        // 2. Jalankan ulang (idempotent): tidak boleh mengeksekusi ALTER TABLE lagi
        executedSql.clear()
        MoneyTrackerDatabase.MIGRATION_6_7.migrate(fakeDb)
        assertTrue(executedSql.none { it.startsWith("ALTER TABLE", ignoreCase = true) })

        // 3. Entity default untuk baris lama tetap kompatibel (isPreExisting=false, startingInstallmentNumber=1)
        val legacyEntity = CreditPlanEntity(
            id = "legacy_1",
            facilityId = "fac_1",
            kind = CreditPlanKind.CICILAN_BARANG.name,
            title = "TV",
            principalAmount = 6_000_000L,
            tenorMonths = 12,
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL.name,
            startYearMonth = "2026-06",
            createdAtMillis = 100L
        )
        val domain = legacyEntity.toDomain()
        assertFalse(domain.isPreExisting)
        assertEquals(1, domain.startingInstallmentNumber)
        assertEquals(12, domain.scheduledInstallmentCount)
    }
}
