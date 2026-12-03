package com.danzyyy.moneytracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.tabular

private enum class ManualTopic(val label: String) {
    SEMUA("Semua Bab"),
    KAS("Kas & Transaksi"),
    KARTU("Kartu, PayLater & Hitung"),
    ANGGARAN("Periode & Anggaran"),
    DATA("WhatsApp, Backup & Fitur")
}

private enum class ManualDiagramKind {
    ACCOUNTS_OVERVIEW,
    TRANSFER_FLOW,
    CREDIT_CALC_EXAMPLE,
    ROLLOVER_CASES,
    PERIOD_VS_CARD_CYCLE,
    WHATSAPP_STATEMENT,
    BACKUP_FLOW,
    ANDROID_FEATURES
}

private data class ManualChapter(
    val number: String,
    val title: String,
    val topic: ManualTopic,
    val diagram: ManualDiagramKind,
    val functionDesc: String,
    val steps: List<String>,
    val workedExample: List<Pair<String, String>> = emptyList(),
    val tips: String
)

private val manualChapters = listOf(
    ManualChapter(
        number = "Bab 1",
        title = "Rekening, Dompet & Kategori (Nol Data Demo)",
        topic = ManualTopic.KAS,
        diagram = ManualDiagramKind.ACCOUNTS_OVERVIEW,
        functionDesc = "MoneyTracker dimulai bersih tanpa data contoh (Rp 0) agar seluruh rekening bank, dompet digital, kas tunai, dan kategori belanja Anda 100% sesuai kondisi nyata.",
        steps = listOf(
            "Buka tab Beranda atau Akun → Rekening & Dompet, lalu tekan + Rekening untuk menambahkan Bank, E-Wallet, atau Tunai beserta saldo awalnya.",
            "Gunakan dropdown rekening di kartu saldo Beranda untuk memantau saldo serta mutasi per dompet secara terpisah atau gabungan.",
            "Untuk menambah kategori dan pagu bulanan, buka Akun → Kategori & Anggaran, atau tekan Atur pada bagian Anggaran di Beranda."
        ),
        tips = "Ketuk rekening mana saja di Akun → Rekening & Dompet untuk mengubah nama, jenis, atau menyesuaikan saldo."
    ),
    ManualChapter(
        number = "Bab 2",
        title = "Transaksi Harian, Transfer & Anti Hitung Ganda",
        topic = ManualTopic.KAS,
        diagram = ManualDiagramKind.TRANSFER_FLOW,
        functionDesc = "Mencatat pemasukan, pengeluaran harian, pembayaran kartu, dan transfer antar rekening secara terpisah agar laporan tidak pernah menghitung ganda.",
        steps = listOf(
            "Gunakan tombol + Catat Cepat (kanan bawah) dari tab mana saja, atau tombol Catat Keluar / Catat Masuk di Beranda.",
            "Pengeluaran harian dan pembayaran cicilan kartu dipisahkan otomatis di Beranda maupun grafik stacked tab Analisis.",
            "Transfer antar rekening sendiri tidak dihitung sebagai pengeluaran ataupun pemasukan sehingga arus kas tetap akurat.",
            "Di tab Riwayat, gunakan 3 dropdown filter (Jenis, Rekening, Kategori), geser kanan untuk ubah, atau geser kiri / tekan lama untuk hapus (selalu dengan konfirmasi)."
        ),
        tips = "Seluruh formulir input terlindungi dari geser tak sengaja (anti-swipe dismiss) agar isian tidak hilang di tengah jalan."
    ),
    ManualChapter(
        number = "Bab 3",
        title = "Cara Hitung Kartu Kredit, PayLater & Cicilan",
        topic = ManualTopic.KARTU,
        diagram = ManualDiagramKind.CREDIT_CALC_EXAMPLE,
        functionDesc = "Perhitungan MoneyTracker mengikuti mekanisme lembar penagihan kartu kredit bank Indonesia: limit terblokir sebesar sisa pokok cicilan + tagihan belum dibayar, dan langsung pulih saat tagihan dibayar.",
        steps = listOf(
            "Tambah kartu di tab Cicilan → + Kartu / PayLater: isi Limit Kredit, Tanggal Cetak (mis. 15 untuk rentang 16 bln lalu – 15 bln ini), Jatuh Tempo (+Hari setelah cetak, mis. +17 hari = tgl 2 bln berikutnya), dan Biaya E-Statement (mis. Rp 5.000).",
            "Saat tambah item baru: pilih jenis (Cicilan Barang, Pinjaman Tunai, atau Belanja / Tagihan 1x), lalu pilih Tanggal Beli/Pencairan agar sistem otomatis menempatkannya ke tagihan bulan yang sesuai aturan cut-off kartu.",
            "Pada Pinjaman Tunai, kalkulator 2 arah memudahkan Anda mengisi Bunga %/bln ATAU langsung ketik Cicilan/bln (mis. Rp 2.000.000 · 6 bln · Rp 412.365/bln → bunga 3,95%/bln terhitung otomatis).",
            "Pada mode \"Sudah berjalan\", pilih Periode Tagihan referensi, isi ke-N dari total tenor, lalu pilih status periode tersebut (Belum dibayar atau Sudah lunas). Ketuk baris cicilan kapan saja untuk melihat Detail Cicilan lengkap & jadwal per bulannya.",
            "Di Beranda, Anda bisa mengatur maksimal 2 kartu favorit (tombol Atur Kartu) dalam ukuran compact. Ketuk kartu untuk melihat ringkasan & daftar itemnya."
        ),
        workedExample = listOf(
            "Limit Kartu (Cut-off tgl 15)" to "Rp 17.010.000",
            "Pinjaman Tunai: Rp 2.000.000 · 6 bln (3,95%/bln)" to "Rp 412.365 / bln",
            "Cicilan Barang: 18 Okt (≤ tgl 15→Nov), 21 Okt (ke-5/12)" to "Rp 270.417 / bln",
            "Transaksi 16 Nov (> tgl 15)" to "Masuk Tagihan Des",
            "Tagihan 1x (Belanja Toko)" to "Rp 269.108 (1x)",
            "Biaya E-Statement / Materai" to "Rp 5.000",
            "Limit Terpakai = Sisa Pokok Belum Lunas + Tagihan Siklus" to "Terblokir s/d bayar",
            "Setelah Tagihan Dibayar Lunas" to "Limit langsung pulih"
        ),
        tips = "Jika kartu sudah punya saldo kurang bayar atau lebih bayar sebelum pakai aplikasi, isi sekali di Saldo Awal Kartu (positif = kurang bayar, negatif = lebih bayar)."
    ),
    ManualChapter(
        number = "Bab 4",
        title = "Pembayaran Per Kartu, Tagihan Listrik/Air & Rollover",
        topic = ManualTopic.KARTU,
        diagram = ManualDiagramKind.ROLLOVER_CASES,
        functionDesc = "Pembayaran tagihan kartu dilakukan terpisah per jenis Kartu/PayLater. Tagihan rutin bulanan dengan nominal berubah (listrik/air) juga dapat dibayar lewat rekening kas ataupun kartu kredit.",
        steps = listOf(
            "Bayar Kartu / PayLater: pilih kartu di tab Cicilan lalu tekan Bayar Kartu, pilih rekening kas sumber dana, dan bayar sesuai nominal.",
            "Tagihan Rutin via Kartu (Token Listrik, Air, dll): di Beranda/Akun → Tagihan Rutin, atur sumber pembayar ke Kartu/PayLater. Saat menekan Bayar, ubah nominal sesuai pemakaian bulan itu — transaksi otomatis masuk ke tagihan kartu sesuai cut-off tanpa memotong kas dua kali.",
            "Bayar Pas: tagihan kartu berstatus Lunas dan limit langsung pulih sebesar tagihan yang dilunasi.",
            "Bayar Lebih / Kurang: selisih lebih otomatis menjadi saldo kredit (pengurang tagihan bulan depan), sedangkan kurang bayar otomatis ditambahkan ke tagihan bulan berikutnya."
        ),
        tips = "Setiap pembayaran kartu otomatis tercatat di Riwayat (filter Bayar Cicilan) dengan ikon khusus kartu agar mudah dibedakan dari belanja harian."
    ),
    ManualChapter(
        number = "Bab 5",
        title = "Periode Anggaran (Gajian) vs Siklus Tagihan Kartu",
        topic = ManualTopic.ANGGARAN,
        diagram = ManualDiagramKind.PERIOD_VS_CARD_CYCLE,
        functionDesc = "MoneyTracker memisahkan dua kalender yang memang berbeda di dunia nyata agar tab Beranda, Riwayat, Analisis, dan Cicilan selalu konsisten.",
        steps = listOf(
            "Periode Anggaran (Beranda, Riwayat, Analisis): mengikuti Tanggal Mulai Siklus Gajian (mis. tgl 28 → 28 Nov – 27 Des). Atur di Akun → Pengaturan Periode.",
            "Siklus Tagihan Kartu (Tab Cicilan): mengikuti Tanggal Cetak & Jatuh Tempo masing-masing kartu kredit / PayLater.",
            "Tetapkan pagu per kategori di Analisis atau Akun untuk melihat jatah aman belanja per hari di Beranda."
        ),
        tips = "Semua tab memakai sumber tanggal tunggal (PeriodResolver) sehingga default selalu membuka periode yang memuat hari ini."
    ),
    ManualChapter(
        number = "Bab 6",
        title = "Tagihan Per Orang, PDF/Foto Ala Bank & Kirim WhatsApp",
        topic = ManualTopic.DATA,
        diagram = ManualDiagramKind.WHATSAPP_STATEMENT,
        functionDesc = "Pisahkan cicilan pribadi ('Saya') dan titipan keluarga/teman, cetak Lembar Penagihan resmi bergaya bank (PDF & Foto), lalu kirim langsung ke kontak WhatsApp mereka.",
        steps = listOf(
            "Simpan nomor HP/WhatsApp di Cicilan → Daftar Orang & Kontak Tagihan (atau langsung saat mengisi cicilan).",
            "Filter penanggung jawab lewat dropdown di tab Cicilan untuk melihat total bulan ini & sisa kewajiban orang tersebut.",
            "Tekan tombol WhatsApp untuk langsung membuka chat kontak yang bersangkutan, atau tekan PDF / Foto untuk mengekspor Lembar Penagihan resmi dan mengirim fotonya langsung ke WhatsApp mereka."
        ),
        tips = "Nomor HP berawalan 08xx otomatis diubah ke format internasional 628xx sehingga langsung membuka ruang chat WhatsApp tanpa perlu menyimpan ulang."
    ),
    ManualChapter(
        number = "Bab 7",
        title = "Backup JSON Anti-Crash, Auto-Backup & Keamanan",
        topic = ManualTopic.DATA,
        diagram = ManualDiagramKind.BACKUP_FLOW,
        functionDesc = "Seluruh data keuangan disimpan 100% di penyimpanan lokal HP tanpa server pihak ketiga, lengkap dengan Backup JSON via Storage Access Framework dan Kunci Biometrik.",
        steps = listOf(
            "Buka Akun → Data & Backup untuk menyimpan file backup-YYYY-MM-DD-HHmm.json atau ekspor laporan transaksi (.csv).",
            "Aktifkan Auto-Backup Mingguan agar salinan JSON dibuat otomatis setiap 7 hari di penyimpanan perangkat.",
            "Aktifkan Kunci Biometrik / PIN Perangkat di Akun → Keamanan agar aplikasi otomatis terkunci saat ditinggalkan."
        ),
        tips = "Fitur Kosongkan Seluruh Data dilindungi konfirmasi 2 langkah (tawaran backup dulu + ketik HAPUS) sehingga data tidak bisa terhapus tanpa sengaja."
    ),
    ManualChapter(
        number = "Bab 8",
        title = "Widget Layar Utama, Pintasan & Pengingat Jatuh Tempo",
        topic = ManualTopic.DATA,
        diagram = ManualDiagramKind.ANDROID_FEATURES,
        functionDesc = "Memanfaatkan fitur bawaan Android agar pencatatan makin cepat dan jatuh tempo kartu kredit tidak pernah terlewat.",
        steps = listOf(
            "App Shortcuts: tekan lama ikon MoneyTracker di layar utama HP untuk akses instan Catat Keluar, Catat Masuk, atau Bayar Tagihan.",
            "Widget Layar Utama: tambahkan widget \"Tagihan terdekat\" (Jetpack Glance) di homescreen HP Anda untuk memantau hitung mundur jatuh tempo.",
            "Notifikasi Pengingat: aktifkan di Akun → Notifikasi untuk pengingat otomatis H-7, H-3, H-1, dan Hari H lengkap dengan tombol langsung Tandai Lunas dan Tunda 4 jam."
        ),
        tips = "Cek rilis terbaru kapan saja di Akun → Tentang → Cek Update. Pemasangan pembaruan mempertahankan seluruh data lokal Anda."
    )
)

@Composable
internal fun ManualBookSheet(
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    var selectedTopic by remember { mutableStateOf(ManualTopic.SEMUA) }

    SheetHeader(
        title = "Buku Panduan MoneyTracker",
        subtitle = "Panduan visual lengkap, contoh hitung kartu kredit & fitur",
        onClose = onClose
    )

    val topicOptions = remember {
        ManualTopic.entries.map { DropdownOption(it, it.label) }
    }
    FilterDropdownButton(
        selectedValue = selectedTopic,
        options = topicOptions,
        onSelect = { selectedTopic = it },
        isFiltered = selectedTopic != ManualTopic.SEMUA,
        placeholder = "Pilih Topik Panduan",
        sheetTitle = "Pilih Bab Panduan",
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(12.dp))

    val filtered = remember(selectedTopic) {
        if (selectedTopic == ManualTopic.SEMUA) manualChapters
        else manualChapters.filter { it.topic == selectedTopic }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        filtered.forEach { chapter ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MoneyRadius.lgShape)
                    .background(c.surfaceLow)
                    .border(1.dp, c.outlineVariant, MoneyRadius.lgShape)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(c.primaryContainer)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = chapter.number,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = c.onPrimaryContainer
                        )
                    }
                    Text(
                        text = chapter.topic.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant
                    )
                }

                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )

                // Ilustrasi Visual Skematik Per Bab
                ManualChapterIllustration(kind = chapter.diagram)

                Text(
                    text = chapter.functionDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurface
                )

                if (chapter.workedExample.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MoneyRadius.mdShape)
                            .background(c.surfaceLowest)
                            .border(1.dp, c.primary.copy(alpha = 0.35f), MoneyRadius.mdShape)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Contoh Perhitungan Kartu Kredit (Nyata)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = c.primary
                        )
                        HorizontalDivider(color = c.outlineVariant)
                        chapter.workedExample.forEachIndexed { idx, (label, amount) ->
                            val isHighlight = idx == 4 || idx == 7 || idx == 8
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isHighlight) c.onSurface else c.onSurfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                )
                                Text(
                                    text = amount,
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.SemiBold,
                                    color = when (idx) {
                                        4 -> c.warning
                                        8 -> c.positive
                                        else -> c.onSurface
                                    }
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = c.outlineVariant)

                Text(
                    text = "Langkah Penggunaan:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    chapter.steps.forEachIndexed { idx, step ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(c.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = c.onPrimaryContainer
                                )
                            }
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MoneyRadius.smShape)
                        .background(c.surfaceLowest)
                        .border(1.dp, c.outlineVariant, MoneyRadius.smShape)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Catatan Penting",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = c.primary
                    )
                    Text(
                        text = chapter.tips,
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Ilustrasi diagram vektor interaktif (crisp di semua layar & tema Terang/Gelap).
 */
@Composable
private fun ManualChapterIllustration(kind: ManualDiagramKind) {
    val c = MoneyTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MoneyRadius.mdShape)
            .background(c.surfaceLowest)
            .border(1.dp, c.outlineVariant, MoneyRadius.mdShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (kind) {
            ManualDiagramKind.ACCOUNTS_OVERVIEW -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiagramMiniTile("Bank", "Tabungan", AppIcons.Bank, c.primary, Modifier.weight(1f))
                    DiagramMiniTile("E-Wallet", "Dompet", AppIcons.EWallet, c.positive, Modifier.weight(1f))
                    DiagramMiniTile("Tunai", "Kas Fisik", AppIcons.Cash, c.warning, Modifier.weight(1f))
                }
                DiagramBannerLine("Total Saldo Kas = Gabungan Bank + E-Wallet + Tunai (Dimulai Rp 0)", c.primaryContainer, c.onPrimaryContainer)
            }
            ManualDiagramKind.TRANSFER_FLOW -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DiagramMiniTile("Belanja Harian", "Masuk Grafik Harian", AppIcons.ExpenseOut, c.negative, Modifier.weight(1f))
                    DiagramMiniTile("Bayar Kartu", "Masuk Grafik Cicilan", AppIcons.CreditCard, c.warning, Modifier.weight(1f))
                }
                DiagramBannerLine("Transfer Bank A → Dompet B : Netral (Tidak dihitung Pengeluaran)", c.surfaceLow, c.onSurfaceVariant)
            }
            ManualDiagramKind.CREDIT_CALC_EXAMPLE -> {
                // Visual Bar Limit Terpakai vs Sisa Limit
                Text(
                    text = "Simulasi Pemakaian Limit Rp 17.000.000",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(c.surfaceContainer)
                ) {
                    Box(modifier = Modifier.weight(0.19f).height(14.dp).background(c.primary))
                    Box(modifier = Modifier.weight(0.05f).height(14.dp).background(c.warning))
                    Box(modifier = Modifier.weight(0.76f).height(14.dp).background(c.positive.copy(alpha = 0.25f)))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendPill("Sisa Pokok 3,25jt", c.primary)
                    LegendPill("Tagihan 755rb", c.warning)
                    LegendPill("Sisa Limit 12,99jt", c.positive)
                }
                DiagramBannerLine("Tgl Cetak 15  ────(+17 hari)────▶  Jatuh Tempo Tgl 2 Bulan Depan", c.primaryContainer, c.onPrimaryContainer)
            }
            ManualDiagramKind.ROLLOVER_CASES -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DiagramStatusCard("Bayar Pas", "Tagihan Rp 0\nStatus Lunas", c.incomeContainer, c.onIncomeContainer, Modifier.weight(1f))
                    DiagramStatusCard("Kurang Bayar", "Sisa ikut\nbulan depan", c.warningContainer, c.onWarningContainer, Modifier.weight(1f))
                    DiagramStatusCard("Lebih Bayar", "Jadi kredit\npengurang", c.primaryContainer, c.onPrimaryContainer, Modifier.weight(1f))
                }
            }
            ManualDiagramKind.PERIOD_VS_CARD_CYCLE -> {
                DiagramBannerLine("Periode Anggaran (Gajian)  :  28 Nov ──────▶ 27 Des (Beranda, Riwayat, Analisis)", c.primaryContainer, c.onPrimaryContainer)
                DiagramBannerLine("Siklus Kartu Kredit        :  Cetak Tgl 15 ─▶ Tempo Tgl 2 (Tab Cicilan)", c.surfaceLow, c.onSurface)
            }
            ManualDiagramKind.WHATSAPP_STATEMENT -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DiagramMiniTile("Filter Orang", "Pilih Nama", AppIcons.People, c.primary, Modifier.weight(1f))
                    DiagramMiniTile("Lembar Bank", "PDF & Foto", AppIcons.ExportPdf, c.onSurface, Modifier.weight(1f))
                    DiagramMiniTile("WhatsApp", "Chat Langsung", AppIcons.Share, c.positive, Modifier.weight(1f))
                }
            }
            ManualDiagramKind.BACKUP_FLOW -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiagramMiniTile("Room Lokal", "100% Offline", AppIcons.EWallet, c.primary, Modifier.weight(1f))
                    DiagramMiniTile("SAF JSON", "Auto 7 Hari", AppIcons.Backup, c.positive, Modifier.weight(1f))
                    DiagramMiniTile("Biometrik", "Sidik Jari/PIN", AppIcons.Check, c.warning, Modifier.weight(1f))
                }
            }
            ManualDiagramKind.ANDROID_FEATURES -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiagramMiniTile("Widget Glance", "Tagihan Dekat", AppIcons.DueDate, c.primary, Modifier.weight(1f))
                    DiagramMiniTile("Shortcuts", "Tahan Ikon", AppIcons.PayLater, c.warning, Modifier.weight(1f))
                    DiagramMiniTile("Pengingat", "H-7/H-3/H-1", AppIcons.Bell, c.positive, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DiagramMiniTile(
    title: String,
    subtitle: String,
    iconRes: Int,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val c = MoneyTheme.colors
    Column(
        modifier = modifier
            .clip(MoneyRadius.smShape)
            .background(c.surfaceLow)
            .border(1.dp, c.outlineVariant, MoneyRadius.smShape)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AppIcon(resId = iconRes, tint = tint, modifier = Modifier.size(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = c.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = c.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DiagramStatusCard(
    title: String,
    body: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(MoneyRadius.smShape)
            .background(bg)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = fg, maxLines = 1)
        Text(text = body, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.9f))
    }
}

@Composable
private fun DiagramBannerLine(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MoneyRadius.smShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.tabular(),
            fontWeight = FontWeight.SemiBold,
            color = fg
        )
    }
}

@Composable
private fun LegendPill(label: String, dotColor: Color) {
    val c = MoneyTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(dotColor))
        Text(text = label, style = MaterialTheme.typography.labelSmall.tabular(), color = c.onSurfaceVariant)
    }
}
