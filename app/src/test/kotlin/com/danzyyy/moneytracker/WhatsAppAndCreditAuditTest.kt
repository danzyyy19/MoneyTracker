package com.danzyyy.moneytracker

import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPaymentRecord
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.WhatsAppShareHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WhatsAppAndCreditAuditTest {

    @Test
    fun whatsAppPhoneNormalization_handlesIndonesianFormats() {
        assertEquals("6281234567890", WhatsAppShareHelper.normalizePhoneForWhatsApp("0812-3456-7890"))
        assertEquals("6281234567890", WhatsAppShareHelper.normalizePhoneForWhatsApp("+62 812 3456 7890"))
        assertEquals("6281234567890", WhatsAppShareHelper.normalizePhoneForWhatsApp("6281234567890"))
        assertEquals("6281234567890", WhatsAppShareHelper.normalizePhoneForWhatsApp("81234567890"))
        assertNull(WhatsAppShareHelper.normalizePhoneForWhatsApp(""))
        assertNull(WhatsAppShareHelper.normalizePhoneForWhatsApp("123"))

        val url = WhatsAppShareHelper.buildWhatsAppDirectUrl("0812-3456-7890", "Halo tagihan")
        assertTrue(url!!.startsWith("https://wa.me/6281234567890?text="))
        assertEquals("6281234567890@s.whatsapp.net", WhatsAppShareHelper.buildWhatsAppJid("0812-3456-7890"))
    }

    @Test
    fun creditCardWorkedExampleInManualBook_matchesCalculatorExactly() {
        val card = CreditFacility(
            id = "cc_main",
            name = "Kartu Utama",
            kind = CreditFacilityKind.CREDIT_CARD,
            creditLimit = 17_000_000L,
            statementDay = 15,
            dueDaysAfterStatement = 17,
            monthlyFee = 5_000L,
            feeLabel = "E-Statement Fee",
            initialCarryBalance = 0L,
            sortOrder = 0
        )
        // Cicilan A (Baru): Rp 3.000.000, 6x, 0% -> 500.000/bln
        val planA = CreditPlan(
            id = "p_a",
            facilityId = "cc_main",
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "Barang A",
            principalAmount = 3_000_000L,
            tenorMonths = 6,
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-12",
            createdAtMillis = 1L
        )
        // Cicilan B (Sudah berjalan ke-9/12, sisa 4x @ 250.000 = 1.000.000)
        val planB = CreditPlan(
            id = "p_b",
            facilityId = "cc_main",
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "Barang B",
            principalAmount = 1_000_000L,
            tenorMonths = 12,
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-12",
            createdAtMillis = 2L,
            isPreExisting = true,
            startingInstallmentNumber = 9
        )

        val beforePay = CreditCalculator.buildStatementForFacility(card, listOf(planA, planB), emptyList(), "2026-12")
        assertEquals(755_000L, beforePay.grossBill)
        assertEquals(4_005_000L, beforePay.usedPrincipalLimit)
        assertEquals(12_995_000L, beforePay.availableLimit)

        val payment = CreditPaymentRecord(1L, "cc_main", "2026-12", 755_000L, "acc1", null, 3L)
        val afterPay = CreditCalculator.buildStatementForFacility(card, listOf(planA, planB), listOf(payment), "2026-12")
        assertEquals(0L, afterPay.remainingToPay)
        assertEquals(3_250_000L, afterPay.usedPrincipalLimit)
        assertEquals(13_750_000L, afterPay.availableLimit)
    }
}
