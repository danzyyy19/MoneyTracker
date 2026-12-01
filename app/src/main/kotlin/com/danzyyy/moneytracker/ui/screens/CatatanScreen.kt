package com.danzyyy.moneytracker.ui.screens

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.BudgetEnvelope
import com.danzyyy.moneytracker.domain.ChartPoint
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.ui.ChartPeriodMode
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.components.CategoryVector
import com.danzyyy.moneytracker.ui.components.ChevronVector
import com.danzyyy.moneytracker.ui.components.FlatProgressTrack
import com.danzyyy.moneytracker.ui.components.HeaderWatermark
import com.danzyyy.moneytracker.ui.components.SecondaryActionButton
import com.danzyyy.moneytracker.ui.components.SectionBand
import com.danzyyy.moneytracker.ui.components.SectionHeader
import com.danzyyy.moneytracker.ui.components.SegmentedToggleRow
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import kotlin.math.max

@Composable
fun CatatanScreen(
    state: MoneyTrackerUiState,
    onSelectChartMode: (ChartPeriodMode) -> Unit,
    onSelectBar: (Int) -> Unit,
    onStepCycle: (Int) -> Unit,
    onEditBudget: (BudgetEnvelope) -> Unit,
    onManageCategories: () -> Unit,
    onAddCategory: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val stats = state.viewedCycleStats
    val dailyExpenseOnly = (stats.totalExpense - stats.installmentExpense).coerceAtLeast(0L)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surfaceLowest),
        contentPadding = PaddingValues(bottom = 18.dp)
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
                        .padding(top = 12.dp, bottom = 14.dp),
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
                                text = state.activeCycle.rangeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.headerMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(c.headerChip)
                                    .border(1.dp, c.headerBorder, RoundedCornerShape(9.dp))
                                    .clickable(enabled = state.cycleOffset > -12) { onStepCycle(-1) },
                                contentAlignment = Alignment.Center
                            ) {
                                ChevronVector(color = c.headerFg, pointingLeft = true, sizeDp = 15.dp)
                            }
                            Text(
                                text = state.activeCycle.titleLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = c.headerFg
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(c.headerChip)
                                    .border(1.dp, c.headerBorder, RoundedCornerShape(9.dp))
                                    .clickable(enabled = state.cycleOffset < 6) { onStepCycle(1) },
                                contentAlignment = Alignment.Center
                            ) {
                                ChevronVector(
                                    color = if (state.cycleOffset < 6) c.headerFg else c.headerMuted.copy(alpha = 0.4f),
                                    pointingLeft = false,
                                    sizeDp = 15.dp
                                )
                            }
                        }
                    }

                    // 3-Column Metrics: Arus Kas Bersih | Pengeluaran Cicilan | Sisa Pagu
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.headerChip)
                            .border(1.dp, c.headerBorder, RoundedCornerShape(12.dp))
                            .height(IntrinsicSize.Min)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Arus kas bersih",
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
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (stats.netCashflow >= 0L) c.headerArc else c.headerFg,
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
                                style = MaterialTheme.typography.titleSmall.copy(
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
                            Text(
                                text = if (stats.totalBudgetCap > 0L) {
                                    MoneyCalculator.formatMoney(stats.remainingBudget, sym, masked = state.hideAmounts)
                                } else {
                                    "Belum diatur"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold
                                ),
                                color = c.headerFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 2. Interactive Bar Chart Band
        item(key = "cashflow_chart") {
            val selectedPoint = state.chartSeries.getOrNull(state.selectedChartIndex)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.surfaceLowest)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Grafik Arus Kas",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.onSurface
                    )
                    SegmentedToggleRow(
                        options = ChartPeriodMode.entries.map { it.label },
                        selectedIndex = ChartPeriodMode.entries.indexOf(state.chartPeriodMode),
                        onSelect = { idx -> onSelectChartMode(ChartPeriodMode.entries[idx]) },
                        modifier = Modifier.width(172.dp)
                    )
                }

                if (selectedPoint != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.surfaceLow)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = selectedPoint.fullLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = c.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(c.income)
                                )
                                Text(
                                    text = MoneyCalculator.formatMoney(selectedPoint.income, sym, masked = state.hideAmounts),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFeatureSettings = "tnum",
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = c.income
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(c.gold)
                                )
                                Text(
                                    text = MoneyCalculator.formatMoney(selectedPoint.expense, sym, masked = state.hideAmounts),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFeatureSettings = "tnum",
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = c.onSurface
                                )
                            }
                        }
                    }
                }

                InteractiveCashflowChart(
                    series = state.chartSeries,
                    selectedIndex = state.selectedChartIndex,
                    onSelectBar = onSelectBar
                )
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
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Komposisi Pengeluaran Siklus Ini",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.onSurface
                    )

                    val totalExp = stats.totalExpense.coerceAtLeast(1L)
                    val dailyRatio = if (stats.totalExpense > 0L) dailyExpenseOnly.toFloat() / totalExp.toFloat() else 0f
                    val installmentRatio = if (stats.totalExpense > 0L) stats.installmentExpense.toFloat() / totalExp.toFloat() else 0f

                    CompositionRow(
                        label = "Belanja & Operasional Harian",
                        amountText = MoneyCalculator.formatMoney(dailyExpenseOnly, sym, masked = state.hideAmounts),
                        percentInt = (dailyRatio * 100f).toInt(),
                        progress = dailyRatio,
                        fillColor = c.primary
                    )

                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                    CompositionRow(
                        label = "Pembayaran Cicilan & Kartu Kredit",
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
                        .padding(top = 14.dp, bottom = 6.dp)
                ) {
                    SectionHeader(
                        title = "Pagu Anggaran Kategori",
                        actionLabel = if (state.categories.isEmpty()) "+ Kategori" else "Kelola",
                        onAction = if (state.categories.isEmpty()) onAddCategory else onManageCategories,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(8.dp))

                    val expenseEnvelopes = stats.envelopes
                    if (expenseEnvelopes.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = "Belum ada kategori pengeluaran",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = c.onSurface
                                )
                                Text(
                                    text = "Buat kategori kustom dan tentukan batas pagu bulanan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.onSurfaceVariant
                                )
                            }
                            SecondaryActionButton(
                                text = "+ Kategori",
                                onClick = onAddCategory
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
private fun InteractiveCashflowChart(
    series: List<ChartPoint>,
    selectedIndex: Int,
    onSelectBar: (Int) -> Unit
) {
    val c = MoneyTheme.colors
    if (series.isEmpty()) return

    val maxValue = max(1L, series.maxOf { max(it.income, it.expense) })

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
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

            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
                val y = size.height * frac
                drawLine(
                    color = c.outlineVariant,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = if (frac < 1f) dash else null
                )
            }

            series.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIndex
                val slotStart = idx * slotW
                if (isSelected) {
                    drawRoundRect(
                        color = c.surfaceLow,
                        topLeft = Offset(slotStart + 4.dp.toPx(), 0f),
                        size = Size(slotW - 8.dp.toPx(), size.height),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                }

                val barW = (slotW * 0.25f).coerceIn(7.dp.toPx(), 15.dp.toPx())
                val gap = 3.dp.toPx()
                val centerX = slotStart + slotW / 2f
                val maxBarH = size.height - 8.dp.toPx()

                val incH = if (pt.income > 0L) {
                    ((pt.income.toFloat() / maxValue.toFloat()) * maxBarH).coerceAtLeast(5.dp.toPx())
                } else {
                    2.dp.toPx()
                }
                val expH = if (pt.expense > 0L) {
                    ((pt.expense.toFloat() / maxValue.toFloat()) * maxBarH).coerceAtLeast(5.dp.toPx())
                } else {
                    2.dp.toPx()
                }

                drawRoundRect(
                    color = if (isSelected) c.income else c.income.copy(alpha = 0.65f),
                    topLeft = Offset(centerX - barW - gap / 2f, size.height - incH),
                    size = Size(barW, incH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawRoundRect(
                    color = if (isSelected) c.gold else c.gold.copy(alpha = 0.72f),
                    topLeft = Offset(centerX + gap / 2f, size.height - expH),
                    size = Size(barW, expH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            series.forEachIndexed { idx, pt ->
                val selected = idx == selectedIndex
                Text(
                    text = pt.shortLabel,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectBar(idx) }
                        .padding(vertical = 2.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) c.onSurface else c.onSurfaceVariant,
                    maxLines = 1
                )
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
    fillColor: androidx.compose.ui.graphics.Color
) {
    val c = MoneyTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
        envelope.isWarning -> c.gold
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
            .heightIn(min = 66.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(c.icoBg),
                contentAlignment = Alignment.Center
            ) {
                CategoryVector(iconKey = envelope.category.iconKey, modifier = Modifier.size(20.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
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

            Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = if (envelope.isOver) c.error else if (envelope.capAmount <= 0L) c.primary else c.onSurface,
                maxLines = 1
            )
        }

        if (envelope.capAmount > 0L) {
            FlatProgressTrack(progress = envelope.progressRatio, fillColor = barColor)
        }
    }
}
