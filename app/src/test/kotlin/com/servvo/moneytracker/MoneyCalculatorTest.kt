package com.servvo.moneytracker

import com.servvo.moneytracker.domain.Account
import com.servvo.moneytracker.domain.AccountKind
import com.servvo.moneytracker.domain.CategoryIconKey
import com.servvo.moneytracker.domain.CategoryItem
import com.servvo.moneytracker.domain.MoneyCalculator
import com.servvo.moneytracker.domain.TransactionRecord
import com.servvo.moneytracker.domain.TxType
import org.junit.Assert.assertEquals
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

        val dec10 = LocalDate.of(2026, 12, 10)
        val stillNovCycle = MoneyCalculator.computeCyclePeriod(dec10, cycleStartDay = 25, monthOffset = 0)
        assertEquals(LocalDate.of(2026, 11, 25), stillNovCycle.startDate)
        assertEquals(LocalDate.of(2026, 12, 24), stillNovCycle.endDate)
    }

    @Test
    fun computeCycleStats_excludesTransfersAndHandlesEmptyBudgets() {
        val today = LocalDate.of(2026, 11, 30)
        val cycle = MoneyCalculator.computeCyclePeriod(today, cycleStartDay = 25, monthOffset = 0)
        val makanCat = CategoryItem("cat_makan", "Makan & Minum", false, CategoryIconKey.MAKAN, 1_500_000L, 0)
        val gajiCat = CategoryItem("cat_gaji", "Gaji", true, CategoryIconKey.GAJI, 0L, 1)

        val txs = listOf(
            TransactionRecord(
                id = 1L,
                type = TxType.INCOME,
                amount = 5_000_000L,
                categoryId = gajiCat.id,
                categoryName = gajiCat.name,
                iconKey = gajiCat.iconKey,
                accountId = "acc_1",
                toAccountId = null,
                title = "Gaji",
                occurredAtMillis = MoneyCalculator.epochMillisFor(today, 9, 0, zone)
            ),
            TransactionRecord(
                id = 2L,
                type = TxType.EXPENSE,
                amount = 500_000L,
                categoryId = makanCat.id,
                categoryName = makanCat.name,
                iconKey = makanCat.iconKey,
                accountId = "acc_2",
                toAccountId = null,
                title = "Makan",
                occurredAtMillis = MoneyCalculator.epochMillisFor(today, 12, 0, zone)
            ),
            TransactionRecord(
                id = 3L,
                type = TxType.TRANSFER,
                amount = 1_000_000L,
                categoryId = "transfer",
                categoryName = "Transfer",
                iconKey = CategoryIconKey.TRANSFER,
                accountId = "acc_1",
                toAccountId = "acc_2",
                title = "Isi dompet",
                occurredAtMillis = MoneyCalculator.epochMillisFor(today, 13, 0, zone)
            )
        )

        val stats = MoneyCalculator.computeCycleStats(
            allTransactions = txs,
            categories = listOf(makanCat, gajiCat),
            cycle = cycle,
            today = today,
            zoneId = zone
        )

        assertEquals(5_000_000L, stats.totalIncome)
        assertEquals(500_000L, stats.totalExpense)
        assertEquals(25, stats.daysRemaining)
        val makanEnv = stats.envelopes.first { it.category.id == makanCat.id }
        assertEquals(500_000L, makanEnv.spentAmount)
        assertEquals(1_000_000L, makanEnv.remainingAmount)

        val noBudgetStats = MoneyCalculator.computeCycleStats(
            allTransactions = emptyList(),
            categories = emptyList(),
            cycle = cycle,
            today = today,
            zoneId = zone
        )
        assertEquals(0L, noBudgetStats.totalBudgetCap)
        assertEquals(0L, noBudgetStats.remainingBudget)
        assertEquals(0L, noBudgetStats.dailySafeAllowance)
        assertTrue(noBudgetStats.envelopes.isEmpty())
    }

    @Test
    fun buildCsvReport_escapesNotesAndFormatsTransfers() {
        val today = LocalDate.of(2026, 11, 30)
        val accounts = mapOf(
            "acc_1" to Account("acc_1", "Bank Utama", "Bank1", "001", AccountKind.BANK, 1_000_000L, 0),
            "acc_2" to Account("acc_2", "Dompet", "Dompet", "", AccountKind.EWALLET, 200_000L, 1)
        )
        val txs = listOf(
            TransactionRecord(
                id = 1L,
                type = TxType.EXPENSE,
                amount = 25_000L,
                categoryId = "cat_makan",
                categoryName = "Konsumsi",
                iconKey = CategoryIconKey.MAKAN,
                accountId = "acc_2",
                toAccountId = null,
                title = "Bakso \"Spesial\"",
                occurredAtMillis = MoneyCalculator.epochMillisFor(today, 12, 0, zone)
            ),
            TransactionRecord(
                id = 2L,
                type = TxType.TRANSFER,
                amount = 100_000L,
                categoryId = "transfer",
                categoryName = "Transfer",
                iconKey = CategoryIconKey.TRANSFER,
                accountId = "acc_1",
                toAccountId = "acc_2",
                title = "Isi saldo",
                occurredAtMillis = MoneyCalculator.epochMillisFor(today, 10, 0, zone)
            )
        )

        val csv = MoneyCalculator.buildCsvReport(txs, accounts, zone)
        assertTrue(csv.contains("\"Konsumsi\",\"Dompet\",\"Bakso \"\"Spesial\"\"\",-25000"))
        assertTrue(csv.contains("\"Bank Utama -> Dompet\""))
    }
}
