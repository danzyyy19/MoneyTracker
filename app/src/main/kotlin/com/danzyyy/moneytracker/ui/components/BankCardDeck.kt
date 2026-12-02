package com.danzyyy.moneytracker.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.FacilityStatement
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.ThemePreference
import com.danzyyy.moneytracker.ui.theme.BankCardPalette
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.MoneyTrackerTheme
import com.danzyyy.moneytracker.ui.theme.resolveBankCardPalette
import com.danzyyy.moneytracker.ui.theme.tabular
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.absoluteValue

enum class CardBillStatus(val label: String) {
    LUNAS("Lunas"),
    LEBIH_BAYAR("Lebih bayar"),
    KURANG_BAYAR("Kurang bayar")
}

fun resolveCardBillStatus(stmt: FacilityStatement): CardBillStatus = when {
    stmt.overpaymentCredit > 0L -> CardBillStatus.LEBIH_BAYAR
    stmt.remainingToPay > 0L -> CardBillStatus.KURANG_BAYAR
    else -> CardBillStatus.LUNAS
}

/**
 * Tumpukan kartu kredit / PayLater yang bisa di-swipe dengan animasi spring (Fase 3.2).
 * Hanya menampilkan 4 info inti pada kartu: nama, sisa limit, jatuh tempo, status.
 */
@Composable
fun BankCardDeck(
    statements: List<FacilityStatement>,
    currencySymbol: String,
    masked: Boolean,
    selectedFacilityId: String? = null,
    compact: Boolean = false,
    onCardClick: (FacilityStatement) -> Unit,
    onActivePageChanged: ((FacilityStatement) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (statements.isEmpty()) return
    val c = MoneyTheme.colors
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val initialPage = statements.indexOfFirst { it.facility.id == selectedFacilityId }.coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { statements.size })
    var lastHapticPage by remember { mutableIntStateOf(initialPage) }

    LaunchedEffect(pagerState.currentPage, statements) {
        if (pagerState.currentPage != lastHapticPage) {
            lastHapticPage = pagerState.currentPage
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        statements.getOrNull(pagerState.currentPage)?.let { current ->
            onActivePageChanged?.invoke(current)
        }
    }

    val flingBehavior = PagerDefaults.flingBehavior(
        state = pagerState,
        snapAnimationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = MoneySpacing.screenHorizontal),
            pageSpacing = MoneySpacing.sm,
            flingBehavior = flingBehavior,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val stmt = statements[page]
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
            val scale = lerp(1f, 0.94f, pageOffset.coerceIn(0f, 1f))
            val alpha = lerp(1f, 0.82f, pageOffset.coerceIn(0f, 1f))
            val isExpanded = stmt.facility.id == selectedFacilityId

            BankVisualCard(
                stmt = stmt,
                templateIndex = page + stmt.facility.sortOrder,
                currencySymbol = currencySymbol,
                masked = masked,
                isSelected = isExpanded,
                compact = compact,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCardClick(stmt)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
            )
        }

        if (statements.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MoneySpacing.screenHorizontal),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                statements.forEachIndexed { idx, stmt ->
                    val active = idx == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(6.dp)
                            .width(if (active) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) c.primary else c.outlineVariant)
                            .clickable {
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        page = idx,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            }
                            .semantics { contentDescription = "Kartu ${stmt.facility.name}" }
                    )
                }
            }
        }
    }
}

@Composable
fun BankVisualCard(
    stmt: FacilityStatement,
    templateIndex: Int,
    currencySymbol: String,
    masked: Boolean,
    isSelected: Boolean = false,
    compact: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    val cardPalette = resolveBankCardPalette(templateIndex)
    val status = resolveCardBillStatus(stmt)
    val last4 = CreditCalculator.cardLastFourDigits(stmt.facility)
    val dueText = "Tempo ${CreditCalculator.formatShortDate(stmt.dueDate)}"
    val limitText = if (stmt.facility.creditLimit > 0L) {
        MoneyCalculator.formatMoney(stmt.availableLimit, currencySymbol, masked = masked)
    } else {
        "Tanpa batas limit"
    }

    val (statusBg, statusFg) = when (status) {
        CardBillStatus.LUNAS, CardBillStatus.LEBIH_BAYAR -> c.incomeContainer to c.onIncomeContainer
        CardBillStatus.KURANG_BAYAR -> c.warningContainer to c.onWarningContainer
    }

    val borderColor = if (isSelected) c.accent else cardPalette.border
    val borderWidth = if (isSelected) 2.dp else MoneySpacing.borderWidth

    Box(
        modifier = modifier
            .height(if (compact) 134.dp else 184.dp)
            .clip(MoneyRadius.lgShape)
            .background(cardPalette.base)
            .border(borderWidth, borderColor, MoneyRadius.lgShape)
            .semantics {
                contentDescription = "${stmt.facility.name}, ${stmt.facility.kind.label}, sisa limit $limitText, $dueText, status ${status.label}"
            }
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        // Pola geometri sederhana + arsiran halus (tanpa gradien ungu-biru, tanpa logo bank asli)
        BankCardGeometricPattern(
            palette = cardPalette,
            patternVariant = templateIndex % 3,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (compact) 14.dp else MoneySpacing.lg),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Baris atas: Nama kartu + Status (Lunas / Lebih bayar / Kurang bayar)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = MoneySpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stmt.facility.name,
                        style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = cardPalette.fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (compact) "${stmt.facility.kind.label} · •••• $last4" else stmt.facility.kind.label,
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = cardPalette.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusPill(
                    text = status.label,
                    containerColor = statusBg,
                    contentColor = statusFg
                )
            }

            if (!compact) {
                // Tengah: Chip EMV minimalis + 4 digit terakhir (hanya di ukuran penuh)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EmvChipMark(palette = cardPalette)
                    Text(
                        text = "•••• $last4",
                        style = MaterialTheme.typography.labelLarge.tabular(),
                        color = cardPalette.muted,
                        maxLines = 1
                    )
                }
            }

            // Bawah: Sisa limit & Jatuh tempo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Sisa limit",
                        style = MaterialTheme.typography.labelSmall,
                        color = cardPalette.muted,
                        maxLines = 1
                    )
                    Text(
                        text = limitText,
                        style = (if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge).tabular(),
                        fontWeight = FontWeight.Bold,
                        color = cardPalette.fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(MoneySpacing.sm))
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = dueText,
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        fontWeight = FontWeight.SemiBold,
                        color = cardPalette.fg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun BankCardGeometricPattern(
    palette: BankCardPalette,
    patternVariant: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Pita diagonal / blok tonal sangat halus
        drawRect(
            color = palette.accentBand,
            topLeft = Offset(w * 0.58f, 0f),
            size = Size(w * 0.42f, h)
        )
        val stroke = Stroke(width = 1.dp.toPx())
        when (patternVariant) {
            0 -> {
                drawCircle(
                    color = palette.patternStroke,
                    radius = h * 0.55f,
                    center = Offset(w * 0.88f, h * 0.22f),
                    style = stroke
                )
                drawCircle(
                    color = palette.patternStroke,
                    radius = h * 0.36f,
                    center = Offset(w * 0.88f, h * 0.22f),
                    style = stroke
                )
            }
            1 -> {
                for (i in 0..3) {
                    val x = w * (0.64f + i * 0.09f)
                    drawLine(
                        color = palette.patternStroke,
                        start = Offset(x, 0f),
                        end = Offset(x - h * 0.25f, h),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            else -> {
                drawRoundRect(
                    color = palette.patternStroke,
                    topLeft = Offset(w * 0.66f, h * 0.14f),
                    size = Size(w * 0.28f, h * 0.72f),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                    style = stroke
                )
            }
        }
    }
}

@Composable
private fun EmvChipMark(palette: BankCardPalette) {
    Canvas(modifier = Modifier.size(width = 34.dp, height = 24.dp)) {
        val r = 4.dp.toPx()
        drawRoundRect(
            color = palette.chipBg,
            size = size,
            cornerRadius = CornerRadius(r, r)
        )
        val lineW = 1.dp.toPx()
        drawLine(
            color = palette.chipLine,
            start = Offset(0f, size.height * 0.5f),
            end = Offset(size.width, size.height * 0.5f),
            strokeWidth = lineW
        )
        drawLine(
            color = palette.chipLine,
            start = Offset(size.width * 0.36f, 0f),
            end = Offset(size.width * 0.36f, size.height),
            strokeWidth = lineW
        )
        drawLine(
            color = palette.chipLine,
            start = Offset(size.width * 0.68f, 0f),
            end = Offset(size.width * 0.68f, size.height),
            strokeWidth = lineW
        )
    }
}

private fun samplePreviewStatements(): List<FacilityStatement> {
    val f1 = CreditFacility(
        id = "fac_1",
        name = "Kartu Utama",
        kind = CreditFacilityKind.CREDIT_CARD,
        creditLimit = 20_000_000L,
        statementDay = 15,
        dueDaysAfterStatement = 17,
        monthlyFee = 0L,
        feeLabel = "",
        initialCarryBalance = 0L,
        sortOrder = 0
    )
    val f2 = CreditFacility(
        id = "fac_2",
        name = "PayLater Belanja",
        kind = CreditFacilityKind.PAYLATER,
        creditLimit = 8_000_000L,
        statementDay = 25,
        dueDaysAfterStatement = 10,
        monthlyFee = 0L,
        feeLabel = "",
        initialCarryBalance = 0L,
        sortOrder = 1
    )
    return listOf(
        FacilityStatement(
            facility = f1,
            cycleYearMonth = "2026-12",
            statementDate = LocalDate.of(2026, 12, 15),
            dueDate = LocalDate.of(2027, 1, 1),
            activeDues = emptyList(),
            allFacilityPlans = emptyList(),
            previousCarry = 0L,
            installmentsSubtotal = 1_350_000L,
            statementFee = 0L,
            grossBill = 1_350_000L,
            paidThisCycle = 1_350_000L,
            closingBalance = 0L,
            usedPrincipalLimit = 4_200_000L
        ),
        FacilityStatement(
            facility = f2,
            cycleYearMonth = "2026-12",
            statementDate = LocalDate.of(2026, 12, 25),
            dueDate = LocalDate.of(2027, 1, 4),
            activeDues = emptyList(),
            allFacilityPlans = emptyList(),
            previousCarry = 0L,
            installmentsSubtotal = 850_000L,
            statementFee = 0L,
            grossBill = 850_000L,
            paidThisCycle = 0L,
            closingBalance = 850_000L,
            usedPrincipalLimit = 2_100_000L
        )
    )
}

@Composable
private fun BankCardDeckPreviewHost(palette: AppPalette, pref: ThemePreference) {
    MoneyTrackerTheme(palette = palette, themePreference = pref) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MoneyTheme.colors.surface)
                .padding(vertical = MoneySpacing.md)
        ) {
            BankCardDeck(
                statements = samplePreviewStatements(),
                currencySymbol = "Rp",
                masked = false,
                selectedFacilityId = "fac_1",
                onCardClick = {}
            )
        }
    }
}

@Preview(name = "BankCardDeck - Onyx Light", showBackground = true, widthDp = 390)
@Composable
private fun PreviewBankCardOnyxLight() = BankCardDeckPreviewHost(AppPalette.ONYX, ThemePreference.LIGHT)

@Preview(name = "BankCardDeck - Onyx Dark", showBackground = true, widthDp = 390)
@Composable
private fun PreviewBankCardOnyxDark() = BankCardDeckPreviewHost(AppPalette.ONYX, ThemePreference.DARK)

@Preview(name = "BankCardDeck - Zamrud Light", showBackground = true, widthDp = 390)
@Composable
private fun PreviewBankCardZamrudLight() = BankCardDeckPreviewHost(AppPalette.ZAMRUD, ThemePreference.LIGHT)

@Preview(name = "BankCardDeck - Zamrud Dark", showBackground = true, widthDp = 390)
@Composable
private fun PreviewBankCardZamrudDark() = BankCardDeckPreviewHost(AppPalette.ZAMRUD, ThemePreference.DARK)

@Preview(name = "BankCardDeck - Marun Light", showBackground = true, widthDp = 390)
@Composable
private fun PreviewBankCardMarunLight() = BankCardDeckPreviewHost(AppPalette.MARUN, ThemePreference.LIGHT)

@Preview(name = "BankCardDeck - Marun Dark", showBackground = true, widthDp = 390)
@Composable
private fun PreviewBankCardMarunDark() = BankCardDeckPreviewHost(AppPalette.MARUN, ThemePreference.DARK)

@Preview(name = "BankCardDeck - Kopi Light", showBackground = true, widthDp = 390)
@Composable
private fun PreviewBankCardKopiLight() = BankCardDeckPreviewHost(AppPalette.ESPRESSO, ThemePreference.LIGHT)

@Preview(name = "BankCardDeck - Kopi Dark", showBackground = true, widthDp = 390)
@Composable
private fun PreviewBankCardKopiDark() = BankCardDeckPreviewHost(AppPalette.ESPRESSO, ThemePreference.DARK)
