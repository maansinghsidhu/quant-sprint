# QuantSprint (`quant-sprint`)

Aplikasi #21 dari 150 · ID Paket: `com.northfield.quantsprint`

QuantSprint adalah studio latihan kecepatan matematika mental konsultasi tanpa jeda, kalkulator delta persentase, dan studio penentuan ukuran pasar Fermi terstruktur yang dirancang untuk wawancara kasus, meja perdagangan, dan penguasaan kuantitatif.

## Arsitektur & Identitas Visual
- **Arketipe Desain:** Terminal Keuangan Swiss (`#0066FF` aksen primer, `#00B87C` aksen sekunder, `#F7F8FA` permukaan terang, `#0C1117` permukaan gelap).
- **Tipografi:** Space Grotesk + JetBrains Mono (`tnum` angka tabular diaktifkan untuk semua metrik aritmatika dan pengatur waktu).
- **Papan Tombol & Telemetri:** Papan tombol numerik taktil kustom tanpa latensi dengan grafik sparkline latensi per pertanyaan secara langsung.
- **Superpower Asli Android:** Widget Glance 2×2 Sprint Harian 60s Layar Beranda & Pintasan Peluncur.

## Modul Utama
1. **Arena Papan Tombol Cepat Tanpa Krom:** Aritmatika Zetamac, delta persentase (`Δ%`), pertumbuhan majemuk (`CAGR` & Aturan 72), dan latihan pecahan ke persentase di seluruh tingkat kesulitan adaptif dari `L1` hingga `L4`.
2. **Meja Kerja Pohon Penentuan Ukuran Fermi:** Buku kerja estimasi pasar top-down dan bottom-up dengan validasi aljabar unit otomatis dan diagram simpul faktor interaktif.
3. **Lab Kuant & Pelatih AI:** Peta panas latensi operasi × kesulitan, generator prompt kasus industri Gemini `2.5-flash` & pelatih hambatan, serta ekspor CSV/TSV/PDF/JSON.
4. **Sinkronisasi Cloud & Play Billing v8:** Login Google Credential Manager opsional, Firebase Auth berlingkup penyewa (`quant-sprint-4ftto`) + Cloud Firestore bernama (`quant-sprint`), dan Play Billing (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`).

## Jaminan Privasi
- Nol iklan, nol pelacak perilaku, nol login wajib, dan nol izin waktu proses sensitif.
- Kebijakan Privasi Lengkap: [PRIVACY_POLICY.md](PRIVACY_POLICY.md) · [Kebijakan Web](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint)

## Membangun (Build)
```bash
./gradlew assembleDebug
```

---
© 2026 Northfield Software LTD. Hak cipta dilindungi undang-undang.
