package com.danzyyy.moneytracker.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Grid spasi konsisten berbasis kelipatan 4/8dp (Fase 2.3 + Aturan 6).
 */
@Immutable
object MoneySpacing {
    val xxs: Dp = 4.dp
    val xs: Dp = 8.dp
    val sm: Dp = 12.dp
    val md: Dp = 16.dp
    val lg: Dp = 20.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp

    /** Padding horizontal standar setiap layar (Aturan 6: 20dp). */
    val screenHorizontal: Dp = 20.dp

    /** Jarak antar-grup konten utama (Aturan 6: 24-32dp). */
    val groupGap: Dp = 24.dp

    /** Jarak antar-seksi besar di halaman. */
    val sectionGap: Dp = 28.dp

    /** Jarak antar-baris item dalam satu grup (Aturan 6: 12-16dp). */
    val rowGap: Dp = 12.dp

    /** Jarak antar-elemen item yang lebih lega. */
    val itemGap: Dp = 16.dp

    /** Padding internal kartu. */
    val cardPadding: Dp = 16.dp

    /** Target sentuh minimum aksesibilitas (Fase 2.3: 48dp). */
    val touchTarget: Dp = 48.dp

    /** Ketebalan garis batas halus pengganti bayangan tebal. */
    val borderWidth: Dp = 1.dp
}

/**
 * Tiga ukuran corner radius konsisten di seluruh aplikasi (Fase 2.3).
 */
@Immutable
object MoneyRadius {
    /** Pill kecil, badge status, dan tag. */
    val sm: Dp = 8.dp

    /** Tombol, input, ikon container, dan segmented control. */
    val md: Dp = 12.dp

    /** Kartu utama, dialog, dan bottom sheet. */
    val lg: Dp = 16.dp

    val smShape = RoundedCornerShape(sm)
    val mdShape = RoundedCornerShape(md)
    val lgShape = RoundedCornerShape(lg)
    val topSheetShape = RoundedCornerShape(topStart = lg, topEnd = lg)
}

val MoneyShapes = Shapes(
    extraSmall = MoneyRadius.smShape,
    small = MoneyRadius.smShape,
    medium = MoneyRadius.mdShape,
    large = MoneyRadius.lgShape,
    extraLarge = MoneyRadius.lgShape
)
