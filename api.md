# MobilProf API — Geliştirici Rehberi

Bu dosya, SkyStack Android uygulamasının MobilProf API sistemiyle nasıl konuştuğunu, API'nin hangi verileri döndürdüğünü, hata raporlarını nasıl gönderdiğini ve ilgili kodların iki GitHub deposunda nerede bulunduğunu açıklar.

## 1. Projeler ve sorumluluklar

### Android istemcisi — SkyStack
- GitHub: https://github.com/umttasc52/skystack
- Paket adı: `com.app.skytack`
- Uygulama slug değeri: `skystack`
- API taban adresi: `https://mobilprof.store/api/v1/apps/skystack`

Android uygulaması reklam birimi yapılandırmasını MobilProf'tan alır. Hatalar ve uyarılar sınırlı sayıda MobilProf'a gönderilir; bilgilendirme kayıtları yalnızca Logcat'te tutulur. Yakalanmamış çökmeler ayrıca raporlanır.

Önemli dosyalar:
- `app/src/main/java/com/app/skytack/ApiConfig.java` — MobilProf sunucu adresi, uygulama slug/paket kimliği, endpoint yolları, zaman aşımı ve önbellek anahtarlarının tek kaynağıdır.
- `app/src/main/java/com/app/skytack/MobilProfApi.java` — HTTPS doğrulamalı, boyut sınırlandırmalı ortak GET/POST JSON istemcisidir.
- `app/src/main/java/com/app/skytack/UtilsAdmob.java` — uygulama yapılandırmasını MobilProfApi üzerinden alır, doğrular ve son geçerli yanıtı yerel önbellekte tutar.
- `app/src/main/java/com/app/skytack/ErrorReporter.java` — tanılama kayıtlarını ortak MobilProfApi üzerinden gönderir.
- `app/src/main/java/com/app/skytack/MainActivity.java` — uygulama açılışında `ErrorReporter.install(this)` çağrısıyla yakalanmamış hata dinleyicisini kurar ve reklam yapılandırmasının yüklenmesini başlatır.
- `app/src/main/AndroidManifest.xml` — internet izni burada bulunmalıdır: `android.permission.INTERNET`.
- `app/build.gradle` veya `app/build.gradle.kts` — Android modülünün derleme ayarları, SDK ve bağımlılıkları burada tutulur.

### API sunucusu ve yönetim paneli — MobilProf
- GitHub: https://github.com/umttasc52/Mobilprof
- Canlı alan adı: https://mobilprof.store

Önemli dosyalar:
- `api.php` — `/api/v1/...` isteklerini işler. Uygulama bilgisi, Terms, Privacy Policy ve hata raporu endpoint'leri burada tanımlıdır.
- `.htaccess` — `/api/v1/...` isteklerini `api.php` dosyasına yönlendirir.
- `admin/apps.php` — uygulama kayıtlarını ve API/AdMob yapılandırmasını yönetir. Uygulama slug değeri oluşturulduktan sonra sabit kalır; uygulama adı değişikliği kurulu istemcilerin API adresini bozmaz.
- `admin/error.php` — seçilen uygulamanın hata kayıtlarını listeler; kayıtları okundu işaretleme ve temizleme işlemlerini yapar.
- `admin/menu.php` — admin panelinin ortak sol menüsüdür.
- `admin/database/schema.sql` — veritabanı tablolarının kurulum şemasıdır.
- `config/database.php` — PDO veritabanı bağlantısını sağlar (sunucu tarafındaki yapılandırma dosyası).

## 2. API adresleri

Tüm API adresleri HTTPS kullanır. `{slug}`, MobilProf admin panelinde uygulama kaydına ait benzersiz kısa addır. SkyStack için slug `skystack` değeridir.

| İşlem | HTTP | URL |
|---|---|---|
| Uygulama yapılandırmasını al | GET | `/api/v1/apps/{slug}` |
| Privacy Policy metnini al | GET | `/api/v1/apps/{slug}/privacy` |
| Terms of Service metnini al | GET | `/api/v1/apps/{slug}/terms` |
| Ürün kataloğunu al | GET | `/api/v1/apps/{slug}/products` |\n| Tek seferlik satın alımı doğrula | POST | `/api/v1/apps/{slug}/purchase` |\n| Satın alımı geri yükle/doğrula | POST | `/api/v1/apps/{slug}/restore` |\n| Hata/uyarı kaydı gönder | POST | `/api/v1/apps/{slug}/errors` |

SkyStack canlı endpoint örnekleri:
- `GET https://mobilprof.store/api/v1/apps/skystack`
- `GET https://mobilprof.store/api/v1/apps/skystack/privacy`
- `GET https://mobilprof.store/api/v1/apps/skystack/terms`
- `GET https://mobilprof.store/api/v1/apps/skystack/products`\n- `POST https://mobilprof.store/api/v1/apps/skystack/purchase`\n- `POST https://mobilprof.store/api/v1/apps/skystack/restore`\n- `POST https://mobilprof.store/api/v1/apps/skystack/errors`

GET endpoint'leri API anahtarı istemez. Başarılı yanıtlar JSON biçimindedir.

## 3. Uygulama yapılandırmasını alma

İstek:

```http
GET /api/v1/apps/skystack
Accept: application/json
```

Örnek yanıt:

```json
{
  "success": true,
  "data": {
    "app": {
      "app_name": "SkyStack",
      "slug": "skystack",
      "package_name": "com.app.skytack",
      "version_name": "1.0.0",
      "version_code": 1,
      "email": "developer@example.com",
      "updated_at": "2026-01-01 12:00:00",
      "play_store_url": null,
      "admob": {
        "app_id": "ca-app-pub-...",
        "banner_id": "ca-app-pub-.../...",
        "interstitial_id": "ca-app-pub-.../...",
        "rewarded_id": null,
        "native_id": null,
        "app_open_id": null
      },
      "privacy_url": "https://mobilprof.store/privacy/skystack",
      "terms_url": "https://mobilprof.store/terms/skystack",
      "api_url": "https://mobilprof.store/api/v1/apps/skystack"
    },
    "links": {
      "privacy": "https://mobilprof.store/privacy/skystack",
      "terms": "https://mobilprof.store/terms/skystack"
    }
  }
}
```

Notlar:
- `admob.app_id` Android SDK uygulama kimliğidir ve AndroidManifest.xml içindeki meta-data ile derleme zamanında ayarlanır. Paneldeki değer, mevcut kurulu APK'nın kimliğini uzaktan değiştirmez; banner/interstitial reklam birimi kimlikleri uzaktan yönetilir.
- Örnek değerler açıklama amaçlıdır; gerçek yanıt admin panelinde kaydedilmiş değerlere göre değişir.
- Reklam kimlikleri `data.app.admob` nesnesindedir.
- Paket adı Android'deki `Context.getPackageName()` değeriyle eşleşmelidir.
- İstemci, `success` alanı true olmadan veya paket adı eşleşmeden yapılandırmayı kullanmamalıdır.
- Boş reklam kimlikleri `null` veya boş metin olabilir; reklam isteği oluşturulmadan önce kontrol edilmelidir.

SkyStack tarafındaki uygulama:
- `UtilsAdmob.loadRemoteConfig(Runnable onComplete)` `MobilProfApi.getJson(ApiConfig.appConfigUrl())` çağrısını kullanır.
- Yanıtı `data.app` ve `data.app.admob` alanlarından okur.
- Paket adı kontrolü yapar.
- Banner ve Interstitial kimliklerini belleğe alır.
- Canlı API başarısızsa son doğrulanmış JSON yapılandırmasını `SharedPreferences` üzerinden kullanır; önbellek de geçersizse reklam kimliklerini boş bırakır ve `ErrorReporter.error(...)` çağırır.
- Ağ isteği arka plan executor'ında çalışır; tamamlanma callback'i ana Android thread'ine aktarılır.

## 4. Google Play ürün kataloğu ve satın alma doğrulaması

SkyStack, ürünleri MobilProf panelindeki aktif ürün kataloğundan alır:

```http
GET /api/v1/apps/skystack/products
```

Yanıttaki `data.products` dizisinden `product_type: inapp` olan aktif tek seferlik ürün kullanılır. `product_id` Google Play Billing sorgusunda kullanılan kimliktir; `offline_enabled` başarılı doğrulamadan sonra çevrimdışı yetki saklanmasına izin verilip verilmediğini belirtir. Uygulama, ürün kataloğunda uygun ürün yoksa satın alma işlemini devre dışı bırakır.

Satın alma tamamlandığında veya Google Play'den geri yüklenen satın alım bulunduğunda istemci şu alanları sunucuya gönderir:

```http
POST /api/v1/apps/skystack/purchase
Content-Type: application/json
```

```json
{
  "package_name": "com.app.skytack",
  "product_id": "skystack_no_ads",
  "purchase_token": "GOOGLE_PLAY_PURCHASE_TOKEN"
}
```

Geri yükleme için aynı gövde `/restore` endpoint'ine gönderilir. Uygulama yalnızca `success: true`, `data.verified: true` ve beklenen `product_id` eşleştiğinde reklamsız yetki verir. Yetki anahtarı istemciden gönderilmez; sunucu ürün kataloğundan belirler. Sunucu Google Play doğrulamasını yapar ve gerekli satın alma onayını yönetir.

SkyStack'in `LifetimePurchaseManager` sınıfı uygulama yapılandırmasını ve ürün kataloğunu ayrı ayrı yükler, yalnızca `inapp` ürününü Google Play Billing ile sorgular ve satın alma/geri yükleme token'ını ürün kimliğiyle birlikte doğrulatır. Çevrimdışı yetki yalnızca sunucuda doğrulanmış ve `offline_enabled: true` olan ürün için Android Keystore HMAC imzasıyla yerel olarak saklanır.

## 5. Privacy Policy ve Terms endpoint'leri

İstekler:

```http
GET /api/v1/apps/skystack/privacy
GET /api/v1/apps/skystack/terms
```

Başarılı yanıtın yapısı:

```json
{
  "success": true,
  "data": {
    "app": {},
    "type": "privacy",
    "body": "Yönetim panelinde kaydedilen metin...",
    "email": "contact@example.com",
    "updated_at": "2026-01-01 12:00:00",
    "web_url": "https://mobilprof.store/privacy/skystack"
  }
}
```

- `type`, `privacy` veya `terms` olur.
- `body`, admin panelinde ilgili uygulama için kaydedilen metindir.
- İlgili metin tanımlanmamışsa API `404 policy_not_found` döndürür.
- Bu verilerin kaynağı MobilProf veritabanındaki `pages` tablosudur.

## 6. Otomatik hata raporlama

### Android tarafı

Dosya: `app/src/main/java/com/app/skytack/ErrorReporter.java`

Rapor endpoint'i:

```http
POST https://mobilprof.store/api/v1/apps/skystack/errors
Content-Type: application/json; charset=utf-8
```

Gönderilen JSON:

```json
{
  "package_name": "com.app.skytack",
  "level": "error",
  "source": "admob_banner",
  "message": "Banner yüklenemedi",
  "stack": "İsteğe bağlı stack trace",
  "version": "1.0.0",
  "device": "Google Pixel / Android 35"
}
```

Alanlar:
- `package_name` — zorunlu eşleştirme alanı. MobilProf'taki uygulama paket adıyla aynı olmalıdır.
- `level` — `error`, `warning`, `fatal` veya `info`.
- `source` — hatanın oluştuğu modül/işlem.
- `message` — hata açıklaması; boş bırakılamaz.
- `stack` — varsa teknik stack trace.
- `version` — Android uygulamasının sürüm adı.
- `device` — üretici, model ve Android API seviyesi.

ErrorReporter kullanım biçimleri:

```java
// Uyarı
ErrorReporter.warning("module_name", "Açıklama");

// Hata ve Throwable
ErrorReporter.error("module_name", "İşlem başarısız", throwable);

// Yakalanmamış çökmeler
// MainActivity.onCreate() içinde:
ErrorReporter.install(this);
```

- Normal hata ve uyarılar tek iş parçacıklı executor üzerinden arka planda gönderilir; cihaz başına 60 saniyede en fazla 20 normal rapor gönderilir.
- Bilgilendirme seviyesindeki kayıtlar sunucuya gönderilmez, Logcat'te tutulur.
- Yakalanmamış çökme raporu, önceki default exception handler çağrılmadan önce senkron gönderilmeye çalışılır.
- HTTP bağlantı ve okuma zaman aşımı 10 saniyedir.
- Stack trace Android istemcisinde 6500 karakterle sınırlandırılır.
- Rapor gönderilemezse uygulamanın çalışması engellenmez; hata Logcat'e yazılır.

### MobilProf sunucu tarafı doğrulamaları

Dosya: `api.php`

Sunucu:
1. URL'deki slug ile `apps` tablosundan uygulamayı bulur.
2. JSON gövdesini okur.
3. Gövde boyutunun 12.000 byte sınırını aşmadığını kontrol eder.
4. `package_name` değerini kayıtlı uygulamanın paket adıyla karşılaştırır.
5. Seviye değerini izin verilen dört değerden birine indirger; geçersiz seviye `error` olarak kaydedilir.
6. Mesaj, stack, source, version ve device alanlarını sınırlar.
7. Kaydı `app_errors` tablosuna ekler.
8. Başarılı kayıt için HTTP 201 ve kayıt kimliğini döndürür.

Başarılı yanıt:

```json
{
  "success": true,
  "id": 123
}
```

Hata yanıtı örnekleri:

| HTTP | error | Açıklama |
|---|---|---|
| 400 | `invalid_json` | JSON gövdesi geçersiz |
| 400 | `message_required` | Mesaj alanı boş |
| 403 | `package_mismatch` | Paket adı kayıtlı uygulamayla eşleşmiyor |
| 404 | `app_not_found` | Slug ile uygulama bulunamadı |
| 405 | `method_not_allowed` | Bu endpoint için HTTP metodu desteklenmiyor |
| 413 | `payload_too_large` | Gövde 12 KB sınırını aşıyor |
| 429 | `rate_limited` | Uygulama/IP başına dakikada 60 hata raporu sınırı aşıldı |
| 503 | `service_unavailable` | Sunucu/veritabanı işlemi başarısız |

### Veritabanı

Tablo: `app_errors`

Tanım hem `admin/database/schema.sql` içinde bulunur hem de `api.php` ve `admin/error.php` tarafından `CREATE TABLE IF NOT EXISTS` ile güvenceye alınır.

| Kolon | Amaç |
|---|---|
| `id` | Otomatik kayıt kimliği |
| `app_slug` | Kaydın ait olduğu uygulama |
| `level` | error / warning / fatal / info |
| `message` | Kısa hata açıklaması |
| `stack` | Teknik hata izi |
| `source` | Kaynak modül |
| `app_version` | Uygulama sürümü |
| `device` | Cihaz ve Android bilgisi |
| `is_read` | Admin tarafından okundu durumu |
| `created_at` | Kayıt zamanı |

Her kayıt `app_slug` ile ilişkilendirilir. Böylece bir uygulamanın hata kayıtları başka uygulamanın hata sayfasında gösterilmez.

## 7. Admin panelinde hata kayıtlarını görüntüleme

Dosyalar:
- `admin/apps.php` — uygulama düzenleme ekranındaki “Hata sayfasını aç” bağlantısı.
- `admin/error.php` — hata kayıtlarının listelendiği sayfa.
- `admin/menu.php` — ortak panel menüsü.

Sayfa adresi:

```text
https://mobilprof.store/admin/error.php?app=skystack
```

Admin sayfası:
- Admin oturumu kontrolü yapar.
- Sadece URL'deki slug'a ait kayıtları getirir.
- En yeni 500 kaydı listeler.
- Okunmamış kayıt sayısını gösterir.
- Tüm kayıtları okundu işaretleyebilir.
- Seçilen uygulamanın tüm hata kayıtlarını silebilir.
- Stack trace ayrıntılarını açılır bölümde gösterir.
- Okundu işaretleme ve temizleme işlemlerinde CSRF token doğrulaması yapar.

## 8. Yeni bir uygulamayı sisteme bağlama

1. MobilProf admin panelinde uygulamayı oluştur.
2. Uygulama adı, slug ve Android paket adını doğru kaydet.
3. AdMob kimliklerini ilgili alanlara gir.
4. Android projesinde API URL'sini yeni slug'a göre ayarla.
5. `ApiConfig.java` içindeki `BASE_URL`, `APP_SLUG` ve `EXPECTED_PACKAGE` değerlerini yeni uygulamaya göre değiştir.
6. Uygulama açılışında `ErrorReporter.install(this)` çağrısının bir kez yapıldığından emin ol.
7. AndroidManifest içinde internet iznini doğrula.
8. Yeni APK'yı derle, yükle ve gerçek cihazda test et.
9. MobilProf admin panelinde ilgili uygulamanın hata sayfasını açarak raporların geldiğini doğrula.

SkyStack için mevcut sabitler:

```java
// ApiConfig.java tek kaynak olarak kullanılır:
ApiConfig.errorsUrl();
ApiConfig.EXPECTED_PACKAGE;
```

Yeni uygulama eklenirken bu sabitleri başka uygulamaya ait değerlerle bırakma. Yanlış slug veya paket adı raporların reddedilmesine neden olur.

## 9. Güvenlik ve işletim notları

- API GET uçları herkese açıktır; hassas veri döndürülmemelidir.
- Android istemcisindeki `ApiConfig` yalnızca herkese açık endpoint ve uygulama kimliği ayarlarını tutar; sunucu sırrı/API anahtarı burada saklanmaz.
- `MobilProfApi` yalnızca HTTPS `mobilprof.store` isteklerine izin verir, yönlendirmeleri takip etmez ve yanıt boyutunu sınırlar.
- Reklam birimi kimlikleri API'den alınır; Google Mobile Ads App ID ise SDK'nın manifest başlangıç gereksinimi nedeniyle AndroidManifest.xml içinde build-time sabitidir ve uzaktan değiştirilmez.
- Hata raporu POST endpoint'i API anahtarı kullanmaz. Sunucu, slug ve paket adı eşleşmesini kontrol eder ve her uygulama/IP için dakikada 60 rapor sınırı uygular. IP adresinin kendisi yerine SHA-256 özeti saklanır. Limit aşımında HTTP 429 `rate_limited` döner. Paket adı gizli bir kimlik doğrulama anahtarı değildir.
- Üretim ortamında IP/slug bazlı hız sınırlaması, istek imzası veya uygulamaya özel token eklenmesi değerlendirilebilir.
- İstemciye veritabanı parolası veya admin oturum bilgisi kesinlikle eklenmemelidir.
- Stack trace ve cihaz bilgileri tanılama verisidir; gereksiz kişisel veri göndermeyin.
- API yanıtları `Cache-Control: no-store` başlığıyla gönderilir.
- Android hata raporlama sistemi ağ hatasında uygulamanın ana akışını durdurmaz.
- Bu dokümandaki JSON yanıtları şemayı anlatan örneklerdir; gerçek alan değerleri veritabanındaki kayıtlara bağlıdır.

## 10. Hata ayıklama kontrol listesi

Rapor gelmiyorsa sırayla kontrol et:

1. Telefonda internet bağlantısı var mı?
2. AndroidManifest içinde `INTERNET` izni var mı?
3. İstek URL'sindeki slug doğru mu?
4. JSON içindeki `package_name`, MobilProf uygulama kaydıyla birebir aynı mı?
5. MobilProf API yanıtı HTTP 201 mi?
6. API sunucusunda PHP hata kayıtları veya veritabanı bağlantı hatası var mı?
7. Admin panelinde doğru uygulamanın hata sayfası mı açılıyor?
8. Test edilen APK, ErrorReporter entegrasyonunu içeren güncel kaynak koddan mı derlendi?

Logcat filtreleri:
- `SkyStackErrors` — hata raporlama gönderim sorunları.
- `SkyStackAds` — API reklam yapılandırması ve AdMob akışı.

---

## 11. Kod değişikliği yaparken

- API endpoint veya JSON alanlarını değiştiriyorsan önce MobilProf `api.php` dosyasını incele.
- Android'in okuduğu alanları değiştiriyorsan SkyStack `UtilsAdmob.java` dosyasını aynı değişiklikle güncelle.
- Hata raporu formatını değiştiriyorsan SkyStack `ErrorReporter.java` ve MobilProf `api.php` birlikte güncellenmelidir.
- Admin hata ekranı veya kayıt işlemi değişiyorsa MobilProf `admin/error.php` dosyasını incele.
- Veritabanı alanı ekleniyorsa MobilProf `admin/database/schema.sql` ve çalışma zamanındaki tablo oluşturma sorguları da uyumlu tutulmalıdır.
- İki repository ayrı projelerdir. Birindeki değişiklik diğerine otomatik yansımaz; uyumlu değişiklikleri iki tarafta da commit et.
