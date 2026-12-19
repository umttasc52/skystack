# SkyStack Android Kod İnceleme Notları

**İncelenen kaynak:** `skystack/` dizini, GitHub `main` dalı  
**İnceleme tarihi:** 19.12.2026  
**Kapsam:** Android/Java katmanı, Gradle yapılandırması, manifest ve kaynak XML'leri, WebView/yerel HTTP sunucusu, HTML5 oyun JavaScript dosyaları, reklam/izin/gizlilik akışı.

> Bu çalışma statik kod incelemesidir. Android SDK ile temiz derleme, cihaz testi, Play Console doğrulaması ve gerçek reklam/izin akışı testi bu inceleme sırasında çalıştırılmadı. Bu nedenle derleme veya çalışma zamanı başarısı iddia edilmemektedir.

## 1. Öncelikli sorunlar

### P0 — GDPR / UMP izin akışı hatalı
**Dosya:** `app/src/main/java/com/company/game/Gdpr.java`

- İzin formu kapatıldığında `loadForm()` tekrar çağrılıyor. Formun gösterilmesi için gerekli koşul devam ediyorsa kullanıcı formu tekrar tekrar görebilir.
- `already_viewed_gdpr=true` değeri form kapatılmadan hemen sonra değil, `show()` çağrısından hemen sonra kaydediliyor. Kullanıcının gerçekten tamamladığı/karar verdiği garanti edilmiyor.
- Consent info güncelleme ve form yükleme hataları boş bırakılmış; hata halinde uygulamanın reklam davranışı tanımlanmamış.
- UMP'nin güncel önerilen akışıyla uyumlu şekilde her uygulama açılışında consent bilgisi güncellenmeli, `canRequestAds()` kontrol edilmeli ve gizlilik seçenekleri gerektiğinde yeniden açılabilmeli.
- `UtilsAdmob.gdpr_personalized_ads()` içinde `IABTCF_VendorConsents` değeri `npa` parametresi olarak kullanılıyor. Bu anahtar vendor-consent bit dizgesidir; AdMob'un beklediği kişiselleştirilmemiş reklam işareti gibi doğrudan kullanılması doğru değil. UMP/AdMob entegrasyonu resmi yönergeye göre yeniden kurulmalı.

**Öneri:** GDPR sınıfını UMP'nin güncel örnek akışına göre yeniden yaz; form kapandı diye kalıcı "görüldü" bayrağı koyma; reklam isteğini consent durumuna bağla; hata ve yeniden deneme davranışını belirle.

### P0 — Gizlilik politikası uygulamaya ait değil
**Dosya:** `app/src/main/assets/game/privarcypolicy.txt`

- Metinde "Dummy" oyunu, "website" ve genel/şablon ifadeleri bulunuyor.
- "Data Protection Act" gibi bağlamı belirsiz eski ifadeler var.
- Reklam/analitik SDK'larının hangi verileri işlediği, amaçları, saklama/paylaşım, kullanıcı hakları ve iletişim bilgileri uygulamaya özgü ve doğrulanabilir biçimde açıklanmıyor.
- Metin, mevcut uygulamanın gerçek veri toplama davranışıyla karşılaştırılmamış.

**Öneri:** Gerçek SDK ve veri akışına göre uygulamaya özel politika hazırlanmalı. Play Console Data safety beyanı ile birebir tutarlı olmalı. Bu metin hukuki inceleme olmadan yayına alınmamalı.

### P1 — Paylaşım metninde kaynak ID'si yazdırılıyor
**Dosya:** `app/src/main/java/com/company/game/UtilsManager.java`, `share()`

Kodda `R.string.share_description` kullanılmış; bu kaynak metni değil kaynak ID'sini döndürür. `activity.getString(R.string.share_description)` veya `getResources().getString(...)` kullanılmalı.

### P1 — JavaScript aksiyon ayrıştırması çökebilir
**Dosya:** `UtilsManager.java`, `action(String query)`

- `query.split("\\\\|")` sonrasında `show_toast` için doğrudan `action[1]` okunuyor.
- Eksik/bozuk parametreyle çağrılırsa `ArrayIndexOutOfBoundsException` oluşabilir.
- Bilinmeyen aksiyonlarda sessizce "ok" dönüyor; hatalı çağrıların takibi zor.

**Öneri:** Null/boş girdi, parametre sayısı ve izin verilen aksiyonlar doğrulanmalı; bilinmeyen aksiyon için kontrollü hata/log dönülmeli.

### P1 — "Daha fazla oyun" bağlantısı yanlış
**Dosya:** `UtilsManager.java`, `more_games()`

"More games" aksiyonu mevcut uygulamanın kendi Play Store sayfasını açıyor. Geliştirici/oyun kataloğu bağlantısı veya doğru geliştirici sayfası kullanılmalı.

### P1 — Oyun JavaScript olay adında yazım hatası
**Dosyalar:** `assets/game/classes/CGame.js`, `assets/game/hooks.js`

- Oyun bitince `CGame.js` `gradle.event('game_over')` gönderiyor.
- `hooks.js` tarafında `grame_over` kontrol ediliyor.
- Dolayısıyla bu olay için yazılmış dal hiçbir zaman çalışmıyor.

**Öneri:** İki tarafta aynı olay adı kullanılmalı; olay adları sabit/merkezi tanımlanmalı.

## 2. Önemli teknik ve yaşam döngüsü riskleri

### Yerel HTTP sunucusu ve Activity yaşam döngüsü
**Dosya:** `MainActivity.java`

- Yerel sunucu `unique_id` metadata değerinden port alıyor; şu an manifestte değer `8041`. Port doluysa başlatma başarısız olabilir. Başlatma başarısız olsa da sonraki akış `localhost:0` adresini yüklemeye çalışabilir.
- `isStarted` static değişkeni ile sunucu nesnesinin Activity örneği birlikte yönetiliyor. Activity yeniden yaratma/çoklu örnek/arka plandan dönüş senaryolarında sunucu durumu ve portun tutarlılığı test edilmeli.
- `onDestroy()` sunucuyu durdurup static bayrağı sıfırlıyor; yapılandırma değişiminde gereksiz sunucu yeniden başlatmaları veya kısa süreli erişim hataları oluşabilir.
- `isInternetAvailable()` DNS çözümlemesini internet testi olarak kullanıyor; ayrıca mevcut akışta kullanılmıyor. `isConnectionAvailable()` ise yalnızca ağ bağlantısının varlığını ölçer, gerçek internet erişimini garanti etmez.
- `onSaveInstanceState()` ve `onRestoreInstanceState()` içinde WebView nesnesinin hazır olduğu varsayılıyor.

**Öneri:** Sunucu başlatma başarısı açıkça kontrol edilmeli; port dinamik seçilmeli veya çakışma için retry olmalı; sunucu sahipliği Activity yerine kontrollü bir lifecycle bileşenine alınmalı. WebView state çağrılarında null/başlatılma kontrolü eklenmeli.

### WebView güvenlik ayarları
**Dosya:** `UtilsAwv.java`

- JavaScript açık; ayrıca `setAllowAccessFromFileUrls(..., true)` ile file URL'lerinden erişim yetkileri açılıyor.
- Üçüncü taraf çerezleri açık.
- Oyun içeriği yerel sunucudan servis ediliyor. WebView'e dış URL açma/harici şema yönlendirme ve JavaScript-native köprü sınırları dikkatle denetlenmeli.

**Öneri:** File URL erişimlerini kapat; mümkünse `WebViewAssetLoader` ile güvenli HTTPS benzeri origin kullan; yalnızca gerekli host ve şemalara izin ver; üçüncü taraf çerezlerini gerekmiyorsa kapat. JavaScript köprüsündeki her çağrıda kaynak/origin ve parametre doğrula.

### Reklam yapılandırması
**Dosyalar:** `UtilsAdmob.java`, `strings.xml`, `AndroidManifest.xml`

- `is_testing=true`; banner ve interstitial birim kimlikleri Google test reklam kimlikleri. Bu haliyle gerçek gelir reklamları gösterilmez.
- Manifestte AdMob uygulama kimliği mevcut ve gerçek görünümlü bir kimlik. Test/release konfigürasyonları ayrılmalı.
- Ödüllü reklam kapalı (`enable_reward=false`) ama kodda reklam kimliği `test`; açılacaksa gerçek/test kimliği ve ödül akışı ayrıca yapılandırılmalı.
- Reklam SDK'sı başlatma ve reklam yükleme, UMP onay/izin durumuyla kesin biçimde senkronize değil.
- Banner göster/gizle işlemleri reklam görünümü hazır değilse null kontrolü olmadan çalışabilir.

**Öneri:** Debug ve release için ayrı kaynak/BuildConfig değerleri; release öncesi test kimliklerini engelleyen kontrol; UMP onayına bağlı reklam isteği; tüm View erişimlerinde null/yaşam döngüsü koruması.

### Android hedef SDK ve pencere davranışı
**Dosyalar:** `app/build.gradle`, `MainActivity.java`

- `targetSdk 36`, `compileSdk 36`; Activity ise eski fullscreen/translucent system UI bayrakları kullanıyor.
- Android'in yeni edge-to-edge davranışı ve cutout/navigation bar alanları nedeniyle farklı cihazlarda oyun canvas'ı veya banner alanı örtüşebilir.
- `configChanges` yalnızca orientation/screenSize tanımlıyor; diğer yapılandırma değişiklikleri Activity yeniden yaratabilir.

**Öneri:** Android 15/16 ve farklı ekran oranlarında gerçek cihaz testi; modern WindowInsets/edge-to-edge yaklaşımı; reklam alanı ve canvas ölçülerinin kontrolü.

## 3. Oyun arayüzü ve JavaScript

### CMenu fullscreen butonu için tanımsız koordinat
**Dosya:** `assets/game/classes/CMenu.js`

Fullscreen özelliği etkinleştirilirse `_pStartPosFullscreen.x` hesaplanırken `_pStartPosInfo.x` kullanılıyor; ancak `_pStartPosInfo` hiçbir yerde değer almıyor. Bu durumda TypeError oluşabilir. Şu an `hooks.js` içinde `fullscreen:false` olduğu için normal akışta tetiklenmiyor; özellik açılırsa düzeltilmeli.

### Oyun başlatma ve reklam olayları
**Dosya:** `assets/game/hooks.js`

- `gradle.showInter()` yalnızca mobil kontrolü ve log çalıştırıyor; Android tarafına reklam gösterme aksiyonunu ilettiği görünmüyor. Bu nedenle menüdeki Play tıklaması interstitial reklam göstermez.
- `event_ext()` `jacob.do_event()` çağırıyor; Android tarafındaki köprü ile isim/aksiyon eşleşmesi baştan sona doğrulanmalı.
- `checkInterval()` eşitlik kontrolüyle sayaç sıfırlıyor; çağrı akışı değişirse reklam aralığı davranışı test edilmeli.

### Ses ve oyun döngüsü
**Dosyalar:** `CMain.js`, `CMenu.js`, `hooks.js`

- Oyun sesleri Howler ile yükleniyor; mobil tarayıcıların kullanıcı etkileşimi öncesi autoplay kısıtları nedeniyle ilk açılışta ses başlamaması normal olabilir. İlk etkileşim sonrası ses başlatma ve pause/resume davranışı cihazlarda test edilmeli.
- `hooks.js` görünürlük değişiminde sesi susturuyor; uygulama arka plana alınıp geri geldiğinde ses durumunun kullanıcı tercihiyle uyumlu kalması test edilmeli.

### Oyun dosyası/asset kontrolleri
- `index.html` script sıralaması ve referans verilen görsel/ses dosyaları depoda mevcut görünüyor.
- `bg_menu.png` ve `bg_game.png` aynı Git blob SHA'sına sahip; iki dosya aynı görsel içeriği kullanıyor. Tasarım gereği değilse gereksiz kopya.
- `app/release/output-metadata.json` kaynak depoda tutuluyor. Üretilmiş release çıktısı metadata'sı sürüm kontrolünde tutulmamalı; yalnızca build girdileri tutulmalı.

## 4. Gradle ve proje yapılandırması

**Dosyalar:** `skystack/build.gradle`, `app/build.gradle`, `gradle.properties`

- Root Gradle dosyasında `agp_version` ile başlayan birden fazla kullanılmayan sürüm değişkeni var; yalnızca `agp_version6` kullanılıyor.
- `gradle.properties` içinde `android.suppressUnsupportedCompileSdk=35` bulunuyor; proje compileSdk 36. Bu satır yanlış sürümü hedefliyor ve uyarıları bastırmak için kullanılmamalı.
- `manifestmerger.enabled=true` ve `gradle.startParameter.showStacktrace=...` proje özellikleri gibi yazılmış; bunların Gradle property olarak beklenen etkisi/uyumluluğu doğrulanmalı.
- `lintOptions { checkReleaseBuilds false }` release lint denetimini kapatıyor. Yayın öncesi lint hatalarının görünmesini engelleyebilir.
- Release build'de `minifyEnabled false` ve `shrinkResources false`; optimizasyon kapalı. Önce R8/ProGuard kuralları test edilerek etkinleştirilebilir.
- `versionCode 1`, `versionName 1.0.0`; Play Store'a daha önce sürüm yüklendiyse versionCode artırılmalı.
- `namespace 'com.company'` ve `applicationId 'com.company.game'` genel şablon değerleri. Yayın öncesi benzersiz uygulama kimliğine dönüştürülmeli; Java package/manifest referanslarıyla uyumlu olmalı.
- `compileSdk 36` için kullanılan Android Gradle Plugin 8.9.1 / Gradle 8.13 kombinasyonu gerçek build ile doğrulanmalı; JDK sürümü de CI/Android Studio ortamında sabitlenmeli.

## 5. Diğer kod kalitesi bulguları

- `AndroidFile.length()` içinde `InputStream.available()` dosya boyutunu öğrenmek için genel olarak güvenilir bir yöntem değil; asset stream boyutunu farklı cihazlarda yanlış döndürebilir.
- `AndroidFile.isDirectory()` boş dizini dosya gibi değerlendirebilir; Android assets içinde boş dizinlerin listelenmesi de garanti değildir.
- `PrivacyActivity` asset okurken tek `read(buffer)` çağrısının tüm baytları dolduracağı varsayılmış. `readAllBytes` (uygun API seviyesinde) veya döngü/BufferedReader kullanılmalı.
- `UtilsManager.action()` içindeki `show_toast` dışında parametre gerektiren aksiyonlar da ileride eklenirse aynı doğrulama sorunu oluşabilir.
- `UtilsManager.share()` içinde Play Store URL'si doğru uygulama kimliğini kullanıyor; ancak paylaşım açıklaması kaynak ID hatası nedeniyle bozuk.
- `MainActivity` içinde kullanılmayan importlar ve kullanılmayan `isInternetAvailable()` metodu var; temizlik yapılmalı.
- `CMenu` içinde `console.log(_oLogo)` gereksiz debug çıktısı.
- `hooks.js` içindeki olay adları ve native aksiyon adları tek bir sözleşmede toplanmalı; `grame_over` gibi yazım hataları otomatik testle yakalanmalı.

## 6. Önerilen düzeltme sırası

1. UMP/GDPR izin akışını ve reklam isteği koşullarını düzelt.
2. Gerçek uygulama davranışına uygun gizlilik politikası ve Data safety beyanını hazırla.
3. JavaScript-native köprüsünü, WebView URL/şema izinlerini ve yerel sunucu yaşam döngüsünü güvenli hale getir.
4. `UtilsManager` paylaşım, aksiyon parametreleri ve "more games" hatalarını düzelt.
5. JavaScript olay adı uyuşmazlığını ve interstitial reklam köprüsünü düzelt.
6. Fullscreen koordinat hatasını düzelt; Android 15/16 pencere/ekran uyumunu test et.
7. Gradle uyarı bastırmalarını ve kullanılmayan ayarları temizle; lint ve release minification'ı test ederek etkinleştir.
8. Temiz build, gerçek cihaz testleri, reklam testleri, ağ yok/var testleri, Activity yeniden yaratma ve Play Console ön kontrollerini yap.

## 7. Test edilmesi gereken senaryolar

- Temiz checkout sonrası `./gradlew clean assembleDebug` ve `./gradlew lintDebug`.
- Android API 23, 29, 33, 35 ve 36 üzerinde açılış/oyun/çıkış.
- Ağ kapalı, Wi-Fi bağlı ama internet yok, mobil veri ve bağlantı değişimi.
- GDPR formu ilk açılış, kapatma, hata, tekrar açılış ve gizlilik seçenekleri.
- Banner/interstitial/rewarded reklam test kimlikleriyle yükleme ve kapanış.
- Activity arka plana alındığında/geri geldiğinde, ekran döndüğünde ve süreç öldürülüp yeniden açıldığında yerel sunucu/WebView.
- Farklı en-boy oranları, çentik, gesture navigation ve üç tuşlu navigasyon.
- Paylaşım, rate, more games, privacy ve exit aksiyonları.
- Gizlilik metni, uygulama içi SDK davranışı ve Play Console Data safety tutarlılığı.

---
**Not:** Bu dosya bulguları kaydeder; henüz kaynak kodda düzeltme yapılmamıştır. Her bulgu düzeltildikten sonra derleme ve ilgili test senaryosu ile doğrulanmalıdır.
