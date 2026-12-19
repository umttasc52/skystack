# SkyStack — Güncel Geliştirme Notları

**Depo:** `umttasc52/skystack`  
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

- UMP izin akışı `Gdpr.java` içinde `requestConsentInfoUpdate` ve `loadAndShowConsentFormIfRequired` ile kurulmuş. Form yalnızca UMP'nin gerekli gördüğü durumlarda gösterilir.
- Reklam başlatma, UMP'nin `canRequestAds()` sonucuna bağlanmış.
- Android 15/16 için uygulama tam ekran ve immersive navigation kullanıyor. Kaynak kodda açık bir edge-to-edge çakışması tespit edilmedi.
- Kaynak kod incelemesinde doğrulanmış açık bir hata bulunmuyor.

## Teknik bilgiler

- Namespace / applicationId: `com.app.skytack`
- minSdk 23, compileSdk 36, targetSdk 36
- Reklam SDK'sı banner ve interstitial reklamlar için kullanılıyor.
- UMP SDK'sı izin yönetimi için kullanılıyor.
- CI workflow statik kontroller yapar; APK derlemesi veya gerçek cihaz testi yapmaz.

## İyileştirme ve ek doğrulama

- Release yapılandırmasında `minifyEnabled=false` ve `shrinkResources=false`; yayın paketi boyutu ve tersine mühendislik direnci için R8/resource shrinking değerlendirilmelidir. Önce gerekli WebView/JavascriptInterface ve SDK keep kuralları test edilmelidir.
- Android 15/16 dahil farklı Android sürümlerinde edge-to-edge davranışı gerçek cihaz/emülatörlerde doğrulanmalıdır.
- Manifest'te `allowBackup=true`; yedeklenecek veriler ve Android 12+ data extraction kuralları bilinçli şekilde tanımlanmalıdır.
- Oyun kodunda otomatik test yok. Stack çarpışma/kesme geometrisi, sıfır skor, çok yüksek skor, hızlı ardışık dokunma, arka plana alma/geri dönme ve yön değişimi senaryoları test edilmelidir.
- Yerel HTTP sunucusu yalnızca loopback'e bağlanıyor. NanoHTTPD sürümü, istek boyutu/başlık sınırları, path traversal ve hata durumları ayrıca güvenlik testinden geçirilmelidir.
- WebView JavaScript köprüsü iframe'lerde de görünür. İleride güvenilmeyen harici içerik eklenirse native köprü erişimi riski oluşabilir; yalnızca güvenilen içerik yüklenmelidir.
- AdMob/UMP canlı davranışı, test reklam cihazı, EEA/UK izin akışı, gizlilik seçenekleri ve reklam retry senaryoları gerçek cihazlarda doğrulanmalıdır.

**Durum:** Kaynak kod düzeltmeleri tamamlandı. CI statik kontrolleri ve JavaScript sözdizimi kontrolü başarılı. CI APK derlemediğinden Android derlemesi, reklam SDK çalışma zamanı ve farklı cihazlarda testler ayrıca yapılmalıdır.
