# DeadheadIQ Bespoke Implementation Plan

> **For agentic workers:** Implementing Milestone 1 (`feat/bespoke-app`) and Milestone 2 (`feat/qa-release-e2e`) end-to-end with cloud GitHub Actions verification (0% local Windows CPU/RAM compile load).

**Goal:** Build and verify **DeadheadIQ** (`com.northfield.deadheadiq`) as a 100% bespoke commercial Google Play Android app with pure-Kotlin deadhead RPM & IFTA math, Compose Canvas Split-Arc Profit Tachometer, Room + DataStore persistence, Play Billing v8, Gemini 2.5 Flash rate-con/fuel-receipt extraction (with deterministic offline fallback), tenant-scoped Auth + named Firestore sync, Glance widget, 13-locale ASO metadata, Maestro KVM E2E flows, and verified signed Play AAB.

**Architecture:** Clean single-flavor (`com.northfield.deadheadiq`) MVVM + Repository architecture with `domain/` pure-Kotlin engines, `data/` Room DB + DataStore + Billing v8 + Firebase AI/Auth/Firestore + CSV/PDF exporters, `widget/` Jetpack Glance widget, and `ui/` Material 3 Diesel Highway Dispatch Terminal screens.

**Tech Stack:** Kotlin 2.1.10, AGP 8.7.3, Compose BOM 2024.12.01, Room 2.6.1 (KSP1 `ksp.useKSP2=false`), DataStore 1.1.1, Glance 1.1.1, Play Billing 8.0.0, Firebase BoM 34.7.0 (`firebase-ai`, `firebase-auth`, `firebase-firestore`), Credential Manager 1.3.0, Robolectric 4.14.1 (`sdk=35`), Spotless, Detekt, Maestro.

**Spec:** [APP_SPEC.md](file:///D:/App%20Factory/apps/deadhead-iq/docs/APP_SPEC.md) & [DESIGN_IDENTITY.md](file:///D:/App%20Factory/apps/deadhead-iq/docs/DESIGN_IDENTITY.md)

## Global Constraints
- `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, `applicationId = "com.northfield.deadheadiq"`, `versionCode = 10000`, `versionName = "1.0.0"`, JDK 17.
- `FIREBASE_PROJECT_ID = "fleet-02-maani"`, `FIREBASE_TENANT_ID = "deadhead-iq-6blxc"`, `FIRESTORE_DATABASE_ID = "deadhead-iq"`.
- Zero dangerous permissions; Android Photo/Document Picker only.
- `withContext(Dispatchers.IO)` on all DataStore `.edit`/`.data.first()` calls.
- `Modifier.semantics { testTagsAsResourceId = true }` on root Compose container + deterministic `testTag` hooks.
- Escape leading `=`, `+`, `-`, `@`, `\t`, `\r` in CSV exports and bound import payloads.
- Zero local `./gradlew` execution — all build/test/lint/E2E/bundle verification runs on GitHub Actions.

## Review Focus
- Division by zero when `loadedMiles + deadheadMiles == 0` or `mpg <= 0` or `factoringPct >= 100`: domain engine must clamp/guard cleanly without `NaN` or `Infinity`.
- CSV formula injection cells starting with `=`, `+`, `-`, `@`, `\t`, `\r` (and negative numbers or leading whitespace): `CsvSanitizer` must neutralize cleanly without double-quoting corruption.
- Missing `google-services.json` in untrusted PR CI or missing `default_web_client_id` OAuth client: AI extractor and Auth/Sync must gracefully fall back without crashing or failing compile.
- DataStore main-thread deadlock under Robolectric/Compose tests: all DataStore reads/writes execute on `Dispatchers.IO`.
- R8 full mode (`android.enableR8.fullMode=true`) stripping `@Serializable` models, Room generated impls, Billing v8, Firebase AI, or Glance receivers: explicit `proguard-rules.pro` keep rules protect every reflection/serialization path.

---

### Task 1: Gradle Configuration, Detekt, Spotless, ProGuard & Legal/Docs
- `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`, `config/detekt/detekt.yml`, `app/build.gradle.kts`, `app/proguard-rules.pro`, `app/src/test/resources/robolectric.properties`, `LICENSE`, `README.md`.

### Task 2: Pure-Kotlin Domain Engine (`domain/`) & Comprehensive Unit Tests
- `DispatchModels.kt`, `RpmCalculator.kt`, `IftaTaxEngine.kt`, `IftaTaxRates.kt`, `CsvSanitizer.kt`, `DomainEngineTest.kt`, `CsvSanitizerTest.kt`.

### Task 3: Room Database, DataStore, Billing v8, Firebase AI & Cloud Sync (`data/`)
- `DeadheadDatabase.kt` (entities/DAOs, `exportSchema = true`), `UserPreferencesRepository.kt`, `EntitlementRepository.kt` (Play Billing `8.0.0` + Debug/Offline Preview toggle), `RateConAiExtractor.kt` (`gemini-2.5-flash` + offline parser), `CloudSyncRepository.kt` (Credential Manager + tenant-scoped Auth + named Firestore), `PdfReportExporter.kt`, `BillingAndSyncTest.kt`.

### Task 4: Bespoke Theme, Canvas Tachometer, Split-Pane Screens & Glance Widget (`ui/`, `widget/`)
- `Color.kt`, `Type.kt`, `Theme.kt`, `ProfitTachometerCanvas.kt`, `DispatchClipboardScreen.kt`, `IftaLedgerScreen.kt`, `LoadHistoryScreen.kt`, `TruckSettingsScreen.kt`, `DeadheadAppRoot.kt`, `DeadheadGlanceWidget.kt`, `MainActivity.kt`, `AndroidManifest.xml`, `shortcuts.xml`.
- `DeadheadAppUiTest.kt` (Robolectric Compose UI tests covering cold start, Split-Pane Dispatch calc, IFTA fuel stop, CSV export, Pro preview & dark theme).

### Task 5: 13-Locale `strings.xml` + Fastlane Storefront Metadata (Delegated to `flash_lite`)
- `res/values*/strings.xml` + `fastlane/metadata/android/<13 locales>/` + programmatic PNG icon & feature graphic.

### Task 6: Milestone 1 PR #1 -> Cloud CI `compile-check` & `release-gate` Green -> Merge
- Push `feat/bespoke-app`, open PR #1, monitor with `schedule`, fix any CI issues, merge to `main`.

### Task 7: Milestone 2 PR #2 (`feat/qa-release-e2e`) -> Adversarial QA, Maestro Flows, KVM E2E & Signed Play AAB
- 1-pass `flash` QA audit, 3 `.maestro/` E2E flows, push PR #2, verify Stage 1 + Stage 2 KVM Maestro E2E + `release-gate` green, merge PR #2, trigger `play-publish.yml` (`build_only`), verify signed Play Release AAB.
