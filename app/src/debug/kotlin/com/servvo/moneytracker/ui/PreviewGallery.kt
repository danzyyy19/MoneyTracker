package com.servvo.moneytracker.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.servvo.moneytracker.MoneyActions
import com.servvo.moneytracker.MoneyTrackerScaffold
import com.servvo.moneytracker.domain.Account
import com.servvo.moneytracker.domain.AccountKind
import com.servvo.moneytracker.domain.AppPalette
import com.servvo.moneytracker.domain.CategoryIconKey
import com.servvo.moneytracker.domain.CategoryItem
import com.servvo.moneytracker.domain.DebtRecord
import com.servvo.moneytracker.domain.MainTab
import com.servvo.moneytracker.domain.MoneyCalculator
import com.servvo.moneytracker.domain.RecurringBill
import com.servvo.moneytracker.domain.SavingsGoal
import com.servvo.moneytracker.domain.ThemePreference
import com.servvo.moneytracker.domain.TransactionRecord
import com.servvo.moneytracker.domain.TxType
import com.servvo.moneytracker.ui.theme.MoneyTrackerTheme
import java.time.LocalDate
import java.time.ZoneId

private fun sampleGalleryState(
    tab: MainTab = MainTab.BERANDA,
    palette: AppPalette = AppPalette.ONYX,
    theme: ThemePreference = ThemePreference.LIGHT
): MoneyTrackerUiState {
    val zone = ZoneId.of("Asia/Jakarta")
    val today = LocalDate.of(2026, 11, 30)
    val cycle = MoneyCalculator.computeCyclePeriod(today, 25, 0)

    val accounts = listOf(
        Account("acc_1", "Bank Mandiri", "Mandiri", "4821", AccountKind.BANK, 5_240_000L, 0),
        Account("acc_2", "GoPay", "GoPay", "0812-89", AccountKind.EWALLET, 645_000L, 1),
        Account("acc_3", "Dompet Tunai", "Tunai", "Kas", AccountKind.CASH, 315_000L, 2)
    )
    val cats = listOf(
        CategoryItem("cat_makan", "Makan & Minum", false, CategoryIconKey.MAKAN, 1_500_000L, 0),
        CategoryItem("cat_transport", "Transportasi", false, CategoryIconKey.TRANSPORT, 600_000L, 1),
        CategoryItem("cat_tagihan", "Tagihan", false, CategoryIconKey.TAGIHAN, 900_000L, 2),
        CategoryItem("cat_kopi", "Kopi & Santai", false, CategoryIconKey.HIBURAN, 400_000L, 3),
        CategoryItem("cat_gaji", "Gaji / Pemasukan", true, CategoryIconKey.GAJI, 0L, 4)
    )
    val txs = listOf(
        TransactionRecord(1L, TxType.EXPENSE, 38_000L, "cat_makan", "Makan & Minum", CategoryIconKey.MAKAN, "acc_3", null, "Makan siang", MoneyCalculator.epochMillisFor(today, 12, 35, zone)),
        TransactionRecord(2L, TxType.EXPENSE, 24_000L, "cat_kopi", "Kopi & Santai", CategoryIconKey.HIBURAN, "acc_2", null, "Kopi hitam", MoneyCalculator.epochMillisFor(today, 9, 15, zone)),
        TransactionRecord(3L, TxType.TRANSFER, 300_000L, "transfer", "Transfer", CategoryIconKey.TRANSFER, "acc_1", "acc_2", "Isi saldo GoPay", MoneyCalculator.epochMillisFor(today.minusDays(1), 19, 10, zone)),
        TransactionRecord(4L, TxType.EXPENSE, 420_000L, "cat_tagihan", "Tagihan", CategoryIconKey.TAGIHAN, "acc_1", null, "Tagihan internet", MoneyCalculator.epochMillisFor(today.minusDays(1), 14, 0, zone)),
        TransactionRecord(5L, TxType.EXPENSE, 145_000L, "cat_transport", "Transportasi", CategoryIconKey.TRANSPORT, "acc_2", null, "Transportasi mingguan", MoneyCalculator.epochMillisFor(today.minusDays(2), 18, 20, zone)),
        TransactionRecord(6L, TxType.INCOME, 6_500_000L, "cat_gaji", "Gaji / Pemasukan", CategoryIconKey.GAJI, "acc_1", null, "Pemasukan bulanan", MoneyCalculator.epochMillisFor(today.minusDays(4), 8, 30, zone))
    )

    val stats = MoneyCalculator.computeCycleStats(txs, cats, cycle, today, zone)
    val chart = MoneyCalculator.buildDailySeries(txs, today, 7, zone)
    val grouped = txs.groupBy { MoneyCalculator.toLocalDate(it.occurredAtMillis, zone) }
        .entries
        .sortedByDescending { it.key }
        .map { (d, list) -> MoneyCalculator.formatDateGroupLabel(d, today) to list }

    val goals = listOf(
        SavingsGoal("goal_1", "Dana Darurat", 4_500_000L, 10_000_000L, "Target Q3"),
        SavingsGoal("goal_2", "Perangkat Kerja", 2_250_000L, 5_000_000L, "Des 2026")
    )
    val bills = listOf(
        RecurringBill("bill_1", "Listrik Pascabayar", "Tgl 20", 350_000L, "acc_1", false),
        RecurringBill("bill_2", "Internet Rumah", "Tgl 15", 420_000L, "acc_1", true)
    )
    val debts = listOf(
        DebtRecord("debt_1", "Budi", "Pinjaman darurat", true, 250_000L, false)
    )

    return MoneyTrackerUiState(
        isReady = true,
        activeTab = tab,
        displayName = "Buku Kas",
        ledgerSubtitle = "Keuangan Pribadi",
        currencySymbol = "Rp",
        palette = palette,
        themePreference = theme,
        cycleStartDay = 25,
        accounts = accounts,
        categories = cats,
        activeCycle = cycle,
        currentCycleStats = stats,
        viewedCycleStats = stats,
        allTransactions = txs,
        filteredRiwayatGroups = grouped,
        chartSeries = chart,
        selectedChartIndex = 6,
        goals = goals,
        recurringBills = bills,
        debts = debts
    )
}

@Preview(showBackground = true, widthDp = 396, heightDp = 860)
@Composable
fun Gallery01BerandaAwal() {
    val today = LocalDate.of(2026, 11, 30)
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
            snackbarHostState = remember { SnackbarHostState() },
            actions = MoneyActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 860)
@Composable
fun Gallery02BerandaAktif() {
    val state = sampleGalleryState(tab = MainTab.BERANDA, palette = AppPalette.ONYX, theme = ThemePreference.LIGHT)
    MoneyTrackerTheme(palette = AppPalette.ONYX, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            actions = MoneyActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 860)
@Composable
fun Gallery03Riwayat() {
    val state = sampleGalleryState(tab = MainTab.RIWAYAT, palette = AppPalette.ZAMRUD, theme = ThemePreference.LIGHT)
    MoneyTrackerTheme(palette = AppPalette.ZAMRUD, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            actions = MoneyActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 860)
@Composable
fun Gallery04Catatan() {
    val state = sampleGalleryState(tab = MainTab.CATATAN, palette = AppPalette.MARUN, theme = ThemePreference.LIGHT)
    MoneyTrackerTheme(palette = AppPalette.MARUN, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            actions = MoneyActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 980)
@Composable
fun Gallery05Akun() {
    val state = sampleGalleryState(tab = MainTab.AKUN, palette = AppPalette.ONYX, theme = ThemePreference.LIGHT)
    MoneyTrackerTheme(palette = AppPalette.ONYX, themePreference = ThemePreference.LIGHT) {
        MoneyTrackerScaffold(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            actions = MoneyActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 396, heightDp = 860)
@Composable
fun Gallery06TemaGelapKopi() {
    val state = sampleGalleryState(tab = MainTab.BERANDA, palette = AppPalette.ESPRESSO, theme = ThemePreference.DARK)
    MoneyTrackerTheme(palette = AppPalette.ESPRESSO, themePreference = ThemePreference.DARK) {
        MoneyTrackerScaffold(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            actions = MoneyActions()
        )
    }
}
