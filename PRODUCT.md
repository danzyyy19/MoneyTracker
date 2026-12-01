# MoneyTracker — Product Overview

- **Platform:** Android Native (`Kotlin 2.1.10`, `Jetpack Compose BOM 2025.02`, `Material 3`, `Room 2.7.0` v5, `DataStore Preferences`, `minSdk 26` / `targetSdk 35`)
- **Mode:** `Operate` (daily high-frequency financial ledger & credit management instrument)
- **Privacy & Storage:** 100% offline-first local SQLite database (9 tables), zero ads, zero tracking, zero pre-seeded demo data, local `.json` backup/restore via Storage Access Framework, and biometric/device PIN lock.

## Target Users & Core Jobs
Indonesian personal & household finance users managing multiple cash accounts (Bank, E-Wallet, Cash) alongside Credit Cards, PayLater, marketplace installments, and Loan on App obligations — often sharing credit lines with family members.

1. **Know safe spending immediately:** Total cash balance, per-pocket balances, and daily safe allowance (`sisa pagu ÷ sisa hari siklus`) visible on the first screen.
2. **Record cashflow fast:** Instant `+ Catat Keluar` / `+ Catat Masuk`, account transfers, and automatic thousand-separator formatting (`1.500.000`).
3. **Consolidate credit obligations cleanly:** Merge goods installments and Loan on App per card/PayLater into one monthly statement with custom statement dates, due offsets, monthly fees, automatic overpayment/underpayment rollover, and per-person debt attribution.
4. **Analyze real cashflow:** Proportional cashflow comparison chart (7 days / 6 cycles), savings rate, daily average spend, daily net subtotals, and per-category budget envelopes.

## Architecture Principles
- **Integer currency (`Long`):** All monetary figures stored as whole units (IDR) to eliminate floating-point rounding drift.
- **Transfers excluded from cashflow:** Account-to-account transfers adjust balances atomically without inflating income or expense reports.
- **Non-destructive persistence:** Room schema migrations preserve existing user records; JSON backup supports forward- and backward-compatible restoration.
