# DeadheadIQ (`deadhead-iq`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #9 of 150 (Wave 1 · Position #9/30)
- **Package ID:** `com.northfield.deadheadiq`
- **Google Play Title (`<= 30` chars):** `DeadheadIQ: Trucking RPM Calc`
- **Cluster & Pillar:** `A5` — Independent Logistics, Events, Hospitality, Rental & Service Solopreneurs (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **93/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `deadhead-iq-6blxc`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `deadhead-iq`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Know your true deadhead RPM before you book the load.
- **Competitor Gap Verified:** Trucking and IFTA Play Store apps face heavy 1-star backlash for $20-$35+/mo subscriptions locked right before quarterly tax filings, aggressive Android background GPS battery kills causing lost state-line mileage, and bloated fleet-enterprise UIs that ignore single-truck owner-operator load profit math.
- **Primary ASO Keyword:** `rate per mile calculator trucking`
- **Secondary ASO Keywords:** `hotshot load profit calculator`, `ifta fuel tax tracker offline`, `owner operator cost per mile`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Split-Pane Dispatch Clipboard (persistent top RPM tachometer above dual-column deadhead/loaded mileage & expense inputs)**
- **Design Archetype:** Diesel Highway Dispatch Terminal — high-contrast asphalt charcoal and safety-amber gauge aesthetic built for bright cab sunlight legibility
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F4F6F8` · Dark Surface: `#0F1419`
  - Primary Accent: `#D95D00` · Secondary Accent: `#1C6E8C`
- **Typography Pairing:** Space Grotesk Bold (tabular numerals for RPM & CPM) + Inter Regular (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Compose Canvas Split-Arc Profit Tachometer comparing Break-Even CPM vs. Offered All-In RPM with draggable broker counter-offer needle
- **Native Android Superpower:** Home Screen Glance Widget showing current rolling 7-day All-In RPM, break-even CPM floor, and quick +Log Fuel Stop shortcut
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
True All-In RPM Engine: computes net_profit = gross_linehaul - ((deadhead_mi + loaded_mi) / mpg * avg_diesel_price) - (fixed_daily_overhead * trip_days) - factoring_pct - lumper_tolls; effective_all_in_rpm = gross_linehaul / (deadhead_mi + loaded_mi); state-by-state IFTA net tax spread = sum((state_miles / mpg * state_tax_rate) - (state_gal_purchased * state_tax_rate)); broker counter-offer solver given target_net_rpm.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline instant load & deadhead rate-per-mile calculator with zero login wall and zero ads
- Broker counter-offer target RPM solver with interactive deadhead-mile sensitivity slider
- Single active quarter IFTA state-mileage & fuel-gallon manual odometer ledger
- One-tap plain-text load summary & quarterly CSV state-mileage export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`deadheadiq_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`deadheadiq_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`deadheadiq_pro_lifetime`): `$69.99`
- **Pro Features:**
- Gemini 2.5 Flash rate-confirmation PDF & diesel receipt photo parser into structured load/IFTA entries
- Multi-device encrypted cloud backup via Google Sign-In & Cloud Firestore sync across cab tablet and phone
- Accountant-ready branded quarterly IFTA State Tax & Profit/Loss PDF + CSV bundle
- Unlimited multi-year load history analytics, lane profitability ranking & custom truck-CPM presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Rate-Confirmation & Fuel-Receipt Multimodal Extractor (gemini-2.5-flash): imports broker rate-con PDF or fuel receipt photo via Android Photo Picker into structured JSON (origin/dest miles, linehaul pay, detention terms, gallons, state, pre-tax price) with instant deadhead profit grade.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`truck_profiles`, `load_quotes`, `ifta_quarters`, `fuel_stops`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `e2e-feature-qa`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-calculate-deadhead-load-margin.yaml`
- `.maestro/02-log-ifta-state-fuel-stop.yaml`
- `.maestro/03-export-quarterly-ifta-csv.yaml`
