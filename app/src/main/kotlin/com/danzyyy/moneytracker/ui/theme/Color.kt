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
    /** Tonal & outline tokens untuk tombol sekunder di atas kartu hero gelap (Fase 2.1). */
    val headerSecondaryBg: Color,
    val headerSecondaryBorder: Color,
    val headerSecondaryFg: Color,
    /** Warna teks/ikon kontras tinggi di atas aksen emas/utama. */
    val onAccent: Color,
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
    val onPositive: Color,
    val incomeContainer: Color,
    val onIncomeContainer: Color,
    val error: Color,
    val onNegative: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val barTrack: Color,
    val headerIncome: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val badgeGoodsBg: Color,
    val badgeGoodsFg: Color,
    val badgeLoanBg: Color,
    val badgeLoanFg: Color
) {
    /** Alias semantik (Fase 2.1): surface, container, onSurface, accent, positive, negative, warning, outline. */
    val container: Color get() = surfaceLowest
    val accent: Color get() = headerArc
    val positive: Color get() = income
    val negative: Color get() = error
}

private val OnyxLight = MoneyColors(
    isDark = false,
    headerBg = Color(0xFF14171C),
    headerFg = Color(0xFFFAFBFD),
    headerMuted = Color(0xFFB4BCC8),
    headerChip = Color(0xFF20252E),
    headerBorder = Color(0xFF343C4A),
    headerArc = Color(0xFFE5B54F),
    headerSecondaryBg = Color(0xFF252B36),
    headerSecondaryBorder = Color(0xFF4B5566),
    headerSecondaryFg = Color(0xFFFAFBFD),
    onAccent = Color(0xFF171307),
    surface = Color(0xFFF1F3F6),
    surfaceLowest = Color(0xFFFFFFFF),
    surfaceLow = Color(0xFFF6F7F9),
    surfaceContainer = Color(0xFFE7EAEF),
    onSurface = Color(0xFF111418),
    onSurfaceVariant = Color(0xFF525B68),
    outline = Color(0xFF7B8594),
    outlineVariant = Color(0xFFDFE4EB),
    primary = Color(0xFF14171C),
    primaryPress = Color(0xFF282E38),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF7ECD1),
    onPrimaryContainer = Color(0xFF472F00),
    icoBg = Color(0xFFF2F4F8),
    icoFg = Color(0xFF1A1E24),
    gold = Color(0xFF8F5B00),
    goldSoft = Color(0xFFFAF0D4),
    income = Color(0xFF0A734B),
    onPositive = Color(0xFFFFFFFF),
    incomeContainer = Color(0xFFDDF4EA),
    onIncomeContainer = Color(0xFF06432B),
    error = Color(0xFFC02626),
    onNegative = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFCECEC),
    onErrorContainer = Color(0xFF6B1414),
    barTrack = Color(0xFFE6E9EF),
    headerIncome = Color(0xFF6BE0B2),
    warning = Color(0xFF9A5700),
    warningContainer = Color(0xFFFEF3DF),
    onWarningContainer = Color(0xFF5A3400),
    badgeGoodsBg = Color(0xFFEBEEF3),
    badgeGoodsFg = Color(0xFF3A4350),
    badgeLoanBg = Color(0xFFFCF0D7),
    badgeLoanFg = Color(0xFF724600)
)

private val OnyxDark = MoneyColors(
    isDark = true,
    headerBg = Color(0xFF121519),
    headerFg = Color(0xFFF4F6F9),
    headerMuted = Color(0xFFA8B1BE),
    headerChip = Color(0xFF1D222A),
    headerBorder = Color(0xFF323946),
    headerArc = Color(0xFFE6B64E),
    headerSecondaryBg = Color(0xFF232933),
    headerSecondaryBorder = Color(0xFF4A5466),
    headerSecondaryFg = Color(0xFFF4F6F9),
    onAccent = Color(0xFF171307),
    surface = Color(0xFF0B0D10),
    surfaceLowest = Color(0xFF14171C),
    surfaceLow = Color(0xFF1B1F26),
    surfaceContainer = Color(0xFF242A33),
    onSurface = Color(0xFFF1F3F6),
    onSurfaceVariant = Color(0xFFA7B0BD),
    outline = Color(0xFF6D7785),
    outlineVariant = Color(0xFF2A313C),
    primary = Color(0xFFE6B64E),
    primaryPress = Color(0xFFCE9D36),
    onPrimary = Color(0xFF171204),
    primaryContainer = Color(0xFF362A0F),
    onPrimaryContainer = Color(0xFFF8E1AE),
    icoBg = Color(0xFF1F242C),
    icoFg = Color(0xFFE8ECF2),
    gold = Color(0xFFE8B74B),
    goldSoft = Color(0xFF3D2E0B),
    income = Color(0xFF5CD6A6),
    onPositive = Color(0xFF052E1E),
    incomeContainer = Color(0xFF0F3E2C),
    onIncomeContainer = Color(0xFFBFF0DC),
    error = Color(0xFFF28B82),
    onNegative = Color(0xFF3E0B09),
    errorContainer = Color(0xFF521A1A),
    onErrorContainer = Color(0xFFFAD3D0),
    barTrack = Color(0xFF242A33),
    headerIncome = Color(0xFF64DCA9),
    warning = Color(0xFFF2B84B),
    warningContainer = Color(0xFF3D2C0D),
    onWarningContainer = Color(0xFFFCE2B0),
    badgeGoodsBg = Color(0xFF252B35),
    badgeGoodsFg = Color(0xFFC8D0DC),
    badgeLoanBg = Color(0xFF3A2C10),
    badgeLoanFg = Color(0xFFF4CA6B)
)

private val ZamrudLight = OnyxLight.copy(
    headerBg = Color(0xFF0F392C),
    headerFg = Color(0xFFF7FBF9),
    headerMuted = Color(0xFFBEE3D7),
    headerChip = Color(0xFF174E3D),
    headerBorder = Color(0xFF296E57),
    headerSecondaryBg = Color(0xFF1C5A46),
    headerSecondaryBorder = Color(0xFF428E74),
    headerSecondaryFg = Color(0xFFF7FBF9),
    surface = Color(0xFFEEF2F0),
    surfaceLow = Color(0xFFF5F8F6),
    surfaceContainer = Color(0xFFE1E9E5),
    outlineVariant = Color(0xFFD7E2DC),
    primary = Color(0xFF0F392C),
    primaryPress = Color(0xFF18513F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6ECE2),
    onPrimaryContainer = Color(0xFF0A2A20),
    icoBg = Color(0xFFEDF5F1),
    icoFg = Color(0xFF0F392C),
    badgeGoodsBg = Color(0xFFE4EEE9),
    badgeGoodsFg = Color(0xFF194235)
)

private val ZamrudDark = OnyxDark.copy(
    headerBg = Color(0xFF0D2E24),
    headerFg = Color(0xFFEFF8F4),
    headerMuted = Color(0xFFB0D9CA),
    headerChip = Color(0xFF154234),
    headerBorder = Color(0xFF25614D),
    headerSecondaryBg = Color(0xFF1A4E3E),
    headerSecondaryBorder = Color(0xFF3B8169),
    headerSecondaryFg = Color(0xFFEFF8F4),
    surface = Color(0xFF09100E),
    surfaceLowest = Color(0xFF111A17),
    surfaceLow = Color(0xFF17231F),
    surfaceContainer = Color(0xFF1F2F2A),
    outlineVariant = Color(0xFF263B34),
    primary = Color(0xFF63D0A5),
    primaryPress = Color(0xFF49B88C),
    onPrimary = Color(0xFF053221),
    primaryContainer = Color(0xFF134534),
    onPrimaryContainer = Color(0xFFC5F1DF),
    icoBg = Color(0xFF182923),
    icoFg = Color(0xFF9EE5C7),
    badgeGoodsBg = Color(0xFF1B2E27),
    badgeGoodsFg = Color(0xFFBBE7D5)
)

private val MarunLight = OnyxLight.copy(
    headerBg = Color(0xFF561829),
    headerFg = Color(0xFFFCF8F9),
    headerMuted = Color(0xFFEECAD3),
    headerChip = Color(0xFF6D2136),
    headerBorder = Color(0xFF8B324A),
    headerSecondaryBg = Color(0xFF77253C),
    headerSecondaryBorder = Color(0xFFAE4B67),
    headerSecondaryFg = Color(0xFFFCF8F9),
    surface = Color(0xFFF2EFF0),
    surfaceLow = Color(0xFFF8F5F6),
    surfaceContainer = Color(0xFFE8DFE2),
    outlineVariant = Color(0xFFE0D5D9),
    primary = Color(0xFF561829),
    primaryPress = Color(0xFF6E2237),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF6DDE3),
    onPrimaryContainer = Color(0xFF44101E),
    icoBg = Color(0xFFF6EEF0),
    icoFg = Color(0xFF561829),
    badgeGoodsBg = Color(0xFFF0E4E7),
    badgeGoodsFg = Color(0xFF551F2E)
)

private val MarunDark = OnyxDark.copy(
    headerBg = Color(0xFF421220),
    headerFg = Color(0xFFFCF4F6),
    headerMuted = Color(0xFFE7BAC6),
    headerChip = Color(0xFF591B2D),
    headerBorder = Color(0xFF792940),
    headerSecondaryBg = Color(0xFF652034),
    headerSecondaryBorder = Color(0xFF9E445E),
    headerSecondaryFg = Color(0xFFFCF4F6),
    surface = Color(0xFF110C0E),
    surfaceLowest = Color(0xFF1A1315),
    surfaceLow = Color(0xFF22191C),
    surfaceContainer = Color(0xFF2C2024),
    onSurfaceVariant = Color(0xFFB3ABB0),
    outlineVariant = Color(0xFF3C2B31),
    primary = Color(0xFFEE99AE),
    primaryPress = Color(0xFFD97B92),
    onPrimary = Color(0xFF3C0C19),
    primaryContainer = Color(0xFF561C2C),
    onPrimaryContainer = Color(0xFFFAD9E0),
    icoBg = Color(0xFF2A1C20),
    icoFg = Color(0xFFF5BAC8),
    badgeGoodsBg = Color(0xFF311F24),
    badgeGoodsFg = Color(0xFFF0C8D2)
)

private val EspressoLight = OnyxLight.copy(
    headerBg = Color(0xFF35241C),
    headerFg = Color(0xFFFAF7F5),
    headerMuted = Color(0xFFE0CFC7),
    headerChip = Color(0xFF4A3328),
    headerBorder = Color(0xFF684A3B),
    headerSecondaryBg = Color(0xFF52392D),
    headerSecondaryBorder = Color(0xFF846150),
    headerSecondaryFg = Color(0xFFFAF7F5),
    surface = Color(0xFFF3F0EC),
    surfaceLow = Color(0xFFF9F7F4),
    surfaceContainer = Color(0xFFEAE4DC),
    outlineVariant = Color(0xFFE0D9CE),
    primary = Color(0xFF35241C),
    primaryPress = Color(0xFF4A3328),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF4E5D6),
    onPrimaryContainer = Color(0xFF321F15),
    icoBg = Color(0xFFF5F0EA),
    icoFg = Color(0xFF35241C),
    badgeGoodsBg = Color(0xFFEDE6DE),
    badgeGoodsFg = Color(0xFF453025)
)

private val EspressoDark = OnyxDark.copy(
    headerBg = Color(0xFF281B15),
    headerFg = Color(0xFFFAF5F2),
    headerMuted = Color(0xFFD6C4BA),
    headerChip = Color(0xFF3B2920),
    headerBorder = Color(0xFF5B4033),
    headerSecondaryBg = Color(0xFF453026),
    headerSecondaryBorder = Color(0xFF7B5A4A),
    headerSecondaryFg = Color(0xFFFAF5F2),
    surface = Color(0xFF120E0C),
    surfaceLowest = Color(0xFF1B1513),
    surfaceLow = Color(0xFF231C19),
    surfaceContainer = Color(0xFF2E2521),
    onSurfaceVariant = Color(0xFFB5ACA6),
    outlineVariant = Color(0xFF3E332E),
    primary = Color(0xFFE6AC57),
    primaryPress = Color(0xFFCF933D),
    onPrimary = Color(0xFF291A06),
    primaryContainer = Color(0xFF453014),
    onPrimaryContainer = Color(0xFFF9E1BE),
    icoBg = Color(0xFF281F1B),
    icoFg = Color(0xFFF0E4DC),
    badgeGoodsBg = Color(0xFF322620),
    badgeGoodsFg = Color(0xFFE5D2C7)
)

fun resolveMoneyColors(palette: AppPalette, darkTheme: Boolean): MoneyColors {
    return when (palette) {
        AppPalette.ONYX -> if (darkTheme) OnyxDark else OnyxLight
        AppPalette.ZAMRUD -> if (darkTheme) ZamrudDark else ZamrudLight
        AppPalette.MARUN -> if (darkTheme) MarunDark else MarunLight
        AppPalette.ESPRESSO -> if (darkTheme) EspressoDark else EspressoLight
    }
}

/**
 * Pasangan warna swatch (utama, aksen) dari token tema resmi untuk pemilih palet di Akun.
 */
fun palettePreviewSwatches(palette: AppPalette): Pair<Color, Color> {
    val light = resolveMoneyColors(palette, darkTheme = false)
    val dark = resolveMoneyColors(palette, darkTheme = true)
    return light.headerBg to dark.primary
}

/**
 * 6 template warna kartu visual ala kartu bank yang halus & natural (Fase 3.2).
 * Tanpa gradien ungu-biru dan tanpa logo bank asli.
 */
@Immutable
data class BankCardPalette(
    val base: Color,
    val accentBand: Color,
    val patternStroke: Color,
    val border: Color,
    val fg: Color,
    val muted: Color,
    val chipBg: Color,
    val chipLine: Color
)

private val BankCardTemplates: List<BankCardPalette> = listOf(
    // 1. Obsidian Graphite
    BankCardPalette(
        base = Color(0xFF1A1F26),
        accentBand = Color(0xFF232A34),
        patternStroke = Color(0x1FFAFBFD),
        border = Color(0xFF333C49),
        fg = Color(0xFFF6F8FB),
        muted = Color(0xFFB5BECA),
        chipBg = Color(0xFFD8BA73),
        chipLine = Color(0xFF8C7235)
    ),
    // 2. Deep Pine Forest
    BankCardPalette(
        base = Color(0xFF14362B),
        accentBand = Color(0xFF1C493A),
        patternStroke = Color(0x1FF2FAF6),
        border = Color(0xFF2B6350),
        fg = Color(0xFFF4FAF7),
        muted = Color(0xFFB5D7CA),
        chipBg = Color(0xFFDDC07B),
        chipLine = Color(0xFF8B7133)
    ),
    // 3. Warm Burgundy
    BankCardPalette(
        base = Color(0xFF4F1B29),
        accentBand = Color(0xFF632436),
        patternStroke = Color(0x1FFDF5F7),
        border = Color(0xFF81354B),
        fg = Color(0xFFFCF6F7),
        muted = Color(0xFFE6C2CC),
        chipBg = Color(0xFFE0C484),
        chipLine = Color(0xFF8D7239)
    ),
    // 4. Roasted Espresso
    BankCardPalette(
        base = Color(0xFF3A2820),
        accentBand = Color(0xFF4B352B),
        patternStroke = Color(0x1FFAF6F3),
        border = Color(0xFF684C3E),
        fg = Color(0xFFFAF6F3),
        muted = Color(0xFFDCC9BF),
        chipBg = Color(0xFFDDBB70),
        chipLine = Color(0xFF886B2F)
    ),
    // 5. Coastal Slate Teal
    BankCardPalette(
        base = Color(0xFF1A333D),
        accentBand = Color(0xFF234451),
        patternStroke = Color(0x1FF2F8FA),
        border = Color(0xFF335E6E),
        fg = Color(0xFFF3F8FA),
        muted = Color(0xFFB7D1DC),
        chipBg = Color(0xFFD6C08A),
        chipLine = Color(0xFF857142)
    ),
    // 6. Warm Charcoal Olive
    BankCardPalette(
        base = Color(0xFF2B2E24),
        accentBand = Color(0xFF393D30),
        patternStroke = Color(0x1FF7F8F4),
        border = Color(0xFF535846),
        fg = Color(0xFFF7F8F4),
        muted = Color(0xFFC9CEBE),
        chipBg = Color(0xFFDFC178),
        chipLine = Color(0xFF8B7134)
    )
)

fun resolveBankCardPalette(templateIndex: Int): BankCardPalette {
    val safe = ((templateIndex % BankCardTemplates.size) + BankCardTemplates.size) % BankCardTemplates.size
    return BankCardTemplates[safe]
}
