# DeadheadIQ — Trucking Rate-Per-Mile & IFTA Dispatch Terminal

**Know your true deadhead RPM before you book the load.**

DeadheadIQ (`com.northfield.deadheadiq`) is an offline-first Android load-profit calculator, broker counter-offer solver, and quarterly IFTA fuel-tax ledger built for independent owner-operators, hotshot drivers, and car haulers.

## Highlights

- **True All-In RPM & Deadhead Engine:** Calculates net profit, break-even CPM, effective all-in RPM, fuel burn, fixed daily overhead, factoring fees, and lumper/tolls offline with zero sign-up wall.
- **Interactive Profit Tachometer (`Canvas`):** Live Split-Arc Profit Tachometer comparing Break-Even CPM vs. Offered All-In RPM with a draggable broker counter-offer needle.
- **Quarterly IFTA State-Line Ledger:** Tracks state mileage and diesel fuel stops with built-in IFTA tax-rate spread math and formula-safe CSV export.
- **Home Screen Glance Widget:** Displays rolling 7-day All-In RPM, Break-Even CPM floor, and a one-tap `+ Log Fuel` shortcut.
- **Pro Tier (Google Play Billing v8):** Gemini 2.5 Flash rate-confirmation & diesel receipt multimodal parser, accountant-ready quarterly IFTA & P&L PDF + CSV bundle, unlimited multi-year lane profitability analytics, custom truck-CPM presets, and optional Google Sign-In + Firestore cloud sync.

## Build & Verify (Cloud CI / Local)

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Privacy & License

- **Zero sensitive runtime permissions** — uses Android Photo/Document Picker only.
- **Privacy Policy:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq
- **License:** Apache-2.0 (`LICENSE`)
