package com.danzyyy.moneytracker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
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
        shape = MoneyRadius.mdShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = c.primary,
            contentColor = c.onPrimary,
            disabledContainerColor = c.surfaceContainer,
            disabledContentColor = c.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = MoneySpacing.md, vertical = 6.dp),
        modifier = modifier.heightIn(min = 42.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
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
        shape = MoneyRadius.mdShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = c.surfaceContainer,
            contentColor = c.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = modifier.heightIn(min = 38.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (showTrailingChevron) {
            Spacer(Modifier.width(MoneySpacing.xxs))
            ChevronVector(color = c.onSurfaceVariant, pointingLeft = false, sizeDp = 13.dp)
        }
    }
}

/**
 * Tombol sekunder tonal + border kontras tinggi di atas kartu hero gelap (Fase 2.1).
 */
@Composable
fun HeroSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val c = MoneyTheme.colors
    Row(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(MoneyRadius.mdShape)
            .background(c.headerSecondaryBg)
            .border(MoneySpacing.borderWidth, c.headerSecondaryBorder, MoneyRadius.mdShape)
            .tactileClickable(haptic = true, onClick = onClick)
            .padding(horizontal = MoneySpacing.sm, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(MoneySpacing.xs))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = c.headerSecondaryFg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
            .size(MoneySpacing.touchTarget)
            .clip(MoneyRadius.mdShape)
            .background(c.headerSecondaryBg)
            .border(MoneySpacing.borderWidth, c.headerSecondaryBorder, MoneyRadius.mdShape)
            .semantics { contentDescription = contentDescriptionText }
            .tactileClickable(haptic = true, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
        if (showBadgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(MoneySpacing.xs)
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
            .padding(horizontal = MoneySpacing.screenHorizontal, vertical = MoneySpacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
    ) {
        tabs.forEach { (id, label) ->
            val selected = id == selectedId
            val isAdd = id == "__add__"
            val bgColor by animateColorAsState(
                targetValue = when {
                    selected -> c.accent
                    isAdd -> Color.Transparent
                    else -> c.headerSecondaryBg
                },
                animationSpec = MoneyMotion.fastTween(),
                label = "pocketBg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (selected) c.accent else c.headerSecondaryBorder,
                animationSpec = MoneyMotion.fastTween(),
                label = "pocketBorder"
            )
            val textColor by animateColorAsState(
                targetValue = when {
                    selected -> c.onAccent
                    isAdd -> c.accent
                    else -> c.headerSecondaryFg
                },
                animationSpec = MoneyMotion.fastTween(),
                label = "pocketText"
            )
            Box(
                modifier = Modifier
                    .heightIn(min = MoneySpacing.touchTarget)
                    .clip(MoneyRadius.smShape)
                    .background(bgColor)
                    .border(MoneySpacing.borderWidth, borderColor, MoneyRadius.smShape)
                    .tactileClickable(onClick = { onSelect(id) })
                    .padding(horizontal = MoneySpacing.md, vertical = MoneySpacing.xs),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Segmented control resmi Material 3 (SingleChoiceSegmentedButtonRow + SegmentedButton, target 48dp).
 */
@Composable
fun SegmentedToggleRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    SingleChoiceSegmentedButtonRow(
        modifier = modifier.fillMaxWidth()
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            SegmentedButton(
                selected = selected,
                onClick = { onSelect(idx) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = idx,
                    count = options.size,
                    baseShape = MoneyRadius.mdShape
                ),
                icon = {},
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = c.primaryContainer,
                    activeContentColor = c.onPrimaryContainer,
                    activeBorderColor = c.primary,
                    inactiveContainerColor = c.surfaceLow,
                    inactiveContentColor = c.onSurfaceVariant,
                    inactiveBorderColor = c.outlineVariant
                ),
                modifier = Modifier.heightIn(min = MoneySpacing.touchTarget)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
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
    val (label, bg, fg) = when (kind) {
        CreditPlanKind.LOAN_ON_APP -> Triple("Pinjaman", c.badgeLoanBg, c.badgeLoanFg)
        CreditPlanKind.CICILAN_BARANG -> Triple("Cicilan", c.badgeGoodsBg, c.badgeGoodsFg)
        CreditPlanKind.BELANJA_RETAIL -> Triple("Bayar 1x", c.primaryContainer, c.onPrimaryContainer)
    }
    StatusPill(
        text = label,
        containerColor = bg,
        contentColor = fg,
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
            .clip(MoneyRadius.smShape)
            .background(containerColor)
            .padding(horizontal = MoneySpacing.xs, vertical = MoneySpacing.xxs),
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
            .clip(MoneyRadius.lgShape)
            .background(c.surfaceLow)
            .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
            .padding(MoneySpacing.cardPadding),
        verticalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)) {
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionRow(
    tx: TransactionRecord,
    accountLabel: String,
    currencySymbol: String,
    masked: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    isSelected: Boolean = false,
    compact: Boolean = false
) {
    val c = MoneyTheme.colors
    val isCardPayment = tx.isCreditPayment || MoneyCalculator.isCreditOrInstallmentExpense(tx)
    val amountColor = when (tx.type) {
        TxType.INCOME -> c.income
        TxType.EXPENSE -> c.onSurface
        TxType.TRANSFER -> c.onSurfaceVariant
    }
    val signedText = when (tx.type) {
        TxType.TRANSFER -> MoneyCalculator.formatMoney(tx.amount, currencySymbol, signed = false, masked = masked)
        else -> MoneyCalculator.formatMoney(tx.signedAmount, currencySymbol, signed = true, masked = masked)
    }

    val rowModifier = if (onLongClick != null) {
        Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
    } else {
        Modifier.clickable(onClick = onClick)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isSelected) c.primaryContainer.copy(alpha = 0.45f) else c.surfaceLowest)
            .heightIn(min = if (compact) 60.dp else 64.dp)
            .then(rowModifier)
            .padding(horizontal = MoneySpacing.screenHorizontal, vertical = MoneySpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(MoneyRadius.mdShape)
                .background(
                    when {
                        isSelected -> c.primary
                        isCardPayment -> c.primaryContainer
                        else -> c.icoBg
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                isSelected -> AppIcon(resId = AppIcons.Check, tint = c.onPrimary, modifier = Modifier.size(20.dp))
                isCardPayment -> AppIcon(resId = AppIcons.CreditCard, tint = c.onPrimaryContainer, modifier = Modifier.size(20.dp))
                else -> CategoryVector(iconKey = tx.iconKey, modifier = Modifier.size(20.dp))
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)
        ) {
            Text(
                text = tx.title,
                style = MaterialTheme.typography.titleSmall,
                color = c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildString {
                    append(accountLabel)
                    if (isCardPayment) append(" · Bayar kartu")
                    append(" · ")
                    append(MoneyCalculator.formatTime(tx.occurredAtMillis))
                },
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = c.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
            .clip(MoneyRadius.lgShape)
            .background(c.surfaceLowest)
            .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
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
            .heightIn(min = MoneySpacing.touchTarget)
            .clip(MoneyRadius.smShape)
            .background(bg)
            .border(MoneySpacing.borderWidth, border, MoneyRadius.smShape)
            .tactileClickable(onClick = onClick)
            .padding(horizontal = MoneySpacing.md, vertical = MoneySpacing.xs),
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
 * Dropdown filter modern bergaya perbankan dengan modal picker rapi, ikon centang, dan animasi caret.
 */
@Composable
fun <T> FilterDropdownButton(
    selectedValue: T,
    options: List<DropdownOption<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    isFiltered: Boolean = false,
    placeholder: String = "Pilih",
    sheetTitle: String = placeholder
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
        targetValue = if (isFiltered) c.primary.copy(alpha = 0.65f) else c.outlineVariant,
        animationSpec = MoneyMotion.fastTween(),
        label = "ddBorder"
    )
    val fg by animateColorAsState(
        targetValue = if (isFiltered) c.onPrimaryContainer else c.onSurface,
        animationSpec = MoneyMotion.fastTween(),
        label = "ddFg"
    )
    val caretRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = MoneyMotion.fastTween(),
        label = "ddCaret"
    )

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 42.dp)
                .clip(MoneyRadius.mdShape)
                .background(bg)
                .border(MoneySpacing.borderWidth, border, MoneyRadius.mdShape)
                .tactileClickable(haptic = true, onClick = { expanded = true })
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (isFiltered) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(c.primary)
                    )
                }
                Text(
                    text = selectedOption?.label ?: placeholder,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isFiltered) FontWeight.Bold else FontWeight.SemiBold,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(6.dp))
            Box(modifier = Modifier.rotate(caretRotation)) {
                ChevronDownVector(color = if (isFiltered) fg else c.onSurfaceVariant, sizeDp = 13.dp)
            }
        }

        if (expanded) {
            SelectorPickerDialog(
                title = sheetTitle,
                selectedValue = selectedValue,
                options = options,
                onSelect = {
                    expanded = false
                    onSelect(it)
                },
                onDismiss = { expanded = false }
            )
        }
    }
}

/**
 * Dropdown gelap untuk header Beranda (pemilih rekening/dompet) dengan modal picker modern.
 */
@Composable
fun <T> DarkHeaderDropdownPill(
    selectedValue: T,
    options: List<DropdownOption<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    fallbackLabel: String = "Semua",
    sheetTitle: String = "Pilih Rekening"
) {
    val c = MoneyTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val selectedOption = options.firstOrNull { it.value == selectedValue }
    val caretRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = MoneyMotion.fastTween(),
        label = "darkDdCaret"
    )

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .heightIn(min = 38.dp)
                .clip(MoneyRadius.mdShape)
                .background(c.headerSecondaryBg)
                .border(MoneySpacing.borderWidth, c.headerSecondaryBorder, MoneyRadius.mdShape)
                .tactileClickable(haptic = true, onClick = { expanded = true })
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
        ) {
            Text(
                text = selectedOption?.label ?: fallbackLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = c.headerSecondaryFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(modifier = Modifier.rotate(caretRotation)) {
                ChevronDownVector(color = c.headerArc, sizeDp = 13.dp)
            }
        }

        if (expanded) {
            SelectorPickerDialog(
                title = sheetTitle,
                selectedValue = selectedValue,
                options = options,
                onSelect = {
                    expanded = false
                    onSelect(it)
                },
                onDismiss = { expanded = false }
            )
        }
    }
}

/**
 * Dropdown lebar penuh untuk formulir bottom sheet dengan modal picker rapi & anti-terpotong.
 */
@Composable
fun <T> FormDropdownField(
    selectedValue: T,
    options: List<DropdownOption<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Pilih",
    sheetTitle: String = placeholder
) {
    val c = MoneyTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val selectedOption = options.firstOrNull { it.value == selectedValue }
    val caretRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = MoneyMotion.fastTween(),
        label = "formDdCaret"
    )

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp)
                .clip(MoneyRadius.mdShape)
                .background(c.surfaceLow)
                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.mdShape)
                .tactileClickable(haptic = true, onClick = { expanded = true })
                .padding(horizontal = 14.dp, vertical = 10.dp),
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
            Box(modifier = Modifier.rotate(caretRotation)) {
                ChevronDownVector(color = c.onSurfaceVariant, sizeDp = 14.dp)
            }
        }

        if (expanded) {
            SelectorPickerDialog(
                title = sheetTitle,
                selectedValue = selectedValue,
                options = options,
                onSelect = {
                    expanded = false
                    onSelect(it)
                },
                onDismiss = { expanded = false }
            )
        }
    }
}

/**
 * Dialog picker pilihan yang lega, elegan, dengan pencarian otomatis bila opsi banyak.
 */
@Composable
private fun <T> SelectorPickerDialog(
    title: String,
    selectedValue: T,
    options: List<DropdownOption<T>>,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    val c = MoneyTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    val showSearch = options.size > 6
    val filteredOptions = remember(options, searchQuery) {
        if (searchQuery.isBlank()) options
        else options.filter {
            it.isAccentAction ||
                it.label.contains(searchQuery.trim(), ignoreCase = true) ||
                (it.subtitle?.contains(searchQuery.trim(), ignoreCase = true) == true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(MoneyRadius.lgShape)
                .background(c.surfaceLowest)
                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(MoneyRadius.smShape)
                        .background(c.surfaceLow)
                        .tactileClickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    CloseVector(color = c.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }

            if (showSearch) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 40.dp)
                        .clip(MoneyRadius.mdShape)
                        .background(c.surfaceLow)
                        .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.mdShape)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SearchVector(color = c.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Cari pilihan...",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = c.onSurface),
                            cursorBrush = SolidColor(c.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filteredOptions.forEachIndexed { idx, opt ->
                    val isSelected = opt.value == selectedValue && !opt.isAccentAction
                    if (opt.isAccentAction && idx > 0) {
                        HorizontalDivider(
                            color = c.outlineVariant,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MoneyRadius.mdShape)
                            .background(
                                when {
                                    isSelected -> c.primaryContainer
                                    opt.isAccentAction -> c.surfaceLow
                                    else -> Color.Transparent
                                }
                            )
                            .border(
                                width = if (isSelected) 1.dp else 0.dp,
                                color = if (isSelected) c.primary.copy(alpha = 0.45f) else Color.Transparent,
                                shape = MoneyRadius.mdShape
                            )
                            .tactileClickable(haptic = true, onClick = { onSelect(opt.value) })
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = opt.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected || opt.isAccentAction) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    opt.isAccentAction -> c.primary
                                    isSelected -> c.onPrimaryContainer
                                    else -> c.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!opt.subtitle.isNullOrBlank()) {
                                Text(
                                    text = opt.subtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = if (isSelected) c.onPrimaryContainer.copy(alpha = 0.8f) else c.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(c.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                AppIcon(
                                    resId = AppIcons.Check,
                                    tint = c.onPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
