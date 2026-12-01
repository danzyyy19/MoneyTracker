package com.danzyyy.moneytracker.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToLong

object MoneyCalculator {

    private val idLocale = Locale("id", "ID")
    private val numberFormat = DecimalFormat("#,##0", DecimalFormatSymbols(idLocale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    })

    private val shortMonths = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agt", "Sep", "Okt", "Nov", "Des"
    )

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", idLocale)

    fun formatMoney(
        amount: Long,
        currencySymbol: String = "Rp",
        signed: Boolean = false,
        masked: Boolean = false
    ): String {
        val sym = currencySymbol.trim().ifEmpty { "Rp" }
        if (masked) {
            return if (signed && amount < 0L) "-$sym ••••••" else "$sym ••••••"
        }
        val formatted = numberFormat.format(abs(amount))
        if (!signed) {
            return if (amount < 0L) "-$sym $formatted" else "$sym $formatted"
        }
        return when {
            amount < 0L -> "-$sym $formatted"
            amount > 0L -> "+$sym $formatted"
            else -> "$sym 0"
        }
    }

    fun formatCompact(amount: Long): String {
        val absVal = abs(amount)
        return when {
            absVal >= 1_000_000L -> {
                val jt = absVal / 1_000_000.0
                val rounded = (jt * 10.0).roundToLong() / 10.0
                val text = if (rounded % 1.0 == 0.0) {
                    rounded.toLong().toString()
                } else {
                    rounded.toString().replace('.', ',')
                }
                "${text}jt"
            }
            absVal >= 1_000L -> "${(absVal / 1_000.0).roundToLong()}rb"
            else -> absVal.toString()
        }
    }

    fun formatTime(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(millis).atZone(zoneId).toLocalTime().format(timeFormatter)
    }

    fun toLocalDate(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate {
        return Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
    }

    fun formatDateGroupLabel(date: LocalDate, today: LocalDate): String {
        val month = shortMonths[date.monthValue - 1]
        return when (date) {
            today -> "Hari ini, ${date.dayOfMonth} $month"
            today.minusDays(1) -> "Kemarin, ${date.dayOfMonth} $month"
            else -> "${date.dayOfMonth} $month ${date.year}"
        }
    }

    fun formatFullDate(date: LocalDate): String {
        val month = shortMonths[date.monthValue - 1]
        return "${date.dayOfMonth} $month ${date.year}"
    }

    fun computeCyclePeriod(
        referenceDate: LocalDate,
        cycleStartDay: Int,
        monthOffset: Int
    ): CyclePeriod {
        val safeStart = cycleStartDay.coerceIn(1, 28)
        if (safeStart == 1) {
            val targetMonth = YearMonth.from(referenceDate).plusMonths(monthOffset.toLong())
            val start = targetMonth.atDay(1)
            val end = targetMonth.atEndOfMonth()
            val mName = shortMonths[targetMonth.monthValue - 1]
            return CyclePeriod(
                monthOffset = monthOffset,
                titleLabel = "$mName ${targetMonth.year}",
                rangeLabel = "1–${end.dayOfMonth} $mName",
                startDate = start,
                endDate = end
            )
        }

        val currentCycleAnchor = if (referenceDate.dayOfMonth >= safeStart) {
            YearMonth.from(referenceDate)
        } else {
            YearMonth.from(referenceDate).minusMonths(1)
        }
        val targetStartMonth = currentCycleAnchor.plusMonths(monthOffset.toLong())
        val start = targetStartMonth.atDay(minOf(safeStart, targetStartMonth.lengthOfMonth()))
        val nextMonth = targetStartMonth.plusMonths(1)
        val end = nextMonth.atDay(minOf(safeStart, nextMonth.lengthOfMonth())).minusDays(1)

        val startM = shortMonths[start.monthValue - 1]
        val endM = shortMonths[end.monthValue - 1]
        return CyclePeriod(
            monthOffset = monthOffset,
            titleLabel = "$startM ${start.year}",
            rangeLabel = "${start.dayOfMonth} $startM–${end.dayOfMonth} $endM",
            startDate = start,
            endDate = end
        )
    }

    fun computeOffsetForYearMonth(
        referenceDate: LocalDate,
        cycleStartDay: Int,
        targetMonth: YearMonth
    ): Int {
        val safeStart = cycleStartDay.coerceIn(1, 28)
        val anchor = if (safeStart == 1 || referenceDate.dayOfMonth >= safeStart) {
            YearMonth.from(referenceDate)
        } else {
            YearMonth.from(referenceDate).minusMonths(1)
        }
        return ChronoUnit.MONTHS.between(anchor, targetMonth).toInt()
    }

    fun computeOffsetForDate(
        referenceDate: LocalDate,
        cycleStartDay: Int,
        targetDate: LocalDate
    ): Int {
        val safeStart = cycleStartDay.coerceIn(1, 28)
        val anchor = if (safeStart == 1 || referenceDate.dayOfMonth >= safeStart) {
            YearMonth.from(referenceDate)
        } else {
            YearMonth.from(referenceDate).minusMonths(1)
        }
        val targetAnchor = if (safeStart == 1 || targetDate.dayOfMonth >= safeStart) {
            YearMonth.from(targetDate)
        } else {
            YearMonth.from(targetDate).minusMonths(1)
        }
        return ChronoUnit.MONTHS.between(anchor, targetAnchor).toInt()
    }

    fun computeCycleStats(
        allTransactions: List<TransactionRecord>,
        categories: List<CategoryItem>,
        cycle: CyclePeriod,
        today: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): CycleStats {
        val cycleTxs = allTransactions.filter { tx ->
            val date = toLocalDate(tx.occurredAtMillis, zoneId)
            !date.isBefore(cycle.startDate) && !date.isAfter(cycle.endDate)
        }

        var income = 0L
        var expense = 0L
        var installmentExpense = 0L
        val byCategory = mutableMapOf<String, Long>()

        for (tx in cycleTxs) {
            when (tx.type) {
                TxType.INCOME -> income += tx.amount
                TxType.EXPENSE -> {
                    expense += tx.amount
                    if (tx.isCreditPayment || tx.iconKey == CategoryIconKey.CICILAN || tx.iconKey == CategoryIconKey.PINJAMAN) {
                        installmentExpense += tx.amount
                    }
                    byCategory[tx.categoryId] = (byCategory[tx.categoryId] ?: 0L) + tx.amount
                }
                TxType.TRANSFER -> Unit
            }
        }

        val envelopes = categories
            .filter { !it.isIncome }
            .map { cat ->
                BudgetEnvelope(
                    category = cat,
                    spentAmount = byCategory[cat.id] ?: 0L
                )
            }

        val totalCap = envelopes.filter { it.capAmount > 0L }.sumOf { it.capAmount }
        val remaining = if (totalCap > 0L) totalCap - expense else 0L
        val daysRemaining = when {
            today.isAfter(cycle.endDate) -> 1
            today.isBefore(cycle.startDate) -> ChronoUnit.DAYS.between(cycle.startDate, cycle.endDate).toInt() + 1
            else -> max(1, ChronoUnit.DAYS.between(today, cycle.endDate).toInt() + 1)
        }
        val dailySafe = if (totalCap > 0L) max(0L, remaining / daysRemaining) else 0L

        return CycleStats(
            cycleTransactions = cycleTxs,
            totalIncome = income,
            totalExpense = expense,
            installmentExpense = installmentExpense,
            totalBudgetCap = totalCap,
            remainingBudget = remaining,
            daysRemaining = daysRemaining,
            dailySafeAllowance = dailySafe,
            envelopes = envelopes
        )
    }

    fun buildDailySeries(
        allTransactions: List<TransactionRecord>,
        anchorDate: LocalDate,
        days: Int = 7,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<ChartPoint> {
        val start = anchorDate.minusDays((days - 1).toLong())
        return (0 until days).map { offset ->
            val d = start.plusDays(offset.toLong())
            var inc = 0L
            var exp = 0L
            for (tx in allTransactions) {
                if (toLocalDate(tx.occurredAtMillis, zoneId) == d) {
                    if (tx.type == TxType.INCOME) inc += tx.amount
                    else if (tx.type == TxType.EXPENSE) exp += tx.amount
                }
            }
            val m = shortMonths[d.monthValue - 1]
            ChartPoint(
                shortLabel = d.dayOfMonth.toString(),
                fullLabel = "${d.dayOfMonth} $m ${d.year}",
                income = inc,
                expense = exp
            )
        }
    }

    fun buildCycleSeries(
        allTransactions: List<TransactionRecord>,
        referenceDate: LocalDate,
        cycleStartDay: Int,
        count: Int = 6,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<ChartPoint> {
        return (-(count - 1)..0).map { offset ->
            val cycle = computeCyclePeriod(referenceDate, cycleStartDay, offset)
            var inc = 0L
            var exp = 0L
            for (tx in allTransactions) {
                val d = toLocalDate(tx.occurredAtMillis, zoneId)
                if (!d.isBefore(cycle.startDate) && !d.isAfter(cycle.endDate)) {
                    if (tx.type == TxType.INCOME) inc += tx.amount
                    else if (tx.type == TxType.EXPENSE) exp += tx.amount
                }
            }
            val shortM = shortMonths[cycle.startDate.monthValue - 1]
            ChartPoint(
                shortLabel = shortM,
                fullLabel = cycle.rangeLabel,
                income = inc,
                expense = exp
            )
        }
    }

    fun buildCsvReport(
        transactions: List<TransactionRecord>,
        accountsById: Map<String, Account>,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val sb = StringBuilder()
        sb.append("tanggal,waktu,jenis,kategori,rekening,keterangan,nominal\n")
        for (tx in transactions) {
            val dt = Instant.ofEpochMilli(tx.occurredAtMillis).atZone(zoneId)
            val dateStr = dt.toLocalDate().toString()
            val timeStr = dt.toLocalTime().format(timeFormatter)
            val accName = accountsById[tx.accountId]?.name ?: tx.accountId
            val targetName = tx.toAccountId?.let { accountsById[it]?.name ?: it }
            val accountCol = if (targetName != null) "$accName -> $targetName" else accName
            val safeNote = tx.title.replace("\"", "\"\"")
            val safeCat = tx.categoryName.replace("\"", "\"\"")
            val signed = when (tx.type) {
                TxType.EXPENSE -> -tx.amount
                TxType.INCOME -> tx.amount
                TxType.TRANSFER -> tx.amount
            }
            sb.append("$dateStr,$timeStr,${tx.type.name},\"$safeCat\",\"$accountCol\",\"$safeNote\",$signed\n")
        }
        return sb.toString()
    }

    fun epochMillisFor(date: LocalDate, hour: Int, minute: Int, zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return date.atTime(LocalTime.of(hour, minute)).atZone(zoneId).toInstant().toEpochMilli()
    }

    /**
     * Net cashflow for a grouped list of transactions (Income - Expense; Transfers excluded).
     */
    fun computeDayNetTotal(transactions: List<TransactionRecord>): Long {
        var net = 0L
        for (tx in transactions) {
            when (tx.type) {
                TxType.INCOME -> net += tx.amount
                TxType.EXPENSE -> net -= tx.amount
                TxType.TRANSFER -> Unit
            }
        }
        return net
    }

    /**
     * Percentage of income retained (saved) in a cycle; returns null when totalIncome <= 0.
     */
    fun computeSavingsRatePercent(totalIncome: Long, totalExpense: Long): Int? {
        if (totalIncome <= 0L) return null
        val saved = totalIncome - totalExpense
        return ((saved * 100.0) / totalIncome.toDouble()).toInt().coerceIn(-999, 100)
    }

    /**
     * Average daily expense across elapsed days in [cycle] up to [today] (at least 1 day).
     */
    fun computeDailyAverageExpense(
        totalExpense: Long,
        cycle: CyclePeriod,
        today: LocalDate
    ): Long {
        if (totalExpense <= 0L) return 0L
        val effectiveEnd = when {
            today.isBefore(cycle.startDate) -> cycle.startDate
            today.isAfter(cycle.endDate) -> cycle.endDate
            else -> today
        }
        val elapsedDays = (ChronoUnit.DAYS.between(cycle.startDate, effectiveEnd) + 1L).coerceAtLeast(1L)
        return totalExpense / elapsedDays
    }

    /**
     * Determines whether a cashflow chart series has an extreme outlier (e.g., payday vs daily coffee)
     * where proportional square-root scaling improves readability.
     */
    fun shouldUseProportionalChartScale(series: List<ChartPoint>): Boolean {
        val nonZero = series
            .flatMap { listOf(it.income, it.expense) }
            .filter { it > 0L }
            .sorted()
        if (nonZero.size < 2) return false
        val maxVal = nonZero.last()
        val median = nonZero[nonZero.size / 2].coerceAtLeast(1L)
        return maxVal >= median * 8L
    }

    /**
     * Computes normalized bar height ratio in [0f, 1f], supporting optional square-root compression
     * for skewed series so smaller daily bars remain legible alongside large inflows.
     */
    fun computeScaledChartHeightRatio(
        value: Long,
        maxValue: Long,
        useProportionalScale: Boolean
    ): Float {
        if (value <= 0L || maxValue <= 0L) return 0f
        val linear = (value.toDouble() / maxValue.toDouble()).coerceIn(0.0, 1.0)
        return if (useProportionalScale) {
            kotlin.math.sqrt(linear).toFloat()
        } else {
            linear.toFloat()
        }
    }
}
