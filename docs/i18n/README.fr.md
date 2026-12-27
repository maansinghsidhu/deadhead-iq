# DeadheadIQ — Terminal de Calcul de RPM par Mille et Dispatch IFTA

**Connaissez votre RPM réel à vide avant d'accepter le fret.**

DeadheadIQ (`com.northfield.deadheadiq`) est un calculateur de rentabilité de fret hors-ligne, un outil de contre-offre pour courtiers et un registre trimestriel de taxes carburant IFTA conçu pour les chauffeurs-propriétaires indépendants, les conducteurs de hotshot et les transporteurs de voitures.

## Points Clés

- **Moteur RPM Tout Compris & À Vide (Deadhead) :** Calcule le bénéfice net, le CPM de seuil de rentabilité, le RPM réel tout compris, la consommation de carburant, les frais fixes quotidiens, les frais d'affacturage et les péages/lumpers hors-ligne sans inscription obligatoire.
- **Tachymètre de Profit Interactif (`Canvas`):** Tachymètre de profit en arc fendu en direct comparant le CPM de seuil de rentabilité par rapport au RPM offert avec une aiguille de contre-offre ajustable.
- **Registre Trimestriel IFTA par État :** Suit le kilométrage par état et les arrêts de carburant diesel avec calculs de taxes IFTA intégrés et exportation CSV compatible avec les tableurs.
- **Widget d'Écran d'Accueil :** Affiche le RPM sur 7 jours glissants, le plancher CPM de seuil de rentabilité et un raccourci en un clic pour `+ Enreg. Arrêt`.
- **Niveau Pro (Google Play Billing v8) :** Scanner multimodal de confirmation de fret (rate-con) et reçus de diesel propulsé par Gemini 2.5 Flash, liasse comptable IFTA et P&L PDF + CSV prête pour l'expert-comptable, analyse pluriannuelle de rentabilité des lignes, profils de coûts personnalisés et synchronisation cloud optionnelle via Google Sign-In et Firestore.

## Compilation et Vérification

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Confidentialité et Licence

- **Zéro permission sensible à l'exécution** — utilise uniquement le sélecteur de documents et photos natif d'Android.
- **Politique de Confidentialité :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq
- **Licence :** Apache-2.0 (`LICENSE`)
