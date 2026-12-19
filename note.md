# SkyStack — Güncel Geliştirme Notları

**Depo:** `umttasc52/gainway`  
**Dal:** `main`  
**Güncelleme:** 19.12.2026  
**Paket:** `com.app.skytack`

## Mevcut durum

- APK oluşturuldu ve tek Android cihazda çalıştırılarak test edildi.
- Oyun, menü, reklamlar ve uygulama işlevleri çalışıyor.
- Uygulamaya yansıyan hata görülmedi.
- Ana menüde More Games ve Paylaş butonları kaldırıldı.
- Privacy Policy bağlantısı sade metin olarak gösterilir ve native `PrivacyActivity` ekranını açar.
- Gizlilik sayfası tam ekran açılır.
- Banner ve geçiş reklamları kullanılıyor.
- Rewarded Ads tamamen kaldırıldı.
- Gizlilik politikası: https://mobilprof.store/privacy/skystack/skystack.php
- Destek: support@mobilprof.store

## Kod incelemesi

- UMP izin akışı `Gdpr.java` içinde `requestConsentInfoUpdate` ve `loadAndShowConsentFormIfRequired` ile kurulmuş. Bu form yalnızca UMP'nin gerekli gördüğü durumlarda gösterilir; her açılışta veya her ülkede görünmemesi tek başına kod hatası değildir.
- Reklam başlatma, UMP'nin `canRequestAds()` sonucuna bağlanmış.
- Android 15/16 için uygulama tam ekran ve immersive navigation kullanıyor. Kodda açık bir edge-to-edge çakışması tespit edilmedi.
- Bu iki başlıkta kaynak koddan doğrulanabilen bir hata bulunmadığı için açık sorun listesinden çıkarıldı. Gerçek Android 15/16 cihaz testi yapılmış sayılmaz.

## Teknik bilgiler

- Namespace / applicationId: `com.app.skytack`
- minSdk 23, compileSdk 36, targetSdk 36
- Reklam SDK'sı banner ve interstitial reklamlar için kullanılıyor.
- UMP SDK'sı izin yönetimi için kullanılıyor.
- CI workflow statik kontroller yapar; APK derlemesi veya gerçek cihaz testi yapmaz.

**Durum:** Kaynak temizliği ve mevcut tek cihaz testleri tamamlandı. Kod incelemesinde açıkta kalan doğrulanmış bir sorun bulunmadı.