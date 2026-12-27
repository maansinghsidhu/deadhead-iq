# DeadheadIQ — Design Identity & UX Architecture (`com.northfield.deadheadiq`)

## 1. Brand Archetype & Mood
- **Archetype:** **Diesel Highway Dispatch Terminal** (*Tactile Instrument* meets high-contrast cab telemetry).
- **Design Goal:** Engineered specifically for single-truck owner-operators, hotshot drivers, and car haulers evaluating broker load offers at truck stops in blinding cab sunlight or dimly lit rest areas at 2:00 AM. Zero corporate fleet bloat, zero pastel consumer-app fluff—crisp gauge lines, bold tabular numerals (`tnum`), and unambiguous profit/loss color semantics paired with clear grade labels.

## 2. Verified Light & Dark Color System (`>= 4.5:1` WCAG Contrast)
Material You dynamic color is available as an **optional Settings toggle (default `false`)** so the signature Diesel Highway Dispatch Terminal identity is unmistakable on first launch and across screenshots.

### Light Mode (Cab Daylight Slate)
- `background` / `surface`: `#F4F6F8` (Cab Daylight Slate)
- `surfaceContainerLow`: `#FFFFFF`
- `surfaceContainer`: `#EAEFF3`
- `surfaceContainerHigh`: `#DFE6EC`
- `onBackground` / `onSurface`: `#0F1419` (Asphalt Ink — > 15:1 contrast)
- `onSurfaceVariant`: `#3D4956` (> 7.5:1 contrast on `#F4F6F8`)
- `primary`: `#B34700` (High-Contrast Safety Amber — 5.9:1 with `#FFFFFF` `onPrimary`, 5.4:1 on `#F4F6F8`)
- `primaryContainer`: `#FFDCC4` / `onPrimaryContainer`: `#3B1400`
- `secondary`: `#1C6E8C` (Highway Steel Blue — 5.7:1 with `#FFFFFF` `onSecondary`, 5.3:1 on `#F4F6F8`)
- `secondaryContainer`: `#CBEAF7` / `onSecondaryContainer`: `#072B3A`
- `tertiary`: `#1B7A43` (Diesel Margin Green — 5.3:1 with `#FFFFFF`)
- `error`: `#B91C1C` (Redline Loss — 6.4:1 with `#FFFFFF`)
- **Canvas Gauge Highlights:** `SafetyAmberGauge = #D95D00` (used on heavy gauge arcs and with `#0F1419` ink = 4.76:1)

### Dark Mode (Night Highway Asphalt)
- `background` / `surface`: `#0F1419` (Night Highway Asphalt)
- `surfaceContainerLow`: `#161D24`
- `surfaceContainer`: `#1C252E`
- `surfaceContainerHigh`: `#24303C`
- `onBackground` / `onSurface`: `#F1F5F8` (> 14:1 contrast)
- `onSurfaceVariant`: `#B3C0CC` (> 8.5:1 contrast)
- `primary`: `#FF8E3C` (`onPrimary = #240D00` — > 8:1 contrast)
- `primaryContainer`: `#5C2600` / `onPrimaryContainer`: `#FFDCC4`
- `secondary`: `#5AC2E8` (`onSecondary = #002433` — > 8:1 contrast)
- `secondaryContainer`: `#0D4357` / `onSecondaryContainer`: `#CBEAF7`
- `tertiary`: `#4ADE80` (`onTertiary = #052E16` — > 10:1 contrast)
- `error`: `#F87171` (`onError = #3B0909`)

## 3. Typography & Tabular Numerals
- **Display & Numeric Headings:** `Space Grotesk` feel (geometric grotesque styling with `fontFeatureSettings = "tnum"` on every RPM, CPM, currency, mileage, and fuel-gallon metric so digits never jitter during slider/needle drags).
- **Body & Labels:** `Inter` clean humanist sans-serif scale supporting `1.5x` (`150%`) system font scaling without clipping or overlapping controls.

## 4. Bespoke UX Navigation Paradigm
- **Split-Pane Dispatch Clipboard:**
  - Persistent **Top Profit Tachometer Deck** housing the live Compose `Canvas` Split-Arc Profit Tachometer (Break-Even CPM vs. Offered All-In RPM + Net Profit badge) across the Dispatch screen.
  - Below it, a **Dual-Column Dispatch Clipboard** (side-by-side deadhead/loaded mileage & expense columns on tablet/landscape and compact twin-column dispatch grid on 360dp phones) with zero nested scrolling traps.
  - Bottom Navigation Terminal with 4 crisp destinations (`Dispatch`, `IFTA`, `Loads`, `Truck & Pro`).

## 5. Signature Interactive Compose `Canvas` Control
- **Split-Arc Profit Tachometer (`ProfitTachometerCanvas`):**
  - Inner semi-circular arc renders **Break-Even CPM Floor** (`#1C6E8C` / `#5AC2E8`).
  - Outer segmented arc renders **Offered All-In RPM** (`#D95D00` / `#1B7A43` / `#B91C1C` depending on margin spread above Break-Even).
  - **Draggable Broker Counter-Offer Needle:** Touch/drag directly along the arc (or adjust via accessible +/- step controls and slider for keyboard/TalkBack) to set `targetNetRpm`, triggering `HapticFeedbackType.TextHandleMove` and updating the live **Counter-Offer Ask ($)** readout.

## 6. Native Android Superpowers & Zero-Permission Posture
- **Jetpack Glance Home Screen Widget (`DeadheadGlanceWidget`):** Shows rolling 7-day All-In RPM, Break-Even CPM floor, and a one-tap `+ Log Fuel` deep-link action straight into the IFTA Fuel Stop sheet.
- **Static App Shortcuts (`shortcuts.xml`):** Long-press launcher shortcuts for `New Load Calc` and `Log Fuel Stop`.
- **Permissions Policy:** Zero dangerous runtime permissions (`ACCESS_FINE_LOCATION`, `CAMERA`, `READ_EXTERNAL_STORAGE` NOT requested). Uses Android Photo Picker / Document Picker (`ActivityResultContracts.OpenDocument` / `PickVisualMedia`) for rate-con PDFs and fuel receipts.
