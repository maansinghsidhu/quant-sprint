# Politique de Confidentialité — QuantSprint

**Date d'Entrée en Vigueur :** 27 décembre 2026  
**Éditeur :** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**URL Canonique de la Politique :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint

## 1. Architecture Offline-First et Zéro Suivi
QuantSprint (`com.northfield.quantsprint`) est conçu comme un studio d'entraînement quantitatif orienté hors-ligne en premier (offline-first). Toutes les sessions de sprint, les niveaux de difficulté adaptative, les arbres de dimensionnement de marché Fermi et les préférences d'instruments sont stockés localement sur votre appareil à l'aide d'Android Room et de Preferences DataStore.

- **Pas de Réseaux Publicitaires Tiers :** QuantSprint affiche zéro publicité et n'inclut aucun SDK de publicité tiers ni aucun traqueur d'analyse comportementale.
- **Zéro Permission Sensible :** QuantSprint ne demande aucune permission d'exécution pour la localisation, la caméra, les contacts, le microphone ou le stockage.

## 2. Synchronisation Cloud Optionnelle (Niveau Pro)
La synchronisation dans le cloud est strictement optionnelle et désactivée par défaut :
- Si vous choisissez de vous connecter avec Google Credential Manager dans les Paramètres, l'authentification est gérée via Firebase Authentication (`tenantId: quant-sprint-4ftto`) et synchronisée strictement avec vos documents à portée de propriétaire dans Cloud Firestore (base de données `quant-sprint`).
- Vous pouvez vous déconnecter à tout moment, et les exercices hors-ligne principaux ainsi que les arbres Fermi continuent de fonctionner sans compte.

## 3. Coach de Cas et de Goulots d'Étranglement Gemini AI (Niveau Pro)
Lorsque vous appuyez explicitement sur **Générer un Prompt de Cas** ou **Diagnostiquer les Goulots d'Étranglement** dans le Quant Lab :
- **Générateur de Cas Sectoriels :** Envoie uniquement le libellé du secteur que vous avez saisi à Firebase AI Logic (`gemini-2.5-flash`).
- **Coach de Diagnostic des Goulots d'Étranglement :** Envoie uniquement des données de télémétrie de performance agrégées et anonymisées (mode, score, latence moyenne en millisecondes, seau d'opération le plus faible) sans aucun identifiant personnel.

## 4. Google Play Billing
Les abonnements intégrés et les achats à vie (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`) sont traités exclusivement par Google Play Billing. Northfield Software LTD ne reçoit ni ne stocke jamais les détails de votre carte de paiement.

## 5. Exportation de Données et Contact
Vous pouvez exporter ou sauvegarder votre historique d'exercices locaux et vos arbres Fermi à tout moment via CSV, TSV, PDF ou JSON. Pour toute question relative à la confidentialité ou demande de suppression de données de compte, contactez **maanindersinghsidhu@gmail.com**.
