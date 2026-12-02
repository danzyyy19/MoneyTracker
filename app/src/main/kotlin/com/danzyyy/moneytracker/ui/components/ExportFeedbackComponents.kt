package com.danzyyy.moneytracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.danzyyy.moneytracker.domain.AppPalette
import com.danzyyy.moneytracker.domain.ChartPoint
import com.danzyyy.moneytracker.domain.ThemePreference
import com.danzyyy.moneytracker.ui.screens.InteractiveCashflowChart
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.MoneyTrackerTheme

/**
 * Proteksi status bar edge-to-edge agar konten yang digulir ke atas tidak menimpa ikon status bar.
 */
@Composable
fun StatusBarScrim(
    modifier: Modifier = Modifier,
    color: Color = MoneyTheme.colors.headerBg
) {
    val density = LocalDensity.current
    val topPx = WindowInsets.statusBars.getTop(density)
    if (topPx <= 0) return
    val scrimHeight = with(density) { (topPx * 1.18f).toDp() }
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(scrimHeight)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        color.copy(alpha = 0.96f),
                        color.copy(alpha = 0.86f),
                        Color.Transparent
                    )
                )
            )
    )
}

/**
 * Dialog fallback saat izin notifikasi ditolak: menampilkan nama file, lokasi folder,
 * serta aksi "Buka" dan "Bagikan" yang identik dengan notifikasi channel Backup.
 */
@Composable
fun ExportSavedFallbackDialog(
    title: String,
    fileName: String,
    folderLocation: String,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = MoneyTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = c.surfaceLowest,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, c.outlineVariant, RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.surfaceLow)
                        .border(1.dp, c.outlineVariant, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = fileName,
                        style = MaterialTheme.typography.titleSmall,
                        color = c.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Lokasi: $folderLocation",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                HorizontalDivider(color = c.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecondaryActionButton(
                        text = "Buka",
                        onClick = onOpen,
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryActionButton(
                        text = "Bagikan",
                        onClick = onShare,
                        modifier = Modifier.weight(1f)
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tutup", color = c.onSurfaceVariant)
                }
            }
        }
    }
}

// ============================================================================
// COMPOSE PREVIEWS — FASE 1 (4 Tema x Terang/Gelap)
// ============================================================================

@Composable
private fun Phase1ComponentsPreviewContent(
    palette: AppPalette,
    themePreference: ThemePreference
) {
    val sampleSeries = listOf(
        ChartPoint("26", "26 Nov 2026", income = 0L, expense = 85_000L, dailyExpense = 85_000L, creditExpense = 0L),
        ChartPoint("27", "27 Nov 2026", income = 0L, expense = 120_000L, dailyExpense = 120_000L, creditExpense = 0L),
        ChartPoint("28", "28 Nov 2026", income = 15_000_000L, expense = 95_000L, dailyExpense = 95_000L, creditExpense = 0L),
        ChartPoint("29", "29 Nov 2026", income = 0L, expense = 210_000L, dailyExpense = 210_000L, creditExpense = 0L),
        ChartPoint("30", "30 Nov 2026", income = 0L, expense = 140_000L, dailyExpense = 140_000L, creditExpense = 0L),
        ChartPoint("1", "1 Des 2026", income = 0L, expense = 75_000L, dailyExpense = 75_000L, creditExpense = 0L),
        ChartPoint("2", "2 Des 2026", income = 0L, expense = 12_657_983L, dailyExpense = 100_000L, creditExpense = 12_557_983L)
    )
    MoneyTrackerTheme(palette = palette, themePreference = themePreference) {
        val c = MoneyTheme.colors
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.surfaceLowest)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            InteractiveCashflowChart(
                series = sampleSeries,
                selectedIndex = 6,
                useProportionalScale = true,
                masked = false,
                onSelectBar = {}
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.surfaceLow)
                    .border(1.dp, c.outlineVariant, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Backup tersimpan",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.onSurface
                    )
                    Text(
                        text = "backup-2026-12-02-0900.json · Penyimpanan Internal / Download",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryActionButton(text = "Buka", onClick = {}, modifier = Modifier.weight(1f))
                        PrimaryActionButton(text = "Bagikan", onClick = {}, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Preview(name = "Onyx Light", showBackground = true, widthDp = 390)
@Composable
private fun PreviewPhase1OnyxLight() = Phase1ComponentsPreviewContent(AppPalette.ONYX, ThemePreference.LIGHT)

@Preview(name = "Onyx Dark", showBackground = true, widthDp = 390)
@Composable
private fun PreviewPhase1OnyxDark() = Phase1ComponentsPreviewContent(AppPalette.ONYX, ThemePreference.DARK)

@Preview(name = "Zamrud Light", showBackground = true, widthDp = 390)
@Composable
private fun PreviewPhase1ZamrudLight() = Phase1ComponentsPreviewContent(AppPalette.ZAMRUD, ThemePreference.LIGHT)

@Preview(name = "Zamrud Dark", showBackground = true, widthDp = 390)
@Composable
private fun PreviewPhase1ZamrudDark() = Phase1ComponentsPreviewContent(AppPalette.ZAMRUD, ThemePreference.DARK)

@Preview(name = "Marun Light", showBackground = true, widthDp = 390)
@Composable
private fun PreviewPhase1MarunLight() = Phase1ComponentsPreviewContent(AppPalette.MARUN, ThemePreference.LIGHT)

@Preview(name = "Marun Dark", showBackground = true, widthDp = 390)
@Composable
private fun PreviewPhase1MarunDark() = Phase1ComponentsPreviewContent(AppPalette.MARUN, ThemePreference.DARK)

@Preview(name = "Kopi Light", showBackground = true, widthDp = 390)
@Composable
private fun PreviewPhase1KopiLight() = Phase1ComponentsPreviewContent(AppPalette.ESPRESSO, ThemePreference.LIGHT)

@Preview(name = "Kopi Dark", showBackground = true, widthDp = 390)
@Composable
private fun PreviewPhase1KopiDark() = Phase1ComponentsPreviewContent(AppPalette.ESPRESSO, ThemePreference.DARK)
