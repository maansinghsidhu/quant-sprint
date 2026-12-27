# QuantSprint (`quant-sprint`)

Application #21 sur 150 · ID de Package : `com.northfield.quantsprint`

QuantSprint est un studio d'entraînement au calcul mental de conseil sans latence, un calculateur de variation en pourcentage et un studio structuré de dimensionnement de marché Fermi, conçu pour les entretiens de cas, les salles de marchés et la maîtrise quantitative.

## Architecture et Identité Visuelle
- **Archétype de Design :** Terminal Financier Suisse (`#0066FF` accent principal, `#00B87C` accent secondaire, `#F7F8FA` surface claire, `#0C1117` surface sombre).
- **Typographie :** Space Grotesk + JetBrains Mono (`tnum` chiffres tabulaires activés pour toutes les métriques arithmétiques et les minuteries).
- **Clavier et Télémétrie :** Clavier numérique tactile personnalisé à zéro latence avec graphiques sparkline de latence en direct par question.
- **Superpouvoir Natif Android :** Widget Glance 2×2 de Sprint Quotidien de 60s sur l'Écran d'Accueil et Raccourcis du Lanceur.

## Modules Principaux
1. **Arène de Clavier Rapide sans Chrome :** Arithmétique Zetamac, delta en pourcentage (`Δ%`), croissance composée (`CAGR` & Règle de 72) et exercices de fraction en pourcentage à travers des niveaux de difficulté adaptative de `L1` à `L4`.
2. **Établi d'Arbres de Dimensionnement Fermi :** Tableaux de estimation de marché top-down et bottom-up avec validation automatisée de l'algèbre des unités et diagrammes interactifs de nœuds de facteurs.
3. **Quant Lab et Coach IA :** Carte thermique de latence opération × difficulté, générateur de prompts de cas sectoriels Gemini `2.5-flash` et coach de goulots d'étranglement, ainsi que l'exportation CSV/TSV/PDF/JSON.
4. **Synchronisation Cloud et Play Billing v8 :** Connexion optionnelle Google Credential Manager, Firebase Auth cloisonné par tenant (`quant-sprint-4ftto`) + Cloud Firestore nommé (`quant-sprint`), et Play Billing (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`).

## Garantie de Confidentialité
- Zéro publicité, zéro traqueur comportemental, zéro connexion obligatoire et zéro permission sensible à l'exécution.
- Politique de Confidentialité Complète : [PRIVACY_POLICY.md](PRIVACY_POLICY.md) · [Politique Web](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint)

## Compilation
```bash
./gradlew assembleDebug
```

---
© 2026 Northfield Software LTD. Tous droits réservés.
