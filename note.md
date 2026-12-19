# SkyStack — Kalan Geliştirme ve Test Notları

**Depo:** `umttasc52/gainway`  
**Dal:** `main`  
**Güncelleme:** 19.12.2026  
**Paket:** `com.app.skytack`

## Kalan testler

- [ ] UMP izin formunun neden gösterilmediğini kontrol et. Şu ana kadar uygulamada izin ekranı çıkmadı.
- [ ] Android 15/16 edge-to-edge davranışını test et. Henüz test edilmedi.

## Teknik bilgiler

- Namespace / applicationId: `com.app.skytack`
- minSdk 23, compileSdk 36, targetSdk 36
- Reklam SDK'sı banner ve interstitial reklamlar için kullanılıyor.
- UMP SDK'sı izin yönetimi için projede tutuluyor.
- Rewarded Ads tamamen kaldırıldı.
- CI workflow statik kontroller yapar; APK derlemesi veya gerçek cihaz testi yapmaz.

**Durum:** APK oluşturuldu ve tek cihazda çalıştığı doğrulandı. Oyun, menü, reklamlar ve uygulama işlevleri çalışıyor; uygulamaya yansıyan hata görülmedi.