# Politique de Confidentialité — DeadheadIQ

**Date d'Entrée en Vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (`Maani Singh`)  
**Adresse Commerciale Enregistrée :** 89 Queens Head Road, Birmingham, UK  
**E-mail de Contact :** maanindersinghsidhu@gmail.com  
**URL de la Politique Web :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq

## 1. Fonctionnement Hors-Ligne et Absence de Compte Obligatoire
DeadheadIQ (`com.northfield.deadheadiq`) fonctionne entièrement hors-ligne sans mur d'inscription obligatoire. Les calculs de fret, profils de coûts de camion, devis enregistrés et registres IFTA trimestriels sont stockés localement sur votre appareil via Room/DataStore.

## 2. Permissions et Gestion des Médias
- **Zéro Permission Sensible :** DeadheadIQ ne demande ni localisation, ni caméra, ni contacts, ni microphone, ni accès étendu au stockage.
- **Sélecteur de Documents et Photos :** Lorsque vous choisissez de scanner un PDF de rate-con ou une photo de reçu de diesel, le sélecteur du système Android accorde un accès temporaire en lecture strictement au fichier sélectionné.

## 3. Connexion Google Optionnelle, Synchro Cloud et Fonctionnalités IA Gemini (Pro)
- **Google Sign-In et Firestore Optionnels :** Uniquement si vous vous connectez explicitement avec Google dans les Paramètres, DeadheadIQ utilisera Firebase Authentication (`deadhead-iq-6blxc`) et Cloud Firestore (`deadhead-iq`) pour synchroniser vos devis et arrêts IFTA entre vos appareils. Vous pouvez vous déconnecter à tout moment et continuer à utiliser l'application hors-ligne.
- **Extraction IA Rate-Con & Reçus :** Uniquement lorsque vous appuyez sur **Scanner PDF** ou **Scanner Photo** (Pro), le document sélectionné est traité via Firebase AI Logic (`gemini-2.5-flash`) pour extraire les miles, le montant du fret, les gallons, le code d'état et le prix du diesel.

## 4. Achats et Facturation
Les abonnements et mises à niveau à vie dans l'application (`deadheadiq_pro_monthly`, `deadheadiq_pro_yearly`, `deadheadiq_pro_lifetime`) sont traités exclusivement par Google Play Billing. DeadheadIQ ne collecte ni ne stocke les numéros de cartes de paiement.

## 5. Exportations et Votre Contrôle
Les fichiers CSV IFTA, rapports PDF pour comptables et sauvegardes JSON sont créés uniquement lorsque vous appuyez sur Exporter et sont partagés exclusivement via la cible Android que vous sélectionnez. Vous pouvez supprimer n'effacer n'importe quel devis ou arrêt de carburant dans l'application, ou effacer toutes les données locales en désinstallant l'application.

## 6. Contact
Pour toute question relative à la confidentialité ou demande de suppression de données, contactez **maanindersinghsidhu@gmail.com**.
