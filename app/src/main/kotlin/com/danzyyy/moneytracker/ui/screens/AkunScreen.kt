package com.danzyyy.moneytracker.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.ThemePreference
import com.danzyyy.moneytracker.ui.ActiveSheet
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.components.AccountKindVector
import com.danzyyy.moneytracker.ui.components.BrandLogoMark
import com.danzyyy.moneytracker.ui.components.ChevronVector
import com.danzyyy.moneytracker.ui.components.EyeVector
import com.danzyyy.moneytracker.ui.components.FlatProgressTrack
import com.danzyyy.moneytracker.ui.components.HeaderWatermark
import com.danzyyy.moneytracker.ui.components.PrimaryActionButton
import com.danzyyy.moneytracker.ui.components.SecondaryActionButton
import com.danzyyy.moneytracker.ui.components.SectionBand
import com.danzyyy.moneytracker.ui.components.SectionHeader
import com.danzyyy.moneytracker.ui.components.SegmentedToggleRow
import com.danzyyy.moneytracker.ui.theme.MoneyTheme

@Composable
fun AkunScreen(
    state: MoneyTrackerUiState,
    onOpenSheet: (ActiveSheet) -> Unit,
    onSelectPalette: (AppPalette) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onToggleQuickActionsHome: (Boolean) -> Unit,
    onToggleBudgetHome: (Boolean) -> Unit,
    onToggleAutoCheckUpdates: (Boolean) -> Unit,
    onToggleAutoDownloadUpdates: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadOrInstallUpdate: () -> Unit,
    onTogglePrivacy: () -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surfaceLowest),
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        // 1. Integrated Dark Profile & Total Assets Header
        item(key = "akun_header") {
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
                        .padding(top = 12.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenSheet(ActiveSheet.EditProfile) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BrandLogoMark(modifier = Modifier.size(36.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.headerFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = state.ledgerSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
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
                            EyeVector(hidden = state.hideAmounts, color = c.headerFg, modifier = Modifier.size(18.dp))
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.headerChip)
                            .border(1.dp, c.headerBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Total Kas & Rekening",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.headerMuted
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = MoneyCalculator.formatMoney(state.totalCashBalance, sym, masked = state.hideAmounts),
                                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                color = c.headerFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(c.headerArc)
                                .clickable { onOpenSheet(ActiveSheet.EditProfile) }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Ubah Profil",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF171307)
                            )
                        }
                    }
                }
            }
        }

        // 2. Manual Book Banner (Prominent & Complete Guide)
        item(key = "manual_book_band") {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .clickable { onOpenSheet(ActiveSheet.ManualBook) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Buku Panduan Penggunaan (Manual Book)",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Penjelasan lengkap seluruh fitur, cara pakai kartu kredit/PayLater, rollover, backup & auto-update.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceVariant
                        )
                    }
                    SecondaryActionButton(
                        text = "Buka",
                        onClick = { onOpenSheet(ActiveSheet.ManualBook) },
                        showTrailingChevron = true
                    )
                }
                SectionBand()
            }
        }

        // 3. Rekening & Dompet Band
        item(key = "accounts_section") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.surfaceLowest)
                    .padding(top = 14.dp, bottom = 6.dp)
            ) {
                SectionHeader(
                    title = "Rekening & Dompet",
                    actionLabel = "+ Rekening",
                    onAction = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(6.dp))

                if (state.accounts.isEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Belum ada rekening terdaftar",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.onSurface
                            )
                            Text(
                                text = "Tambahkan Bank, E-Wallet, atau Kas Tunai sesuai kebutuhan Anda.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant
                            )
                        }
                        SecondaryActionButton(
                            text = "+ Tambah",
                            onClick = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) }
                        )
                    }
                } else {
                    state.accounts.forEachIndexed { idx, acc ->
                        if (idx > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = c.outlineVariant,
                                thickness = 1.dp
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp)
                                .clickable { onOpenSheet(ActiveSheet.AddOrEditAccount(acc)) }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(c.icoBg),
                                contentAlignment = Alignment.Center
                            ) {
                                AccountKindVector(kind = acc.kind, modifier = Modifier.size(21.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = acc.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = c.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(c.surfaceLow)
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = acc.kind.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.onSurfaceVariant
                                        )
                                    }
                                    if (acc.hint.isNotBlank()) {
                                        Text(
                                            text = acc.hint,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = c.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            Text(
                                text = MoneyCalculator.formatMoney(acc.balance, sym, masked = state.hideAmounts),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold
                                ),
                                color = c.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 4. Target Tabungan Band
        item(key = "goals_section") {
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionBand()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(top = 14.dp, bottom = 6.dp)
                ) {
                    SectionHeader(
                        title = "Target Tabungan",
                        actionLabel = "+ Target",
                        onAction = { onOpenSheet(ActiveSheet.AddOrEditGoal(null)) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(6.dp))

                    if (state.goals.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Belum ada target tabungan aktif.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.onSurfaceVariant
                            )
                            SecondaryActionButton(
                                text = "+ Buat Target",
                                onClick = { onOpenSheet(ActiveSheet.AddOrEditGoal(null)) }
                            )
                        }
                    } else {
                        state.goals.forEachIndexed { idx, goal ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = c.outlineVariant,
                                    thickness = 1.dp
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenSheet(ActiveSheet.AddOrEditGoal(goal)) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Text(
                                            text = goal.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = c.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val sub = buildString {
                                            append(MoneyCalculator.formatMoney(goal.savedAmount, sym, masked = state.hideAmounts))
                                            append(" dari ")
                                            append(MoneyCalculator.formatMoney(goal.targetAmount, sym, masked = state.hideAmounts))
                                            if (goal.etaLabel.isNotBlank()) append(" (${goal.etaLabel})")
                                        }
                                        Text(
                                            text = sub,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                            color = c.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    SecondaryActionButton(
                                        text = "+ Isi",
                                        onClick = { onOpenSheet(ActiveSheet.TopUpGoal(goal)) }
                                    )
                                }
                                FlatProgressTrack(progress = goal.progressRatio, fillColor = c.income)
                            }
                        }
                    }
                }
            }
        }

        // 5. Tampilan & Tema Band
        item(key = "appearance_section") {
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionBand()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Tampilan & Tema",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppPalette.entries.forEach { pal ->
                            val selected = state.palette == pal
                            val swatch = when (pal) {
                                AppPalette.ONYX -> Color(0xFF171A21)
                                AppPalette.ZAMRUD -> Color(0xFF0E3B2E)
                                AppPalette.MARUN -> Color(0xFF4A1822)
                                AppPalette.ESPRESSO -> Color(0xFF2E2118)
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) c.primaryContainer else c.surfaceLow)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) c.primary else c.outlineVariant,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onSelectPalette(pal) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = pal.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (selected) c.onPrimaryContainer else c.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    SegmentedToggleRow(
                        options = ThemePreference.entries.map { it.label },
                        selectedIndex = ThemePreference.entries.indexOf(state.themePreference),
                        onSelect = { idx -> onSelectTheme(ThemePreference.entries[idx]) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                    SettingToggleRow(
                        title = "Tampilkan menu cepat di Beranda",
                        checked = state.showQuickActionsOnHome,
                        onCheckedChange = onToggleQuickActionsHome
                    )

                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                    SettingToggleRow(
                        title = "Tampilkan pagu anggaran di Beranda",
                        checked = state.showBudgetOnHome,
                        onCheckedChange = onToggleBudgetHome
                    )
                }
            }
        }

        // 6. Auto-Update Aplikasi Band
        item(key = "app_update_section") {
            val up = state.updateState
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionBand()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        title = "Pembaruan Aplikasi",
                        actionLabel = "Detail",
                        onAction = { onOpenSheet(ActiveSheet.AppUpdate) }
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(11.dp))
                            .background(c.surfaceLow)
                            .border(1.dp, c.outlineVariant, RoundedCornerShape(11.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = "Versi v${up.currentVersionName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = c.onSurface
                                )
                                Text(
                                    text = up.statusText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (up.availableRelease != null) c.primary else c.onSurfaceVariant
                                )
                            }
                            if (up.downloadedApkPath != null || up.availableRelease != null) {
                                PrimaryActionButton(
                                    text = if (up.downloadedApkPath != null) "Pasang" else if (up.isDownloading) "${up.downloadProgressPct}%" else "Unduh",
                                    enabled = !up.isDownloading,
                                    onClick = onDownloadOrInstallUpdate
                                )
                            } else {
                                SecondaryActionButton(
                                    text = if (up.isChecking) "Memeriksa..." else "Cek Update",
                                    onClick = onCheckUpdates
                                )
                            }
                        }

                        if (up.isDownloading) {
                            FlatProgressTrack(
                                progress = up.downloadProgressPct / 100f,
                                fillColor = c.primary
                            )
                        }
                    }

                    SettingToggleRow(
                        title = "Cek pembaruan otomatis saat buka aplikasi",
                        checked = state.autoCheckUpdates,
                        onCheckedChange = onToggleAutoCheckUpdates
                    )

                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                    SettingToggleRow(
                        title = "Unduh otomatis APK saat ada versi terbaru",
                        checked = state.autoDownloadUpdates,
                        onCheckedChange = onToggleAutoDownloadUpdates
                    )
                }
            }
        }

        // 7. Data, Keamanan & Aplikasi Band
        item(key = "settings_section") {
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionBand()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(top = 14.dp, bottom = 6.dp)
                ) {
                    Text(
                        text = "Data, Keamanan & Aplikasi",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(6.dp))

                    SettingNavRow(
                        title = "Backup & Pulihkan Data (.json)",
                        value = "Simpan / Impor",
                        onClick = { onOpenSheet(ActiveSheet.BackupRestore) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = c.outlineVariant)

                    SettingNavRow(
                        title = "Ekspor Laporan Transaksi (.csv)",
                        value = "${state.allTransactions.size} data",
                        onClick = { onOpenSheet(ActiveSheet.CsvExport) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = c.outlineVariant)

                    SettingNavRow(
                        title = "Kategori & Pagu Anggaran",
                        value = "${state.categories.size} kategori",
                        onClick = { onOpenSheet(ActiveSheet.ManageCategories) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = c.outlineVariant)

                    SettingNavRow(
                        title = "Tanggal Mulai Siklus Bulanan",
                        value = "Tanggal ${state.cycleStartDay}",
                        onClick = { onOpenSheet(ActiveSheet.PickCycleDay) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = c.outlineVariant)

                    SettingNavRow(
                        title = "Simbol Mata Uang",
                        value = state.currencySymbol,
                        onClick = { onOpenSheet(ActiveSheet.EditCurrency) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = c.outlineVariant)

                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SettingToggleRow(
                            title = "Kunci Biometrik / PIN Perangkat",
                            checked = state.biometricLockEnabled,
                            onCheckedChange = onToggleBiometric
                        )
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = c.outlineVariant)

                    SettingNavRow(
                        title = "Tentang Aplikasi & Lisensi",
                        value = "v${state.updateState.currentVersionName} (MIT)",
                        onClick = { onOpenSheet(ActiveSheet.AboutApp) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = c.outlineVariant)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .clickable { onOpenSheet(ActiveSheet.ConfirmResetData) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Kosongkan Seluruh Data",
                            style = MaterialTheme.typography.titleSmall,
                            color = c.error
                        )
                        ChevronVector(color = c.error, pointingLeft = false, sizeDp = 15.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = c.onSurface,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        )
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

@Composable
private fun SettingNavRow(
    title: String,
    value: String,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = c.onSurface,
            modifier = Modifier.weight(1f).padding(end = 10.dp),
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
                fontWeight = FontWeight.SemiBold,
                color = c.onSurfaceVariant
            )
            ChevronVector(color = c.onSurfaceVariant, pointingLeft = false, sizeDp = 15.dp)
        }
    }
}
