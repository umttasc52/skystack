# SkyStack Android Kod İnceleme Notları

**İncelenen kaynak:** depo ana dizini, GitHub `main` dalı  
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



### P1 — "Daha fazla oyun" bağlantısı yanlış
**Dosya:** `UtilsManager.java`, `more_games()`

"More games" aksiyonu mevcut uygulamanın kendi Play Store sayfasını açıyor. Geliştirici/oyun kataloğu bağlantısı veya doğru geliştirici sayfası kullanılmalı.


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

**Dosyalar:** `build.gradle`, `app/build.gradle`, `gradle.properties`

- `lintOptions { checkReleaseBuilds false }` release lint denetimini kapatıyor. Yayın öncesi lint hatalarının görünmesini engelleyebilir.
- Release build'de `minifyEnabled false` ve `shrinkResources false`; optimizasyon kapalı. Önce R8/ProGuard kuralları test edilerek etkinleştirilebilir.
- `versionCode 1`, `versionName 1.0.0`; Play Store'a daha önce sürüm yüklendiyse versionCode artırılmalı.
- `namespace 'com.company'` ve `applicationId 'com.company.game'` genel şablon değerleri. Yayın öncesi benzersiz uygulama kimliğine dönüştürülmeli; Java package/manifest referanslarıyla uyumlu olmalı.
- `compileSdk 36` için kullanılan Android Gradle Plugin 8.9.1 / Gradle 8.13 kombinasyonu gerçek build ile doğrulanmalı; JDK sürümü de CI/Android Studio ortamında sabitlenmeli.

## 5. Diğer kod kalitesi bulguları

- `AndroidFile.isDirectory()` boş dizini dosya gibi değerlendirebilir; Android assets içinde boş dizinlerin listelenmesi de garanti değildir.
- `UtilsManager.action()` içindeki `show_toast` dışında parametre gerektiren aksiyonlar da ileride eklenirse aynı doğrulama sorunu oluşabilir.
- `UtilsManager.share()` içinde Play Store URL'si doğru uygulama kimliğini kullanıyor; ancak paylaşım açıklaması kaynak ID hatası nedeniyle bozuk.
- `hooks.js` içindeki olay adları ve native aksiyon adları tek bir sözleşmede toplanmalı; `grame_over` gibi yazım hataları otomatik testle yakalanmalı.

## 6. Önerilen düzeltme sırası

1. UMP/GDPR izin akışını ve reklam isteği koşullarını düzelt.
2. Gerçek uygulama davranışına uygun gizlilik politikası ve Data safety beyanını hazırla.
3. JavaScript-native köprüsünü, WebView URL/şema izinlerini ve yerel sunucu yaşam döngüsünü güvenli hale getir.
4. `UtilsManager` içindeki "more games" hedefini doğru geliştirici/oyun sayfasına yönlendir (hedef URL netleştirilmeli).
5. Interstitial reklam köprüsünü native tarafla doğrula.
6. Android 15/16 pencere/ekran uyumunu test et.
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
**Uygulanan hızlı düzeltmeler:** paylaşım açıklaması string kaynağından okunuyor; JavaScript aksiyon girdisi ve `show_toast` parametresi doğrulanıyor; `game_over` olay adı eşitlendi; fullscreen buton koordinatı düzeltildi; gereksiz logo debug çıktısı kaldırıldı; `AndroidFile.length()` asset boyutunu akışı okuyarak hesaplıyor; `PrivacyActivity` dosyayı döngüyle ve UTF-8 olarak okuyor, okuma hatasında çökmeden bilgilendirme gösteriyor; kullanılmayan Gradle sürüm değişkenleri ve hatalı/eski Gradle özellikleri kaldırıldı.

**Kalan not:** Değişiklikler statik olarak yapıldı. Android derlemesi ve cihaz testleri henüz çalıştırılmadı; bu nedenle çalışma zamanı doğrulaması bekliyor.


## Son ek düzeltmeler

- UMP izin formunun kapanınca otomatik tekrar yüklenmesi kaldırıldı; her açılışta consent bilgisi yeniden güncelleniyor ve form hataları loglanıyor.
- WebView'de file-URL'lerinin başka kaynaklara erişimi kapatıldı, üçüncü taraf çerezleri kapatıldı ve Safe Browsing etkinleştirildi.
- JavaScript-native köprüsünde manager hazır değilse hata cevabı dönülüyor.
- Oyun içi interstitial çağrısı artık native `show_inter` aksiyonuna bağlandı.
- Splash görünürlüğü ve Activity/WebView yaşam döngüsü çağrılarında null/finishing kontrolleri eklendi.

**Hâlâ tamamlanmayanlar:** reklam istekleri UMP `canRequestAds()` durumuna tam bağlanmadı; privacy-options formu arayüzden çağrılmıyor; uygulamaya özel gizlilik metni ve Data safety bilgileri için gerçek veri işleme envanteri gerekli; "More games" hedef URL'si belirlenmeli; yerel sunucu port/yaşam döngüsü, dış URL allowlist'i ve Android edge-to-edge uyumluluğu ayrıca düzenlenmeli. Derleme/lint/cihaz testleri yapılmadı.

## SkyStack uygulama ve reklam kimlikleri

- Uygulama adı: `SkyStack`
- Android applicationId (paket adı): `com.app.skytack`
- AdMob Banner reklam birimi: `ca-app-pub-2680848791349501/6488268059`
- AdMob Interstitial (geçiş/tam ekran) reklam birimi: `ca-app-pub-2680848791349501/2325982561`
- AdMob uygulama kimliği (App ID): `ca-app-pub-2680848791349501~6193862544`
- Reklam yapılandırması: `is_testing=false` (üretim reklam kimlikleri kullanılıyor).

**Not:** Bu değerler `app/build.gradle`, `app/src/main/res/values/strings.xml` ve `app/src/main/AndroidManifest.xml` dosyalarına işlendi. Android derlemesi ve gerçek cihazda reklam gösterimi henüz doğrulanmadı.

## Privacy Policy ve GDPR çalışma planı

- SkyStack gizlilik politikası için kullanılacak web adresi: https://mobilprof.store/privacy/skystack/skystack.php
- Uygulamadaki Privacy ekranı bu web adresinden içerik yükleyecek şekilde düzenlenecek.
- İnternet bağlantısı veya sayfa yükleme hatasında yerel gizlilik metni yedek olarak gösterilecek.
- Google UMP/GDPR izin akışı uygulamada kalacak; gizlilik politikası sayfası UMP izin formunun yerine geçmeyecek.
- UMP gizlilik seçenekleri uygulama içinden açılabilir olacak.
- Reklam istekleri UMP `canRequestAds()` kontrolüne bağlanacak; izin durumu uygun değilse reklam isteği gönderilmeyecek.
- Bu değişiklikler plan olarak kaydedildi; henüz kodlanmadı ve test edilmedi.

## Uygulanan SkyStack düzeltmeleri (19.12.2026)

- UMP akışı her açılışta consent bilgisini güncelliyor; gerekli form `loadAndShowConsentFormIfRequired` ile gösteriliyor.
- Banner, interstitial ve rewarded reklamların yüklenmesi UMP `canRequestAds()` kontrolüne bağlandı. Önceki oturum izni kontrolü, çift yüklemeyi önleme ve Privacy Options sonrası izin yenileme eklendi.
- `IABTCF_VendorConsents` değerinin `npa` olarak yanlış gönderilmesi kaldırıldı; reklam isteklerinde UMP'nin yönettiği consent sinyalleri kullanılıyor.
- Privacy ekranı artık `https://mobilprof.store/privacy/skystack/skystack.php` adresini güvenli ayarlarla WebView içinde açıyor; ana sayfa yüklenemezse bilgilendirme yedeği gösteriyor.
- UMP Privacy Options düğmesi eklendi; oyun-native köprüsüne `show_privacy_options` aksiyonu eklendi.
- Eski şablon gizlilik metni kaldırıldı; yerel dosya artık doğrulanmamış veri işleme iddiaları içermiyor.
- Oyun WebView'inde Safe Browsing açık; file/content erişimi, üçüncü taraf çerezleri, otomatik popup ve mixed content kapalı. Oyun WebView navigasyonu loopback host ve HTTP/HTTPS ile sınırlandırıldı.
- Yerel oyun sunucusu sabit 8041 portundan çıkarıldı; loopback arayüzünde rastgele port kullanıyor. NanoHTTPD'nin port 0 ile bind sonrası gerçek portu kaydetmesi düzeltildi.
- Sunucu başlatılamazsa geçersiz localhost:0 adresi yüklenmiyor; Activity ve reklam yaşam döngüsü null kontrolleri eklendi.
- Android build/lint için `.github/workflows/android-ci.yml` GitHub Actions iş akışı eklendi.

**Doğrulama durumu:** GitHub Actions Android CI çalışması başlatıldı; son kontrol sırasında `queued` durumundaydı. Build/lint sonucu henüz alınmadı. Gerçek cihaz, gerçek reklam ve Play Console testleri yapılmadı.

**Harici bilgi bekleyen yayın işleri:**
- More Games için doğru Google Play geliştirici/katalog bağlantısı henüz verilmedi.
- Gizlilik politikasındaki veri toplama, saklama, paylaşım ve iletişim bilgileri site sahibi tarafından doğrulanmalı; kod bu hukuki beyanları uydurmamalı.
- Play Console Data Safety beyanı, kullanılan SDK'ların gerçek veri davranışına göre tamamlanmalı.
- `versionCode` mevcut sürümün Play Console'daki son sürümüne göre artırılmalı.

### Son kontrol notları

- Oyun WebView'inde yalnızca izin verilen loopback hostundan gelen alt kaynaklar yükleniyor; harici alt kaynak istekleri engelleniyor.
- Gizlilik seçenekleri ekranından dönüldüğünde reklam izin durumu yeniden kontrol ediliyor; izin yoksa banner ve tam ekran reklam referansları temizleniyor.
- Yerel HTTP sunucusu başlatılamazsa tekrar deneme düğmesi sunucuyu yeniden başlatmayı deniyor.
- CI iş akışı `320d138` commit'i için başlatıldı; son kontrolde derleme/lint adımı devam ediyordu. Daha sonraki ek WebView ve sunucu düzeltmeleri bu çalışmanın dışında kaldı; güncel HEAD için yeniden CI sonucu gerekli.
