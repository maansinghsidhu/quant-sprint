# Kebijakan Privasi — QuantSprint

**Tanggal Berlaku:** 27 Desember 2026  
**Penerbit:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**URL Kebijakan Kanonis:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint

## 1. Arsitektur Offline-First & Tanpa Pelacakan
QuantSprint (`com.northfield.quantsprint`) dirancang sebagai studio pelatihan kuantitatif offline-first. Semua sesi sprint, bucket kesulitan adaptif, pohon penentuan ukuran pasar Fermi, dan preferensi instrumen disimpan secara lokal di perangkat Anda menggunakan Android Room dan Preferences DataStore.

- **Tanpa Jaringan Iklan Pihak Ketiga:** QuantSprint menampilkan nol iklan dan tidak menyertakan SDK periklanan pihak ketiga atau pelacak analisis perilaku apa pun.
- **Zol Izin Sensitif:** QuantSprint tidak meminta izin waktu proses untuk lokasi, kamera, kontak, mikrofon, atau penyimpanan.

## 2. Sinkronisasi Cloud Opsional (Tingkat Pro)
Sinkronisasi cloud sepenuhnya bersifat opsional dan dinonaktifkan secara default:
- Jika Anda memilih untuk masuk dengan Google Credential Manager di Pengaturan, autentikasi dikelola melalui Firebase Authentication (`tenantId: quant-sprint-4ftto`) dan disinkronkan secara ketat ke dokumen tercakup pemilik Anda di Cloud Firestore (database `quant-sprint`).
- Anda dapat keluar kapan saja, dan latihan offline inti serta pohon Fermi terus berfungsi tanpa akun.

## 3. Pelatih Kasus & Hambatan Gemini AI (Tingkat Pro)
Ketika Anda secara eksplisit mengetuk **Hasilkan Prompt Kasus** atau **Diagnosis Hambatan** di Quant Lab:
- **Generator Kasus Industri:** Hanya mengirimkan label industri yang Anda masukkan ke Firebase AI Logic (`gemini-2.5-flash`).
- **Pelatih Diagnostik Hambatan:** Hanya mengirimkan telemetri kinerja agregat anonim (mode, skor, latensi rata-rata dalam milidetik, bucket operasi terlemah) tanpa pengenal pribadi.

## 4. Google Play Billing
Langganan dalam aplikasi dan pembukaan kunci seumur hidup (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`) diproses secara eksklusif oleh Google Play Billing. Northfield Software LTD tidak pernah menerima atau menyimpan detail kartu pembayaran Anda.

## 5. Ekspor Data & Kontak
Anda dapat mengekspor atau mencadangkan riwayat latihan lokal dan pohon Fermi Anda kapan saja melalui CSV, TSV, PDF, atau JSON. Untuk pertanyaan privasi atau permintaan penghapusan data akun, hubungi **maanindersinghsidhu@gmail.com**.
