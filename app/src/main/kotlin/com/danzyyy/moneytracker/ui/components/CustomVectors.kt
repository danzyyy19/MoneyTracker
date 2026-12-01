package com.danzyyy.moneytracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.AccountKind
import com.danzyyy.moneytracker.domain.CategoryIconKey
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.MainTab
import com.danzyyy.moneytracker.domain.QuickActionId
import com.danzyyy.moneytracker.ui.theme.MoneyTheme

@Composable
fun BrandLogoMark(modifier: Modifier = Modifier.size(34.dp)) {
    val c = MoneyTheme.colors
    Canvas(modifier = modifier) {
        val s = size.width / 32f
        // Outer rounded dark badge
        drawRoundRect(
            color = c.headerChip,
            topLeft = Offset(1.5f * s, 1.5f * s),
            size = Size(29f * s, 29f * s),
            cornerRadius = CornerRadius(9f * s, 9f * s)
        )
        drawRoundRect(
            color = c.headerBorder,
            topLeft = Offset(1.5f * s, 1.5f * s),
            size = Size(29f * s, 29f * s),
            cornerRadius = CornerRadius(9f * s, 9f * s),
            style = Stroke(width = 1.2f * s)
        )
        // Golden peeking top card
        drawRoundRect(
            color = c.headerArc,
            topLeft = Offset(9f * s, 6.8f * s),
            size = Size(14f * s, 6.2f * s),
            cornerRadius = CornerRadius(2.4f * s, 2.4f * s)
        )
        // Crisp ivory wallet body
        drawRoundRect(
            color = Color(0xFFF7F9FC),
            topLeft = Offset(6.8f * s, 10.2f * s),
            size = Size(18.4f * s, 14.8f * s),
            cornerRadius = CornerRadius(3.2f * s, 3.2f * s)
        )
        // Right dark clasp with gold coin
        drawRoundRect(
            color = Color(0xFF161D26),
            topLeft = Offset(19.5f * s, 15.2f * s),
            size = Size(6.8f * s, 4.8f * s),
            cornerRadius = CornerRadius(2.4f * s, 2.4f * s)
        )
        drawCircle(
            color = c.headerArc,
            radius = 1.3f * s,
            center = Offset(22f * s, 17.6f * s)
        )
        // Rising growth trend inside wallet
        val trend = Path().apply {
            moveTo(9.8f * s, 20.6f * s)
            lineTo(12.5f * s, 17.2f * s)
            lineTo(14.8f * s, 19.0f * s)
            lineTo(17.8f * s, 14.5f * s)
        }
        drawPath(
            path = trend,
            color = Color(0xFF141A22),
            style = Stroke(width = 1.7f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        val arrowTip = Path().apply {
            moveTo(15.6f * s, 14.4f * s)
            lineTo(18.1f * s, 14.2f * s)
            lineTo(17.9f * s, 16.7f * s)
        }
        drawPath(
            path = arrowTip,
            color = Color(0xFF129969),
            style = Stroke(width = 1.6f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun HeaderWatermark(modifier: Modifier = Modifier) {
    val c = MoneyTheme.colors
    Canvas(modifier = modifier) {
        val center = Offset(size.width * 0.92f, size.height * 0.12f)
        drawCircle(
            color = c.headerArc.copy(alpha = 0.14f),
            radius = 48.dp.toPx(),
            center = center,
            style = Stroke(width = 1.2.dp.toPx())
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.06f),
            radius = 84.dp.toPx(),
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

@Composable
fun AccountKindVector(kind: AccountKind, modifier: Modifier = Modifier.size(21.dp)) {
    val c = MoneyTheme.colors
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val stroke = Stroke(width = 1.85f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (kind) {
            AccountKind.BANK -> {
                val roof = Path().apply {
                    moveTo(3f * s, 9.5f * s); lineTo(12f * s, 4f * s); lineTo(21f * s, 9.5f * s); close()
                }
                drawPath(roof, c.goldSoft)
                drawPath(roof, c.icoFg, style = stroke)
                drawLine(c.icoFg, Offset(6f * s, 10f * s), Offset(6f * s, 17.5f * s), strokeWidth = 1.8f * s)
                drawLine(c.icoFg, Offset(12f * s, 10f * s), Offset(12f * s, 17.5f * s), strokeWidth = 1.8f * s)
                drawLine(c.icoFg, Offset(18f * s, 10f * s), Offset(18f * s, 17.5f * s), strokeWidth = 1.8f * s)
                drawLine(c.gold, Offset(3.5f * s, 19.5f * s), Offset(20.5f * s, 19.5f * s), strokeWidth = 2.1f * s, cap = StrokeCap.Round)
            }
            AccountKind.EWALLET -> {
                drawRoundRect(c.incomeContainer, Offset(3.5f * s, 6f * s), Size(17f * s, 13f * s), CornerRadius(3f * s, 3f * s))
                drawRoundRect(c.icoFg, Offset(3.5f * s, 6f * s), Size(17f * s, 13f * s), CornerRadius(3f * s, 3f * s), style = stroke)
                drawRoundRect(c.icoFg, Offset(14.5f * s, 10.5f * s), Size(6f * s, 4f * s), CornerRadius(1.5f * s, 1.5f * s), style = stroke)
                drawCircle(c.gold, 1.2f * s, Offset(16.7f * s, 12.5f * s))
            }
            AccountKind.CASH -> {
                drawRoundRect(c.goldSoft, Offset(3f * s, 6.5f * s), Size(18f * s, 11f * s), CornerRadius(2.5f * s, 2.5f * s))
                drawRoundRect(c.icoFg, Offset(3f * s, 6.5f * s), Size(18f * s, 11f * s), CornerRadius(2.5f * s, 2.5f * s), style = stroke)
                drawCircle(c.gold, 2.6f * s, Offset(12f * s, 12f * s))
                drawCircle(c.icoFg, 2.6f * s, Offset(12f * s, 12f * s), style = Stroke(1.5f * s))
            }
        }
    }
}

@Composable
fun CreditFacilityVector(kind: CreditFacilityKind, modifier: Modifier = Modifier.size(22.dp)) {
    val c = MoneyTheme.colors
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val stroke = Stroke(width = 1.85f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (kind) {
            CreditFacilityKind.CREDIT_CARD -> {
                drawRoundRect(c.goldSoft, Offset(2.5f * s, 5f * s), Size(19f * s, 14f * s), CornerRadius(3f * s, 3f * s))
                drawRoundRect(c.icoFg, Offset(2.5f * s, 5f * s), Size(19f * s, 14f * s), CornerRadius(3f * s, 3f * s), style = stroke)
                drawLine(c.icoFg, Offset(2.5f * s, 9.5f * s), Offset(21.5f * s, 9.5f * s), strokeWidth = 2f * s)
                drawRoundRect(c.gold, Offset(5.5f * s, 12.5f * s), Size(4.2f * s, 3.2f * s), CornerRadius(1f * s, 1f * s))
                drawLine(c.icoFg, Offset(13f * s, 14.5f * s), Offset(18.5f * s, 14.5f * s), strokeWidth = 1.6f * s, cap = StrokeCap.Round)
            }
            CreditFacilityKind.PAYLATER -> {
                drawRoundRect(c.incomeContainer, Offset(3.5f * s, 4.5f * s), Size(17f * s, 15f * s), CornerRadius(3.5f * s, 3.5f * s))
                drawRoundRect(c.icoFg, Offset(3.5f * s, 4.5f * s), Size(17f * s, 15f * s), CornerRadius(3.5f * s, 3.5f * s), style = stroke)
                val bolt = Path().apply {
                    moveTo(13f * s, 7f * s)
                    lineTo(9.5f * s, 12.2f * s)
                    lineTo(12.5f * s, 12.2f * s)
                    lineTo(11f * s, 17f * s)
                    lineTo(14.8f * s, 11.5f * s)
                    lineTo(11.8f * s, 11.5f * s)
                    close()
                }
                drawPath(bolt, c.gold)
                drawPath(bolt, c.icoFg, style = Stroke(width = 1.3f * s, join = StrokeJoin.Round))
            }
        }
    }
}

@Composable
fun QuickActionVector(action: QuickActionId, modifier: Modifier = Modifier.size(20.dp)) {
    val c = MoneyTheme.colors
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val stroke = Stroke(width = 1.85f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (action) {
            QuickActionId.KELUAR -> {
                drawRoundRect(c.goldSoft, Offset(3f * s, 7f * s), Size(14f * s, 13f * s), CornerRadius(2.5f * s, 2.5f * s))
                drawRoundRect(c.icoFg, Offset(3f * s, 7f * s), Size(14f * s, 13f * s), CornerRadius(2.5f * s, 2.5f * s), style = stroke)
                drawLine(c.icoFg, Offset(3f * s, 11.5f * s), Offset(17f * s, 11.5f * s), strokeWidth = 1.5f * s)
                drawArrowTopRight(s, c.error)
            }
            QuickActionId.MASUK -> {
                drawRoundRect(c.incomeContainer, Offset(6.5f * s, 15.5f * s), Size(11f * s, 3f * s), CornerRadius(1f * s, 1f * s))
                val tray = Path().apply {
                    moveTo(4f * s, 14f * s)
                    lineTo(4f * s, 18.5f * s)
                    quadraticTo(4f * s, 21f * s, 6.5f * s, 21f * s)
                    lineTo(17.5f * s, 21f * s)
                    quadraticTo(20f * s, 21f * s, 20f * s, 18.5f * s)
                    lineTo(20f * s, 14f * s)
                }
                drawPath(tray, c.icoFg, style = stroke)
                val arrow = Path().apply {
                    moveTo(12f * s, 3f * s); lineTo(12f * s, 13.5f * s)
                    moveTo(8.5f * s, 10f * s); lineTo(12f * s, 13.5f * s); lineTo(15.5f * s, 10f * s)
                }
                drawPath(arrow, c.income, style = Stroke(2.1f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            QuickActionId.TRANSFER -> {
                val top = Path().apply { moveTo(4f * s, 8.5f * s); lineTo(19f * s, 8.5f * s); lineTo(16f * s, 5.5f * s); moveTo(19f * s, 8.5f * s); lineTo(16f * s, 11.5f * s) }
                val bot = Path().apply { moveTo(20f * s, 15.5f * s); lineTo(5f * s, 15.5f * s); lineTo(8f * s, 12.5f * s); moveTo(5f * s, 15.5f * s); lineTo(8f * s, 18.5f * s) }
                drawPath(top, c.icoFg, style = Stroke(1.9f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(bot, c.gold, style = Stroke(1.9f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            QuickActionId.CICILAN -> {
                drawRoundRect(c.goldSoft, Offset(2.5f * s, 5f * s), Size(19f * s, 14f * s), CornerRadius(3f * s, 3f * s))
                drawRoundRect(c.icoFg, Offset(2.5f * s, 5f * s), Size(19f * s, 14f * s), CornerRadius(3f * s, 3f * s), style = stroke)
                drawLine(c.icoFg, Offset(2.5f * s, 9.5f * s), Offset(21.5f * s, 9.5f * s), strokeWidth = 1.8f * s)
                drawRoundRect(c.gold, Offset(5.5f * s, 12.5f * s), Size(4f * s, 3f * s), CornerRadius(0.8f * s, 0.8f * s))
                drawLine(c.icoFg, Offset(12.5f * s, 14f * s), Offset(18.5f * s, 14f * s), strokeWidth = 1.6f * s, cap = StrokeCap.Round)
            }
            QuickActionId.TAGIHAN -> {
                val receipt = receiptPath(5.5f * s, 3.5f * s, 13f * s, 17f * s)
                drawPath(receipt, c.goldSoft)
                drawPath(receipt, c.icoFg, style = stroke)
                drawLine(c.icoFg, Offset(8.5f * s, 8.5f * s), Offset(15.5f * s, 8.5f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
                drawLine(c.icoFg, Offset(8.5f * s, 12f * s), Offset(13f * s, 12f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
                drawCircle(c.gold, radius = 1.4f * s, center = Offset(15.2f * s, 14.2f * s))
            }
            QuickActionId.TARGET -> {
                drawCircle(c.icoFg, radius = 8.5f * s, center = Offset(12f * s, 12f * s), style = stroke)
                drawCircle(c.icoFg, radius = 4.5f * s, center = Offset(12f * s, 12f * s), style = Stroke(1.5f * s))
                drawCircle(c.gold, radius = 2f * s, center = Offset(12f * s, 12f * s))
            }
            QuickActionId.HUTANG -> {
                drawLine(c.icoFg, Offset(12f * s, 4f * s), Offset(12f * s, 19f * s), strokeWidth = 1.8f * s, cap = StrokeCap.Round)
                drawLine(c.icoFg, Offset(7f * s, 20f * s), Offset(17f * s, 20f * s), strokeWidth = 1.8f * s, cap = StrokeCap.Round)
                drawLine(c.icoFg, Offset(5f * s, 8f * s), Offset(19f * s, 8f * s), strokeWidth = 1.8f * s, cap = StrokeCap.Round)
                val panL = Path().apply { moveTo(5f * s, 8f * s); lineTo(3f * s, 13f * s); lineTo(7f * s, 13f * s); close() }
                val panR = Path().apply { moveTo(19f * s, 8f * s); lineTo(17f * s, 13f * s); lineTo(21f * s, 13f * s); close() }
                drawPath(panL, c.goldSoft); drawPath(panL, c.gold, style = Stroke(1.5f * s, join = StrokeJoin.Round))
                drawPath(panR, c.goldSoft); drawPath(panR, c.gold, style = Stroke(1.5f * s, join = StrokeJoin.Round))
            }
            QuickActionId.BACKUP -> {
                drawRoundRect(c.goldSoft, Offset(4f * s, 4f * s), Size(16f * s, 16f * s), CornerRadius(3f * s, 3f * s))
                drawRoundRect(c.icoFg, Offset(4f * s, 4f * s), Size(16f * s, 16f * s), CornerRadius(3f * s, 3f * s), style = stroke)
                val sync = Path().apply {
                    moveTo(12f * s, 8f * s); lineTo(12f * s, 15.5f * s)
                    moveTo(9f * s, 12.5f * s); lineTo(12f * s, 15.5f * s); lineTo(15f * s, 12.5f * s)
                }
                drawPath(sync, c.gold, style = Stroke(2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}

@Composable
fun CategoryVector(iconKey: CategoryIconKey, modifier: Modifier = Modifier.size(18.dp)) {
    val c = MoneyTheme.colors
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val stroke = Stroke(width = 1.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (iconKey) {
            CategoryIconKey.MAKAN -> {
                val bowl = Path().apply {
                    moveTo(4f * s, 12.5f * s); lineTo(20f * s, 12.5f * s)
                    arcTo(Rect(4f * s, 4.5f * s, 20f * s, 20.5f * s), 0f, 180f, false); close()
                }
                drawPath(bowl, c.goldSoft); drawPath(bowl, c.icoFg, style = stroke)
                drawLine(c.icoFg, Offset(8.5f * s, 20.5f * s), Offset(15.5f * s, 20.5f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
                drawLine(c.icoFg, Offset(9f * s, 8.5f * s), Offset(9f * s, 6.5f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
                drawLine(c.icoFg, Offset(12f * s, 8.5f * s), Offset(12f * s, 5.5f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
                drawLine(c.icoFg, Offset(15f * s, 8.5f * s), Offset(15f * s, 6.5f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
            }
            CategoryIconKey.TAGIHAN -> {
                val receipt = receiptPath(6f * s, 3.5f * s, 12f * s, 17f * s)
                drawPath(receipt, c.goldSoft); drawPath(receipt, c.icoFg, style = stroke)
                drawLine(c.icoFg, Offset(9f * s, 8.5f * s), Offset(15f * s, 8.5f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
                drawLine(c.icoFg, Offset(9f * s, 12f * s), Offset(13f * s, 12f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
            }
            CategoryIconKey.CICILAN -> {
                drawRoundRect(c.goldSoft, Offset(2.5f * s, 5f * s), Size(19f * s, 14f * s), CornerRadius(2.8f * s, 2.8f * s))
                drawRoundRect(c.icoFg, Offset(2.5f * s, 5f * s), Size(19f * s, 14f * s), CornerRadius(2.8f * s, 2.8f * s), style = stroke)
                drawLine(c.icoFg, Offset(2.5f * s, 9.5f * s), Offset(21.5f * s, 9.5f * s), strokeWidth = 1.8f * s)
                drawRoundRect(c.gold, Offset(5.5f * s, 12.5f * s), Size(4f * s, 3f * s), CornerRadius(0.8f * s, 0.8f * s))
                drawLine(c.icoFg, Offset(12.5f * s, 14f * s), Offset(18f * s, 14f * s), strokeWidth = 1.6f * s, cap = StrokeCap.Round)
            }
            CategoryIconKey.PINJAMAN -> {
                drawRoundRect(c.incomeContainer, Offset(3f * s, 4.5f * s), Size(18f * s, 11f * s), CornerRadius(2.5f * s, 2.5f * s))
                drawRoundRect(c.icoFg, Offset(3f * s, 4.5f * s), Size(18f * s, 11f * s), CornerRadius(2.5f * s, 2.5f * s), style = stroke)
                drawCircle(c.gold, 2.2f * s, Offset(12f * s, 10f * s))
                val out = Path().apply {
                    moveTo(12f * s, 15.5f * s); lineTo(12f * s, 21f * s)
                    moveTo(9f * s, 18.5f * s); lineTo(12f * s, 21f * s); lineTo(15f * s, 18.5f * s)
                }
                drawPath(out, c.income, style = Stroke(1.9f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            CategoryIconKey.TRANSPORT -> {
                drawRoundRect(c.icoFg, Offset(4.5f * s, 4f * s), Size(15f * s, 13.5f * s), CornerRadius(3f * s, 3f * s), style = stroke)
                drawLine(c.icoFg, Offset(4.5f * s, 11.5f * s), Offset(19.5f * s, 11.5f * s), strokeWidth = 1.6f * s)
                drawCircle(c.gold, 1.1f * s, Offset(8.5f * s, 14.5f * s))
                drawCircle(c.gold, 1.1f * s, Offset(15.5f * s, 14.5f * s))
                drawLine(c.icoFg, Offset(7.5f * s, 17.5f * s), Offset(6f * s, 20.5f * s), strokeWidth = 1.8f * s, cap = StrokeCap.Round)
                drawLine(c.icoFg, Offset(16.5f * s, 17.5f * s), Offset(18f * s, 20.5f * s), strokeWidth = 1.8f * s, cap = StrokeCap.Round)
            }
            CategoryIconKey.BELANJA -> {
                val bag = Path().apply { moveTo(5.5f * s, 8.5f * s); lineTo(18.5f * s, 8.5f * s); lineTo(19.5f * s, 20f * s); lineTo(4.5f * s, 20f * s); close() }
                drawPath(bag, c.goldSoft); drawPath(bag, c.icoFg, style = stroke)
                val handle = Path().apply { moveTo(9f * s, 8.5f * s); cubicTo(9f * s, 4.5f * s, 15f * s, 4.5f * s, 15f * s, 8.5f * s) }
                drawPath(handle, c.icoFg, style = stroke)
            }
            CategoryIconKey.HIBURAN -> {
                val cup = Path().apply {
                    moveTo(5f * s, 10f * s); lineTo(16f * s, 10f * s); lineTo(16f * s, 16.5f * s)
                    quadraticTo(16f * s, 20.5f * s, 12f * s, 20.5f * s); lineTo(9f * s, 20.5f * s)
                    quadraticTo(5f * s, 20.5f * s, 5f * s, 16.5f * s); close()
                }
                drawPath(cup, c.goldSoft); drawPath(cup, c.icoFg, style = stroke)
                val ear = Path().apply { moveTo(16f * s, 11.5f * s); lineTo(17.5f * s, 11.5f * s); cubicTo(20f * s, 11.5f * s, 20f * s, 15.5f * s, 17.5f * s, 15.5f * s); lineTo(16f * s, 15.5f * s) }
                drawPath(ear, c.icoFg, style = stroke)
                drawLine(c.icoFg, Offset(8.5f * s, 6.5f * s), Offset(8.5f * s, 4.5f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
                drawLine(c.icoFg, Offset(12f * s, 6.5f * s), Offset(12f * s, 4f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
            }
            CategoryIconKey.KESEHATAN -> {
                drawRoundRect(c.goldSoft, Offset(4f * s, 4f * s), Size(16f * s, 16f * s), CornerRadius(4f * s, 4f * s))
                drawRoundRect(c.icoFg, Offset(4f * s, 4f * s), Size(16f * s, 16f * s), CornerRadius(4f * s, 4f * s), style = stroke)
                drawLine(c.error, Offset(12f * s, 8f * s), Offset(12f * s, 16f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
                drawLine(c.error, Offset(8f * s, 12f * s), Offset(16f * s, 12f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
            }
            CategoryIconKey.PENDIDIKAN -> {
                val book = Path().apply {
                    moveTo(4f * s, 6f * s); lineTo(12f * s, 8f * s); lineTo(20f * s, 6f * s)
                    lineTo(20f * s, 18.5f * s); lineTo(12f * s, 20.5f * s); lineTo(4f * s, 18.5f * s); close()
                }
                drawPath(book, c.goldSoft); drawPath(book, c.icoFg, style = stroke)
                drawLine(c.icoFg, Offset(12f * s, 8f * s), Offset(12f * s, 20.5f * s), strokeWidth = 1.6f * s)
            }
            CategoryIconKey.INVESTASI -> {
                val chart = Path().apply {
                    moveTo(4f * s, 17f * s); lineTo(9.5f * s, 11.5f * s); lineTo(13.5f * s, 14.5f * s); lineTo(20f * s, 7f * s)
                    moveTo(15.5f * s, 7f * s); lineTo(20f * s, 7f * s); lineTo(20f * s, 11.5f * s)
                }
                drawPath(chart, c.income, style = Stroke(2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawLine(c.icoFg, Offset(4f * s, 20f * s), Offset(20f * s, 20f * s), strokeWidth = 1.6f * s, cap = StrokeCap.Round)
            }
            CategoryIconKey.HADIAH -> {
                drawRoundRect(c.goldSoft, Offset(4.5f * s, 9.5f * s), Size(15f * s, 10.5f * s), CornerRadius(2f * s, 2f * s))
                drawRoundRect(c.icoFg, Offset(4.5f * s, 9.5f * s), Size(15f * s, 10.5f * s), CornerRadius(2f * s, 2f * s), style = stroke)
                drawRoundRect(c.icoFg, Offset(3.5f * s, 7f * s), Size(17f * s, 3.2f * s), CornerRadius(1f * s, 1f * s), style = stroke)
                drawLine(c.gold, Offset(12f * s, 7f * s), Offset(12f * s, 20f * s), strokeWidth = 1.8f * s)
                drawCircle(c.icoFg, 2f * s, Offset(9.5f * s, 5f * s), style = Stroke(1.5f * s))
                drawCircle(c.icoFg, 2f * s, Offset(14.5f * s, 5f * s), style = Stroke(1.5f * s))
            }
            CategoryIconKey.GAJI -> {
                drawRoundRect(c.incomeContainer, Offset(3f * s, 6f * s), Size(18f * s, 12f * s), CornerRadius(2f * s, 2f * s))
                drawRoundRect(c.income, Offset(3f * s, 6f * s), Size(18f * s, 12f * s), CornerRadius(2f * s, 2f * s), style = stroke)
                drawCircle(c.income, 2.6f * s, Offset(12f * s, 12f * s), style = Stroke(1.7f * s))
            }
            CategoryIconKey.PROYEK -> {
                drawRoundRect(c.incomeContainer, Offset(3.5f * s, 7f * s), Size(17f * s, 13f * s), CornerRadius(2f * s, 2f * s))
                drawRoundRect(c.income, Offset(3.5f * s, 7f * s), Size(17f * s, 13f * s), CornerRadius(2f * s, 2f * s), style = stroke)
                val topHandle = Path().apply {
                    moveTo(8.5f * s, 7f * s); lineTo(8.5f * s, 5f * s)
                    quadraticTo(8.5f * s, 3.5f * s, 10f * s, 3.5f * s); lineTo(14f * s, 3.5f * s)
                    quadraticTo(15.5f * s, 3.5f * s, 15.5f * s, 5f * s); lineTo(15.5f * s, 7f * s)
                }
                drawPath(topHandle, c.income, style = Stroke(1.7f * s))
            }
            CategoryIconKey.LAINNYA -> {
                drawCircle(c.goldSoft, 7.5f * s, Offset(12f * s, 12f * s))
                drawCircle(c.icoFg, 7.5f * s, Offset(12f * s, 12f * s), style = stroke)
                drawCircle(c.icoFg, 1.3f * s, Offset(8.5f * s, 12f * s))
                drawCircle(c.icoFg, 1.3f * s, Offset(12f * s, 12f * s))
                drawCircle(c.icoFg, 1.3f * s, Offset(15.5f * s, 12f * s))
            }
            CategoryIconKey.TRANSFER -> {
                val top = Path().apply { moveTo(4f * s, 8.5f * s); lineTo(19f * s, 8.5f * s); lineTo(16f * s, 5.5f * s); moveTo(19f * s, 8.5f * s); lineTo(16f * s, 11.5f * s) }
                val bot = Path().apply { moveTo(20f * s, 15.5f * s); lineTo(5f * s, 15.5f * s); lineTo(8f * s, 12.5f * s); moveTo(5f * s, 15.5f * s); lineTo(8f * s, 18.5f * s) }
                drawPath(top, c.icoFg, style = stroke)
                drawPath(bot, c.gold, style = stroke)
            }
        }
    }
}

@Composable
fun NavTabVector(tab: MainTab, active: Boolean, modifier: Modifier = Modifier.size(22.dp)) {
    val c = MoneyTheme.colors
    val fg = if (active) c.primary else c.onSurfaceVariant
    val fill = if (active) c.primaryContainer else Color.Transparent
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val stroke = Stroke(width = 1.95f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (tab) {
            MainTab.BERANDA -> {
                val home = Path().apply {
                    moveTo(3.5f * s, 10.5f * s); lineTo(12f * s, 3.5f * s); lineTo(20.5f * s, 10.5f * s)
                    lineTo(20.5f * s, 20f * s); quadraticTo(20.5f * s, 21f * s, 19.5f * s, 21f * s)
                    lineTo(14.5f * s, 21f * s); lineTo(14.5f * s, 15.5f * s); lineTo(9.5f * s, 15.5f * s)
                    lineTo(9.5f * s, 21f * s); lineTo(4.5f * s, 21f * s)
                    quadraticTo(3.5f * s, 21f * s, 3.5f * s, 20f * s); close()
                }
                if (active) drawPath(home, fill)
                drawPath(home, fg, style = stroke)
            }
            MainTab.RIWAYAT -> {
                if (active) drawRoundRect(fill, Offset(4f * s, 4f * s), Size(16f * s, 16f * s), CornerRadius(2.5f * s, 2.5f * s))
                drawRoundRect(fg, Offset(4f * s, 4f * s), Size(16f * s, 16f * s), CornerRadius(2.5f * s, 2.5f * s), style = stroke)
                drawLine(fg, Offset(8f * s, 9f * s), Offset(16f * s, 9f * s), strokeWidth = 1.8f * s, cap = StrokeCap.Round)
                drawLine(fg, Offset(8f * s, 12.5f * s), Offset(16f * s, 12.5f * s), strokeWidth = 1.8f * s, cap = StrokeCap.Round)
                drawLine(fg, Offset(8f * s, 16f * s), Offset(13f * s, 16f * s), strokeWidth = 1.8f * s, cap = StrokeCap.Round)
            }
            MainTab.CICILAN -> {
                if (active) drawRoundRect(fill, Offset(2.5f * s, 5.5f * s), Size(19f * s, 13f * s), CornerRadius(2.8f * s, 2.8f * s))
                drawRoundRect(fg, Offset(2.5f * s, 5.5f * s), Size(19f * s, 13f * s), CornerRadius(2.8f * s, 2.8f * s), style = stroke)
                drawLine(fg, Offset(2.5f * s, 9.8f * s), Offset(21.5f * s, 9.8f * s), strokeWidth = 1.9f * s)
                drawRoundRect(fg, Offset(5.8f * s, 13f * s), Size(3.6f * s, 2.6f * s), CornerRadius(0.6f * s, 0.6f * s))
            }
            MainTab.ANALISIS -> {
                if (active) {
                    drawRoundRect(fill, Offset(4.5f * s, 12f * s), Size(3.8f * s, 8f * s), CornerRadius(1f * s, 1f * s))
                    drawRoundRect(fill, Offset(10.1f * s, 5.5f * s), Size(3.8f * s, 14.5f * s), CornerRadius(1f * s, 1f * s))
                    drawRoundRect(fill, Offset(15.7f * s, 9f * s), Size(3.8f * s, 11f * s), CornerRadius(1f * s, 1f * s))
                }
                drawRoundRect(fg, Offset(4.5f * s, 12f * s), Size(3.8f * s, 8f * s), CornerRadius(1f * s, 1f * s), style = stroke)
                drawRoundRect(fg, Offset(10.1f * s, 5.5f * s), Size(3.8f * s, 14.5f * s), CornerRadius(1f * s, 1f * s), style = stroke)
                drawRoundRect(fg, Offset(15.7f * s, 9f * s), Size(3.8f * s, 11f * s), CornerRadius(1f * s, 1f * s), style = stroke)
            }
            MainTab.AKUN -> {
                if (active) drawCircle(fill, 3.6f * s, Offset(12f * s, 8f * s))
                drawCircle(fg, 3.6f * s, Offset(12f * s, 8f * s), style = stroke)
                val arc = Path().apply { moveTo(5f * s, 20f * s); cubicTo(5f * s, 14.5f * s, 19f * s, 14.5f * s, 19f * s, 20f * s) }
                if (active) drawPath(arc, fill)
                drawPath(arc, fg, style = stroke)
            }
        }
    }
}

@Composable
fun BellVector(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val stroke = Stroke(2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val bell = Path().apply {
            moveTo(6f * s, 8f * s); cubicTo(6f * s, 3.5f * s, 18f * s, 3.5f * s, 18f * s, 8f * s)
            cubicTo(18f * s, 15f * s, 21f * s, 17f * s, 21f * s, 17f * s); lineTo(3f * s, 17f * s)
            cubicTo(3f * s, 17f * s, 6f * s, 15f * s, 6f * s, 8f * s)
        }
        drawPath(bell, color, style = stroke)
        drawLine(color, Offset(10.3f * s, 20.5f * s), Offset(13.7f * s, 20.5f * s), strokeWidth = 2f * s, cap = StrokeCap.Round)
    }
}

@Composable
fun EyeVector(hidden: Boolean, color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val stroke = Stroke(2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val eye = Path().apply {
            moveTo(2f * s, 12f * s); cubicTo(5.5f * s, 5f * s, 18.5f * s, 5f * s, 22f * s, 12f * s)
            cubicTo(18.5f * s, 19f * s, 5.5f * s, 19f * s, 2f * s, 12f * s); close()
        }
        drawPath(eye, color, style = stroke)
        drawCircle(color, 2.8f * s, Offset(12f * s, 12f * s), style = stroke)
        if (hidden) drawLine(color, Offset(3f * s, 3f * s), Offset(21f * s, 21f * s), strokeWidth = 2f * s, cap = StrokeCap.Round)
    }
}

@Composable
fun SearchVector(color: Color, modifier: Modifier = Modifier.size(16.dp)) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        drawCircle(color, 7f * s, Offset(11f * s, 11f * s), style = Stroke(2f * s, cap = StrokeCap.Round))
        drawLine(color, Offset(16.2f * s, 16.2f * s), Offset(20.5f * s, 20.5f * s), strokeWidth = 2f * s, cap = StrokeCap.Round)
    }
}

@Composable
fun ChevronVector(color: Color, pointingLeft: Boolean = false, sizeDp: Dp = 16.dp) {
    Canvas(modifier = Modifier.size(sizeDp)) {
        val s = size.width / 24f
        val p = Path().apply {
            if (pointingLeft) { moveTo(15f * s, 18f * s); lineTo(9f * s, 12f * s); lineTo(15f * s, 6f * s) }
            else { moveTo(9f * s, 18f * s); lineTo(15f * s, 12f * s); lineTo(9f * s, 6f * s) }
        }
        drawPath(p, color, style = Stroke(2.3f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun PlusVector(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        drawLine(color, Offset(12f * s, 5f * s), Offset(12f * s, 19f * s), strokeWidth = 2.4f * s, cap = StrokeCap.Round)
        drawLine(color, Offset(5f * s, 12f * s), Offset(19f * s, 12f * s), strokeWidth = 2.4f * s, cap = StrokeCap.Round)
    }
}

@Composable
fun CloseVector(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        drawLine(color, Offset(6f * s, 6f * s), Offset(18f * s, 18f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
        drawLine(color, Offset(18f * s, 6f * s), Offset(6f * s, 18f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
    }
}

@Composable
fun TrashVector(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val stroke = Stroke(1.9f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(color, Offset(4.5f * s, 6.5f * s), Offset(19.5f * s, 6.5f * s), strokeWidth = 1.9f * s, cap = StrokeCap.Round)
        val handle = Path().apply {
            moveTo(9.5f * s, 6.5f * s); lineTo(9.5f * s, 4.2f * s); lineTo(14.5f * s, 4.2f * s); lineTo(14.5f * s, 6.5f * s)
        }
        drawPath(handle, color, style = stroke)
        val body = Path().apply {
            moveTo(6.5f * s, 6.5f * s); lineTo(7.5f * s, 19.5f * s); lineTo(16.5f * s, 19.5f * s); lineTo(17.5f * s, 6.5f * s)
        }
        drawPath(body, color, style = stroke)
        drawLine(color, Offset(10.3f * s, 10.5f * s), Offset(10.5f * s, 16f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
        drawLine(color, Offset(13.7f * s, 10.5f * s), Offset(13.5f * s, 16f * s), strokeWidth = 1.7f * s, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawArrowTopRight(s: Float, color: Color) {
    val arrow = Path().apply {
        moveTo(14.5f * s, 9.5f * s); lineTo(21f * s, 3f * s)
        moveTo(16.5f * s, 3f * s); lineTo(21f * s, 3f * s); lineTo(21f * s, 7.5f * s)
    }
    drawPath(arrow, color, style = Stroke(2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun receiptPath(x: Float, y: Float, w: Float, h: Float): Path {
    val step = w / 6f
    val toothH = h * 0.088f
    return Path().apply {
        moveTo(x, y); lineTo(x + w, y); lineTo(x + w, y + h)
        lineTo(x + 5f * step, y + h - toothH); lineTo(x + 4f * step, y + h)
        lineTo(x + 3f * step, y + h - toothH); lineTo(x + 2f * step, y + h)
        lineTo(x + step, y + h - toothH); lineTo(x, y + h); close()
    }
}
