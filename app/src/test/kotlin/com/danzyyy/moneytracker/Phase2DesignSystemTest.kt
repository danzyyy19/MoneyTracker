package com.danzyyy.moneytracker

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.MainTab
import com.danzyyy.moneytracker.ui.components.AppIcons
import com.danzyyy.moneytracker.ui.components.buildNeutralMonogram
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTypography
import com.danzyyy.moneytracker.ui.theme.palettePreviewSwatches
import com.danzyyy.moneytracker.ui.theme.resolveMoneyColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class Phase2DesignSystemTest {

    private fun relativeLuminance(color: Color): Double {
        fun channel(v: Float): Double {
            val d = v.toDouble()
            return if (d <= 0.03928) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(color.red) +
            0.7152 * channel(color.green) +
            0.0722 * channel(color.blue)
    }

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    @Test
    fun allFourThemesLightAndDark_meetWcagAaContrast() {
        for (palette in AppPalette.entries) {
            for (isDark in listOf(false, true)) {
                val c = resolveMoneyColors(palette, darkTheme = isDark)
                val tag = "${palette.name}-${if (isDark) "Dark" else "Light"}"

                val pairs = listOf(
                    "onSurface/surface" to (c.onSurface to c.surface),
                    "onSurface/container" to (c.onSurface to c.container),
                    "onSurface/surfaceLow" to (c.onSurface to c.surfaceLow),
                    "onSurface/surfaceContainer" to (c.onSurface to c.surfaceContainer),
                    "onSurfaceVariant/container" to (c.onSurfaceVariant to c.container),
                    "onSurfaceVariant/surfaceLow" to (c.onSurfaceVariant to c.surfaceLow),
                    "onSurfaceVariant/surface" to (c.onSurfaceVariant to c.surface),
                    "onPrimary/primary" to (c.onPrimary to c.primary),
                    "onPrimaryContainer/primaryContainer" to (c.onPrimaryContainer to c.primaryContainer),
                    "headerFg/headerBg" to (c.headerFg to c.headerBg),
                    "headerMuted/headerBg" to (c.headerMuted to c.headerBg),
                    "headerSecondaryFg/headerSecondaryBg" to (c.headerSecondaryFg to c.headerSecondaryBg),
                    "onAccent/accent" to (c.onAccent to c.accent),
                    "positive/container" to (c.positive to c.container),
                    "negative/container" to (c.negative to c.container),
                    "warning/container" to (c.warning to c.container),
                    "onPositive/positive" to (c.onPositive to c.positive),
                    "onNegative/negative" to (c.onNegative to c.negative),
                    "onIncomeContainer/incomeContainer" to (c.onIncomeContainer to c.incomeContainer),
                    "onErrorContainer/errorContainer" to (c.onErrorContainer to c.errorContainer),
                    "onWarningContainer/warningContainer" to (c.onWarningContainer to c.warningContainer),
                    "badgeGoodsFg/badgeGoodsBg" to (c.badgeGoodsFg to c.badgeGoodsBg),
                    "badgeLoanFg/badgeLoanBg" to (c.badgeLoanFg to c.badgeLoanBg)
                )

                for ((name, pair) in pairs) {
                    val ratio = contrastRatio(pair.first, pair.second)
                    assertTrue(
                        "$tag $name contrast ratio ${"%.2f".format(ratio)} < 4.5 (WCAG AA)",
                        ratio >= 4.5
                    )
                }

                // Pastikan tombol sekunder di atas kartu gelap jelas berbeda dari background kartu
                val secondaryLift = contrastRatio(c.headerSecondaryBorder, c.headerBg)
                assertTrue(
                    "$tag headerSecondaryBorder should stand out from headerBg (${"%.2f".format(secondaryLift)})",
                    secondaryLift >= 1.6
                )
            }
        }
    }

    @Test
    fun typography_enforcesMinimum12spAndTabularFigures() {
        val allStyles = listOf(
            MoneyTypography.displaySmall,
            MoneyTypography.headlineMedium,
            MoneyTypography.headlineSmall,
            MoneyTypography.titleLarge,
            MoneyTypography.titleMedium,
            MoneyTypography.titleSmall,
            MoneyTypography.bodyLarge,
            MoneyTypography.bodyMedium,
            MoneyTypography.bodySmall,
            MoneyTypography.labelLarge,
            MoneyTypography.labelMedium,
            MoneyTypography.labelSmall
        )
        allStyles.forEach { style ->
            assertTrue("Font size ${style.fontSize} must be >= 12.sp", style.fontSize >= 12.sp)
        }

        val numericStyles = listOf(
            MoneyTypography.displaySmall,
            MoneyTypography.headlineMedium,
            MoneyTypography.headlineSmall,
            MoneyTypography.titleLarge,
            MoneyTypography.titleSmall,
            MoneyTypography.labelLarge,
            MoneyTypography.labelMedium,
            MoneyTypography.labelSmall
        )
        numericStyles.forEach { style ->
            assertEquals("tnum", style.fontFeatureSettings)
        }
    }

    @Test
    fun spacingAndRadiusTokens_follow4DpGridAnd48DpTouchTarget() {
        assertEquals(48.dp, MoneySpacing.touchTarget)
        assertEquals(20.dp, MoneySpacing.screenHorizontal)
        assertTrue(MoneySpacing.groupGap in 24.dp..32.dp)
        assertTrue(MoneySpacing.rowGap in 12.dp..16.dp)
        assertTrue(MoneyRadius.sm < MoneyRadius.md && MoneyRadius.md < MoneyRadius.lg)
    }

    @Test
    fun appIconsAndNeutralMonogram_provideDistinctTabWeightsAndCleanInitials() {
        MainTab.entries.forEach { tab ->
            assertNotEquals(
                "Tab $tab harus memiliki ikon berbeda antara aktif (fill) dan nonaktif (outline)",
                AppIcons.forTab(tab, active = true),
                AppIcons.forTab(tab, active = false)
            )
        }

        assertEquals("BB", buildNeutralMonogram("Bank BCA"))
        assertEquals("GO", buildNeutralMonogram("GoPay"))
        assertEquals("RK", buildNeutralMonogram("   "))

        AppPalette.entries.forEach { palette ->
            val (bg, accent) = palettePreviewSwatches(palette)
            assertNotEquals(bg, accent)
        }
    }
}
