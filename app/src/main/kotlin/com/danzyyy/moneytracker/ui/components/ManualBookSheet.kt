package com.danzyyy.moneytracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.ui.theme.MoneyTheme

private enum class ManualTopic(val label: String) {
    SEMUA("Semua Bab"),
    KAS("Kas & Transaksi"),
    KARTU("Kartu, PayLater & Loan"),
    ANGGARAN("Anggaran & Hutang"),
    DATA("Backup & Update")
}

private data class ManualChapter(
    val number: String,
    val title: String,
    val topic: ManualTopic,
    val functionDesc: String,
    val steps: List<String>,
    val tips: String
)

private val manualChapters = listOf(
    ManualChapter(
        number = "Bab 1",
        title = "Rekening, Dompet & Kategori (Nol Data Demo)",
        topic = ManualTopic.KAS,
        functionDesc = "MoneyTracker dimulai tanpa data contoh (Rp 0) agar seluruh rekening bank, dompet digital, kas tunai, dan kategori belanja Anda 100% sesuai kondisi nyata.",
        steps = listOf(
            "Buka tab Beranda atau Akun, lalu tekan + Rekening untuk menambahkan Bank, E-Wallet, atau Tunai beserta saldo awalnya.",
            "Ketuk tab rekening di bagian atas Beranda untuk melihat saldo serta mutasi per dompet secara terpisah, atau pilih Semua Kas.",
            "Untuk menambah kategori pemasukan/pengeluaran, buka Akun -> Kategori & Pagu Anggaran -> + Kategori Baru, ketik nama kategori secara manual, isi batas pagu bulanan bila perlu, lalu pilih ikonnya."
        ),
        tips = "Ketuk kartu rekening mana saja di tab Akun untuk memperbarui nama, jenis, atau koreksi saldo."
    ),
    ManualChapter(
        number = "Bab 2",
        title = "Pencatatan Transaksi & Transfer Antar Rekening",
        topic = ManualTopic.KAS,
        functionDesc = "Mencatat setiap pengeluaran, pemasukan, maupun pemindahan saldo antar rekening Anda dengan saldo yang selalu tersinkronisasi otomatis.",
        steps = listOf(
            "Dari Beranda, tekan Catat Keluar atau Catat Masuk di panel atas, lalu isi nominal (otomatis bertitik pemisah ribuan), judul transaksi, kategori, rekening, dan tanggalnya.",
            "Untuk memindahkan dana antar rekening milik sendiri (misal tarik tunai atau top-up e-wallet), gunakan menu Transfer di kisi aksi cepat Beranda.",
            "Ketuk baris mutasi di Beranda atau Riwayat untuk melihat detail, mengubah data, atau menghapusnya. Saat menghapus transaksi reguler, Anda dapat menekan Urungkan pada notifikasi overlay."
        ),
        tips = "Transfer antar rekening tidak dihitung sebagai pengeluaran ataupun pemasukan bulanan sehingga laporan arus kas tetap akurat."
    ),
    ManualChapter(
        number = "Bab 3",
        title = "Kartu Kredit, PayLater, Cicilan Barang & Loan on App",
        topic = ManualTopic.KARTU,
        functionDesc = "Mengelola berbagai kartu kredit dan akun PayLater kustom, menggabungkan semua cicilan aktif dalam satu tagihan bulanan per kartu, serta mencatat penarikan dana Loan on App.",
        steps = listOf(
            "Masuk ke tab Cicilan, lalu tekan + Kartu / PayLater. Pilih jenisnya, ketik nama kartu/PayLater manual, isi limit kredit, tanggal cetak tagihan (1–28), selisih hari jatuh tempo setelah tagihan muncul, dan biaya bulanan/materai kustom (misal 5.000 untuk Kartu Kredit).",
            "Tekan satu tombol + Tambah Cicilan (atau + Cicilan di tiap kartu), lalu pilih Cicilan Barang atau Loan on App. Isi nama barang/keperluan, penanggung jawab opsional (kosongkan jika pribadi, atau ketik nama orang tua/keluarga), harga pokok, tenor (1–120 bulan), bunga per bulan (%), dan biaya admin.",
            "Untuk Loan on App, Anda dapat memilih rekening bank/e-wallet tujuan pencairan sehingga saldo rekening otomatis bertambah setelah dipotong biaya admin (bila memilih mode Potong Pencairan).",
            "Ketuk kartu kredit atau PayLater mana saja (di Beranda atau Cicilan) untuk membuka Detail Kartu 4 tab: Tagihan (rincian bulan ini + perkiraan bulan depan), Berjalan (progres & sisa cicilan), Lunas (riwayat cicilan selesai), dan Bayar (histori pembayaran). Tekan baris cicilan untuk merevisi, atau ketuk ikon hapus dan gunakan Urungkan jika salah hapus."
        ),
        tips = "Ketuk tombol pemilih bulan di sudut kanan atas tab Cicilan, Riwayat, atau Analisis untuk langsung memilih Tahun, Bulan, dan Hari tanpa harus menggeser panah."
    ),
    ManualChapter(
        number = "Bab 4",
        title = "Pembayaran Tagihan Kartu & Rollover Lebih/Kurang Bayar",
        topic = ManualTopic.KARTU,
        functionDesc = "Membayar tagihan bulanan per kartu kredit atau PayLater langsung dari rekening kas Anda sekaligus memantau histori bayar dan rollover saldo.",
        steps = listOf(
            "Tekan tombol Bayar pada kartu di tab Beranda, Cicilan, atau langsung di dalam Detail Kartu.",
            "Pilih rekening bank/dompet sumber dana pembayaran, lalu ketik nominal yang dibayarkan.",
            "Jika Anda membayar lebih besar dari tagihan bulan ini, selisih kelebihannya otomatis menjadi pengurang tagihan pada bulan berikutnya.",
            "Jika Anda membayar kurang dari tagihan bulan ini, sisa kekurangan otomatis ditambahkan ke tagihan bulan berikutnya. Seluruh histori pembayaran tersimpan di tab Bayar pada Detail Kartu."
        ),
        tips = "Setiap pembayaran kartu tercatat sebagai transaksi pengeluaran kategori Cicilan agar terhitung di Analisis dan tab Riwayat filter Cicilan."
    ),
    ManualChapter(
        number = "Bab 5",
        title = "Siklus Gajian, Pagu Anggaran & Analisis Komposisi",
        topic = ManualTopic.ANGGARAN,
        functionDesc = "Menyesuaikan laporan keuangan berdasarkan tanggal gajian, mengawasi batas pengeluaran kategori, dan memisahkan porsi belanja harian terhadap cicilan.",
        steps = listOf(
            "Atur tanggal awal siklus bulanan (1–28) di Akun -> Tanggal Mulai Siklus Bulanan agar awal perhitungan periode sesuai tanggal gajian Anda.",
            "Tetapkan batas pagu pada tiap kategori pengeluaran untuk menampilkan batas aman belanja harian (Jatah/hr) di Beranda serta progress pemakaian.",
            "Buka tab Analisis untuk melihat Arus Kas Bersih, Total Bayar Cicilan, Sisa Anggaran, grafik batang (mode 7 Hari atau 6 Siklus), serta Komposisi Pengeluaran Harian vs Cicilan."
        ),
        tips = "Ketuk batang mana saja pada Grafik Arus Kas untuk memeriksa ringkasan masuk dan keluar pada hari atau siklus tersebut."
    ),
    ManualChapter(
        number = "Bab 6",
        title = "Target Tabungan, Tagihan Rutin & Hutang Bertahap",
        topic = ManualTopic.ANGGARAN,
        functionDesc = "Membantu menyisihkan dana untuk tujuan khusus, memantau tagihan berulang (listrik/internet), serta mencatat cicilan hutang maupun piutang.",
        steps = listOf(
            "Target Tabungan (Tab Akun): buat target dengan nominal tujuan, lalu tekan + Isi untuk menyisihkan dana dari rekening (otomatis mengurangi saldo rekening).",
            "Tagihan Bulanan Rutin (Menu Tagihan di Beranda/Cicilan atau ikon lonceng): daftarkan tagihan rutin beserta jatuh temponya, lalu tekan Bayar saat melunasi. Gunakan Reset Siklus pada pergantian bulan.",
            "Hutang & Piutang Pribadi (Tab Cicilan): catat pinjaman beserta tanggal jatuh tempo, tekan Cicil untuk mencatat pembayaran sebagian bertahap, atau Tandai Lunas jika selesai."
        ),
        tips = "Ikon lonceng di sudut kanan atas Beranda selalu menampilkan daftar lengkap tagihan rutin sekaligus tagihan kartu yang belum lunas."
    ),
    ManualChapter(
        number = "Bab 7",
        title = "Backup/Restore JSON, Ekspor CSV & Kunci Biometrik",
        topic = ManualTopic.DATA,
        functionDesc = "Menjaga keamanan data keuangan lokal Anda saat berganti perangkat serta melindungi akses aplikasi dengan sidik jari/PIN perangkat.",
        steps = listOf(
            "Backup & Restore: buka Akun -> Backup & Pulihkan Data (.json). Pilih Simpan File Backup untuk mengekspor seluruh 9 tabel database beserta preferensi, atau Pulihkan dari File untuk mengimpornya kembali.",
            "Ekspor CSV: buka dari menu Riwayat tombol CSV atau Akun -> Ekspor Laporan Transaksi (.csv) untuk memilih ekspor siklus aktif saja atau seluruh riwayat.",
            "Kunci Biometrik: aktifkan sakelar Kunci Biometrik / PIN Perangkat di tab Akun agar aplikasi otomatis terkunci setiap kali Anda meninggalkan aplikasi."
        ),
        tips = "Simpan file backup .json secara berkala ke Google Drive pribadi atau penyimpanan komputer sebelum mereset ponsel."
    ),
    ManualChapter(
        number = "Bab 8",
        title = "Pengaturan Pembaruan Otomatis & Unduh Versi Terbaru",
        topic = ManualTopic.DATA,
        functionDesc = "Memeriksa rilis resmi MoneyTracker secara otomatis dari GitHub Releases dan mengunduh pembaruan APK terbaru langsung dari dalam aplikasi.",
        steps = listOf(
            "Buka tab Akun, lalu gulir ke bagian Pembaruan Aplikasi.",
            "Aktifkan sakelar Cek Pembaruan Otomatis agar aplikasi mengecek versi terbaru di latar belakang setiap kali dibuka.",
            "Aktifkan sakelar Unduh Otomatis Saat Ada Versi Baru jika Anda ingin file APK versi baru langsung terunduh otomatis ketika ditemukan.",
            "Setelah unduhan selesai, notifikasi overlay akan menampilkan tombol Pasang. Saat pemasangan pertama kali, setujui izin Android 'Izinkan dari sumber ini' (Install unknown apps) untuk MoneyTracker."
        ),
        tips = "Anda juga dapat menekan tombol Cek Pembaruan Sekarang kapan saja untuk memeriksa rilis terbaru secara manual."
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
        subtitle = "Penjelasan lengkap seluruh fitur, cara penggunaan, dan aturan hitung",
        onClose = onClose
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ManualTopic.entries.forEach { topic ->
            SelectableChip(
                label = topic.label,
                selected = selectedTopic == topic,
                onClick = { selectedTopic = topic }
            )
        }
    }

    Spacer(Modifier.height(12.dp))

    val filtered = remember(selectedTopic) {
        if (selectedTopic == ManualTopic.SEMUA) manualChapters
        else manualChapters.filter { it.topic == selectedTopic }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        filtered.forEach { chapter ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .background(c.surfaceLow)
                    .border(1.dp, c.outlineVariant, RoundedCornerShape(13.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = chapter.number,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.primary
                    )
                    Text(
                        text = chapter.topic.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceVariant
                    )
                }

                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.onSurface
                )

                Text(
                    text = chapter.functionDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurface
                )

                HorizontalDivider(color = c.outlineVariant)

                Text(
                    text = "Cara Penggunaan:",
                    style = MaterialTheme.typography.titleSmall,
                    color = c.onSurface
                )

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    chapter.steps.forEachIndexed { idx, step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${idx + 1}.",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = c.primary
                            )
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurface
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(c.surfaceLowest)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Catatan: ${chapter.tips}",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceVariant
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    PrimaryActionButton(
        text = "Tutup Buku Panduan",
        onClick = onClose,
        modifier = Modifier.fillMaxWidth()
    )
}
