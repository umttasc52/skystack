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

- NanoHTTPD istek boyutu ve başlık sınırlarının kod seviyesinde sertleştirilmesi; hata durumlarının güvenlik testleri.
- WebView JavaScript bridge tüm frame'lerde erişilebilir. Oyun işlevleri korunarak bridge erişimini güvenilir origin ile sınırlandıran bir mimariye geçiş.

**Not:** CI statik kontroller yapar; APK derlemesi ve gerçek cihaz testi yapmaz.
