package com.danzyyy.moneytracker.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * Siklus Tagihan Kartu yang dihitung berdasarkan tanggal cetak (statementDay)
 * dan tenggat jatuh tempo (dueDaysAfterStatement) masing-masing kartu/PayLater.
 */
data class CardBillingCycle(
    val cycleYearMonth: YearMonth,
    val cycleStartDate: LocalDate,
    val statementDate: LocalDate,
    val dueDate: LocalDate,
    val rangeLabel: String,
    val monthLabel: String
) {
    val cycleYearMonthKey: String get() = cycleYearMonth.toString()
}

/**
 * Satu sumber kebenaran untuk seluruh perhitungan periode di semua tab:
 * 1. Periode Anggaran (berdasarkan tanggal gajian / cycleStartDay, mis. 28 Nov–27 Des).
 * 2. Siklus Tagihan Kartu (berdasarkan tanggal cetak tiap kartu/PayLater).
 */
object PeriodResolver {

    private val shortMonths = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agt", "Sep", "Okt", "Nov", "Des"
    )

    private val longMonths = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    fun shortMonthName(monthValue: Int): String = shortMonths[(monthValue - 1).coerceIn(0, 11)]

    fun longMonthName(monthValue: Int): String = longMonths[(monthValue - 1).coerceIn(0, 11)]

    /**
     * Menghitung Periode Anggaran dengan offset relatif terhadap periode yang memuat [today].
     * Default (offset = 0) SELALU memuat [today].
     * Label utama (titleLabel & rangeLabel) berupa rentang tanggal (mis. "28 Nov–27 Des").
     */
    fun resolveBudgetPeriod(
        today: LocalDate,
        cycleStartDay: Int,
        monthOffset: Int = 0
    ): CyclePeriod {
        val safeStart = cycleStartDay.coerceIn(1, 28)
        if (safeStart == 1) {
            val targetMonth = YearMonth.from(today).plusMonths(monthOffset.toLong())
            val start = targetMonth.atDay(1)
            val end = targetMonth.atEndOfMonth()
            val mName = shortMonthName(targetMonth.monthValue)
            val range = "1–${end.dayOfMonth} $mName"
            val title = if (targetMonth.year != today.year) {
                "$range ${targetMonth.year}"
            } else {
                range
            }
            return CyclePeriod(
                monthOffset = monthOffset,
                titleLabel = title,
                rangeLabel = range,
                startDate = start,
                endDate = end
            )
        }

        val currentCycleAnchor = budgetAnchorYearMonth(today, safeStart)
        val targetStartMonth = currentCycleAnchor.plusMonths(monthOffset.toLong())
        val start = targetStartMonth.atDay(minOf(safeStart, targetStartMonth.lengthOfMonth()))
        val nextMonth = targetStartMonth.plusMonths(1)
        val end = nextMonth.atDay(minOf(safeStart, nextMonth.lengthOfMonth())).minusDays(1)

        val startM = shortMonthName(start.monthValue)
        val endM = shortMonthName(end.monthValue)
        val range = "${start.dayOfMonth} $startM–${end.dayOfMonth} $endM"
        val title = when {
            start.year != end.year -> "${start.dayOfMonth} $startM ${start.year}–${end.dayOfMonth} $endM ${end.year}"
            end.year != today.year -> "$range ${end.year}"
            else -> range
        }

        return CyclePeriod(
            monthOffset = monthOffset,
            titleLabel = title,
            rangeLabel = range,
            startDate = start,
            endDate = end
        )
    }

    /**
     * Bulan awal (anchor) dari Periode Anggaran yang memuat [date].
     */
    fun budgetAnchorYearMonth(date: LocalDate, cycleStartDay: Int): YearMonth {
        val safeStart = cycleStartDay.coerceIn(1, 28)
        return if (safeStart == 1 || date.dayOfMonth >= safeStart) {
            YearMonth.from(date)
        } else {
            YearMonth.from(date).minusMonths(1)
        }
    }

    /**
     * Bulan kalender representatif untuk ditampilkan di pemilih bulan (mis. 28 Nov–27 Des -> Des 2026).
     */
    fun representativeMonth(period: CyclePeriod): YearMonth {
        val midDate = period.startDate.plusDays(ChronoUnit.DAYS.between(period.startDate, period.endDate) / 2L)
        return YearMonth.from(midDate)
    }

    /**
     * Menghitung offset Periode Anggaran yang memuat tepat [targetDate].
     */
    fun budgetOffsetForDate(
        today: LocalDate,
        cycleStartDay: Int,
        targetDate: LocalDate
    ): Int {
        val anchor = budgetAnchorYearMonth(today, cycleStartDay)
        val targetAnchor = budgetAnchorYearMonth(targetDate, cycleStartDay)
        return ChronoUnit.MONTHS.between(anchor, targetAnchor).toInt()
    }

    /**
     * Menghitung offset Periode Anggaran saat pengguna memilih bulan kalender [selectedMonth]
     * (tanpa tanggal spesifik).
     *
     * Memetakan ke periode anggaran yang mencakup pertengahan bulan (tgl 15) dari [selectedMonth],
     * sehingga memilih "Des 2026" pada gajian tgl 28 menghasilkan 28 Nov–27 Des (offset 0 saat hari ini 2 Des),
     * bukan melompat ke 28 Des–27 Jan.
     */
    fun budgetOffsetForMonthSelection(
        today: LocalDate,
        cycleStartDay: Int,
        selectedMonth: YearMonth
    ): Int {
        val safeStart = cycleStartDay.coerceIn(1, 28)
        if (safeStart == 1) {
            return ChronoUnit.MONTHS.between(YearMonth.from(today), selectedMonth).toInt()
        }
        val midDay = selectedMonth.atDay(15)
        return budgetOffsetForDate(today, safeStart, midDay)
    }

    /**
     * Bulan tagihan kartu tempat suatu tanggal transaksi/pembelian jatuh berdasarkan tanggal cetak (cut-off).
     * Aturan standar kartu kredit bank Indonesia:
     * - Jika tanggal transaksi <= tanggal cetak -> masuk tagihan bulan berjalan.
     * - Jika tanggal transaksi > tanggal cetak -> masuk tagihan bulan berikutnya.
     */
    fun resolveStatementYearMonthForDate(
        statementDay: Int,
        transactionDate: LocalDate
    ): YearMonth {
        val safeDay = statementDay.coerceIn(1, 28)
        val ym = YearMonth.from(transactionDate)
        val cutOffDay = minOf(safeDay, ym.lengthOfMonth())
        return if (transactionDate.dayOfMonth <= cutOffDay) ym else ym.plusMonths(1)
    }

    /**
     * Memetakan tanggal transaksi/beli ke siklus tagihan penuh milik [facility].
     */
    fun resolveBillingCycleForTransactionDate(
        facility: CreditFacility,
        transactionDate: LocalDate
    ): CardBillingCycle {
        val ym = resolveStatementYearMonthForDate(facility.statementDay, transactionDate)
        return resolveCardBillingCycle(facility, ym)
    }

    /**
     * Menghitung Siklus Tagihan Kartu untuk [facility] pada bulan cetak [targetYm].
     */
    fun resolveCardBillingCycle(
        facility: CreditFacility,
        targetYm: YearMonth
    ): CardBillingCycle {
        val safeStmtDay = minOf(facility.statementDay.coerceIn(1, 28), targetYm.lengthOfMonth())
        val statementDate = targetYm.atDay(safeStmtDay)
        val prevYm = targetYm.minusMonths(1)
        val prevStmtDay = minOf(facility.statementDay.coerceIn(1, 28), prevYm.lengthOfMonth())
        val cycleStartDate = prevYm.atDay(prevStmtDay).plusDays(1)
        val dueDate = statementDate.plusDays(facility.dueDaysAfterStatement.coerceIn(1, 60).toLong())

        val startM = shortMonthName(cycleStartDate.monthValue)
        val endM = shortMonthName(statementDate.monthValue)
        val rangeLabel = "${cycleStartDate.dayOfMonth} $startM–${statementDate.dayOfMonth} $endM"
        val monthLabel = "${shortMonthName(targetYm.monthValue)} ${targetYm.year}"

        return CardBillingCycle(
            cycleYearMonth = targetYm,
            cycleStartDate = cycleStartDate,
            statementDate = statementDate,
            dueDate = dueDate,
            rangeLabel = rangeLabel,
            monthLabel = monthLabel
        )
    }

    /**
     * Bulan siklus tagihan kartu default yang aktif hari ini.
     */
    fun currentCardBillingMonth(today: LocalDate = LocalDate.now()): YearMonth = YearMonth.from(today)

    /**
     * Menghitung offset bulan tagihan kartu dari bulan berjalan [today] ke [targetYm].
     */
    fun cardBillingOffsetForMonth(today: LocalDate, targetYm: YearMonth): Int {
        return ChronoUnit.MONTHS.between(YearMonth.from(today), targetYm).toInt()
    }
}
