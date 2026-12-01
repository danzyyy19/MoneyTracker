package com.danzyyy.moneytracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import java.time.LocalDate
import java.time.YearMonth

private val PICKER_MONTH_LABELS = listOf(
    "Jan", "Feb", "Mar", "Apr",
    "Mei", "Jun", "Jul", "Agt",
    "Sep", "Okt", "Nov", "Des"
)

@Composable
fun ChevronDownVector(color: Color, sizeDp: Dp = 14.dp) {
    Canvas(modifier = Modifier.size(sizeDp)) {
        val s = size.width / 24f
        val p = Path().apply {
            moveTo(6f * s, 9f * s)
            lineTo(12f * s, 15f * s)
            lineTo(18f * s, 9f * s)
        }
        drawPath(p, color, style = Stroke(2.3f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun HeaderPeriodDropdownPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(c.headerChip)
            .border(1.dp, c.headerBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.SemiBold
            ),
            color = c.headerFg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        ChevronDownVector(color = c.headerFg, sizeDp = 14.dp)
    }
}

/**
 * Direct Year, Month, and optional Day picker dialog that eliminates repeated left/right stepping.
 */
@Composable
fun YearMonthDayPickerDialog(
    title: String,
    initialYear: Int,
    initialMonth: Int,
    initialDay: Int? = null,
    includeDayPicker: Boolean = true,
    allowAllDaysOption: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: (year: Int, month: Int, dayOfMonth: Int?) -> Unit
) {
    val c = MoneyTheme.colors
    val today = remember { LocalDate.now() }
    val years = remember(today.year) { ((today.year - 6)..(today.year + 6)).toList() }

    var pickedYear by remember(initialYear) { mutableIntStateOf(initialYear.coerceIn(years.first(), years.last())) }
    var pickedMonth by remember(initialMonth) { mutableIntStateOf(initialMonth.coerceIn(1, 12)) }
    val yearListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (years.indexOf(pickedYear) - 1).coerceAtLeast(0)
    )
    var pickedDay by remember(initialDay, includeDayPicker, allowAllDaysOption) {
        mutableStateOf(
            when {
                !includeDayPicker -> null
                initialDay != null -> initialDay.coerceIn(1, YearMonth.of(pickedYear, pickedMonth).lengthOfMonth())
                allowAllDaysOption -> null
                else -> today.dayOfMonth.coerceIn(1, YearMonth.of(pickedYear, pickedMonth).lengthOfMonth())
            }
        )
    }

    val daysInMonth = YearMonth.of(pickedYear, pickedMonth).lengthOfMonth()
    if (pickedDay != null && pickedDay!! > daysInMonth) {
        pickedDay = daysInMonth
    }

    LaunchedEffect(pickedYear) {
        val targetIdx = (years.indexOf(pickedYear) - 1).coerceAtLeast(0)
        yearListState.animateScrollToItem(targetIdx)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = c.surfaceLowest,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, c.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    Text(
                        text = "Hari Ini",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = c.primary,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(c.primary.copy(alpha = 0.1f))
                            .clickable {
                                pickedYear = today.year.coerceIn(years.first(), years.last())
                                pickedMonth = today.monthValue
                                if (includeDayPicker && !allowAllDaysOption) {
                                    pickedDay = today.dayOfMonth
                                } else if (includeDayPicker && pickedDay != null) {
                                    pickedDay = today.dayOfMonth
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))
                SheetFieldLabel("Pilih Tahun")
                Spacer(Modifier.height(6.dp))
                LazyRow(
                    state = yearListState,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(years, key = { it }) { yr ->
                        val selected = yr == pickedYear
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) c.primary else c.surfaceLow)
                                .border(
                                    1.dp,
                                    if (selected) c.primary else c.outlineVariant,
                                    RoundedCornerShape(9.dp)
                                )
                                .clickable { pickedYear = yr }
                                .padding(horizontal = 13.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = yr.toString(),
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) c.onPrimary else c.onSurface
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                SheetFieldLabel("Pilih Bulan")
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (rowIdx in 0 until 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (colIdx in 0 until 4) {
                                val mNum = rowIdx * 4 + colIdx + 1
                                val selected = mNum == pickedMonth
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (selected) c.primary else c.surfaceLow)
                                        .border(
                                            1.dp,
                                            if (selected) c.primary else c.outlineVariant,
                                            RoundedCornerShape(9.dp)
                                        )
                                        .clickable { pickedMonth = mNum }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = PICKER_MONTH_LABELS[mNum - 1],
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) c.onPrimary else c.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                if (includeDayPicker) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SheetFieldLabel("Pilih Hari")
                        if (allowAllDaysOption) {
                            val allSelected = pickedDay == null
                            Text(
                                text = "Semua Hari",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (allSelected) c.onPrimary else c.onSurfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (allSelected) c.primary else c.surfaceLow)
                                    .border(
                                        1.dp,
                                        if (allSelected) c.primary else c.outlineVariant,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { pickedDay = null }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        var dayCursor = 1
                        while (dayCursor <= daysInMonth) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                for (col in 0 until 7) {
                                    if (dayCursor <= daysInMonth) {
                                        val d = dayCursor++
                                        val selected = pickedDay == d
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (selected) c.primary else c.surfaceLow)
                                                .border(
                                                    1.dp,
                                                    if (selected) c.primary else c.outlineVariant,
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable { pickedDay = d }
                                                .padding(vertical = 7.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = d.toString(),
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) c.onPrimary else c.onSurface
                                            )
                                        }
                                    } else {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = c.outlineVariant)
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecondaryActionButton(
                        text = "Batal",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryActionButton(
                        text = "Terapkan",
                        onClick = { onConfirm(pickedYear, pickedMonth, pickedDay) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
