package com.danzyyy.moneytracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.MainTab
import com.danzyyy.moneytracker.domain.ThemePreference
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.MoneyTrackerTheme
import com.danzyyy.moneytracker.ui.theme.tabular

@Composable
private fun DesignSystemShowcaseContent() {
    val c = MoneyTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.surface)
            .padding(MoneySpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(MoneySpacing.groupGap)
    ) {
        // Dark Hero Card with Primary & Secondary Button (2.1)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MoneyRadius.lgShape)
                .background(c.headerBg)
                .border(MoneySpacing.borderWidth, c.headerBorder, MoneyRadius.lgShape)
                .padding(MoneySpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
        ) {
            Text(
                text = "Total Saldo",
                style = MaterialTheme.typography.labelMedium,
                color = c.headerMuted
            )
            Text(
                text = "Rp 14.850.000",
                style = MaterialTheme.typography.displaySmall.tabular(),
                color = c.headerFg
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = MoneySpacing.touchTarget)
                        .clip(MoneyRadius.mdShape)
                        .background(c.accent)
                        .padding(horizontal = MoneySpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    AppIcon(resId = AppIcons.Plus, tint = c.onAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(MoneySpacing.xxs))
                    Text(
                        text = "Catat Keluar",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = c.onAccent
                    )
                }
                HeroSecondaryButton(
                    text = "Catat Masuk",
                    onClick = {},
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        AppIcon(resId = AppIcons.Plus, tint = c.headerSecondaryFg, modifier = Modifier.size(16.dp))
                    }
                )
            }
        }

        // M3 Segmented Control + Monogram + Phosphor Icons (2.3, 2.4)
        SurfaceCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MoneySpacing.cardPadding),
                verticalArrangement = Arrangement.spacedBy(MoneySpacing.rowGap)
            ) {
                SegmentedToggleRow(
                    options = listOf("Sistem", "Terang", "Gelap"),
                    selectedIndex = 0,
                    onSelect = {}
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
                ) {
                    AccountMonogram(name = "Bank Utama")
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bank Utama",
                            style = MaterialTheme.typography.titleSmall,
                            color = c.onSurface
                        )
                        Text(
                            text = "Rp 8.420.500",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = c.positive
                        )
                    }
                    SecondaryActionButton(text = "Kelola", onClick = {})
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MainTab.entries.forEachIndexed { idx, tab ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(MoneyRadius.smShape)
                                .background(if (idx == 0) c.primaryContainer else c.surfaceLow),
                            contentAlignment = Alignment.Center
                        ) {
                            NavTabVector(tab = tab, active = idx == 0, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "DesignSystem - Onyx Light", showBackground = true, widthDp = 390)
@Composable
private fun PreviewDesignSystemOnyxLight() {
    MoneyTrackerTheme(palette = AppPalette.ONYX, themePreference = ThemePreference.LIGHT) {
        DesignSystemShowcaseContent()
    }
}

@Preview(name = "DesignSystem - Onyx Dark", showBackground = true, widthDp = 390)
@Composable
private fun PreviewDesignSystemOnyxDark() {
    MoneyTrackerTheme(palette = AppPalette.ONYX, themePreference = ThemePreference.DARK) {
        DesignSystemShowcaseContent()
    }
}

@Preview(name = "DesignSystem - Zamrud Light", showBackground = true, widthDp = 390)
@Composable
private fun PreviewDesignSystemZamrudLight() {
    MoneyTrackerTheme(palette = AppPalette.ZAMRUD, themePreference = ThemePreference.LIGHT) {
        DesignSystemShowcaseContent()
    }
}

@Preview(name = "DesignSystem - Zamrud Dark", showBackground = true, widthDp = 390)
@Composable
private fun PreviewDesignSystemZamrudDark() {
    MoneyTrackerTheme(palette = AppPalette.ZAMRUD, themePreference = ThemePreference.DARK) {
        DesignSystemShowcaseContent()
    }
}

@Preview(name = "DesignSystem - Marun Light", showBackground = true, widthDp = 390)
@Composable
private fun PreviewDesignSystemMarunLight() {
    MoneyTrackerTheme(palette = AppPalette.MARUN, themePreference = ThemePreference.LIGHT) {
        DesignSystemShowcaseContent()
    }
}

@Preview(name = "DesignSystem - Marun Dark", showBackground = true, widthDp = 390)
@Composable
private fun PreviewDesignSystemMarunDark() {
    MoneyTrackerTheme(palette = AppPalette.MARUN, themePreference = ThemePreference.DARK) {
        DesignSystemShowcaseContent()
    }
}

@Preview(name = "DesignSystem - Kopi Light", showBackground = true, widthDp = 390)
@Composable
private fun PreviewDesignSystemKopiLight() {
    MoneyTrackerTheme(palette = AppPalette.ESPRESSO, themePreference = ThemePreference.LIGHT) {
        DesignSystemShowcaseContent()
    }
}

@Preview(name = "DesignSystem - Kopi Dark", showBackground = true, widthDp = 390)
@Composable
private fun PreviewDesignSystemKopiDark() {
    MoneyTrackerTheme(palette = AppPalette.ESPRESSO, themePreference = ThemePreference.DARK) {
        DesignSystemShowcaseContent()
    }
}
