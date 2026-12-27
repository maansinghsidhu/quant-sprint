# Gizlilik Politikası — QuantSprint

**Yürürlük Tarihi:** 27 Aralık 2026  
**Yayıncı:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Kanonik Politika URL'si:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint

## 1. Çevrimdışı Öncelikli (Offline-First) ve Sıfır Takip Mimarisi
QuantSprint (`com.northfield.quantsprint`), çevrimdışı öncelikli bir nicel eğitim stüdyosu olarak tasarlanmıştır. Tüm sprint seturumları, uyarlamalı zorluk havuzları, Fermi pazar büyüklüğü ağaçları ve enstrüman tercihleri, Android Room ve Preferences DataStore kullanılarak cihazınızda yerel olarak depolanır.

- **Üçüncü Taraf Reklam Ağı Yoktur:** QuantSprint sıfır reklam gösterir ve herhangi bir üçüncü taraf reklam SDK'sı veya davranışsal analitik izleyicisi içermez.
- **Sıfır Hassas İzin:** QuantSprint konum, kamera, kişiler, mikrofon veya depolama çalışma zamanı izni talep etmez.

## 2. İsteğe Bağlı Bulut Senkronizasyonu (Pro Katmanı)
Bulut senkronizasyonu kesinlikle isteğe bağlıdır ve varsayılan olarak devre dışıdır:
- Ayarlar'da Google Credential Manager ile oturum açmayı seçerseniz, kimlik doğrulama Firebase Authentication (`tenantId: quant-sprint-4ftto`) aracılığıyla yönetilir ve Cloud Firestore (`quant-sprint` veritabanı) içindeki sahibi kapsamındaki belgelerinizle kesin olarak senkronize edilir.
- İstediğiniz zaman oturumu kapatabilirsiniz; temel çevrimdışı alıştırmalar ve Fermi ağaçları bir hesap olmadan çalışmaya devam eder.

## 3. Gemini Yapay Zeka Vaka ve Darboğaz Koçu (Pro Katmanı)
Quant Lab'de açıkça **Vaka Komut İstemi Oluştur** veya **Darboğazları Teşhis Et** öğesine dokunduğunuzda:
- **Sektör Vakası Üreteci:** Yalnızca girdiğiniz sektör etiketini Firebase AI Logic'e (`gemini-2.5-flash`) gönderir.
- **Darboğaz Teşhis Koçu:** Hiçbir kişisel tanımlayıcı içermeyen, yalnızca anonimleştirilmiş ve birleştirilmiş performans telemetrisini (mod, puan, milisaniye cinsinden ortalama gecikme, en zayıf işlem demeti) gönderir.

## 4. Google Play Billing (Google Play Faturalandırma)
Uygulama içi abonelikler ve ömür boyu kilit açma işlemleri (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`), yalnızca Google Play Billing aracılığıyla işlenir. Northfield Software LTD, ödeme kartı bilgilerinizi asla almaz veya saklamaz.

## 5. Veri Dışa Aktarma ve İletişim
Yerel alıştırma geçmişinizi ve Fermi ağaçlarınızı istediğiniz zaman CSV, TSV, PDF veya JSON aracılığıyla dışa aktarabilir veya yedekleyebilirsiniz. Gizlilik soruları veya hesap verisi silme talepleri için **maanindersinghsidhu@gmail.com** adresine ulaşın.
