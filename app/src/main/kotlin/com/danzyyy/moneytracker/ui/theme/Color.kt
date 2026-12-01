package com.danzyyy.moneytracker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.danzyyy.moneytracker.domain.AppPalette

@Immutable
data class MoneyColors(
    val isDark: Boolean,
    val headerBg: Color,
    val headerFg: Color,
    val headerMuted: Color,
    val headerChip: Color,
    val headerBorder: Color,
    val headerArc: Color,
    val surface: Color,
    val surfaceLowest: Color,
    val surfaceLow: Color,
    val surfaceContainer: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val primary: Color,
    val primaryPress: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val icoBg: Color,
    val icoFg: Color,
    val gold: Color,
    val goldSoft: Color,
    val income: Color,
    val incomeContainer: Color,
    val onIncomeContainer: Color,
    val error: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val barTrack: Color
)

private val OnyxLight = MoneyColors(
    isDark = false,
    headerBg = Color(0xFF16181A),
    headerFg = Color(0xFFFAFAFA),
    headerMuted = Color(0xFFB8BEC4),
    headerChip = Color(0xFF24282C),
    headerBorder = Color(0xFF2C3136),
    headerArc = Color(0xFFE3B34C),
    surface = Color(0xFFECEEF1),
    surfaceLowest = Color(0xFFFFFFFF),
    surfaceLow = Color(0xFFF4F5F7),
    surfaceContainer = Color(0xFFE4E7EC),
    onSurface = Color(0xFF14171A),
    onSurfaceVariant = Color(0xFF5A626D),
    outline = Color(0xFF8D96A3),
    outlineVariant = Color(0xFFDCE0E6),
    primary = Color(0xFF16181A),
    primaryPress = Color(0xFF2B2F34),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF5E9CC),
    onPrimaryContainer = Color(0xFF4E3400),
    icoBg = Color(0xFFF3F4F6),
    icoFg = Color(0xFF1C2024),
    gold = Color(0xFFB67806),
    goldSoft = Color(0xFFF9E7BE),
    income = Color(0xFF0C7B51),
    incomeContainer = Color(0xFFDCF4EA),
    onIncomeContainer = Color(0xFF06442C),
    error = Color(0xFFC52828),
    errorContainer = Color(0xFFFDEAEA),
    onErrorContainer = Color(0xFF6E1313),
    barTrack = Color(0xFFE3E6EB)
)

private val OnyxDark = MoneyColors(
    isDark = true,
    headerBg = Color(0xFF15171A),
    headerFg = Color(0xFFF4F5F7),
    headerMuted = Color(0xFF9EA6B0),
    headerChip = Color(0xFF22262B),
    headerBorder = Color(0xFF2B3036),
    headerArc = Color(0xFFE3B34C),
    surface = Color(0xFF0D0F12),
    surfaceLowest = Color(0xFF16191D),
    surfaceLow = Color(0xFF1D2126),
    surfaceContainer = Color(0xFF262B31),
    onSurface = Color(0xFFF0F2F5),
    onSurfaceVariant = Color(0xFF9AA2AC),
    outline = Color(0xFF646D78),
    outlineVariant = Color(0xFF2A2F36),
    primary = Color(0xFFE0A836),
    primaryPress = Color(0xFFC89223),
    onPrimary = Color(0xFF171204),
    primaryContainer = Color(0xFF382B0E),
    onPrimaryContainer = Color(0xFFF7DFAA),
    icoBg = Color(0xFF22262C),
    icoFg = Color(0xFFE8EBEF),
    gold = Color(0xFFE8B13E),
    goldSoft = Color(0xFF423109),
    income = Color(0xFF57D2A1),
    incomeContainer = Color(0xFF0F402D),
    onIncomeContainer = Color(0xFFBCEFD9),
    error = Color(0xFFF28B82),
    errorContainer = Color(0xFF561A1A),
    onErrorContainer = Color(0xFFFAD2CF),
    barTrack = Color(0xFF262B31)
)

private val ZamrudLight = OnyxLight.copy(
    headerBg = Color(0xFF103C2E),
    headerFg = Color(0xFFF7FBF9),
    headerMuted = Color(0xFFBBE0D2),
    headerChip = Color(0xFF184E3C),
    headerBorder = Color(0xFF0C2E23),
    surface = Color(0xFFECF0EE),
    surfaceLow = Color(0xFFF3F6F4),
    surfaceContainer = Color(0xFFDFE7E3),
    outlineVariant = Color(0xFFD5E0DA),
    primary = Color(0xFF103C2E),
    primaryPress = Color(0xFF195441),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6EBE1),
    onPrimaryContainer = Color(0xFF0A2C21),
    icoBg = Color(0xFFEAF3EE),
    icoFg = Color(0xFF103C2E)
)

private val ZamrudDark = OnyxDark.copy(
    headerBg = Color(0xFF0E3126),
    headerFg = Color(0xFFEFF8F4),
    headerMuted = Color(0xFFA9D4C4),
    headerChip = Color(0xFF154234),
    headerBorder = Color(0xFF1C5140),
    surface = Color(0xFF0B110F),
    surfaceLowest = Color(0xFF131C19),
    surfaceLow = Color(0xFF192420),
    surfaceContainer = Color(0xFF21302B),
    outlineVariant = Color(0xFF263832),
    primary = Color(0xFF63D0A5),
    primaryPress = Color(0xFF49B88C),
    onPrimary = Color(0xFF053221),
    primaryContainer = Color(0xFF144836),
    onPrimaryContainer = Color(0xFFC5F1DF),
    icoBg = Color(0xFF1A2B25),
    icoFg = Color(0xFF9DE5C7)
)

private val MarunLight = OnyxLight.copy(
    headerBg = Color(0xFF5B192B),
    headerFg = Color(0xFFFCF8F9),
    headerMuted = Color(0xFFECC6D0),
    headerChip = Color(0xFF702136),
    headerBorder = Color(0xFF45101F),
    surface = Color(0xFFF0ECEE),
    surfaceLow = Color(0xFFF6F3F4),
    surfaceContainer = Color(0xFFE6DDE0),
    outlineVariant = Color(0xFFDFD5D8),
    primary = Color(0xFF5B192B),
    primaryPress = Color(0xFF732339),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF5DCE2),
    onPrimaryContainer = Color(0xFF46101F),
    icoBg = Color(0xFFF5ECEE),
    icoFg = Color(0xFF5B192B)
)

private val MarunDark = OnyxDark.copy(
    headerBg = Color(0xFF461321),
    headerFg = Color(0xFFFCF4F6),
    headerMuted = Color(0xFFE3B4C0),
    headerChip = Color(0xFF5C1B2D),
    headerBorder = Color(0xFF6B2336),
    surface = Color(0xFF120D0F),
    surfaceLowest = Color(0xFF1B1416),
    surfaceLow = Color(0xFF231A1D),
    surfaceContainer = Color(0xFF2D2125),
    outlineVariant = Color(0xFF3B2B30),
    primary = Color(0xFFEE99AE),
    primaryPress = Color(0xFFD97B92),
    onPrimary = Color(0xFF3C0C19),
    primaryContainer = Color(0xFF581D2D),
    onPrimaryContainer = Color(0xFFFAD9E0),
    icoBg = Color(0xFF2B1D21),
    icoFg = Color(0xFFF5BAC8)
)

private val EspressoLight = OnyxLight.copy(
    headerBg = Color(0xFF38261E),
    headerFg = Color(0xFFFAF7F5),
    headerMuted = Color(0xFFDECBC2),
    headerChip = Color(0xFF4B3429),
    headerBorder = Color(0xFF281B15),
    surface = Color(0xFFF2EFEA),
    surfaceLow = Color(0xFFF8F6F2),
    surfaceContainer = Color(0xFFE8E2DA),
    outlineVariant = Color(0xFFDFD7CD),
    primary = Color(0xFF38261E),
    primaryPress = Color(0xFF4D352A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF3E4D5),
    onPrimaryContainer = Color(0xFF332016),
    icoBg = Color(0xFFF4EFE9),
    icoFg = Color(0xFF38261E)
)

private val EspressoDark = OnyxDark.copy(
    headerBg = Color(0xFF2B1D17),
    headerFg = Color(0xFFFAF5F2),
    headerMuted = Color(0xFFD1BEB4),
    headerChip = Color(0xFF3C2921),
    headerBorder = Color(0xFF52382D),
    surface = Color(0xFF130F0D),
    surfaceLowest = Color(0xFF1C1614),
    surfaceLow = Color(0xFF241D1A),
    surfaceContainer = Color(0xFF2F2622),
    outlineVariant = Color(0xFF3D322D),
    primary = Color(0xFFE6AC57),
    primaryPress = Color(0xFFCF933D),
    onPrimary = Color(0xFF291A06),
    primaryContainer = Color(0xFF473114),
    onPrimaryContainer = Color(0xFFF9E1BE),
    icoBg = Color(0xFF29201C),
    icoFg = Color(0xFFF0E4DC)
)

fun resolveMoneyColors(palette: AppPalette, darkTheme: Boolean): MoneyColors {
    return when (palette) {
        AppPalette.ONYX -> if (darkTheme) OnyxDark else OnyxLight
        AppPalette.ZAMRUD -> if (darkTheme) ZamrudDark else ZamrudLight
        AppPalette.MARUN -> if (darkTheme) MarunDark else MarunLight
        AppPalette.ESPRESSO -> if (darkTheme) EspressoDark else EspressoLight
    }
}
