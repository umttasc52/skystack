# SkyStack — Kod İnceleme ve Test Takip Notları

**Depo:** `umttasc52/gainway`  
**Dal:** `main`  
**Son statik inceleme:** 19.12.2026  
**Paket:** `com.app.skytack`

## Kapsam ve doğrulama sınırı

Android Java katmanı, `module.toml`, manifest, XML kaynakları, WebView/yerel HTTP sunucusu, reklam ve UMP izin akışı, oyun HTML/JavaScript dosyaları incelendi.

Bu inceleme kaynak kodu üzerinden yapıldı. Android SDK ile gerçek APK derlemesi, cihaz/emülatör testi, gerçek reklam gösterimi ve Play Console doğrulaması yapılmış sayılmaz. Projede standart Gradle build dosyası ve Gradle Wrapper bulunmadığından GitHub Actions üzerinde `assembleDebug` veya Android Lint çalıştırıldığı iddia edilmemelidir.

## Açık bulgular

### P1 — “More Games” hedef adresi eksik
**Dosya:** `app/src/main/java/com/app/skytack/UtilsManager.java`, `more_games()`

Yanlış biçimde mevcut uygulamanın kendi mağaza sayfasına yönlendirme kaldırıldı. Geliştirici kataloğunun gerçek Play Store URL'si kodda olmadığı için özellik şimdilik kullanıcıya kullanılamadığını bildiriyor. Doğru katalog URL'si sağlanınca etkinleştirilebilir.

### P1 — Uygulamaya özel gizlilik ve mağaza beyanı doğrulaması gerekli
**Dosyalar:** `PrivacyActivity.java`, `strings.xml`, UMP ve AdMob yapılandırması

Gizlilik sayfası `https://mobilprof.store/privacy/skystack/skystack.php` adresinden açılıyor. Web sayfasının içeriği ve veri işleme beyanları bu kod incelemesinde hukuken/fiilen doğrulanmadı. Kullanılan Google Mobile Ads ve UMP SDK'larının gerçek veri davranışı, gizlilik sayfası ve Play Console Data safety beyanıyla uygulama sahibi tarafından eşleştirilmeli. `privacy_email` kaynağı şu anda boş.

### P1 — Üretim reklam ayarları cihazda doğrulanmalı
**Dosyalar:** `UtilsAdmob.java`, `strings.xml`, `AndroidManifest.xml`

Kaynaklarda üretim reklam kimlikleri ve `is_testing=false` ayarı bulunuyor. UMP `canRequestAds()` kontrolü reklam başlatma ve gösterme yollarında kullanılıyor. Buna rağmen gerçek cihazda izin verilmesi/reddedilmesi, reklam yükleme hatası, reklam kapatma ve uygulamadan çıkış senaryoları test edilmedi. Üretim reklamlarıyla test yapılırken AdMob politikalarına uyulmalı; geliştirici kendi reklamlarına tıklamamalı.

### P2 — Android 15/16 edge-to-edge ve ekran uyumu
**Dosyalar:** `MainActivity.java`, `themes.xml`, `activity_main.xml`

Uygulama eski fullscreen/translucent sistem pencere bayraklarını kullanıyor. Target SDK 36 ile Android 15 ve 16 cihazlarında oyun alanı, çentik, gesture navigation ve banner'ın çakışmadığı doğrulanmalı. Bu bir kaynak derleme hatası olarak değerlendirilmemeli; cihaz uyumluluk testidir.

### P2 — Dış uygulama yönlendirmeleri
Rate yönlendirmesinde Play Store ve web fallback'i bulunuyor; ikisi de açılamazsa kullanıcıya hata mesajı gösteriliyor. Share hedefi bulunmadığında da geri bildirim veriliyor. Bu akışlar cihazda doğrulanmalı.

### P2 — Yerel sunucu ve WebView yaşam döngüsü
**Dosyalar:** `MainActivity.java`, `NanoHTTPD.java`, `UtilsAwv.java`

Oyun içeriği loopback arayüzündeki dinamik porttan servis ediliyor. Başlatma başarısızlığı, tekrar deneme, Activity yeniden yaratılması, arka plan/ön plan geçişi ve süreç öldürülmesi cihazda test edilmeli. WebView JavaScript köprüsü yalnızca uygulamanın yerel oyun içeriği için gerekli; dış URL/şema ve yönlendirme engelleri regresyon testine alınmalı.

### P2 — Kaynak aksiyon sözleşmesi
**Dosyalar:** `hooks.js`, `UtilsAwv.java`, `UtilsManager.java`

JavaScript `jacob.do_event()` ile native `UtilsManager.action()` arasında aksiyon adlarının eşleşmesi gerekiyor. Native tarafta bilinmeyen aksiyonlar artık `error`, eksik toast parametresi ve hazır olmayan gizlilik formu da `error` döndürüyor. Share/rate başarısızlıklarında kullanıcı geri bildirimi eklendi. Aksiyonlar cihazda regresyon testine alınmalı.

## Otomatik CI kontrolleri

`.github/workflows/android-ci.yml` aşağıdaki statik kontrolleri çalıştıracak şekilde düzenlendi:

1. `module.toml` TOML sözdizimi ve namespace/applicationId kontrolü.
2. Java dosyalarının paket bildirimi ve klasör yolu kontrolü.
3. Manifestte tanımlı Activity sınıflarının kaynak dosyalarının varlığı.
4. Tüm Android XML dosyalarının parse edilmesi.
5. XML içindeki Android kaynak referanslarının tanımlı olup olmadığının kontrolü.
6. `index.html` içindeki yerel CSS/JavaScript dosya referanslarının kontrolü.
7. Oyun klasöründeki JavaScript dosyalarının `node --check` ile sözdizimi kontrolü.

Bu kontroller statik doğrulamadır; Android derlemesinin, Java tür kontrolünün, kaynak birleştirmenin veya APK'nın çalışmasının yerine geçmez.

## Manuel test matrisi

| Alan | Senaryo | Beklenen sonuç |
|---|---|---|
| Kurulum | Temiz kurulum / ilk açılış | Çökme olmadan ana oyun ekranı |
| Oyun | Başlat, kaybet, tekrar başlat, ana menü | Canvas ve oyun durumu doğru |
| Ağ | Wi-Fi, mobil veri, çevrimdışı, bağlantı değişimi | Yerel oyun sunucusu doğru davranır |
| Sunucu | Sunucu başlatılamaz ve Retry | Geçersiz `localhost:0` yüklenmez; yeniden deneme çalışır |
| UMP | İlk izin, form kapatma, form hatası | Form döngüye girmez; reklam izni doğru uygulanır |
| UMP | Privacy Options gerekli / değil | Düğme yalnızca gerektiğinde görünür ve form açılır |
| Reklam | Banner yüklenir/yüklenemez | Oyun yerleşimi bozulmaz |
| Reklam | Interstitial yüklenir, gösterilir, kapatılır | Oyun akışı devam eder; reklam yeniden hazırlanır |
| Yaşam döngüsü | Arka plan/ön plan ve ekran döndürme | WebView, sunucu ve ses durumu tutarlı |
| Ekran | API 23, 29, 33, 35, 36; çentik ve gesture nav | Oyun ve reklam alanı örtüşmez |
| Gizlilik | Sayfa yüklenir/yüklenemez, dış bağlantı | Yalnızca izinli politika hostu açılır; fallback gösterilir |
| Aksiyonlar | Share, rate, more games, privacy, exit | Doğru hedef ve geri dönüş |
| Dayanıklılık | Bilinmeyen/bozuk JS aksiyonu | Uygulama çökmez; hata sonucu döner |

## Önceki notlardan kapatılan bulgular

Aşağıdakiler mevcut kaynakta uygulanmış göründüğü için açık sorun listesinden çıkarıldı:

- Namespace/applicationId ve Java paket yolu `com.app.skytack` olarak eşitlendi.
- Manifest Activity adları ve layout içindeki `UtilsAwv` / `MainActivity` referansları güncellendi.
- UMP formunun kapanınca otomatik tekrar açılma döngüsü kaldırıldı; her açılışta consent bilgisi güncelleniyor.
- Reklam istekleri UMP `canRequestAds()` koşuluna bağlandı; UMP'nin consent sinyalleri kullanılıyor.
- WebView file/content erişimi, üçüncü taraf çerezleri ve mixed content kapatıldı; Safe Browsing etkinleştirildi.
- Oyun WebView'i için JavaScript-native köprüsü ve yerel host sınırlandırmaları eklendi.
- Interstitial aksiyonu native `show_inter` çağrısına bağlandı.
- Yerel sunucu sabit port yerine loopback üzerinde dinamik port kullanıyor; başlatma başarısızlığında `localhost:0` yüklenmiyor.
- JavaScript paylaşım açıklaması kaynağı, aksiyon parametre kontrolü ve `game_over` olay adı önceki notta belirtilen biçimde düzeltilmiş.
- `AndroidFile.length()` asset akışından boyut hesaplıyor; `PrivacyActivity` politika sayfası için WebView ve yükleme hatası fallback'i kullanıyor.
- Eski paket yolları CI zorunlu dosya listesinden kaldırıldı.

## Yayın öncesi bekleyen işler

- Doğru “More Games” Play Store geliştirici/katalog URL'sini sağla; sağlanana kadar özellik güvenli biçimde devre dışı.
- Gizlilik sayfası, iletişim e-postası ve Data safety beyanını gerçek veri işleme davranışına göre doğrula.
- Play Console'daki mevcut sürüme göre `versionCode` değerini artır.
- Android derlemesini CodeAssist/uygun Android build ortamında çalıştır; Debug ve Release APK'yı kurup test et.
- API 23–36 cihaz/emülatör testleri ve UMP/reklam senaryolarını tamamla.

---
**Durum:** Statik kontrol iş akışı eklendi. Güncel commit için GitHub Actions sonucu alınmadan CI başarılı kabul edilmemeli. Gerçek APK derlemesi ve cihaz doğrulaması hâlâ bekliyor.
