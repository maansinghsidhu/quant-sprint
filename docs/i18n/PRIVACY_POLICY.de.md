# Datenschutzrichtlinie — QuantSprint

**Gültig ab:** 27. Dezember 2026  
**Herausgeber:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Kanonische Richtlinien-URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint

## 1. Offline-First-Architektur und Null Tracking
QuantSprint (`com.northfield.quantsprint`) ist als Offline-First-Quant-Trainingsstudio konzipiert. Alle Sprint-Sitzungen, adaptiven Schwierigkeitsstufen, Fermi-Marktgrößenbestimmungsbäume und Instrumenteneinstellungen werden lokal auf Ihrem Gerät mithilfe von Android Room und Preferences DataStore gespeichert.

- **Keine Werbenetzwerke von Drittanbietern:** QuantSprint zeigt keine Werbung an und enthält keine Werbe-SDKs von Drittanbietern oder Verhaltensanalyse-Tracker.
- **Keine Sensiblen Berechtigungen:** QuantSprint fordert keine Laufzeitberechtigungen für Standort, Kamera, Kontakte, Mikrofon oder Speicher an.

## 2. Optionale Cloud-Synchronisierung (Pro-Stufe)
Die Cloud-Synchronisierung ist streng optional und standardmäßig deaktiviert:
- Wenn Sie sich in den Einstellungen über den Google Credential Manager anmelden, wird die Authentifizierung über Firebase Authentication (`tenantId: quant-sprint-4ftto`) abgewickelt und streng mit Ihren inhaberbezogenen Dokumenten in Cloud Firestore (Datenbank `quant-sprint`) synchronisiert.
- Sie können sich jederzeit abmelden; die wesentlichen Offline-Drills und Fermi-Bäume funktionieren weiterhin ohne Konto.

## 3. Gemini KI Fallstudien- & Engpass-Coach (Pro-Stufe)
Wenn Sie im Quant Lab explizit auf **Fallstudien-Prompt generieren** oder **Engpässe diagnostizieren** tippen:
- **Branchen-Fallstudien-Generator:** Sendet nur das von Ihnen eingegebene Branchenlabel an Firebase AI Logic (`gemini-2.5-flash`).
- **Engpass-Diagnose-Coach:** Sendet nur anonymisierte, aggregierte Leistungstelemetriedaten (Modus, Punktzahl, mittlere Latenz in Millisekunden, schwächster Operationsbereich) ohne persönliche Identifikatoren.

## 4. Google Play Billing
In-App-Abonnements und lebenslange Freischaltungen (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`) werden ausschließlich über Google Play Billing abgewickelt. Northfield Software LTD erhält oder speichert niemals Ihre Zahlungskartendaten.

## 5. Datenexport und Kontakt
Sie können Ihren lokalen Trainingsverlauf und Ihre Fermi-Bäume jederzeit über CSV, TSV, PDF oder JSON exportieren oder sichern. Bei Datenschutzfragen oder Anfragen zur Löschung von Kontodaten wenden Sie sich an **maanindersinghsidhu@gmail.com**.
