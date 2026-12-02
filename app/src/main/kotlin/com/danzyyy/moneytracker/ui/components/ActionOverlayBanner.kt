package com.danzyyy.moneytracker.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.ui.NotifyKind
import com.danzyyy.moneytracker.ui.OverlayNotification
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme

@Composable
fun ActionOverlayBanner(
    notification: OverlayNotification?,
    onActionClick: (OverlayNotification) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    applyStatusBarPadding: Boolean = true
) {
    val c = MoneyTheme.colors

    AnimatedVisibility(
        visible = notification != null,
        enter = slideInVertically { -it - 40 } + fadeIn(),
        exit = slideOutVertically { -it - 40 } + fadeOut(),
        modifier = modifier.fillMaxWidth()
    ) {
        val item = notification ?: return@AnimatedVisibility

        val (accentColor, badgeBg, badgeFg) = when (item.kind) {
            NotifyKind.SUCCESS -> Triple(c.positive, c.incomeContainer, c.onIncomeContainer)
            NotifyKind.ERROR -> Triple(c.negative, c.errorContainer, c.onErrorContainer)
            NotifyKind.INFO, NotifyKind.DOWNLOADING -> {
                val infoAccent = if (c.isDark) c.accent else c.primary
                Triple(infoAccent, c.primaryContainer, c.onPrimaryContainer)
            }
        }

        val cardBg = if (c.isDark) c.headerBg else c.container
        val borderColor = accentColor.copy(alpha = if (c.isDark) 0.55f else 0.35f)
        val titleColor = if (c.isDark) c.headerFg else c.onSurface
        val msgColor = if (c.isDark) c.headerMuted else c.onSurfaceVariant
        val (actionBg, actionFg) = when (item.kind) {
            NotifyKind.SUCCESS -> c.positive to c.onPositive
            NotifyKind.ERROR -> c.negative to c.onNegative
            NotifyKind.INFO, NotifyKind.DOWNLOADING -> {
                if (c.isDark) c.accent to c.onAccent else c.primary to c.onPrimary
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (applyStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
                .padding(horizontal = MoneySpacing.md, vertical = MoneySpacing.xs)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MoneyRadius.lgShape)
                    .background(cardBg)
                    .border(MoneySpacing.borderWidth, borderColor, MoneyRadius.lgShape)
                    .clickable(onClick = onDismiss)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MoneySpacing.sm, vertical = MoneySpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(MoneyRadius.mdShape)
                            .background(if (c.isDark) accentColor.copy(alpha = 0.16f) else badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            resId = AppIcons.forNotifyKind(item.kind),
                            tint = if (c.isDark) accentColor else badgeFg,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = titleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = msgColor,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (!item.actionLabel.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = MoneySpacing.touchTarget)
                                .clip(MoneyRadius.smShape)
                                .background(actionBg)
                                .clickable(role = Role.Button) { onActionClick(item) }
                                .padding(horizontal = MoneySpacing.sm, vertical = MoneySpacing.xs),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.actionLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = actionFg,
                                maxLines = 1
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(MoneySpacing.touchTarget)
                                .semantics { contentDescription = "Tutup notifikasi" }
                                .clickable(role = Role.Button, onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(c.surfaceContainer.copy(alpha = if (c.isDark) 0.30f else 0.75f)),
                                contentAlignment = Alignment.Center
                            ) {
                                AppIcon(
                                    resId = AppIcons.Close,
                                    tint = msgColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (item.progressPct != null) {
                    val ratio = (item.progressPct.coerceIn(0, 100)) / 100f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MoneySpacing.sm)
                            .padding(bottom = MoneySpacing.sm)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (c.isDark) c.headerChip else c.barTrack)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                    }
                }
            }
        }
    }
}
