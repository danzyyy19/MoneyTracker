package com.danzyyy.moneytracker.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.AdminFeeMode
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.CreditFacility
import com.danzyyy.moneytracker.domain.CreditFacilityKind
import com.danzyyy.moneytracker.domain.CreditPlan
import com.danzyyy.moneytracker.domain.CreditPlanKind
import com.danzyyy.moneytracker.domain.FacilityStatement
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.PeriodResolver
import com.danzyyy.moneytracker.ui.CreditPlanSaveRequest
import com.danzyyy.moneytracker.ui.ActiveSheet
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.tabular
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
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
        val sampleCycle = remember(stmtDayVal, dueDaysVal) {
            val dummyFac = CreditFacility("tmp", name.ifBlank { "Kartu" }, kind, 0L, stmtDayVal, dueDaysVal, 0L, "", 0L, 0)
            PeriodResolver.resolveCardBillingCycle(dummyFac, YearMonth.now())
        }
        Text(
            text = "Cut-off tgl $stmtDayVal (mis. isi 15 untuk periode 16–15, rilis tgl 16). Contoh: periode ${sampleCycle.rangeLabel}, jatuh tempo ${CreditCalculator.formatShortDate(sampleCycle.dueDate)}.",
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

/**
 * Form Tambah / Ubah Cicilan Barang, Pinjaman Tunai & Belanja 1x Bayar.
 * Mendukung kalkulator dua arah (Angsuran/bln <-> Bunga %), tanggal beli dengan pemetaan cut-off otomatis,
 * serta mode "Sudah berjalan" yang sinkron dengan lembar tagihan bank.
 */
@Composable
internal fun AddOrEditCreditPlanSheet(
    sheet: ActiveSheet.AddOrEditCreditPlan,
    state: MoneyTrackerUiState,
    onSave: (CreditPlanSaveRequest) -> Unit,
    onDelete: () -> Unit,
    onAddFacility: () -> Unit,
    onEditFacilityInitialBalance: (CreditFacility) -> Unit = {},
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val editing = sheet.editing
    val focusManager = LocalFocusManager.current
    val zone = remember { ZoneId.systemDefault() }

    if (state.facilities.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = MoneySpacing.screenHorizontal, vertical = MoneySpacing.md)
        ) {
            SheetHeader(
                title = "Belum Ada Kartu / PayLater",
                subtitle = "Tambahkan Kartu Kredit atau PayLater dahulu untuk mencatat cicilan atau pinjaman",
                onClose = onClose
            )
            PrimaryActionButton(
                text = "+ Tambah Kartu / PayLater",
                onClick = onAddFacility,
                modifier = Modifier.fillMaxWidth()
            )
        }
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
    var noteInput by remember(editing) { mutableStateOf(editing?.note ?: "") }

    val selectedFacility = remember(state.facilities, selectedFacilityId) {
        state.facilities.firstOrNull { it.id == selectedFacilityId } ?: state.facilities.first()
    }

    // Daftar orang yang sudah ada + orang baru inline
    var inlineAddedOwners by remember { mutableStateOf<List<String>>(emptyList()) }
    val existingCustomOwners = remember(state.creditPlans, state.billingContacts, inlineAddedOwners) {
        buildList {
            state.creditPlans.forEach { add(it.ownerDisplayLabel) }
            state.billingContacts.forEach { if (it.name.isNotBlank()) add(it.name.trim()) }
            addAll(inlineAddedOwners)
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
    var showInlineNewPerson by remember(editing) {
        mutableStateOf(initialOwner.isNotBlank() && initialOwner !in existingCustomOwners)
    }
    var newPersonDraft by remember(editing) { mutableStateOf(if (showInlineNewPerson) initialOwner else "") }

    // Mode: false = Baru (Baru dibeli / Baru diajukan), true = Sudah berjalan
    var isPreExisting by remember(editing) {
        mutableStateOf(if (editing?.kind == CreditPlanKind.BELANJA_RETAIL) false else (editing?.isPreExisting ?: false))
    }

    // Tanggal Transaksi / Beli / Cair
    val initialPurchaseDate = remember(editing) {
        val millis = editing?.purchaseDateMillis ?: 0L
        if (millis > 0L) Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
        else LocalDate.now()
    }
    var purchaseDate by remember(editing) { mutableStateOf(initialPurchaseDate) }
    var showPurchaseDatePicker by remember { mutableStateOf(false) }

    // Field Pokok / Pinjaman / Tenor / Bunga 2-arah
    var principalInput by remember(editing) {
        mutableStateOf(
            if (editing != null && !editing.isPreExisting) editing.principalAmount.toString() else ""
        )
    }
    var tenorInput by remember(editing) {
        mutableStateOf(editing?.tenorMonths?.toString() ?: "")
    }
    // Kalkulator dua arah: true = Isi Cicilan/bln (otomatis hitung %), false = Isi Bunga (%)
    var useFixedMonthlyMode by remember(editing, sheet.defaultKind) {
        mutableStateOf(
            when {
                editing != null && editing.fixedMonthlyAmount > 0L -> true
                editing == null && sheet.defaultKind == CreditPlanKind.LOAN_ON_APP -> true
                else -> false
            }
        )
    }
    var knownMonthlyInput by remember(editing) {
        mutableStateOf(
            if (editing != null && !editing.isPreExisting && editing.fixedMonthlyAmount > 0L) {
                editing.fixedMonthlyAmount.toString()
            } else {
                ""
            }
        )
    }
    var interestInput by remember(editing) {
        mutableStateOf(
            if (editing != null && !editing.isPreExisting && editing.interestRateMonthlyPct > 0.0) {
                editing.interestRateMonthlyPct.toString()
            } else {
                ""
            }
        )
    }
    var adminFeeInput by remember(editing) {
        mutableStateOf(
            if (editing != null && !editing.isPreExisting && editing.adminFee > 0L) {
                editing.adminFee.toString()
            } else {
                ""
            }
        )
    }
    var adminFeeMode by remember(editing) {
        mutableStateOf(editing?.adminFeeMode ?: AdminFeeMode.FIRST_BILL)
    }
    var showExtras by remember(editing, sheet.defaultKind) {
        mutableStateOf(
            when {
                editing != null && !editing.isPreExisting ->
                    editing.interestRateMonthlyPct > 0.0 || editing.adminFee > 0L || editing.fixedMonthlyAmount > 0L
                editing == null && sheet.defaultKind == CreditPlanKind.LOAN_ON_APP -> true
                else -> false
            }
        )
    }

    // Field Mode Sudah berjalan
    var monthlyInstallmentInput by remember(editing) {
        mutableStateOf(
            if (editing != null && editing.isPreExisting) {
                val perMonth = if (editing.fixedMonthlyAmount > 0L) editing.fixedMonthlyAmount
                else (editing.principalAmount / editing.scheduledInstallmentCount).coerceAtLeast(1L)
                perMonth.toString()
            } else {
                ""
            }
        )
    }
    var currentInstallmentInput by remember(editing) {
        mutableStateOf(
            if (editing != null && editing.isPreExisting) editing.safeStartInstallment.toString() else ""
        )
    }
    val currentBillingYm = remember { PeriodResolver.currentCardBillingMonth() }
    var refStatementYm by remember(editing, selectedFacility) {
        mutableStateOf(
            editing?.startYearMonth
                ?: PeriodResolver.resolveStatementYearMonthForDate(selectedFacility.statementDay, purchaseDate).toString()
        )
    }
    var manualStartYmOverride by remember(editing) { mutableStateOf(editing != null) }
    // Untuk mode Sudah berjalan: false = periode referensi belum dibayar, true = sudah lunas (tagih ke N+1 di bulan berikutnya)
    var refStatementAlreadyPaid by remember(editing) { mutableStateOf(false) }

    var showStartMonthPicker by remember { mutableStateOf(false) }
    var disburseAccountId by remember(state.accounts) { mutableStateOf<String?>(null) }

    // Hitung startYearMonth efektif untuk Baru / Belanja 1x secara otomatis dari tanggal beli vs cut-off kartu
    val autoStatementYmForPurchase = remember(selectedFacility.statementDay, purchaseDate) {
        PeriodResolver.resolveStatementYearMonthForDate(selectedFacility.statementDay, purchaseDate)
    }
    val effectiveNewStartYm = if (manualStartYmOverride) refStatementYm else autoStatementYmForPurchase.toString()

    // Nilai numerik parsed
    var submittedOnce by remember { mutableStateOf(false) }
    val rawTenor = if (kind == CreditPlanKind.BELANJA_RETAIL) 1 else (tenorInput.toIntOrNull() ?: 0)
    val principalVal = principalInput.toLongOrNull() ?: 0L
    val knownMonthlyVal = knownMonthlyInput.toLongOrNull() ?: 0L
    val monthlyPreVal = monthlyInstallmentInput.toLongOrNull() ?: 0L
    val currentInstVal = currentInstallmentInput.toIntOrNull() ?: 0
    val manualRateVal = interestInput.toDoubleOrNull() ?: 0.0
    val parsedAdmin = adminFeeInput.toLongOrNull() ?: 0L

    // Hitung bunga otomatis dua arah saat user isi Angsuran/bln
    val computedRateFromKnownMonthly = remember(principalVal, rawTenor, knownMonthlyVal) {
        CreditCalculator.calculateMonthlyInterestPctFromInstallment(principalVal, rawTenor, knownMonthlyVal)
    }
    val effectiveRatePct = if (kind == CreditPlanKind.BELANJA_RETAIL || isPreExisting) {
        0.0
    } else if (useFixedMonthlyMode && knownMonthlyVal > 0L) {
        computedRateFromKnownMonthly
    } else {
        manualRateVal
    }
    val effectiveFixedMonthly = when {
        kind == CreditPlanKind.BELANJA_RETAIL -> principalVal
        isPreExisting -> monthlyPreVal
        useFixedMonthlyMode && knownMonthlyVal > 0L -> knownMonthlyVal
        else -> 0L
    }

    // Pemetaan otomatis untuk Mode Sudah Berjalan
    val preRefYmParsed = CreditCalculator.parseYearMonth(refStatementYm)
    val preEffectiveStartYm = if (isPreExisting && refStatementAlreadyPaid) {
        preRefYmParsed.plusMonths(1).toString()
    } else {
        refStatementYm
    }
    val preEffectiveStartInstallment = if (isPreExisting && refStatementAlreadyPaid) {
        currentInstVal + 1
    } else {
        currentInstVal
    }

    val finalStartYearMonth = if (isPreExisting) preEffectiveStartYm else effectiveNewStartYm
    val activeCycleInfo = remember(selectedFacility, finalStartYearMonth) {
        PeriodResolver.resolveCardBillingCycle(
            selectedFacility,
            CreditCalculator.parseYearMonth(finalStartYearMonth)
        )
    }

    // Validasi inline
    val titleError = if (submittedOnce && title.trim().isEmpty()) {
        when (kind) {
            CreditPlanKind.CICILAN_BARANG -> "Nama barang wajib diisi"
            CreditPlanKind.LOAN_ON_APP -> "Keperluan pinjaman wajib diisi"
            CreditPlanKind.BELANJA_RETAIL -> "Nama belanja/tagihan wajib diisi"
        }
    } else null

    val principalError = if (submittedOnce && (kind == CreditPlanKind.BELANJA_RETAIL || !isPreExisting) && principalVal <= 0L) {
        "Masukkan nominal lebih dari 0"
    } else null

    val monthlyPreError = if (submittedOnce && kind != CreditPlanKind.BELANJA_RETAIL && isPreExisting && monthlyPreVal <= 0L) {
        "Masukkan cicilan per bulan"
    } else null

    val knownMonthlyError = if (
        submittedOnce && kind != CreditPlanKind.BELANJA_RETAIL && !isPreExisting &&
        showExtras && useFixedMonthlyMode && knownMonthlyInput.isNotEmpty() && knownMonthlyVal <= 0L
    ) {
        "Masukkan nominal angsuran per bulan"
    } else null

    val tenorError = if (submittedOnce && kind != CreditPlanKind.BELANJA_RETAIL && rawTenor !in 1..120) {
        "Isi tenor 1–120 bulan"
    } else null

    val currentInstError = if (kind != CreditPlanKind.BELANJA_RETAIL && isPreExisting && (submittedOnce || currentInstallmentInput.isNotEmpty())) {
        when {
            currentInstallmentInput.isEmpty() && submittedOnce -> "Isi nomor cicilan di lembar tagihan"
            rawTenor in 1..120 && currentInstVal !in 1..rawTenor -> "Harus antara 1 sampai $rawTenor"
            refStatementAlreadyPaid && rawTenor in 1..120 && currentInstVal >= rawTenor ->
                "Cicilan ke-$rawTenor adalah yang terakhir; jika sudah lunas tidak ada sisa tagihan."
            rawTenor <= 0 && currentInstVal < 1 && currentInstallmentInput.isNotEmpty() -> "Minimal 1"
            else -> null
        }
    } else null

    if (showPurchaseDatePicker) {
        YearMonthDayPickerDialog(
            title = when (kind) {
                CreditPlanKind.CICILAN_BARANG -> "Pilih Tanggal Beli"
                CreditPlanKind.LOAN_ON_APP -> "Pilih Tanggal Pencairan"
                CreditPlanKind.BELANJA_RETAIL -> "Pilih Tanggal Transaksi"
            },
            initialYear = purchaseDate.year,
            initialMonth = purchaseDate.monthValue,
            initialDay = purchaseDate.dayOfMonth,
            includeDayPicker = true,
            allowAllDaysOption = false,
            onDismiss = { showPurchaseDatePicker = false },
            onConfirm = { yr, mo, day ->
                val maxDay = YearMonth.of(yr, mo).lengthOfMonth()
                purchaseDate = LocalDate.of(yr, mo, (day ?: purchaseDate.dayOfMonth).coerceIn(1, maxDay))
                manualStartYmOverride = false
                showPurchaseDatePicker = false
            }
        )
    }

    if (showStartMonthPicker) {
        val currentPickYm = CreditCalculator.parseYearMonth(if (isPreExisting) refStatementYm else finalStartYearMonth)
        YearMonthDayPickerDialog(
            title = if (isPreExisting) "Periode Lembar Tagihan" else "Mulai Masuk Tagihan",
            initialYear = currentPickYm.year,
            initialMonth = currentPickYm.monthValue,
            includeDayPicker = false,
            onDismiss = { showStartMonthPicker = false },
            onConfirm = { yr, mo, _ ->
                refStatementYm = YearMonth.of(yr, mo).toString()
                if (!isPreExisting) manualStartYmOverride = true
                showStartMonthPicker = false
            }
        )
    }

    fun trySubmit(keepOpen: Boolean) {
        submittedOnce = true
        val ownerText = if (showInlineNewPerson && newPersonDraft.isNotBlank()) {
            newPersonDraft.trim()
        } else {
            responsiblePersonInput.trim()
        }
        val normalizedOwner = if (ownerText.equals("Saya", ignoreCase = true) || ownerText.equals("Pribadi", ignoreCase = true)) {
            ""
        } else {
            ownerText
        }

        val valid = when {
            title.trim().isEmpty() -> false
            kind == CreditPlanKind.BELANJA_RETAIL -> principalVal > 0L
            isPreExisting -> {
                rawTenor in 1..120 &&
                    monthlyPreVal > 0L &&
                    currentInstVal in 1..rawTenor &&
                    !(refStatementAlreadyPaid && currentInstVal >= rawTenor)
            }
            else -> rawTenor in 1..120 && principalVal > 0L
        }
        if (!valid) return

        if (normalizedOwner.isNotEmpty() && existingCustomOwners.none { it.equals(normalizedOwner, ignoreCase = true) }) {
            inlineAddedOwners = inlineAddedOwners + normalizedOwner
            responsiblePersonInput = normalizedOwner
            showInlineNewPerson = false
        }

        val finalPrincipal = when {
            kind == CreditPlanKind.BELANJA_RETAIL -> principalVal
            isPreExisting -> {
                val remainingCount = (rawTenor - preEffectiveStartInstallment + 1).coerceAtLeast(1)
                monthlyPreVal * remainingCount
            }
            else -> principalVal
        }
        val purchaseMillis = MoneyCalculator.epochMillisFor(purchaseDate, 12, 0, zone)

        onSave(
            CreditPlanSaveRequest(
                existingId = editing?.id,
                facilityId = selectedFacilityId,
                kind = kind,
                title = title.trim(),
                principalAmount = finalPrincipal,
                tenorMonths = rawTenor,
                interestRateMonthlyPct = effectiveRatePct,
                adminFee = if (isPreExisting || kind == CreditPlanKind.BELANJA_RETAIL) 0L else parsedAdmin,
                adminFeeMode = adminFeeMode,
                startYearMonth = finalStartYearMonth,
                responsiblePerson = normalizedOwner,
                disburseToAccountId = if (!isPreExisting && kind == CreditPlanKind.LOAN_ON_APP && editing == null) disburseAccountId else null,
                isPreExisting = if (kind == CreditPlanKind.BELANJA_RETAIL) false else isPreExisting,
                startingInstallmentNumber = if (isPreExisting && kind != CreditPlanKind.BELANJA_RETAIL) preEffectiveStartInstallment else 1,
                purchaseDateMillis = purchaseMillis,
                note = noteInput.trim(),
                fixedMonthlyAmount = effectiveFixedMonthly,
                keepSheetOpen = keepOpen
            )
        )

        if (keepOpen) {
            title = ""
            noteInput = ""
            principalInput = ""
            monthlyInstallmentInput = ""
            knownMonthlyInput = ""
            tenorInput = ""
            currentInstallmentInput = ""
            interestInput = ""
            adminFeeInput = ""
            submittedOnce = false
        }
    }

    // Pratinjau ringkas 2 baris di Footer
    val previewLines: Pair<String, String>? = remember(
        kind, isPreExisting, principalVal, monthlyPreVal, knownMonthlyVal, useFixedMonthlyMode,
        rawTenor, preEffectiveStartInstallment, effectiveRatePct, parsedAdmin, adminFeeMode,
        activeCycleInfo, sym
    ) {
        val monthShort = activeCycleInfo.monthLabel
        when {
            kind == CreditPlanKind.BELANJA_RETAIL && principalVal > 0L -> {
                "Masuk Tagihan $monthShort (${activeCycleInfo.rangeLabel})" to
                    "Bayar 1x ${MoneyCalculator.formatMoney(principalVal, sym)}"
            }
            isPreExisting && monthlyPreVal > 0L && rawTenor in 1..120 && preEffectiveStartInstallment in 1..rawTenor -> {
                val base = CreditCalculator.buildPreExistingPreviewLines(
                    monthlyInstallment = monthlyPreVal,
                    tenorMonths = rawTenor,
                    startingInstallmentNumber = preEffectiveStartInstallment,
                    currencySymbol = sym
                )
                base?.let { ("Mulai $monthShort · ${it.first}") to it.second }
            }
            !isPreExisting && principalVal > 0L && rawTenor in 1..120 -> {
                if (useFixedMonthlyMode && knownMonthlyVal > 0L) {
                    val totalPay = knownMonthlyVal * rawTenor
                    "Masuk $monthShort · Bunga ±${effectiveRatePct}%/bln (${rawTenor}x)" to
                        "Per bulan ${MoneyCalculator.formatMoney(knownMonthlyVal, sym)} (Total ${MoneyCalculator.formatMoney(totalPay, sym)})"
                } else {
                    val (firstBill, nextBill) = CreditCalculator.previewMonthlyInstallment(
                        principalAmount = principalVal,
                        tenorMonths = rawTenor,
                        interestRateMonthlyPct = effectiveRatePct,
                        adminFee = parsedAdmin,
                        adminFeeMode = adminFeeMode
                    )
                    val line1 = if (rawTenor == 1) "Masuk $monthShort · Tagihan 1x" else "Masuk $monthShort · Ke-1 s/d ke-$rawTenor (${rawTenor}x)"
                    val line2 = "Per bulan ${MoneyCalculator.formatMoney(if (rawTenor > 1) nextBill else firstBill, sym)}"
                    line1 to line2
                }
            }
            else -> null
        }
    }

    val maxSheetHeight = (LocalConfiguration.current.screenHeightDp * 0.88f).dp
    val formScrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = maxSheetHeight)
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(formScrollState)
                .padding(horizontal = MoneySpacing.screenHorizontal)
                .padding(top = MoneySpacing.sm, bottom = MoneySpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MoneySpacing.rowGap)
        ) {
            SheetHeader(
                title = when {
                    editing != null -> "Ubah ${kind.label}"
                    kind == CreditPlanKind.LOAN_ON_APP -> "Catat Pinjaman Tunai"
                    kind == CreditPlanKind.BELANJA_RETAIL -> "Catat Belanja 1x Bayar"
                    else -> "Tambah Cicilan"
                },
                onClose = onClose
            )

            // Jenis: Cicilan | Pinjaman | Belanja 1x
            val kindShortLabels = remember { listOf("Cicilan", "Pinjaman", "Belanja 1x") }
            SegmentedToggleRow(
                options = kindShortLabels,
                selectedIndex = CreditPlanKind.entries.indexOf(kind),
                onSelect = { idx ->
                    val picked = CreditPlanKind.entries[idx]
                    kind = picked
                    when (picked) {
                        CreditPlanKind.LOAN_ON_APP -> {
                            showExtras = true
                            useFixedMonthlyMode = true
                        }
                        CreditPlanKind.BELANJA_RETAIL -> {
                            isPreExisting = false
                            manualStartYmOverride = false
                        }
                        CreditPlanKind.CICILAN_BARANG -> Unit
                    }
                }
            )

            // 1. Kartu / PayLater
            Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)) {
                SheetFieldLabel("Kartu / PayLater")
                val facilityOptions = remember(state.facilities) {
                    state.facilities.map { fac ->
                        DropdownOption(fac.id, fac.name, "${fac.kind.label} · Cetak tgl ${fac.statementDay}")
                    }
                }
                FormDropdownField(
                    selectedValue = selectedFacilityId,
                    options = facilityOptions,
                    onSelect = {
                        selectedFacilityId = it
                        manualStartYmOverride = false
                    },
                    placeholder = "Pilih Kartu / PayLater",
                    sheetTitle = "Pilih Kartu / PayLater"
                )
            }

            // 2. Nama transaksi / barang / pinjaman
            CleanTextField(
                value = title,
                onValueChange = { title = it },
                label = when (kind) {
                    CreditPlanKind.CICILAN_BARANG -> "Nama barang"
                    CreditPlanKind.LOAN_ON_APP -> "Keperluan / nama pinjaman"
                    CreditPlanKind.BELANJA_RETAIL -> "Nama transaksi / toko"
                },
                imeAction = ImeAction.Next,
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                errorText = titleError
            )

            // 3. Catatan / Toko (opsional)
            CleanTextField(
                value = noteInput,
                onValueChange = { noteInput = it },
                label = "Catatan / nama toko (opsional)",
                imeAction = ImeAction.Next,
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
            )

            // 4. Atas nama (dengan "+ Orang baru" inline)
            Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.xs)) {
                SheetFieldLabel("Atas nama")
                val ownerDropdownValue = when {
                    showInlineNewPerson -> "__new__"
                    responsiblePersonInput.isBlank() -> "__self__"
                    else -> existingCustomOwners.firstOrNull { it.equals(responsiblePersonInput, ignoreCase = true) } ?: "__new__"
                }
                val ownerOptions = remember(existingCustomOwners) {
                    buildList {
                        add(DropdownOption("__self__", "Saya"))
                        existingCustomOwners.forEach { person ->
                            add(DropdownOption(person, person))
                        }
                        add(DropdownOption("__new__", "+ Orang baru", isAccentAction = true))
                    }
                }
                FormDropdownField(
                    selectedValue = ownerDropdownValue,
                    options = ownerOptions,
                    onSelect = { chosen ->
                        when (chosen) {
                            "__self__" -> {
                                showInlineNewPerson = false
                                responsiblePersonInput = ""
                                newPersonDraft = ""
                            }
                            "__new__" -> {
                                showInlineNewPerson = true
                                newPersonDraft = ""
                            }
                            else -> {
                                showInlineNewPerson = false
                                responsiblePersonInput = chosen
                                newPersonDraft = ""
                            }
                        }
                    },
                    placeholder = "Saya",
                    sheetTitle = "Atas Nama Tagihan"
                )

                AnimatedVisibility(visible = showInlineNewPerson) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
                    ) {
                        CleanTextField(
                            value = newPersonDraft,
                            onValueChange = {
                                newPersonDraft = it
                                responsiblePersonInput = it
                            },
                            label = "Nama orang baru",
                            imeAction = ImeAction.Next,
                            keyboardActions = KeyboardActions(
                                onNext = {
                                    val trimmed = newPersonDraft.trim()
                                    if (trimmed.isNotEmpty()) {
                                        inlineAddedOwners = (inlineAddedOwners + trimmed).distinctBy { n -> n.lowercase() }
                                        responsiblePersonInput = trimmed
                                        showInlineNewPerson = false
                                    }
                                    focusManager.moveFocus(FocusDirection.Down)
                                }
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryActionButton(
                            text = "Pakai",
                            onClick = {
                                val trimmed = newPersonDraft.trim()
                                if (trimmed.isNotEmpty()) {
                                    inlineAddedOwners = (inlineAddedOwners + trimmed).distinctBy { n -> n.lowercase() }
                                    responsiblePersonInput = trimmed
                                    showInlineNewPerson = false
                                }
                            }
                        )
                    }
                }
            }

            // 5. Status (disembunyikan untuk Belanja 1x Bayar)
            if (kind != CreditPlanKind.BELANJA_RETAIL) {
                Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)) {
                    SheetFieldLabel(if (kind == CreditPlanKind.LOAN_ON_APP) "Status pinjaman" else "Status cicilan")
                    val modeOptions = if (kind == CreditPlanKind.LOAN_ON_APP) {
                        listOf("Baru diajukan", "Sudah berjalan")
                    } else {
                        listOf("Baru dibeli", "Sudah berjalan")
                    }
                    SegmentedToggleRow(
                        options = modeOptions,
                        selectedIndex = if (isPreExisting) 1 else 0,
                        onSelect = { idx ->
                            isPreExisting = idx == 1
                            if (isPreExisting && editing == null) {
                                refStatementYm = currentBillingYm.toString()
                            }
                        }
                    )
                }
            }

            if (kind == CreditPlanKind.BELANJA_RETAIL || !isPreExisting) {
                // MODE BARU (Belanja 1x / Baru dibeli / Baru diajukan)
                AmountTextField(
                    value = principalInput,
                    onValueChange = { principalInput = it },
                    label = when (kind) {
                        CreditPlanKind.CICILAN_BARANG -> "Harga barang"
                        CreditPlanKind.LOAN_ON_APP -> "Jumlah pinjaman"
                        CreditPlanKind.BELANJA_RETAIL -> "Nominal belanja"
                    },
                    currencySymbol = sym,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    errorText = principalError
                )

                if (kind != CreditPlanKind.BELANJA_RETAIL) {
                    CleanTextField(
                        value = tenorInput,
                        onValueChange = { tenorInput = sanitizeNumericInput(it, maxDigits = 3) },
                        label = "Tenor (bulan)",
                        keyboardType = KeyboardType.Number,
                        imeAction = if (showExtras) ImeAction.Next else ImeAction.Done,
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) },
                            onDone = { focusManager.clearFocus() }
                        ),
                        errorText = tenorError
                    )
                }

                // Tanggal Beli / Cair + Auto-Mapping Siklus Tagihan Kartu
                PurchaseDatePickerRow(
                    label = when (kind) {
                        CreditPlanKind.CICILAN_BARANG -> "Tanggal beli"
                        CreditPlanKind.LOAN_ON_APP -> "Tanggal cair pinjaman"
                        CreditPlanKind.BELANJA_RETAIL -> "Tanggal transaksi"
                    },
                    date = purchaseDate,
                    onClick = { showPurchaseDatePicker = true }
                )

                AutoStatementMappingBanner(
                    cycle = activeCycleInfo,
                    statementDay = selectedFacility.statementDay,
                    isManualOverride = manualStartYmOverride,
                    onChangeCycle = { showStartMonthPicker = true }
                )

                if (kind != CreditPlanKind.BELANJA_RETAIL) {
                    // Expand / Panel Bunga (2 Arah: Isi Cicilan/bln <-> Isi Bunga %) & Admin
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = MoneySpacing.touchTarget)
                            .clip(MoneyRadius.mdShape)
                            .background(c.surfaceLow)
                            .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.mdShape)
                            .clickable { showExtras = !showExtras }
                            .padding(horizontal = MoneySpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (kind == CreditPlanKind.LOAN_ON_APP) {
                                "Bunga / angsuran bulanan & admin"
                            } else {
                                "Tambah bunga / biaya admin"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = c.onSurface
                        )
                        ChevronDownVector(color = c.onSurfaceVariant, sizeDp = 16.dp)
                    }

                    AnimatedVisibility(visible = showExtras) {
                        Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.rowGap)) {
                            Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)) {
                                SheetFieldLabel("Cara hitung bunga")
                                SegmentedToggleRow(
                                    options = listOf("Isi Cicilan/bln", "Isi Bunga %"),
                                    selectedIndex = if (useFixedMonthlyMode) 0 else 1,
                                    onSelect = { idx ->
                                        val nextFixed = idx == 0
                                        if (nextFixed && !useFixedMonthlyMode && principalVal > 0L && rawTenor in 1..120) {
                                            val (_, monthlyEst) = CreditCalculator.previewMonthlyInstallment(
                                                principalAmount = principalVal,
                                                tenorMonths = rawTenor,
                                                interestRateMonthlyPct = manualRateVal,
                                                adminFee = 0L,
                                                adminFeeMode = AdminFeeMode.DEDUCT_DISBURSEMENT
                                            )
                                            if (knownMonthlyInput.isBlank() && monthlyEst > 0L) {
                                                knownMonthlyInput = monthlyEst.toString()
                                            }
                                        } else if (!nextFixed && useFixedMonthlyMode && computedRateFromKnownMonthly > 0.0) {
                                            interestInput = computedRateFromKnownMonthly.toString()
                                        }
                                        useFixedMonthlyMode = nextFixed
                                    }
                                )
                            }

                            if (useFixedMonthlyMode) {
                                AmountTextField(
                                    value = knownMonthlyInput,
                                    onValueChange = { knownMonthlyInput = it },
                                    label = "Cicilan per bulan ($sym)",
                                    currencySymbol = sym,
                                    imeAction = ImeAction.Next,
                                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                                    errorText = knownMonthlyError
                                )

                                if (principalVal > 0L && rawTenor in 1..120 && knownMonthlyVal > 0L) {
                                    val totalRepay = knownMonthlyVal * rawTenor
                                    val totalInt = (totalRepay - principalVal).coerceAtLeast(0L)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(MoneyRadius.smShape)
                                            .background(c.primaryContainer.copy(alpha = 0.55f))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "Bunga otomatis: ${computedRateFromKnownMonthly}% / bulan",
                                            style = MaterialTheme.typography.labelLarge.tabular(),
                                            fontWeight = FontWeight.Bold,
                                            color = c.onPrimaryContainer
                                        )
                                        Text(
                                            text = "Total dibayar ${MoneyCalculator.formatMoney(totalRepay, sym)} (total bunga ${MoneyCalculator.formatMoney(totalInt, sym)})",
                                            style = MaterialTheme.typography.labelSmall.tabular(),
                                            color = c.onPrimaryContainer.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            } else {
                                CleanTextField(
                                    value = interestInput,
                                    onValueChange = { raw ->
                                        interestInput = sanitizeDecimalInput(raw, maxDigitsBeforeDot = 3, maxDecimals = 2)
                                    },
                                    label = "Bunga per bulan (%)",
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Next,
                                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
                                )
                            }

                            AmountTextField(
                                value = adminFeeInput,
                                onValueChange = { adminFeeInput = it },
                                label = "Biaya admin (opsional)",
                                currencySymbol = sym,
                                imeAction = ImeAction.Done,
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                            )

                            if (parsedAdmin > 0L) {
                                Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)) {
                                    SheetFieldLabel("Biaya admin masuk ke")
                                    SegmentedToggleRow(
                                        options = AdminFeeMode.entries.map { it.label },
                                        selectedIndex = AdminFeeMode.entries.indexOf(adminFeeMode),
                                        onSelect = { idx -> adminFeeMode = AdminFeeMode.entries[idx] }
                                    )
                                }
                            }
                        }
                    }

                    if (kind == CreditPlanKind.LOAN_ON_APP && editing == null && state.accounts.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)) {
                            SheetFieldLabel("Cairkan dana ke rekening (opsional)")
                            val disburseOptions = remember(state.accounts) {
                                buildList<DropdownOption<String?>> {
                                    add(DropdownOption(null, "Tidak menambah saldo rekening"))
                                    state.accounts.forEach { acc ->
                                        add(DropdownOption(acc.id, acc.name, acc.kind.label))
                                    }
                                }
                            }
                            FormDropdownField(
                                selectedValue = disburseAccountId,
                                options = disburseOptions,
                                onSelect = { disburseAccountId = it },
                                sheetTitle = "Rekening Tujuan Pencairan"
                            )
                        }
                    }
                }
            } else {
                // MODE SUDAH BERJALAN (Sesuai Lembar Tagihan Bank)
                PurchaseDatePickerRow(
                    label = "Tanggal beli / transaksi asli",
                    date = purchaseDate,
                    onClick = { showPurchaseDatePicker = true }
                )

                AmountTextField(
                    value = monthlyInstallmentInput,
                    onValueChange = { monthlyInstallmentInput = it },
                    label = "Cicilan per bulan ($sym)",
                    currencySymbol = sym,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    errorText = monthlyPreError
                )

                CleanTextField(
                    value = tenorInput,
                    onValueChange = { tenorInput = sanitizeNumericInput(it, maxDigits = 3) },
                    label = "Tenor total (bulan)",
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    errorText = tenorError
                )

                StartBillingMonthRow(
                    label = "Periode lembar tagihan",
                    yearMonth = refStatementYm,
                    facility = selectedFacility,
                    onClick = { showStartMonthPicker = true }
                )

                CleanTextField(
                    value = currentInstallmentInput,
                    onValueChange = { currentInstallmentInput = sanitizeNumericInput(it, maxDigits = 3) },
                    label = "Tercatat cicilan ke- di lembar itu",
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    errorText = currentInstError
                )

                if (editing == null) {
                    Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.xxs)) {
                        SheetFieldLabel("Status tagihan ${CreditCalculator.formatYearMonthLabel(refStatementYm)} itu")
                        SegmentedToggleRow(
                            options = listOf("Belum dibayar", "Sudah lunas"),
                            selectedIndex = if (refStatementAlreadyPaid) 1 else 0,
                            onSelect = { idx -> refStatementAlreadyPaid = idx == 1 }
                        )
                    }
                }

                if (selectedFacility.initialCarryBalance == 0L && editing == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = MoneySpacing.touchTarget)
                            .clip(MoneyRadius.mdShape)
                            .background(c.surfaceLow)
                            .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.mdShape)
                            .clickable { onEditFacilityInitialBalance(selectedFacility) }
                            .padding(horizontal = MoneySpacing.md, vertical = MoneySpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Punya kurang/lebih bayar bulan lalu?",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Atur kartu",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = c.primary
                        )
                    }
                }
            }

            if (editing != null) {
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = MoneySpacing.touchTarget)
                ) {
                    Text("Hapus Data Ini", color = c.negative, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Sticky Footer di atas keyboard
        HorizontalDivider(color = c.outlineVariant, thickness = MoneySpacing.borderWidth)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.surfaceLowest)
                .padding(horizontal = MoneySpacing.screenHorizontal, vertical = MoneySpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
        ) {
            if (previewLines != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MoneyRadius.mdShape)
                        .background(c.surfaceLow)
                        .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.mdShape)
                        .padding(horizontal = MoneySpacing.sm, vertical = MoneySpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = previewLines.first,
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = c.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = previewLines.second,
                        style = MaterialTheme.typography.titleSmall.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = c.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (editing == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
                ) {
                    SecondaryActionButton(
                        text = "Simpan & tambah lagi",
                        onClick = { trySubmit(keepOpen = true) },
                        modifier = Modifier.weight(1.15f)
                    )
                    PrimaryActionButton(
                        text = "Simpan",
                        onClick = { trySubmit(keepOpen = false) },
                        modifier = Modifier.weight(0.85f)
                    )
                }
            } else {
                PrimaryActionButton(
                    text = "Simpan Perubahan",
                    onClick = { trySubmit(keepOpen = false) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PurchaseDatePickerRow(
    label: String,
    date: LocalDate,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(MoneyRadius.mdShape)
            .background(c.surfaceLowest)
            .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.mdShape)
            .clickable(onClick = onClick)
            .padding(horizontal = MoneySpacing.md, vertical = MoneySpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
        ) {
            Text(
                text = CreditCalculator.formatLongDate(date),
                style = MaterialTheme.typography.titleSmall.tabular(),
                color = c.onSurface,
                maxLines = 1
            )
            ChevronDownVector(color = c.onSurfaceVariant, sizeDp = 15.dp)
        }
    }
}

@Composable
private fun AutoStatementMappingBanner(
    cycle: com.danzyyy.moneytracker.domain.CardBillingCycle,
    statementDay: Int,
    isManualOverride: Boolean,
    onChangeCycle: () -> Unit
) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MoneyRadius.mdShape)
            .background(c.primaryContainer.copy(alpha = 0.55f))
            .border(MoneySpacing.borderWidth, c.primary.copy(alpha = 0.35f), MoneyRadius.mdShape)
            .clickable(onClick = onChangeCycle)
            .padding(horizontal = MoneySpacing.md, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Masuk Tagihan ${cycle.monthLabel} (${cycle.rangeLabel})",
                style = MaterialTheme.typography.labelLarge.tabular(),
                fontWeight = FontWeight.Bold,
                color = c.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isManualOverride) {
                    "Diset manual · Tempo ${CreditCalculator.formatLongDate(cycle.dueDate)}"
                } else {
                    "Otomatis (cut-off tgl $statementDay) · Tempo ${CreditCalculator.formatLongDate(cycle.dueDate)}"
                },
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = c.onPrimaryContainer.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "Ubah",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = c.primary
        )
    }
}

@Composable
private fun StartBillingMonthRow(
    label: String,
    yearMonth: String,
    facility: CreditFacility? = null,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    val ymParsed = CreditCalculator.parseYearMonth(yearMonth)
    val rangeHint = facility?.let { PeriodResolver.resolveCardBillingCycle(it, ymParsed).rangeLabel }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(MoneyRadius.mdShape)
            .background(c.surfaceLowest)
            .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.mdShape)
            .clickable(onClick = onClick)
            .padding(horizontal = MoneySpacing.md, vertical = MoneySpacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!rangeHint.isNullOrBlank()) {
                Text(
                    text = "Transaksi $rangeHint",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = c.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
        ) {
            Text(
                text = CreditCalculator.formatYearMonthLabel(yearMonth),
                style = MaterialTheme.typography.titleSmall.tabular(),
                color = c.onSurface,
                maxLines = 1
            )
            ChevronDownVector(color = c.onSurfaceVariant, sizeDp = 16.dp)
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
