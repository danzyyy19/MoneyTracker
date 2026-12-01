package com.servvo.moneytracker.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.servvo.moneytracker.domain.BudgetEnvelope
import com.servvo.moneytracker.domain.ChartPoint
import com.servvo.moneytracker.domain.MoneyCalculator
import com.servvo.moneytracker.domain.QuickActionId
import com.servvo.moneytracker.ui.ChartPeriodMode
import com.servvo.moneytracker.ui.MoneyTrackerUiState
import com.servvo.moneytracker.ui.components.CategoryVector
import com.servvo.moneytracker.ui.components.ChevronVector
import com.servvo.moneytracker.ui.components.FlatProgressTrack
import com.servvo.moneytracker.ui.components.HeaderWatermark
import com.servvo.moneytracker.ui.components.PrimaryActionButton
import com.servvo.moneytracker.ui.components.QuickActionVector
import com.servvo.moneytracker.ui.components.SecondaryActionButton
import com.servvo.moneytracker.ui.components.SectionHeader
import com.servvo.moneytracker.ui.components.SegmentedToggleRow
import com.servvo.moneytracker.ui.components.SurfaceCard
import com.servvo.moneytracker.ui.theme.MoneyTheme
import kotlin.math.max

@Composable
fun CatatanScreen(
    state: MoneyTrackerUiState,
    onSelectChartMode: (ChartPeriodMode) -> Unit,
    onSelectBar: (Int) -> Unit,
    onStepCycle: (Int) -> Unit,
    onEditBudget: (BudgetEnvelope) -> Unit,
    onManageCategories: () -> Unit,
    onAddCategory: () -> Unit,
    onOpenBills: () -> Unit,
    onOpenDebts: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surface),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item(key = "catatan_header") {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.headerBg)
                ) {
                    HeaderWatermark(modifier = Modifier.matchParentSize())

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp)
                            .padding(top = 12.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Analisis & Anggaran",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.headerFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = state.activeCycle.rangeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = c.headerMuted
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.headerChip)
                                    .border(1.dp, c.headerBorder, RoundedCornerShape(8.dp))
                                    .clickable { onStepCycle(-1) },
                                contentAlignment = Alignment.Center
                            ) {
                                ChevronVector(color = c.headerFg, pointingLeft = true, sizeDp = 14.dp)
                            }
                            Text(
                                text = state.activeCycle.titleLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = c.headerFg
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.headerChip)
                                    .border(1.dp, c.headerBorder, RoundedCornerShape(8.dp))
                                    .clickable(enabled = state.cycleOffset < 0) { onStepCycle(1) },
                                contentAlignment = Alignment.Center
                            ) {
                                ChevronVector(
                                    color = if (state.cycleOffset < 0) c.headerFg else c.headerMuted.copy(alpha = 0.35f),
                                    pointingLeft = false,
                                    sizeDp = 14.dp
                                )
                            }
                        }
                    }
                }

                // Overlapping Net Cashflow & Budget Remaining Card
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .background(c.headerBg)
                    )

                    SurfaceCard(
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "ARUS KAS BERSIH",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = c.onSurfaceVariant
                                )
                                Text(
                                    text = MoneyCalculator.formatMoney(
                                        state.viewedCycleStats.netCashflow,
                                        sym,
                                        signed = true,
                                        masked = state.hideAmounts
                                    ),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFeatureSettings = "tnum",
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (state.viewedCycleStats.netCashflow >= 0L) c.income else c.error,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            VerticalDivider(modifier = Modifier.fillMaxHeight(), color = c.outlineVariant, thickness = 1.dp)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 10.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "SISA PAGU",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = c.onSurfaceVariant
                                )
                                Text(
                                    text = if (state.viewedCycleStats.totalBudgetCap > 0L) {
                                        MoneyCalculator.formatMoney(
                                            state.viewedCycleStats.remainingBudget,
                                            sym,
                                            masked = state.hideAmounts
                                        )
                                    } else {
                                        "Belum Diatur"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFeatureSettings = "tnum",
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (state.viewedCycleStats.remainingBudget < 0L) c.error else c.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "cashflow_chart") {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Grafik Arus Kas",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = c.onSurface
                    )
                    SegmentedToggleRow(
                        options = ChartPeriodMode.entries.map { it.label },
                        selectedIndex = ChartPeriodMode.entries.indexOf(state.chartPeriodMode),
                        onSelect = { onSelectChartMode(ChartPeriodMode.entries[it]) },
                        modifier = Modifier.width(120.dp)
                    )
                }

                Spacer(Modifier.height(8.dp))
                SurfaceCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        val activePoint = state.chartSeries.getOrNull(state.selectedChartIndex)
                        if (activePoint != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = activePoint.fullLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    MetricPill(
                                        text = "+${MoneyCalculator.formatCompact(activePoint.income)}",
                                        bg = c.incomeContainer,
                                        fg = c.onIncomeContainer
                                    )
                                    MetricPill(
                                        text = "-${MoneyCalculator.formatCompact(activePoint.expense)}",
                                        bg = c.errorContainer,
                                        fg = c.onErrorContainer
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                        }

                        CashflowBarChart(
                            series = state.chartSeries,
                            selectedIndex = state.selectedChartIndex,
                            onSelectBar = onSelectBar
                        )

                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            LegendDot(color = c.income, label = "Pemasukan")
                            LegendDot(color = c.primary, label = "Pengeluaran")
                        }
                    }
                }
            }
        }

        item(key = "category_budgets") {
            Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                SectionHeader(
                    title = "Kategori & Pagu Anggaran",
                    actionLabel = "Kelola",
                    onAction = onManageCategories
                )
                Spacer(Modifier.height(6.dp))
                SurfaceCard {
                    val envelopes = state.viewedCycleStats.envelopes
                    if (envelopes.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Belum ada kategori pengeluaran", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                            Text(
                                text = "Buat kategori pengeluaran sendiri dan atur pagu per siklus sesuai prioritas Anda.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PrimaryActionButton(
                                    text = "+ Buat Kategori",
                                    onClick = onAddCategory,
                                    modifier = Modifier.weight(1f)
                                )
                                SecondaryActionButton(
                                    text = "Kelola",
                                    onClick = onManageCategories,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        envelopes.forEachIndexed { idx, env ->
                            if (idx > 0) HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                            val barColor = when {
                                env.isOver -> c.error
                                env.isWarning -> c.gold
                                else -> c.primary
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onEditBudget(env) }
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(c.icoBg)
                                            .border(1.dp, c.outlineVariant, RoundedCornerShape(9.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CategoryVector(iconKey = env.category.iconKey, modifier = Modifier.size(18.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = env.category.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = c.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (env.capAmount > 0L) {
                                                "Pagu ${MoneyCalculator.formatMoney(env.capAmount, sym, masked = state.hideAmounts)} · ${env.percentInt}%"
                                            } else {
                                                "Tanpa pagu batas · ketuk untuk atur"
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                            color = if (env.isOver) c.error else c.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = MoneyCalculator.formatMoney(env.spentAmount, sym, masked = state.hideAmounts),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFeatureSettings = "tnum",
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (env.isOver) c.error else c.onSurface,
                                        maxLines = 1
                                    )
                                }
                                if (env.capAmount > 0L) {
                                    FlatProgressTrack(progress = env.progressRatio, fillColor = barColor)
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "extra_ledgers") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SurfaceCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenBills)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(c.icoBg)
                                .border(1.dp, c.outlineVariant, RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            QuickActionVector(action = QuickActionId.TAGIHAN, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tagihan",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = if (state.recurringBills.isEmpty()) "Kosong" else "${state.unpaidBillsCount} belum lunas",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                SurfaceCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenDebts)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(c.icoBg)
                                .border(1.dp, c.outlineVariant, RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            QuickActionVector(action = QuickActionId.HUTANG, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hutang",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.onSurface,
                                maxLines = 1
                            )
                            val activeDebts = state.debts.count { !it.settled }
                            Text(
                                text = if (state.debts.isEmpty()) "Kosong" else "$activeDebts catatan aktif",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CashflowBarChart(
    series: List<ChartPoint>,
    selectedIndex: Int,
    onSelectBar: (Int) -> Unit
) {
    val c = MoneyTheme.colors
    if (series.isEmpty()) return
    val maxVal = max(1L, series.maxOf { max(it.income, it.expense) })

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .pointerInput(series.size) {
                    detectTapGestures { offset ->
                        val slotW = size.width.toFloat() / series.size.toFloat()
                        val tapped = (offset.x / slotW).toInt().coerceIn(0, series.lastIndex)
                        onSelectBar(tapped)
                    }
                }
        ) {
            val slotW = size.width / series.size.toFloat()
            val barW = (slotW * 0.25f).coerceAtMost(14.dp.toPx())
            val gap = 4.dp.toPx()
            val bottom = size.height - 4.dp.toPx()
            val usableH = size.height - 14.dp.toPx()
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

            // Midline guide
            drawLine(
                color = c.outlineVariant,
                start = Offset(0f, bottom - usableH * 0.5f),
                end = Offset(size.width, bottom - usableH * 0.5f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashEffect
            )
            // Baseline
            drawLine(
                color = c.outlineVariant,
                start = Offset(0f, bottom),
                end = Offset(size.width, bottom),
                strokeWidth = 1.dp.toPx()
            )

            series.forEachIndexed { idx, point ->
                val centerX = slotW * idx + slotW / 2f
                if (idx == selectedIndex) {
                    drawRoundRect(
                        color = c.surfaceContainer,
                        topLeft = Offset(slotW * idx + 3.dp.toPx(), 0f),
                        size = Size(slotW - 6.dp.toPx(), size.height),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }

                val incH = if (point.income > 0L) {
                    ((point.income.toFloat() / maxVal.toFloat()) * usableH).coerceAtLeast(6.dp.toPx())
                } else 0f
                val expH = if (point.expense > 0L) {
                    ((point.expense.toFloat() / maxVal.toFloat()) * usableH).coerceAtLeast(6.dp.toPx())
                } else 0f

                if (incH > 0f) {
                    drawRoundRect(
                        color = c.income,
                        topLeft = Offset(centerX - barW - gap / 2f, bottom - incH),
                        size = Size(barW, incH),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }
                if (expH > 0f) {
                    drawRoundRect(
                        color = c.primary,
                        topLeft = Offset(centerX + gap / 2f, bottom - expH),
                        size = Size(barW, expH),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            series.forEachIndexed { idx, point ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectBar(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = point.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = if (idx == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                        color = if (idx == selectedIndex) c.onSurface else c.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricPill(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.SemiBold
            ),
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val c = MoneyTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
    }
}
