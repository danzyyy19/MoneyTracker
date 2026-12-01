package com.servvo.moneytracker.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.servvo.moneytracker.domain.AppPalette
import com.servvo.moneytracker.domain.MoneyCalculator
import com.servvo.moneytracker.domain.ThemePreference
import com.servvo.moneytracker.ui.ActiveSheet
import com.servvo.moneytracker.ui.MoneyTrackerUiState
import com.servvo.moneytracker.ui.components.BrandLogoMark
import com.servvo.moneytracker.ui.components.ChevronVector
import com.servvo.moneytracker.ui.components.EyeVector
import com.servvo.moneytracker.ui.components.FlatProgressTrack
import com.servvo.moneytracker.ui.components.HeaderWatermark
import com.servvo.moneytracker.ui.components.PrimaryActionButton
import com.servvo.moneytracker.ui.components.SecondaryActionButton
import com.servvo.moneytracker.ui.components.SectionHeader
import com.servvo.moneytracker.ui.components.SegmentedToggleRow
import com.servvo.moneytracker.ui.components.SurfaceCard
import com.servvo.moneytracker.ui.theme.MoneyTheme

@Composable
fun AkunScreen(
    state: MoneyTrackerUiState,
    onOpenSheet: (ActiveSheet) -> Unit,
    onSelectPalette: (AppPalette) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onToggleQuickActionsHome: (Boolean) -> Unit,
    onToggleBudgetHome: (Boolean) -> Unit,
    onTogglePrivacy: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surface),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item(key = "akun_header") {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.headerBg)
                ) {
                    HeaderWatermark(modifier = Modifier.matchParentSize())

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp)
                            .padding(top = 12.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenSheet(ActiveSheet.EditProfile) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BrandLogoMark(modifier = Modifier.size(34.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.headerFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${state.ledgerSubtitle} · Ketuk untuk ubah",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.headerMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(c.headerChip)
                                .border(1.dp, c.headerBorder, RoundedCornerShape(10.dp))
                                .clickable(onClick = onTogglePrivacy),
                            contentAlignment = Alignment.Center
                        ) {
                            EyeVector(hidden = state.hideAmounts, color = c.headerFg, modifier = Modifier.size(17.dp))
                        }
                    }
                }

                // Overlapping White Asset Summary Card matching Beranda/Riwayat/Catatan
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .background(c.headerBg)
                    )

                    SurfaceCard(
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "TOTAL ASET TERDAFTAR",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = c.onSurfaceVariant
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = MoneyCalculator.formatMoney(state.totalCashBalance, sym, masked = state.hideAmounts),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFeatureSettings = "tnum",
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = c.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.primaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "${state.accounts.size} Rekening",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "accounts_section") {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                SectionHeader(
                    title = "Rekening & Dompet",
                    actionLabel = "+ Tambah",
                    onAction = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) }
                )
                Spacer(Modifier.height(6.dp))
                SurfaceCard {
                    if (state.accounts.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Belum ada rekening atau bank", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                            Text(
                                text = "Tambahkan rekening bank, e-wallet, atau kas tunai pilihan Anda sendiri.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant
                            )
                            PrimaryActionButton(
                                text = "+ Tambah Rekening / Bank",
                                onClick = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        state.accounts.forEachIndexed { idx, acc ->
                            if (idx > 0) HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSheet(ActiveSheet.AddOrEditAccount(acc)) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = acc.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = c.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sub = buildString {
                                        append(acc.kind.label)
                                        if (acc.hint.isNotBlank()) append(" · ${acc.hint}")
                                        append(" · Tab ${acc.shortName}")
                                    }
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = MoneyCalculator.formatMoney(acc.balance, sym, masked = state.hideAmounts),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                    color = c.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "goals_section") {
            Column(
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 10.dp)
            ) {
                SectionHeader(
                    title = "Target Tabungan",
                    actionLabel = "+ Target",
                    onAction = { onOpenSheet(ActiveSheet.AddOrEditGoal(null)) }
                )
                Spacer(Modifier.height(6.dp))
                SurfaceCard {
                    if (state.goals.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Belum ada target dana", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                            Text(
                                text = "Buat target tabungan seperti dana darurat, barang impian, atau dana liburan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant
                            )
                            SecondaryActionButton(
                                text = "+ Tambah Target",
                                onClick = { onOpenSheet(ActiveSheet.AddOrEditGoal(null)) }
                            )
                        }
                    } else {
                        state.goals.forEachIndexed { idx, goal ->
                            if (idx > 0) HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSheet(ActiveSheet.AddOrEditGoal(goal)) }
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = goal.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = c.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val etaText = if (goal.etaLabel.isNotBlank()) " · ${goal.etaLabel}" else ""
                                        Text(
                                            text = "${MoneyCalculator.formatMoney(goal.savedAmount, sym, masked = state.hideAmounts)} / ${MoneyCalculator.formatMoney(goal.targetAmount, sym, masked = state.hideAmounts)}$etaText",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                            color = c.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    SecondaryActionButton(
                                        text = "Setor",
                                        onClick = { onOpenSheet(ActiveSheet.TopUpGoal(goal)) }
                                    )
                                }
                                FlatProgressTrack(
                                    progress = goal.progressRatio,
                                    fillColor = if (goal.percentInt >= 100) c.income else c.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "appearance_section") {
            Column(
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 10.dp)
            ) {
                SectionHeader(title = "Tampilan & Tata Letak")
                Spacer(Modifier.height(6.dp))
                SurfaceCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Warna Tema", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppPalette.entries.forEach { pal ->
                                val selected = pal == state.palette
                                val swatch = when (pal) {
                                    AppPalette.ONYX -> Color(0xFF16181A)
                                    AppPalette.ZAMRUD -> Color(0xFF0E4434)
                                    AppPalette.MARUN -> Color(0xFF561824)
                                    AppPalette.ESPRESSO -> Color(0xFF2E2118)
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) c.primaryContainer else c.surfaceLow)
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) c.primary else c.outlineVariant,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onSelectPalette(pal) }
                                        .padding(horizontal = 4.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                    )
                                    Spacer(Modifier.size(4.dp))
                                    Text(
                                        text = pal.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = c.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Text("Mode Cahaya", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                        SegmentedToggleRow(
                            options = ThemePreference.entries.map { it.label },
                            selectedIndex = ThemePreference.entries.indexOf(state.themePreference),
                            onSelect = { onSelectTheme(ThemePreference.entries[it]) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                    SettingSwitchRow(
                        title = "Menu Cepat di Beranda",
                        subtitle = "Tampilkan 8 tombol akses cepat 4x2",
                        checked = state.showQuickActionsOnHome,
                        onCheckedChange = onToggleQuickActionsHome
                    )
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                    SettingSwitchRow(
                        title = "Pagu Anggaran di Beranda",
                        subtitle = "Tampilkan ringkasan pagu pengeluaran di Beranda",
                        checked = state.showBudgetOnHome,
                        onCheckedChange = onToggleBudgetHome
                    )
                }
            }
        }

        item(key = "settings_section") {
            Column(
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 10.dp)
            ) {
                SectionHeader(title = "Pengaturan Buku Kas")
                Spacer(Modifier.height(6.dp))
                SurfaceCard {
                    SettingClickRow(
                        title = "Kategori & Anggaran",
                        value = "${state.categories.size} kategori",
                        onClick = { onOpenSheet(ActiveSheet.ManageCategories) }
                    )
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                    SettingClickRow(
                        title = "Tanggal Awal Siklus",
                        value = "Tgl ${state.cycleStartDay}",
                        onClick = { onOpenSheet(ActiveSheet.PickCycleDay) }
                    )
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                    SettingClickRow(
                        title = "Simbol Mata Uang",
                        value = state.currencySymbol,
                        onClick = { onOpenSheet(ActiveSheet.EditCurrency) }
                    )
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                    SettingClickRow(
                        title = "Tagihan Berulang",
                        value = "${state.recurringBills.size} tagihan",
                        onClick = { onOpenSheet(ActiveSheet.RecurringBills) }
                    )
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                    SettingClickRow(
                        title = "Hutang & Piutang",
                        value = "${state.debts.size} catatan",
                        onClick = { onOpenSheet(ActiveSheet.Debts) }
                    )
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                    SettingSwitchRow(
                        title = "Kunci Biometrik",
                        subtitle = "Sidik jari atau PIN saat membuka aplikasi",
                        checked = state.biometricLockEnabled,
                        onCheckedChange = onToggleBiometric
                    )
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                    SettingClickRow(
                        title = "Ekspor Laporan CSV",
                        value = "${state.allTransactions.size} baris",
                        onClick = { onOpenSheet(ActiveSheet.CsvExport) }
                    )
                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSheet(ActiveSheet.ConfirmResetData) }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kosongkan Semua Data",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = c.error
                        )
                        ChevronVector(color = c.error, sizeDp = 14.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingClickRow(
    title: String,
    value: String,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = c.onSurfaceVariant,
                maxLines = 1
            )
            ChevronVector(color = c.onSurfaceVariant, sizeDp = 14.dp)
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = c.onSurface)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = c.onPrimary,
                checkedTrackColor = c.primary,
                uncheckedThumbColor = c.onSurfaceVariant,
                uncheckedTrackColor = c.surfaceContainer
            )
        )
    }
}
