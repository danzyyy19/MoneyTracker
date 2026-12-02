package com.danzyyy.moneytracker.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
 * Dipertahankan kosong (no-op) agar tidak ada ornamen lingkaran dekoratif di header (Aturan 5).
 */
@Composable
fun HeaderWatermark(modifier: Modifier = Modifier) {
    // Sengaja tidak menggambar ornamen dekoratif.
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
