# SkyStack – Dosya Rehberi

**Depo:** https://github.com/umttasc52/skystack  
**Dal:** `main`  
**Kapsam:** Kaynak kodları, uygulama yapılandırmaları, oyun dosyaları, kullanılan medya ve dokümantasyon. Geçici/derleme çıktıları ve makineye özel platform önbellekleri bu rehbere alınmamıştır.

## Android uygulaması

| Dosya | Görevi |
|---|---|
| `app/module.toml` | Android modülünü, Java sürümünü, SDK seviyelerini, uygulama kimliğini ve bağımlılıkları tanımlar. |
| `app/proguard-rules.pro` | Release küçültme/obfuscation sırasında WebView JavaScript köprüsü ve gerekli sınıfların korunmasını sağlar. |
| `app/src/main/AndroidManifest.xml` | Uygulama izinlerini, ana etkinlikleri, tema, ağ güvenliği ve AdMob uygulama kimliğini tanımlar. |
| `app/src/main/java/com/app/skytack/MainActivity.java` | Uygulamanın ana ekranı; WebView, yerel oyun sunucusu, ağ durumu, reklam, GDPR ve satın alma yaşam döngüsünü yönetir. |
| `app/src/main/java/com/app/skytack/UtilsAwv.java` | WebView yardımcı sınıfı; JavaScript, güvenli URL yönlendirme, dosya seçimi, indirme ve WebView yaşam döngüsü işlemlerini yönetir. |
| `app/src/main/java/com/app/skytack/UtilsManager.java` | JavaScript oyun köprüsünden gelen komutları işler; reklam, satın alma, gizlilik, paylaşım, puanlama ve açılış ekranı işlemlerini yönlendirir. |
| `app/src/main/java/com/app/skytack/UtilsAdmob.java` | MobilProf reklam yapılandırmasını yükler/önbelleğe alır; AdMob banner ve geçiş reklamlarını, tekrar denemeleri ve reklamsız durumu yönetir. |
| `app/src/main/java/com/app/skytack/Gdpr.java` | Google UMP izin akışını, izin formunu, gizlilik seçeneklerini ve yeniden denemeleri yönetir. |
| `app/src/main/java/com/app/skytack/LifetimePurchaseManager.java` | Tek seferlik reklamsız satın alma, Google Play Billing, sunucu doğrulaması, geri yükleme ve Keystore imzalı çevrimdışı yetki kaydını yönetir. |
| `app/src/main/java/com/app/skytack/ApiConfig.java` | MobilProf API ana adresini, uygulama slug/package bilgisini, endpoint adreslerini ve HTTP sınırlarını merkezi tanımlar. |
| `app/src/main/java/com/app/skytack/MobilProfApi.java` | MobilProf ile HTTPS JSON GET/POST iletişimini yapar; host doğrulaması, timeout ve yanıt boyutu sınırlarını uygular. |
| `app/src/main/java/com/app/skytack/ErrorReporter.java` | Uygulama hatalarını ve seçili tanılama kayıtlarını sınırlandırıp hassas verileri maskeleyerek MobilProf'e gönderir. |
| `app/src/main/java/com/app/skytack/AndroidFile.java` | Android AssetManager içindeki oyun dosyalarını Java File benzeri arayüzle okunabilir hale getirir. |
| `app/src/main/java/com/app/skytack/NanoHTTPD.java` | Yalnızca cihazın loopback adresinde çalışan, WebView'e yerel oyun assetlerini sunan sınırlı HTTP sunucusudur. |
| `app/src/main/java/com/app/skytack/PrivacyActivity.java` | MobilProf gizlilik politikasını güvenli WebView içinde gösterir ve UMP gizlilik seçeneklerini açar. |

## Android arayüz ve kaynaklar

| Dosya | Görevi |
|---|---|
| `app/src/main/res/layout/activity_main.xml` | Ana WebView alanını, reklam banner yuvasını ve internet yok ekranını tanımlar. |
| `app/src/main/res/layout/privacy_policy.xml` | Gizlilik politikası WebView'i ve gizlilik seçenekleri düğmesinin yerleşimini tanımlar. |
| `app/src/main/res/drawable/splash_screen.xml` | Açılış ekranının arka plan ve görsel katmanlarını birleştirir. |
| `app/src/main/res/drawable/about_icon.png` | Çıkış/onay pencerelerinde kullanılan uygulama simgesi görselidir. |
| `app/src/main/res/drawable/no_internet.png` | İnternet bağlantısı olmadığında gösterilen ekrandır. |
| `app/src/main/res/drawable-nodpi/splash_screen_image.png` | Açılış ekranında kullanılan yüksek çözünürlüklü görseldir. |
| `app/src/main/res/mipmap-nodpi/icon.png` | Android başlatıcı ve uygulama kimliği için kullanılan simgedir; about_icon.png ile aynı görsel içeriğine sahiptir. |
| `app/src/main/res/values/colors.xml` | Tema ve açılış ekranında kullanılan renkleri tanımlar. |
| `app/src/main/res/values/strings.xml` | Uygulama metinlerini, reklam/GDPR/bağlantı özellik bayraklarını ve açılış gecikmesini tanımlar. |
| `app/src/main/res/values/themes.xml` | NoActionBar uygulama temasını ve sistem çubuğu/açılış ekranı görünümünü tanımlar. |
| `app/src/main/res/xml/network_security_config.xml` | HTTP cleartext erişimini yalnızca yerel loopback/localhost için açar. |

## HTML5 oyun – giriş ve yapılandırma

| Dosya | Görevi |
|---|---|
| `app/src/main/assets/game/index.html` | Oyun canvas'ını oluşturur, CSS ve JavaScript dosyalarını doğru sırayla yükler. |
| `app/src/main/assets/game/settings.js` | Canvas ölçüleri, oyun durumları, yönler, renkler, animasyon süreleri ve fiziksel oyun sabitlerini tanımlar. |
| `app/src/main/assets/game/hooks.js` | Android JavaScript köprüsüyle oyun arasındaki reklam, satın alma, gizlilik, ses ve yaşam döngüsü olaylarını bağlar. |

## HTML5 oyun – sınıflar

| Dosya | Görevi |
|---|---|
| `app/src/main/assets/game/classes/CMain.js` | Oyun uygulamasının başlangıç akışını, canvas/oyun durumunu, yönlendirmeyi ve ekran boyutlandırmasını yönetir. |
| `app/src/main/assets/game/classes/CPreloader.js` | Yerel Android splash ekranı kullanıldığı için görsel yükleme çubuğu göstermeyen uyumluluk sınıfıdır; CMain'in hazır olma callback'ini başlatır. |
| `app/src/main/assets/game/classes/CMenu.js` | Ana menüyü, oyna/ses/tam ekran/gizlilik ve reklamsız satın alma/geri yükleme düğmelerini oluşturur. |
| `app/src/main/assets/game/classes/CGame.js` | Ana oyun döngüsünü, blok yerleştirme-kesme mantığını, skor, renk geçişleri ve oyun sonunu yönetir. |
| `app/src/main/assets/game/classes/CStack.js` | Hareket eden ve üst üste yerleşen blokların geometrisini, çizimini, yönünü ve animasyonlarını yönetir. |
| `app/src/main/assets/game/classes/CEdge.js` | Blok kenarlarını, vektör normallerini, merkezlerini ve kenar geometrisi hesaplarını tutar. |
| `app/src/main/assets/game/classes/CVector2.js` | İki boyutlu vektör matematiği ve koordinat işlemlerini sağlar. |
| `app/src/main/assets/game/classes/CInterface.js` | Oyun HUD'ı, skor alanları, duraklatma ve oyun sonu arayüzünü yönetir. |
| `app/src/main/assets/game/classes/CScoreBoard.js` | Güncel skor ve en iyi skor metinlerini/yıldız animasyonunu gösterir. |
| `app/src/main/assets/game/classes/CWinPanel.js` | Oyun bitti/kazanıldı panelini, skorları ve yeniden başlat/menü düğmelerini gösterir. |
| `app/src/main/assets/game/classes/CPause.js` | Duraklatma katmanını ve devam et etkileşimini gösterir. |
| `app/src/main/assets/game/classes/CAreYouSurePanel.js` | Oyundan çıkış için evet/hayır onay penceresini yönetir. |
| `app/src/main/assets/game/classes/CHelpPanel.js` | Oyun yardım/tanıtım panelini gösterir. |
| `app/src/main/assets/game/classes/CGfxButton.js` | Sprite tabanlı grafik düğmelerin tıklama, basılma ve animasyon davranışlarını sağlar. |
| `app/src/main/assets/game/classes/CToggle.js` | Ses ve tam ekran gibi iki durumlu sprite düğmelerini yönetir. |
| `app/src/main/assets/game/classes/CTextPerfect.js` | Başarılı/çok iyi blok yerleşiminde görünen PERFECT yazısı animasyonunu oluşturur. |
| `app/src/main/assets/game/classes/CLang.js` | Oyun arayüzü metinleri ve dil değişkenlerini tanımlar. |
| `app/src/main/assets/game/classes/sprite_lib.js` | Sprite/görsel yükleme, atlas kullanımı ve yükleme tamamlanma bildirimlerini yönetir. |

## HTML5 oyun – stiller ve font

| Dosya | Görevi |
|---|---|
| `app/src/main/assets/game/css/main.css` | Oyun sayfası, canvas, dokunma davranışı ve font görünümünün ana stillerini tanımlar. |
| `app/src/main/assets/game/css/reset.css` | Tarayıcı varsayılan HTML stillerini sıfırlar. |
| `app/src/main/assets/game/css/orientation_utils.css` | Cihaz yönü uygun olmadığında gösterilen döndürme uyarısının stillerini tanımlar. |
| `app/src/main/assets/game/css/Odin-Bold.woff` | Oyun metinlerinde kullanılan Odin Bold yazı tipi dosyasıdır. |

## HTML5 oyun – görseller

| Dosya | Görevi |
|---|---|
| `app/src/main/assets/game/images/atlases/ui_atlas.webp` | Menü, düğmeler ve oyun arayüzünde kullanılan sprite atlasıdır. |
| `app/src/main/assets/game/images/atlases/score_atlas.webp` | Skor/yıldız gibi skor arayüzü sprite görsellerini içerir. |
| `app/src/main/assets/game/images/bg_game.webp` | Oyun ekranının arka plan görselidir. |
| `app/src/main/assets/game/images/bg_menu.webp` | Ana menü ve yükleme ekranının arka plan görselidir. |
| `app/src/main/assets/game/images/progress_bar.webp` | Oyun yükleme çubuğunun görselidir. |

## HTML5 oyun – sesler

| Dosya | Görevi |
|---|---|
| `app/src/main/assets/game/sounds/click.mp3` | Düğme/arayüz tıklama sesidir. |
| `app/src/main/assets/game/sounds/cut.mp3` | Blok kesilme/yerleştirme efekt sesidir. |
| `app/src/main/assets/game/sounds/game_over.mp3` | Oyun sonu efekt sesidir. |
| `app/src/main/assets/game/sounds/perfect.mp3` | Kusursuz yerleştirme efekt sesidir. |
| `app/src/main/assets/game/sounds/soundtrack.mp3` | Oyun arka plan müziğidir. |

## Üçüncü taraf oyun kütüphaneleri

| Dosya | Görevi |
|---|---|
| `app/src/main/assets/game/lib/jquery-3.5.1.min.js` | DOM ve olay işlemleri için jQuery kütüphanesidir. |
| `app/src/main/assets/game/lib/createjs.min.js` | Canvas çizimi, animasyon, sprite ve tween altyapısını sağlar. |
| `app/src/main/assets/game/lib/screenfull.js` | Tarayıcı destekli tam ekran açma/kapatma işlemlerini sağlar. |
| `app/src/main/assets/game/lib/howler.min.js` | Oyun seslerini ve müziklerini oynatıp kontrol eder. |
| `app/src/main/assets/game/lib/ctl_utils.js` | Oyun motorunun yardımcı fonksiyonlarını ve ortak kontrol/çizim araçlarını sağlar. |

## Dokümantasyon ve bakım araçları

| Dosya | Görevi |
|---|---|
| `docs/GOOGLE_PLAY_BILLING_SETUP.md` | Tek seferlik reklamsız ürünün Play Console, sunucu doğrulaması ve test kurulum adımlarını açıklar. |

## Depo kuralları

| Dosya | Görevi |
|---|---|
| `.gitignore` | IDE, Gradle, derleme ve makineye özel dosyaların Git'e eklenmesini engeller. |
| `app/.gitignore` | Android modülünün yerel build çıktısını Git dışında tutar. |

## Kapsam dışı bırakılan dosyalar

Aşağıdakiler uygulama kaynak dosyası veya kullanıcı tarafından yönetilen oyun içeriği değildir; yeniden üretilebilen platform/IDE durum dosyaları ve önbellekler oldukları için yukarıdaki işlevsel dosya rehberine eklenmemiştir:

- `.platform/settings.properties` ve `.platform/workspace.json` – yerel çalışma alanı/IDE görünüm ayarları.
- `.platform/plugins.json` – CodeAssist eklenti gereksinimi metaverisi.

Listelenen üretilmiş önbellek ve senkronizasyon dosyaları depodan temizlenmiştir. `.platform` altındaki çalışma alanı ve eklenti ayarları korunmuştur.


---

## Kod incelemesi ve tespit edilen sorunlar

**İnceleme tarihi:** 22.12.2026  
**İncelenen dal:** `main`  
**İnceleme kapsamı:** Depodaki 73 takip edilen dosyanın envanteri; uygulamaya ait Java, JavaScript, HTML, CSS, XML, TOML ve Markdown kaynaklarının statik incelemesi. Üçüncü taraf minified kütüphaneler ve ikili medya dosyaları davranışsal olarak satır satır denetlenmemiştir.

### Tespit edilen sorunlar

| Öncelik | Dosya / bölüm | Tespit | Etki / öneri |
|---|---|---|---|
| **Yüksek** | `app/src/main/assets/game/lib/ctl_utils.js` – `sizeHandler()` | Ekranı doldurmak için `Math.max()` ile cover ölçekleme uygulanıyor ve mantıksal canvas'ın kenarları kırpılıyor. Yalnızca bazı HUD kontrolleri yeni offset'e taşınıyor; oyun sahnesindeki bloklar ve diğer sabit koordinatlı nesneler aynı şekilde yeniden yerleşmiyor. | Dar en-boy oranlı telefonlarda oyun blokları/sahne kenarları kesilebilir. Ekran görüntülerinde de oyun nesnesinin sağ kenara taşması görülüyor. Responsive düzen, kırpma yerine görünür mantıksal alanı esas alacak şekilde tamamlanmalı. |
| **Orta** | `app/src/main/java/com/app/skytack/LifetimePurchaseManager.java` – `verifyOnServer()` | Sunucu doğrulaması sonrası Google Play acknowledge isteği asenkron başlatılıyor; callback sonucu beklenmeden yerel kalıcı offline entitlement kaydedilip reklamsız yetki veriliyor. | Acknowledge başarısız olursa Google Play satın almayı sonradan iptal/iade edebilirken yerel yetki kalabilir. Acknowledge sonucu ve tekrar deneme/uzlaştırma akışı ele alınmalı. |
| **Orta** | Proje genelinde | Depoda otomatik test kaynakları veya CI iş akışı bulunmuyor. | Satın alma, çevrimdışı başlatma, reklam/UMP ve farklı ekran oranları için regresyon testi yok. Bu alanlar cihaz ve servis testleriyle doğrulanmalı. |
| **Düşük** | `app/src/main/assets/game/css/main.css` | İlk seçici `root` olarak yazılmış; CSS kök pseudo-class seçicisi `:root` olmalı. | Şu anki kural yalnızca `display:block` tanımlıyor ve oyun akışını etkilemiyor; yine de yazım hatası düzeltilmeli veya kural kaldırılmalı. |
| **Düşük** | `app/src/main/assets/game/classes/CMain.js` – `_initSounds()` | Howler kaynak listesinde MP3 yanında OGG dosya yolları da belirtilmiş; depoda ilgili OGG ses dosyaları yok. | Android WebView MP3 desteklediğinden beklenen Android akışında kritik değil. OGG fallback kaldırılmalı veya dosyalar eklenmeli. |

### İncelemede doğrulanan mevcut davranışlar

- Oyun dosyaları APK içindeki asset'lerden loopback HTTP sunucusuyla açılıyor; oyun başlatmak için internet bağlantısı zorunlu değil.
- Yerel sunucu yalnızca `127.0.0.1` adresine bağlanıyor; GET/HEAD dışındaki istekleri reddediyor ve dosya yolu geçişlerini engelliyor.
- MobilProf API istemcisi HTTPS, sabit host doğrulaması, timeout ve yanıt boyutu sınırları uyguluyor.
- WebView dış bağlantıları izin verilen şemalara göre ayrılıyor; JavaScript köprüsü yerel oyun sayfasına bağlanıyor.
- Satın alma sunucu doğrulaması olmadan verilmemeli; mevcut kod bu kontrolü yapıyor ve çevrimdışı yetkiyi Android Keystore HMAC imzasıyla doğruluyor.
- Uygulama oyun asset'leri eksik olduğunda internet ekranı yerine yerel sunucu başlatma sonucuna göre oyun ekranını açıyor.

### Doğrulama sınırları

- Bu incelemede Android APK derlemesi, emülatör/gerçek cihaz çalıştırması, Google Play Billing sandbox satın alması, MobilProf canlı uç noktaları ve AdMob gerçek reklam gösterimi çalıştırılmadı.
- Bu nedenle derleme ve çalışma zamanı hatası olmadığı garanti edilmez. Yukarıdaki bulgular kaynak kodu incelemesinde görülen sorunlar ve test eksikleridir.
- Öncelikli düzeltme: responsive canvas kırpmasının giderilmesi. Sonrasında Billing acknowledge akışı ve otomatik test altyapısı ele alınmalı.
