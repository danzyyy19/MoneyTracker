# MoneyTracker

Aplikasi manajemen keuangan pribadi lengkap untuk Android berbasis **Kotlin** dan **Jetpack Compose** dengan tata letak perbankan padat (*full-bleed*), **100% offline-first**, **tanpa iklan/pelacak**, dan **tanpa data demo bawaan**. Mencakup pengelolaan Kas & Bank, Pagu Anggaran, **Kartu Kredit**, **PayLater**, **Cicilan Barang Marketplace**, **Loan on App**, konsolidasi tagihan bulanan per kartu, *rollover* otomatis lebih/kurang bayar, serta Backup & Restore JSON lokal.

[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-16181A?style=flat-square)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.10-561824?style=flat-square)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.02-0E4434?style=flat-square)](https://developer.android.com/compose)
[![License: MIT](https://img.shields.io/badge/Lisensi-MIT-B67806?style=flat-square)](./LICENSE)
[![Release](https://img.shields.io/github/v/release/danzyyy19/MoneyTracker?style=flat-square&label=Rilis%20APK)](https://github.com/danzyyy19/MoneyTracker/releases/latest)

---

## Unduh Aplikasi

Unduh berkas installer Android (`.apk` release bertanda tangan) langsung dari halaman [**GitHub Releases**](https://github.com/danzyyy19/MoneyTracker/releases/latest).

- **Versi Terbaru**: `v2.0.0` (`versionCode = 4`)
- **Minimum Android**: Android 8.0 Oreo (API 26)
- **Target SDK**: Android 15 (API 35)
- **Penyimpanan**: Lokal di perangkat menggunakan SQLite (**Room 2.7.0**, skema v3 dengan migrasi otomatis) dan **DataStore Preferences** (tidak memerlukan koneksi internet).

---

## Tangkapan Layar

| Tampilan Awal (Kosong, Tanpa Data Demo) | Beranda Utama & Ringkasan Kas | Cicilan Kartu Kredit, PayLater & Loan |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01-beranda-awal.png" width="240" alt="Tampilan Awal MoneyTracker"/> | <img src="docs/screenshots/02-beranda-ringkasan.png" width="240" alt="Beranda Utama MoneyTracker"/> | <img src="docs/screenshots/03-cicilan-kartu.png" width="240" alt="Cicilan Kartu Kredit dan PayLater"/> |

| Riwayat Mutasi & Filter Cicilan | Analisis Arus Kas & Komposisi | Akun, Target & Backup JSON | Tema Gelap (`Kopi`) |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/04-riwayat-mutasi.png" width="200" alt="Riwayat Mutasi MoneyTracker"/> | <img src="docs/screenshots/05-analisis-anggaran.png" width="200" alt="Analisis dan Anggaran MoneyTracker"/> | <img src="docs/screenshots/06-akun-kustomisasi.png" width="200" alt="Akun dan Kustomisasi MoneyTracker"/> | <img src="docs/screenshots/07-tema-kopi-gelap.png" width="200" alt="Tema Gelap Kopi MoneyTracker"/> |

---

## Fitur Lengkap

### 1. Kartu Kredit, PayLater, Cicilan Marketplace & Loan on App
- **Kustomisasi Kartu Kredit & PayLater**: Tambahkan kartu kredit atau akun PayLater apa pun (misalnya *Tokopedia Card*, *BCA Card*, *Mandiri*, *SPayLater*, *GoPayLater*, *Kredivo*, atau nama kustom) lengkap dengan **limit kredit**, **tanggal cetak tagihan (`1–28`)**, **jatuh tempo kustom (`+N hari` setelah tagihan terbit)**, serta **biaya bulanan/materai kustom** (default `Rp 5.000` pada Kartu Kredit saat terdapat tagihan aktif, nominal & label biaya dapat diubah bebas).
- **Konsolidasi Tagihan per Kartu / per PayLater**: Bila Anda memiliki banyak cicilan barang sekaligus (misalnya 10 barang dicicil di *Tokopedia Card* atau *SPayLater*), seluruh cicilan aktif otomatis **digabung menjadi satu tagihan bulanan** per kartu/PayLater.
- **Cicilan Barang & Loan on App**:
  - **Cicilan Barang**: Catat pembelian barang cicilan di marketplace/toko dengan pokok harga, **tenor bulan kustom (`1–120` bulan)**, **bunga per bulan kustom (`%`)**, serta **biaya admin kustom** (`Tagihan Ke-1`, `Bagi per Bulan`, atau `Potong Pencairan`).
  - **Loan on App**: Pencairan dana tunai dari limit kartu kredit langsung ke rekening Bank/E-Wallet pilihan Anda (otomatis menambah saldo rekening dan mencatat mutasi pencairan).
- **Rollover Otomatis Lebih Bayar & Kurang Bayar**:
  - **Bayar Lebih (*Overpayment*)**: Kelebihan pembayaran otomatis menjadi saldo kredit pengurang tagihan pada bulan berikutnya.
  - **Bayar Kurang (*Underpayment*)**: Sisa kekurangan tagihan otomatis digulirkan ke tagihan bulan berikutnya.
- **Tercatat sebagai Pengeluaran Cicilan**: Setiap pembayaran tagihan kartu/PayLater otomatis memotong saldo rekening sumber dan tercatat sebagai pengeluaran kategori **Cicilan** di Beranda, Riwayat, serta Analisis Komposisi Pengeluaran.

### 2. Nol Data Demo & Kustomisasi Penuh
- Aplikasi dimulai dalam kondisi bersih (`Rp 0`, `0` rekening, `0` kategori, `0` kartu, `0` transaksi) tanpa data contoh bawaan.
- Tambahkan bank, e-wallet, atau kas tunai kustom lengkap dengan nama, singkatan tab, keterangan, jenis (`Bank`, `E-Wallet`, `Tunai`), serta saldo.

### 3. Pencatatan Mutasi, Transfer & Riwayat Lengkap
- **Pengeluaran & Pemasukan**: Input cepat beserta tanggal kalender, kategori berikon vektor `Canvas`, catatan, serta fitur **Urungkan (Undo)** saat menghapus mutasi.
- **Transfer Antar Rekening**: Pindah saldo antar rekening/dompet secara atomik tanpa mengacaukan perhitungan pemasukan/pengeluaran.
- **Filter Multi-Dimensi**: Filter berdasarkan jenis (`Semua`, `Keluar`, `Masuk`, `Cicilan`, `Transfer`), per rekening, per kategori, dan pencarian teks instan.

### 4. Analisis Arus Kas, Komposisi Cicilan & Pagu Anggaran
- **3 Metrik Utama Siklus**: *Arus Kas Bersih*, *Total Pembayaran Cicilan*, dan *Sisa Pagu Anggaran*.
- **Komposisi Pengeluaran**: Memisahkan porsi **Belanja & Operasional Harian** terhadap **Pembayaran Cicilan & Kartu Kredit**.
- **Grafik Interaktif**: Mode **7 Hari** dan **6 Siklus** dengan ketukan per batang untuk melihat detail arus kas.

### 5. Tagihan Rutin, Target Tabungan & Cicilan Hutang/Piutang
- **Tagihan Rutin Bulanan**: Listrik, internet, air, dan langganan tetap dengan pembayaran sekali ketuk & reset siklus baru.
- **Hutang & Piutang Bertahap**: Dilengkapi tanggal jatuh tempo, tombol **Cicil** untuk pembayaran bertahap (*progress bar* sisa hutang), maupun pelunasan penuh.
- **Target Tabungan**: Alokasikan dana dari rekening ke target tabungan dengan riwayat transaksi yang tercatat rapi.

### 6. Backup/Restore JSON Lokal, Ekspor CSV & Keamanan Biometrik
- **Backup & Restore Lokal (`.json`)**: Ekspor dan pulihkan seluruh database (9 tabel: rekening, kategori, mutasi, target, tagihan rutin, hutang, kartu kredit/PayLater, daftar cicilan/loan, dan riwayat bayar kartu) beserta preferensi melalui *Storage Access Framework*.
- **Ekspor CSV Fleksibel**: Pilih ekspor khusus siklus aktif atau seluruh riwayat transaksi.
- **Kunci Biometrik Otomatis**: Mendukung sidik jari / PIN perangkat (`androidx.biometric`) termasuk penguncian ulang saat aplikasi kembali dari latar belakang.
- **4 Palet Warna & Mode Gelap**: Pilihan palet **Onyx**, **Zamrud**, **Marun**, dan **Kopi** dalam mode **Sistem**, **Terang**, atau **Gelap**.

---

## Arsitektur & Teknologi

```text
app/src/main/kotlin/com/servvo/moneytracker/
├── domain/          # Model domain, MoneyCalculator, CreditCalculator, BackupSerializer
├── data/
│   ├── local/       # Entitas, DAO, MoneyTrackerDatabase (Room v3 + Migration), AppPreferences
│   └── MoneyRepository.kt  # Transaksi atomik kas, kartu kredit, Loan on App & backup
└── ui/
    ├── theme/       # Token warna 4 palet & tipografi perbankan tegas (tabular tnum)
    ├── components/  # CustomVectors, BankingControls, Sheets & CreditSheets
    ├── screens/     # BerandaScreen, RiwayatScreen, CicilanScreen, CatatanScreen, AkunScreen
    └── MoneyTrackerViewModel.kt
```

---

## Build Lokal dari Source Code

```bash
# Menjalankan unit test (MoneyCalculator, CreditCalculator, BackupSerializer)
./gradlew testDebugUnitTest

# Membangun APK Debug
./gradlew assembleDebug

# Membangun APK Release
./gradlew assembleRelease
```

---

## Lisensi

Proyek ini dilisensikan di bawah **MIT License** — lihat berkas [LICENSE](./LICENSE) untuk detail lengkap.
