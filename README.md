# MoneyTracker

Aplikasi manajemen keuangan pribadi lengkap untuk Android berbasis **Kotlin** dan **Jetpack Compose** dengan tata letak perbankan padat (*full-bleed*), **100% tanpa iklan/pelacak**, dan **tanpa data demo bawaan**. Mencakup pengelolaan Kas & Bank, Pagu Anggaran, **Kartu Kredit**, **PayLater**, **Cicilan Barang Marketplace**, **Loan on App**, konsolidasi tagihan bulanan per kartu, *rollover* otomatis lebih/kurang bayar, **notifikasi overlay aksi**, **Buku Panduan lengkap**, Backup/Restore JSON lokal, serta **pembaruan & unduh otomatis versi terbaru**.

[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-16181A?style=flat-square)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.10-561824?style=flat-square)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.02-0E4434?style=flat-square)](https://developer.android.com/compose)
[![License: MIT](https://img.shields.io/badge/Lisensi-MIT-B67806?style=flat-square)](./LICENSE)
[![Release](https://img.shields.io/github/v/release/danzyyy19/MoneyTracker?style=flat-square&label=Rilis%20APK)](https://github.com/danzyyy19/MoneyTracker/releases/latest)

---

## Unduh Aplikasi

Unduh berkas installer Android (`.apk` release bertanda tangan) langsung dari halaman [**GitHub Releases**](https://github.com/danzyyy19/MoneyTracker/releases/latest), atau aktifkan **Cek & Unduh Pembaruan Otomatis** langsung dari tab **Akun** di dalam aplikasi.

- **Versi Terbaru**: `v2.4.0` (`versionCode = 11`)
- **Minimum Android**: Android 8.0 Oreo (API 26)
- **Target SDK**: Android 15 (API 35)
- **Tipografi & Desain**: **Plus Jakarta Sans** (`tnum`), grid 4dp, motion taktil non-bouncy, navigasi adaptif (`NavigationRail` untuk tablet/foldable ≥ 600dp), serta 4 palet terang/gelap (**Onyx**, **Zamrud**, **Marun**, **Kopi**).
- **Penyimpanan**: Lokal di perangkat menggunakan SQLite (**Room 2.7.0**, skema v5 dengan migrasi non-destruktif) dan **DataStore Preferences**.

---

## Tangkapan Layar

| Tampilan Awal (Kosong, Tanpa Data Demo) | Beranda Utama & Notifikasi Overlay | Cicilan Kartu Kredit, PayLater & Loan | Detail Kartu 4 Tab (`Tagihan / Berjalan / Lunas / Bayar`) |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01-beranda-awal.png" width="180" alt="Tampilan Awal MoneyTracker"/> | <img src="docs/screenshots/02-beranda-ringkasan.png" width="180" alt="Beranda Utama MoneyTracker"/> | <img src="docs/screenshots/03-cicilan-kartu.png" width="180" alt="Cicilan Kartu Kredit dan PayLater"/> | <img src="docs/screenshots/09-detail-kartu.png" width="180" alt="Detail Kartu 4 Tab MoneyTracker"/> |

| Riwayat Mutasi & Filter Cicilan | Analisis Arus Kas & Komposisi | Akun, Buku Panduan & Update Otomatis | Pemilih Tahun, Bulan, Hari & Tema Kopi Gelap |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/04-riwayat-mutasi.png" width="180" alt="Riwayat Mutasi MoneyTracker"/> | <img src="docs/screenshots/05-analisis-anggaran.png" width="180" alt="Analisis dan Anggaran MoneyTracker"/> | <img src="docs/screenshots/06-akun-kustomisasi.png" width="180" alt="Akun dan Kustomisasi MoneyTracker"/> | <img src="docs/screenshots/07-tema-kopi-gelap.png" width="180" alt="Tema Gelap Kopi MoneyTracker"/> |

---

## Fitur Lengkap

### 1. Kartu Kredit, PayLater, Cicilan Barang & Loan on App
- **Kustomisasi Kartu Kredit & PayLater Manual**: Tambahkan kartu kredit atau akun PayLater secara manual lengkap dengan **limit kredit**, **tanggal cetak tagihan (`1–28`)**, **jatuh tempo kustom (`+N hari` setelah tagihan muncul)**, serta **biaya bulanan/materai kustom** (seperti `Rp 5.000` saat terdapat tagihan aktif).
- **Detail Kartu 4 Tab yang Dapat Diklik**: Ketuk kartu di **Beranda** atau **Cicilan** untuk melihat ringkasan sisa kredit, hitungan mundur jatuh tempo (`H-X` / `Lunas`), perkiraan tagihan bulan depan, serta 4 tab terpisah: **Tagihan**, **Berjalan** (progres & sisa angsuran), **Lunas**, dan **Bayar** (histori pembayaran).
- **Satu Alur `+ Tambah Cicilan` + Hapus & Urungkan**: Menyatukan `+ Cicilan Barang` dan `+ Loan on App` dalam satu tombol efisien, serta mendukung hapus satu ketukan langsung dari Detail Kartu lengkap dengan tombol **Urungkan**.
- **Konsolidasi Tagihan per Kartu / PayLater**: Seluruh cicilan aktif pada kartu atau PayLater yang sama otomatis **digabung menjadi satu tagihan bulanan** per kartu.
- **Penanggung Jawab Cicilan & Filter Hutang per Orang**: Daftarkan penanggung jawab pada tiap cicilan barang/pinjaman (misalnya ketika kartu kredit atau ShopeePay/PayLater dipakai oleh orang tua atau keluarga), lalu filter tab **Cicilan** per nama untuk melihat rincian tagihan bulan ini serta total sisa hutang hingga lunas.
- **Cicilan Barang & Loan on App**:
  - **Cicilan Barang**: Catat pokok harga, **tenor bulan (`1–120` bulan)**, **bunga per bulan (`%`)**, serta **biaya admin** (`Tagihan Ke-1`, `Bagi per Bulan`, atau `Potong Pencairan`).
  - **Loan on App**: Pencairan dana tunai dari limit kartu kredit langsung ke rekening Bank/E-Wallet pilihan Anda (otomatis menambah saldo rekening dan mencatat mutasi pencairan).
- **Rollover Otomatis Lebih Bayar & Kurang Bayar**:
  - **Bayar Lebih (*Overpayment*)**: Kelebihan pembayaran otomatis menjadi saldo kredit pengurang tagihan pada bulan berikutnya.
  - **Bayar Kurang (*Underpayment*)**: Sisa kekurangan tagihan otomatis digulirkan ke tagihan bulan berikutnya.

### 2. Input Nominal Bertitik Ribuan & Notifikasi Overlay Aksi
- **Pemisah Ribuan Otomatis Saat Mengetik**: Seluruh kolom input uang otomatis menampilkan titik pemisah ribuan (contoh: `1.500.000`) tanpa mengacaukan posisi kursor.
- **Input Murni Manual tanpa Auto-Isi**: Tidak ada teks contoh (*placeholder*) ataupun isian otomatis pada kolom masukan formulir baru sehingga pengguna bebas mengisi data apa adanya.
- **Notifikasi Overlay Berstatus Jelas**: Setiap aksi menyimpan, menghapus, memulihkan, mengubah pengaturan, mengekspor data, maupun validasi gagal memunculkan banner overlay mengambang dengan status **Berhasil**, **Gagal**, **Info**, atau **Kemajuan Unduhan** — tetap terlihat jelas bahkan saat sheet formulir sedang terbuka.

### 3. Pembaruan Otomatis & Pengaturan Unduh APK Terbaru
- Memeriksa rilis resmi terbaru langsung melalui GitHub Releases API (`api.github.com/repos/danzyyy19/MoneyTracker/releases/latest`).
- **Pengaturan Fleksibel di Tab Akun (`Pembaruan Aplikasi`)**:
  - **Cek Pembaruan Otomatis**: Memeriksa versi baru secara otomatis di latar belakang tiap kali aplikasi dibuka.
  - **Unduh Otomatis Saat Ada Versi Baru**: Mengunduh berkas `.apk` terbaru secara otomatis beserta indikator progres, lalu memunculkan tombol **Pasang** begitu siap.

### 4. Buku Panduan Penggunaan (Manual Book) di Tab Akun
- Dilengkapi **Buku Panduan** lengkap dalam 8 bab terstruktur dengan filter topik (*Kas & Transaksi*, *Kartu, PayLater & Loan*, *Anggaran & Hutang*, *Backup & Update*) yang menjelaskan fungsi serta langkah-langkah penggunaan setiap fitur aplikasi.

### 5. Nol Data Demo, Backup/Restore JSON & Keamanan
- **Nol Data Demo**: Aplikasi dimulai bersih (`Rp 0`, `0` rekening, `0` kategori, `0` kartu, `0` transaksi).
- **Backup & Restore Lokal (`.json`)**: Cadangkan dan pulihkan seluruh 9 tabel database SQLite/Room beserta preferensi melalui pemilih file sistem (*Storage Access Framework*).
- **Pengingat Jatuh Tempo Terpadu**: Ketuk ikon lonceng di Beranda untuk melihat gabungan tagihan Kartu Kredit/PayLater dan tagihan rutin bulanan yang belum lunas.
- **Kunci Biometrik Otomatis & 4 Palet Warna**: Pilihan **Onyx**, **Zamrud**, **Marun**, dan **Kopi** dalam mode **Sistem**, **Terang**, atau **Gelap**.

---

## Arsitektur & Teknologi

```text
app/src/main/kotlin/com/danzyyy/moneytracker/
├── domain/          # Model, MoneyCalculator, CreditCalculator, BackupSerializer, AppUpdateParser
├── data/
│   ├── local/       # Entitas, DAO, MoneyTrackerDatabase (Room v5), AppPreferences (DataStore)
│   ├── AppUpdateManager.kt        # Pemeriksa rilis & pengunduh APK FileProvider
│   ├── MoneyUpdateReplacedReceiver.kt # Pembersih cache installer pasca-pembaruan
│   └── MoneyRepository.kt         # Transaksi atomik kas, kartu kredit, Loan on App & backup
└── ui/
    ├── theme/       # Token warna 4 palet & tipografi perbankan tegas (tnum)
    ├── components/  # CustomVectors, BankingControls, NumberFormatting, ActionOverlayBanner, ManualBookSheet, Sheets & CreditSheets
    ├── screens/     # BerandaScreen, RiwayatScreen, CicilanScreen, CatatanScreen, AkunScreen
    └── MoneyTrackerViewModel.kt
```

---

## Lisensi

Proyek ini dilisensikan di bawah **MIT License** — lihat berkas [LICENSE](./LICENSE) untuk detail lengkap.
