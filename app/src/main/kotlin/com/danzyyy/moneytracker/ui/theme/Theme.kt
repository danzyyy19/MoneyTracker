package com.danzyyy.moneytracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.ThemePreference

val LocalMoneyColors = staticCompositionLocalOf { resolveMoneyColors(AppPalette.ONYX, false) }

object MoneyTheme {
    val colors: MoneyColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMoneyColors.current

    val spacing: MoneySpacing = MoneySpacing
    val radius: MoneyRadius = MoneyRadius
}

@Composable
fun MoneyTrackerTheme(
    palette: AppPalette = AppPalette.ONYX,
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themePreference) {
        ThemePreference.SYSTEM -> systemDark
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colors = resolveMoneyColors(palette = palette, darkTheme = isDark)

    val m3Scheme = if (isDark) {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryContainer,
            onPrimaryContainer = colors.onPrimaryContainer,
            secondary = colors.gold,
            secondaryContainer = colors.surfaceContainer,
            onSecondaryContainer = colors.onSurface,
            background = colors.surface,
            onBackground = colors.onSurface,
            surface = colors.surfaceLowest,
            onSurface = colors.onSurface,
            surfaceVariant = colors.surfaceLow,
            onSurfaceVariant = colors.onSurfaceVariant,
            outline = colors.outline,
            outlineVariant = colors.outlineVariant,
            error = colors.error,
            onError = colors.onNegative,
            errorContainer = colors.errorContainer,
            onErrorContainer = colors.onErrorContainer
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryContainer,
            onPrimaryContainer = colors.onPrimaryContainer,
            secondary = colors.gold,
            secondaryContainer = colors.surfaceContainer,
            onSecondaryContainer = colors.onSurface,
            background = colors.surface,
            onBackground = colors.onSurface,
            surface = colors.surfaceLowest,
            onSurface = colors.onSurface,
            surfaceVariant = colors.surfaceLow,
            onSurfaceVariant = colors.onSurfaceVariant,
            outline = colors.outline,
            outlineVariant = colors.outlineVariant,
            error = colors.error,
            onError = colors.onNegative,
            errorContainer = colors.errorContainer,
            onErrorContainer = colors.onErrorContainer
        )
    }

    CompositionLocalProvider(LocalMoneyColors provides colors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = MoneyTypography,
            shapes = MoneyShapes,
            content = content
        )
    }
}
