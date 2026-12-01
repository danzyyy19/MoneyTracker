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
import com.danzyyy.moneytracker.ui.components.GuidedEmptyState
import com.danzyyy.moneytracker.ui.components.HeaderIconButton
import com.danzyyy.moneytracker.ui.components.HeaderWatermark
import com.danzyyy.moneytracker.ui.components.PrimaryActionButton
import com.danzyyy.moneytracker.ui.components.SecondaryActionButton
import com.danzyyy.moneytracker.ui.components.SectionBand
import com.danzyyy.moneytracker.ui.components.SectionHeader
import com.danzyyy.moneytracker.ui.components.SegmentedToggleRow
import com.danzyyy.moneytracker.ui.components.StatusPill
import com.danzyyy.moneytracker.ui.theme.AnimatedCurrencyText
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.tactileClickable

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
    onToggleBillReminders: (Boolean) -> Unit = {},
    onRequestNotificationPermission: () -> Unit = {},
    onOpenNotificationSettings: () -> Unit = {},
    onOpenInstallPermissionSettings: () -> Unit = {},
    onTestBillReminder: () -> Unit = {},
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
        contentPadding = PaddingValues(bottom = 24.dp)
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
                        .padding(top = 12.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenSheet(ActiveSheet.EditProfile) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BrandLogoMark(modifier = Modifier.size(40.dp))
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

                        HeaderIconButton(
                            onClick = onTogglePrivacy,
                            contentDescriptionText = if (state.hideAmounts) "Tampilkan nominal" else "Sembunyikan nominal"
                        ) {
                            EyeVector(hidden = state.hideAmounts, color = c.headerFg, modifier = Modifier.size(18.dp))
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.headerChip)
                            .border(1.dp, c.headerBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Total Kas & Rekening",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.headerMuted
                            )
                            AnimatedCurrencyText(
                                text = MoneyCalculator.formatMoney(state.totalCashBalance, sym, masked = state.hideAmounts),
                                style = MaterialTheme.typography.headlineMedium,
                                color = c.headerFg
                            )
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(c.headerArc)
                                .tactileClickable(haptic = true, onClick = { onOpenSheet(ActiveSheet.EditProfile) })
                                .padding(horizontal = 14.dp, vertical = 8.dp),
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

        // 2. Manual Book Banner
        item(key = "manual_book_band") {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp)
                        .background(c.surfaceLowest)
                        .clickable { onOpenSheet(ActiveSheet.ManualBook) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Buku Panduan",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.onSurface
                        )
                        Text(
                            text = "Panduan ringkas semua fitur & cara pakai",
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
                    .padding(top = 16.dp, bottom = 8.dp)
            ) {
                SectionHeader(
                    title = "Rekening & Dompet",
                    actionLabel = "+ Rekening",
                    onAction = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(8.dp))

                if (state.accounts.isEmpty()) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        GuidedEmptyState(
                            title = "Belum ada rekening terdaftar",
                            subtitle = "Tambahkan rekening bank, e-wallet, atau kas tunai untuk mulai mencatat saldo",
                            actionLabel = "Tambah Rekening",
                            onAction = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) }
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
                                .heightIn(min = 64.dp)
                                .clickable { onOpenSheet(ActiveSheet.AddOrEditAccount(acc)) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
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
                                AccountKindVector(kind = acc.kind, modifier = Modifier.size(21.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                                    StatusPill(
                                        text = acc.kind.label,
                                        containerColor = c.surfaceLow,
                                        contentColor = c.onSurfaceVariant
                                    )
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
                        .padding(top = 16.dp, bottom = 8.dp)
                ) {
                    SectionHeader(
                        title = "Target Tabungan",
                        actionLabel = "+ Target",
                        onAction = { onOpenSheet(ActiveSheet.AddOrEditGoal(null)) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(8.dp))

                    if (state.goals.isEmpty()) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            GuidedEmptyState(
                                title = "Belum ada target tabungan",
                                subtitle = "Pisahkan dana darurat atau tujuan khusus agar tidak tercampur belanja harian",
                                actionLabel = "Buat Target",
                                onAction = { onOpenSheet(ActiveSheet.AddOrEditGoal(null)) }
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
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                                            if (goal.etaLabel.isNotBlank()) append(" · ${goal.etaLabel}")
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

        // 5. Tampilan & Tema Band (Dual-tone palette swatches)
        item(key = "appearance_section") {
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionBand()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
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
                            val (swatchBg, swatchAccent) = when (pal) {
                                AppPalette.ONYX -> Color(0xFF14171C) to Color(0xFFE5B54F)
                                AppPalette.ZAMRUD -> Color(0xFF0F392C) to Color(0xFF63D0A5)
                                AppPalette.MARUN -> Color(0xFF561829) to Color(0xFFEE99AE)
                                AppPalette.ESPRESSO -> Color(0xFF35241C) to Color(0xFFE6AC57)
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) c.primaryContainer else c.surfaceLow)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) c.primary else c.outlineVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .tactileClickable(haptic = true, onClick = { onSelectPalette(pal) })
                                    .padding(horizontal = 6.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(swatchBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(swatchAccent)
                                    )
                                }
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
                        title = "Tampilkan anggaran bulanan di Beranda",
                        checked = state.showBudgetOnHome,
                        onCheckedChange = onToggleBudgetHome
                    )
                }
            }
        }

        // 6. Pembaruan Aplikasi Band
        item(key = "app_update_section") {
            val up = state.updateState
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionBand()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = "Pembaruan Aplikasi",
                        actionLabel = "Detail",
                        onAction = { onOpenSheet(ActiveSheet.AppUpdate) }
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.surfaceLow)
                            .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                                    text = if (up.isChecking) "Memeriksa" else "Cek Update",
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

                    HorizontalDivider(color = c.outlineVariant, thickness = 1.dp)

                    // Direct redirect row to Android "Pasang aplikasi yang tidak dikenal" permission
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenInstallPermissionSettings)
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Izin Pasang Aplikasi Tidak Dikenal",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = c.onSurface
                            )
                            Text(
                                text = if (state.installPermissionGranted) {
                                    "Sudah diizinkan untuk pemasangan update otomatis"
                                } else {
                                    "Ketuk untuk langsung buka halaman izin di Pengaturan HP"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.installPermissionGranted) c.income else c.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            text = if (state.installPermissionGranted) "Diizinkan" else "Buka Izin",
                            containerColor = if (state.installPermissionGranted) c.incomeContainer else c.primaryContainer,
                            contentColor = if (state.installPermissionGranted) c.onIncomeContainer else c.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // 6b. Pengingat Tagihan & Izin Notifikasi Band
        item(key = "bill_reminders_section") {
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionBand()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.surfaceLowest)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Notifikasi Pengingat Tagihan",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(
                            text = if (state.notificationPermissionGranted) "Izin Aktif" else "Perlu Izin",
                            containerColor = if (state.notificationPermissionGranted) c.incomeContainer else c.errorContainer,
                            contentColor = if (state.notificationPermissionGranted) c.onIncomeContainer else c.onErrorContainer
                        )
                    }

                    SettingToggleRow(
                        title = "Kirim notifikasi pengingat jatuh tempo tagihan & cicilan",
                        checked = state.billRemindersEnabled && state.notificationPermissionGranted,
                        onCheckedChange = onToggleBillReminders
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!state.notificationPermissionGranted) {
                            PrimaryActionButton(
                                text = "Aktifkan Izin Notifikasi",
                                onClick = onRequestNotificationPermission,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            SecondaryActionButton(
                                text = "Kirim Pengingat Sekarang",
                                onClick = onTestBillReminder,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                            )
                            SecondaryActionButton(
                                text = "Atur Izin HP",
                                onClick = onOpenNotificationSettings,
                                modifier = Modifier.heightIn(min = 44.dp)
                            )
                        }
                    }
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
                        .padding(top = 16.dp, bottom = 8.dp)
                ) {
                    Text(
                        text = "Data, Keamanan & Aplikasi",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(8.dp))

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
                        title = "Daftar Orang & Kontak Tagihan",
                        value = "${state.billingContacts.size} kontak",
                        onClick = { onOpenSheet(ActiveSheet.BillingContacts) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = c.outlineVariant)

                    SettingNavRow(
                        title = "Kategori & Batas Belanja",
                        value = "${state.categories.size} kategori",
                        onClick = { onOpenSheet(ActiveSheet.ManageCategories) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = c.outlineVariant)

                    SettingNavRow(
                        title = "Tanggal Mulai Hitung (Gajian)",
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
                            .heightIn(min = 56.dp)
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
            .heightIn(min = 52.dp)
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
            .heightIn(min = 56.dp)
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
