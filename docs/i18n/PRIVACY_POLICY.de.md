# Datenschutzerklärung — DeadheadIQ

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (`Maani Singh`)  
**Eingetragene Geschäftsadresse:** 89 Queens Head Road, Birmingham, UK  
**Kontakt-E-Mail:** maanindersinghsidhu@gmail.com  
**Web-Richtlinien-URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq

## 1. Offline-First & Kein Zwangskonto
DeadheadIQ (`com.northfield.deadheadiq`) funktioniert vollständig offline ohne obligatorischen Registrierungszwang. Frachtberechnungen, Lkw-Kostenprofile, gespeicherte Angebote und quartalsweise IFTA-Kraftstoffbücher werden lokal auf Ihrem Gerät in Room/DataStore gespeichert.

## 2. Berechtigungen & Medienhandling
- **Keine sensiblen Laufzeitberechtigungen:** DeadheadIQ fordert weder Standort, Kamera, Kontakte, Mikrofone noch erweiterten Speicherzugriff an.
- **Dokumenten- und Fotoauswahl:** Wenn Sie sich entscheiden, ein Rate-Confirmation-PDF oder ein Tankbeleg-Foto zu scannen, gewährt der Android-Systemauswahldialog temporären Lesezugriff ausschließlich auf die von Ihnen ausgewählte Datei.

## 3. Optionaler Google Login, Cloud-Sync & Gemini KI-Funktionen (Pro)
- **Optionaler Google Login & Firestore Sync:** Nur wenn Sie sich in den Einstellungen explizit mit Google anmelden, verwendet DeadheadIQ Firebase Authentication (`deadhead-iq-6blxc`) und Cloud Firestore (`deadhead-iq`), um Ihre Frachtangebote und IFTA-Stopps auf Ihren Geräten zu synchronisieren. Sie können sich jederzeit abmelden und die App weiterhin offline nutzen.
- **KI Rate-Con & Belegextraktion:** Nur wenn Sie auf **PDF Scannen** oder **Foto Scannen** (Pro) tippen, wird das ausgewählte Dokument über Firebase AI Logic (`gemini-2.5-flash`) verarbeitet, um Meilen, Frachtlohn, Gallonen, Staatscode und Dieselpreis zu extrahieren.

## 4. Käufe & Abrechnung
In-App-Abonnements und lebenslange Upgrades (`deadheadiq_pro_monthly`, `deadheadiq_pro_yearly`, `deadheadiq_pro_lifetime`) werden ausschließlich über Google Play Billing abgewickelt. DeadheadIQ sammelt oder speichert keine Zahlungskartennummern.

## 5. Exporte & Ihre Kontrolle
IFTA-CSV-Dateien, Steuerberater-PDF-Berichte und JSON-Backups werden nur erstellt, wenn Sie auf Exportieren tippen, und werden ausschließlich über das von Ihnen gewählte Android-Ziel geteilt. Sie können jedes gespeicherte Frachtangebot oder jeden Tankstopp in der App löschen oder alle lokalen Daten durch Deinstallieren der App bereinigen.

## 6. Kontakt
Bei Datenschutzfragen oder Anträgen auf Datenlöschung wenden Sie sich an **maanindersinghsidhu@gmail.com**.
