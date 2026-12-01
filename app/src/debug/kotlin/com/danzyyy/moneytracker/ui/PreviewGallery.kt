package com.danzyyy.moneytracker.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.danzyyy.moneytracker.MoneyActions
import com.danzyyy.moneytracker.MoneyTrackerScaffold
import com.danzyyy.moneytracker.domain.Account
import com.danzyyy.moneytracker.domain.AccountKind
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.AppReleaseInfo
import com.danzyyy.moneytracker.domain.BillingContact
import com.danzyyy.moneytracker.domain.CategoryIconKey
import com.danzyyy.moneytracker.domain.CategoryItem
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPaymentRecord
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.DebtRecord
import com.danzyyy.moneytracker.domain.MainTab
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.RecurringBill
import com.danzyyy.moneytracker.domain.SavingsGoal
import com.danzyyy.moneytracker.domain.ThemePreference
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType
import com.danzyyy.moneytracker.ui.components.YearMonthDayPickerDialog
import com.danzyyy.moneytracker.ui.theme.MoneyTrackerTheme
import java.time.LocalDate
import java.time.ZoneId

private fun sampleGalleryState(
    tab: MainTab = MainTab.BERANDA,
    palette: AppPalette = AppPalette.ONYX,
    theme: ThemePreference = ThemePreference.LIGHT,
    overlay: OverlayNotification? = null
): MoneyTrackerUiState {
    val zone = ZoneId.of("Asia/Jakarta")
    val today = LocalDate.of(2026, 12, 1)
    val cycle = MoneyCalculator.computeCyclePeriod(today, 25, 0)

    val accounts = listOf(
        Account("acc_1", "BCA Utama", "BCA", "8821", AccountKind.BANK, 8_450_000L, 0),
        Account("acc_2", "Bank Mandiri", "Mandiri", "4821", AccountKind.BANK, 4_200_000L, 1),
        Account("acc_3", "GoPay", "GoPay", "0812-89", AccountKind.EWALLET, 685_000L, 2),
        Account("acc_4", "Kas Tunai", "Tunai", "Dompet", AccountKind.CASH, 350_000L, 3)
    )
    val cats = listOf(
        CategoryItem("cat_makan", "Makan & Minum", false, CategoryIconKey.MAKAN, 1_800_000L, 0),
        CategoryItem("cat_cicilan", "Cicilan & Kartu", false, CategoryIconKey.CICILAN, 2_500_000L, 1),
        CategoryItem("cat_transport", "Transportasi", false, CategoryIconKey.TRANSPORT, 700_000L, 2),
        CategoryItem("cat_tagihan", "Tagihan Rutin", false, CategoryIconKey.TAGIHAN, 950_000L, 3),
        CategoryItem("cat_gaji", "Gaji Bulanan", true, CategoryIconKey.GAJI, 0L, 4)
    )

    val facilities = listOf(
        CreditFacility(
            id = "fac_tokped",
            name = "Tokopedia Card",
            kind = CreditFacilityKind.CREDIT_CARD,
            creditLimit = 15_000_000L,
            statementDay = 18,
            dueDaysAfterStatement = 15,
            monthlyFee = 5_000L,
            feeLabel = "Biaya Materai",
            initialCarryBalance = 0L,
            sortOrder = 0
        ),
        CreditFacility(
            id = "fac_spay",
            name = "SPayLater",
            kind = CreditFacilityKind.PAYLATER,
            creditLimit = 6_000_000L,
            statementDay = 25,
            dueDaysAfterStatement = 10,
            monthlyFee = 0L,
            feeLabel = "Biaya Layanan",
            initialCarryBalance = -45_000L,
            sortOrder = 1
        )
    )

    val plans = listOf(
        CreditPlan(
            id = "plan_1",
            facilityId = "fac_tokped",
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "Monitor LG 27\" 4K (Tokopedia)",
            principalAmount = 4_800_000L,
            tenorMonths = 6,
            interestRateMonthlyPct = 0.0,
            adminFee = 25_000L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-10",
            createdAtMillis = 1L
        ),
        CreditPlan(
            id = "plan_2",
            facilityId = "fac_tokped",
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "Kursi Kerja Ergonomis",
            principalAmount = 2_400_000L,
            tenorMonths = 12,
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-11",
            createdAtMillis = 2L
        ),
        CreditPlan(
            id = "plan_3",
            facilityId = "fac_tokped",
            kind = CreditPlanKind.LOAN_ON_APP,
            title = "Tarik Dana Loan on App",
            principalAmount = 3_000_000L,
            tenorMonths = 6,
            interestRateMonthlyPct = 0.99,
            adminFee = 30_000L,
            adminFeeMode = AdminFeeMode.SPLIT_MONTHLY,
            startYearMonth = "2026-11",
            createdAtMillis = 3L
        ),
        CreditPlan(
            id = "plan_4",
            facilityId = "fac_spay",
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "SSD NVMe 2TB Shopee Mall",
            principalAmount = 1_800_000L,
            tenorMonths = 3,
            interestRateMonthlyPct = 1.5,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-11",
            createdAtMillis = 4L,
            responsiblePerson = "Suhendrik"
        ),
        CreditPlan(
            id = "plan_5",
            facilityId = "fac_tokped",
            kind = CreditPlanKind.CICILAN_BARANG,
            title = "Keyboard Mekanik Keychron",
            principalAmount = 1_500_000L,
            tenorMonths = 3,
            interestRateMonthlyPct = 0.0,
            adminFee = 0L,
            adminFeeMode = AdminFeeMode.FIRST_BILL,
            startYearMonth = "2026-07",
            createdAtMillis = 5L
        )
    )

    val payments = listOf(
        CreditPaymentRecord(1L, "fac_tokped", "2026-10", 830_000L, "acc_1", null, 1L),
        CreditPaymentRecord(2L, "fac_tokped", "2026-11", 1_539_700L, "acc_1", null, 2L),
        CreditPaymentRecord(3L, "fac_spay", "2026-11", 627_000L, "acc_2", null, 3L)
    )

    val statements = facilities.map { fac ->
        CreditCalculator.buildStatementForFacility(fac, plans, payments, "2026-12")
    }
    val personSummaries = CreditCalculator.computePersonCreditSummaries(plans, statements, "2026-12")

    val txs = listOf(
        TransactionRecord(1L, TxType.EXPENSE, 42_000L, "cat_makan", "Makan & Minum", CategoryIconKey.MAKAN, "acc_3", null, "Makan siang kantor", MoneyCalculator.epochMillisFor(today, 12, 35, zone)),
        TransactionRecord(2L, TxType.EXPENSE, 627_000L, "cat_cicilan", "Cicilan & Kartu", CategoryIconKey.CICILAN, "acc_2", null, "Bayar SPayLater", MoneyCalculator.epochMillisFor(today.minusDays(1), 19, 40, zone), isCreditPayment = true),
        TransactionRecord(3L, TxType.TRANSFER, 500_000L, "transfer", "Transfer", CategoryIconKey.TRANSFER, "acc_1", "acc_3", "Top up GoPay", MoneyCalculator.epochMillisFor(today.minusDays(1), 15, 10, zone)),
        TransactionRecord(4L, TxType.EXPENSE, 420_000L, "cat_tagihan", "Tagihan Rutin", CategoryIconKey.TAGIHAN, "acc_1", null, "Internet Fiber Rumah", MoneyCalculator.epochMillisFor(today.minusDays(2), 14, 0, zone)),
        TransactionRecord(5L, TxType.EXPENSE, 165_000L, "cat_transport", "Transportasi", CategoryIconKey.TRANSPORT, "acc_3", null, "BBM & Parkir", MoneyCalculator.epochMillisFor(today.minusDays(3), 18, 20, zone)),
        TransactionRecord(6L, TxType.INCOME, 11_500_000L, "cat_gaji", "Gaji Bulanan", CategoryIconKey.GAJI, "acc_1", null, "Gaji & Tunjangan", MoneyCalculator.epochMillisFor(today.minusDays(5), 8, 30, zone))
    )

    val stats = MoneyCalculator.computeCycleStats(txs, cats, cycle, today, zone)
    val chart = MoneyCalculator.buildDailySeries(txs, today, 7, zone)
    val grouped = txs.groupBy { MoneyCalculator.toLocalDate(it.occurredAtMillis, zone) }
        .entries
        .sortedByDescending { it.key }
        .map { (d, list) -> MoneyCalculator.formatDateGroupLabel(d, today) to list }

    val goals = listOf(
        SavingsGoal("goal_1", "Dana Darurat", 6_500_000L, 12_000_000L, "Target Q3"),
        SavingsGoal("goal_2", "Liburan Keluarga", 3_200_000L, 6_000_000L, "Des 2026")
    )
    val bills = listOf(
        RecurringBill("bill_1", "Listrik PLN Pascabayar", "Tgl 20", 380_000L, "acc_1", false),
        RecurringBill("bill_2", "Internet Fiber Rumah", "Tgl 15", 420_000L, "acc_1", true)
    )
    val debts = listOf(
        DebtRecord("debt_1", "Budi Santoso", "Pinjaman talangan", true, 600_000L, paidAmount = 250_000L, dueDateLabel = "25 Des", settled = false)
    )

    return MoneyTrackerUiState(
        isReady = true,
        activeTab = tab,
        displayName = "Buku Kas Utama",
        ledgerSubtitle = "Kas & Kartu Kredit",
        currencySymbol = "Rp",
        palette = palette,
        themePreference = theme,
        cycleStartDay = 25,
        accounts = accounts,
        categories = cats,
        activeCycle = cycle,
        currentCycleStats = stats,
        viewedCycleStats = stats,
        viewedCreditYearMonth = "2026-12",
        allTransactions = txs,
        filteredRiwayatGroups = grouped,
        chartSeries = chart,
        selectedChartIndex = 6,
        goals = goals,
        recurringBills = bills,
        debts = debts,
        facilities = facilities,
        creditPlans = plans,
        creditPayments = payments,
        currentFacilityStatements = statements,
        viewedFacilityStatements = statements,
        creditPersonSummaries = personSummaries,
        billingContacts = listOf(
            BillingContact("bc_1", "Suhendrik", "0812-8899-1122", "suhendrik@email.com", "Rekan kantor"),
            BillingContact("bc_2", "Eneng", "0857-4411-2233", "eneng@email.com", "Keluarga")
        ),
        overlayNotification = overlay,
        updateState = UpdateUiState(
            currentVersionName = "2.5.0",
            statusText = "Aplikasi sudah versi terbaru v2.5.0",
            availableRelease = AppReleaseInfo("v2.5.0", "MoneyTracker v2.5.0", "Filter dropdown, daftar kontak tagihan, ekspor tagihan bulanan PDF & Foto ala bank, ikon baru", "", "https://example.com/app.apk", "MoneyTracker.apk", 2_400_000L)
        )
    )
}

@Preview(showBackground = true, widthDp = 396, heightDp = 860)
@Composable
fun Gallery01BerandaAwal() {
    val today = LocalDate.of(2026, 12, 1)
    val cycle = MoneyCalculator.computeCyclePeriod(today, 1, 0)
    val stats = MoneyCalculator.computeCycleStats(emptyList(), emptyList(), cycle, today)
    MoneyTrackerTheme(palette = AppPalette.ONYX, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = MoneyTrackerUiState(
                isReady = true,
                activeCycle = cycle,
                currentCycleStats = stats,
                viewedCycleStats = stats
            ),
            actions = MoneyActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 960)
@Composable
fun Gallery02BerandaAktif() {
    val state = sampleGalleryState(
        tab = MainTab.BERANDA,
        palette = AppPalette.ONYX,
        theme = ThemePreference.LIGHT,
        overlay = OverlayNotification(
            id = 1L,
            kind = NotifyKind.SUCCESS,
            title = "Transaksi Tercatat",
            message = "Makan siang kantor (-Rp 42.000) berhasil disimpan."
        )
    )
    MoneyTrackerTheme(palette = AppPalette.ONYX, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = state,
            actions = MoneyActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 980)
@Composable
fun Gallery03CicilanKartu() {
    val state = sampleGalleryState(tab = MainTab.CICILAN, palette = AppPalette.ONYX, theme = ThemePreference.LIGHT)
    MoneyTrackerTheme(palette = AppPalette.ONYX, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = state,
            actions = MoneyActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 860)
@Composable
fun Gallery04Riwayat() {
    val state = sampleGalleryState(tab = MainTab.RIWAYAT, palette = AppPalette.ZAMRUD, theme = ThemePreference.LIGHT)
    MoneyTrackerTheme(palette = AppPalette.ZAMRUD, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = state,
            actions = MoneyActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 920)
@Composable
fun Gallery05Analisis() {
    val state = sampleGalleryState(tab = MainTab.ANALISIS, palette = AppPalette.MARUN, theme = ThemePreference.LIGHT)
    MoneyTrackerTheme(palette = AppPalette.MARUN, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = state,
            actions = MoneyActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 1040)
@Composable
fun Gallery06Akun() {
    val state = sampleGalleryState(tab = MainTab.AKUN, palette = AppPalette.ONYX, theme = ThemePreference.LIGHT)
    MoneyTrackerTheme(palette = AppPalette.ONYX, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = state,
            actions = MoneyActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 980)
@Composable
fun Gallery07TemaGelapKopi() {
    val state = sampleGalleryState(tab = MainTab.CICILAN, palette = AppPalette.ESPRESSO, theme = ThemePreference.DARK)
    MoneyTrackerTheme(palette = AppPalette.ESPRESSO, themePreference = ThemePreference.DARK) {
        MoneyTrackerScaffold(
            state = state,
            actions = MoneyActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 860)
@Composable
fun Gallery08PeriodPicker() {
    val state = sampleGalleryState(tab = MainTab.RIWAYAT, palette = AppPalette.ONYX, theme = ThemePreference.LIGHT)
    MoneyTrackerTheme(palette = AppPalette.ONYX, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = state,
            actions = MoneyActions()
        )
        YearMonthDayPickerDialog(
            title = "Pilih Tahun, Bulan & Hari",
            initialYear = 2026,
            initialMonth = 12,
            initialDay = 15,
            includeDayPicker = true,
            allowAllDaysOption = true,
            onDismiss = {},
            onConfirm = { _, _, _ -> }
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 960)
@Composable
fun Gallery09DetailKartu() {
    val state = sampleGalleryState(tab = MainTab.CICILAN, palette = AppPalette.ONYX, theme = ThemePreference.LIGHT)
        .copy(activeSheet = ActiveSheet.FacilityDetail("fac_tokped"))
    MoneyTrackerTheme(palette = AppPalette.ONYX, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = state,
            actions = MoneyActions()
        )
    }
}
