# SkyStack — Geliştirme Notları

**Depo:** `umttasc52/skystack`  
**Dal:** `main`  
**Paket:** `com.app.skytack`

## Teknik bilgiler

- Namespace / applicationId: `com.app.skytack`
- minSdk 23, compileSdk 36, targetSdk 36
- Reklam SDK'sı: banner ve interstitial
- İzin yönetimi: Google UMP
- Gizlilik politikası: https://mobilprof.store/privacy/skystack/skystack.php
- Destek: support@mobilprof.store

## Açık konular

- R8 ve resource shrinking ayarlarının gerçek Android release build yapılandırmasında değerlendirilmesi. WebView JavaScript bridge için keep kuralı mevcut; Gradle build dosyaları depoda bulunmadığından minify ayarı doğrulanamıyor.
- Android 15/16 dahil farklı Android sürümlerinde edge-to-edge davranışının cihaz/emülatör testi.
- Oyun için otomatik testler: stack çarpışma/kesme geometrisi, sıfır ve yüksek skor, hızlı ardışık dokunma, arka plana alma/geri dönme ve yön değişimi.
- NanoHTTPD için istek boyutu/başlık sınırları, path traversal ve hata durumlarının güvenlik testi.
- WebView JavaScript bridge iframe'lerde de görünür. Güvenilmeyen frame içeriği eklenmesi halinde bridge erişimini sınırlandıran origin kontrollü bir mimari değerlendirilmelidir.
- AdMob/UMP canlı davranışı, test reklam cihazı, EEA/UK izin akışı ve gizlilik seçeneklerinin gerçek cihazlarda doğrulanması.

**Not:** CI statik kontroller yapar; APK derlemesi ve gerçek cihaz testi yapmaz.
