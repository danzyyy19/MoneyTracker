package com.danzyyy.moneytracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.ThemePreference
import com.danzyyy.moneytracker.ui.ActiveSheet
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.MoneyTrackerTheme

private fun previewCreditPlanState(): MoneyTrackerUiState {
    val fac = CreditFacility(
        id = "fac_preview",
        name = "Kartu Utama",
        kind = CreditFacilityKind.CREDIT_CARD,
        creditLimit = 15_000_000L,
        statementDay = 15,
        dueDaysAfterStatement = 17,
        monthlyFee = 0L,
        feeLabel = "",
        initialCarryBalance = 0L,
        sortOrder = 0
    )
    return MoneyTrackerUiState(
        isReady = true,
        facilities = listOf(fac)
    )
}

private fun previewPreExistingPlan(): CreditPlan = CreditPlan(
    id = "plan_pre",
    facilityId = "fac_preview",
    kind = CreditPlanKind.CICILAN_BARANG,
    title = "Laptop Kerja",
    principalAmount = 2_000_000L,
    tenorMonths = 12,
    interestRateMonthlyPct = 0.0,
    adminFee = 0L,
    adminFeeMode = AdminFeeMode.FIRST_BILL,
    startYearMonth = "2026-12",
    createdAtMillis = 0L,
    responsiblePerson = "",
    isPreExisting = true,
    startingInstallmentNumber = 9
)

@Composable
private fun CreditPlanFormPreviewHost(palette: AppPalette, pref: ThemePreference) {
    MoneyTrackerTheme(palette = palette, themePreference = pref) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MoneyTheme.colors.surfaceLowest)
        ) {
            AddOrEditCreditPlanSheet(
                sheet = ActiveSheet.AddOrEditCreditPlan(
                    defaultFacilityId = "fac_preview",
                    defaultKind = CreditPlanKind.CICILAN_BARANG,
                    editing = previewPreExistingPlan()
                ),
                state = previewCreditPlanState(),
                onSave = {},
                onDelete = {},
                onAddFacility = {},
                onClose = {}
            )
        }
    }
}

@Preview(name = "InstallmentForm - Onyx Light", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
private fun PreviewFormOnyxLight() = CreditPlanFormPreviewHost(AppPalette.ONYX, ThemePreference.LIGHT)

@Preview(name = "InstallmentForm - Onyx Dark", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
private fun PreviewFormOnyxDark() = CreditPlanFormPreviewHost(AppPalette.ONYX, ThemePreference.DARK)

@Preview(name = "InstallmentForm - Zamrud Light", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
private fun PreviewFormZamrudLight() = CreditPlanFormPreviewHost(AppPalette.ZAMRUD, ThemePreference.LIGHT)

@Preview(name = "InstallmentForm - Zamrud Dark", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
private fun PreviewFormZamrudDark() = CreditPlanFormPreviewHost(AppPalette.ZAMRUD, ThemePreference.DARK)

@Preview(name = "InstallmentForm - Marun Light", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
private fun PreviewFormMarunLight() = CreditPlanFormPreviewHost(AppPalette.MARUN, ThemePreference.LIGHT)

@Preview(name = "InstallmentForm - Marun Dark", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
private fun PreviewFormMarunDark() = CreditPlanFormPreviewHost(AppPalette.MARUN, ThemePreference.DARK)

@Preview(name = "InstallmentForm - Kopi Light", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
private fun PreviewFormKopiLight() = CreditPlanFormPreviewHost(AppPalette.ESPRESSO, ThemePreference.LIGHT)

@Preview(name = "InstallmentForm - Kopi Dark", showBackground = true, widthDp = 390, heightDp = 760)
@Composable
private fun PreviewFormKopiDark() = CreditPlanFormPreviewHost(AppPalette.ESPRESSO, ThemePreference.DARK)
