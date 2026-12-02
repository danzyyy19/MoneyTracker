package com.danzyyy.moneytracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.domain.BillingContact
import com.danzyyy.moneytracker.domain.CreditCalculator
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.tactileClickable

private data class MergedBillingPerson(
    val displayName: String,
    val savedContact: BillingContact?,
    val activePlanCount: Int,
    val currentMonthDue: Long,
    val totalRemaining: Long
)

@Composable
internal fun BillingContactsSheet(
    state: MoneyTrackerUiState,
    onAddContact: () -> Unit,
    onEditContact: (BillingContact?, String) -> Unit,
    onExportForPerson: (String) -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol
    val masked = state.hideAmounts
    val monthLabel = CreditCalculator.formatYearMonthLabel(state.viewedCreditYearMonth)

    val mergedPeople = remember(state.billingContacts, state.creditPersonSummaries) {
        val byKey = LinkedHashMap<String, MergedBillingPerson>()
        val summaryMap = state.creditPersonSummaries.associateBy { it.personName.trim().lowercase() }

        // 1. Add all saved contacts first
        state.billingContacts.forEach { contact ->
            val key = contact.name.trim().lowercase()
            val summary = summaryMap[key]
            byKey[key] = MergedBillingPerson(
                displayName = contact.name,
                savedContact = contact,
                activePlanCount = summary?.activePlanCount ?: 0,
                currentMonthDue = summary?.currentMonthDue ?: 0L,
                totalRemaining = summary?.totalRemainingObligation ?: 0L
            )
        }

        // 2. Include anyone appearing in credit plans (even if phone/email not filled yet)
        state.creditPersonSummaries.forEach { summary ->
            val key = summary.personName.trim().lowercase()
            if (!byKey.containsKey(key)) {
                byKey[key] = MergedBillingPerson(
                    displayName = summary.personName,
                    savedContact = null,
                    activePlanCount = summary.activePlanCount,
                    currentMonthDue = summary.currentMonthDue,
                    totalRemaining = summary.totalRemainingObligation
                )
            }
        }

        byKey.values.sortedWith(
            compareByDescending<MergedBillingPerson> { it.currentMonthDue > 0L || it.totalRemaining > 0L }
                .thenBy { it.displayName.equals("Saya", ignoreCase = true) }
                .thenBy { it.displayName.lowercase() }
        )
    }

    SheetHeader(
        title = "Daftar Orang & Kontak Tagihan",
        subtitle = "Simpan nama, No. HP & email agar mudah kirim tagihan bulanan",
        onClose = onClose
    )

    if (mergedPeople.isEmpty()) {
        GuidedEmptyState(
            title = "Belum ada daftar orang",
            subtitle = "Tambahkan nama, nomor HP, dan email orang yang ikut cicilan agar tagihan bulanan bisa langsung dibagikan sebagai PDF atau foto.",
            actionLabel = "Tambah Orang Pertama",
            onAction = onAddContact
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            mergedPeople.forEach { person ->
                val contact = person.savedContact
                val initials = person.displayName
                    .split(Regex("\\s+"))
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercaseChar().toString() }
                    .ifBlank { "?" }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.surfaceLow)
                        .border(1.dp, c.outlineVariant, RoundedCornerShape(14.dp))
                        .clickable { onEditContact(contact, person.displayName) }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(c.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = c.onPrimaryContainer
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = person.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = c.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val contactMeta = buildString {
                                val phone = contact?.phone.orEmpty().trim()
                                val email = contact?.email.orEmpty().trim()
                                if (phone.isNotEmpty()) append(phone)
                                if (email.isNotEmpty()) {
                                    if (isNotEmpty()) append(" · ")
                                    append(email)
                                }
                                if (isEmpty()) append("Ketuk untuk isi No. HP & Email")
                            }
                            Text(
                                text = contactMeta,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (contact != null && (contact.phone.isNotBlank() || contact.email.isNotBlank())) {
                                    c.onSurfaceVariant
                                } else {
                                    c.primary
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (person.activePlanCount > 0) {
                            SecondaryActionButton(
                                text = "Tagihan",
                                onClick = { onExportForPerson(person.displayName) },
                                showTrailingChevron = true
                            )
                        }
                    }

                    if (person.activePlanCount > 0) {
                        HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${person.activePlanCount} cicilan · $monthLabel ${MoneyCalculator.formatMoney(person.currentMonthDue, sym, masked = masked)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = c.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Sisa ${MoneyCalculator.formatMoney(person.totalRemaining, sym, masked = masked)}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold
                                ),
                                color = c.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = "+ Tambah Orang Baru",
        onClick = onAddContact,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
internal fun AddOrEditBillingContactSheet(
    editing: BillingContact?,
    prefillName: String,
    onSave: (name: String, phone: String, email: String, note: String) -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var name by remember(editing, prefillName) { mutableStateOf(editing?.name ?: prefillName) }
    var phone by remember(editing) { mutableStateOf(editing?.phone ?: "") }
    var email by remember(editing) { mutableStateOf(editing?.email ?: "") }
    var note by remember(editing) { mutableStateOf(editing?.note ?: "") }

    SheetHeader(
        title = if (editing == null) "Tambah Kontak Tagihan" else "Ubah Kontak ${editing.name}",
        subtitle = "Data ini tampil otomatis di lembar tagihan PDF & foto",
        onClose = onClose
    )

    CleanTextField(
        value = name,
        onValueChange = { name = it },
        label = "Nama Kontak"
    )

    Spacer(Modifier.height(10.dp))
    CleanTextField(
        value = phone,
        onValueChange = { phone = it },
        label = "Nomor HP / WhatsApp (Opsional)",
        keyboardType = KeyboardType.Phone
    )

    Spacer(Modifier.height(10.dp))
    CleanTextField(
        value = email,
        onValueChange = { email = it },
        label = "Alamat Email (Opsional)",
        keyboardType = KeyboardType.Email
    )

    Spacer(Modifier.height(10.dp))
    CleanTextField(
        value = note,
        onValueChange = { note = it },
        label = "Catatan Singkat (Opsional)"
    )

    Spacer(Modifier.height(16.dp))
    PrimaryActionButton(
        text = if (editing == null) "Simpan Kontak" else "Simpan Perubahan",
        onClick = { onSave(name, phone, email, note) },
        modifier = Modifier.fillMaxWidth()
    )

    if (editing != null) {
        Spacer(Modifier.height(6.dp))
        TextButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Hapus Kontak", color = c.error, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun ExportBillingStatementSheet(
    initialPersonFilter: String,
    state: MoneyTrackerUiState,
    onOpenEditContact: (BillingContact?, String) -> Unit,
    onSavePdf: (String) -> Unit,
    onSharePdf: (String) -> Unit,
    onSaveImage: (String) -> Unit,
    onShareImage: (String) -> Unit,
    onShareText: (String) -> Unit,
    onShareWhatsApp: (String, Boolean) -> Unit = { _, _ -> },
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    val availablePeople = remember(state.creditPersonSummaries, state.billingContacts) {
        val list = mutableListOf<DropdownOption<String>>()
        list.add(DropdownOption("semua", "Semua Orang", "Gabungan seluruh penanggung jawab"))
        val names = linkedSetOf<String>()
        state.creditPersonSummaries.forEach { names.add(it.personName) }
        state.billingContacts.forEach { if (it.name.isNotBlank()) names.add(it.name.trim()) }
        names.forEach { person ->
            val sum = state.creditPersonSummaries.firstOrNull { it.personName.equals(person, ignoreCase = true) }
            val sub = sum?.let {
                "${it.activePlanCount} cicilan · Sisa ${MoneyCalculator.formatMoney(it.totalRemainingObligation, sym)}"
            }
            list.add(DropdownOption(person, person, sub))
        }
        list
    }

    var selectedPerson by remember(initialPersonFilter, availablePeople) {
        val matched = availablePeople.firstOrNull { it.value.equals(initialPersonFilter, ignoreCase = true) }?.value
            ?: "semua"
        mutableStateOf(matched)
    }

    val statement = remember(
        selectedPerson,
        state.personBillingStatementsByKey,
        state.creditPlans,
        state.facilitiesById,
        state.viewedFacilityStatements,
        state.billingContacts,
        state.viewedCreditYearMonth,
        state.displayName,
        state.accounts
    ) {
        val cachedKey = state.personBillingStatementsByKey.keys.firstOrNull {
            it.equals(selectedPerson, ignoreCase = true)
        }
        cachedKey?.let { state.personBillingStatementsByKey[it] }
            ?: CreditCalculator.buildPersonBillingStatement(
                personFilter = selectedPerson,
                plans = state.creditPlans,
                facilitiesById = state.facilitiesById,
                statements = state.viewedFacilityStatements,
                contacts = state.billingContacts,
                targetYearMonth = state.viewedCreditYearMonth,
                issuerName = state.displayName,
                paymentAccounts = state.accounts
            )
    }

    SheetHeader(
        title = "Cetak & Bagikan Tagihan",
        subtitle = "Format lembar tagihan bulanan ala bank (PDF atau Foto)",
        onClose = onClose
    )

    SheetFieldLabel("Pilih Atas Nama")
    Spacer(Modifier.height(6.dp))
    FormDropdownField(
        selectedValue = selectedPerson,
        options = availablePeople,
        onSelect = { selectedPerson = it }
    )

    Spacer(Modifier.height(14.dp))

    // Live Mini Bank Statement Preview Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.surfaceLowest)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(14.dp))
    ) {
        // Clean Banking Paper Header inside Preview (selaras dengan PDF/PNG resmi)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.surfaceLowest)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Lembar Penagihan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )
                Text(
                    text = "Billing Statement · MoneyTracker",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = statement.periodLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.primary
                )
                Text(
                    text = statement.statementRefNo,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.onSurfaceVariant
                )
            }
        }
        HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

        // Recipient & Quick Contact Completion Row
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.surfaceLow)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ditujukan Kepada",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant
                    )
                    Text(
                        text = statement.personName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.onSurface
                    )
                }
                if (!statement.isAllPeople) {
                    Text(
                        text = if (statement.contact == null) "+ Isi HP/Email" else "Ubah Kontak",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = c.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenEditContact(statement.contact, statement.personName) }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
            val contactLine = buildString {
                statement.contact?.phone?.takeIf { it.isNotBlank() }?.let { append("HP: $it") }
                statement.contact?.email?.takeIf { it.isNotBlank() }?.let {
                    if (isNotEmpty()) append(" · ")
                    append(it)
                }
            }
            if (contactLine.isNotEmpty()) {
                Text(
                    text = contactLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            statement.dueDateSummaryLine?.let { dueLine ->
                Text(
                    text = dueLine,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = c.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

        // 2-Column KPI Summary Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Tagihan Bulan Ini", style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
                Text(
                    text = MoneyCalculator.formatMoney(statement.totalDueThisMonth, sym),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold
                    ),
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
                Text("Total Sisa s/d Lunas", style = MaterialTheme.typography.labelSmall, color = c.onSurfaceVariant)
                Text(
                    text = MoneyCalculator.formatMoney(statement.totalRemainingObligation, sym),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold
                    ),
                    color = c.primary
                )
            }
        }

        HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

        // Preview of Items
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (statement.items.isEmpty()) {
                Text(
                    text = "Belum ada cicilan aktif untuk ${statement.personName} di ${statement.periodLabel}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            } else {
                statement.items.take(4).forEachIndexed { idx, item ->
                    if (idx > 0) HorizontalDivider(color = c.outlineVariant.copy(alpha = 0.7f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = c.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = buildString {
                                if (statement.isAllPeople) append("${item.ownerName} · ")
                                append(if (item.isUpcoming) "Belum mulai" else "Ke-${item.installmentNumber}/${item.tenorMonths}")
                                append(" · ${item.facilityName}")
                            }
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = MoneyCalculator.formatMoney(item.currentMonthAmount, sym),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (item.isSettledThisMonth) c.income else c.onSurface
                            )
                            Text(
                                text = "Sisa ${MoneyCalculator.formatMoney(item.remainingTotalAmount, sym)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = c.onSurfaceVariant
                            )
                        }
                    }
                }
                if (statement.items.size > 4) {
                    Text(
                        text = "+ ${statement.items.size - 4} cicilan lainnya tercetak lengkap di dokumen",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.primary
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))

    // Aksi Langsung WhatsApp ke Kontak (saat filter per orang)
    if (!statement.isAllPeople) {
        val hasPhone = !statement.contact?.phone.isNullOrBlank()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.incomeContainer.copy(alpha = 0.45f))
                .border(1.dp, c.positive.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (hasPhone) {
                        "WhatsApp langsung ke ${statement.personName}"
                    } else {
                        "Kirim tagihan ke WhatsApp"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!hasPhone) {
                    Text(
                        text = "+ Isi No. WA",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = c.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onOpenEditContact(statement.contact, statement.personName) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PrimaryActionButton(
                    text = "WA Foto",
                    onClick = { onShareWhatsApp(selectedPerson, true) },
                    modifier = Modifier.weight(1f)
                )
                SecondaryActionButton(
                    text = "WA Teks",
                    onClick = { onShareWhatsApp(selectedPerson, false) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    // 2x2 Export & Share Actions
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PrimaryActionButton(
            text = "Bagikan Foto",
            onClick = { onShareImage(selectedPerson) },
            modifier = Modifier.weight(1f)
        )
        PrimaryActionButton(
            text = "Bagikan PDF",
            onClick = { onSharePdf(selectedPerson) },
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SecondaryActionButton(
            text = "Simpan Foto",
            onClick = { onSaveImage(selectedPerson) },
            modifier = Modifier.weight(1f)
        )
        SecondaryActionButton(
            text = "Unduh PDF",
            onClick = { onSavePdf(selectedPerson) },
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(8.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(c.surfaceLow)
            .border(1.dp, c.outlineVariant, RoundedCornerShape(10.dp))
            .tactileClickable(onClick = { onShareText(selectedPerson) })
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Bagikan Teks Rincian ke Aplikasi Lain",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = c.onSurface
        )
    }
}
