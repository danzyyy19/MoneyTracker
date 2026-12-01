# MoneyTracker

Aplikasi manajemen keuangan pribadi untuk Android berbasis **Kotlin** dan **Jetpack Compose** dengan tata letak perbankan yang ringkas, **100% offline-first**, **tanpa iklan/pelacak**, dan **tanpa data demo bawaan**. Seluruh rekening, kategori, ikon, mata uang, siklus gajian, hingga tema dapat dikustomisasi penuh oleh pengguna.

[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-16181A?style=flat-square)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.10-561824?style=flat-square)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.02-0E4434?style=flat-square)](https://developer.android.com/compose)
[![License: MIT](https://img.shields.io/badge/Lisensi-MIT-B67806?style=flat-square)](./LICENSE)
[![Release](https://img.shields.io/github/v/release/danzyyy19/MoneyTracker?style=flat-square&label=Rilis%20APK)](https://github.com/danzyyy19/MoneyTracker/releases/latest)

---

## Unduh Aplikasi

Unduh berkas installer Android (`.apk` release bertanda tangan) langsung dari halaman [**GitHub Releases**](https://github.com/danzyyy19/MoneyTracker/releases/latest).

- **Minimum Android**: Android 8.0 Oreo (API 26)
- **Target SDK**: Android 15 (API 35)
- **Penyimpanan**: Lokal di perangkat menggunakan SQLite (**Room 2.7.0**) dan **DataStore Preferences** (tidak memerlukan koneksi internet).

---

## Tangkapan Layar

| Tampilan Awal (Kosong, Tanpa Data Demo) | Beranda Utama & Pagu Anggaran | Riwayat Mutasi & Filter |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01-beranda-awal.png" width="240" alt="Tampilan Awal MoneyTracker"/> | <img src="docs/screenshots/02-beranda-ringkasan.png" width="240" alt="Beranda Utama MoneyTracker"/> | <img src="docs/screenshots/03-riwayat-mutasi.png" width="240" alt="Riwayat Mutasi MoneyTracker"/> |

| Analisis Arus Kas & Anggaran | Akun, Target & Pengaturan | Tema Gelap (`Kopi`) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/04-analisis-catatan.png" width="240" alt="Analisis dan Anggaran MoneyTracker"/> | <img src="docs/screenshots/05-akun-kustomisasi.png" width="240" alt="Akun dan Kustomisasi MoneyTracker"/> | <img src="docs/screenshots/06-tema-kopi-gelap.png" width="240" alt="Tema Gelap Kopi MoneyTracker"/> |

---

## Fitur Lengkap

### 1. Nol Data Demo & Kustomisasi Penuh
- Aplikasi dimulai dalam kondisi bersih (`Rp 0`, `0` rekening, `0` kategori, `0` transaksi) dengan profil netral (`Pengguna` / `Kas Pribadi`) yang langsung dapat diubah.
- Tambahkan bank, e-wallet, atau dompet tunai apa saja lengkap dengan **nama**, **label tab**, **keterangan singkat**, **jenis (`Bank`, `E-Wallet`, `Tunai`)**, dan **saldo awal/terkini** — atau edit & hapus kapan saja.
- Tersedia tombol opsional **Isi 5 Kategori Dasar** di pengelola kategori bagi pengguna yang ingin langsung memakai kategori awal tanpa mengetik dari nol.

### 2. Pencatatan Mutasi & Pindah Saldo
- **Pengeluaran & Pemasukan**: Numpad cepat bawaan + preset nominal (`+10rb` s.d. `+500rb`), pemilihan tanggal transaksi (`Hari ini`, `Kemarin`, atau kalender `DatePickerDialog`), pilih rekening sumber, kategori, serta catatan opsional.
- **Ubah & Hapus Transaksi**: Setiap mutasi pengeluaran/pemasukan dapat diubah (nominal, jenis, tanggal, rekening, kategori, catatan) atau dihapus dengan opsi **Urungkan (Undo)** lewat snackbar; saldo rekening otomatis disinkronkan.
- **Pindah Saldo (Transfer Antar Rekening)**: Memindahkan saldo antar dompet/bank pengguna secara atomik di database tanpa memengaruhi total pengeluaran atau pemasukan siklus.

### 3. Kategori Kustom, Pagu Anggaran & Analisis
- **12 Ikon Vektor Duotone Kustom** (`Canvas` murni, tanpa emoji): Makan, Tagihan, Transport, Belanja, Kopi/Santai, Kesehatan, Edukasi, Investasi, Hadiah, Gaji, Proyek, dan Lainnya.
- **Pagu Anggaran per Siklus**: Tetapkan pagu bulanan tiap kategori pengeluaran (atau `0` untuk tanpa batas) lengkap dengan indikator progress, peringatan 80%/melebihi pagu, serta perhitungan otomatis **Batas Aman Harian**.
- **Grafik Arus Kas Interaktif**: Beralih antara mode **7 Hari (`7H`)** dan **6 Siklus (`6B`)**, serta ketuk batang grafik untuk memeriksa ringkasan masuk & keluar periode tersebut.

### 4. Riwayat & Pencarian Lengkap
- Navigasi mundur/maju antar siklus hingga 12 siklus ke belakang (`stepCycle`).
- Ringkasan KPI periode (**Masuk**, **Keluar**, **Selisih**).
- Pencarian real-time berdasarkan judul catatan atau nama kategori, filter jenis (`Semua`, `Keluar`, `Masuk`), filter per rekening, serta pengelompokan otomatis per tanggal.

### 5. Perencanaan & Buku Kas Tambahan
- **Target Tabungan**: Buat target dana impian dengan estimasi waktu, setorkan dana dari rekening pilihan, atau ubah/hapus target.
- **Tagihan Berulang**: Catat tagihan rutin bulanan lengkap dengan jatuh tempo dan rekening pembayar, bayar sekali ketuk (otomatis mencatat pengeluaran), atau reset status untuk siklus baru.
- **Hutang & Piutang**: Catat pinjaman dan dana yang harus diterima beserta keterangan pihak terkait, lalu tandai lunas atau buka kembali.

### 6. Personalisasi, Keamanan & Ekspor Data
- **4 Tema Warna + Mode Cahaya**: Pilihan palet **Onyx**, **Zamrud**, **Marun**, dan **Kopi** dengan dukungan **Sistem**, **Terang**, dan **Gelap** (seluruh antarmuka memakai warna datar dengan kontras tegas dan angka tabular `tnum`).
- **Siklus Gajian Kustom (Tanggal 1–28)**: Atur tanggal awal bulan buku kas sesuai jadwal pemasukan Anda (misalnya tgl 25 s.d. 24 bulan berikutnya).
- **Simbol Mata Uang Kustom**: Ganti simbol tampilan (`Rp`, `IDR`, `$`, `S$`, `RM`, `€`, atau teks kustom).
- **Kontrol Tata Letak Beranda**: Tampilkan atau sembunyikan grid 8 menu cepat serta ringkasan pagu anggaran di layar Beranda.
- **Privasi & Keamanan**: Mode sembunyikan nominal saldo (`Eye` toggle) serta **Kunci Biometrik / PIN Perangkat** (`androidx.biometric`).
- **Ekspor CSV & Reset Total**: Ekspor seluruh riwayat transaksi ke format CSV standar spreadsheet, atau kosongkan seluruh data buku kas dengan konfirmasi dua langkah.

---

## Arsitektur & Teknologi

```text
app/src/main/kotlin/com/servvo/moneytracker/
├── domain/          # Model domain & kalkulator finansial murni (MoneyCalculator)
├── data/
│   ├── local/       # Entitas, DAO, RoomDatabase v2, dan AppPreferences (DataStore)
│   └── MoneyRepository.kt  # Operasi atomik CRUD & sinkronisasi saldo
└── ui/
    ├── theme/       # Token warna (4 palet terang/gelap) & tipografi tabular (tnum)
    ├── components/  # Ikon Canvas kustom, kontrol UI, dan seluruh bottom sheet CRUD
    ├── screens/     # BerandaScreen, RiwayatScreen, CatatanScreen, AkunScreen
    └── MoneyTrackerViewModel.kt
```

- **Bahasa**: Kotlin `2.1.10` (JVM Target 17)
- **UI**: Jetpack Compose BOM `2025.02.00`, Material 3
- **Persistensi**: AndroidX Room `2.7.0` (KSP `2.1.10-1.0.30`) & DataStore Preferences `1.1.2`
- **Asinkron**: Kotlin Coroutines & StateFlow `1.10.1`
- **Keamanan**: AndroidX Biometric `1.1.0`
- **Pengujian**: JUnit `4.13.2` (`MoneyCalculatorTest`)

---

## Build Lokal dari Source Code

### Prasyarat
- JDK 17
- Android SDK (API 35)

### Perintah Gradle

```bash
# Menjalankan unit test
./gradlew testDebugUnitTest

# Membangun APK Debug
./gradlew assembleDebug

# Membangun APK Release (tanpa tanda tangan jika env keystore tidak disetel)
./gradlew assembleRelease
```

Untuk menandatangani APK Release saat build lokal, sediakan variabel lingkungan berikut sebelum menjalankan `./gradlew assembleRelease`:

```bash
RELEASE_STORE_FILE=/path/to/keystore.jks
RELEASE_STORE_PASSWORD=***
RELEASE_KEY_ALIAS=***
RELEASE_KEY_PASSWORD=***
```

---

## Lisensi

Proyek ini dilisensikan di bawah **MIT License** — lihat berkas [LICENSE](./LICENSE) untuk detail lengkap.
