# DeadheadIQ — Lkw-Rate-Per-Mile & IFTA Dispatch Terminal

**Kennen Sie Ihren echten Leerlauf-RPM, bevor Sie die Fracht annehmen.**

DeadheadIQ (`com.northfield.deadheadiq`) ist ein Offline-fähiger Fracht-Rentabilitätsrechner, ein Broker-Verhandlungsassistent und ein quartalsweises IFTA-Kraftstoffsteuerbuch für unabhängige Lkw-Unternehmer (Owner-Operators), Hotshot-Fahrer und Autotransportler.

## Highlights

- **All-In RPM & Deadhead Motor:** Berechnet Nettogewinn, Break-Even-CPM, effektiven All-In-RPM, Kraftstoffverbrauch, tägliche Fixkosten, Factoring-Gebühren und Maut/Lumper offline und ohne Registrierungszwang.
- **Interaktiver Gewinn-Tachometer (`Canvas`):** Live-Gewinntacho mit geteiltem Bogen zum Vergleich von Break-Even-CPM und angebotenem All-In-RPM mit einer verschiebbaren Broker-Gegenangebot-Nadel.
- **Quartalsweises IFTA-Bundesstaaten-Buch:** Erfasst Bundesstaaten-Meilen und Diesel-Tankstopps mit integrierter IFTA-Steuersatzberechnung und formelsicherem CSV-Export.
- **Startbildschirm-Widget:** Zeigt den gleitenden 7-Tage All-In-RPM, die Break-Even-CPM-Untergrenze und eine Ein-Tipp-Verknüpfung für `+ Tankstopp`.
- **Pro-Stufe (Google Play Billing v8):** Gemini 2.5 Flash Rate-Con & Diesel-Beleg multimodal Scanner, steuerberaterfertiges IFTA- & GuV-PDF + CSV-Paket, unbegrenztes mehrjähriges Routen-Rentabilitäts-Analytics, benutzerdefinierte Lkw-CPM-Voreinstellungen und optionaler Google Sign-In + Firestore Cloud-Sync.

## Build & Verifizierung

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Datenschutz & Lizenz

- **Keine sensiblen Laufzeitberechtigungen** — verwendet ausschließlich den Android Foto- und Dokumentenauswahldialog.
- **Datenschutzerklärung:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq
- **Lizenz:** Apache-2.0 (`LICENSE`)
