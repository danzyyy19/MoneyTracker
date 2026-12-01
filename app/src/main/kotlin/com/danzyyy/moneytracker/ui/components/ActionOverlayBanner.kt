package com.danzyyy.moneytracker.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.ui.NotifyKind
import com.danzyyy.moneytracker.ui.OverlayNotification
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
            NotifyKind.SUCCESS -> Triple(c.income, c.incomeContainer, c.onIncomeContainer)
            NotifyKind.ERROR -> Triple(c.error, c.errorContainer, c.onErrorContainer)
            NotifyKind.INFO, NotifyKind.DOWNLOADING -> {
                val infoAccent = if (c.isDark) c.headerArc else c.primary
                Triple(infoAccent, c.primaryContainer, c.onPrimaryContainer)
            }
        }

        val cardBg = if (c.isDark) c.headerBg else c.surfaceLowest
        val borderColor = if (c.isDark) {
            accentColor.copy(alpha = 0.50f)
        } else {
            accentColor.copy(alpha = 0.32f)
        }
        val titleColor = if (c.isDark) c.headerFg else c.onSurface
        val msgColor = if (c.isDark) c.headerMuted else c.onSurfaceVariant
        val actionBg = if (c.isDark && item.kind != NotifyKind.SUCCESS && item.kind != NotifyKind.ERROR) {
            c.headerArc
        } else {
            accentColor
        }
        val actionFg = if (actionBg == c.headerArc) Color(0xFF171307) else Color(0xFFFFFFFF)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (applyStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 10.dp, shape = RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardBg)
                    .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                    .clickable(onClick = onDismiss)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 13.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (c.isDark) accentColor.copy(alpha = 0.16f) else badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        NotifyVectorIcon(
                            kind = item.kind,
                            color = if (c.isDark) accentColor else badgeFg,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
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
                                .clip(RoundedCornerShape(9.dp))
                                .background(actionBg)
                                .clickable { onActionClick(item) }
                                .padding(horizontal = 11.dp, vertical = 7.dp),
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
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(c.surfaceContainer.copy(alpha = if (c.isDark) 0.25f else 0.7f))
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            CloseVector(color = msgColor, modifier = Modifier.size(13.dp))
                        }
                    }
                }

                if (item.progressPct != null) {
                    val ratio = (item.progressPct.coerceIn(0, 100)) / 100f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 13.dp)
                            .padding(bottom = 10.dp)
                            .height(5.dp)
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

@Composable
private fun NotifyVectorIcon(
    kind: NotifyKind,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val stroke = Stroke(width = 2.3f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (kind) {
            NotifyKind.SUCCESS -> {
                val p = Path().apply {
                    moveTo(5.5f * s, 12.5f * s)
                    lineTo(10f * s, 17f * s)
                    lineTo(18.5f * s, 7.5f * s)
                }
                drawPath(p, color, style = stroke)
            }
            NotifyKind.ERROR -> {
                drawLine(color, Offset(6.5f * s, 6.5f * s), Offset(17.5f * s, 17.5f * s), strokeWidth = 2.3f * s, cap = StrokeCap.Round)
                drawLine(color, Offset(17.5f * s, 6.5f * s), Offset(6.5f * s, 17.5f * s), strokeWidth = 2.3f * s, cap = StrokeCap.Round)
            }
            NotifyKind.INFO -> {
                drawLine(color, Offset(12f * s, 10.5f * s), Offset(12f * s, 17.5f * s), strokeWidth = 2.3f * s, cap = StrokeCap.Round)
                drawCircle(color, radius = 1.6f * s, center = Offset(12f * s, 6.5f * s))
            }
            NotifyKind.DOWNLOADING -> {
                val arrow = Path().apply {
                    moveTo(12f * s, 4.5f * s); lineTo(12f * s, 15.5f * s)
                    moveTo(8f * s, 11.5f * s); lineTo(12f * s, 15.5f * s); lineTo(16f * s, 11.5f * s)
                    moveTo(5f * s, 19.5f * s); lineTo(19f * s, 19.5f * s)
                }
                drawPath(arrow, color, style = stroke)
            }
        }
    }
}
