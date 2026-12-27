# Informativa sulla Privacy — DeadheadIQ

**Data di Efficacia:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`Maani Singh`)  
**Indirizzo Commerciale Registrato:** 89 Queens Head Road, Birmingham, UK  
**Email di Contatto:** maanindersinghsidhu@gmail.com  
**URL della Politica Web:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq

## 1. Funzionamento Offline-First e Nessun Account Obbligatorio
DeadheadIQ (`com.northfield.deadheadiq`) funziona completamente offline senza alcun obbligo di registrazione. I calcoli dei carichi, i profili di costo del camion, i preventivi salvati e i registri trimestrali IFTA sono memorizzati localmente sul dispositivo in Room/DataStore.

## 2. Permessi e Gestione dei File Multimediali
- **Zero Permessi Sensibili di Runtime:** DeadheadIQ non richiede posizione, fotocamera, contatti, microfono o permessi di accesso esteso allo archiviazione.
- **Selettore di Documenti e Foto:** Quando si sceglie di scansionare un PDF di rate-con o una foto di ricevuta di gasolio, il selettore di sistema Android concede l'accesso temporaneo in lettura rigorosamente al singolo file selezionato.

## 3. Accesso Google Opzionale, Cloud Sync e Funzioni IA Gemini (Pro)
- **Google Sign-In e Firestore Opzionali:** Solo se si effettua esplicitamente l'accesso con Google nelle Impostazioni, DeadheadIQ utilizzerà Firebase Authentication (`deadhead-iq-6blxc`) e Cloud Firestore (`deadhead-iq`) per sincronizzare i carichi e le soste IFTA tra i dispositivi. È possibile uscire in qualsiasi momento e continuare a usare l'app offline.
- **Estrazione IA Rate-Con & Ricevute:** Solo quando si tocca **Scansiona PDF** o **Scansiona Foto** (Pro), il documento selezionato viene elaborato tramite Firebase AI Logic (`gemini-2.5-flash`) per estrarre miglia, compenso di linea, galloni, codice stato e prezzo del gasolio.

## 4. Acquisti e Fatturazione
Gli abbonamenti in-app e gli aggiornamenti a vita (`deadheadiq_pro_monthly`, `deadheadiq_pro_yearly`, `deadheadiq_pro_lifetime`) sono gestiti esclusivamente da Google Play Billing. DeadheadIQ non raccoglie né memorizza numeri di carte di pagamento.

## 5. Esportazioni e Il Vostro Controllo
I file CSV IFTA, i report PDF per il commercialista e i backup JSON vengono creati solo quando si tocca Esporta e sono condivisi esclusivamente tramite la destinazione Android selezionata. È possibile eliminare qualsiasi preventivo o sosta salvata nell'app, o cancellare tutti i dati locali disinstallando l'app.

## 6. Contatti
Per domande sulla privacy o richieste di cancellazione dei dati, contattare **maanindersinghsidhu@gmail.com**.
