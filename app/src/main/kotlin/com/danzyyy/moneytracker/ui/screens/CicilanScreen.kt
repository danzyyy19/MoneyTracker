package com.danzyyy.moneytracker.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import com.danzyyy.moneytracker.ui.components.BankCardDeck
import com.danzyyy.moneytracker.ui.components.ChevronVector
import com.danzyyy.moneytracker.ui.components.DropdownOption
import com.danzyyy.moneytracker.ui.components.FilterDropdownButton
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
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.tabular
import com.danzyyy.moneytracker.ui.theme.tactileClickable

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
    onShareWhatsApp: (String) -> Unit = {},
    onOpenRecurringBills: () -> Unit,
    onOpenDebts: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val viewedMonthLabel = CreditCalculator.formatYearMonthLabel(state.viewedCreditYearMonth)
    var showMonthPicker by remember { mutableStateOf(false) }
    // Masukan user: tampilkan kartunya dulu; cicilan baru muncul saat salah satu kartu diklik.
    var expandedFacilityId by remember { mutableStateOf<String?>(null) }
    var activeDeckFacilityId by remember { mutableStateOf<String?>(null) }

    if (showMonthPicker) {
        val currentYm = CreditCalculator.parseYearMonth(state.viewedCreditYearMonth)
        YearMonthDayPickerDialog(
            title = "Pilih Siklus Tagihan Kartu",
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

    val displayedStatements = remember(state.viewedFacilityStatements, state.creditPersonFilter) {
        if (state.creditPersonFilter == "semua") {
            state.viewedFacilityStatements
        } else {
            state.viewedFacilityStatements.filter { stmt ->
                stmt.allFacilityPlans.any { it.ownerDisplayLabel == state.creditPersonFilter }
            }
        }
    }

    val expandedStatement = remember(displayedStatements, expandedFacilityId) {
        displayedStatements.firstOrNull { it.facility.id == expandedFacilityId }
    }
    val stickyTargetStatement = remember(displayedStatements, expandedFacilityId, activeDeckFacilityId) {
        displayedStatements.firstOrNull { it.facility.id == expandedFacilityId }
            ?: displayedStatements.firstOrNull { it.facility.id == activeDeckFacilityId }
            ?: displayedStatements.firstOrNull { it.remainingToPay > 0L }
            ?: displayedStatements.firstOrNull()
    }
    val showStickyBar = stickyTargetStatement != null &&
        (stickyTargetStatement.remainingToPay > 0L || stickyTargetStatement.overpaymentCredit > 0L)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(c.surfaceLowest),
            contentPadding = PaddingValues(bottom = if (showStickyBar) 148.dp else 104.dp)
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
                                text = "Siklus Tagihan Kartu · $viewedMonthLabel",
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
                                    text = "Sudah dibayar ($viewedMonthLabel)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.headerMuted
                                )
                                AnimatedCurrencyText(
                                    text = MoneyCalculator.formatMoney(state.totalViewedCreditPaid, sym, masked = state.hideAmounts),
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
                    onShareWhatsApp = onShareWhatsApp,
                    onEditPlan = onEditPlan
                )
                SectionBand()
            }
        }

        // 2. Kartu Kredit / PayLater (Tampil Kartu Dulu, Klik Kartu Baru Muncul Cicilan — Fase 3.2 & 3.3)
        if (state.viewedFacilityStatements.isEmpty()) {
            item(key = "empty_facilities") {
                Box(modifier = Modifier.padding(MoneySpacing.screenHorizontal)) {
                    GuidedEmptyState(
                        title = "Belum ada Kartu Kredit atau PayLater",
                        subtitle = "Tambahkan kartu kredit atau akun PayLater untuk menggabungkan cicilan ke satu tagihan bulanan",
                        actionLabel = "Tambah Kartu / PayLater",
                        onAction = { onAddFacility(CreditFacilityKind.CREDIT_CARD) }
                    )
                }
                SectionBand()
            }
        } else {
            item(key = "cards_deck_section") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(vertical = MoneySpacing.md),
                    verticalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
                ) {
                    SectionHeader(
                        title = "Kartu & PayLater",
                        actionLabel = if (expandedStatement != null) "Tutup Cicilan" else null,
                        onAction = if (expandedStatement != null) { { expandedFacilityId = null } } else null,
                        modifier = Modifier.padding(horizontal = MoneySpacing.screenHorizontal)
                    )

                    if (displayedStatements.isEmpty()) {
                        Text(
                            text = "Tidak ada kartu dengan cicilan atas nama ${state.creditPersonFilter}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = MoneySpacing.screenHorizontal)
                        )
                    } else {
                        BankCardDeck(
                            statements = displayedStatements,
                            currencySymbol = sym,
                            masked = state.hideAmounts,
                            selectedFacilityId = expandedFacilityId,
                            onCardClick = { tapped ->
                                expandedFacilityId = if (expandedFacilityId == tapped.facility.id) {
                                    null
                                } else {
                                    tapped.facility.id
                                }
                            },
                            onActivePageChanged = { activeStmt ->
                                activeDeckFacilityId = activeStmt.facility.id
                            }
                        )

                        if (expandedStatement == null) {
                            Text(
                                text = "Ketuk kartu untuk melihat daftar cicilan",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = MoneySpacing.screenHorizontal)
                            )
                        }

                        AnimatedVisibility(visible = expandedStatement != null) {
                            expandedStatement?.let { stmt ->
                                RevealedCardInstallmentsSection(
                                    stmt = stmt,
                                    personFilter = state.creditPersonFilter,
                                    currencySymbol = sym,
                                    masked = state.hideAmounts,
                                    onOpenDetail = { onOpenFacilityDetail(stmt.facility.id) },
                                    onAddPlan = { onAddPlan(stmt.facility.id, CreditPlanKind.CICILAN_BARANG) },
                                    onEditPlan = onEditPlan,
                                    onPayBill = { onPayStatement(stmt) }
                                )
                            }
                        }
                    }
                }
                SectionBand()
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

        // Ringkasan Bayar Per Kartu / PayLater Sticky di Bawah (jelas per kartu aktif, bukan digabung)
        if (showStickyBar && stickyTargetStatement != null) {
            val target = stickyTargetStatement
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(c.surfaceLowest)
            ) {
                HorizontalDivider(color = c.outlineVariant, thickness = MoneySpacing.borderWidth)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MoneySpacing.screenHorizontal, vertical = MoneySpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = MoneySpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (target.remainingToPay > 0L) {
                            Text(
                                text = "Tagihan ${target.facility.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = MoneyCalculator.formatMoney(target.remainingToPay, sym, masked = state.hideAmounts),
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                fontWeight = FontWeight.Bold,
                                color = c.onSurface,
                                maxLines = 1
                            )
                        } else {
                            Text(
                                text = "Lebih bayar · ${target.facility.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.positive,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = MoneyCalculator.formatMoney(target.overpaymentCredit, sym, masked = state.hideAmounts),
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                fontWeight = FontWeight.Bold,
                                color = c.positive,
                                maxLines = 1
                            )
                        }
                    }
                    PrimaryActionButton(
                        text = if (target.remainingToPay > 0L) "Bayar Kartu" else "Detail",
                        onClick = {
                            if (target.remainingToPay > 0L) onPayStatement(target)
                            else onOpenFacilityDetail(target.facility.id)
                        }
                    )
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
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (accent) c.accent else c.headerSecondaryBg)
            .border(1.dp, if (accent) c.accent else c.headerSecondaryBorder, RoundedCornerShape(10.dp))
            .tactileClickable(haptic = true, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (accent) c.onAccent else c.headerSecondaryFg,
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
    onShareWhatsApp: (String) -> Unit,
    onEditPlan: (CreditPlan) -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val masked = state.hideAmounts
    val plansById = remember(state.creditPlans) {
        state.creditPlans.associateBy { it.id }
    }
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
            val personStmt = state.personBillingStatementsByKey[state.creditPersonFilter]
            val contact = contactsByName[state.creditPersonFilter.trim().lowercase()]
            if (personStmt != null) {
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
                                text = "Tagihan $viewedMonthLabel (${personStmt.personName})",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onSurfaceVariant
                            )
                            Text(
                                text = MoneyCalculator.formatMoney(personStmt.totalDueThisMonth, sym, masked = masked),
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
                                text = MoneyCalculator.formatMoney(personStmt.totalRemainingObligation, sym, masked = masked),
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                color = c.primary
                            )
                        }
                    }

                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                    personStmt.items.forEach { item ->
                        val plan = plansById[item.planId]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = plan != null) { plan?.let(onEditPlan) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    PlanKindBadge(kind = item.kind)
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = c.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                                val metaText = buildString {
                                    append(item.facilityName)
                                    append(" · ")
                                    if (item.isUpcoming) {
                                        append("Belum mulai")
                                    } else {
                                        append("Ke-${item.installmentNumber}/${item.tenorMonths}")
                                        if (item.currentMonthAmount > 0L) {
                                            append(" (${MoneyCalculator.formatMoney(item.currentMonthAmount, sym, masked = masked)})")
                                        }
                                    }
                                    if (item.isSettledThisMonth) append(" · Lunas")
                                }
                                Text(
                                    text = metaText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.isSettledThisMonth) c.income else c.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Sisa ${MoneyCalculator.formatMoney(item.remainingTotalAmount, sym, masked = masked)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = c.onSurface
                            )
                        }
                    }

                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryActionButton(
                            text = "PDF / Foto",
                            onClick = { onExportStatement(personStmt.personName) },
                            modifier = Modifier.weight(1f)
                        )
                        PrimaryActionButton(
                            text = if (!personStmt.contact?.phone.isNullOrBlank()) "WA + Foto" else "Kirim WA",
                            onClick = { onShareWhatsApp(personStmt.personName) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Daftar cicilan yang baru muncul saat pengguna mengetuk salah satu kartu di [BankCardDeck].
 * Desain lega (Fase 3.3 + Aturan 6): maks 1 baris judul + 1 baris tenor (9/12) + nominal rata kanan tabular.
 */
@Composable
private fun RevealedCardInstallmentsSection(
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
    val visibleDues = remember(stmt.activeDues, personFilter) {
        if (personFilter == "semua") {
            stmt.activeDues
        } else {
            stmt.activeDues.filter { it.plan.ownerDisplayLabel == personFilter }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MoneySpacing.screenHorizontal)
            .padding(top = MoneySpacing.xs)
            .clip(MoneyRadius.lgShape)
            .background(c.surfaceLow)
            .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
            .padding(MoneySpacing.cardPadding),
        verticalArrangement = Arrangement.spacedBy(MoneySpacing.rowGap)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = MoneySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Cicilan ${fac.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${visibleDues.size} cicilan aktif · Tempo ${CreditCalculator.formatShortDate(stmt.dueDate)}",
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SecondaryActionButton(
                text = "Detail",
                onClick = onOpenDetail,
                showTrailingChevron = true
            )
        }

        HorizontalDivider(color = c.outlineVariant, thickness = MoneySpacing.borderWidth)

        if (stmt.previousCarry != 0L) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (stmt.previousCarry > 0L) "Kurang bayar lalu" else "Lebih bayar lalu",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (stmt.previousCarry > 0L) c.negative else c.positive,
                    maxLines = 1
                )
                Text(
                    text = MoneyCalculator.formatMoney(stmt.previousCarry, currencySymbol, signed = true, masked = masked),
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = if (stmt.previousCarry > 0L) c.negative else c.positive,
                    maxLines = 1
                )
            }
            HorizontalDivider(color = c.outlineVariant, thickness = MoneySpacing.borderWidth)
        }

        if (visibleDues.isEmpty()) {
            Text(
                text = if (personFilter == "semua") {
                    "Belum ada cicilan berjalan pada siklus ini."
                } else {
                    "Tidak ada cicilan atas nama $personFilter di kartu ini."
                },
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant
            )
        } else {
            visibleDues.forEachIndexed { idx, due ->
                if (idx > 0) {
                    HorizontalDivider(color = c.outlineVariant.copy(alpha = 0.7f), thickness = MoneySpacing.borderWidth)
                }
                val subtitle = buildString {
                    append("${due.installmentNumber}/${due.tenorMonths}")
                    if (!due.plan.ownerDisplayLabel.equals("Saya", ignoreCase = true)) {
                        append(" · ${due.plan.ownerDisplayLabel}")
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = MoneySpacing.touchTarget)
                        .clip(MoneyRadius.smShape)
                        .clickable { onEditPlan(due.plan) }
                        .padding(vertical = MoneySpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = MoneySpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = due.plan.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = c.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = c.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = MoneyCalculator.formatMoney(due.totalDue, currencySymbol, masked = masked),
                        style = MaterialTheme.typography.titleSmall.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = c.onSurface,
                        maxLines = 1
                    )
                }
            }
        }

        if (stmt.statementFee > 0L) {
            HorizontalDivider(color = c.outlineVariant, thickness = MoneySpacing.borderWidth)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = fac.feeLabel.ifBlank { "Biaya bulanan" },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                Text(
                    text = MoneyCalculator.formatMoney(stmt.statementFee, currencySymbol, masked = masked),
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    fontWeight = FontWeight.SemiBold,
                    color = c.onSurface
                )
            }
        }

        HorizontalDivider(color = c.outlineVariant, thickness = MoneySpacing.borderWidth)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
        ) {
            SecondaryActionButton(
                text = "+ Cicilan",
                onClick = onAddPlan,
                modifier = Modifier.weight(1f)
            )
            if (stmt.remainingToPay > 0L || stmt.activeDues.isNotEmpty()) {
                PrimaryActionButton(
                    text = if (stmt.remainingToPay > 0L) "Bayar" else "Catat Bayar",
                    onClick = onPayBill,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
