# Informativa sulla Privacy — QuantSprint

**Data di Efficacia:** 27 dicembre 2026  
**Editore:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**URL Canonico della Politica:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint

## 1. Architettura Offline-First e Zero Tracciamento
QuantSprint (`com.northfield.quantsprint`) è progettato come uno studio di allenamento quantitativo offline-first. Tutte le sessioni di sprint, i livelli di difficoltà adattiva, gli alberi di dimensionamento del mercato Fermi e le preferenze degli strumenti sono memorizzati localmente sul dispositivo utilizzando Android Room e Preferences DataStore.

- **Nessuna Rete Pubblicitaria di Terze Parti:** QuantSprint mostra zero annunci e non include alcun SDK pubblicitario di terze parti o tracciatore di analisi comportamentale.
- **Zero Permessi Sensibili:** QuantSprint non richiede permessi di runtime per posizione, fotocamera, contatti, microfono o archiviazione.

## 2. Sincronizzazione Cloud Facoltativa (Livello Pro)
La sincronizzazione cloud è strettamente facoltativa e disabilitata per impostazione predefinita:
- Se si sceglie di accedere con Google Credential Manager nelle Impostazioni, l'autenticazione viene gestita tramite Firebase Authentication (`tenantId: quant-sprint-4ftto`) e sincronizzata rigorosamente con i documenti di proprietà in Cloud Firestore (database `quant-sprint`).
- È possibile disconnettersi in qualsiasi momento e le esercitazioni offline principali e gli alberi Fermi continuano a funzionare senza un account.

## 3. Coach di Casi e Colli di Bottiglia Gemini AI (Livello Pro)
Quando tocchi esplicitamente **Genera Prompt di Caso** o **Diagnostica Colli di Bottiglia** nel Quant Lab:
- **Generatore di Casi Industriali:** Invia solo l'etichetta del settore inserita a Firebase AI Logic (`gemini-2.5-flash`).
- **Coach di Diagnosi dei Colli di Bottiglia:** Invia solo telemetria di performance aggregata e anonimizzata (modalità, punteggio, latenza media in millisecondi, bucket di operazione più debole) senza identificatori personali.

## 4. Google Play Billing
Gli abbonamenti in-app e gli sblocchi a vita (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`) sono elaborati esclusivamente tramite Google Play Billing. Northfield Software LTD non riceve né memorizza mai i dati della carta di pagamento.

## 5. Esportazione Dati e Contatti
È possibile esportare o eseguire il backup della cronologia degli esercizi locali e degli alberi Fermi in qualsiasi momento tramite CSV, TSV, PDF o JSON. Per domande sulla privacy o richieste di eliminazione dei dati dell'account, contattare **maanindersinghsidhu@gmail.com**.
