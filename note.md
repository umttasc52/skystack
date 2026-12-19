# SkyStack — Güncel Geliştirme ve Test Takip Notları

**Depo:** `umttasc52/gainway`  
**Dal:** `main`  
**Güncelleme:** 19.12.2026  
**Paket:** `com.app.skytack`

## Güncel durum

- Oyun ve APK daha önce kullanıcı tarafından çalıştırılarak kontrol edildi.
- WebView / yerel oyun sunucusu, paylaşım, puanlama ve çıkış akışları kullanıcı tarafından test edildi.
- Banner ve geçiş reklamları yapılandırılmış durumda. UMP izin ekranının cihazda görünme davranışı ayrıca doğrulanmalı.
- Gizlilik sayfası URL'si: https://mobilprof.store/privacy/skystack/skystack.php
- Destek e-postası: support@mobilprof.store
- Ana menüde, oyun alanının en altında ve native banner reklamın hemen üstünde sade, çerçevesiz **Privacy Policy** metni bulunacak. Metne dokunulduğunda native PrivacyActivity açılacak.
- **More Games özelliği uygulamadan tamamen kaldırıldı.** Ana menü, JavaScript köprüsü ve native Java aksiyonunda bu özelliğe ait kod bulunmamalı.

## Bu güncellemede yapılanlar

1. Ana menüdeki More Games metni/butonu ve callback kaldırıldı.
2. `hooks.js` içindeki `btn_more` → `show_more` yönlendirmesi kaldırıldı.
3. `UtilsManager.java` içindeki `show_more` aksiyonu ve geliştirici kataloğunu açan `more_games()` metodu kaldırıldı.
4. Gizlilik kontrolü çerçevesiz CreateJS metni olarak düzenlendi; buton arka planı, kutusu ve kenarlığı yok.
5. Gizlilik metni `btn_privacy` olayıyla mevcut native `PrivacyActivity` ekranını açar.
6. Paylaşım metnindeki satır sonları `\n` olacak şekilde düzeltildi.

## Otomatik CI kapsamı

`.github/workflows/android-ci.yml` statik kontrolleri çalıştırır:

- `app/module.toml` TOML, namespace, applicationId ve SDK değerleri.
- Java paket bildirimi ve klasör yolu.
- Manifest Activity sınıflarının kaynak dosyaları.
- Android XML parse ve kaynak referansları.
- `index.html` içindeki yerel asset referansları.
- Oyun JavaScript dosyalarında `node --check`.

Bu iş akışı APK derlemesi, Android Lint veya gerçek cihaz testi değildir. Son CI sonucu ayrıca kontrol edilmelidir.

## Kalan işler

### Öncelikli
- [ ] Son commit için GitHub Actions statik kontrolünün başarılı olduğunu doğrula.
- [ ] Yeni APK'yı CodeAssist / uygun Android build ortamında oluştur.
- [ ] Ana menüde Privacy Policy metninin banner reklamın üstünde göründüğünü ve dokunmayla gizlilik sayfasını açtığını test et.
- [ ] More Games metni, butonu veya yönlendirmesinin uygulamanın hiçbir yerinde kalmadığını doğrula.
- [ ] UMP consent formunun ilk açılış, form kapatma ve izin durumu senaryolarını gerçek cihazda test et.
- [ ] Banner ve interstitial reklamların farklı ekran boyutlarında oyun alanını kapatmadığını test et.

### Yayın öncesi
- [ ] Android 15/16 edge-to-edge ve gesture navigation uyarısını cihazlarda incele.
- [ ] Gizlilik sayfası içeriğini AdMob/UMP veri işleme davranışıyla eşleştir.
- [ ] Play Console Data safety beyanını gerçek SDK davranışına göre tamamla.
- [ ] Play Store'a gönderilecek sürümden önce versionCode değerini artır.
- [ ] Release APK/AAB, temiz kurulum ve güncelleme senaryolarını test et.

## Test matrisi

| Alan | Senaryo | Beklenen sonuç |
|---|---|---|
| Ana menü | Privacy Policy metni | Çerçevesiz, sade metin; banner reklamın hemen üstünde |
| Gizlilik | Metne dokunma | PrivacyActivity ve politika sayfası açılır |
| More Games | Ana menü ve native aksiyonlar | Özellik ve yönlendirme bulunmaz |
| Oyun | Başlat, kaybet, tekrar başlat | Oyun akışı normal |
| Paylaş | Paylaşım menüsünü aç | Uygulama adı, açıklama ve mağaza bağlantısı satır satır |
| Puanlama | Play Store yok / var | Mağaza veya web fallback'i |
| Reklam | Banner yüklenir/yüklenemez | Oyun yerleşimi bozulmaz |
| UMP | Consent ve Privacy Options | İzin durumuna uygun form davranışı |
| Çıkış | Geri / çıkış | Onay penceresi açılır |
| Ekran | Farklı çözünürlük ve sistem gezinmesi | Metin ve reklam çakışmaz |

## Teknik notlar

- Namespace ve applicationId: `com.app.skytack`.
- `minSdk=23`, `compileSdk=36`, `targetSdk=36`.
- Projede standart Gradle Wrapper/build dosyaları bulunmadığından CI'nin APK derlediği varsayılmamalı.
- Gizlilik URL'si uygulamada `PrivacyActivity` tarafından açılır; ana menüden erişim CreateJS `btn_privacy` → JavaScript bridge `show_privacy` akışını kullanır.
- AdMob üretim reklam kimlikleri etkin. Gerçek reklam testlerinde kendi reklamlarına tıklanmamalı.

---
**Durum:** Kaynak değişiklikleri gönderildiğinde CI sonucu ayrıca doğrulanacak. APK'nın yeni sürümünde ana menü gizlilik bağlantısı ve More Games kaldırılması cihazda test edilmelidir.
