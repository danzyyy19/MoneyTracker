package com.danzyyy.moneytracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.FacilityStatement
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.QuickActionId
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.components.ChevronVector
import com.danzyyy.moneytracker.ui.components.CreditFacilityVector
import com.danzyyy.moneytracker.ui.components.DropdownOption
import com.danzyyy.moneytracker.ui.components.FilterDropdownButton
import com.danzyyy.moneytracker.ui.components.FlatProgressTrack
import com.danzyyy.moneytracker.ui.components.GuidedEmptyState
import com.danzyyy.moneytracker.ui.components.HeaderPeriodDropdownPill
import com.danzyyy.moneytracker.ui.components.HeaderWatermark
import com.danzyyy.moneytracker.ui.components.PlanKindBadge
import com.danzyyy.moneytracker.ui.components.PrimaryActionButton
import com.danzyyy.moneytracker.ui.components.QuickActionVector
import com.danzyyy.moneytracker.ui.components.SecondaryActionButton
import com.danzyyy.moneytracker.ui.components.SectionBand
import com.danzyyy.moneytracker.ui.components.SectionHeader
import com.danzyyy.moneytracker.ui.components.StatusPill
import com.danzyyy.moneytracker.ui.components.YearMonthDayPickerDialog
import com.danzyyy.moneytracker.ui.theme.AnimatedCurrencyText
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.tactileClickable
import java.time.LocalDate

@Composable
fun CicilanScreen(
    state: MoneyTrackerUiState,
    onSelectMonthYear: (year: Int, month: Int) -> Unit,
    onSelectPersonFilter: (String) -> Unit,
    onAddFacility: (CreditFacilityKind) -> Unit,
    @Suppress("UNUSED_PARAMETER") onEditFacility: (CreditFacility) -> Unit,
    onOpenFacilityDetail: (String) -> Unit,
    onAddPlan: (String?, CreditPlanKind) -> Unit,
    onEditPlan: (CreditPlan) -> Unit,
    onPayStatement: (FacilityStatement) -> Unit,
    onOpenBillingContacts: () -> Unit = {},
    onOpenExportStatement: (String) -> Unit = {},
    onOpenRecurringBills: () -> Unit,
    onOpenDebts: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val viewedMonthLabel = CreditCalculator.formatYearMonthLabel(state.viewedCreditYearMonth)
    var showMonthPicker by remember { mutableStateOf(false) }

    if (showMonthPicker) {
        val currentYm = CreditCalculator.parseYearMonth(state.viewedCreditYearMonth)
        YearMonthDayPickerDialog(
            title = "Pilih Tahun & Bulan Tagihan",
            initialYear = currentYm.year,
            initialMonth = currentYm.monthValue,
            includeDayPicker = false,
            onDismiss = { showMonthPicker = false },
            onConfirm = { yr, mo, _ ->
                showMonthPicker = false
                onSelectMonthYear(yr, mo)
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surfaceLowest),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Header & Consolidated Monthly Credit Summary
        item(key = "cicilan_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.headerBg)
            ) {
                HeaderWatermark(modifier = Modifier.matchParentSize())

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Cicilan & Kartu",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.headerFg
                            )
                            Text(
                                text = "Kartu Kredit, PayLater & Pinjaman",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.headerMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        HeaderPeriodDropdownPill(
                            label = viewedMonthLabel,
                            onClick = { showMonthPicker = true }
                        )
                    }

                    // Summary Panel
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.headerChip)
                            .border(1.dp, c.headerBorder, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Belum dibayar ($viewedMonthLabel)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.headerMuted
                                )
                                AnimatedCurrencyText(
                                    text = MoneyCalculator.formatMoney(state.totalViewedCreditRemaining, sym, masked = state.hideAmounts),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = c.headerFg
                                )
                            }
                            VerticalDivider(modifier = Modifier.fillMaxHeight(), color = c.headerBorder, thickness = 1.dp)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Sudah dibayar bulan ini",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.headerMuted
                                )
                                AnimatedCurrencyText(
                                    text = MoneyCalculator.formatMoney(state.viewedCycleStats.installmentExpense, sym, masked = state.hideAmounts),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = c.headerArc
                                )
                            }
                        }

                        // 2 Direct Creation Shortcuts
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HeaderActionChip(
                                label = "+ Kartu / PayLater",
                                accent = true,
                                onClick = { onAddFacility(CreditFacilityKind.CREDIT_CARD) },
                                modifier = Modifier.weight(1f)
                            )
                            HeaderActionChip(
                                label = "+ Tambah Cicilan",
                                accent = false,
                                onClick = { onAddPlan(state.facilities.firstOrNull()?.id, CreditPlanKind.CICILAN_BARANG) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 1b. Tagihan Per Orang (Dropdown Filter + Export PDF/Foto + Daftar Kontak)
        if (state.creditPlans.isNotEmpty() || state.billingContacts.isNotEmpty()) {
            item(key = "credit_person_filter") {
                PersonResponsibilitySection(
                    state = state,
                    viewedMonthLabel = viewedMonthLabel,
                    onSelectPersonFilter = onSelectPersonFilter,
                    onOpenContacts = onOpenBillingContacts,
                    onExportStatement = onOpenExportStatement,
                    onEditPlan = onEditPlan
                )
                SectionBand()
            }
        }

        // 2. Statements per Credit Card / PayLater
        if (state.viewedFacilityStatements.isEmpty()) {
            item(key = "empty_facilities") {
                Box(modifier = Modifier.padding(16.dp)) {
                    GuidedEmptyState(
                        title = "Belum ada Kartu Kredit atau PayLater",
                        subtitle = "Tambahkan kartu kredit atau akun PayLater untuk menggabungkan cicilan barang dan pinjaman ke satu tagihan bulanan",
                        actionLabel = "Tambah Kartu / PayLater",
                        onAction = { onAddFacility(CreditFacilityKind.CREDIT_CARD) }
                    )
                }
                SectionBand()
            }
        } else {
            val displayedStatements = if (state.creditPersonFilter == "semua") {
                state.viewedFacilityStatements
            } else {
                state.viewedFacilityStatements.filter { stmt ->
                    stmt.allFacilityPlans.any { it.ownerDisplayLabel == state.creditPersonFilter }
                }
            }
            displayedStatements.forEach { stmt ->
                item(key = "stmt_${stmt.facility.id}") {
                    FacilityStatementBlock(
                        stmt = stmt,
                        personFilter = state.creditPersonFilter,
                        currencySymbol = sym,
                        masked = state.hideAmounts,
                        onOpenDetail = { onOpenFacilityDetail(stmt.facility.id) },
                        onAddPlan = { onAddPlan(stmt.facility.id, CreditPlanKind.CICILAN_BARANG) },
                        onEditPlan = onEditPlan,
                        onPayBill = { onPayStatement(stmt) }
                    )
                    SectionBand()
                }
            }
        }

        // 3. Daftar Orang, Tagihan Rutin & Catatan Hutang Band
        item(key = "other_obligations") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.surfaceLowest)
            ) {
                SectionHeader(
                    title = "Kontak, Tagihan Rutin & Hutang",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
                HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .clickable(onClick = onOpenBillingContacts)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.icoBg),
                        contentAlignment = Alignment.Center
                    ) {
                        QuickActionVector(action = QuickActionId.CICILAN, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Daftar Orang & Kontak Tagihan", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                        Text(
                            text = if (state.billingContacts.isEmpty()) {
                                "Simpan nama, No. HP & email untuk kirim tagihan"
                            } else {
                                "${state.billingContacts.size} kontak tersimpan · Bagikan PDF / Foto"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceVariant
                        )
                    }
                    ChevronVector(color = c.onSurfaceVariant, sizeDp = 15.dp)
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = c.outlineVariant,
                    thickness = 1.dp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .clickable(onClick = onOpenRecurringBills)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.icoBg),
                        contentAlignment = Alignment.Center
                    ) {
                        QuickActionVector(action = QuickActionId.TAGIHAN, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Tagihan Bulanan Rutin", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                        Text(
                            text = if (state.recurringBills.isEmpty()) "Listrik, internet, langganan" else "${state.unpaidBillsCount} belum dibayar dari ${state.recurringBills.size} tagihan",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceVariant
                        )
                    }
                    ChevronVector(color = c.onSurfaceVariant, sizeDp = 15.dp)
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = c.outlineVariant,
                    thickness = 1.dp
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .clickable(onClick = onOpenDebts)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.icoBg),
                        contentAlignment = Alignment.Center
                    ) {
                        QuickActionVector(action = QuickActionId.HUTANG, modifier = Modifier.size(20.dp))
                    }
                    val activeDebts = state.debts.count { !it.settled }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Hutang & Piutang Pribadi", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                        Text(
                            text = if (state.debts.isEmpty()) "Catat pinjaman & pelunasan bertahap" else "$activeDebts catatan belum lunas",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceVariant
                        )
                    }
                    ChevronVector(color = c.onSurfaceVariant, sizeDp = 15.dp)
                }
            }
        }
    }
}

@Composable
private fun HeaderActionChip(
    label: String,
    accent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (accent) c.headerArc else c.headerBg)
            .border(1.dp, if (accent) c.headerArc else c.headerBorder, RoundedCornerShape(12.dp))
            .tactileClickable(haptic = true, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (accent) Color(0xFF171307) else c.headerFg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PersonResponsibilitySection(
    state: MoneyTrackerUiState,
    viewedMonthLabel: String,
    onSelectPersonFilter: (String) -> Unit,
    onOpenContacts: () -> Unit,
    onExportStatement: (String) -> Unit,
    onEditPlan: (CreditPlan) -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val masked = state.hideAmounts
    val targetYm = CreditCalculator.parseYearMonth(state.viewedCreditYearMonth)
    val stmtByFacility = state.viewedFacilityStatements.associateBy { it.facility.id }
    val contactsByName = remember(state.billingContacts) {
        state.billingContacts.associateBy { it.name.trim().lowercase() }
    }

    val dropdownOptions = remember(state.creditPersonSummaries, viewedMonthLabel, sym, masked) {
        buildList {
            add(DropdownOption("semua", "Semua Orang", "Gabungan semua penanggung jawab"))
            state.creditPersonSummaries.forEach { summary ->
                add(
                    DropdownOption(
                        value = summary.personName,
                        label = summary.personName,
                        subtitle = "${summary.activePlanCount} cicilan · $viewedMonthLabel ${MoneyCalculator.formatMoney(summary.currentMonthDue, sym, masked = masked)}"
                    )
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.surfaceLowest)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tagihan Per Orang",
                style = MaterialTheme.typography.titleMedium,
                color = c.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SecondaryActionButton(
                    text = "Kontak",
                    onClick = onOpenContacts
                )
                SecondaryActionButton(
                    text = "PDF / Foto",
                    onClick = { onExportStatement(state.creditPersonFilter) }
                )
            }
        }

        // Sleek Dropdown Filter (replaces horizontal chip strip)
        FilterDropdownButton(
            selectedValue = state.creditPersonFilter,
            options = dropdownOptions,
            onSelect = onSelectPersonFilter,
            isFiltered = state.creditPersonFilter != "semua",
            placeholder = "Semua Orang",
            modifier = Modifier.fillMaxWidth()
        )

        if (state.creditPersonSummaries.isEmpty()) {
            Text(
                text = "Belum ada cicilan tercatat. Tambah cicilan agar rincian tagihan per orang muncul di sini.",
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant
            )
        } else if (state.creditPersonFilter == "semua") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.surfaceLow)
                    .border(1.dp, c.outlineVariant, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.creditPersonSummaries.forEachIndexed { idx, summary ->
                    if (idx > 0) HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                    val contact = contactsByName[summary.personName.trim().lowercase()]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectPersonFilter(summary.personName) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = summary.personName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = c.onSurface
                                )
                                if (contact != null && (contact.phone.isNotBlank() || contact.email.isNotBlank())) {
                                    StatusPill(
                                        text = "Kontak ada",
                                        containerColor = c.incomeContainer,
                                        contentColor = c.onIncomeContainer
                                    )
                                }
                            }
                            Text(
                                text = "${summary.activePlanCount} cicilan · $viewedMonthLabel ${MoneyCalculator.formatMoney(summary.currentMonthDue, sym, masked = masked)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = c.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = MoneyCalculator.formatMoney(summary.totalRemainingObligation, sym, masked = masked),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold),
                                color = c.onSurface
                            )
                            Text(
                                text = "Sisa s/d lunas",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            val selectedSummary = state.creditPersonSummaries.firstOrNull { it.personName == state.creditPersonFilter }
            val ownerPlans = state.creditPlans.filter { it.ownerDisplayLabel == state.creditPersonFilter }
            val contact = contactsByName[state.creditPersonFilter.trim().lowercase()]
            if (selectedSummary != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.surfaceLow)
                        .border(1.dp, c.primary.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (contact != null && (contact.phone.isNotBlank() || contact.email.isNotBlank())) {
                        val contactLine = listOfNotNull(
                            contact.phone.takeIf { it.isNotBlank() },
                            contact.email.takeIf { it.isNotBlank() }
                        ).joinToString(" · ")
                        Text(
                            text = contactLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = c.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Tagihan $viewedMonthLabel (${selectedSummary.personName})",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onSurfaceVariant
                            )
                            Text(
                                text = MoneyCalculator.formatMoney(selectedSummary.currentMonthDue, sym, masked = masked),
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                color = c.onSurface
                            )
                        }
                        VerticalDivider(modifier = Modifier.fillMaxHeight(), color = c.outlineVariant, thickness = 1.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Total sisa cicilan",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onSurfaceVariant
                            )
                            Text(
                                text = MoneyCalculator.formatMoney(selectedSummary.totalRemainingObligation, sym, masked = masked),
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                color = c.primary
                            )
                        }
                    }

                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                    ownerPlans.forEach { plan ->
                        val facName = state.facilitiesById[plan.facilityId]?.name ?: "Kartu"
                        val dueThisMonth = CreditCalculator.computeInstallmentForMonth(plan, targetYm)
                        val settledThisMonth = (stmtByFacility[plan.facilityId]?.remainingToPay ?: 1L) <= 0L
                        val itemRem = CreditCalculator.computePlanRemainingObligation(
                            plan = plan,
                            fromYm = targetYm,
                            includeFromMonth = !settledThisMonth
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onEditPlan(plan) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    PlanKindBadge(kind = plan.kind)
                                    Text(
                                        text = plan.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = c.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                                Text(
                                    text = dueThisMonth?.let { "$facName · Ke-${it.installmentNumber}/${it.tenorMonths} (${MoneyCalculator.formatMoney(it.totalDue, sym, masked = masked)})" }
                                        ?: "$facName · ${plan.tenorMonths} bln · Mulai ${CreditCalculator.formatYearMonthLabel(plan.startYearMonth)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Sisa ${MoneyCalculator.formatMoney(itemRem, sym, masked = masked)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = c.onSurface
                            )
                        }
                    }

                    Spacer(Modifier.height(2.dp))
                    PrimaryActionButton(
                        text = "Bagikan / Unduh Tagihan ${selectedSummary.personName}",
                        onClick = { onExportStatement(selectedSummary.personName) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun FacilityStatementBlock(
    stmt: FacilityStatement,
    personFilter: String,
    currencySymbol: String,
    masked: Boolean,
    onOpenDetail: () -> Unit,
    onAddPlan: () -> Unit,
    onEditPlan: (CreditPlan) -> Unit,
    onPayBill: () -> Unit
) {
    val c = MoneyTheme.colors
    val fac = stmt.facility
    val dueBadge = CreditCalculator.formatDueUrgencyBadge(
        dueDate = stmt.dueDate,
        today = LocalDate.now(),
        isSettled = stmt.isSettledThisCycle
    )
    val dueBadgeUrgent = !stmt.isSettledThisCycle && (
        dueBadge.startsWith("Lewat") || dueBadge == "Tempo hari ini" || dueBadge == "H-1" || dueBadge == "H-2" || dueBadge == "H-3"
        )
    val dueBadgeBg = when {
        stmt.isSettledThisCycle -> c.incomeContainer
        dueBadgeUrgent -> c.errorContainer
        else -> c.surfaceLow
    }
    val dueBadgeFg = when {
        stmt.isSettledThisCycle -> c.onIncomeContainer
        dueBadgeUrgent -> c.onErrorContainer
        else -> c.primary
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.surfaceLowest)
            .clickable(onClick = onOpenDetail)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card Title, Urgency & Detail CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.icoBg),
                contentAlignment = Alignment.Center
            ) {
                CreditFacilityVector(kind = fac.kind, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = fac.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    StatusPill(
                        text = fac.kind.label,
                        containerColor = c.surfaceContainer,
                        contentColor = c.onSurfaceVariant
                    )
                    StatusPill(
                        text = dueBadge,
                        containerColor = dueBadgeBg,
                        contentColor = dueBadgeFg
                    )
                }
            }
            Row(
                modifier = Modifier
                    .heightIn(min = 38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.surfaceLow)
                    .border(1.dp, c.outlineVariant, RoundedCornerShape(10.dp))
                    .tactileClickable(onClick = onOpenDetail)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Detail",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = c.primary
                )
                ChevronVector(color = c.primary, sizeDp = 12.dp)
            }
        }

        // Limit bar with exact usage percentage & statement date
        if (fac.creditLimit > 0L) {
            val pctUsed = (stmt.limitUsageRatio * 100f).toInt().coerceIn(0, 100)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sisa limit ${MoneyCalculator.formatMoney(stmt.availableLimit, currencySymbol, masked = masked)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = c.onSurfaceVariant
                    )
                    Text(
                        text = "Cetak ${CreditCalculator.formatShortDate(stmt.statementDate)} · $pctUsed%",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = if (stmt.limitUsageRatio >= 0.85f) c.error else c.onSurfaceVariant
                    )
                }
                FlatProgressTrack(
                    progress = stmt.limitUsageRatio,
                    fillColor = when {
                        stmt.limitUsageRatio >= 0.85f -> c.error
                        stmt.limitUsageRatio >= 0.65f -> c.warning
                        else -> c.primary
                    }
                )
            }
        }

        // Consolidated Items Box (Clean nested radius 12dp, zero raw [Barang]/[Loan] prefixes)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.surfaceLow)
                .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (stmt.previousCarry != 0L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (stmt.previousCarry > 0L) "Kurang bayar bulan lalu" else "Potongan lebih bayar bulan lalu",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (stmt.previousCarry > 0L) c.error else c.income
                    )
                    Text(
                        text = MoneyCalculator.formatMoney(stmt.previousCarry, currencySymbol, signed = true, masked = masked),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (stmt.previousCarry > 0L) c.error else c.income
                    )
                }
                HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
            }

            val visibleDues = if (personFilter == "semua") {
                stmt.activeDues
            } else {
                stmt.activeDues.filter { it.plan.ownerDisplayLabel == personFilter }
            }

            if (visibleDues.isEmpty()) {
                Text(
                    text = if (personFilter == "semua") {
                        "Belum ada cicilan berjalan pada periode ini"
                    } else {
                        "Tidak ada cicilan atas nama $personFilter di kartu ini"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            } else {
                visibleDues.take(6).forEachIndexed { idx, due ->
                    if (idx > 0) HorizontalDivider(color = c.outlineVariant.copy(alpha = 0.7f), thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onEditPlan(due.plan) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = due.plan.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = c.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PlanKindBadge(kind = due.plan.kind)
                                val extra = buildString {
                                    append("Bln ${due.installmentNumber}/${due.tenorMonths}")
                                    if (due.plan.responsiblePerson.isNotBlank()) {
                                        append(" · ${due.plan.responsiblePerson}")
                                    }
                                    if (due.interestPart > 0L) append(" · bunga")
                                    if (due.adminPart > 0L) append(" · admin")
                                }
                                Text(
                                    text = extra,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = MoneyCalculator.formatMoney(due.totalDue, currencySymbol, masked = masked),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.Bold
                            ),
                            color = c.onSurface
                        )
                    }
                }
                if (visibleDues.size > 6) {
                    Text(
                        text = "+${visibleDues.size - 6} cicilan lainnya · lihat Detail",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.primary,
                        modifier = Modifier.clickable(onClick = onOpenDetail)
                    )
                }
                if (personFilter != "semua") {
                    val personCardSubtotal = visibleDues.sumOf { it.totalDue }
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Bagian $personFilter di kartu ini",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = c.primary
                        )
                        Text(
                            text = MoneyCalculator.formatMoney(personCardSubtotal, currencySymbol, masked = masked),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.Bold
                            ),
                            color = c.primary
                        )
                    }
                }
            }

            if (stmt.statementFee > 0L) {
                HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = fac.feeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant
                    )
                    Text(
                        text = MoneyCalculator.formatMoney(stmt.statementFee, currencySymbol, masked = masked),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = c.onSurface
                    )
                }
            }

            if (stmt.paidThisCycle > 0L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Sudah dibayar periode ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.income
                    )
                    Text(
                        text = "-${MoneyCalculator.formatMoney(stmt.paidThisCycle, currencySymbol, masked = masked)}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = c.income
                    )
                }
            }
        }

        // Total & Actions Footer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (stmt.overpaymentCredit > 0L) {
                    Text("Saldo lebih bayar (lanjut bln depan)", style = MaterialTheme.typography.labelSmall, color = c.income)
                    Text(
                        text = MoneyCalculator.formatMoney(stmt.overpaymentCredit, currencySymbol, masked = masked),
                        style = MaterialTheme.typography.titleLarge,
                        color = c.income
                    )
                } else {
                    Text(
                        text = if (stmt.remainingToPay > 0L) "Tagihan harus dibayar" else "Status tagihan",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant
                    )
                    Text(
                        text = if (stmt.remainingToPay > 0L) {
                            MoneyCalculator.formatMoney(stmt.remainingToPay, currencySymbol, masked = masked)
                        } else {
                            "Lunas · $currencySymbol 0"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = if (stmt.remainingToPay > 0L) c.onSurface else c.income
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryActionButton(text = "+ Cicilan", onClick = onAddPlan)
                if (stmt.remainingToPay > 0L || stmt.activeDues.isNotEmpty()) {
                    PrimaryActionButton(
                        text = "Bayar",
                        onClick = onPayBill
                    )
                }
            }
        }
    }
}
