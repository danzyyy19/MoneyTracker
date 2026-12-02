package com.danzyyy.moneytracker.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.BudgetEnvelope
import com.danzyyy.moneytracker.domain.ChartPoint
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PeriodResolver
import com.danzyyy.moneytracker.ui.ChartPeriodMode
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.components.CategoryVector
import com.danzyyy.moneytracker.ui.components.FlatProgressTrack
import com.danzyyy.moneytracker.ui.components.GuidedEmptyState
import com.danzyyy.moneytracker.ui.components.HeaderPeriodDropdownPill
import com.danzyyy.moneytracker.ui.components.HeaderWatermark
import com.danzyyy.moneytracker.ui.components.SectionBand
import com.danzyyy.moneytracker.ui.components.SectionHeader
import com.danzyyy.moneytracker.ui.components.SegmentedToggleRow
import com.danzyyy.moneytracker.ui.components.StatusPill
import com.danzyyy.moneytracker.ui.components.YearMonthDayPickerDialog
import com.danzyyy.moneytracker.ui.theme.MoneyMotion
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import java.time.LocalDate
import kotlin.math.max

@Composable
fun CatatanScreen(
    state: MoneyTrackerUiState,
    onSelectChartMode: (ChartPeriodMode) -> Unit,
    onSelectBar: (Int) -> Unit,
    onSelectPeriod: (year: Int, month: Int, dayOfMonth: Int?) -> Unit,
    onEditBudget: (BudgetEnvelope) -> Unit,
    onManageCategories: () -> Unit,
    onAddCategory: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val stats = state.viewedCycleStats
    val dailyExpenseOnly = stats.dailyExpense
    val today = remember { LocalDate.now() }
    val savingsRatePct = remember(stats.totalIncome, stats.totalExpense) {
        MoneyCalculator.computeSavingsRatePercent(stats.totalIncome, stats.totalExpense)
    }
    val dailyAverageExpense = remember(dailyExpenseOnly, state.activeCycle, today) {
        MoneyCalculator.computeDailyAverageExpense(dailyExpenseOnly, state.activeCycle, today)
    }
    var showPeriodPicker by remember { mutableStateOf(false) }

    if (showPeriodPicker) {
        val repYm = PeriodResolver.representativeMonth(state.activeCycle)
        val initialYr = state.riwayatSelectedDate?.year ?: repYm.year
        val initialMo = state.riwayatSelectedDate?.monthValue ?: repYm.monthValue
        YearMonthDayPickerDialog(
            title = "Pilih Periode Anggaran",
            initialYear = initialYr,
            initialMonth = initialMo,
            initialDay = state.riwayatSelectedDate?.dayOfMonth,
            includeDayPicker = true,
            allowAllDaysOption = true,
            onDismiss = { showPeriodPicker = false },
            onConfirm = { yr, mo, day ->
                showPeriodPicker = false
                onSelectPeriod(yr, mo, day)
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surfaceLowest),
        contentPadding = PaddingValues(bottom = 104.dp)
    ) {
        // 1. Integrated Dark Analytics Header
        item(key = "analisis_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.headerBg)
            ) {
                HeaderWatermark(modifier = Modifier.matchParentSize())

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Analisis & Anggaran",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.headerFg
                            )
                            Text(
                                text = "Periode Anggaran · ${state.activeCycle.rangeLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.headerMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        HeaderPeriodDropdownPill(
                            label = state.activeCycle.titleLabel,
                            onClick = { showPeriodPicker = true }
                        )
                    }

                    // 3-Column Metrics: Arus Kas Bersih | Bayar Cicilan | Sisa Anggaran
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.headerChip)
                            .border(1.dp, c.headerBorder, RoundedCornerShape(14.dp))
                            .height(IntrinsicSize.Min)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Sisa bulan ini",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.headerMuted,
                                maxLines = 1
                            )
                            Text(
                                text = MoneyCalculator.formatMoney(
                                    stats.netCashflow,
                                    sym,
                                    signed = true,
                                    masked = state.hideAmounts
                                ),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (stats.netCashflow >= 0L) c.headerIncome else c.error,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            thickness = 1.dp,
                            color = c.headerBorder
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Bayar cicilan",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.headerMuted,
                                maxLines = 1
                            )
                            Text(
                                text = MoneyCalculator.formatMoney(
                                    stats.installmentExpense,
                                    sym,
                                    masked = state.hideAmounts
                                ),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold
                                ),
                                color = c.headerFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            thickness = 1.dp,
                            color = c.headerBorder
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Sisa anggaran",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.headerMuted,
                                maxLines = 1
                            )
                            if (stats.totalBudgetCap > 0L) {
                                Text(
                                    text = MoneyCalculator.formatMoney(stats.remainingBudget, sym, masked = state.hideAmounts),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFeatureSettings = "tnum",
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = c.headerArc,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                // Fase 3.5: "Belum diatur" jadi tombol CTA langsung
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(c.headerSecondaryBg)
                                        .border(1.dp, c.headerSecondaryBorder, RoundedCornerShape(8.dp))
                                        .clickable(onClick = onManageCategories)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Atur anggaran",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = c.headerArc,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Interactive Proportional Bar Chart Band (Focal Visual Moment)
        item(key = "cashflow_chart") {
            val selectedPoint = state.chartSeries.getOrNull(state.selectedChartIndex)
            val useProportional = remember(state.chartSeries) {
                MoneyCalculator.shouldUseProportionalChartScale(state.chartSeries)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.surfaceLowest)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Grafik Masuk & Keluar",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (useProportional) {
                            Text(
                                text = "Skala otomatis",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                    SegmentedToggleRow(
                        options = ChartPeriodMode.entries.map { it.label },
                        selectedIndex = ChartPeriodMode.entries.indexOf(state.chartPeriodMode),
                        onSelect = { idx -> onSelectChartMode(ChartPeriodMode.entries[idx]) },
                        modifier = Modifier.width(164.dp)
                    )
                }

                if (selectedPoint != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.surfaceLow)
                            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = selectedPoint.fullLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = c.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LegendMetric(
                                dotColor = c.income,
                                labelText = "Masuk",
                                valueText = MoneyCalculator.formatMoney(selectedPoint.income, sym, masked = state.hideAmounts),
                                textColor = c.income,
                                modifier = Modifier.weight(1f)
                            )
                            LegendMetric(
                                dotColor = c.primary,
                                labelText = "Harian",
                                valueText = MoneyCalculator.formatMoney(selectedPoint.dailyExpense, sym, masked = state.hideAmounts),
                                textColor = c.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            LegendMetric(
                                dotColor = c.gold,
                                labelText = "Cicilan",
                                valueText = MoneyCalculator.formatMoney(selectedPoint.creditExpense, sym, masked = state.hideAmounts),
                                textColor = c.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                InteractiveCashflowChart(
                    series = state.chartSeries,
                    selectedIndex = state.selectedChartIndex,
                    useProportionalScale = useProportional,
                    masked = state.hideAmounts,
                    onSelectBar = onSelectBar
                )

                // Legend (Masuk vs Pengeluaran harian vs Cicilan & kartu)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ChartLegendDot(color = c.income, label = "Pemasukan")
                    ChartLegendDot(color = c.primary, label = "Harian")
                    ChartLegendDot(color = c.gold, label = "Cicilan & kartu")
                }

                // Key Derived Insights Strip (Real data, zero decorative filler)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InsightStatCard(
                        label = "Uang tersimpan",
                        value = when {
                            state.hideAmounts -> "••%"
                            savingsRatePct == null -> "—"
                            else -> "$savingsRatePct%"
                        },
                        caption = when {
                            savingsRatePct == null -> "Belum ada pemasukan"
                            savingsRatePct >= 20 -> "Bagus · ada sisa uang"
                            savingsRatePct >= 0 -> "Tersimpan bulan ini"
                            else -> "Pengeluaran lebih besar"
                        },
                        valueColor = when {
                            savingsRatePct == null -> c.onSurfaceVariant
                            savingsRatePct >= 20 -> c.income
                            savingsRatePct >= 0 -> c.onSurface
                            else -> c.error
                        },
                        modifier = Modifier.weight(1f)
                    )
                    InsightStatCard(
                        label = "Rata-rata / hari",
                        value = MoneyCalculator.formatMoney(dailyAverageExpense, sym, masked = state.hideAmounts),
                        caption = "Pengeluaran harian",
                        valueColor = c.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Expense Composition Band (Operasional Harian vs Cicilan)
        item(key = "expense_composition") {
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionBand()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Rincian Pengeluaran Bulan Ini",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.onSurface
                    )

                    val totalExp = stats.totalExpense.coerceAtLeast(1L)
                    val dailyRatio = if (stats.totalExpense > 0L) dailyExpenseOnly.toFloat() / totalExp.toFloat() else 0f
                    val installmentRatio = if (stats.totalExpense > 0L) stats.installmentExpense.toFloat() / totalExp.toFloat() else 0f

                    CompositionRow(
                        label = "Pengeluaran Harian",
                        amountText = MoneyCalculator.formatMoney(dailyExpenseOnly, sym, masked = state.hideAmounts),
                        percentInt = (dailyRatio * 100f).toInt(),
                        progress = dailyRatio,
                        fillColor = c.primary
                    )

                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                    CompositionRow(
                        label = "Cicilan & Kartu Kredit",
                        amountText = MoneyCalculator.formatMoney(stats.installmentExpense, sym, masked = state.hideAmounts),
                        percentInt = (installmentRatio * 100f).toInt(),
                        progress = installmentRatio,
                        fillColor = c.gold
                    )
                }
            }
        }

        // 4. Budget Envelopes per Category Band
        item(key = "budget_envelopes") {
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionBand()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(top = 16.dp, bottom = 8.dp)
                ) {
                    SectionHeader(
                        title = "Batas Belanja per Kategori",
                        actionLabel = if (state.categories.isEmpty()) "+ Kategori" else "Kelola",
                        onAction = if (state.categories.isEmpty()) onAddCategory else onManageCategories,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(8.dp))

                    val expenseEnvelopes = stats.envelopes
                    if (expenseEnvelopes.isEmpty()) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            GuidedEmptyState(
                                title = "Belum ada kategori pengeluaran",
                                subtitle = "Tambahkan kategori dan batas belanja bulanan agar pengeluaran lebih terkontrol",
                                actionLabel = "Tambah Kategori",
                                onAction = onAddCategory
                            )
                        }
                    } else {
                        expenseEnvelopes.forEachIndexed { idx, env ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = c.outlineVariant,
                                    thickness = 1.dp
                                )
                            }
                            EnvelopeFullRow(
                                envelope = env,
                                currencySymbol = sym,
                                masked = state.hideAmounts,
                                onClick = { onEditBudget(env) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendMetric(
    dotColor: Color,
    labelText: String,
    valueText: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelSmall,
                color = c.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = valueText,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.SemiBold
            ),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ChartLegendDot(
    color: Color,
    label: String
) {
    val c = MoneyTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun InsightStatCard(
    label: String,
    value: String,
    caption: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            color = c.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun InteractiveCashflowChart(
    series: List<ChartPoint>,
    selectedIndex: Int,
    useProportionalScale: Boolean,
    masked: Boolean,
    onSelectBar: (Int) -> Unit
) {
    val c = MoneyTheme.colors
    if (series.isEmpty()) return

    val maxValue = max(1L, series.maxOf { max(it.income, it.expense) })
    val hasAnyValue = series.any { it.income > 0L || it.expense > 0L }

    // Animate bar height ratios cleanly on data/mode changes
    val animatedRatios = series.mapIndexed { idx, pt ->
        val targetInc = MoneyCalculator.computeScaledChartHeightRatio(pt.income, maxValue, useProportionalScale)
        val targetExp = MoneyCalculator.computeScaledChartHeightRatio(pt.expense, maxValue, useProportionalScale)
        val animInc by animateFloatAsState(
            targetValue = targetInc,
            animationSpec = MoneyMotion.chartTween(),
            label = "chartInc_$idx"
        )
        val animExp by animateFloatAsState(
            targetValue = targetExp,
            animationSpec = MoneyMotion.chartTween(),
            label = "chartExp_$idx"
        )
        animInc to animExp
    }

    val topAxisLabel = when {
        masked -> "••"
        !hasAnyValue -> "0"
        else -> MoneyCalculator.formatCompact(maxValue)
    }
    val midAxisLabel = when {
        masked -> "••"
        !hasAnyValue -> ""
        useProportionalScale -> MoneyCalculator.formatCompact(maxValue / 4L)
        else -> MoneyCalculator.formatCompact(maxValue / 2L)
    }

    val selectedPt = series.getOrNull(selectedIndex)
    val chartDescription = if (selectedPt != null && !masked) {
        "Grafik masuk dan keluar. Terpilih ${selectedPt.fullLabel}: pemasukan ${MoneyCalculator.formatMoney(selectedPt.income)}, " +
            "pengeluaran harian ${MoneyCalculator.formatMoney(selectedPt.dailyExpense)}, " +
            "cicilan dan kartu ${MoneyCalculator.formatMoney(selectedPt.creditExpense)}."
    } else {
        "Grafik perbandingan pemasukan, pengeluaran harian, dan cicilan kartu."
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Left Y-axis scale labels
            Column(
                modifier = Modifier
                    .width(42.dp)
                    .fillMaxHeight()
                    .padding(vertical = 2.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = topAxisLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = c.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = midAxisLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = c.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = "0",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = c.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .semantics { contentDescription = chartDescription }
                    .pointerInput(series.size) {
                        detectTapGestures { offset ->
                            val slotWidth = size.width / series.size.toFloat()
                            val tapped = (offset.x / slotWidth).toInt().coerceIn(0, series.lastIndex)
                            onSelectBar(tapped)
                        }
                    }
            ) {
                val count = series.size
                val slotW = size.width / count.toFloat()
                val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                val bottomY = size.height - 2.dp.toPx()

                listOf(0.05f, 0.52f, 1f).forEachIndexed { lineIdx, frac ->
                    val y = bottomY * frac
                    drawLine(
                        color = if (lineIdx == 2) c.outlineVariant else c.outlineVariant.copy(alpha = 0.7f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = if (lineIdx < 2) dash else null
                    )
                }

                series.forEachIndexed { idx, pt ->
                    val isSelected = idx == selectedIndex
                    val slotStart = idx * slotW
                    if (isSelected) {
                        val pad = 3.dp.toPx()
                        drawRoundRect(
                            color = c.surfaceLow,
                            topLeft = Offset(slotStart + pad, 0f),
                            size = Size((slotW - pad * 2f).coerceAtLeast(8.dp.toPx()), bottomY),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                        drawRoundRect(
                            color = c.outlineVariant,
                            topLeft = Offset(slotStart + pad, 0f),
                            size = Size((slotW - pad * 2f).coerceAtLeast(8.dp.toPx()), bottomY),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }

                    val barW = (slotW * 0.24f).coerceIn(7.dp.toPx(), 14.dp.toPx())
                    val gap = 3.dp.toPx()
                    val centerX = slotStart + slotW / 2f
                    val maxBarH = bottomY - 10.dp.toPx()
                    val (incRatio, expRatio) = animatedRatios[idx]
                    val minBarPx = 6.dp.toPx()
                    val zeroBarPx = 2.dp.toPx()

                    val incH = if (pt.income > 0L) {
                        (incRatio * maxBarH).coerceAtLeast(minBarPx)
                    } else {
                        zeroBarPx
                    }

                    drawRoundRect(
                        color = if (isSelected) c.income else c.income.copy(alpha = 0.62f),
                        topLeft = Offset(centerX - barW - gap / 2f, bottomY - incH),
                        size = Size(barW, incH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    // Stacked Expense bar: bottom = Pengeluaran harian (primary), top = Cicilan & kartu (gold)
                    val expBarX = centerX + gap / 2f
                    val dailyColor = if (isSelected) c.primary else c.primary.copy(alpha = 0.68f)
                    val creditColor = if (isSelected) c.gold else c.gold.copy(alpha = 0.72f)
                    val totalExp = pt.dailyExpense + pt.creditExpense
                    if (totalExp <= 0L) {
                        drawRoundRect(
                            color = c.outlineVariant,
                            topLeft = Offset(expBarX, bottomY - zeroBarPx),
                            size = Size(barW, zeroBarPx),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    } else {
                        val totalExpH = (expRatio * maxBarH).coerceAtLeast(minBarPx)
                        val dailyShare = pt.dailyExpense.toFloat() / totalExp.toFloat()
                        val creditShare = pt.creditExpense.toFloat() / totalExp.toFloat()
                        val stackGap = if (pt.dailyExpense > 0L && pt.creditExpense > 0L) 1.5.dp.toPx() else 0f
                        val usableH = (totalExpH - stackGap).coerceAtLeast(minBarPx)

                        var dailyH = if (pt.dailyExpense > 0L) (usableH * dailyShare).coerceAtLeast(3.dp.toPx()) else 0f
                        var creditH = if (pt.creditExpense > 0L) (usableH * creditShare).coerceAtLeast(3.dp.toPx()) else 0f
                        val sumH = dailyH + creditH
                        if (sumH > usableH && sumH > 0f) {
                            val scale = usableH / sumH
                            dailyH *= scale
                            creditH *= scale
                        }

                        var cursorY = bottomY
                        if (dailyH > 0f) {
                            cursorY -= dailyH
                            drawRoundRect(
                                color = dailyColor,
                                topLeft = Offset(expBarX, cursorY),
                                size = Size(barW, dailyH),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                            if (creditH > 0f) cursorY -= stackGap
                        }
                        if (creditH > 0f) {
                            cursorY -= creditH
                            drawRoundRect(
                                color = creditColor,
                                topLeft = Offset(expBarX, cursorY),
                                size = Size(barW, creditH),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 50.dp)
        ) {
            series.forEachIndexed { idx, pt ->
                val selected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) c.surfaceContainer else Color.Transparent)
                        .clickable { onSelectBar(idx) }
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pt.shortLabel,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) c.onSurface else c.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CompositionRow(
    label: String,
    amountText: String,
    percentInt: Int,
    progress: Float,
    fillColor: Color
) {
    val c = MoneyTheme.colors
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = "Grafik proporsi $label sebesar $amountText atau $percentInt persen"
        },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = c.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "$amountText ($percentInt%)",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.Bold
                ),
                color = c.onSurface
            )
        }
        FlatProgressTrack(progress = progress, fillColor = fillColor)
    }
}

@Composable
private fun EnvelopeFullRow(
    envelope: BudgetEnvelope,
    currencySymbol: String,
    masked: Boolean,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    val barColor = when {
        envelope.capAmount <= 0L -> c.onSurfaceVariant.copy(alpha = 0.35f)
        envelope.isOver -> c.error
        envelope.isWarning -> c.warning
        else -> c.primary
    }
    val statusText = when {
        envelope.capAmount <= 0L -> "Atur pagu"
        envelope.isOver -> "Lewat ${MoneyCalculator.formatMoney(-envelope.remainingAmount, currencySymbol, masked = masked)}"
        else -> "Sisa ${MoneyCalculator.formatMoney(envelope.remainingAmount, currencySymbol, masked = masked)}"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = if (envelope.capAmount > 0L) {
                    "Grafik anggaran ${envelope.category.name}: terpakai ${envelope.percentInt} persen, $statusText"
                } else {
                    "Anggaran ${envelope.category.name} belum diatur. Ketuk untuk mengatur pagu."
                }
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.icoBg),
                contentAlignment = Alignment.Center
            ) {
                CategoryVector(iconKey = envelope.category.iconKey, modifier = Modifier.size(20.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = envelope.category.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = c.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (envelope.capAmount > 0L) {
                        "${MoneyCalculator.formatMoney(envelope.spentAmount, currencySymbol, masked = masked)} dari ${MoneyCalculator.formatMoney(envelope.capAmount, currencySymbol, masked = masked)}"
                    } else {
                        "Terpakai ${MoneyCalculator.formatMoney(envelope.spentAmount, currencySymbol, masked = masked)}"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            StatusPill(
                text = statusText,
                containerColor = when {
                    envelope.capAmount <= 0L -> c.surfaceLow
                    envelope.isOver -> c.errorContainer
                    envelope.isWarning -> c.warningContainer
                    else -> c.surfaceLow
                },
                contentColor = when {
                    envelope.capAmount <= 0L -> c.primary
                    envelope.isOver -> c.onErrorContainer
                    envelope.isWarning -> c.onWarningContainer
                    else -> c.onSurface
                }
            )
        }

        if (envelope.capAmount > 0L) {
            FlatProgressTrack(progress = envelope.progressRatio, fillColor = barColor)
        }
    }
}
