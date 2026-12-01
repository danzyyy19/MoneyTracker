package com.danzyyy.moneytracker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType
import com.danzyyy.moneytracker.ui.theme.MoneyMotion
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.tactileClickable

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val c = MoneyTheme.colors
    val haptics = LocalHapticFeedback.current
    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = c.primary,
            contentColor = c.onPrimary,
            disabledContainerColor = c.surfaceContainer,
            disabledContentColor = c.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showTrailingChevron: Boolean = false
) {
    val c = MoneyTheme.colors
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = c.surfaceContainer,
            contentColor = c.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        modifier = modifier.heightIn(min = 40.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (showTrailingChevron) {
            Spacer(Modifier.width(4.dp))
            ChevronVector(color = c.onSurfaceVariant, pointingLeft = false, sizeDp = 13.dp)
        }
    }
}

@Composable
fun HeaderIconButton(
    onClick: () -> Unit,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    showBadgeDot: Boolean = false,
    content: @Composable () -> Unit
) {
    val c = MoneyTheme.colors
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(c.headerChip)
            .border(1.dp, c.headerBorder, RoundedCornerShape(12.dp))
            .semantics { contentDescription = contentDescriptionText }
            .tactileClickable(haptic = true, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
        if (showBadgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(c.headerArc)
            )
        }
    }
}

@Composable
fun PocketTabStrip(
    tabs: List<Pair<String, String>>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    val c = MoneyTheme.colors
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.headerBg)
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEach { (id, label) ->
            val selected = id == selectedId
            val isAdd = id == "__add__"
            val bgColor by animateColorAsState(
                targetValue = when {
                    selected -> c.headerArc
                    isAdd -> Color.Transparent
                    else -> c.headerChip
                },
                animationSpec = MoneyMotion.fastTween(),
                label = "pocketBg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (selected) c.headerArc else c.headerBorder,
                animationSpec = MoneyMotion.fastTween(),
                label = "pocketBorder"
            )
            val textColor by animateColorAsState(
                targetValue = when {
                    selected -> Color(0xFF171307)
                    isAdd -> c.headerArc
                    else -> c.headerFg
                },
                animationSpec = MoneyMotion.fastTween(),
                label = "pocketText"
            )
            Box(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                    .tactileClickable(onClick = { onSelect(id) })
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SegmentedToggleRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceContainer)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            val itemBg by animateColorAsState(
                targetValue = if (selected) c.surfaceLowest else Color.Transparent,
                animationSpec = MoneyMotion.fastTween(),
                label = "segBg"
            )
            val itemFg by animateColorAsState(
                targetValue = if (selected) c.onSurface else c.onSurfaceVariant,
                animationSpec = MoneyMotion.fastTween(),
                label = "segFg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(itemBg)
                    .clickable(role = Role.Tab) { onSelect(idx) }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = itemFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Clean typographic badge for installment plan kind (replaces raw "[Barang]" / "[Loan]" prefixes).
 */
@Composable
fun PlanKindBadge(
    kind: CreditPlanKind,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    val isLoan = kind == CreditPlanKind.LOAN_ON_APP
    StatusPill(
        text = if (isLoan) "Pinjaman" else "Barang",
        containerColor = if (isLoan) c.badgeLoanBg else c.badgeGoodsBg,
        contentColor = if (isLoan) c.badgeLoanFg else c.badgeGoodsFg,
        modifier = modifier
    )
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(containerColor)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GuidedEmptyState(
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.surfaceLow)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = c.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant
            )
        }
        SecondaryActionButton(
            text = actionLabel,
            onClick = onAction,
            showTrailingChevron = true
        )
    }
}

@Composable
fun TransactionRow(
    tx: TransactionRecord,
    accountLabel: String,
    currencySymbol: String,
    masked: Boolean,
    onClick: () -> Unit,
    compact: Boolean = false
) {
    val c = MoneyTheme.colors
    val amountColor = when (tx.type) {
        TxType.INCOME -> c.income
        TxType.EXPENSE -> c.onSurface
        TxType.TRANSFER -> c.onSurfaceVariant
    }
    val signedText = when (tx.type) {
        TxType.TRANSFER -> MoneyCalculator.formatMoney(tx.amount, currencySymbol, signed = false, masked = masked)
        else -> MoneyCalculator.formatMoney(tx.signedAmount, currencySymbol, signed = true, masked = masked)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (compact) 60.dp else 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
            CategoryVector(iconKey = tx.iconKey, modifier = Modifier.size(20.dp))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = tx.title,
                style = MaterialTheme.typography.titleSmall,
                color = c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusPill(
                    text = accountLabel,
                    containerColor = c.surfaceLow,
                    contentColor = c.onSurfaceVariant
                )
                Text(
                    text = MoneyCalculator.formatTime(tx.occurredAtMillis),
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = c.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }

        Text(
            text = signedText,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Bold
            ),
            color = amountColor,
            maxLines = 1
        )
    }
}

@Composable
fun FlatProgressTrack(
    progress: Float,
    fillColor: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = MoneyTheme.colors.barTrack
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = MoneyMotion.chartTween(),
        label = "progressFill"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.coerceAtLeast(0.02f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(fillColor)
            )
        }
    }
}

@Composable
fun SectionBand() {
    val c = MoneyTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(c.surface)
    )
}

@Composable
fun SurfaceCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = MoneyTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.surfaceLowest)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        content()
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = c.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            Spacer(Modifier.width(8.dp))
            SecondaryActionButton(
                text = actionLabel,
                onClick = onAction
            )
        }
    }
}

@Composable
fun FilterTagChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    val bg by animateColorAsState(
        targetValue = if (selected) c.primary else c.surfaceLow,
        animationSpec = MoneyMotion.fastTween(),
        label = "chipBg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) c.primary else c.outlineVariant,
        animationSpec = MoneyMotion.fastTween(),
        label = "chipBorder"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) c.onPrimary else c.onSurface,
        animationSpec = MoneyMotion.fastTween(),
        label = "chipFg"
    )
    Box(
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .tactileClickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

data class DropdownOption<out T>(
    val value: T,
    val label: String,
    val subtitle: String? = null,
    val isAccentAction: Boolean = false
)

/**
 * Compact, banking-grade filter dropdown pill (replaces cluttered horizontal chip strips).
 */
@Composable
fun <T> FilterDropdownButton(
    selectedValue: T,
    options: List<DropdownOption<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    isFiltered: Boolean = false,
    placeholder: String = "Pilih"
) {
    val c = MoneyTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val selectedOption = options.firstOrNull { it.value == selectedValue }
    val bg by animateColorAsState(
        targetValue = if (isFiltered) c.primaryContainer else c.surfaceLow,
        animationSpec = MoneyMotion.fastTween(),
        label = "ddBg"
    )
    val border by animateColorAsState(
        targetValue = if (isFiltered) c.primary.copy(alpha = 0.55f) else c.outlineVariant,
        animationSpec = MoneyMotion.fastTween(),
        label = "ddBorder"
    )
    val fg by animateColorAsState(
        targetValue = if (isFiltered) c.onPrimaryContainer else c.onSurface,
        animationSpec = MoneyMotion.fastTween(),
        label = "ddFg"
    )

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bg)
                .border(1.dp, border, RoundedCornerShape(10.dp))
                .tactileClickable(onClick = { expanded = true })
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = selectedOption?.label ?: placeholder,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isFiltered) FontWeight.Bold else FontWeight.SemiBold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(6.dp))
            ChevronDownVector(color = if (isFiltered) fg else c.onSurfaceVariant, sizeDp = 13.dp)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = c.surfaceLowest
        ) {
            options.forEachIndexed { idx, opt ->
                val isSelected = opt.value == selectedValue && !opt.isAccentAction
                if (opt.isAccentAction && idx > 0) {
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                }
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = opt.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = when {
                                        opt.isAccentAction -> FontWeight.Bold
                                        isSelected -> FontWeight.Bold
                                        else -> FontWeight.Medium
                                    },
                                    color = when {
                                        opt.isAccentAction -> c.primary
                                        isSelected -> c.primary
                                        else -> c.onSurface
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!opt.subtitle.isNullOrBlank()) {
                                    Text(
                                        text = opt.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = c.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(c.primary)
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(opt.value)
                    }
                )
            }
        }
    }
}

/**
 * Dark-header dropdown selector (e.g., Account/Wallet switcher inside the Beranda header).
 */
@Composable
fun <T> DarkHeaderDropdownPill(
    selectedValue: T,
    options: List<DropdownOption<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    fallbackLabel: String = "Semua"
) {
    val c = MoneyTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val selectedOption = options.firstOrNull { it.value == selectedValue }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .heightIn(min = 38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(c.headerBg)
                .border(1.dp, c.headerBorder, RoundedCornerShape(10.dp))
                .tactileClickable(onClick = { expanded = true })
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = selectedOption?.label ?: fallbackLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = c.headerFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            ChevronDownVector(color = c.headerArc, sizeDp = 12.dp)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = c.surfaceLowest
        ) {
            options.forEachIndexed { idx, opt ->
                val isSelected = opt.value == selectedValue && !opt.isAccentAction
                if (opt.isAccentAction && idx > 0) {
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                }
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = opt.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected || opt.isAccentAction) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected || opt.isAccentAction) c.primary else c.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!opt.subtitle.isNullOrBlank()) {
                                    Text(
                                        text = opt.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = c.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(c.primary)
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(opt.value)
                    }
                )
            }
        }
    }
}

/**
 * Full-width dropdown field for bottom-sheet forms (replaces horizontal chip rows in sheets).
 */
@Composable
fun <T> FormDropdownField(
    selectedValue: T,
    options: List<DropdownOption<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Pilih"
) {
    val c = MoneyTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val selectedOption = options.firstOrNull { it.value == selectedValue }

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(c.surfaceLow)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                .tactileClickable(onClick = { expanded = true })
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = selectedOption?.label ?: placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = c.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!selectedOption?.subtitle.isNullOrBlank()) {
                    Text(
                        text = selectedOption?.subtitle.orEmpty(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = c.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            ChevronDownVector(color = c.onSurfaceVariant, sizeDp = 14.dp)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = c.surfaceLowest
        ) {
            options.forEachIndexed { idx, opt ->
                val isSelected = opt.value == selectedValue && !opt.isAccentAction
                if (opt.isAccentAction && idx > 0) {
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                }
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = opt.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected || opt.isAccentAction) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected || opt.isAccentAction) c.primary else c.onSurface
                            )
                            if (!opt.subtitle.isNullOrBlank()) {
                                Text(
                                    text = opt.subtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = c.onSurfaceVariant
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(opt.value)
                    }
                )
            }
        }
    }
}
