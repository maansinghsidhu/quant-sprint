# QuantSprint (`quant-sprint`)

App #21 di 150 · ID Pacchetto: `com.northfield.quantsprint`

QuantSprint è uno studio di calcolo mentale di consulenza senza ritardi, calcolatore di delta percentuale e studio strutturato di dimensionamento del mercato Fermi, progettato per colloqui di caso, sale trading e padronanza quantitativa.

## Architettura e Identità Visiva
- **Archetipo di Design:** Terminale Finanziario Svizzero (`#0066FF` accento primario, `#00B87C` accento secondario, `#F7F8FA` superficie chiara, `#0C1117` superficie scura).
- **Tipografia:** Space Grotesk + JetBrains Mono (`tnum` numerali tabulari abilitati per tutte le metriche aritmetiche e timer).
- **Tastierino e Telemetria:** Tastierino numerico tattile personalizzato a latenza zero con grafici sparkline di latenza in tempo reale per domanda.
- **Superpotere Nativo Android:** Widget Glance 2×2 per lo Sprint Quotidiano di 60s nella Schermata Home e Scorciatoie del Launcher.

## Moduli Principali
1. **Arena Tastierino Rapido Senza Chrome:** Aritmetica Zetamac, delta percentuale (`Δ%`), crescita composta (`CAGR` e Regola del 72) ed esercizi da frazione a percentuale attraverso livelli di difficoltà adattiva da `L1` a `L4`.
2. **Banco di Lavoro Alberi Dimensionamento Fermi:** Fogli di lavoro per la stima del mercato top-down e bottom-up con convalida automatizzata dell'algebra delle unità e diagrammi interattivi dei nodi di fattore.
3. **Quant Lab e Coach IA:** Mappa termica della latenza operazione × difficoltà, generatore di prompt per casi industriali Gemini `2.5-flash` e coach dei colli di bottiglia, oltre all'esportazione CSV/TSV/PDF/JSON.
4. **Sincronizzazione Cloud e Play Billing v8:** Accesso opzionale tramite Google Credential Manager, Firebase Auth con ambito tenant (`quant-sprint-4ftto`) + Cloud Firestore denominato (`quant-sprint`) e Play Billing (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`).

## Garanzia sulla Privacy
- Zero annunci, zero tracciatori comportamentali, zero accesso obbligatorio e zero permessi di runtime sensibili.
- Informativa sulla Privacy Completa: [PRIVACY_POLICY.md](PRIVACY_POLICY.md) · [Politica Web](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint)

## Compilazione
```bash
./gradlew assembleDebug
```

---
© 2026 Northfield Software LTD. Tutti i diritti riservati.
