package com.danzyyy.moneytracker

import com.danzyyy.moneytracker.domain.CategoryIconKey
import com.danzyyy.moneytracker.domain.ChartPoint
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class MoneyCalculatorInsightsTest {

    private val zone = ZoneId.of("Asia/Jakarta")

    @Test
    fun computeDayNetTotal_sumsIncomeAndExpenseWhileIgnoringTransfers() {
        val today = LocalDate.of(2026, 12, 1)
        val txs = listOf(
            TransactionRecord(1L, TxType.INCOME, 500_000L, "c1", "Freelance", CategoryIconKey.GAJI, "a1", null, "Bonus", MoneyCalculator.epochMillisFor(today, 9, 0, zone)),
            TransactionRecord(2L, TxType.EXPENSE, 120_000L, "c2", "Makan", CategoryIconKey.MAKAN, "a1", null, "Makan siang", MoneyCalculator.epochMillisFor(today, 12, 30, zone)),
            TransactionRecord(3L, TxType.TRANSFER, 2_000_000L, "transfer", "Transfer", CategoryIconKey.TRANSFER, "a1", "a2", "Top up e-wallet", MoneyCalculator.epochMillisFor(today, 15, 0, zone))
        )

        assertEquals(380_000L, MoneyCalculator.computeDayNetTotal(txs))
        assertEquals(0L, MoneyCalculator.computeDayNetTotal(listOf(txs[2])))
        assertEquals(0L, MoneyCalculator.computeDayNetTotal(emptyList()))
    }

    @Test
    fun computeSavingsRatePercent_handlesSurplusDeficitAndZeroIncome() {
        assertNull(MoneyCalculator.computeSavingsRatePercent(totalIncome = 0L, totalExpense = 500_000L))
        assertEquals(100, MoneyCalculator.computeSavingsRatePercent(totalIncome = 10_000_000L, totalExpense = 0L))
        assertEquals(75, MoneyCalculator.computeSavingsRatePercent(totalIncome = 10_000_000L, totalExpense = 2_500_000L))
        assertEquals(0, MoneyCalculator.computeSavingsRatePercent(totalIncome = 5_000_000L, totalExpense = 5_000_000L))
        assertEquals(-50, MoneyCalculator.computeSavingsRatePercent(totalIncome = 4_000_000L, totalExpense = 6_000_000L))
    }

    @Test
    fun computeDailyAverageExpense_clampsElapsedDaysToCycleBounds() {
        val cycle = MoneyCalculator.computeCyclePeriod(LocalDate.of(2026, 12, 1), cycleStartDay = 1, monthOffset = 0)
        // Day 10 of December -> 10 elapsed days
        assertEquals(150_000L, MoneyCalculator.computeDailyAverageExpense(1_500_000L, cycle, LocalDate.of(2026, 12, 10)))
        // Before cycle starts -> divides by 1 safely
        assertEquals(500_000L, MoneyCalculator.computeDailyAverageExpense(500_000L, cycle, LocalDate.of(2026, 11, 20)))
        // Past cycle end -> divides by full 31 days of December
        assertEquals(100_000L, MoneyCalculator.computeDailyAverageExpense(3_100_000L, cycle, LocalDate.of(2027, 1, 15)))
        // Zero expense -> 0
        assertEquals(0L, MoneyCalculator.computeDailyAverageExpense(0L, cycle, LocalDate.of(2026, 12, 10)))
    }

    @Test
    fun proportionalChartScale_detectsPaydayOutlierAndKeepsDailyBarsVisible() {
        val skewed = listOf(
            ChartPoint("25", "25 Nov", 0L, 45_000L),
            ChartPoint("26", "26 Nov", 11_500_000L, 60_000L),
            ChartPoint("27", "27 Nov", 0L, 50_000L),
            ChartPoint("28", "28 Nov", 0L, 42_000L)
        )
        assertTrue(MoneyCalculator.shouldUseProportionalChartScale(skewed))

        val linearRatio = MoneyCalculator.computeScaledChartHeightRatio(42_000L, 11_500_000L, useProportionalScale = false)
        val sqrtRatio = MoneyCalculator.computeScaledChartHeightRatio(42_000L, 11_500_000L, useProportionalScale = true)
        assertTrue("Expected sqrt ratio ($sqrtRatio) to be noticeably larger than linear ($linearRatio)", sqrtRatio > linearRatio * 10f)
        assertEquals(1f, MoneyCalculator.computeScaledChartHeightRatio(11_500_000L, 11_500_000L, useProportionalScale = true), 0.0001f)
        assertEquals(0f, MoneyCalculator.computeScaledChartHeightRatio(0L, 11_500_000L, useProportionalScale = true), 0.0001f)

        val balanced = listOf(
            ChartPoint("1", "1 Des", 200_000L, 120_000L),
            ChartPoint("2", "2 Des", 180_000L, 150_000L)
        )
        assertFalse(MoneyCalculator.shouldUseProportionalChartScale(balanced))
    }

    @Test
    fun formatMoney_handlesExtremeBillionsSafelyWithoutOverflow() {
        assertEquals("Rp 999.999.999.999", MoneyCalculator.formatMoney(999_999_999_999L))
        assertEquals("-Rp 12.500.000.000", MoneyCalculator.formatMoney(-12_500_000_000L, signed = true))
        assertEquals("Rp 0", MoneyCalculator.formatMoney(0L))
    }
}
