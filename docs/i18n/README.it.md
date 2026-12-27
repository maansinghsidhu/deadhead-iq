# DeadheadIQ — Terminale di Calcolo RPM per Miglia & Spedizione IFTA

**Conosci il tuo RPM effettivo a vuoto prima di accettare il carico.**

DeadheadIQ (`com.northfield.deadheadiq`) è un calcolatore di redditività dei carichi offline, risolutore di controproposte per broker e registro trimestrale delle tasse sul carburante IFTA progettato per autotrasportatori indipendenti (owner-operator), autisti hotshot e bisarche.

## In Evidenza

- **Motore RPM All-In & A Vuoto (Deadhead):** Calcola il profitto netto, il CPM di pareggio, l'RPM effettivo all-in, il consumo di carburante, i costi fissi giornalieri, le commissioni di factoring e pedaggi/lumper offline senza alcun obbligo di registrazione.
- **Tachimetro del Profitto Interattivo (`Canvas`):** Tachimetro del profitto ad arco diviso in tempo reale che confronta il CPM di pareggio rispetto all'RPM all-in offerto con un ago di controproposta trascinabile per il broker.
- **Registro Trimestrale IFTA per Stato:** Traccia il chilometraggio statale e le soste per il gasolio con calcoli integrati delle aliquote IFTA ed esportazione CSV compatibile con i fogli di calcolo.
- **Widget della Schermata Home:** Mostra l'RPM All-In mobile a 7 giorni, la soglia minima CPM di pareggio e una scorciatoia rapida `+ Reg. Sosta`.
- **Livello Pro (Google Play Billing v8):** Scanner multimodale rate-con & ricevute diesel con Gemini 2.5 Flash, pacchetto PDF + CSV IFTA e P&L pronto per il commercialista, analisi pluriennale della redditività delle tratte, profili di costo personalizzati e sincronizzazione cloud opzionale con Google Sign-In e Firestore.

## Compilazione e Verifica

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Privacy e Licenza

- **Zero permessi di runtime sensibili** — utilizza esclusivamente il selettore nativo di foto e documenti di Android.
- **Informativa sulla Privacy:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq
- **Licenza:** Apache-2.0 (`LICENSE`)
