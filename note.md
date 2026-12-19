# SkyStack — Güncel Geliştirme ve Test Notları

**Depo:** `umttasc52/gainway`  
**Dal:** `main`  
**Güncelleme:** 19.12.2026  
**Paket:** `com.app.skytack`

## Mevcut durum

- Oyun ve APK daha önce kullanıcı tarafından cihazda çalıştırılarak kontrol edildi.
- Ana menüde More Games ve Paylaş butonları kaldırıldı.
- Privacy Policy bağlantısı sade metin olarak gösterilir ve native `PrivacyActivity` ekranını açar.
- Gizlilik sayfası tam ekran açılacak şekilde düzenlendi.
- Banner ve geçiş reklamları kullanılmaya devam ediyor.
- Rewarded Ads özelliği tamamen kaldırıldı; oyun bu reklam türünü kullanmayacak.
- Gizlilik politikası: https://mobilprof.store/privacy/skystack/skystack.php
- Destek: support@mobilprof.store

## Bu temizlikte yapılanlar

1. `UtilsAdmob.java` içinden Rewarded Ads SDK sınıfları, alanları, yükleme/gösterme metotları ve ödül callback akışı kaldırıldı.
2. `UtilsAwv.java` içindeki Rewarded Ads JavaScript/console köprüsü kaldırıldı.
3. `strings.xml` içinden `enable_reward` ve `id_reward` kaynakları kaldırıldı.
4. Yazım hatalı ve kullanılmayan `app/src/main/assets/game/privarcypolicy.txt` dosyası silindi.
5. Banner, interstitial ve UMP izin akışı korundu.
6. Önceden kaldırılan More Games ve Paylaş menü butonları geri eklenmedi.

## CI kapsamı

`.github/workflows/android-ci.yml` statik kontrolleri çalıştırır:
- TOML, namespace, applicationId ve SDK ayarları.
- Java paket ve dosya yolu eşleşmeleri.
- Manifest Activity kaynakları.
- XML parse ve kaynak referansları.
- HTML içindeki yerel asset referansları.
- Oyun JavaScript dosyalarında `node --check`.

Bu workflow APK derlemesi, Android Lint veya gerçek cihaz testi değildir.

## Test listesi

- [ ] Son commit için GitHub Actions sonucunu doğrula.
- [ ] Yeni APK derle ve kur.
- [ ] Privacy Policy bağlantısının dokunmayla açıldığını ve tam ekran olduğunu doğrula.
- [ ] Oyunu başlat, oyna, kaybet ve yeniden başlat.
- [ ] Banner ve interstitial reklamların çalışmasını doğrula.
- [ ] UMP izin formu ve Privacy Options davranışını test et.
- [ ] Rewarded Ads ile ilgili kaynak veya çalışma zamanı hatası olmadığını doğrula.
- [ ] Farklı ekran boyutlarında menü, reklam ve gezinme alanlarını kontrol et.

## Yayın öncesi

- [ ] Android 15/16 edge-to-edge davranışını incele.
- [ ] Gizlilik politikasını gerçek SDK veri işleme davranışıyla eşleştir.
- [ ] Play Console Data Safety beyanını tamamla.
- [ ] Yayın öncesi versionCode değerini artır.
- [ ] Release APK/AAB ve temiz kurulum/güncelleme testlerini yap.

## Teknik bilgiler

- Namespace / applicationId: `com.app.skytack`
- minSdk 23, compileSdk 36, targetSdk 36
- Android reklam SDK'sı banner ve interstitial için tutuluyor.
- UMP SDK'sı izin yönetimi için tutuluyor.
- Projede standart Gradle Wrapper/build dosyaları bulunmadığından CI'nin APK derlediği varsayılmamalı.

**Durum:** Kaynak temizliği GitHub'a gönderildi. CI ve cihaz testleri ayrıca doğrulanmalı.
