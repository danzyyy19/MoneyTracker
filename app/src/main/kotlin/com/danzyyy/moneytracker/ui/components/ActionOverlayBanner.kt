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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
        val accentColor = when (item.kind) {
            NotifyKind.SUCCESS -> c.income
            NotifyKind.ERROR -> c.error
            NotifyKind.INFO, NotifyKind.DOWNLOADING -> c.headerArc
        }
        val cardBg = if (c.isDark) Color(0xFF1E222A) else Color(0xFF161920)
        val fgColor = Color(0xFFF6F7F9)
        val mutedColor = Color(0xFFB5BCC7)
        val badgeBg = accentColor.copy(alpha = 0.18f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (applyStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 10.dp, shape = RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(cardBg)
                    .border(1.2.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onDismiss)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .fillMaxHeight()
                            .background(accentColor)
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            NotifyVectorIcon(
                                kind = item.kind,
                                color = accentColor,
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
                                color = accentColor,
                                maxLines = 1
                            )
                            Text(
                                text = item.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = fgColor,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!item.actionLabel.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(accentColor)
                                    .clickable { onActionClick(item) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.actionLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF14171D),
                                    maxLines = 1
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onDismiss),
                                contentAlignment = Alignment.Center
                            ) {
                                CloseVector(color = mutedColor, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                if (item.progressPct != null) {
                    val ratio = (item.progressPct.coerceIn(0, 100)) / 100f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .fillMaxHeight()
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
