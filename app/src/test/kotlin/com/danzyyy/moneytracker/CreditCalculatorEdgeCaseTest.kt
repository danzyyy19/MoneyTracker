package com.danzyyy.moneytracker

import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPaymentRecord
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CreditCalculatorEdgeCaseTest {

    @Test
    fun statementDate_handlesFebruaryLeapAndNonLeapSafely() {
        val card = CreditFacility(
            id = "cc_feb",
            name = "Card 28",
            kind = CreditFacilityKind.CREDIT_CARD,
            creditLimit = 10_000_000L,
            statementDay = 28,
            dueDaysAfterStatement = 15,
            monthlyFee = 0L,
            feeLabel = "Materai",
            initialCarryBalance = 0L,
            sortOrder = 0
        )

        val feb2027 = CreditCalculator.buildStatementForFacility(card, emptyList(), emptyList(), "2027-02")
        assertEquals(LocalDate.of(2027, 2, 28), feb2027.statementDate)
        assertEquals(LocalDate.of(2027, 3, 15), feb2027.dueDate)

        val feb2028Leap = CreditCalculator.buildStatementForFacility(card, emptyList(), emptyList(), "2028-02")
        assertEquals(LocalDate.of(2028, 2, 28), feb2028Leap.statementDate)
        assertEquals(LocalDate.of(2028, 3, 14), feb2028Leap.dueDate)
    }

    @Test
    fun deductDisbursementAdminFee_doesNotAddAdminToMonthlyInstallments() {
        val loan = CreditPlan(
            id = "loan_1",
            facilityId = "cc1",
            kind = CreditPlanKind.LOAN_ON_APP,
            title = "Dana Tunai",
            principalAmount = 6_000_000L,
            tenorMonths = 6,
            interestRateMonthlyPct = 0.5,
            adminFee = 120_000L,
            adminFeeMode = AdminFeeMode.DEDUCT_DISBURSEMENT,
            startYearMonth = "2026-12",
            createdAtMillis = 1L
        )

        val firstDue = CreditCalculator.computeInstallmentForMonth(loan, YearMonth.of(2026, 12))!!
        assertEquals(1_000_000L, firstDue.principalPart)
        assertEquals(30_000L, firstDue.interestPart)
        assertEquals(0L, firstDue.adminPart)
        assertEquals(1_030_000L, firstDue.totalDue)

        // Outside active tenor returns null
        assertNull(CreditCalculator.computeInstallmentForMonth(loan, YearMonth.of(2026, 11)))
        assertNull(CreditCalculator.computeInstallmentForMonth(loan, YearMonth.of(2027, 6)))
    }

    @Test
    fun multiMonthOverpayment_carriesCreditAcrossTwoConsecutiveCycles() {
        val paylater = CreditFacility(
            id = "pl_1",
            name = "SPayLater",
            kind = CreditFacilityKind.PAYLATER,
            creditLimit = 5_000_000L,
            statementDay = 25,
            dueDaysAfterStatement = 10,
            monthlyFee = 0L,
            feeLabel = "Admin",
            initialCarryBalance = 0L,
            sortOrder = 0
        )
        val plan = CreditPlan(
            id = "p_1",
            facilityId = "pl_1",
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "Monitor",
            principalAmount = 900_000L,
            tenorMonths = 3,
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-10",
            createdAtMillis = 1L
        )
        // Pay 750_000 in Oct (covers Oct 300k + Nov 300k + 150k toward Dec)
        val payments = listOf(
            CreditPaymentRecord(1L, "pl_1", "2026-10", 750_000L, "acc_1", null, 1L)
        )

        val oct = CreditCalculator.buildStatementForFacility(paylater, listOf(plan), payments, "2026-10")
        assertEquals(0L, oct.remainingToPay)
        assertEquals(450_000L, oct.overpaymentCredit)

        val nov = CreditCalculator.buildStatementForFacility(paylater, listOf(plan), payments, "2026-11")
        assertEquals(0L, nov.remainingToPay)
        assertEquals(150_000L, nov.overpaymentCredit)

        val dec = CreditCalculator.buildStatementForFacility(paylater, listOf(plan), payments, "2026-12")
        assertEquals(150_000L, dec.remainingToPay)
        assertEquals(0L, dec.overpaymentCredit)
        assertTrue(dec.availableLimit in 0L..paylater.creditLimit)
    }
}
