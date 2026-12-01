package com.danzyyy.moneytracker.ui.components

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.TransactionRecord
import com.danzyyy.moneytracker.domain.TxType
import com.danzyyy.moneytracker.ui.theme.MoneyTheme

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val c = MoneyTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(11.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = c.primary,
            contentColor = c.onPrimary,
            disabledContainerColor = c.surfaceContainer,
            disabledContentColor = c.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 11.dp),
        modifier = modifier.heightIn(min = 46.dp)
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
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = c.surfaceContainer,
            contentColor = c.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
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
            Spacer(Modifier.width(3.dp))
            ChevronVector(color = c.onSurfaceVariant, pointingLeft = false, sizeDp = 13.dp)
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
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        tabs.forEach { (id, label) ->
            val selected = id == selectedId
            val isAdd = id == "__add__"
            Box(
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        when {
                            selected -> c.headerArc
                            isAdd -> Color.Transparent
                            else -> c.headerChip
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) c.headerArc else c.headerBorder,
                        shape = RoundedCornerShape(9.dp)
                    )
                    .clickable { onSelect(id) }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = when {
                        selected -> Color(0xFF171307)
                        isAdd -> c.headerArc
                        else -> c.headerFg
                    },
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
            .clip(RoundedCornerShape(10.dp))
            .background(c.surfaceContainer)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) c.surfaceLowest else Color.Transparent)
                    .clickable { onSelect(idx) }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) c.onSurface else c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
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
            .heightIn(min = if (compact) 58.dp else 62.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(c.icoBg),
            contentAlignment = Alignment.Center
        ) {
            CategoryVector(iconKey = tx.iconKey, modifier = Modifier.size(20.dp))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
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
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(c.surfaceLow)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = accountLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(CircleShape)
            .background(c.barTrack)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(fillColor)
        )
    }
}

@Composable
fun SectionBand() {
    val c = MoneyTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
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
            .clip(RoundedCornerShape(14.dp))
            .background(c.surfaceLowest)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(14.dp))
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
            color = c.onSurface
        )
        if (!actionLabel.isNullOrBlank() && onAction != null) {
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
    Box(
        modifier = Modifier
            .heightIn(min = 36.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) c.primary else c.surfaceLow)
            .border(1.dp, if (selected) c.primary else c.outlineVariant, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) c.onPrimary else c.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
