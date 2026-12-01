package com.danzyyy.moneytracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPaymentRecord
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.FacilityStatement
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PlanProgressInfo
import com.danzyyy.moneytracker.ui.ActiveSheet
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.abs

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
        mutableStateOf(editing?.statementDay?.toString() ?: "")
    }
    var dueDaysInput by remember(editing) {
        mutableStateOf(editing?.dueDaysAfterStatement?.toString() ?: "")
    }
    var monthlyFeeInput by remember(editing) {
        mutableStateOf(if (editing != null && editing.monthlyFee > 0L) editing.monthlyFee.toString() else "")
    }
    var feeLabel by remember(editing) {
        mutableStateOf(editing?.feeLabel ?: "")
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
                abs(editing.initialCarryBalance).toString()
            } else {
                ""
            }
        )
    }

    SheetHeader(
        title = if (editing == null) "Tambah Kartu Kredit / PayLater" else "Atur ${editing.name}",
        subtitle = "Isi data kartu atau PayLater secara manual",
        onClose = onClose
    )

    SegmentedToggleRow(
        options = CreditFacilityKind.entries.map { it.label },
        selectedIndex = CreditFacilityKind.entries.indexOf(kind),
        onSelect = { idx -> kind = CreditFacilityKind.entries[idx] },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(12.dp))
    CleanTextField(
        value = name,
        onValueChange = { name = it },
        label = "Nama Kartu Kredit / PayLater"
    )

    Spacer(Modifier.height(10.dp))
    AmountTextField(
        value = limitInput,
        onValueChange = { limitInput = it },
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
            onValueChange = { statementDayInput = sanitizeNumericInput(it, maxDigits = 2) },
            label = "Tanggal Cetak (1–28)",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )
        CleanTextField(
            value = dueDaysInput,
            onValueChange = { dueDaysInput = sanitizeNumericInput(it, maxDigits = 2) },
            label = "Jatuh Tempo (+Hari)",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )
    }

    val stmtDayVal = statementDayInput.toIntOrNull()
    val dueDaysVal = dueDaysInput.toIntOrNull()
    if (stmtDayVal != null && dueDaysVal != null && stmtDayVal in 1..28 && dueDaysVal in 1..60) {
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Tagihan terbit tgl $stmtDayVal, jatuh tempo $dueDaysVal hari setelah tagihan muncul.",
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceVariant
        )
    }

    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AmountTextField(
            value = monthlyFeeInput,
            onValueChange = { monthlyFeeInput = it },
            label = "Biaya Bulanan ($currencySymbol)",
            currencySymbol = currencySymbol,
            modifier = Modifier.weight(1f)
        )
        CleanTextField(
            value = feeLabel,
            onValueChange = { feeLabel = it },
            label = "Nama Biaya Bulanan",
            modifier = Modifier.weight(1f)
        )
    }
    Spacer(Modifier.height(4.dp))
    Text(
        text = "Biaya bulanan (seperti materai Rp 5.000 pada kartu kredit) ditagihkan tiap ada tagihan aktif.",
        style = MaterialTheme.typography.bodySmall,
        color = c.onSurfaceVariant
    )

    Spacer(Modifier.height(12.dp))
    SheetFieldLabel("Sisa Tagihan Bulan Lalu (Opsional)")
    Spacer(Modifier.height(6.dp))
    SegmentedToggleRow(
        options = listOf("Nol", "Kurang Bayar", "Lebih Bayar"),
        selectedIndex = carryMode,
        onSelect = { carryMode = it },
        modifier = Modifier.fillMaxWidth()
    )

    if (carryMode != 0) {
        Spacer(Modifier.height(8.dp))
        AmountTextField(
            value = carryAmountInput,
            onValueChange = { carryAmountInput = it },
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
                statementDayInput.toIntOrNull() ?: 0,
                dueDaysInput.toIntOrNull() ?: 0,
                monthlyFeeInput.toLongOrNull() ?: 0L,
                feeLabel.trim(),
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

// FacilityDetailSheet extracted to FacilityDetailSheet.kt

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
        responsiblePerson: String,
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
    val existingCustomOwners = remember(state.creditPlans, state.billingContacts) {
        buildList {
            state.creditPlans.forEach { add(it.ownerDisplayLabel) }
            state.billingContacts.forEach { if (it.name.isNotBlank()) add(it.name.trim()) }
        }
            .filter { !it.equals("Saya", ignoreCase = true) }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
    }
    val initialOwner = remember(editing) {
        val raw = editing?.responsiblePerson?.trim().orEmpty()
        if (raw.isEmpty() || raw.equals("Saya", ignoreCase = true) || raw.equals("Pribadi", ignoreCase = true)) "" else raw
    }
    var responsiblePersonInput by remember(editing) { mutableStateOf(initialOwner) }
    var isAddingCustomOwner by remember(editing) {
        mutableStateOf(initialOwner.isNotBlank() && initialOwner !in existingCustomOwners)
    }
    var principalInput by remember(editing) {
        mutableStateOf(editing?.principalAmount?.toString() ?: "")
    }
    var tenorInput by remember(editing) {
        mutableStateOf(editing?.tenorMonths?.toString() ?: "")
    }
    var interestInput by remember(editing) {
        mutableStateOf(
            if (editing != null && editing.interestRateMonthlyPct > 0.0) {
                editing.interestRateMonthlyPct.toString()
            } else {
                ""
            }
        )
    }
    var adminFeeInput by remember(editing) {
        mutableStateOf(
            if (editing != null && editing.adminFee > 0L) editing.adminFee.toString() else ""
        )
    }
    var adminFeeMode by remember(editing) {
        mutableStateOf(editing?.adminFeeMode ?: AdminFeeMode.FIRST_BILL)
    }

    val nowYm = remember { YearMonth.now() }
    var startYm by remember(editing) {
        mutableStateOf(editing?.startYearMonth ?: nowYm.toString())
    }
    var showStartMonthPicker by remember { mutableStateOf(false) }
    var disburseAccountId by remember(state.accounts) {
        mutableStateOf<String?>(null)
    }

    if (showStartMonthPicker) {
        val parsedStart = CreditCalculator.parseYearMonth(startYm)
        YearMonthDayPickerDialog(
            title = "Mulai Masuk Tagihan",
            initialYear = parsedStart.year,
            initialMonth = parsedStart.monthValue,
            includeDayPicker = false,
            onDismiss = { showStartMonthPicker = false },
            onConfirm = { yr, mo, _ ->
                startYm = YearMonth.of(yr, mo).toString()
                showStartMonthPicker = false
            }
        )
    }

    SheetHeader(
        title = if (editing == null) "Tambah ${kind.label}" else "Ubah ${editing.title}",
        subtitle = "Isi harga, lama cicilan, bunga bulanan, dan biaya admin",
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
    val facilityOptions = remember(state.facilities) {
        state.facilities.map { fac ->
            DropdownOption(fac.id, fac.name, fac.kind.label)
        }
    }
    FormDropdownField(
        selectedValue = selectedFacilityId,
        options = facilityOptions,
        onSelect = { selectedFacilityId = it },
        placeholder = "Pilih Kartu / PayLater"
    )

    Spacer(Modifier.height(10.dp))
    CleanTextField(
        value = title,
        onValueChange = { title = it },
        label = if (kind == CreditPlanKind.CICILAN_BARANG) "Nama Barang" else "Keperluan Pinjaman Tunai"
    )

    Spacer(Modifier.height(10.dp))
    SheetFieldLabel("Atas Nama (Yang Nyicil)")
    Spacer(Modifier.height(6.dp))
    val ownerDropdownValue = when {
        isAddingCustomOwner -> "__custom__"
        responsiblePersonInput.isBlank() -> "__self__"
        else -> existingCustomOwners.firstOrNull { it.equals(responsiblePersonInput, ignoreCase = true) } ?: "__custom__"
    }
    val ownerOptions = remember(existingCustomOwners) {
        buildList {
            add(DropdownOption("__self__", "Saya", "Cicilan pribadi"))
            existingCustomOwners.forEach { person ->
                add(DropdownOption(person, person))
            }
            add(DropdownOption("__custom__", "+ Tambah Nama Baru", isAccentAction = true))
        }
    }
    FormDropdownField(
        selectedValue = ownerDropdownValue,
        options = ownerOptions,
        onSelect = { chosen ->
            when (chosen) {
                "__self__" -> {
                    isAddingCustomOwner = false
                    responsiblePersonInput = ""
                }
                "__custom__" -> {
                    isAddingCustomOwner = true
                    if (responsiblePersonInput in existingCustomOwners) {
                        responsiblePersonInput = ""
                    }
                }
                else -> {
                    isAddingCustomOwner = false
                    responsiblePersonInput = chosen
                }
            }
        },
        placeholder = "Saya"
    )
    if (isAddingCustomOwner) {
        Spacer(Modifier.height(8.dp))
        CleanTextField(
            value = responsiblePersonInput,
            onValueChange = { responsiblePersonInput = it },
            label = "Nama Pemilik Cicilan (mis. Suhendrik, Eneng)"
        )
    }

    Spacer(Modifier.height(10.dp))
    AmountTextField(
        value = principalInput,
        onValueChange = { principalInput = it },
        label = if (kind == CreditPlanKind.CICILAN_BARANG) "Harga Barang ($sym)" else "Jumlah Pinjaman ($sym)",
        currencySymbol = sym
    )

    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CleanTextField(
            value = tenorInput,
            onValueChange = { tenorInput = sanitizeNumericInput(it, maxDigits = 3) },
            label = "Lama Cicilan (Bulan)",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.weight(1f)
        )
        CleanTextField(
            value = interestInput,
            onValueChange = { raw ->
                interestInput = sanitizeDecimalInput(raw, maxDigitsBeforeDot = 3, maxDecimals = 2)
            },
            label = "Bunga / Bulan (%) Opsional",
            keyboardType = KeyboardType.Decimal,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(10.dp))
    AmountTextField(
        value = adminFeeInput,
        onValueChange = { adminFeeInput = it },
        label = "Biaya Admin Opsional ($sym)",
        currencySymbol = sym
    )

    val parsedAdmin = adminFeeInput.toLongOrNull() ?: 0L
    if (parsedAdmin > 0L) {
        Spacer(Modifier.height(8.dp))
        SheetFieldLabel("Biaya Admin Dibayar Kapan?")
        Spacer(Modifier.height(6.dp))
        SegmentedToggleRow(
            options = AdminFeeMode.entries.map { it.label },
            selectedIndex = AdminFeeMode.entries.indexOf(adminFeeMode),
            onSelect = { idx -> adminFeeMode = AdminFeeMode.entries[idx] },
            modifier = Modifier.fillMaxWidth()
        )
    }

    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(c.surfaceLow)
            .clickable { showStartMonthPicker = true }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Mulai Masuk Tagihan",
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = CreditCalculator.formatYearMonthLabel(startYm),
                style = MaterialTheme.typography.titleSmall,
                color = c.onSurface
            )
            ChevronDownVector(color = c.onSurfaceVariant, sizeDp = 14.dp)
        }
    }

    if (kind == CreditPlanKind.LOAN_ON_APP && editing == null && state.accounts.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        SheetFieldLabel("Masukkan Uang Pinjaman ke Rekening (Opsional)")
        Spacer(Modifier.height(6.dp))
        val disburseOptions = remember(state.accounts) {
            buildList<DropdownOption<String?>> {
                add(DropdownOption(null, "Tidak usah tambah saldo rekening"))
                state.accounts.forEach { acc ->
                    add(DropdownOption(acc.id, acc.name, acc.kind.label))
                }
            }
        }
        FormDropdownField(
            selectedValue = disburseAccountId,
            options = disburseOptions,
            onSelect = { disburseAccountId = it }
        )
    }

    val principalVal = principalInput.toLongOrNull() ?: 0L
    val rawTenor = tenorInput.toIntOrNull() ?: 0
    val rateVal = interestInput.toDoubleOrNull() ?: 0.0
    if (principalVal > 0L && rawTenor in 1..120) {
        val (firstBill, nextBill) = CreditCalculator.previewMonthlyInstallment(
            principalAmount = principalVal,
            tenorMonths = rawTenor,
            interestRateMonthlyPct = rateVal,
            adminFee = parsedAdmin,
            adminFeeMode = adminFeeMode
        )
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
            if (rawTenor > 1 && nextBill != firstBill) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tagihan Bulan Ke-2 s/d $rawTenor", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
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
            val normalizedOwner = responsiblePersonInput.trim().let { raw ->
                if (raw.equals("Saya", ignoreCase = true) || raw.equals("Pribadi", ignoreCase = true)) "" else raw
            }
            onSave(
                selectedFacilityId,
                kind,
                title,
                principalVal,
                rawTenor,
                rateVal,
                parsedAdmin,
                adminFeeMode,
                startYm,
                normalizedOwner,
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
    var amountInput by remember(statement) { mutableStateOf("") }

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
    SheetFieldLabel("Bayar Dari Rekening")
    Spacer(Modifier.height(6.dp))
    val payAccOptions = remember(state.accounts, sym, state.hideAmounts) {
        state.accounts.map { acc ->
            DropdownOption(
                value = acc.id,
                label = acc.name,
                subtitle = "Saldo ${MoneyCalculator.formatMoney(acc.balance, sym, masked = state.hideAmounts)}"
            )
        }
    }
    FormDropdownField(
        selectedValue = selectedAccountId,
        options = payAccOptions,
        onSelect = { selectedAccountId = it }
    )

    Spacer(Modifier.height(12.dp))
    AmountTextField(
        value = amountInput,
        onValueChange = { amountInput = it },
        label = "Nominal Pembayaran ($sym)",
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
        onClick = { onPay(typedAmount, selectedAccountId) },
        modifier = Modifier.fillMaxWidth()
    )
}
