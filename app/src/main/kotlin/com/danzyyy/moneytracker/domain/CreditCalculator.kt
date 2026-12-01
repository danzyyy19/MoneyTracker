package com.danzyyy.moneytracker.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.min
import kotlin.math.roundToLong

object CreditCalculator {

    private val shortMonths = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agt", "Sep", "Okt", "Nov", "Des"
    )

    fun parseYearMonth(ym: String): YearMonth {
        return runCatching { YearMonth.parse(ym.trim()) }.getOrElse { YearMonth.now() }
    }

    fun formatYearMonthLabel(ym: String): String {
        val parsed = parseYearMonth(ym)
        return "${shortMonths[parsed.monthValue - 1]} ${parsed.year}"
    }

    fun formatShortDate(date: LocalDate): String {
        return "${date.dayOfMonth} ${shortMonths[date.monthValue - 1]}"
    }

    fun computeInstallmentForMonth(
        plan: CreditPlan,
        targetYm: YearMonth
    ): PlanInstallmentDue? {
        val startYm = parseYearMonth(plan.startYearMonth)
        val safeTenor = plan.tenorMonths.coerceIn(1, 120)
        val monthIdx = ChronoUnit.MONTHS.between(startYm, targetYm).toInt()
        if (monthIdx < 0 || monthIdx >= safeTenor) return null

        val basePrincipal = plan.principalAmount / safeTenor
        val principalRemainder = plan.principalAmount % safeTenor
        val principalPart = if (monthIdx == 0) basePrincipal + principalRemainder else basePrincipal

        val interestPart = if (plan.interestRateMonthlyPct <= 0.0) {
            0L
        } else {
            (plan.principalAmount.toDouble() * (plan.interestRateMonthlyPct / 100.0)).roundToLong()
        }

        val adminPart = when (plan.adminFeeMode) {
            AdminFeeMode.FIRST_BILL -> if (monthIdx == 0) plan.adminFee.coerceAtLeast(0L) else 0L
            AdminFeeMode.SPLIT_MONTHLY -> {
                val baseAdmin = plan.adminFee.coerceAtLeast(0L) / safeTenor
                val remAdmin = plan.adminFee.coerceAtLeast(0L) % safeTenor
                if (monthIdx == 0) baseAdmin + remAdmin else baseAdmin
            }
            AdminFeeMode.DEDUCT_DISBURSEMENT -> 0L
        }

        return PlanInstallmentDue(
            plan = plan,
            installmentNumber = monthIdx + 1,
            tenorMonths = safeTenor,
            principalPart = principalPart,
            interestPart = interestPart,
            adminPart = adminPart
        )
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
            val safeTenor = plan.tenorMonths.coerceIn(1, 120)
            var rem = 0L
            for (i in 0 until safeTenor) {
                val m = startYm.plusMonths(i.toLong())
                if (m.isAfter(targetYm)) {
                    rem += computeInstallmentForMonth(plan, m)?.principalPart ?: 0L
                }
            }
            rem
        }
        val usedLimit = (futurePrincipal + finalClosing).coerceAtLeast(0L)

        val safeStmtDay = min(facility.statementDay.coerceIn(1, 28), targetYm.lengthOfMonth())
        val statementDate = targetYm.atDay(safeStmtDay)
        val dueDate = statementDate.plusDays(facility.dueDaysAfterStatement.coerceIn(1, 60).toLong())

        return FacilityStatement(
            facility = facility,
            cycleYearMonth = targetYm.toString(),
            statementDate = statementDate,
            dueDate = dueDate,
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
        val safeTenor = plan.tenorMonths.coerceIn(1, 120)
        var total = 0L
        for (i in 0 until safeTenor) {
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
        val safeTenor = plan.tenorMonths.coerceIn(1, 120)
        val endYm = startYm.plusMonths((safeTenor - 1).toLong())
        val monthIdx = ChronoUnit.MONTHS.between(startYm, viewedYm).toInt()
        val isCompleted = viewedYm.isAfter(endYm) || (viewedYm == endYm && facilitySettledForViewedMonth)
        val isUpcoming = viewedYm.isBefore(startYm)

        val remainingCount = when {
            isCompleted -> 0
            isUpcoming -> safeTenor
            facilitySettledForViewedMonth -> (safeTenor - monthIdx - 1).coerceAtLeast(0)
            else -> (safeTenor - monthIdx).coerceAtLeast(0)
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
        val (firstBill, nextBill) = previewMonthlyInstallment(
            principalAmount = plan.principalAmount,
            tenorMonths = safeTenor,
            interestRateMonthlyPct = plan.interestRateMonthlyPct,
            adminFee = plan.adminFee,
            adminFeeMode = plan.adminFeeMode
        )
        val currentBill = computeInstallmentForMonth(plan, viewedYm)?.totalDue
            ?: if (isUpcoming) firstBill else nextBill

        return PlanProgressInfo(
            plan = plan,
            startYearMonth = startYm,
            endYearMonth = endYm,
            currentInstallmentIndex = (monthIdx + 1).coerceIn(0, safeTenor),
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
        targetYearMonth: String
    ): List<PersonCreditSummary> {
        if (plans.isEmpty()) return emptyList()
        val targetYm = parseYearMonth(targetYearMonth)
        val stmtByFacility = statements.associateBy { it.facility.id }

        val grouped = LinkedHashMap<String, MutableList<CreditPlan>>()
        for (plan in plans) {
            val key = plan.ownerDisplayLabel
            grouped.getOrPut(key) { mutableListOf() }.add(plan)
        }

        return grouped.entries.map { (owner, ownerPlans) ->
            var currentDue = 0L
            var totalRemaining = 0L
            var activeCount = 0
            for (plan in ownerPlans) {
                val monthDue = computeInstallmentForMonth(plan, targetYm)?.totalDue ?: 0L
                val facilitySettledForTargetMonth = (stmtByFacility[plan.facilityId]?.remainingToPay ?: 1L) <= 0L
                val planRem = computePlanRemainingObligation(
                    plan = plan,
                    fromYm = targetYm,
                    includeFromMonth = !facilitySettledForTargetMonth
                )
                currentDue += monthDue
                totalRemaining += planRem
                if (monthDue > 0L || planRem > 0L) activeCount++
            }
            val isPersonal = ownerPlans.all { it.ownerDisplayLabel == "Saya" }
            PersonCreditSummary(
                personName = owner,
                isPersonal = isPersonal,
                activePlanCount = if (activeCount > 0) activeCount else ownerPlans.size,
                currentMonthDue = currentDue,
                totalRemainingObligation = totalRemaining
            )
        }.sortedWith(compareBy<PersonCreditSummary> { !it.isPersonal }.thenBy { it.personName.lowercase() })
    }
}
