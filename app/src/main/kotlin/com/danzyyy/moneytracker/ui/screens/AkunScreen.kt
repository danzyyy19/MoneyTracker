package com.danzyyy.moneytracker.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.data.WeeklyAutoBackupScheduler
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.MoneyCalculator
import com.danzyyy.moneytracker.domain.ThemePreference
import com.danzyyy.moneytracker.ui.ActiveSheet
import com.danzyyy.moneytracker.ui.MoneyTrackerUiState
import com.danzyyy.moneytracker.ui.components.AccountMonogram
import com.danzyyy.moneytracker.ui.components.AppIcon
import com.danzyyy.moneytracker.ui.components.AppIcons
import com.danzyyy.moneytracker.ui.components.BrandLogoMark
import com.danzyyy.moneytracker.ui.components.ChevronVector
import com.danzyyy.moneytracker.ui.components.EyeVector
import com.danzyyy.moneytracker.ui.components.FlatProgressTrack
import com.danzyyy.moneytracker.ui.components.GuidedEmptyState
import com.danzyyy.moneytracker.ui.components.HeaderIconButton
import com.danzyyy.moneytracker.ui.components.PrimaryActionButton
import com.danzyyy.moneytracker.ui.components.SecondaryActionButton
import com.danzyyy.moneytracker.ui.components.SectionHeader
import com.danzyyy.moneytracker.ui.components.SegmentedToggleRow
import com.danzyyy.moneytracker.ui.components.StatusPill
import com.danzyyy.moneytracker.ui.theme.AnimatedCurrencyText
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.palettePreviewSwatches
import com.danzyyy.moneytracker.ui.theme.tabular
import com.danzyyy.moneytracker.ui.theme.tactileClickable

enum class AkunSubPage(val title: String) {
    REKENING("Rekening & Dompet"),
    TARGET("Target Tabungan"),
    TAMPILAN("Tampilan"),
    NOTIFIKASI("Notifikasi"),
    DATA_BACKUP("Data & Backup"),
    KEAMANAN("Keamanan"),
    TENTANG("Tentang")
}

@Composable
fun AkunScreen(
    state: MoneyTrackerUiState,
    onSelectPalette: (AppPalette) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onTogglePrivacy: () -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onToggleQuickActionsHome: (Boolean) -> Unit,
    onToggleBudgetHome: (Boolean) -> Unit,
    onToggleAutoCheckUpdates: (Boolean) -> Unit,
    onToggleAutoDownloadUpdates: (Boolean) -> Unit,
    onToggleBillReminders: (Boolean) -> Unit,
    onToggleWeeklyAutoBackup: (Boolean) -> Unit = {},
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenInstallPermissionSettings: () -> Unit,
    onTestBillReminder: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadOrInstallUpdate: () -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    var activeSubPage by rememberSaveable { mutableStateOf<AkunSubPage?>(null) }

    BackHandler(enabled = activeSubPage != null) {
        activeSubPage = null
    }

    val currentSub = activeSubPage
    if (currentSub == null) {
        AkunHubScreen(
            state = state,
            onTogglePrivacy = onTogglePrivacy,
            onOpenSubPage = { activeSubPage = it },
            onOpenSheet = onOpenSheet
        )
    } else {
        AkunSubPageScaffold(
            title = currentSub.title,
            onBack = { activeSubPage = null }
        ) {
            when (currentSub) {
                AkunSubPage.REKENING -> AccountsSubPageContent(
                    state = state,
                    onOpenSheet = onOpenSheet
                )
                AkunSubPage.TARGET -> GoalsSubPageContent(
                    state = state,
                    onOpenSheet = onOpenSheet
                )
                AkunSubPage.TAMPILAN -> AppearanceSubPageContent(
                    state = state,
                    onSelectPalette = onSelectPalette,
                    onSelectTheme = onSelectTheme,
                    onToggleQuickActionsHome = onToggleQuickActionsHome,
                    onToggleBudgetHome = onToggleBudgetHome,
                    onOpenSheet = onOpenSheet
                )
                AkunSubPage.NOTIFIKASI -> NotificationsSubPageContent(
                    state = state,
                    onToggleBillReminders = onToggleBillReminders,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onOpenNotificationSettings = onOpenNotificationSettings,
                    onTestBillReminder = onTestBillReminder
                )
                AkunSubPage.DATA_BACKUP -> DataBackupSubPageContent(
                    state = state,
                    onToggleWeeklyAutoBackup = onToggleWeeklyAutoBackup,
                    onOpenSheet = onOpenSheet
                )
                AkunSubPage.KEAMANAN -> SecuritySubPageContent(
                    state = state,
                    onToggleBiometric = onToggleBiometric,
                    onTogglePrivacy = onTogglePrivacy
                )
                AkunSubPage.TENTANG -> AboutSubPageContent(
                    state = state,
                    onToggleAutoCheckUpdates = onToggleAutoCheckUpdates,
                    onToggleAutoDownloadUpdates = onToggleAutoDownloadUpdates,
                    onOpenInstallPermissionSettings = onOpenInstallPermissionSettings,
                    onCheckUpdates = onCheckUpdates,
                    onDownloadOrInstallUpdate = onDownloadOrInstallUpdate,
                    onOpenSheet = onOpenSheet
                )
            }
        }
    }
}

@Composable
private fun AkunHubScreen(
    state: MoneyTrackerUiState,
    onTogglePrivacy: () -> Unit,
    onOpenSubPage: (AkunSubPage) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surface),
        contentPadding = PaddingValues(bottom = MoneySpacing.xxl)
    ) {
        // Hero Profil Ringkas
        item(key = "profile_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.headerBg)
                    .statusBarsPadding()
                    .padding(horizontal = MoneySpacing.screenHorizontal)
                    .padding(top = MoneySpacing.sm, bottom = MoneySpacing.lg),
                verticalArrangement = Arrangement.spacedBy(MoneySpacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = MoneySpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
                    ) {
                        BrandLogoMark(modifier = Modifier.size(44.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                        EyeVector(hidden = state.hideAmounts, color = c.headerFg, modifier = Modifier.size(20.dp))
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MoneyRadius.lgShape)
                        .background(c.headerChip)
                        .border(MoneySpacing.borderWidth, c.headerBorder, MoneyRadius.lgShape)
                        .padding(MoneySpacing.cardPadding),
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
                            text = "Total Kas & Rekening",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.headerMuted
                        )
                        AnimatedCurrencyText(
                            text = MoneyCalculator.formatMoney(state.totalCashBalance, sym, masked = state.hideAmounts),
                            style = MaterialTheme.typography.headlineSmall,
                            color = c.headerFg
                        )
                    }
                    Box(
                        modifier = Modifier
                            .heightIn(min = MoneySpacing.touchTarget)
                            .clip(MoneyRadius.mdShape)
                            .background(c.accent)
                            .tactileClickable(haptic = true, onClick = { onOpenSheet(ActiveSheet.EditProfile) })
                            .padding(horizontal = MoneySpacing.md, vertical = MoneySpacing.sm),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Ubah Profil",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = c.onAccent
                        )
                    }
                }
            }
        }

        // Daftar 7 Sub-Halaman (Fase 3.6)
        item(key = "akun_menu_list") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MoneySpacing.screenHorizontal, vertical = MoneySpacing.xl),
                verticalArrangement = Arrangement.spacedBy(MoneySpacing.groupGap)
            ) {
                // Grup 1: Keuangan
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MoneyRadius.lgShape)
                        .background(c.surfaceLowest)
                        .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
                ) {
                    AkunMenuItemRow(
                        iconRes = AppIcons.Bank,
                        title = AkunSubPage.REKENING.title,
                        subtitle = "${state.accounts.size} rekening terdaftar",
                        onClick = { onOpenSubPage(AkunSubPage.REKENING) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
                    AkunMenuItemRow(
                        iconRes = AppIcons.Target,
                        title = AkunSubPage.TARGET.title,
                        subtitle = if (state.goals.isEmpty()) "Belum ada target" else "${state.goals.size} target aktif",
                        onClick = { onOpenSubPage(AkunSubPage.TARGET) }
                    )
                }

                // Grup 2: Preferensi & Data
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MoneyRadius.lgShape)
                        .background(c.surfaceLowest)
                        .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
                ) {
                    AkunMenuItemRow(
                        iconRes = AppIcons.Others,
                        title = AkunSubPage.TAMPILAN.title,
                        subtitle = "${state.palette.label} · ${state.themePreference.label}",
                        onClick = { onOpenSubPage(AkunSubPage.TAMPILAN) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
                    AkunMenuItemRow(
                        iconRes = AppIcons.Bell,
                        title = AkunSubPage.NOTIFIKASI.title,
                        subtitle = if (state.billRemindersEnabled && state.notificationPermissionGranted) "Pengingat aktif" else "Pengingat nonaktif",
                        onClick = { onOpenSubPage(AkunSubPage.NOTIFIKASI) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
                    AkunMenuItemRow(
                        iconRes = AppIcons.Backup,
                        title = AkunSubPage.DATA_BACKUP.title,
                        subtitle = if (state.weeklyAutoBackupEnabled) "Auto-backup mingguan aktif" else "Backup JSON, CSV & reset data",
                        onClick = { onOpenSubPage(AkunSubPage.DATA_BACKUP) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
                    AkunMenuItemRow(
                        iconRes = AppIcons.Check,
                        title = AkunSubPage.KEAMANAN.title,
                        subtitle = if (state.biometricLockEnabled) "Kunci biometrik aktif" else "Kunci perangkat nonaktif",
                        onClick = { onOpenSubPage(AkunSubPage.KEAMANAN) }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
                    AkunMenuItemRow(
                        iconRes = AppIcons.Info,
                        title = AkunSubPage.TENTANG.title,
                        subtitle = "Versi v${state.updateState.currentVersionName} · Panduan & lisensi",
                        onClick = { onOpenSubPage(AkunSubPage.TENTANG) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AkunSubPageScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    val c = MoneyTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.headerBg)
                .statusBarsPadding()
                .padding(horizontal = MoneySpacing.sm, vertical = MoneySpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
        ) {
            Box(
                modifier = Modifier
                    .size(MoneySpacing.touchTarget)
                    .clip(MoneyRadius.mdShape)
                    .semantics { contentDescription = "Kembali ke Akun" }
                    .tactileClickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                AppIcon(resId = AppIcons.ChevronLeft, tint = c.headerFg, modifier = Modifier.size(22.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = c.headerFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = MoneySpacing.screenHorizontal,
                vertical = MoneySpacing.xl
            ),
            verticalArrangement = Arrangement.spacedBy(MoneySpacing.groupGap)
        ) {
            item(key = "subpage_body") {
                content()
            }
        }
    }
}

@Composable
private fun AccountsSubPageContent(
    state: MoneyTrackerUiState,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.md)) {
        SectionHeader(
            title = "Daftar Rekening",
            actionLabel = "+ Rekening",
            onAction = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) }
        )

        if (state.accounts.isEmpty()) {
            GuidedEmptyState(
                title = "Belum ada rekening terdaftar",
                subtitle = "Tambahkan rekening bank, e-wallet, atau kas tunai untuk mulai mencatat saldo",
                actionLabel = "Tambah Rekening",
                onAction = { onOpenSheet(ActiveSheet.AddOrEditAccount(null)) }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MoneyRadius.lgShape)
                    .background(c.surfaceLowest)
                    .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
            ) {
                state.accounts.forEachIndexed { idx, acc ->
                    if (idx > 0) HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
                    val meta = buildString {
                        append(acc.kind.label)
                        acc.distinctHint?.let { append(" · $it") }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .clickable { onOpenSheet(ActiveSheet.AddOrEditAccount(acc)) }
                            .padding(horizontal = MoneySpacing.md, vertical = MoneySpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
                    ) {
                        AccountMonogram(name = acc.name)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = acc.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = c.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = MoneyCalculator.formatMoney(acc.balance, sym, masked = state.hideAmounts),
                            style = MaterialTheme.typography.titleSmall.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = c.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalsSubPageContent(
    state: MoneyTrackerUiState,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    val c = MoneyTheme.colors
    val sym = state.currencySymbol

    Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.md)) {
        SectionHeader(
            title = "Target Tabungan",
            actionLabel = "+ Target",
            onAction = { onOpenSheet(ActiveSheet.AddOrEditGoal(null)) }
        )

        if (state.goals.isEmpty()) {
            GuidedEmptyState(
                title = "Belum ada target tabungan",
                subtitle = "Pisahkan dana darurat atau tujuan khusus agar tidak tercampur belanja harian",
                actionLabel = "Buat Target",
                onAction = { onOpenSheet(ActiveSheet.AddOrEditGoal(null)) }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MoneyRadius.lgShape)
                    .background(c.surfaceLowest)
                    .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
            ) {
                state.goals.forEachIndexed { idx, goal ->
                    if (idx > 0) HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSheet(ActiveSheet.AddOrEditGoal(goal)) }
                            .padding(MoneySpacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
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
                                    text = goal.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = c.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${MoneyCalculator.formatMoney(goal.savedAmount, sym, masked = state.hideAmounts)} / ${MoneyCalculator.formatMoney(goal.targetAmount, sym, masked = state.hideAmounts)}",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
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
                        FlatProgressTrack(progress = goal.progressRatio, fillColor = c.positive)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceSubPageContent(
    state: MoneyTrackerUiState,
    onSelectPalette: (AppPalette) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleQuickActionsHome: (Boolean) -> Unit,
    onToggleBudgetHome: (Boolean) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    val c = MoneyTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.groupGap)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MoneyRadius.lgShape)
                .background(c.surfaceLowest)
                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
                .padding(MoneySpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(MoneySpacing.md)
        ) {
            Text("Tema Warna", style = MaterialTheme.typography.titleMedium, color = c.onSurface)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
            ) {
                AppPalette.entries.forEach { pal ->
                    val selected = state.palette == pal
                    val (swatchBg, swatchAccent) = palettePreviewSwatches(pal)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 60.dp)
                            .clip(MoneyRadius.mdShape)
                            .background(if (selected) c.primaryContainer else c.surfaceLow)
                            .border(
                                width = if (selected) 1.5.dp else MoneySpacing.borderWidth,
                                color = if (selected) c.primary else c.outlineVariant,
                                shape = MoneyRadius.mdShape
                            )
                            .tactileClickable(haptic = true, onClick = { onSelectPalette(pal) })
                            .padding(horizontal = MoneySpacing.xs, vertical = MoneySpacing.sm),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(swatchBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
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
                onSelect = { idx -> onSelectTheme(ThemePreference.entries[idx]) }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MoneyRadius.lgShape)
                .background(c.surfaceLowest)
                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
        ) {
            Box(Modifier.padding(horizontal = MoneySpacing.md)) {
                SettingToggleRow(
                    title = "Tampilkan menu cepat di Beranda",
                    checked = state.showQuickActionsOnHome,
                    onCheckedChange = onToggleQuickActionsHome
                )
            }
            HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
            Box(Modifier.padding(horizontal = MoneySpacing.md)) {
                SettingToggleRow(
                    title = "Tampilkan anggaran bulanan di Beranda",
                    checked = state.showBudgetOnHome,
                    onCheckedChange = onToggleBudgetHome
                )
            }
            HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
            SettingNavRow(
                title = "Kategori & Batas Belanja",
                value = "${state.categories.size} kategori",
                onClick = { onOpenSheet(ActiveSheet.ManageCategories) }
            )
            HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
            SettingNavRow(
                title = "Tanggal Mulai Periode (Gajian)",
                value = "Tanggal ${state.cycleStartDay}",
                onClick = { onOpenSheet(ActiveSheet.PickCycleDay) }
            )
            HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
            SettingNavRow(
                title = "Simbol Mata Uang",
                value = state.currencySymbol,
                onClick = { onOpenSheet(ActiveSheet.EditCurrency) }
            )
        }
    }
}

@Composable
private fun NotificationsSubPageContent(
    state: MoneyTrackerUiState,
    onToggleBillReminders: (Boolean) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onTestBillReminder: () -> Unit
) {
    val c = MoneyTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MoneyRadius.lgShape)
            .background(c.surfaceLowest)
            .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
            .padding(MoneySpacing.cardPadding),
        verticalArrangement = Arrangement.spacedBy(MoneySpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Pengingat Jatuh Tempo", style = MaterialTheme.typography.titleMedium, color = c.onSurface)
            StatusPill(
                text = if (state.notificationPermissionGranted) "Izin Aktif" else "Perlu Izin",
                containerColor = if (state.notificationPermissionGranted) c.incomeContainer else c.errorContainer,
                contentColor = if (state.notificationPermissionGranted) c.onIncomeContainer else c.onErrorContainer
            )
        }

        SettingToggleRow(
            title = "Kirim notifikasi jatuh tempo tagihan & cicilan",
            checked = state.billRemindersEnabled && state.notificationPermissionGranted,
            onCheckedChange = onToggleBillReminders
        )

        if (!state.notificationPermissionGranted) {
            PrimaryActionButton(
                text = "Aktifkan Izin Notifikasi",
                onClick = onRequestNotificationPermission,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
            ) {
                SecondaryActionButton(
                    text = "Kirim Tes",
                    onClick = onTestBillReminder,
                    modifier = Modifier.weight(1f)
                )
                SecondaryActionButton(
                    text = "Pengaturan HP",
                    onClick = onOpenNotificationSettings,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DataBackupSubPageContent(
    state: MoneyTrackerUiState,
    onToggleWeeklyAutoBackup: (Boolean) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    val c = MoneyTheme.colors
    val context = LocalContext.current
    val latestAutoName = remember(state.weeklyAutoBackupEnabled) {
        WeeklyAutoBackupScheduler.latestAutoBackupInfo(context)
    }

    Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.groupGap)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MoneyRadius.lgShape)
                .background(c.surfaceLowest)
                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
        ) {
            SettingNavRow(
                title = "Backup & Pulihkan Data (.json)",
                value = "Simpan / Impor",
                onClick = { onOpenSheet(ActiveSheet.BackupRestore) }
            )
            HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
            SettingNavRow(
                title = "Ekspor Laporan Transaksi (.csv)",
                value = "${state.allTransactions.size} data",
                onClick = { onOpenSheet(ActiveSheet.CsvExport) }
            )
            HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
            Column(modifier = Modifier.padding(horizontal = MoneySpacing.md, vertical = MoneySpacing.xs)) {
                SettingToggleRow(
                    title = "Auto-backup mingguan (WorkManager)",
                    checked = state.weeklyAutoBackupEnabled,
                    onCheckedChange = onToggleWeeklyAutoBackup
                )
                if (latestAutoName != null) {
                    Text(
                        text = "Arsip terakhir: $latestAutoName",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = MoneySpacing.xs)
                    )
                }
            }
            HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
            SettingNavRow(
                title = "Daftar Orang & Kontak Tagihan",
                value = "${state.billingContacts.size} kontak",
                onClick = { onOpenSheet(ActiveSheet.BillingContacts) }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MoneyRadius.lgShape)
                .background(c.surfaceLowest)
                .border(MoneySpacing.borderWidth, c.negative.copy(alpha = 0.35f), MoneyRadius.lgShape)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable { onOpenSheet(ActiveSheet.ConfirmResetData) }
                    .padding(horizontal = MoneySpacing.md, vertical = MoneySpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Kosongkan Seluruh Data",
                        style = MaterialTheme.typography.titleSmall,
                        color = c.negative
                    )
                    Text(
                        text = "Memerlukan konfirmasi 2 langkah",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant
                    )
                }
                ChevronVector(color = c.negative, pointingLeft = false, sizeDp = 16.dp)
            }
        }
    }
}

@Composable
private fun SecuritySubPageContent(
    state: MoneyTrackerUiState,
    onToggleBiometric: (Boolean) -> Unit,
    onTogglePrivacy: () -> Unit
) {
    val c = MoneyTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MoneyRadius.lgShape)
            .background(c.surfaceLowest)
            .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
    ) {
        Box(Modifier.padding(horizontal = MoneySpacing.md)) {
            SettingToggleRow(
                title = "Kunci Biometrik / PIN Perangkat",
                checked = state.biometricLockEnabled,
                onCheckedChange = onToggleBiometric
            )
        }
        HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
        Box(Modifier.padding(horizontal = MoneySpacing.md)) {
            SettingToggleRow(
                title = "Sembunyikan nominal saldo di layar",
                checked = state.hideAmounts,
                onCheckedChange = { onTogglePrivacy() }
            )
        }
    }
}

@Composable
private fun AboutSubPageContent(
    state: MoneyTrackerUiState,
    onToggleAutoCheckUpdates: (Boolean) -> Unit,
    onToggleAutoDownloadUpdates: (Boolean) -> Unit,
    onOpenInstallPermissionSettings: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadOrInstallUpdate: () -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit
) {
    val c = MoneyTheme.colors
    val up = state.updateState

    Column(verticalArrangement = Arrangement.spacedBy(MoneySpacing.groupGap)) {
        // Pembaruan Aplikasi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MoneyRadius.lgShape)
                .background(c.surfaceLowest)
                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
                .padding(MoneySpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
        ) {
            SectionHeader(
                title = "Pembaruan Aplikasi",
                actionLabel = "Detail",
                onAction = { onOpenSheet(ActiveSheet.AppUpdate) }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = MoneySpacing.xs)) {
                    Text("Versi v${up.currentVersionName}", style = MaterialTheme.typography.titleSmall, color = c.onSurface)
                    Text(
                        text = up.statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (up.availableRelease != null) c.primary else c.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                FlatProgressTrack(progress = up.downloadProgressPct / 100f, fillColor = c.primary)
            }
            HorizontalDivider(color = c.outlineVariant)
            SettingToggleRow(
                title = "Cek pembaruan otomatis saat buka",
                checked = state.autoCheckUpdates,
                onCheckedChange = onToggleAutoCheckUpdates
            )
            HorizontalDivider(color = c.outlineVariant)
            SettingToggleRow(
                title = "Unduh otomatis APK rilis baru",
                checked = state.autoDownloadUpdates,
                onCheckedChange = onToggleAutoDownloadUpdates
            )
            HorizontalDivider(color = c.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable(onClick = onOpenInstallPermissionSettings),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Izin Pasang Aplikasi Tidak Dikenal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurface,
                    modifier = Modifier.weight(1f).padding(end = MoneySpacing.xs)
                )
                StatusPill(
                    text = if (state.installPermissionGranted) "Diizinkan" else "Buka Izin",
                    containerColor = if (state.installPermissionGranted) c.incomeContainer else c.primaryContainer,
                    contentColor = if (state.installPermissionGranted) c.onIncomeContainer else c.onPrimaryContainer
                )
            }
        }

        // Panduan & Lisensi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MoneyRadius.lgShape)
                .background(c.surfaceLowest)
                .border(MoneySpacing.borderWidth, c.outlineVariant, MoneyRadius.lgShape)
        ) {
            SettingNavRow(
                title = "Buku Panduan",
                value = "Buka",
                onClick = { onOpenSheet(ActiveSheet.ManualBook) }
            )
            HorizontalDivider(Modifier.padding(horizontal = MoneySpacing.md), color = c.outlineVariant)
            SettingNavRow(
                title = "Tentang Aplikasi & Lisensi",
                value = "MIT & Phosphor",
                onClick = { onOpenSheet(ActiveSheet.AboutApp) }
            )
        }
    }
}

@Composable
private fun AkunMenuItemRow(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = MoneySpacing.md, vertical = MoneySpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MoneySpacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(MoneyRadius.mdShape)
                .background(c.icoBg),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(resId = iconRes, tint = c.icoFg, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        ChevronVector(color = c.onSurfaceVariant, pointingLeft = false, sizeDp = 16.dp)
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
            modifier = Modifier.weight(1f).padding(end = MoneySpacing.sm)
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
            .padding(horizontal = MoneySpacing.md, vertical = MoneySpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = c.onSurface,
            modifier = Modifier.weight(1f).padding(end = MoneySpacing.xs),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MoneySpacing.xs)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = c.onSurfaceVariant
            )
            ChevronVector(color = c.onSurfaceVariant, pointingLeft = false, sizeDp = 16.dp)
        }
    }
}
