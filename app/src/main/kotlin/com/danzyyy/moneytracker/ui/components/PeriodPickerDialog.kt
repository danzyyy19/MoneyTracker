package com.danzyyy.moneytracker.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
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
    AppIcon(
        resId = AppIcons.ChevronDown,
        tint = color,
        modifier = Modifier.size(sizeDp)
    )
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
            .heightIn(min = MoneySpacing.touchTarget)
            .clip(MoneyRadius.mdShape)
            .background(c.headerSecondaryBg)
            .border(MoneySpacing.borderWidth, c.headerSecondaryBorder, MoneyRadius.mdShape)
            .clickable(onClick = onClick)
            .padding(horizontal = MoneySpacing.sm, vertical = MoneySpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.SemiBold
            ),
            color = c.headerSecondaryFg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        ChevronDownVector(color = c.headerSecondaryFg, sizeDp = 14.dp)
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
            shape = MoneyRadius.lgShape,
            color = c.surfaceLowest,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MoneySpacing.md)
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
                            .padding(end = MoneySpacing.xs)
                    )
                    Text(
                        text = "Hari Ini",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = c.primary,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(MoneyRadius.smShape)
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
                            .padding(horizontal = MoneySpacing.sm, vertical = MoneySpacing.xs)
                    )
                }

                Spacer(Modifier.height(MoneySpacing.sm))
                SheetFieldLabel("Pilih Tahun")
                Spacer(Modifier.height(MoneySpacing.xs))
                LazyRow(
                    state = yearListState,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
                ) {
                    items(years, key = { it }) { yr ->
                        val selected = yr == pickedYear
                        Box(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(MoneyRadius.smShape)
                                .background(if (selected) c.primary else c.surfaceLow)
                                .border(
                                    MoneySpacing.borderWidth,
                                    if (selected) c.primary else c.outlineVariant,
                                    MoneyRadius.smShape
                                )
                                .clickable { pickedYear = yr }
                                .padding(horizontal = MoneySpacing.sm, vertical = MoneySpacing.xs),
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

                Spacer(Modifier.height(MoneySpacing.sm))
                SheetFieldLabel("Pilih Bulan")
                Spacer(Modifier.height(MoneySpacing.xs))
                Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.xs)) {
                    for (rowIdx in 0 until 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
                        ) {
                            for (colIdx in 0 until 4) {
                                val mNum = rowIdx * 4 + colIdx + 1
                                val selected = mNum == pickedMonth
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp)
                                        .clip(MoneyRadius.smShape)
                                        .background(if (selected) c.primary else c.surfaceLow)
                                        .border(
                                            MoneySpacing.borderWidth,
                                            if (selected) c.primary else c.outlineVariant,
                                            MoneyRadius.smShape
                                        )
                                        .clickable { pickedMonth = mNum }
                                        .padding(vertical = MoneySpacing.xs),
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
                    Spacer(Modifier.height(MoneySpacing.sm))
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
                                    .clip(MoneyRadius.smShape)
                                    .background(if (allSelected) c.primary else c.surfaceLow)
                                    .border(
                                        MoneySpacing.borderWidth,
                                        if (allSelected) c.primary else c.outlineVariant,
                                        MoneyRadius.smShape
                                    )
                                    .clickable { pickedDay = null }
                                    .padding(horizontal = MoneySpacing.sm, vertical = MoneySpacing.xs)
                            )
                        }
                    }
                    Spacer(Modifier.height(MoneySpacing.xs))
                    Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)) {
                        var dayCursor = 1
                        while (dayCursor <= daysInMonth) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)
                            ) {
                                for (col in 0 until 7) {
                                    if (dayCursor <= daysInMonth) {
                                        val d = dayCursor++
                                        val selected = pickedDay == d
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 36.dp)
                                                .clip(MoneyRadius.smShape)
                                                .background(if (selected) c.primary else c.surfaceLow)
                                                .border(
                                                    MoneySpacing.borderWidth,
                                                    if (selected) c.primary else c.outlineVariant,
                                                    MoneyRadius.smShape
                                                )
                                                .clickable { pickedDay = d }
                                                .padding(vertical = MoneySpacing.xs),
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
