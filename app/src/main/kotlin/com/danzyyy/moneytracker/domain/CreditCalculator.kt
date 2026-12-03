package com.danzyyy.moneytracker.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.roundToLong

object CreditCalculator {

    private val shortMonths = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agt", "Sep", "Okt", "Nov", "Des"
    )

    private val longMonths = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    fun parseYearMonth(ym: String): YearMonth {
        return runCatching { YearMonth.parse(ym.trim()) }.getOrElse { YearMonth.now() }
    }

    fun formatYearMonthLabel(ym: String): String {
        val parsed = parseYearMonth(ym)
        return "${shortMonths[parsed.monthValue - 1]} ${parsed.year}"
    }

    fun formatLongYearMonthLabel(ym: String): String {
        val parsed = parseYearMonth(ym)
        return "${longMonths[parsed.monthValue - 1]} ${parsed.year}"
    }

    fun formatLongDate(date: LocalDate): String {
        return "${date.dayOfMonth} ${longMonths[date.monthValue - 1]} ${date.year}"
    }

    fun formatShortDate(date: LocalDate): String {
        return "${date.dayOfMonth} ${shortMonths[date.monthValue - 1]}"
    }

    fun computeInstallmentForMonth(
        plan: CreditPlan,
        targetYm: YearMonth
    ): PlanInstallmentDue? {
        val startYm = parseYearMonth(plan.startYearMonth)
        val safeTenor = plan.effectiveTenorMonths
        val startInstallment = plan.startingInstallmentNumber.coerceIn(1, safeTenor)
        val scheduledCount = (safeTenor - startInstallment + 1).coerceAtLeast(1)
        val monthIdx = ChronoUnit.MONTHS.between(startYm, targetYm).toInt()
        if (monthIdx < 0 || monthIdx >= scheduledCount) return null

        val basePrincipal = plan.principalAmount / scheduledCount
        val principalRemainder = plan.principalAmount % scheduledCount
        val principalPart = if (monthIdx == 0) basePrincipal + principalRemainder else basePrincipal

        val interestPart = when {
            plan.kind == CreditPlanKind.BELANJA_RETAIL -> 0L
            plan.fixedMonthlyAmount > 0L -> (plan.fixedMonthlyAmount - principalPart).coerceAtLeast(0L)
            plan.isPreExisting || plan.interestRateMonthlyPct <= 0.0 -> 0L
            else -> (plan.principalAmount.toDouble() * (plan.interestRateMonthlyPct / 100.0)).roundToLong()
        }

        val adminPart = if (plan.isPreExisting || plan.kind == CreditPlanKind.BELANJA_RETAIL) {
            0L
        } else {
            when (plan.adminFeeMode) {
                AdminFeeMode.FIRST_BILL -> if (monthIdx == 0) plan.adminFee.coerceAtLeast(0L) else 0L
                AdminFeeMode.SPLIT_MONTHLY -> {
                    val baseAdmin = plan.adminFee.coerceAtLeast(0L) / scheduledCount
                    val remAdmin = plan.adminFee.coerceAtLeast(0L) % scheduledCount
                    if (monthIdx == 0) baseAdmin + remAdmin else baseAdmin
                }
                AdminFeeMode.DEDUCT_DISBURSEMENT -> 0L
            }
        }

        return PlanInstallmentDue(
            plan = plan,
            installmentNumber = startInstallment + monthIdx,
            tenorMonths = safeTenor,
            principalPart = principalPart,
            interestPart = interestPart,
            adminPart = adminPart
        )
    }

    /**
     * Menghitung persentase bunga flat per bulan (%) otomatis dari nominal angsuran per bulan yang diketahui.
     * Contoh: Pokok Rp 2.000.000, Tenor 6 bln, Angsuran Rp 412.365 -> 3.95 (% per bulan).
     */
    fun calculateMonthlyInterestPctFromInstallment(
        principalAmount: Long,
        tenorMonths: Int,
        monthlyInstallment: Long
    ): Double {
        if (principalAmount <= 0L || tenorMonths !in 1..120 || monthlyInstallment <= 0L) return 0.0
        val principalPerMonth = principalAmount.toDouble() / tenorMonths.toDouble()
        val interestPerMonth = (monthlyInstallment.toDouble() - principalPerMonth).coerceAtLeast(0.0)
        val rawPct = (interestPerMonth / principalAmount.toDouble()) * 100.0
        return (rawPct * 100.0).roundToLong() / 100.0
    }

    /**
     * Membangun jadwal lengkap ke-1 sampai ke-N untuk layar Detail Cicilan.
     */
    fun buildPlanScheduleRows(
        plan: CreditPlan,
        facility: CreditFacility?,
        viewedYm: YearMonth,
        facilitySettledForViewedMonth: Boolean = false
    ): List<CreditPlanScheduleRow> {
        val safeTenor = plan.effectiveTenorMonths
        val startInstallment = plan.startingInstallmentNumber.coerceIn(1, safeTenor)
        val startYm = parseYearMonth(plan.startYearMonth)
        val rows = ArrayList<CreditPlanScheduleRow>(safeTenor)

        for (instNum in 1..safeTenor) {
            val offsetFromStart = instNum - startInstallment
            val monthYm = startYm.plusMonths(offsetFromStart.toLong())
            val dueDate = facility?.let { PeriodResolver.resolveCardBillingCycle(it, monthYm).dueDate }
            if (instNum < startInstallment) {
                val estAmt = if (plan.fixedMonthlyAmount > 0L) {
                    plan.fixedMonthlyAmount
                } else {
                    computeInstallmentForMonth(plan, startYm)?.totalDue ?: 0L
                }
                rows.add(
                    CreditPlanScheduleRow(
                        installmentNumber = instNum,
                        tenorMonths = safeTenor,
                        yearMonth = monthYm,
                        dueDate = dueDate,
                        principalPart = estAmt,
                        interestPart = 0L,
                        adminPart = 0L,
                        totalDue = estAmt,
                        status = CreditPlanScheduleStatus.PAID_PRE_APP
                    )
                )
            } else {
                val due = computeInstallmentForMonth(plan, monthYm)
                val status = when {
                    monthYm.isBefore(viewedYm) -> CreditPlanScheduleStatus.PAID_THIS_CYCLE
                    monthYm == viewedYm && facilitySettledForViewedMonth -> CreditPlanScheduleStatus.PAID_THIS_CYCLE
                    monthYm == viewedYm -> CreditPlanScheduleStatus.DUE_CURRENT
                    else -> CreditPlanScheduleStatus.UPCOMING
                }
                rows.add(
                    CreditPlanScheduleRow(
                        installmentNumber = instNum,
                        tenorMonths = safeTenor,
                        yearMonth = monthYm,
                        dueDate = dueDate,
                        principalPart = due?.principalPart ?: 0L,
                        interestPart = due?.interestPart ?: 0L,
                        adminPart = due?.adminPart ?: 0L,
                        totalDue = due?.totalDue ?: 0L,
                        status = status
                    )
                )
            }
        }
        return rows
    }

    /**
     * Ringkasan pratinjau 2 baris untuk mode cicilan "Sudah berjalan" (Fase 4).
     */
    fun buildPreExistingPreviewLines(
        monthlyInstallment: Long,
        tenorMonths: Int,
        startingInstallmentNumber: Int,
        currencySymbol: String = "Rp"
    ): Pair<String, String>? {
        if (monthlyInstallment <= 0L || tenorMonths !in 1..120 || startingInstallmentNumber !in 1..tenorMonths) {
            return null
        }
        val remainingCount = tenorMonths - startingInstallmentNumber + 1
        val remainingTotal = monthlyInstallment * remainingCount
        val line1 = if (startingInstallmentNumber == tenorMonths) {
            "Cicilan ke-$tenorMonths (terakhir) · 1x lagi"
        } else {
            "Cicilan ke-$startingInstallmentNumber sampai ke-$tenorMonths · ${remainingCount}x lagi"
        }
        val line2 = "Sisa total ${MoneyCalculator.formatMoney(remainingTotal, currencySymbol)}"
        return line1 to line2
    }

    fun previewMonthlyInstallment(
        principalAmount: Long,
        tenorMonths: Int,
        interestRateMonthlyPct: Double,
        adminFee: Long,
        adminFeeMode: AdminFeeMode
    ): Pair<Long, Long> {
        if (principalAmount <= 0L || tenorMonths <= 0) return 0L to 0L
        val dummy = CreditPlan(
            id = "preview",
            facilityId = "preview",
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "Preview",
            principalAmount = principalAmount,
            tenorMonths = tenorMonths,
            interestRateMonthlyPct = interestRateMonthlyPct,
            adminFee = adminFee,
            adminFeeMode = adminFeeMode,
            startYearMonth = "2026-01",
            createdAtMillis = 0L
        )
        val firstMonth = computeInstallmentForMonth(dummy, YearMonth.of(2026, 1))?.totalDue ?: 0L
        val nextMonth = if (tenorMonths > 1) {
            computeInstallmentForMonth(dummy, YearMonth.of(2026, 2))?.totalDue ?: firstMonth
        } else {
            firstMonth
        }
        return firstMonth to nextMonth
    }

    fun buildStatementForFacility(
        facility: CreditFacility,
        allPlans: List<CreditPlan>,
        allPayments: List<CreditPaymentRecord>,
        targetYearMonth: String
    ): FacilityStatement {
        val targetYm = parseYearMonth(targetYearMonth)
        val cardPlans = allPlans.filter { it.facilityId == facility.id }
        val cardPayments = allPayments.filter { it.facilityId == facility.id }

        val earliestYm = buildList {
            add(targetYm)
            cardPlans.forEach { add(parseYearMonth(it.startYearMonth)) }
            cardPayments.forEach { add(parseYearMonth(it.cycleYearMonth)) }
        }.minOrNull() ?: targetYm

        var runningCarry = facility.initialCarryBalance
        var cursor = earliestYm

        var finalDues: List<PlanInstallmentDue> = emptyList()
        var finalPrevCarry = runningCarry
        var finalInstallmentsSubtotal = 0L
        var finalStatementFee = 0L
        var finalGrossBill = 0L
        var finalPaid = 0L
        var finalClosing = runningCarry

        while (!cursor.isAfter(targetYm)) {
            val ymKey = cursor.toString()
            val prevCarryThisMonth = runningCarry
            val dues = cardPlans.mapNotNull { computeInstallmentForMonth(it, cursor) }
            val installmentsSum = dues.sumOf { it.totalDue }
            val feeThisMonth = if ((dues.isNotEmpty() || prevCarryThisMonth > 0L) && facility.monthlyFee > 0L) {
                facility.monthlyFee
            } else {
                0L
            }
            val gross = prevCarryThisMonth + installmentsSum + feeThisMonth
            val paid = cardPayments.filter { it.cycleYearMonth == ymKey }.sumOf { it.amount }
            val closing = gross - paid

            if (cursor == targetYm) {
                finalDues = dues
                finalPrevCarry = prevCarryThisMonth
                finalInstallmentsSubtotal = installmentsSum
                finalStatementFee = feeThisMonth
                finalGrossBill = gross
                finalPaid = paid
                finalClosing = closing
            }

            runningCarry = closing
            cursor = cursor.plusMonths(1)
        }

        // Remaining unbilled future principal + unpaid current balance for credit limit usage
        val futurePrincipal = cardPlans.sumOf { plan ->
            val startYm = parseYearMonth(plan.startYearMonth)
            val scheduledCount = plan.scheduledInstallmentCount
            var rem = 0L
            for (i in 0 until scheduledCount) {
                val m = startYm.plusMonths(i.toLong())
                if (m.isAfter(targetYm)) {
                    rem += computeInstallmentForMonth(plan, m)?.principalPart ?: 0L
                }
            }
            rem
        }
        val usedLimit = (futurePrincipal + finalClosing).coerceAtLeast(0L)

        val billingCycle = PeriodResolver.resolveCardBillingCycle(facility, targetYm)

        return FacilityStatement(
            facility = facility,
            cycleYearMonth = billingCycle.cycleYearMonthKey,
            statementDate = billingCycle.statementDate,
            dueDate = billingCycle.dueDate,
            activeDues = finalDues,
            allFacilityPlans = cardPlans,
            previousCarry = finalPrevCarry,
            installmentsSubtotal = finalInstallmentsSubtotal,
            statementFee = finalStatementFee,
            grossBill = finalGrossBill,
            paidThisCycle = finalPaid,
            closingBalance = finalClosing,
            usedPrincipalLimit = usedLimit
        )
    }

    fun computePlanRemainingObligation(
        plan: CreditPlan,
        fromYm: YearMonth,
        includeFromMonth: Boolean
    ): Long {
        val startYm = parseYearMonth(plan.startYearMonth)
        val scheduledCount = plan.scheduledInstallmentCount
        var total = 0L
        for (i in 0 until scheduledCount) {
            val m = startYm.plusMonths(i.toLong())
            val include = if (includeFromMonth) !m.isBefore(fromYm) else m.isAfter(fromYm)
            if (include) {
                total += computeInstallmentForMonth(plan, m)?.totalDue ?: 0L
            }
        }
        return total
    }

    fun computePlanProgress(
        plan: CreditPlan,
        viewedYm: YearMonth,
        facilitySettledForViewedMonth: Boolean = false
    ): PlanProgressInfo {
        val startYm = parseYearMonth(plan.startYearMonth)
        val safeTenor = plan.effectiveTenorMonths
        val startInstallment = plan.startingInstallmentNumber.coerceIn(1, safeTenor)
        val scheduledCount = (safeTenor - startInstallment + 1).coerceAtLeast(1)
        val endYm = startYm.plusMonths((scheduledCount - 1).toLong())
        val monthIdx = ChronoUnit.MONTHS.between(startYm, viewedYm).toInt()
        val isCompleted = viewedYm.isAfter(endYm) || (viewedYm == endYm && facilitySettledForViewedMonth)
        val isUpcoming = viewedYm.isBefore(startYm)

        val remainingCount = when {
            isCompleted -> 0
            isUpcoming -> scheduledCount
            facilitySettledForViewedMonth -> (scheduledCount - monthIdx - 1).coerceAtLeast(0)
            else -> (scheduledCount - monthIdx).coerceAtLeast(0)
        }
        val remainingAmount = if (isCompleted) {
            0L
        } else {
            computePlanRemainingObligation(
                plan = plan,
                fromYm = viewedYm,
                includeFromMonth = !facilitySettledForViewedMonth
            )
        }
        val firstScheduledDue = computeInstallmentForMonth(plan, startYm)?.totalDue ?: 0L
        val currentBill = computeInstallmentForMonth(plan, viewedYm)?.totalDue
            ?: if (isUpcoming) firstScheduledDue else (computeInstallmentForMonth(plan, endYm)?.totalDue ?: firstScheduledDue)
        val currentInstallmentIdx = when {
            isUpcoming -> (startInstallment - 1).coerceAtLeast(0)
            isCompleted -> safeTenor
            else -> (startInstallment + monthIdx).coerceIn(1, safeTenor)
        }

        return PlanProgressInfo(
            plan = plan,
            startYearMonth = startYm,
            endYearMonth = endYm,
            currentInstallmentIndex = currentInstallmentIdx,
            totalTenorMonths = safeTenor,
            isCompleted = isCompleted,
            isUpcoming = isUpcoming,
            remainingInstallmentsCount = remainingCount,
            remainingTotalAmount = remainingAmount,
            nextInstallmentAmount = currentBill
        )
    }

    fun formatDueUrgencyBadge(dueDate: LocalDate, today: LocalDate, isSettled: Boolean): String {
        if (isSettled) return "Lunas"
        val days = ChronoUnit.DAYS.between(today, dueDate).toInt()
        return when {
            days < 0 -> "Lewat ${-days} hr"
            days == 0 -> "Tempo hari ini"
            days <= 7 -> "H-$days"
            else -> "Tempo ${formatShortDate(dueDate)}"
        }
    }

    fun computePersonCreditSummaries(
        plans: List<CreditPlan>,
        statements: List<FacilityStatement>,
        targetYearMonth: String,
        facilitiesById: Map<String, CreditFacility> = statements.associate { it.facility.id to it.facility },
        contacts: List<BillingContact> = emptyList(),
        paymentAccounts: List<Account> = emptyList(),
        issuerName: String = "MoneyTracker",
        today: LocalDate = LocalDate.now()
    ): List<PersonCreditSummary> {
        if (plans.isEmpty()) return emptyList()

        val ownerKeys = LinkedHashSet<String>()
        for (plan in plans) {
            ownerKeys.add(plan.ownerDisplayLabel)
        }

        return ownerKeys.map { owner ->
            val stmt = buildPersonBillingStatement(
                personFilter = owner,
                plans = plans,
                facilitiesById = facilitiesById,
                statements = statements,
                contacts = contacts,
                targetYearMonth = targetYearMonth,
                issuerName = issuerName,
                paymentAccounts = paymentAccounts,
                today = today
            )
            PersonCreditSummary(
                personName = owner,
                isPersonal = owner == "Saya",
                activePlanCount = stmt.activeCount,
                currentMonthDue = stmt.totalDueThisMonth,
                totalRemainingObligation = stmt.totalRemainingObligation
            )
        }.sortedWith(compareBy<PersonCreditSummary> { !it.isPersonal }.thenBy { it.personName.lowercase() })
    }

    fun buildPaymentInstructions(accounts: List<Account>): List<String> {
        return accounts
            .filter { it.kind == AccountKind.BANK || it.kind == AccountKind.EWALLET }
            .take(3)
            .map { acc ->
                val extra = acc.distinctHint
                if (extra != null) "${acc.name} · $extra" else acc.name
            }
    }

    fun buildPersonBillingStatement(
        personFilter: String,
        plans: List<CreditPlan>,
        facilitiesById: Map<String, CreditFacility>,
        statements: List<FacilityStatement>,
        contacts: List<BillingContact>,
        targetYearMonth: String,
        issuerName: String = "MoneyTracker",
        paymentAccounts: List<Account> = emptyList(),
        today: LocalDate = LocalDate.now()
    ): PersonBillingStatement {
        val targetYm = parseYearMonth(targetYearMonth)
        val stmtByFacility = statements.associateBy { it.facility.id }
        val isAll = personFilter.isBlank() || personFilter.equals("semua", ignoreCase = true)
        val displayPerson = if (isAll) "Semua Orang" else personFilter.trim()

        val filteredPlans = if (isAll) {
            plans
        } else {
            plans.filter { it.ownerDisplayLabel.equals(displayPerson, ignoreCase = true) }
        }

        val relevantDueDates = mutableListOf<LocalDate>()

        val items = filteredPlans.mapNotNull { plan ->
            val stmt = stmtByFacility[plan.facilityId]
            val settledThisMonth = stmt?.isSettledThisCycle ?: false
            val dueThisMonth = computeInstallmentForMonth(plan, targetYm)
            val progress = computePlanProgress(plan, targetYm, facilitySettledForViewedMonth = settledThisMonth)

            // Include plans that are due this month OR still have remaining obligation (or upcoming)
            if (dueThisMonth == null && progress.isCompleted) {
                return@mapNotNull null
            }

            if (dueThisMonth != null && stmt != null) {
                relevantDueDates.add(stmt.dueDate)
            }

            val facName = facilitiesById[plan.facilityId]?.name ?: "Kartu / PayLater"
            val dueDateLabel = stmt?.let { formatShortDate(it.dueDate) } ?: "-"

            PersonStatementLineItem(
                planId = plan.id,
                title = plan.title,
                kind = plan.kind,
                ownerName = plan.ownerDisplayLabel,
                facilityName = facName,
                dueDateLabel = dueDateLabel,
                installmentNumber = dueThisMonth?.installmentNumber ?: progress.currentInstallmentIndex,
                tenorMonths = progress.totalTenorMonths,
                currentMonthAmount = dueThisMonth?.totalDue ?: 0L,
                remainingInstallmentsCount = progress.remainingInstallmentsCount,
                remainingTotalAmount = progress.remainingTotalAmount,
                isSettledThisMonth = settledThisMonth && dueThisMonth != null,
                isUpcoming = progress.isUpcoming
            )
        }.sortedWith(
            compareByDescending<PersonStatementLineItem> { it.currentMonthAmount > 0L }
                .thenBy { it.ownerName.lowercase() }
                .thenByDescending { it.currentMonthAmount }
                .thenBy { it.title.lowercase() }
        )

        val totalDue = items.sumOf { it.currentMonthAmount }
        val totalPaid = items.filter { it.isSettledThisMonth }.sumOf { it.currentMonthAmount }
        val totalUnpaid = (totalDue - totalPaid).coerceAtLeast(0L)
        val totalRem = items.sumOf { it.remainingTotalAmount }

        val uniqueDueDates = relevantDueDates.distinct().sorted()
        val dueSummaryLine = when {
            uniqueDueDates.isEmpty() -> null
            uniqueDueDates.size == 1 -> "Jatuh tempo ${formatLongDate(uniqueDueDates.first())}"
            else -> "Jatuh tempo ${formatShortDate(uniqueDueDates.first())} – ${formatLongDate(uniqueDueDates.last())}"
        }

        val matchedContact = if (isAll) {
            null
        } else {
            contacts.firstOrNull { it.name.trim().equals(displayPerson, ignoreCase = true) }
        }

        val initials = displayPerson
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(3)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "ALL" }
        val ymCompact = "%04d%02d".format(targetYm.year, targetYm.monthValue)

        return PersonBillingStatement(
            filterKey = if (isAll) "semua" else displayPerson,
            personName = displayPerson,
            isAllPeople = isAll,
            contact = matchedContact,
            issuerName = issuerName.ifBlank { "MoneyTracker" },
            periodYearMonth = targetYm.toString(),
            periodLabel = formatLongYearMonthLabel(targetYm.toString()),
            generatedDateLabel = formatLongDate(today),
            statementRefNo = "MT-$ymCompact-$initials",
            items = items,
            totalDueThisMonth = totalDue,
            totalPaidThisMonth = totalPaid,
            totalUnpaidThisMonth = totalUnpaid,
            totalRemainingObligation = totalRem,
            dueDateSummaryLine = dueSummaryLine,
            paymentInstructions = buildPaymentInstructions(paymentAccounts)
        )
    }

    fun buildShareableStatementText(
        statement: PersonBillingStatement,
        currencySymbol: String
    ): String {
        val sb = StringBuilder()
        sb.append("*TAGIHAN CICILAN BULANAN — ${statement.periodLabel.uppercase()}*\n")
        sb.append("MoneyTracker • Ref: ${statement.statementRefNo}\n")
        sb.append("Atas Nama: *${statement.personName}*\n")
        statement.contact?.phone?.takeIf { it.isNotBlank() }?.let { sb.append("No. HP: $it\n") }
        statement.contact?.email?.takeIf { it.isNotBlank() }?.let { sb.append("Email: $it\n") }
        statement.dueDateSummaryLine?.let { sb.append("$it\n") }
        sb.append("--------------------------------\n")
        if (statement.items.isEmpty()) {
            sb.append("Tidak ada cicilan aktif pada bulan ini.\n")
        } else {
            statement.items.forEachIndexed { idx, item ->
                val ke = if (item.isUpcoming) "Belum mulai" else "Cicilan ke-${item.installmentNumber}/${item.tenorMonths}"
                val ownerPrefix = if (statement.isAllPeople) "[${item.ownerName}] " else ""
                val statusTag = if (item.isSettledThisMonth) " (Lunas)" else ""
                sb.append("${idx + 1}. $ownerPrefix${item.title}$statusTag\n")
                sb.append("   • $ke (${item.facilityName}, tempo ${item.dueDateLabel})\n")
                sb.append("   • Bulan ini: ${MoneyCalculator.formatMoney(item.currentMonthAmount, currencySymbol)}\n")
                sb.append("   • Sisa: ${item.remainingInstallmentsCount}x (${MoneyCalculator.formatMoney(item.remainingTotalAmount, currencySymbol)})\n")
            }
        }
        sb.append("--------------------------------\n")
        sb.append("Total Tagihan ${statement.periodLabel}: *${MoneyCalculator.formatMoney(statement.totalDueThisMonth, currencySymbol)}*\n")
        sb.append("Total Sisa s/d Lunas: *${MoneyCalculator.formatMoney(statement.totalRemainingObligation, currencySymbol)}*\n")
        if (statement.paymentInstructions.isNotEmpty()) {
            sb.append("\nCara bayar (transfer ke):\n")
            statement.paymentInstructions.forEach { line ->
                sb.append("• $line\n")
            }
        }
        sb.append("_Dibuat dengan MoneyTracker (${statement.generatedDateLabel})_")
        return sb.toString()
    }

    /**
     * Menemukan satu tagihan kartu kredit / PayLater terdekat yang masih memiliki sisa tagihan,
     * lengkap dengan hitung mundur dan tingkat urgensi bertahap (normal, <= 7 hari, <= 2 hari/terlambat).
     */
    fun findNearestUpcomingBill(
        statements: List<FacilityStatement>,
        today: LocalDate
    ): UpcomingBillSummary? {
        val unpaid = statements.filter { it.remainingToPay > 0L && !it.isSettledThisCycle }
        if (unpaid.isEmpty()) return null
        val nearest = unpaid.minBy { it.dueDate }
        val days = ChronoUnit.DAYS.between(today, nearest.dueDate)
        val dateText = formatShortDate(nearest.dueDate)
        val label = when {
            days < 0L -> "Jatuh tempo $dateText · Terlambat ${-days} hari"
            days == 0L -> "Jatuh tempo $dateText · Hari ini"
            else -> "Jatuh tempo $dateText · $days hari lagi"
        }
        val urgency = when {
            days <= 2L -> DueUrgency.CRITICAL
            days <= 7L -> DueUrgency.WARNING
            else -> DueUrgency.NORMAL
        }
        return UpcomingBillSummary(
            facilityId = nearest.facility.id,
            facilityName = nearest.facility.name,
            kind = nearest.facility.kind,
            dueDate = nearest.dueDate,
            amountDue = nearest.remainingToPay,
            daysRemaining = days,
            countdownLabel = label,
            urgency = urgency
        )
    }

    /**
     * 4 digit terakhir deterministik untuk tampilan kartu visual (bukan nomor asli / tanpa logo bank).
     */
    fun cardLastFourDigits(facility: CreditFacility): String {
        val explicitDigits = Regex("\\d{4}").find(facility.name)?.value
        if (explicitDigits != null) return explicitDigits
        val hash = kotlin.math.abs((facility.id + facility.name).hashCode())
        return (1000 + (hash % 9000)).toString()
    }
}
