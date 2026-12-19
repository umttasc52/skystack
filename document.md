# Reward App – Kurulum ve Yapılandırma Rehberi

Bu doküman, projeyle birlikte verilen **Reward App Setup** PDF'sindeki metinler ve ekran görüntülerinden derlenmiştir. PDF'de bazı konular yalnızca video bağlantısı veya ekran görüntüsü olarak anlatıldığından, kaynakta bulunmayan adımlar tahmin edilerek eklenmemiştir.

## 1. Android Studio kurulumu

1. Android Studio'nun güncel sürümünü [resmî Android Studio sayfasından](https://developer.android.com/studio/) indirin ve kurun.
2. Android Studio'yu açın.
3. **Open** seçeneğini kullanarak proje klasörünü seçin ve projeyi içe aktarın.

## 2. Uygulama adını değiştirme

Android Studio'da şu dosyayı açın:

`app/src/main/res/values/strings.xml`

Uygulama adını `app_name` anahtarındaki değer belirler:

```xml
<string name="app_name">Reward App</string>
<string name="app_name_part_one" translatable="false">Reward</string>
<string name="app_name_part_two" translatable="false">App</string>
```

Uygulama adını değiştirmek için `app_name` değerini düzenleyin. Projede adın farklı ekranlarda nasıl kullanıldığına bağlı olarak `app_name_part_one` ve `app_name_part_two` değerlerini de güncelleyin.

## 3. Uygulama ikonunu değiştirme

Kaynak dokümanın verdiği video rehberi:

[How to change App Icon](https://youtu.be/wsocK9ounis)

## 4. Android package name değiştirme

Kaynak dokümanın verdiği video rehberi:

[How to change package name](https://youtu.be/-uLRtkzjXsA)

Package name değişikliği yaparken uygulama kimliğiyle ilişkili yapılandırmaların da kontrol edilmesi gerekir. PDF bu işlemin ayrıntılı adımlarını vermediği için video rehber esas alınmalıdır.

## 5. Uygulama renklerini değiştirme

Android Studio'da şu dosyayı açın:

`app/src/main/res/values/colors.xml`

Kaynak ekran görüntüsünde özellikle aşağıdaki renk kaynakları gösterilmektedir:

- `colorPrimary`
- `colorPrimaryDark`
- `colorAccent`

İstenen renkleri bu kaynakların değerlerini değiştirerek tanımlayın. Aynı dosyada alt gezinme, metin, arka plan ve diğer arayüz renkleri için de kaynaklar bulunabilir.

## 6. Intro / tanıtım slaytlarını düzenleme

Kaynak dokümana göre intro slaytlarının başlık ve açıklamaları `Config.java` dosyasında düzenlenir.

Dosyada aşağıdaki alanlar gösterilmiştir:

- Slayt 1: `SLIDE_ONE_HEADLINE`, `SLIDE_ONE_DESCRIPTION`
- Slayt 2: `SLIDE_TWO_HEADLINE`, `SLIDE_TWO_DESCRIPTION`
- Slayt 3: `SLIDE_THREE_HEADLINE`, `SLIDE_THREE_DESCRIPTION`

İlgili sabitlerin metinlerini uygulamanın kendi başlık ve açıklamalarıyla değiştirin. Slayt görselleri de aynı yapılandırmada `SLIDE_ONE_ICON`, `SLIDE_TWO_ICON` ve `SLIDE_THREE_ICON` alanlarıyla gösterilmiştir.

## 7. Google ile giriş

PDF'de bu bölüm **Setup Google Login** başlığıyla yer alıyor. Ancak ayrıntılı metin adımları verilmemiş; yalnızca konu başlığı bulunuyor. Google giriş yapılandırması için projedeki mevcut Firebase / Google Sign-In yapılandırması ve sağlayıcının güncel talimatları kontrol edilmelidir.

## 8. Admin Panel kurulumu

Kaynak dokümanın verdiği video rehberi:

[How to Setup Admin Panel](https://youtu.be/RsnbI4j0ZiA)

## 9. Firebase push notification kurulumu

Kaynak dokümanın verdiği video rehberi:

[How to Setup Firebase Push Notification](https://youtu.be/VXgS9Hejm8c)

PDF'nin ekran görüntüsünde ayrıca admin panel klasöründeki `.env` dosyasına Firebase anahtarının eklenmesi gerektiği belirtilmektedir. Örnek satır:

```dotenv
FIREBASE_KEY="YOUR_FIREBASE_KEY"
```

Gerçek anahtar değerini Firebase projesinden alın. Gizli anahtarları Git deposuna veya herkese açık dosyalara eklemeyin.

## 10. Android uygulamasında sunucu URL'si

PDF, uygulamadaki Server URL ayarının yapılmasını ayrı bir başlık olarak listeliyor; ayrıntılı yazılı adımlar yerine bir **How to setup** bağlantısı veriyor. Uygulamanın API adresi, kullanılan proje sürümündeki yapılandırma dosyasına göre ayarlanmalıdır. Bu PDF tek başına dosya veya değişken adını kesinleştirmiyor.

## 11. E-posta SMTP ayarları

Kaynak doküman, SMTP ayarlarının admin panel klasöründeki `.env` dosyasında yapıldığını gösteriyor. Ekran görüntüsünde aşağıdaki Laravel mail değişkenleri yer alıyor:

```dotenv
MAIL_MAILER=smtp
MAIL_HOST=smtp.example.com
MAIL_PORT=465
MAIL_USERNAME=
MAIL_PASSWORD=
MAIL_ENCRYPTION=ssl
MAIL_FROM_NAME="${APP_NAME}"
MAIL_FROM_ADDRESS="no-reply@example.com"
```

Değerleri kendi e-posta servis sağlayıcınızın verdiği bilgilerle doldurun. `MAIL_HOST`, port, kullanıcı adı, parola ve şifreleme türü sağlayıcınıza göre değişebilir. SMTP parolasını kaynak koda yazmayın; sunucudaki üretim `.env` dosyasında saklayın.

## 12. Günlük görev (Daily Task) ayarları

Admin panelinde şu menü yolunu izleyin:

**Admin Panel → App Setting → Task Setting**

PDF'deki ekran görüntüsü, günlük görev ve görev ödülleriyle ilgili ayarların bu bölümden yönetildiğini gösteriyor. Görseldeki küçük alan adları tam olarak okunamadığından, tek tek ayar isimleri burada kesin bilgi olarak listelenmemiştir.

## 13. Güvenlik ayarları

Admin panelinde şu menü yolunu izleyin:

**Admin Panel → App Setting → Security Setting**

PDF, aynı IP adresinden hesap oluşturma sayısını sınırlamak için **One IP** ayarını açıklıyor. Açıklamaya göre bu değer, aynı IP adresinden kaç hesabın oluşturulabileceğini belirler.

Bu sınırı uygulamanın kullanım politikasına göre ayarlayın.

## 14. Ülke engelleme (Country Block Access)

PDF'nin son sayfasında ülke bazlı erişim engelleme gösteriliyor.

Menü yolu:

**Admin Panel → App Setting → Block Country**

Belgede, erişimi engellenecek ülkelerin ISO ülke kodlarının virgülle ayrılarak girilebileceği belirtiliyor. Örnek olarak `IN,USA,CA` verilmiş. Ülke kodlarını panelin beklediği biçimde girin ve ayarı kaydedin.

## 15. Destek

Kaynak PDF'nin son bölümünde destek için **Click here** bağlantısı bulunuyor; ancak bağlantının hedef adresi metin olarak çıkarılamadığı için burada bağlantı verilmemiştir.

---

## Kaynak ve kapsam notu

Bu rehber, repodaki `Documentation/Document.pdf` dosyasının 7 sayfasındaki metin ve ekran görüntülerine dayanır. PDF; Android Studio kurulumu, uygulama adı/ikonu/package name/renkleri, intro slaytları, Google giriş, admin panel, Firebase bildirimleri, sunucu URL'si, SMTP, günlük görev, güvenlik ve ülke engelleme başlıklarını kapsar.

Google giriş, sunucu URL'si ve bazı kurulum konularında PDF yalnızca başlık veya video bağlantısı verdiği için ayrıntılı teknik adımlar bu kaynakta mevcut değildir.
