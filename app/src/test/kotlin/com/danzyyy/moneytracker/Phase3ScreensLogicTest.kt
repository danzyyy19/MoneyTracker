package com.danzyyy.moneytracker

import androidx.compose.ui.graphics.Color
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.DueUrgency
import com.danzyyy.moneytracker.domain.FacilityStatement
import com.danzyyy.moneytracker.domain.QuickActionId
import com.danzyyy.moneytracker.ui.components.CardBillStatus
import com.danzyyy.moneytracker.ui.components.resolveCardBillStatus
import com.danzyyy.moneytracker.ui.theme.resolveBankCardPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class Phase3ScreensLogicTest {

    private fun makeFacility(id: String, name: String): CreditFacility = CreditFacility(
        id = id,
        name = name,
        kind = CreditFacilityKind.CREDIT_CARD,
        creditLimit = 10_000_000L,
        statementDay = 15,
        dueDaysAfterStatement = 17,
        monthlyFee = 0L,
        feeLabel = "",
        initialCarryBalance = 0L,
        sortOrder = 0
    )

    private fun makeStmt(
        id: String,
        name: String,
        dueDate: LocalDate,
        remaining: Long,
        overpayment: Long = 0L
    ): FacilityStatement = FacilityStatement(
        facility = makeFacility(id, name),
        cycleYearMonth = "2026-12",
        statementDate = dueDate.minusDays(17),
        dueDate = dueDate,
        activeDues = emptyList(),
        allFacilityPlans = emptyList(),
        previousCarry = 0L,
        installmentsSubtotal = remaining.coerceAtLeast(1_000_000L),
        statementFee = 0L,
        grossBill = remaining.coerceAtLeast(1_000_000L),
        paidThisCycle = if (remaining == 0L) 1_000_000L + overpayment else 0L,
        closingBalance = if (overpayment > 0L) -overpayment else remaining,
        usedPrincipalLimit = remaining
    )

    private fun contrastRatio(fg: Color, bg: Color): Double {
        fun lum(c: Color): Double {
            fun ch(v: Float): Double {
                val d = v.toDouble()
                return if (d <= 0.03928) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
            }
            return 0.2126 * ch(c.red) + 0.7152 * ch(c.green) + 0.0722 * ch(c.blue)
        }
        val l1 = lum(fg)
        val l2 = lum(bg)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    @Test
    fun nearestUpcomingBill_computesCountdownAndGraduatedUrgency() {
        val today = LocalDate.of(2026, 12, 2)
        val settled = makeStmt("f0", "Kartu Lunas", LocalDate.of(2026, 12, 3), remaining = 0L)
        val normalBill = makeStmt("f1", "Kartu A", LocalDate.of(2027, 1, 1), remaining = 1_200_000L)
        val warningBill = makeStmt("f2", "Kartu B", LocalDate.of(2026, 12, 7), remaining = 800_000L)
        val criticalBill = makeStmt("f3", "Kartu C", LocalDate.of(2026, 12, 4), remaining = 500_000L)
        val overdueBill = makeStmt("f4", "Kartu D", LocalDate.of(2026, 11, 30), remaining = 300_000L)

        // Semua lunas -> null
        assertNull(CreditCalculator.findNearestUpcomingBill(listOf(settled), today))

        // Normal (30 hari lagi)
        val resNormal = CreditCalculator.findNearestUpcomingBill(listOf(settled, normalBill), today)
        assertNotNull(resNormal)
        assertEquals(DueUrgency.NORMAL, resNormal!!.urgency)
        assertEquals("Jatuh tempo 1 Jan · 30 hari lagi", resNormal.countdownLabel)

        // Warning (<= 7 hari)
        val resWarn = CreditCalculator.findNearestUpcomingBill(listOf(normalBill, warningBill), today)
        assertEquals(DueUrgency.WARNING, resWarn!!.urgency)
        assertEquals("Jatuh tempo 7 Des · 5 hari lagi", resWarn.countdownLabel)

        // Critical (<= 2 hari)
        val resCrit = CreditCalculator.findNearestUpcomingBill(listOf(warningBill, criticalBill), today)
        assertEquals(DueUrgency.CRITICAL, resCrit!!.urgency)
        assertEquals("Jatuh tempo 4 Des · 2 hari lagi", resCrit.countdownLabel)

        // Overdue
        val resLate = CreditCalculator.findNearestUpcomingBill(listOf(criticalBill, overdueBill), today)
        assertEquals(DueUrgency.CRITICAL, resLate!!.urgency)
        assertEquals("Jatuh tempo 30 Nov · Terlambat 2 hari", resLate.countdownLabel)
    }

    @Test
    fun homeQuickActions_defaultsAndExcludesBackup() {
        assertEquals(
            listOf(QuickActionId.KELUAR, QuickActionId.TRANSFER, QuickActionId.TAGIHAN, QuickActionId.ANGGARAN),
            QuickActionId.DEFAULT_HOME
        )
        assertFalse(QuickActionId.BACKUP in QuickActionId.DEFAULT_HOME)
        assertFalse(QuickActionId.BACKUP in QuickActionId.CUSTOMIZABLE_HOME)
    }

    @Test
    fun bankCardTemplates_sixDistinctAccessiblePalettesAndStatusMapping() {
        val bases = (0 until 6).map { resolveBankCardPalette(it).base }.toSet()
        assertEquals(6, bases.size)

        for (i in 0 until 6) {
            val p = resolveBankCardPalette(i)
            assertTrue("Template $i fg/base contrast >= 4.5", contrastRatio(p.fg, p.base) >= 4.5)
            assertTrue("Template $i muted/base contrast >= 4.5", contrastRatio(p.muted, p.base) >= 4.5)
        }

        val today = LocalDate.of(2026, 12, 2)
        assertEquals(CardBillStatus.LUNAS, resolveCardBillStatus(makeStmt("a", "Card", today, 0L, 0L)))
        assertEquals(CardBillStatus.LEBIH_BAYAR, resolveCardBillStatus(makeStmt("b", "Card", today, 0L, 100_000L)))
        assertEquals(CardBillStatus.KURANG_BAYAR, resolveCardBillStatus(makeStmt("c", "Card", today, 250_000L, 0L)))

        val digits = CreditCalculator.cardLastFourDigits(makeFacility("fac_xyz", "Kartu Utama"))
        assertEquals(4, digits.length)
        assertTrue(digits.all { it.isDigit() })
    }
}
