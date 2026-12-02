package com.danzyyy.moneytracker.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.R
import com.danzyyy.moneytracker.domain.AccountKind
import com.danzyyy.moneytracker.domain.CategoryIconKey
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.MainTab
import com.danzyyy.moneytracker.domain.QuickActionId
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.rememberAnimationsEnabled

/**
 * Seluruh ikon UI didelegasikan ke katalog tunggal [AppIcons] berbasis Phosphor Icons (MIT).
 * Tidak ada path ikon yang digambar manual lewat Canvas (Fase 2.4).
 */
@Composable
fun BrandLogoMark(modifier: Modifier = Modifier.size(36.dp)) {
    val c = MoneyTheme.colors
    Box(
        modifier = modifier
            .clip(MoneyRadius.mdShape)
            .background(c.headerChip)
            .border(MoneySpacing.borderWidth, c.headerBorder, MoneyRadius.mdShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Tekstur arsiran diagonal halus & kilau ambient pelan untuk header (menghormati "Remove animations").
 */
@Composable
fun HeaderWatermark(modifier: Modifier = Modifier) {
    val c = MoneyTheme.colors
    val animationsEnabled = rememberAnimationsEnabled()
    val shiftFraction = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "headerHatchDrift")
        val progress by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "hatchProgress"
        )
        progress
    } else {
        0f
    }

    val hatchColor = c.headerBorder.copy(alpha = 0.28f)
    val accentLineColor = c.headerArc.copy(alpha = 0.08f)
    val sheenColor = c.headerArc.copy(alpha = 0.07f)

    Canvas(modifier = modifier) {
        val step = 18.dp.toPx()
        val drift = step * shiftFraction
        val h = size.height
        val w = size.width
        var x = -h - step + drift
        var idx = 0
        while (x < w + step) {
            drawLine(
                color = if (idx % 4 == 0) accentLineColor else hatchColor,
                start = Offset(x, h),
                end = Offset(x + h, 0f),
                strokeWidth = 0.9.dp.toPx()
            )
            x += step
            idx++
        }
        if (animationsEnabled) {
            val sweepX = (w + h) * shiftFraction - h * 0.5f
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, sheenColor, Color.Transparent),
                    start = Offset(sweepX - 90.dp.toPx(), 0f),
                    end = Offset(sweepX + 90.dp.toPx(), h)
                )
            )
        }
    }
}

@Composable
fun AccountKindVector(kind: AccountKind, modifier: Modifier = Modifier.size(20.dp)) {
    val c = MoneyTheme.colors
    AppIcon(
        resId = AppIcons.forAccountKind(kind),
        tint = c.icoFg,
        modifier = modifier
    )
}

@Composable
fun CreditFacilityVector(kind: CreditFacilityKind, modifier: Modifier = Modifier.size(22.dp)) {
    val c = MoneyTheme.colors
    AppIcon(
        resId = AppIcons.forFacilityKind(kind),
        tint = c.icoFg,
        modifier = modifier
    )
}

@Composable
fun QuickActionVector(action: QuickActionId, modifier: Modifier = Modifier.size(20.dp)) {
    val c = MoneyTheme.colors
    val tint = when (action) {
        QuickActionId.MASUK -> c.positive
        QuickActionId.KELUAR -> c.negative
        else -> c.icoFg
    }
    AppIcon(
        resId = AppIcons.forQuickAction(action),
        tint = tint,
        modifier = modifier
    )
}

@Composable
fun CategoryVector(iconKey: CategoryIconKey, modifier: Modifier = Modifier.size(18.dp)) {
    val c = MoneyTheme.colors
    val tint = when (iconKey) {
        CategoryIconKey.GAJI, CategoryIconKey.PROYEK, CategoryIconKey.INVESTASI -> c.positive
        CategoryIconKey.KESEHATAN -> c.negative
        else -> c.icoFg
    }
    AppIcon(
        resId = AppIcons.forCategory(iconKey),
        tint = tint,
        modifier = modifier
    )
}

@Composable
fun NavTabVector(tab: MainTab, active: Boolean, modifier: Modifier = Modifier.size(22.dp)) {
    val c = MoneyTheme.colors
    AppIcon(
        resId = AppIcons.forTab(tab, active),
        tint = if (active) c.primary else c.onSurfaceVariant,
        modifier = modifier
    )
}

@Composable
fun BellVector(color: Color, modifier: Modifier = Modifier.size(20.dp)) {
    AppIcon(resId = AppIcons.Bell, tint = color, modifier = modifier)
}

@Composable
fun EyeVector(hidden: Boolean, color: Color, modifier: Modifier = Modifier.size(20.dp)) {
    AppIcon(
        resId = if (hidden) AppIcons.EyeSlash else AppIcons.Eye,
        tint = color,
        modifier = modifier
    )
}

@Composable
fun SearchVector(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    AppIcon(resId = AppIcons.Search, tint = color, modifier = modifier)
}

@Composable
fun ChevronVector(color: Color, pointingLeft: Boolean = false, sizeDp: Dp = 16.dp) {
    AppIcon(
        resId = if (pointingLeft) AppIcons.ChevronLeft else AppIcons.ChevronRight,
        tint = color,
        modifier = Modifier.size(sizeDp)
    )
}

@Composable
fun PlusVector(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    AppIcon(resId = AppIcons.Plus, tint = color, modifier = modifier)
}

@Composable
fun CloseVector(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    AppIcon(resId = AppIcons.Close, tint = color, modifier = modifier)
}

@Composable
fun TrashVector(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    AppIcon(resId = AppIcons.Trash, tint = color, modifier = modifier)
}
