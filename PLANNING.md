# Planning Aplikasi Android Money Management — MoneyTracker (Lajur)

Dokumen ini merangkum daftar fitur standar hingga lanjutan untuk aplikasi pengelola keuangan pribadi di Android, struktur navigasi, model data inti, standar UI/UX Material 3 (tanpa gradient), serta tahapan implementasi.

---

## 1. Tujuan Produk & Prinsip Utama

- **Masalah yang diselesaikan**: Pengguna sering berhenti mencatat keuangan karena input transaksi terlalu lambat, istilah akuntansi membingungkan, dan dashboard hanya menampilkan total saldo tanpa memberi tahu batas aman belanja hari ini.
- **Target pengalaman**:
  1. **Catat transaksi < 5 detik** lewat keypad bawaan & nominal cepat.
  2. **Kejelasan langsung di layar pertama**: Sisa anggaran aman dan *jatah belanja aman per hari*.
  3. **Offline-first & privat**: Berjalan cepat tanpa koneksi internet wajib, data tersimpan lokal di perangkat, dan saldo bisa disembunyikan sekali ketuk saat di tempat umum.
  4. **Android-native (Material Design 3, 0% Gradient)**: Memakai elevasi tonal solid, angka `tabular-nums`, target sentuh minimal `48×48dp`, serta dukungan penuh mode terang, mode gelap, dan skala font sistem.

---

## 2. Daftar Fitur Lengkap (Berdasarkan Prioritas Rilis)

### A. Fase 1 — MVP (Fitur Wajib Rilis Awal)

| No | Fitur | Rincian Fungsional |
|---|---|---|
| 1 | **Catat Transaksi Cepat** | Input **Pengeluaran**, **Pemasukan**, dan **Pindah Saldo** antar rekening. Dilengkapi keypad angka bawaan di bottom sheet, tombol cepat (`+25rb`, `+50rb`, `+100rb`), pemilih kategori, rekening, tanggal/jam, dan keterangan. |
| 2 | **Manajemen Rekening & Tunai** | Kelola beberapa sumber kas (Bank, E-Wallet, Tunai). Menampilkan saldo aktif tiap rekening, total kas bersih, penyesuaian saldo manual (*balance adjustment*), dan arsip rekening lama. |
| 3 | **Buku Kas / Mutasi** | Daftar transaksi dikelompokkan per tanggal, filter per rekening/kategori/jenis, pencarian berdasarkan catatan, serta detail transaksi untuk edit atau hapus (dengan *Snackbar Urungkan/Undo*). |
| 4 | **Anggaran Bulanan (Budgeting)** | Menetapkan pagu per pos pengeluaran (misal Makan, Transportasi, Tagihan, Belanja, Hiburan). Status progres visual: **Aman** (`< 80%`), **Mendekati batas** (`80–99%`), dan **Melebihi batas** (`≥ 100%`). |
| 5 | **Ringkasan Beranda (Safe-to-Spend)** | Menampilkan sisa anggaran bulan berjalan, **jatah aman per hari** (`sisa anggaran ÷ sisa hari`), bilah proporsi Kebutuhan vs Keinginan vs Sisa, dan ringkasan Masuk/Keluar/Disisihkan. |
| 6 | **Mode Privasi Nominal** | Tombol ikon mata di Top App Bar untuk menyembunyikan seluruh angka Rupiah (`Rp ••••••`) saat membuka aplikasi di keramaian. |

### B. Fase 2 — Otomasi, Siklus Gajian & Analisis

| No | Fitur | Rincian Fungsional |
|---|---|---|
| 7 | **Siklus Tanggal Gajian Kustom** | Pengaturan tanggal mulai periode bulanan (misal tanggal `25` hingga `24` bulan berikutnya, bukan hanya tanggal `1`), sesuai jadwal gaji kebanyakan pekerja di Indonesia. |
| 8 | **Transaksi Berulang & Tagihan** | Jadwal otomatis atau pengingat notifikasi untuk pengeluaran/pemasukan rutin (gaji, kost/kontrakan, listrik, internet, cicilan, langganan). |
| 9 | **Analisis Arus Kas** | Grafik batang perbandingan Masuk vs Keluar (7 hari terakhir & 6–12 bulan), peringkat kategori pengeluaran terbesar, serta selisih persentase dibanding bulan sebelumnya. |
| 10 | **Target Tabungan (Savings Goals)** | Menabung untuk tujuan spesifik (Dana Darurat, Laptop, Liburan) lengkap dengan target nominal, progres persentase, dan aksi sisihkan dana dari rekening utama. |
| 11 | **Catatan Hutang & Piutang** | Pencatatan terpisah untuk uang yang dipinjamkan ke orang lain atau hutang pribadi beserta cicilan/pelunasan, agar tidak mengacaukan laporan pengeluaran konsumsi. |
| 12 | **Ekspor & Backup Lokal** | Ekspor mutasi ke format `.csv` (bisa dibuka di Excel/Sheets) serta backup & restore penuh berbasis file `.json` lokal (atau opsional sinkronisasi Google Drive pribadi). |

### C. Fase 3 — Peningkatan Produktivitas Android (Opsional)

| No | Fitur | Rincian Fungsional |
|---|---|---|
| 13 | **Kunci Biometrik** | Proteksi pembukaan aplikasi menggunakan BiometricPrompt (sidik jari / face unlock) & PIN lokal. |
| 14 | **Widget & Shortcut Android** | App Widget di home screen untuk melihat sisa jatah harian + tombol shortcut `+ Catat` 1 ketukan dan App Shortcuts (tahan ikon aplikasi). |
| 15 | **Template Transaksi Favorit** | Satu ketukan untuk pengeluaran berulang dengan nominal tetap (misal "Parkir Rp 5.000", "KRL Rp 6.000", "Kopi Rp 22.000"). |
| 16 | **Multi-Mata Uang & Tag Proyek** | Dukungan pencatatan valas saat bepergian dan label bebas (`#liburan`, `#kantor`, `#reimburse`) lintas kategori. |
| 17 | **Scan Struk / Baca Notifikasi (Opt-in)** | Pembacaan total belanja dari foto struk (*on-device OCR*) atau draf otomatis dari notifikasi transaksi bank/e-wallet dengan persetujuan eksplisit pengguna. |

---

## 3. Arsitektur Layar & Navigasi Android

Aplikasi menggunakan **4 destinasi utama** di *Material 3 Bottom Navigation Bar* + **1 Primary FAB (`+ Catat`)**:

1. **Beranda (`Home`)**
   - Top App Bar: Pemilih periode bulan/siklus, tombol sembunyikan nominal.
   - Panel Posisi Kas: Sisa anggaran aman, jatah aman harian, total saldo dompet, bilah segmen alokasi, ringkasan Masuk/Keluar/Disisihkan.
   - Chip filter rekening (`Semua`, `BCA`, `GoPay`, `Tunai`) + Daftar mutasi terkelompok per tanggal.
2. **Anggaran (`Budgets`)**
   - Total pemakaian vs total batas bulan berjalan.
   - Daftar pos pengeluaran dengan progres bar flat dan aksi ketuk untuk ubah batas nominal.
3. **Analisis (`Insights`)**
   - Segmented button (`7 Hari` / `6 Bulan`).
   - Grafik batang flat interaktif (ketuk kolom untuk melihat nilai detail) + daftar porsi kategori & delta bulan lalu.
4. **Dompet (`Wallets`)**
   - Total kas aktif + tombol **Pindah Saldo**.
   - Daftar rekening & tunai, daftar target tabungan, serta akses ke **Pengaturan** (siklus gajian, kategori kustom, backup/ekspor, biometrik, tema).
5. **Modal Bottom Sheet & Overlay**
   - `Catat Transaksi` (Sheet utama dari FAB), `Detail & Edit Transaksi`, `Pindah Saldo`, dan `Ubah Batas Anggaran`.

---

## 4. Model Data Inti (Konseptual)

> **Catatan teknis penting**: Simpan seluruh nominal uang sebagai **bilangan bulat (`Long`)** dalam satuan mata uang terkecil (untuk IDR: `1000` = Rp 1.000) untuk mencegah galat pembulatan floating-point. Transaksi **Transfer / Pindah Saldo** tidak boleh dihitung sebagai Pemasukan maupun Pengeluaran di laporan arus kas.

- **`Account`**: `id`, `name`, `type` (`BANK | EWALLET | CASH`), `accountHint`, `openingBalance`, `currentBalance`, `isArchived`, `sortOrder`
- **`Category`**: `id`, `name`, `kind` (`EXPENSE | INCOME`), `group` (`NEEDS | WANTS | SAVINGS | INCOME`), `iconKey`, `sortOrder`
- **`Transaction`**: `id`, `type` (`EXPENSE | INCOME | TRANSFER`), `amount` (`Long`), `accountId`, `toAccountId` (nullable), `categoryId` (nullable), `note`, `occurredAt` (epoch millis), `excludeFromBudget` (boolean), `recurringRuleId` (nullable)
- **`BudgetLimit`**: `id`, `cycleKey` (misal `"2026-11"`), `categoryId`, `limitAmount` (`Long`)
- **`SavingsGoal`**: `id`, `name`, `targetAmount` (`Long`), `savedAmount` (`Long`), `targetDate` (nullable), `linkedAccountId` (nullable)
- **`RecurringRule`**: `id`, `title`, `type`, `amount`, `categoryId`, `accountId`, `frequency` (`WEEKLY | MONTHLY | YEARLY`), `dayOfMonth`, `nextTriggerAt`, `isActive`
- **`DebtRecord`**: `id`, `counterpartyName`, `direction` (`LEND | BORROW`), `principalAmount`, `settledAmount`, `dueDate` (nullable), `status` (`OPEN | PARTIAL | SETTLED`)
- **`AppPreferences`**: `cycleStartDay` (1–28), `themeMode` (`SYSTEM | LIGHT | DARK`), `hideBalances`, `biometricLockEnabled`

---

## 5. Standar UI/UX & Teknis Android

- **Material Design 3 Murni**:
  - Tidak ada `linear-gradient` / `radial-gradient`, tidak ada efek *blur/glassmorphism*, dan tidak ada ikon emoji.
  - Gunakan *Navigation Bar* di layar compact (HP) dan *Navigation Rail* bila mendukung tablet/layar lebar.
  - Hormati *WindowInsets* (edge-to-edge status bar, navigation bar, IME keyboard) dan *Predictive Back Gesture*.
- **Aksesibilitas & Keterbacaan**:
  - Target sentuh minimal `48×48dp` dengan jarak minimal `8dp` antar kontrol.
  - Pakai satuan `sp` untuk seluruh teks dan uji pada pembesaran huruf sistem (`1.3x`).
  - Kontras teks isi minimal `4.5:1` di mode terang maupun mode gelap; hindari warna abu-abu pucat di atas permukaan gelap.

---

## 6. Tahapan Implementasi (Roadmap)

### Tahap 0 — Penentuan Stack & Inisialisasi Proyek
- Tentukan framework target (**Jetpack Compose + Kotlin** *direkomendasikan untuk Android-first*, atau **Flutter** / **React Native**).
- Siapkan struktur modul/folder (`designsystem`, `data/local`, `domain`, `feature/home`, `feature/budget`, `feature/analytics`, `feature/wallet`).

### Tahap 1 — Design System & Layer Data Lokal
- Implementasikan token warna Material 3 terang & gelap (berbasis palet solid `Lajur`), skala tipografi (`tabular-nums`), dan komponen dasar (bar progres flat, chip filter, baris mutasi).
- Siapkan skema database lokal (Room / SQLite), migrasi awal, dan *seed* kategori default Indonesia.

### Tahap 2 — Alur Pencatatan & Rekening (Core Engine)
- Bangun logika saldo rekening yang konsisten secara transaksional (tambah, edit, hapus, dan *transfer* antar rekening dalam satu transaksi database atomik).
- Bangun Bottom Sheet **Catat Transaksi** dengan keypad angka dan validasi input.

### Tahap 3 — Layar Beranda & Anggaran
- Implementasikan kalkulasi *Sisa anggaran aman*, *Jatah harian*, dan proporsi *Kebutuhan/Keinginan/Sisa*.
- Bangun filter rekening, daftar mutasi terkelompok per tanggal, detail/edit mutasi, serta *Snackbar Undo*.
- Bangun layar **Anggaran** beserta pengaturan batas per kategori dan siklus tanggal gajian.

### Tahap 4 — Layar Analisis & Dompet
- Bangun layar **Analisis** dengan grafik batang interaktif dan komparasi kategori antar bulan.
- Bangun layar **Dompet** dengan fitur **Pindah Saldo** dan **Target Tabungan**.

### Tahap 5 — Fitur Lanjutan & Pengujian Kualitas
- Tambahkan transaksi berulang (*WorkManager* / scheduler lokal), ekspor CSV, backup/restore JSON, dan kunci biometrik.
- Jalankan unit test untuk seluruh kalkulasi saldo, siklus tanggal gajian, dan migrasi database.
- Verifikasi visual di emulator/perangkat Android pada **Light Mode**, **Dark Mode**, dan **Font Scale 1.3x**.
