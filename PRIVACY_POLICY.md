# Privacy Policy — QuantSprint

**Effective Date:** December 27, 2026  
**Publisher:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Canonical Policy URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint

## 1. Offline-First & Zero-Tracking Architecture
QuantSprint (`com.northfield.quantsprint`) is designed as an offline-first quantitative training studio. All sprint sessions, adaptive difficulty buckets, Fermi market-sizing trees, and instrument preferences are stored locally on your device using Android Room and Preferences DataStore.

- **No Third-Party Ad Networks:** QuantSprint displays zero ads and includes zero third-party advertising SDKs or behavioral analytics trackers.
- **Zero Sensitive Permissions:** QuantSprint requests no location, camera, contacts, microphone, or storage runtime permissions.

## 2. Optional Cloud Sync (Pro Tier)
Cloud synchronization is strictly optional and disabled by default:
- If you choose to sign in with Google Credential Manager in Settings, authentication is handled via Firebase Authentication (`tenantId: quant-sprint-4ftto`) and synced strictly to your owner-scoped documents in Cloud Firestore (`quant-sprint` database).
- You may sign out at any time, and core offline drills and Fermi trees continue to function without an account.

## 3. Gemini AI Case & Bottleneck Coach (Pro Tier)
When you explicitly tap **Generate Case Prompt** or **Diagnose Bottlenecks** in the Quant Lab:
- **Industry Case Generator:** Sends only the industry label you entered to Firebase AI Logic (`gemini-2.5-flash`).
- **Bottleneck Diagnostic Coach:** Sends only anonymized aggregate performance telemetry (mode, score, mean latency in milliseconds, weakest operation bucket) with zero personal identifiers.

## 4. Google Play Billing
In-app subscriptions and lifetime unlocks (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`) are processed exclusively by Google Play Billing. Northfield Software LTD never receives or stores your payment card details.

## 5. Data Export & Contact
You can export or back up your local drill history and Fermi trees at any time via CSV, TSV, PDF, or JSON. For privacy questions or account data deletion requests, contact **maanindersinghsidhu@gmail.com**.
