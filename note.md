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

## 19.12.2026 — Derin kaynak kodu denetimi

**İncelenen sürüm:** `main`, commit `503a809ea1ff6972a3f96ac4f145ebc6c1799cd0`.

**Denetim kapsamı:** Android Java kaynakları, AndroidManifest, modül/bağımlılık ayarları, XML kaynakları, oyun JavaScript sınıfları, HTML/CSS giriş dosyaları ve CI workflow incelendi. Üçüncü taraf minified kütüphaneler (CreateJS, jQuery, Howler, ctl_utils), ikili görsel/ses/font dosyaları ve platform derleme önbellekleri satır satır denetlenmedi. Bu nedenle denetim, depodaki her baytın veya her üçüncü taraf kütüphane satırının denetlendiği anlamına gelmez.

### Doğrulanmış sorunlar

1. **Yüksek — CI workflow HTML kontrolünde hata veriyor.** `.github/workflows/android-ci.yml` içindeki regex yalnızca bir grup döndürüyor; ancak döngü `for attr, target in re.findall(...)` biçiminde iki değer bekliyor. HTML'deki ilk src/href bulunduğunda Python unpacking hatasıyla adım başarısız olur. Ayrıca workflow APK derlemiyor ve test çalıştırmıyor; yalnızca statik kontroller ile JS syntax kontrolü hedeflenmiş.
2. **Orta — Ses yükleme ilerlemesi yanlış sayılıyor.** `CMain.js` içindeki Howler tanımlarında `onload: s_oMain.soundLoaded()` kullanılmış. Bu ifade callback fonksiyonunu vermek yerine `soundLoaded()` fonksiyonunu Howl oluşturulurken hemen çağırır. Sesler gerçekten yüklenmeden ilerleme sayılır; preloader ses yüklemesini beklemeyebilir. Doğrusu callback referansı/closure vermektir: `onload: function () { s_oMain.soundLoaded(); }`.
3. **Orta — Interstitial reklam yükleme hatasında yeniden deneme yok.** `UtilsAdmob.prepare_inter()` içindeki `onAdFailedToLoad` yalnızca reklamı null yapıp log yazıyor. Yeni yükleme planlanmadığından, ilk yükleme başarısızsa veya ağ geçici kesildiyse uygulama oturumu boyunca geçiş reklamı hazır hale gelmeyebilir. `onAdFailedToShowFullScreenContent` sonrasında da yeniden yükleme yapılmıyor. Gecikmeli/backoff retry ve Activity yaşam döngüsü kontrolü eklenmeli.
4. **Orta — Activity/process yeniden yaratıldığında WebView eski yerel porta dönebilir.** `MainActivity` her açılışta `127.0.0.1` üzerinde rastgele boş portta sunucu başlatıyor. Ancak `checkConnection(savedInstanceState)` kayıtlı state varsa yeni URL'yi yüklemiyor; WebView state'i eski portu içeriyorsa süreç yeniden yaratıldıktan sonra eski sunucuya gitmeye çalışabilir. Restore sonrasında yerel sunucunun yeni URL'si yüklenmeli veya WebView state'i eski localhost URL'sinden arındırılmalı.
5. **Orta — Kullanılmayan oyun akışları eksik/bozuk.** `CMain.gotoHelp()` içinde tanımlı olmayan `CHelp`, `gotoCongratulations()` içinde tanımlı olmayan `CCongratulations` oluşturuluyor. Bu metotlar çağrılırsa ReferenceError oluşur. Mevcut ana akışta çağrılmıyorlar; kaldırılmalı veya gerçek sınıflar eklenmeli.
6. **Orta — Eski Pause/Help/Credits sınıfları eksik varlıklara bağlı.** `CPause` `but_continue` sprite'ını istiyor fakat `CMain._loadImages()` bu sprite'ı yüklemiyor; ayrıca `CPause` içinde oluşturulan container yerel değişkende tutuluyor, `unload()` ise atanmamış `_oContainer` alanını kaldırmaya çalışıyor. `CHelpPanel` `CArrow`, `CBall`, `ball`, `help_touch/help_mouse` varlıklarına; `CCreditsPanel` ise `logo_ctl` varlığına bağlı, bunlar mevcut depoda görünmüyor. Bu sınıflar kullanılacaksa tamamlanmalı; kullanılmayacaksa ölü kod olarak temizlenmeli.
7. **Düşük — İnternet kontrolü yardımcı metodu hatalı.** `MainActivity.isInternetAvailable()` DNS çözümlemesinden sonra `InetAddress.equals("")` kontrol ediyor; bu kontrol pratikte her zaman true olur. Metot şu an kullanılmıyor; kullanılacaksa gerçek bağlantı testi/Connectivity API ile değiştirilmeli veya silinmeli.
8. **Düşük — JavaScript WebView köprüsü her frame'e açık.** `UtilsAwv` `addJavascriptInterface` ile `jacob` köprüsünü ekliyor. WebView köprüleri iframe'lere de görünür. Şu anki oyun içeriğinde güvenilmeyen uzak iframe tespit edilmedi; yine de ileride harici içerik eklenirse native `manager.action()` çağrılarına erişim riski doğar. Yalnızca güvenilen ana içerikte köprü kullanılmalı ve URL/frame yüzeyi daraltılmalı.
9. **Düşük — WebView dosya seçici callback temizliği eksik kalabilir.** `UtilsAwv.openFileInput()` Activity referansı yoksa picker başlatmadan callback alanlarını bırakıyor. Activity yok/erişilemiyor durumunda callback null ile tamamlanıp alanlar temizlenmeli.

### İyileştirme ve doğrulama gerektirenler

- Release yapılandırmasında `minifyEnabled=false` ve `shrinkResources=false`; yayın paketi boyutu ve tersine mühendislik direnci için R8/resource shrinking değerlendirilmelidir. Önce gerekli WebView/JavascriptInterface ve SDK keep kuralları test edilmelidir.
- `MainActivity` içindeki `FLAG_TRANSLUCENT_STATUS`, `FLAG_TRANSLUCENT_NAVIGATION` ve eski system UI bayrakları modern edge-to-edge API'leriyle gözden geçirilmeli; API 23, 29, 35 ve 36 gerçek cihaz/emülatör testleri yapılmalıdır.
- Manifest'te `allowBackup=true`; yedeklenecek veriler ve Android 12+ data extraction kuralları bilinçli şekilde tanımlanmalıdır.
- Oyun kodunda otomatik test yok. Stack çarpışma/kesme geometrisi, sıfır skor, çok yüksek skor, hızlı ardışık dokunma, arka plana alma/geri dönme ve yön değişimi senaryoları test edilmelidir.
- Yerel HTTP sunucusu yalnızca loopback'e bağlanıyor; bu doğru. Yine de NanoHTTPD sürümü, istek boyutu/başlık sınırları, path traversal ve hata durumları ayrıca güvenlik testinden geçirilmelidir.
- AdMob/UMP canlı davranışı, test reklam cihazı, EEA/UK izin akışı, gizlilik seçenekleri ve reklam yükleme retry senaryoları gerçek cihazlarda doğrulanmalıdır.

**Denetim sonucu:** Kaynakta en az bir CI'ı doğrudan kıran hata ve birkaç çalışma zamanı/sağlamlık sorunu bulundu. Önce CI regex'i, ses callback'i, interstitial retry ve WebView restore akışı düzeltilmeli. Bu denetimde kaynak dosyalar değiştirilmedi; yalnızca bu rapor eklendi.


## 19.12.2026 — Denetim bulguları için düzeltmeler

Düzeltmeler `fix/source-audit-issues` dalına uygulandı; inceleme PR'ı: https://github.com/umttasc52/skystack/pull/1

- CI HTML `src/href` eşleştirme döngüsü düzeltildi.
- Howler `onload` parametresi gerçek callback fonksiyonu olacak şekilde düzeltildi.
- Activity yeniden oluşturulduğunda WebView'in eski rastgele localhost portunu restore etmesi engellendi; yeni yerel sunucu URL'si tekrar yükleniyor.
- İnternet kontrolü, doğrulanmış aktif ağ yetenekleri üzerinden yapılıyor.
- Interstitial yükleme ve gösterim hatalarına gecikmeli exponential backoff retry eklendi; reklam izni kaldırıldığında ve Activity kapanırken retry iptal ediliyor.
- WebView dosya seçici başlatılamazsa bekleyen callback'ler null ile tamamlanıp temizleniyor.
- Pause panelindeki eksik `but_continue` sprite bağımlılığı kaldırıldı; container referansı ve unload akışı düzeltildi.
- Help paneli eksik `CArrow`, `CBall`, `help_touch`, `help_mouse` ve `but_continue` varlıklarına ihtiyaç duymayacak şekilde yeniden yazıldı.
- Credits panelindeki bulunmayan `logo_ctl` sprite bağımlılığı kaldırıldı ve gizli içerik temizliği düzeltildi.
- Tanımsız `CHelp` ve `CCongratulations` sınıf referansları mevcut `CHelpPanel` ve `CWinPanel` sınıflarına yönlendirildi.

**Doğrulama sınırı:** PR açıldı ve GitHub Actions statik doğrulaması tetiklendi. Bu workflow APK derlemesi yapmadığı için Android derlemesi, reklam SDK çalışma zamanı davranışı ve gerçek cihaz testi henüz doğrulanmış değildir. Hatasızlık garantisi verilmez; CI ve cihaz testleri tamamlanmadan release alınmamalıdır.


### Son doğrulama

- GitHub Actions statik doğrulaması başarılı: modül/paket/manifest/XML/kaynak kontrolleri geçti.
- Oyun JavaScript dosyalarının `node --check` sözdizimi kontrolü geçti.
- CI'daki Android mipmap kaynak yolu ve noktalı harici tema adı kontrolleri de düzeltildi.
- Düzeltmeler PR #1 üzerinden `main` dalına birleştirildi.

**Kalan doğrulama:** Workflow APK derlemiyor. Java/Android derlemesi, reklam SDK entegrasyonu, UMP izin akışı ve gerçek cihaz testleri ayrıca yapılmalıdır. Bu nedenle statik kontrollerin başarılı olması uygulamanın her cihazda hatasız çalıştığını kanıtlamaz.
