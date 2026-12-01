# MoneyTracker — Design System (`DESIGN.md`)

## Visual Direction
- **Character:** Calm, authoritative, tactile, disciplined — private-banking ledger craft rather than generic fintech gradients.
- **World:** Matte ledger paper and brushed metal cards. Neutral tinted surfaces carry the chrome quietly while color is reserved for meaning (income, warning, overdue) and focal product moments.
- **Focal Moments:**
  1. **Command Balance Card (`Beranda`):** Animated balance figure, safe daily allowance pill, 3-metric strip, and primary tactile action pair.
  2. **Proportional Cashflow Chart (`Analisis`):** Y-axis scaled chart with automatic square-root compression for payday outliers, animated bar heights, and derived savings/daily-average cards.
  3. **Card Detail Plate (`FacilityDetailSheet`):** Matte dark card hero with utilization meter, structured `PlanKindBadge` (`Barang` / `Loan`), and 4-tab statement breakdown.
- **Hard Bans:** Zero hue gradients, zero neon glows, zero glassmorphism blur filler, zero emoji as UI icons, zero raw bracketed system tags (`[Barang]`, `[Loan]`), zero bouncy springs.

## Typography
- **Font Family:** Self-hosted `Plus Jakarta Sans` (`Regular 400`, `Medium 500`, `SemiBold 600`, `Bold 700`) in `app/src/main/res/font/`.
- **Numeric Precision:** `fontFeatureSettings = "tnum"` on all balances, KPIs, tables, charts, and timestamps.
- **Tracking Discipline:** Tight negative letter spacing (`-0.5sp` to `-0.1sp`) strictly reserved for display/headline scales; small text (`bodySmall`, `label*`) uses `0sp` to `+0.15sp` for crisp legibility at Android font scale `1.3x`.

## Color System (`ui/theme/Color.kt`)
Four first-class light & dark palettes (`Onyx`, `Zamrud`, `Marun`, `Espresso`), each built from a tinted neutral ramp with WCAG AA ≥ 4.5:1 contrast:
- **Chrome Surfaces:** `headerBg`, `headerChip`, `headerBorder`, `surface`, `surfaceLowest`, `surfaceLow`, `surfaceContainer`, `outlineVariant`.
- **Semantic Roles:** `income` / `incomeContainer`, `warning` / `warningContainer`, `error` / `errorContainer`, `gold` / `goldSoft`, `badgeGoodsBg/Fg`, `badgeLoanBg/Fg`.

## Grid, Radii & Touch Targets
- **Grid:** Strict `4dp` spacing rhythm (`4`, `8`, `12`, `16`, `24dp`).
- **Nested Radii:** `6dp` micro-badges, `10–12dp` controls/chips/inputs, `16dp` cards/panels, `20dp` modal bottom sheets.
- **Android Native Ergonomics:** Minimum `48dp` primary action heights and `44–48dp` interactive touch targets, full edge-to-edge `WindowInsets` (`statusBarsPadding`, `navigationBarsPadding`, `imePadding`), predictive back support, and adaptive `NavigationRail` on expanded screens (`≥ 600dp`).

## Motion (`ui/theme/Motion.kt`)
- **Single Easing Curve:** `FastOutSlowInEasing` + non-bouncy crisp spring (`dampingRatio = DampingRatioNoBouncy`, `stiffness = 520f`).
- **Durations:** `140ms` color/toggle feedback, `200ms` tab crossfade, `320ms` chart/progress fill.
- **GPU-only Press Feedback:** `Modifier.tactileClickable` uses `graphicsLayer` scale (`0.975f`) with subtle haptic tick.
