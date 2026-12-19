# Reward App – Kurulum, Yapılandırma ve Kod İnceleme Rehberi

Bu rehber, repodaki AndroidRewardApp Java projesi ile Reward App Setup PDF'si birlikte incelenerek güncellenmiştir. Dosya yolları ve davranışlar mevcut kaynak koddan doğrulanmıştır. PDF'deki kodla uyuşmayan eski yönlendirmeler düzeltilmiştir.

## 1. Android Studio ve proje yapısı

Android Studio ile AndroidRewardApp klasörünü açın. Proje Java kullanır.

Mevcut proje ayarları:
- Namespace ve applicationId: com.app.rewardapp
- compileSdk: 36
- minSdk: 23
- targetSdk: 36
- Java source/target: 1.8
- Android Gradle Plugin: 8.9.1
- Gradle Wrapper: 8.11.1
- versionCode: 1, versionName: 1.0

Temel dosyalar:
- AndroidRewardApp/build.gradle
- AndroidRewardApp/app/build.gradle
- AndroidRewardApp/gradle/wrapper/gradle-wrapper.properties
- AndroidRewardApp/app/src/main/AndroidManifest.xml

## 2. API adresi ve API anahtarı

Bu projede API ayarları PDF'de anlatıldığı gibi bir Java sabitinde değil, Gradle özelliklerinde tutuluyor.

1. AndroidRewardApp/gradle.properties dosyasında API_URL ve API_KEY özelliklerini tanımlayın.
2. app/build.gradle bu değerleri BuildConfig.API_URL ve BuildConfig.API_KEY alanlarına aktarıyor.
3. util/Const.java API_URL değerini alıyor.
4. util/Constant_Api.java içindeki iurlog() URL'yi iki kez Base64 decode ediyor.
5. restApi/WebApi.java Retrofit temel adresini bu çözülmüş URL'den alıyor.

Örnek şablon:

    API_URL=<API adresinin iki kez Base64 kodlanmış hali>
    API_KEY=<projenin API anahtarı>

API_URL düz URL değil, iki kez Base64 kodlanmış değer bekliyor. Decode sonrası adres HTTPS olmalı ve Retrofit base URL biçimine uygun şekilde sonlandırılmalıdır.

API_KEY APK içine BuildConfig olarak derlenir ve APK'dan çıkarılabilir. Bu nedenle gizli sunucu anahtarı gibi kabul edilmemeli; gerçek yetkilendirme backend tarafında yapılmalıdır. Gerçek değerleri Git deposuna commit etmeyin.

## 3. Uygulama adı

Dosya: AndroidRewardApp/app/src/main/res/values/strings.xml

app_name kaynağını değiştirin. AndroidManifest.xml içindeki android:label bu kaynağı kullanır. Dil kaynakları values-tr, values-es ve values-ar klasörlerindedir. Ana app_name kaynağı translatable=false olduğu için uygulama adının dile göre değişmesi isteniyorsa bu ayrıca düzenlenmelidir.

## 4. Uygulama ikonu

Launcher ikonları AndroidRewardApp/app/src/main/res altındaki mipmap kaynaklarındadır. Adaptive icon tanımları:
- mipmap-anydpi-v26/ic_launcher.xml
- mipmap-anydpi-v26/ic_launcher_round.xml

İkon görsellerini ve adaptive icon arka planını birlikte güncelleyin.

PDF videosu: https://youtu.be/wsocK9ounis

## 5. Package name / applicationId

Mevcut namespace ve applicationId com.app.rewardapp değerindedir. Firebase yapılandırmasındaki Android package name de aynı değerdedir.

Değişiklikte app/build.gradle, Java paketleri, manifest, Firebase Console Android uygulama kaydı ve google-services.json birlikte güncellenmelidir. Google OAuth istemci ayarları da yeni kimliğe göre düzenlenmelidir.

PDF videosu: https://youtu.be/-uLRtkzjXsA

## 6. Uygulama renkleri

Gündüz renkleri: AndroidRewardApp/app/src/main/res/values/colors.xml

Önemli kaynaklar: colorPrimary, colorPrimaryDark ve colorAccent. Aynı dosyada metin, arka plan, alt gezinme ve gradyan renkleri de bulunur. Koyu tema için values-night/colors.xml dosyasını da kontrol edin.

## 7. Intro / tanıtım slaytları

PDF'deki bu bölüm mevcut kodla uyuşmuyor. PDF başlık ve açıklamaların Config.java içinde olduğunu söylüyor; ancak repodaki Config.java metinleri değil, dil ayarı ve animasyon kaynaklarını tutuyor.

Gerçek başlık ve açıklama kaynakları:
- AndroidRewardApp/app/src/main/res/values/strings.xml
- AndroidRewardApp/app/src/main/res/values-tr/strings.xml
- AndroidRewardApp/app/src/main/res/values-es/strings.xml
- AndroidRewardApp/app/src/main/res/values-ar/strings.xml

Metin anahtarları:
- intro_slide_title1 ve intro_slide_one_description
- intro_slide_title2 ve intro_slide_two_description
- intro_slide_title3 ve intro_slide_thre_description

Animasyon kaynakları AndroidRewardApp/app/src/main/java/com/app/rewardapp/Config/Config.java içinde tanımlıdır:
- SLIDE_ONE_ICON = R.raw.welcome
- SLIDE_TWO_ICON = R.raw.invite
- SLIDE_THREE_ICON = R.raw.slide_three

JSON animasyonları app/src/main/res/raw klasöründedir. Slaytların oluşturulduğu sınıf ui/activity/IntroActivity.java dosyasıdır. İlk slayt başlığında Reward kelimesi uygulama adıyla değiştirilir.

## 8. Google ile giriş

Google Sign-In kodu ui/activity/FrontLogin.java içindedir. Mevcut akış:
- GoogleSignInOptions.DEFAULT_SIGN_IN kullanır.
- requestEmail() çağırır.
- Google hesabının adını, e-postasını, fotoğraf URL'sini ve ID'sini backend'e gönderir.
- Backend başarılı yanıt verirse oturum bilgilerini kaydeder.

Firebase yapılandırması AndroidRewardApp/app/google-services.json dosyasındadır. Mevcut package name com.app.rewardapp ile eşleşmektedir. Kendi Firebase projenizde bu package name ile Android uygulaması kaydedin ve kendi google-services.json dosyanızı kullanın. Google OAuth ayarlarında SHA-1/SHA-256 sertifika parmak izlerini ve OAuth istemci yapılandırmasını kontrol edin.

Kod inceleme notu: Android tarafında requestIdToken() veya requestServerAuthCode() çağrısı görünmüyor; yalnızca e-posta isteniyor ve Google hesabının getId() değeri backend'e gönderiliyor. Backend'in Google kimliğini güvenilir biçimde doğruladığı teyit edilmelidir. Yalnızca istemciden gelen ad/e-posta/ID bilgilerine güvenilmemelidir.

## 9. Admin Panel ve backend

Admin Panel, Android uygulamasından ayrı backend bileşenidir.

PDF videosu: https://youtu.be/RsnbI4j0ZiA

Android tarafında Retrofit uç noktaları restApi/WebApi.java içinde tanımlıdır. Örnek uç noktalar api/v1/configv2, api/v1/login, api/v1/signup ve api/v1/offers şeklindedir. API temel adresi BuildConfig.API_URL üzerinden sağlanır.

## 10. Push notification ve Firebase

PDF'de verilen video: https://youtu.be/VXgS9Hejm8c

Mevcut Android kodunda bildirim başlatma OneSignal ile yapılmaktadır:
- App.java içinde OneSignal.initWithContext() ve OneSignal.setAppId() çağrıları vardır.
- OneSignal App ID, res/values/strings.xml içindeki one_signal_appid kaynağından okunur.
- FrontLogin ekranı OneSignal bildirim izni istemini tetikler.

Projede ayrıca Firebase BoM, Firebase Analytics ve google-services.json vardır. Bu, push bildirimlerinin doğrudan Firebase SDK ile yönetildiğini tek başına göstermez; mevcut kodda görünen bildirim sağlayıcısı OneSignal'dır.

PDF'nin admin .env örneğinde FIREBASE_KEY satırı gösterilir. Bu anahtarın backend tarafında nerede kullanıldığı admin panel kodundan doğrulanmalıdır. Sunucu özel anahtarlarını Android uygulamasına veya herkese açık Git deposuna koymayın.

## 11. SMTP e-posta ayarları

PDF, SMTP ayarlarının admin panel üretim .env dosyasında yapıldığını gösterir. Laravel tarzı örnek:

    MAIL_MAILER=smtp
    MAIL_HOST=smtp.example.com
    MAIL_PORT=465
    MAIL_USERNAME=your-mailbox@example.com
    MAIL_PASSWORD=your-mailbox-password
    MAIL_ENCRYPTION=ssl
    MAIL_FROM_NAME="${APP_NAME}"
    MAIL_FROM_ADDRESS="no-reply@example.com"

Değerleri e-posta sağlayıcınızın verdiği bilgilerle doldurun. Port ve şifreleme sağlayıcıya göre değişebilir. SMTP parolasını repoya commit etmeyin.

## 12. Günlük görev ayarları

Admin Panel → App Setting → Task Setting

PDF ekran görüntüsü günlük görev ve görev ödüllerinin bu bölümden ayarlandığını gösteriyor. Görseldeki küçük alan adları net okunmadığı için burada tek tek ayar isimleri belirtilmemiştir.

## 13. Güvenlik ayarları

Admin Panel → App Setting → Security Setting

PDF'deki One IP ayarı aynı IP adresinden oluşturulabilecek hesap sayısını sınırlar. Limiti uygulamanızın kötüye kullanım politikasına göre belirleyin.

## 14. Ülke engelleme

Admin Panel → App Setting → Block Country

PDF, engellenecek ülkelerin kodlarının virgülle ayrılarak girilebildiğini belirtiyor; örnek olarak IN,USA,CA verilmiş. Kod biçiminin backend tarafından beklenen standarda uyduğunu doğrulayın.

## 15. Dil desteği

İngilizce kaynaklar values/strings.xml, Türkçe values-tr/strings.xml, İspanyolca values-es/strings.xml ve Arapça values-ar/strings.xml altındadır.

Varsayılan dil Config.DEFAULT_LANGUAGE ile belirlenir. LanguageActivity backend'den dil listesini alır ve seçilen dili Session.SELECTED_LANGUAGE içinde saklar. ApiClient API isteklerine lang başlığını ekler. Yeni dil eklenirse ilgili kaynak klasörleri ve tüm string anahtarları tamamlanmalıdır.

## 16. Android kod incelemesinde tespit edilen riskler

1. Cleartext trafik: AndroidManifest.xml içinde android:usesCleartextTraffic="true" bulunuyor. Üretimde mümkünse kaldırılmalı; API yalnızca HTTPS kullanmalıdır.
2. HTTP BODY logları: restApi/ApiClient.java içinde HttpLoggingInterceptor.Level.BODY etkin. Üretim sürümünde kapatılmalı; kullanıcı verileri veya oturum tokenları loglara düşebilir.
3. Parolanın yerel saklanması: util/Session.java PASSWORD alanını SharedPreferences içinde saklıyor; Splash otomatik girişte bu parolayı kullanıyor. Kalıcı parola yerine güvenli token tabanlı oturum tasarlanmalıdır.
4. API anahtarı mobil uygulamada: API_KEY BuildConfig içine derleniyor ve APK'dan çıkarılabilir. Gizli sunucu anahtarı olarak kullanılmamalıdır.
5. Google Sign-In: İstemci ID token/server auth code talep etmiyor. Backend doğrulaması ayrıca incelenmelidir.
6. Firebase istemci yapılandırması: google-services.json repoda. İçindeki istemci API anahtarı mobil Firebase yapılandırmasının parçasıdır; tek başına sunucu özel anahtarı değildir. Google Cloud API kısıtları ve Firebase güvenlik kuralları yapılandırılmalıdır.
7. Reklam kimliği: AndroidManifest.xml içindeki Google Mobile Ads Application ID test örneği değeridir. Yayın öncesi gerçek AdMob uygulama kimliği kullanılmalıdır.
8. Güncel Android davranışları: targetSdk 36 kullanılıyor. Bildirim izni, edge-to-edge ve yeni platform gereksinimleri gerçek cihazlarda test edilmelidir.
9. Dinamik bağımlılık: app/build.gradle içinde facebook-adapter:+ gibi dinamik sürüm kullanımı var. Tekrarlanabilir release derlemeleri için sürümler sabitlenmelidir.

## 17. Destek

PDF'nin son bölümünde destek için Click here bağlantısı bulunuyor; hedef adres metin olarak çıkarılamadığı için burada verilmemiştir.

---

## İnceleme kapsamı ve doğrulama durumu

Bu doküman, Android Java kaynaklarının ve Reward App Setup PDF'sinin statik incelemesine dayanır. Temel yapılandırma, intro, API bağlantısı, oturum, Google Sign-In, bildirim başlatma, manifest, Gradle ve kaynak dosyaları incelenmiştir.

Bu çalışma Android Studio derlemesi, cihaz testi, backend entegrasyon testi veya penetrasyon testi değildir. Google OAuth doğrulaması, push bildirimlerinin uçtan uca çalışması, backend SMTP/Firebase anahtarlarının kullanımı ve reklam hesaplarının canlı yapılandırması ayrıca test edilmelidir.

## 18. Admin panel otomatik deploy

GitHub Actions üzerinden FTP dağıtımı yapılandırılmıştır. `main` dalına aşağıdaki yollarda değişiklik içeren bir push yapıldığında workflow otomatik çalışır:
- `admin/**`
- `.github/workflows/deploy.yml`

Dağıtım elle de GitHub → Actions → Gainway admin deployment → Run workflow yoluyla başlatılabilir.

Workflow, depodaki `admin/` klasörünün içeriğini FTP ile sunucuda `FTP_SERVER_DIR` secret'ında tanımlanan dizine yükler. FTP bağlantı bilgileri GitHub Actions Secrets içinde tutulur; `.env` ve `.env.*` dosyaları yükleme dışında bırakılır. Sunucudaki üretim `.env` dosyasını FTP ile üzerine yazmayın veya Git deposuna eklemeyin.

FTP aktarımının başarılı olması Laravel uygulamasının tamamen çalıştığını tek başına doğrulamaz. Sunucuda PHP/Laravel gereksinimleri, `vendor/` bağımlılıkları, `public/` web kök dizini, dosya izinleri ve gerekli veritabanı ayarları ayrıca kontrol edilmelidir.
