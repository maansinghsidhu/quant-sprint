# QuantSprint (`quant-sprint`)

Uygulama #21 / 150 · Paket Kimliği: `com.northfield.quantsprint`

QuantSprint, vaka mülakatları, işlem masaları ve nicel uzmanlık için tasarlanmış gecikmesiz bir danışmanlık zihinsel matematik hız antrenmanı, yüzde değişim hesaplayıcı ve yapılandırılmış Fermi pazar büyüklüğü belirleme stüdyosudur.

## Mimari ve Görsel Kimlik
- **Tasarım Arketipi:** İsviçre Finans Terminali (`#0066FF` birincil vurgu, `#00B87C` ikincil vurgu, `#F7F8FA` açık yüzey, `#0C1117` koyu yüzey).
- **Tipografi:** Space Grotesk + JetBrains Mono (`tnum` tablo rakamları tüm aritmetik metrikler ve zamanlayıcılar için etkinleştirilmiştir).
- **Tuş Takımı ve Telemetri:** Soru başına canlı gecikme mini grafikleri (sparklines) içeren özel dokunsal sıfır gecikmeli sayısal tuş takımı.
- **Yerel Android Süper Gücü:** Glance 2×2 Ana Ekran Günlük 60sn Sprint Widget'ı ve Başlatıcı Kısayolları.

## Çekirdek Modüller
1. **Kromsuz Hızlı Ateş Tuş Takımı Arenası:** Zetamac aritmetiği, yüzde değişim (`Δ%`), bileşik büyüme (`CAGR` ve 72 Kuralı) ve `L1` ile `L4` arası uyarlamalı zorluk seviyelerinde kesirden yüzdeye alıştırmalar.
2. **Fermi Boyutlandırma Ağacı Çalışma Tezgahı:** Otomatik birim cebiri doğrulaması ve interaktif faktör düğümü diyagramları içeren yukarıdan aşağıya ve aşağıdan yukarıya pazar tahmini çalışma kitapları.
3. **Quant Lab ve Yapay Zeka Koçu:** İşlem × zorluk gecikme ısı haritası, Gemini `2.5-flash` sektör vakası komut istemi üreteci ve darboğaz koçu, ayrıca CSV/TSV/PDF/JSON dışa aktarımı.
4. **Bulut Senkronizasyonu ve Play Billing v8:** İsteğe bağlı Google Credential Manager oturum açma, kiracı kapsamlı Firebase Auth (`quant-sprint-4ftto`) + adlandırılmış Cloud Firestore (`quant-sprint`) ve Play Billing (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`).

## Gizlilik Garantisi
- Sıfır reklam, sıfır davranışsal izleyici, sıfır zorunlu oturum açma ve sıfır hassas çalışma zamanı izni.
- Tam Gizlilik Politikası: [PRIVACY_POLICY.md](PRIVACY_POLICY.md) · [Web Politikası](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint)

## Derleme (Build)
```bash
./gradlew assembleDebug
```

---
© 2026 Northfield Software LTD. Tüm hakları saklıdır.
