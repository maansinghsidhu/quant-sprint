# QuantSprint (`quant-sprint`)

App #21 von 150 · Paket-ID: `com.northfield.quantsprint`

QuantSprint ist ein verzögerungsfreies Consulting-Kopfrechentraining, ein Prozent-Delta-Rechner und ein strukturiertes Fermi-Marktgrößenbestimmungsstudio, entwickelt für Fallstudien-Interviews (Case Interviews), Handelsräume und quantitative Meisterschaft.

## Architektur & Visuelle Identität
- **Design-Archetyp:** Schweizer Finanzterminal (`#0066FF` Primärakzent, `#00B87C` Sekundärakzent, `#F7F8FA` helle Oberfläche, `#0C1117` dunkle Oberfläche).
- **Typografie:** Space Grotesk + JetBrains Mono (`tnum` Tabellenziffern für alle arithmetischen Metriken und Timer aktiviert).
- **Tastenfeld & Telemetrie:** Benutzerdefiniertes, taktiles Tastenfeld mit null Latenz und Live-Latenz-Sparklines pro Frage.
- **Natives Android-Superpower:** Glance 2×2 Startbildschirm-Täglicher-60s-Sprint-Widget & Launcher-Verknüpfungen.

## Kernmodule
1. **Chromeloses Schnell-Tastenfeld-Arena:** Zetamac-Arithmetik, Prozent-Delta (`Δ%`), Zinseszinswachstum (`CAGR` & 72er-Regel) und Bruch-zu-Prozent-Übungen über adaptive Schwierigkeitsstufen von `L1` bis `L4`.
2. **Fermi-Größenbestimmungs-Baum-Arbeitsbereich:** Top-Down- und Bottom-Up-Marktschätzungs-Arbeitsblätter mit automatisierter Einheiten-Algebras-Validierung und interaktiven Faktorknotendiagrammen.
3. **Quant Lab & KI-Coach:** Operations-mal-Schwierigkeitsgrad-Latenz-Heatmap, Gemini `2.5-flash` Branchenfallstudien-Prompt-Generator und Engpass-Coach sowie CSV/TSV/PDF/JSON-Export.
4. **Cloud-Synchronisierung & Play Billing v8:** Optionale Google Credential Manager-Anmeldung, Mandanten-gesichertes Firebase Auth (`quant-sprint-4ftto`) + benannte Cloud Firestore (`quant-sprint`) und Play Billing (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`).

## Datenschutzgarantie
- Keine Werbung, keine Verhaltens-Tracker, keine erzwungene Anmeldung und keine sensiblen Laufzeitberechtigungen.
- Vollständige Datenschutzrichtlinie: [PRIVACY_POLICY.md](PRIVACY_POLICY.md) · [Web-Richtlinie](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint)

## Build
```bash
./gradlew assembleDebug
```

---
© 2026 Northfield Software LTD. Alle Rechte vorbehalten.
