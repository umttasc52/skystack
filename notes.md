# SkyStack - Kod İnceleme Notları

**Depo:** https://github.com/umttasc52/skystack  
**Dal:** `main`  
**İnceleme tarihi:** 21.12.2026  
**Durum:** İlk teknik inceleme. Bu belge bulguları ve doğrulama ihtiyaçlarını kaydeder; henüz kod düzeltmesi yapılmamıştır.

> Not: Aşağıdaki maddeler kaynak kodu ve depo yapısına yapılan incelemede görülen risklerdir. Gerçek cihaz testi, tam Android derlemesi ve uçtan uca satın alma/reklam testleri yapılmadan hepsi kesin çalışma zamanı hatası olarak değerlendirilmemelidir.

## 1. Öncelikli bulgular

### 1.1. Satın alma akışı - `LifetimePurchaseManager.java`
- Ürün bilgisi ve satın alma durumu farklı asenkron yanıtlarla yönetiliyor; yanıtların geliş sırası ve eşzamanlı istekler bakımından yarış durumu (race condition) ihtimali incelenmeli.
- Ürün kimliği/ürün seçimi değişikliklerinde eski istek yanıtlarının yeni durumu ezmediği doğrulanmalı.
- Birden fazla ürün döndüğünde doğru ürünün seçildiği ve ürünün satın alınabilir/aktif durumda olduğu doğrulanmalı.
- Satın alma sonrası, uygulama yeniden açıldığında ve internet yokken hak sahipliğinin doğru geri yüklendiği test edilmeli.
- Sunucu doğrulaması, Google Play satın alma token'ı ve tekrar oynatma (replay) koruması uçtan uca test edilmeli.

### 1.2. Mobil cihaz algılama - oyun JavaScript dosyaları
- `CMain.js` içinde `jQuery.browser.mobile` kullanımı tespit edildi.
- Bu özellik standart jQuery 3.5.1 API'sinin parçası değildir. Ayrı bir eklenti yoksa mobil algılama beklenildiği gibi çalışmayabilir.
- Kullanılan jQuery eklentileri ve gerçek cihaz davranışı kontrol edilmeli; desteklenen tarayıcı/ekran boyutlarına uygun bir algılama yöntemi tercih edilmeli.

### 1.3. Hata raporlama ve gizlilik - `ErrorReporter.java`
- Hata raporlarının sunucuya aktarılması ve cihaz/Android bilgileri içermesi incelendi.
- Toplanan alanlar, kullanıcı bilgilendirmesi/izni, aktarım güvenliği, saklama süresi ve silme politikası netleştirilmeli.
- Hassas veri veya erişim belirteçlerinin loglara yazılmadığı doğrulanmalı.

### 1.4. CI ve derleme doğrulaması - `.github/workflows/android-ci.yml`
- Mevcut iş akışı statik doğrulama yapıyor; başarılı sonuç tek başına APK'nın derlendiğini veya uygulamanın çalıştığını kanıtlamaz.
- Android Gradle derlemesi, lint, birim testleri ve mümkünse enstrümantasyon testleri CI'ya eklenmeli.
- Google Play Billing, reklam SDK'sı ve WebView davranışları ayrıca test edilmeli.

## 2. Depo temizliği ve boyut

- İncelenen ağaçta 144 takip edilen dosya vardı.
- `.platform/caches/` altında 52 önbellek dosyası ve yaklaşık 6.08 MB önbellek verisi tespit edildi.
- Bu önbellekler sürüm kontrolünde tutulmamalı; ancak silmeden önce platformun yeniden oluşturma gereksinimleri doğrulanmalı. `.gitignore` tek başına daha önce Git'e eklenmiş dosyaları takipten çıkarmaz.
- Bazı PNG görseller yaklaşık 1-2 MB boyutunda. Görsel boyutları, gerçek kullanım çözünürlüğü ve kalite kaybı olmadan optimize edilme imkânı incelenmeli.
- `.platform/libraries.json`, `.platform/sdks.json` ve diğer platform ayarlarında ortama özel mutlak yollar bulunduğu görüldü. Başka geliştirme ortamına taşınabilirlik test edilmeli.

## 3. İncelemede olumlu görülen altyapılar

- API yapılandırması merkezi `ApiConfig.java` üzerinden yönetiliyor.
- HTTPS kullanımına yönelik kontroller mevcut.
- API yanıt boyutu sınırlandırılmış.
- WebView dış bağlantı kontrolleri mevcut.
- Oyun varlıkları uygulama içinde bulunduğundan temel oyun içeriği çevrimdışı çalışabilecek şekilde konumlandırılmış.
- Satın alma doğrulaması sunucu tarafına bağlanmış.
- UMP/GDPR izin akışı mevcut.

Bu maddeler yalnızca kodda görülen tasarım/uygulama işaretleridir; güvenlik ve işlev garantisi değildir.

## 4. Tamamlanması gereken incelemeler

- [ ] Tüm Java sınıflarını satır bazında ve çağrı zincirleriyle yeniden kontrol et.
- [ ] `app/src/main/assets/game/` altındaki tüm JavaScript dosyalarını incele; özellikle oyun döngüsü, puan kaydı, yerel depolama, ses ve ekran uyarlamasını kontrol et.
- [ ] `NanoHTTPD.java` yerel sunucusunun erişim kapsamını, dosya yolu doğrulamasını, MIME türlerini ve yaşam döngüsünü test et.
- [ ] `AndroidManifest.xml`, ağ güvenliği yapılandırması, izinler ve exported bileşenleri doğrula.
- [ ] Reklam yükleme, gösterim, hata durumları ve reklamsız satın alma sonrasında reklamların tamamen devre dışı kaldığını test et.
- [ ] Çevrimdışı satın alma hakkı önbelleğinin bütünlük, süre ve geri alma senaryolarını test et.
- [ ] Gerçek Android Gradle derlemesi ve cihaz/emülatör testleri çalıştır.
- [ ] Görsellerin ve platform önbelleklerinin güvenli temizliği için değişiklik öncesi referans/bağımlılık kontrolü yap.

## 5. Önerilen düzeltme sırası

1. Satın alma ve hak sahipliği akışını testlerle güvenceye al.
2. Mobil algılama kodunu doğrula ve gerekiyorsa düzelt.
3. Hata raporlama/gizlilik politikasını ve log filtrelemesini gözden geçir.
4. CI'ya gerçek Android derlemesi ve test adımlarını ekle.
5. Platform önbelleklerini ve büyük görselleri bağımlılık kontrolü sonrası temizle/optimize et.
6. Kalan oyun JavaScript ve Android yapılandırma incelemesini tamamla.

## 6. Değişiklik ve test kaydı

- Bu not oluşturulurken uygulama kaynak kodunda değişiklik yapılmadı.
- Gerçek APK derlemesi ve cihaz testleri henüz tamamlanmadı.
- Her düzeltme için dosya, değişiklik özeti, test komutu/sonucu ve ilgili commit burada güncellenmeli.


## 7. 2026-12-21 düzeltme kaydı

- [x] `LifetimePurchaseManager.java`: ürün sorgularına nesil/ürün kimliği kontrolü eklendi; eski asenkron sorguların yeni ürün durumunu ezmesi engellendi.
- [x] `LifetimePurchaseManager.java`: satın alma doğrulaması sırasında ürün değişirse eski doğrulama sonucu yetki veremiyor.
- [x] `LifetimePurchaseManager.java`: yapılandırılmış ürün kimliği ile çevrimdışı satın alma yetkisi ayrı anahtarlarda saklanıyor; eski kayıtlar için geriye dönük okuma korundu.
- [x] `CMain.js`: desteklenmeyen `jQuery.browser.mobile` kaldırıldı; User-Agent, iPadOS dokunmatik desteği ve coarse-pointer algılaması eklendi.
- [x] `ErrorReporter.java`: hata metni/stack uzunlukları sınırlandı, yaygın token/anahtar/parola ve URL sorgu değerleri maskelendi, cihaz üreticisi/modeli gönderimi kaldırıldı; yalnız Android SDK seviyesi bırakıldı.
- [x] `.github/workflows/android-ci.yml`: CI doğrulama workflow dosyası tamamen silindi (kullanıcı isteği).
- [ ] Android derlemesi ve gerçek cihaz testleri henüz çalıştırılmadı. CI workflow kaldırıldığı için GitHub Actions doğrulaması da çalışmayacak.
