# QuantSprint (`quant-sprint`)

App #21 of 150 · Package ID: `com.northfield.quantsprint`

QuantSprint is a zero-lag consulting mental math speed drill, percentage delta calculator, and structured Fermi market-sizing studio designed for case interviews, trading desks, and quantitative mastery.

## Architecture & Visual Identity
- **Design Archetype:** Swiss Financial Terminal (`#0066FF` primary accent, `#00B87C` secondary accent, `#F7F8FA` light surface, `#0C1117` dark surface).
- **Typography:** Space Grotesk + JetBrains Mono (`tnum` tabular numerals enabled for all arithmetic metrics and timers).
- **Keypad & Telemetry:** Custom tactile zero-latency numeric keypad with live per-question latency sparklines.
- **Native Android Superpower:** Glance 2×2 Home Screen Daily 60s Sprint Widget & Launcher Shortcuts.

## Core Modules
1. **Zero-Chrome Rapid-Fire Keypad Arena:** Zetamac arithmetic, percentage delta (`Δ%`), compound growth (`CAGR` & Rule of 72), and fraction-to-percentage drills across `L1`–`L4` adaptive difficulty tiers.
2. **Fermi Sizing Tree Workbench:** Structured top-down and bottom-up market estimation workbooks with automated unit-algebra validation and interactive factor node diagrams.
3. **Quant Lab & AI Coach:** Operation × difficulty latency heatmap, Gemini `2.5-flash` industry case prompt generator & bottleneck coach, plus CSV/TSV/PDF/JSON export.
4. **Cloud Sync & Play Billing v8:** Optional Google Credential Manager sign-in, tenant-scoped Firebase Auth (`quant-sprint-4ftto`) + named Cloud Firestore (`quant-sprint`), and Play Billing (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`).

## Privacy Guarantee
- Zero ads, zero behavioral trackers, zero forced login, and zero sensitive runtime permissions.
- Full Privacy Policy: [PRIVACY_POLICY.md](PRIVACY_POLICY.md) · [Web Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint)

## Build
```bash
./gradlew assembleDebug
```

---
© 2026 Northfield Software LTD. All rights reserved.
