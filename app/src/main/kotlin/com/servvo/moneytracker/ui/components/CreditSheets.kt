package com.servvo.moneytracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.servvo.moneytracker.domain.AdminFeeMode
import com.servvo.moneytracker.domain.CreditCalculator
import com.servvo.moneytracker.domain.CreditFacility
import com.servvo.moneytracker.domain.CreditFacilityKind
import com.servvo.moneytracker.domain.CreditPlan
import com.servvo.moneytracker.domain.CreditPlanKind
import com.servvo.moneytracker.domain.FacilityStatement
import com.servvo.moneytracker.domain.MoneyCalculator
import com.servvo.moneytracker.ui.ActiveSheet
import com.servvo.moneytracker.ui.MoneyTrackerUiState
import com.servvo.moneytracker.ui.theme.MoneyTheme
import java.time.YearMonth

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AddOrEditFacilitySheet(
    editing: CreditFacility?,
    defaultKind: CreditFacilityKind,
    currencySymbol: String,
    onSave: (
        name: String,
        kind: CreditFacilityKind,
        creditLimit: Long,
        statementDay: Int,
        dueDaysAfterStatement: Int,
        monthlyFee: Long,
        feeLabel: String,
        initialCarryBalance: Long
    ) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var kind by remember(editing, defaultKind) { mutableStateOf(editing?.kind ?: defaultKind) }
    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var limitInput by remember(editing) {
        mutableStateOf(if (editing != null && editing.creditLimit > 0L) editing.creditLimit.toString() else "")
    }
    var statementDayInput by remember(editing) {
        mutableStateOf((editing?.statementDay ?: 20).toString())
    }
    var dueDaysInput by remember(editing) {
        mutableStateOf((editing?.dueDaysAfterStatement ?: 15).toString())
    }
    var monthlyFeeInput by remember(editing) {
        mutableStateOf(
            when {
                editing != null -> editing.monthlyFee.toString()
                defaultKind == CreditFacilityKind.CREDIT_CARD -> "5000"
                else -> "0"
            }
        )
    }
    var feeLabel by remember(editing) {
        mutableStateOf(
            editing?.feeLabel ?: if (defaultKind == CreditFacilityKind.CREDIT_CARD) {
                "Biaya Materai / Tagihan"
            } else {
                "Biaya Layanan Bulanan"
            }
        )
    }
    // 0 = Normal (0), 1 = Kurang Bayar (+), 2 = Lebih Bayar (-)
    var carryMode by remember(editing) {
        mutableIntStateOf(
            when {
                editing == null || editing.initialCarryBalance == 0L -> 0
                editing.initialCarryBalance > 0L -> 1
                else -> 2
            }
        )
    }
    var carryAmountInput by remember(editing) {
        mutableStateOf(
            if (editing != null && editing.initialCarryBalance != 0L) {
                kotlin.math.abs(editing.initialCarryBalance).toString()
            } else {
                ""
            }
        )
    }

    val presets = if (kind == CreditFacilityKind.CREDIT_CARD) {
        listOf("Tokopedia Card", "BCA Card", "Mandiri Card", "BNI Card", "CIMB Niaga")
    } else {
        listOf("SPayLater", "GoPayLater", "Kredivo", "Traveloka PayLater", "Akulaku")
    }

    SheetHeader(
        title = if (editing == null) "Tambah Kartu Kredit / PayLater" else "Atur ${editing.name}",
        subtitle = "Semua cicilan pada kartu yang sama otomatis digabung per bulan",
        onClose = onClose
    )

    SegmentedToggleRow(
        options = CreditFacilityKind.entries.map { it.label },
        selectedIndex = CreditFacilityKind.entries.indexOf(kind),
        onSelect = { idx ->
            val nextKind = CreditFacilityKind.entries[idx]
            kind = nextKind
            if (editing == null) {
                if (nextKind == CreditFacilityKind.CREDIT_CARD && monthlyFeeInput == "0") {
                    monthlyFeeInput = "5000"
                    feeLabel = "Biaya Materai / Tagihan"
                } else if (nextKind == CreditFacilityKind.PAYLATER && monthlyFeeInput == "5000") {
                    monthlyFeeInput = "0"
                    feeLabel = "Biaya Layanan Bulanan"
                }
            }
        },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Pilih Cepat atau Ketik Nama Kustom")
    Spacer(Modifier.height(6.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        presets.forEach { preset ->
            SelectableChip(
                label = preset,
                selected = name.equals(preset, ignoreCase = true),
                onClick = { name = preset }
            )
        }
    }

    Spacer(Modifier.height(10.dp))
    CleanTextField(
        value = name,
        onValueChange = { name = it },
        label = "Nama Kartu / PayLater",
        placeholder = "Contoh: Tokopedia Card"
    )

    Spacer(Modifier.height(10.dp))
    AmountTextField(
        value = limitInput,
        onValueChange = { limitInput = it.filter(Char::isDigit) },
        label = "Limit Kredit ($currencySymbol)",
        currencySymbol = currencySymbol
    )

    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CleanTextField(
            value = statementDayInput,
            onValueChange = { statementDayInput = it.filter(Char::isDigit).take(2) },
            label = "Tgl Cetak (1-28)",
            placeholder = "20",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )
        CleanTextField(
            value = dueDaysInput,
            onValueChange = { dueDaysInput = it.filter(Char::isDigit).take(2) },
            label = "Jatuh Tempo (+Hari)",
            placeholder = "15",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )
    }

    val stmtDayPreview = (statementDayInput.toIntOrNull() ?: 20).coerceIn(1, 28)
    val dueOffsetPreview = (dueDaysInput.toIntOrNull() ?: 15).coerceIn(1, 60)
    Spacer(Modifier.height(4.dp))
    Text(
        text = "Tagihan terbit tgl $stmtDayPreview, jatuh tempo $dueOffsetPreview hari setelah tagihan muncul.",
        style = MaterialTheme.typography.bodySmall,
        color = c.onSurfaceVariant
    )

    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AmountTextField(
            value = monthlyFeeInput,
            onValueChange = { monthlyFeeInput = it.filter(Char::isDigit) },
            label = "Biaya Bulanan ($currencySymbol)",
            currencySymbol = currencySymbol,
            modifier = Modifier.weight(1f)
        )
        CleanTextField(
            value = feeLabel,
            onValueChange = { feeLabel = it },
            label = "Nama Biaya",
            placeholder = "Biaya Materai",
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Saldo Bawaan Awal (Opsional)")
    Spacer(Modifier.height(6.dp))
    SegmentedToggleRow(
        options = listOf("Nol (Rp 0)", "Kurang Bayar", "Lebih Bayar"),
        selectedIndex = carryMode,
        onSelect = { carryMode = it },
        modifier = Modifier.fillMaxWidth()
    )

    if (carryMode != 0) {
        Spacer(Modifier.height(8.dp))
        AmountTextField(
            value = carryAmountInput,
            onValueChange = { carryAmountInput = it.filter(Char::isDigit) },
            label = if (carryMode == 1) "Sisa Tagihan Lalu ($currencySymbol)" else "Deposit Lebih Bayar ($currencySymbol)",
            currencySymbol = currencySymbol
        )
    }

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = if (editing == null) "Simpan ${kind.label}" else "Perbarui ${kind.label}",
        onClick = {
            val rawCarry = carryAmountInput.toLongOrNull() ?: 0L
            val signedCarry = when (carryMode) {
                1 -> rawCarry
                2 -> -rawCarry
                else -> 0L
            }
            onSave(
                name,
                kind,
                limitInput.toLongOrNull() ?: 0L,
                (statementDayInput.toIntOrNull() ?: 20).coerceIn(1, 28),
                (dueDaysInput.toIntOrNull() ?: 15).coerceIn(1, 60),
                monthlyFeeInput.toLongOrNull() ?: 0L,
                feeLabel.trim().ifEmpty { "Biaya Tagihan" },
                signedCarry
            )
        },
        modifier = Modifier.fillMaxWidth()
    )

    if (editing != null) {
        Spacer(Modifier.height(6.dp))
        TextButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Hapus ${editing.name}", color = c.error, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun FacilityDetailSheet(
    facilityId: String,
    state: MoneyTrackerUiState,
    onOpenSheet: (ActiveSheet) -> Unit,
    onDeleteFacility: (CreditFacility) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val statement = state.viewedFacilityStatements.firstOrNull { it.facility.id == facilityId }
        ?: state.currentFacilityStatements.firstOrNull { it.facility.id == facilityId }
    val facility = statement?.facility ?: state.facilitiesById[facilityId]

    if (facility == null || statement == null) {
        onClose()
        return
    }

    SheetHeader(
        title = facility.name,
        subtitle = "${facility.kind.label} • Cetak ${CreditCalculator.formatShortDate(statement.statementDate)} • Tempo ${CreditCalculator.formatShortDate(statement.dueDate)}",
        onClose = onClose
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Tagihan ${CreditCalculator.formatYearMonthLabel(statement.cycleYearMonth)}", style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
                Text(
                    text = MoneyCalculator.formatMoney(statement.remainingToPay, sym, masked = state.hideAmounts),
                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                    color = c.onSurface
                )
            }
            SecondaryActionButton(
                text = "Pengaturan",
                onClick = { onOpenSheet(ActiveSheet.AddOrEditFacility(editing = facility, defaultKind = facility.kind)) }
            )
        }

        if (facility.creditLimit > 0L) {
            FlatProgressTrack(
                progress = statement.limitUsageRatio,
                fillColor = if (statement.limitUsageRatio > 0.85f) c.error else c.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Terpakai ${MoneyCalculator.formatMoney(statement.usedPrincipalLimit, sym, masked = state.hideAmounts)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = c.onSurfaceVariant
                )
                Text(
                    text = "Sisa limit ${MoneyCalculator.formatMoney(statement.availableLimit, sym, masked = state.hideAmounts)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = c.onSurfaceVariant
                )
            }
        }

        if (facility.monthlyFee > 0L) {
            Text(
                text = "${facility.feeLabel}: ${MoneyCalculator.formatMoney(facility.monthlyFee, sym)} saat ada tagihan aktif",
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant
            )
        }
    }

    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SecondaryActionButton(
            text = "+ Cicilan Barang",
            onClick = {
                onOpenSheet(
                    ActiveSheet.AddOrEditCreditPlan(
                        defaultFacilityId = facility.id,
                        defaultKind = CreditPlanKind.CICILAN_BARANG
                    )
                )
            },
            modifier = Modifier.weight(1f)
        )
        SecondaryActionButton(
            text = "+ Loan on App",
            onClick = {
                onOpenSheet(
                    ActiveSheet.AddOrEditCreditPlan(
                        defaultFacilityId = facility.id,
                        defaultKind = CreditPlanKind.LOAN_ON_APP
                    )
                )
            },
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(8.dp))
    PrimaryActionButton(
        text = if (statement.remainingToPay > 0L) {
            "Bayar Tagihan (${MoneyCalculator.formatMoney(statement.remainingToPay, sym, masked = state.hideAmounts)})"
        } else {
            "Catat Pembayaran / Deposit Lebih"
        },
        onClick = { onOpenSheet(ActiveSheet.PayFacilityBill(statement)) },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(14.dp))
    Text(
        text = "Daftar Cicilan & Loan di Kartu Ini (${statement.allFacilityPlans.size})",
        style = MaterialTheme.typography.titleSmall,
        color = c.onSurface
    )
    Spacer(Modifier.height(6.dp))

    if (statement.allFacilityPlans.isEmpty()) {
        Text(
            text = "Belum ada cicilan barang atau Loan on App pada kartu ini.",
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant
        )
    } else {
        statement.allFacilityPlans.forEachIndexed { idx, plan ->
            if (idx > 0) HorizontalDivider(color = c.outlineVariant)
            val (firstDue, _) = CreditCalculator.previewMonthlyInstallment(
                principalAmount = plan.principalAmount,
                tenorMonths = plan.tenorMonths,
                interestRateMonthlyPct = plan.interestRateMonthlyPct,
                adminFee = plan.adminFee,
                adminFeeMode = plan.adminFeeMode
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onOpenSheet(
                            ActiveSheet.AddOrEditCreditPlan(
                                defaultFacilityId = plan.facilityId,
                                defaultKind = plan.kind,
                                editing = plan
                            )
                        )
                    }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = plan.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = c.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${plan.kind.label} • ${plan.tenorMonths} bln • Bunga ${plan.interestRateMonthlyPct}% • Mulai ${CreditCalculator.formatYearMonthLabel(plan.startYearMonth)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${MoneyCalculator.formatMoney(firstDue, sym, masked = state.hideAmounts)}/bln",
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        color = c.onSurface
                    )
                    Text(
                        text = "Pokok ${MoneyCalculator.formatMoney(plan.principalAmount, sym, masked = state.hideAmounts)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = c.onSurfaceVariant
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(10.dp))
    TextButton(
        onClick = { onDeleteFacility(facility) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Hapus ${facility.name}", color = c.error, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AddOrEditCreditPlanSheet(
    sheet: ActiveSheet.AddOrEditCreditPlan,
    state: MoneyTrackerUiState,
    onSave: (
        facilityId: String,
        kind: CreditPlanKind,
        title: String,
        principalAmount: Long,
        tenorMonths: Int,
        interestRateMonthlyPct: Double,
        adminFee: Long,
        adminFeeMode: AdminFeeMode,
        startYearMonth: String,
        disburseToAccountId: String?
    ) -> Unit,
    onDelete: () -> Unit,
    onAddFacility: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val editing = sheet.editing

    if (state.facilities.isEmpty()) {
        SheetHeader(
            title = "Belum Ada Kartu / PayLater",
            subtitle = "Buat Kartu Kredit atau PayLater terlebih dahulu untuk mencatat cicilan",
            onClose = onClose
        )
        PrimaryActionButton(
            text = "+ Tambah Kartu Kredit / PayLater",
            onClick = onAddFacility,
            modifier = Modifier.fillMaxWidth()
        )
        return
    }

    var selectedFacilityId by remember(editing, sheet.defaultFacilityId, state.facilities) {
        mutableStateOf(
            editing?.facilityId
                ?: sheet.defaultFacilityId
                ?: state.facilities.first().id
        )
    }
    var kind by remember(editing, sheet.defaultKind) {
        mutableStateOf(editing?.kind ?: sheet.defaultKind)
    }
    var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
    var principalInput by remember(editing) {
        mutableStateOf(editing?.principalAmount?.toString() ?: "")
    }
    var tenorInput by remember(editing) {
        mutableStateOf((editing?.tenorMonths ?: 6).toString())
    }
    var interestInput by remember(editing) {
        mutableStateOf(
            if (editing != null) {
                if (editing.interestRateMonthlyPct == 0.0) "0" else editing.interestRateMonthlyPct.toString()
            } else {
                "0"
            }
        )
    }
    var adminFeeInput by remember(editing) {
        mutableStateOf(editing?.adminFee?.toString() ?: "0")
    }
    var adminFeeMode by remember(editing) {
        mutableStateOf(editing?.adminFeeMode ?: AdminFeeMode.FIRST_BILL)
    }

    val nowYm = remember { YearMonth.now() }
    val monthOptions = remember(nowYm) {
        listOf(
            nowYm.minusMonths(1).toString(),
            nowYm.toString(),
            nowYm.plusMonths(1).toString(),
            nowYm.plusMonths(2).toString()
        )
    }
    var startYm by remember(editing) {
        mutableStateOf(editing?.startYearMonth ?: nowYm.toString())
    }
    var disburseAccountId by remember(state.accounts) {
        mutableStateOf<String?>(state.accounts.firstOrNull()?.id)
    }

    SheetHeader(
        title = if (editing == null) "Tambah ${kind.label}" else "Ubah ${editing.title}",
        subtitle = "Atur pokok, tenor kustom, bunga bulanan, dan biaya admin",
        onClose = onClose
    )

    SegmentedToggleRow(
        options = CreditPlanKind.entries.map { it.label },
        selectedIndex = CreditPlanKind.entries.indexOf(kind),
        onSelect = { idx -> kind = CreditPlanKind.entries[idx] },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Pilih Kartu Kredit / PayLater")
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        state.facilities.forEach { fac ->
            SelectableChip(
                label = fac.name,
                selected = fac.id == selectedFacilityId,
                onClick = { selectedFacilityId = fac.id }
            )
        }
    }

    Spacer(Modifier.height(10.dp))
    CleanTextField(
        value = title,
        onValueChange = { title = it },
        label = if (kind == CreditPlanKind.CICILAN_BARANG) "Nama Barang / Marketplace" else "Keperluan Loan on App",
        placeholder = if (kind == CreditPlanKind.CICILAN_BARANG) "Contoh: Monitor LG di Tokopedia" else "Contoh: Tarik Dana Loan on App"
    )

    Spacer(Modifier.height(10.dp))
    AmountTextField(
        value = principalInput,
        onValueChange = { principalInput = it.filter(Char::isDigit) },
        label = if (kind == CreditPlanKind.CICILAN_BARANG) "Harga Pokok Barang ($sym)" else "Nominal Pencairan Pokok ($sym)",
        currencySymbol = sym
    )

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Tenor Cicilan (Bulan — Bisa Pilih atau Ketik Kustom)")
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf(1, 3, 6, 12, 18, 24, 36).forEach { m ->
            SelectableChip(
                label = "$m bln",
                selected = tenorInput == m.toString(),
                onClick = { tenorInput = m.toString() }
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CleanTextField(
            value = tenorInput,
            onValueChange = { tenorInput = it.filter(Char::isDigit).take(3) },
            label = "Tenor Kustom (Bln)",
            placeholder = "6",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )
        CleanTextField(
            value = interestInput,
            onValueChange = { raw ->
                val cleaned = raw.replace(',', '.').filter { it.isDigit() || it == '.' }
                interestInput = cleaned
            },
            label = "Bunga / Bulan (%)",
            placeholder = "0 atau 0.99",
            keyboardType = KeyboardType.Decimal,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf("0", "0.5", "0.75", "0.99", "1.5", "1.75", "2.95").forEach { rate ->
            SelectableChip(
                label = "Bunga $rate%",
                selected = interestInput == rate,
                onClick = { interestInput = rate }
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    AmountTextField(
        value = adminFeeInput,
        onValueChange = { adminFeeInput = it.filter(Char::isDigit) },
        label = "Biaya Admin ($sym)",
        currencySymbol = sym
    )

    val parsedAdmin = adminFeeInput.toLongOrNull() ?: 0L
    if (parsedAdmin > 0L) {
        Spacer(Modifier.height(8.dp))
        SheetFieldLabel("Cara Pembebanan Biaya Admin")
        Spacer(Modifier.height(6.dp))
        SegmentedToggleRow(
            options = AdminFeeMode.entries.map { it.label },
            selectedIndex = AdminFeeMode.entries.indexOf(adminFeeMode),
            onSelect = { idx -> adminFeeMode = AdminFeeMode.entries[idx] },
            modifier = Modifier.fillMaxWidth()
        )
    }

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Mulai Masuk Tagihan Bulan")
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        monthOptions.forEach { ym ->
            SelectableChip(
                label = CreditCalculator.formatYearMonthLabel(ym),
                selected = startYm == ym,
                onClick = { startYm = ym }
            )
        }
    }

    if (kind == CreditPlanKind.LOAN_ON_APP && editing == null && state.accounts.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        SheetFieldLabel("Cairkan Dana Tunai ke Rekening (Opsional)")
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SelectableChip(
                label = "Tanpa Pencairan Kas",
                selected = disburseAccountId == null,
                onClick = { disburseAccountId = null }
            )
            state.accounts.forEach { acc ->
                SelectableChip(
                    label = acc.name,
                    selected = disburseAccountId == acc.id,
                    onClick = { disburseAccountId = acc.id }
                )
            }
        }
    }

    val principalVal = principalInput.toLongOrNull() ?: 0L
    val tenorVal = (tenorInput.toIntOrNull() ?: 1).coerceIn(1, 120)
    val rateVal = interestInput.toDoubleOrNull() ?: 0.0
    val (firstBill, nextBill) = CreditCalculator.previewMonthlyInstallment(
        principalAmount = principalVal,
        tenorMonths = tenorVal,
        interestRateMonthlyPct = rateVal,
        adminFee = parsedAdmin,
        adminFeeMode = adminFeeMode
    )

    if (principalVal > 0L) {
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(c.surfaceLow)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Estimasi Tagihan Ke-1", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                Text(
                    text = MoneyCalculator.formatMoney(firstBill, sym),
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                    color = c.onSurface
                )
            }
            if (tenorVal > 1 && nextBill != firstBill) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tagihan Bulan Ke-2 s/d $tenorVal", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                    Text(
                        text = "${MoneyCalculator.formatMoney(nextBill, sym)}/bln",
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        color = c.onSurface
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = if (editing == null) "Simpan ${kind.label}" else "Perbarui ${kind.label}",
        onClick = {
            onSave(
                selectedFacilityId,
                kind,
                title,
                principalVal,
                tenorVal,
                rateVal,
                parsedAdmin,
                adminFeeMode,
                startYm,
                if (kind == CreditPlanKind.LOAN_ON_APP && editing == null) disburseAccountId else null
            )
        },
        modifier = Modifier.fillMaxWidth()
    )

    if (editing != null) {
        Spacer(Modifier.height(6.dp))
        TextButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Hapus Cicilan Ini", color = c.error, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun PayFacilityBillSheet(
    statement: FacilityStatement,
    state: MoneyTrackerUiState,
    onPay: (amount: Long, fromAccountId: String) -> Unit,
    onAddAccount: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    SheetHeader(
        title = "Bayar ${statement.facility.name}",
        subtitle = "Periode ${CreditCalculator.formatYearMonthLabel(statement.cycleYearMonth)} • Jatuh tempo ${CreditCalculator.formatShortDate(statement.dueDate)}",
        onClose = onClose
    )

    if (state.accounts.isEmpty()) {
        Text(
            text = "Tambahkan rekening sumber dana terlebih dahulu untuk membayar tagihan kartu.",
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        PrimaryActionButton(
            text = "+ Tambah Rekening / Dompet",
            onClick = onAddAccount,
            modifier = Modifier.fillMaxWidth()
        )
        return
    }

    var selectedAccountId by remember(state.accounts) {
        mutableStateOf(state.accounts.first().id)
    }
    var amountInput by remember(statement) {
        mutableStateOf(if (statement.remainingToPay > 0L) statement.remainingToPay.toString() else "")
    }

    // Statement Summary Box
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceLow)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (statement.previousCarry != 0L) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = if (statement.previousCarry > 0L) "Kurang Bayar Bulan Lalu" else "Lebih Bayar Bulan Lalu",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (statement.previousCarry > 0L) c.error else c.income
                )
                Text(
                    text = MoneyCalculator.formatMoney(statement.previousCarry, sym, signed = true),
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.SemiBold),
                    color = if (statement.previousCarry > 0L) c.error else c.income
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Cicilan & Loan (${statement.activeDues.size} item)", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            Text(
                text = MoneyCalculator.formatMoney(statement.installmentsSubtotal, sym),
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.SemiBold),
                color = c.onSurface
            )
        }
        if (statement.statementFee > 0L) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(statement.facility.feeLabel, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
                Text(
                    text = MoneyCalculator.formatMoney(statement.statementFee, sym),
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.SemiBold),
                    color = c.onSurface
                )
            }
        }
        if (statement.paidThisCycle > 0L) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Sudah Dibayar Bulan Ini", style = MaterialTheme.typography.bodySmall, color = c.income)
                Text(
                    text = "-${MoneyCalculator.formatMoney(statement.paidThisCycle, sym)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.SemiBold),
                    color = c.income
                )
            }
        }
        HorizontalDivider(color = c.outlineVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Sisa Tagihan Bulan Ini", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
            Text(
                text = MoneyCalculator.formatMoney(statement.remainingToPay, sym),
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = c.onSurface
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Sumber Dana Pembayaran")
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        state.accounts.forEach { acc ->
            SelectableChip(
                label = "${acc.name} (${MoneyCalculator.formatMoney(acc.balance, sym, masked = state.hideAmounts)})",
                selected = acc.id == selectedAccountId,
                onClick = { selectedAccountId = acc.id }
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SheetFieldLabel("Nominal Bayar ($sym)")
        if (statement.remainingToPay > 0L && amountInput != statement.remainingToPay.toString()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(c.primaryContainer)
                    .clickable { amountInput = statement.remainingToPay.toString() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Bayar Penuh",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = c.onPrimaryContainer
                )
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    AmountTextField(
        value = amountInput,
        onValueChange = { amountInput = it.filter(Char::isDigit) },
        label = "Nominal Pembayaran",
        currencySymbol = sym
    )

    val typedAmount = amountInput.toLongOrNull() ?: 0L
    if (typedAmount > 0L) {
        val diff = statement.remainingToPay - typedAmount
        val (statusBg, statusColor, statusMsg) = when {
            diff == 0L -> Triple(
                c.incomeContainer,
                c.income,
                "Tagihan bulan ini lunas penuh dan tercatat di Pengeluaran Cicilan."
            )
            diff < 0L -> Triple(
                c.incomeContainer,
                c.income,
                "Lebih bayar ${MoneyCalculator.formatMoney(-diff, sym)} otomatis memotong tagihan bulan berikutnya."
            )
            else -> Triple(
                c.goldSoft,
                c.onSurface,
                "Kurang bayar ${MoneyCalculator.formatMoney(diff, sym)} otomatis ditambahkan ke tagihan bulan berikutnya."
            )
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(statusBg)
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Text(
                text = statusMsg,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = statusColor
            )
        }
    }

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = "Konfirmasi Pembayaran",
        enabled = typedAmount > 0L,
        onClick = { onPay(typedAmount, selectedAccountId) },
        modifier = Modifier.fillMaxWidth()
    )
}
