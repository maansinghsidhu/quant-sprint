# QuantSprint (`quant-sprint`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #21 of 150 (Wave 1 · Position #21/30)
- **Package ID:** `com.northfield.quantsprint`
- **Google Play Title (`<= 30` chars):** `QuantSprint: Case Mental Math`
- **Cluster & Pillar:** `C1` — STEM, Licensing Exams, Chess, Aviation & Deep-Skill Mastery Studios (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **91/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `quant-sprint-4ftto`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `quant-sprint`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Zero-lag consulting mental math, percentage & Fermi sizing studio
- **Competitor Gap Verified:** Play Store mental-math and Zetamac clones suffer from clunky default system keyboards, interstitial ads breaking timed 60-second sprints, restrictive daily drill caps, and no structured consulting market-sizing / percentage-delta workflows.
- **Primary ASO Keyword:** `mental math speed drill`
- **Secondary ASO Keywords:** `case interview market sizing`, `zetamac practice android`, `consulting quant trainer`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Zero-Chrome Rapid-Fire Keypad Arena**
- **Design Archetype:** Swiss Financial Terminal
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F7F8FA` · Dark Surface: `#0C1117`
  - Primary Accent: `#0066FF` · Secondary Accent: `#00B87C`
- **Typography Pairing:** Space Grotesk + JetBrains Mono (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Custom zero-latency tactile numeric keypad with live per-question sparkline latency meter and interactive Fermi market-sizing node tree
- **Native Android Superpower:** Glance 2x2 Home Screen Daily 60s Sprint Widget & Streak Launcher
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Pure Kotlin deterministic drill generator producing Zetamac arithmetic, percentage-change, compound-growth, and fraction-to-decimal prompts with sub-millisecond monotonic response timing, adaptive difficulty buckets, and an offline Fermi market-sizing tree evaluator with unit validation.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline unlimited 60s/120s Zetamac arithmetic & percentage sprints with zero ads and zero login wall
- Custom low-latency numeric keypad with live per-question response time sparkline
- Single-project Fermi market-sizing breakdown calculator with top-down & bottom-up templates
- Plain-text & CSV summary export of daily sprint scores and error logs

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`quantsprint_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`quantsprint_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`quantsprint_pro_lifetime`): `$49.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) custom industry case-sizing prompt & bottleneck diagnostic coach
- Multi-device cloud backup & cross-device streak sync via Firebase Auth + Cloud Firestore
- Branded PDF case-prep readiness report & Anki/CSV drill pack export
- Long-term latency-by-operation analytics heatmap & unlimited saved Fermi case workbooks
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  gemini-2.5-flash structured-JSON Case Prompt Generator & Mental-Math Diagnostic Coach that creates custom consulting market-sizing scenarios from user-picked industries and pinpoints exact weak number ranges or operation bottlenecks.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/drill_sessions`, `users/{uid}/fermi_trees`, `users/{uid}/custom_presets`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-launch-and-complete-60s-sprint.yaml`
- `.maestro/02-build-fermi-sizing-tree-offline.yaml`
- `.maestro/03-switch-pro-preview-and-export-report.yaml`
