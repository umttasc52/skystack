GAINWAY - REPO KOD INCELEME NOTLARI
Tarih: 19.12.2026
Repo: https://github.com/umttasc52/gainway
Dal: main

1. INCELEME KAPSAMI
- GitHub main dalindaki recursive dosya agaci incelendi: 747 dosya kaydi, tree truncated=false.
- Android Java/Gradle/Manifest/REST istemci kodlarindan ve Laravel/PHP backend, Composer, .env, veritabani SQL dosyalarindan secili kritik dosyalar okundu.
- Bu inceleme statik kod incelemesidir. Android derlemesi, PHP testleri, veritabani kurulumu, canli API istekleri ve cihaz uzerinde calisma testi yapilmadi.
- Bu nedenle asagidaki bulgular koddan dogrudan gorulenler ve calistirma gerektiren supheler olarak ayrilmistir.

2. PROJENIN GENEL YAPISI
- Android istemci: AndroidRewardApp/ (Java, Gradle, AndroidX, Retrofit/OkHttp).
- Android ek modulu: AndroidRewardApp/luckyWheel/.
- Backend: admin_panel/ (Laravel 8 tabanli PHP uygulamasi).
- Veritabani: Database/db.sql ve Database/6.2 to 6.3 db update.sql.
- Uygulama; kullanici kaydi/girisi, profil, dil, odul/coin, gorev, oyun, spin, scratch, video, teklif/offerwall, davet ve reklam agi entegrasyonlari iceriyor.
- Kaynaklarda urun adi/kimligi hala genel "Reward App" ve paket adi com.app.rewardapp olarak gorunuyor. GainWay markasi icin yeniden adlandirma ve uygulama kimligi karari verilmeli.

3. KRITIK - GUVENLIK VE YAYIN ONCESI ENGELLER

3.1. Backend .env dosyasi public repoda
- admin_panel/.env repoya eklenmis. Dosyada APP_KEY, veritabani erisim bilgileri, SMTP bilgileri, Pusher anahtarlari ve uygulama ayarlari bulunuyor.
- Degerler bu notta bilerek yazilmadi.
- Risk: Repo public oldugu icin bu degerler ifsa olmus kabul edilmeli.
- Yapilacaklar:
  1) Veritabani kullanicisinin sifresini degistir; eski DB kullanicisini/anahtarini iptal et.
  2) SMTP sifresini ve Pusher anahtar/secret degerlerini yenile.
  3) APP_KEY degisiminin mevcut sifreli session/cookie verilerini gecersiz kilabilecegini planla; kontrollu sekilde yenile.
  4) admin_panel/.env dosyasini Git gecmisinden de temizle (yalnizca son committen silmek yeterli degil); gerekiyorsa git-filter-repo/BFG kullan.
  5) admin_panel/.env dosyasini .gitignore'a ekle; .env.example dosyasi olustur ve yalnizca bos/ornek degerler tut.
  6) Sunucuya gercek .env dosyasini guvenli yoldan yerlestir.
- Bu islem ilk sirada yapilmali. Dosyayi sadece silmek, daha once commit edilmis sirlarin ifsasini geri almaz.

3.2. Android derleme ayarlari icinde API anahtari
- AndroidRewardApp/gradle.properties icinde API_URL ve API_KEY degerleri repoda tutuluyor.
- API_KEY uygulama kaynak kodu/derleme paketi icinde kullanildiginda gizli kabul edilemez. Sunucu tarafinda sinirlandirma, rotasyon ve kotaya alma uygulanmali.
- Gercek anahtar degerini bu dosyada tutmak yerine local/CI secret ayarina tasimak; repoya ornek/placeholder bir deger koymak onerilir.
- API_URL de Base64 benzeri kodlama ile saklansa da bu sifreleme/gizlilik saglamaz.

3.3. Android HTTP guvenlik ayarlari
- AndroidManifest.xml icinde android:usesCleartextTraffic="true" acik.
- Uygulama yalnizca HTTPS kullanacak sekilde duzenlenmeli; HTTP zorunlu bir eski servis yoksa cleartext kapatilmali.
- ApiClient.java icinde HttpLoggingInterceptor.Level.BODY etkin. Release derlemede kullanici verileri, token veya API cevaplari loglara dusmemesi icin logging kapatilmali ya da guvenli seviyeye alinmali.

3.4. Backend giris kodunda null kontrolu hatasi
- admin_panel/app/Http/Controllers/Api/v1/UserAuth.php dosyasinda decrypt sonucu null ise calisan blok, ayni anda $req['dt_x_X'] gibi dizi alanlarina erisiyor.
- $req null iken dizi anahtarina erisim hata uretebilir. Bu dal, sabit/genel hata cevabi verecek sekilde duzeltilmeli; null degerden alan okunmamali.

3.5. Backend route ve giris dosyalari eksik gorunuyor
- admin_panel/app/Providers/RouteServiceProvider.php, routes/web.php ve routes/api.php dosyalarini base_path('routes/...') altinda yuklemeye calisiyor.
- main dal dosya agacinda routes/web.php, routes/api.php ve admin_panel/public/index.php gorunmuyor.
- Bu dosyalar gercekten yoksa Laravel uygulamasi normal HTTP giris/route kaydi yapamaz. Sunucuya deploy etmeden once eksik Laravel iskelet dosyalari ve route tanimlari geri konmali.
- GitHub agacinda yokluk dogrudan goruldu; calisan sunucuda baska bir deploy kopyasi olup olmadigi bu incelemede dogrulanmadi.

4. ANDROID UYGULAMASI BULGULARI

4.1. Gradle ve bagimliliklar
- app/build.gradle: compileSdk 36, targetSdk 36, minSdk 23, Java 8.
- AGP 8.9.1 kullaniliyor.
- settings.gradle icinde include ':app' satiri iki kez tanimli; tek include satirina indirilmeli.
- app/build.gradle icinde com.facebook.android:audience-network-sdk ile Facebook mediation adapter ve diger reklam aglari bir arada. Ayni reklam aginin birden fazla mediation yolu/SDK versiyonu cakisma ve APK boyutu riski tasir; bagimlilik agaci ve Gradle build ile kontrol edilmeli.
- com.applovin.mediation:facebook-adapter:+ dinamik '+' surumu kullaniyor. Sabitlenmis surum tercih edilmeli; aksi halde ayni commit ileride farkli bagimlilik indirebilir.
- AndroidX/Google Play Services ve reklam SDK surumleri birlikte test edilmeli. compileSdk 36 hedeflenmis olmasi tum bagimliliklarin uyumlu oldugunu kanitlamaz.
- Projede Gradle wrapper dosyalari gorunmuyor; standart ./gradlew ile tekrarlanabilir build icin wrapper eklenmeli.
- Test klasorlerinde yalnizca ornek Android/JUnit testleri gorunuyor; gercek uygulama akisi testleri yetersiz.

4.2. Oturum ve sifre saklama
- Session.java icindeki saveUserData metodu kullanici sifresini SharedPreferences'a PASSWORD anahtariyla yaziyor.
- Kullanici sifresi cihazda duz metin olarak saklanmamali. Oturum icin sunucu tokeni kullanilmali; parola kaydedilmemeli.
- saveUserData icinde ACTYPE alanina acType yerine token yaziliyor. Bu muhtemel kopyala-yapistir hatasi; duzeltilmeli.
- Logout() temizligi token, profil ve diger oturum alanlarini da kapsayacak sekilde tek edit isleminde gozden gecirilmeli.

4.3. Retrofit istemcisi
- ApiClient.java icinde Retrofit nesnesi static tek instance. Ilk olusturuldugu anda Session nesnesi interceptor tarafindan yakalaniyor.
- Dil veya token oturum degistiginde ayni static istemcinin eski context/session degerlerini kullanma riski test edilmeli. Tercihen application context ve her istekte guncel oturum degeri okunmali.
- ApiClient.getClient VPN kontrolunde null dondurebiliyor; cagiran kodlarin Objects.requireNonNull kullanmasi uygulama kapanmasina neden olabilir. Null yerine acik hata sonucu/istisna politikasi uygulanmali.

4.4. Dil degistirme
- LanguageActivity.java, Locale ve Resources.updateConfiguration kullaniyor. Bu API eski yaklasimdir; yeni Android surumlerinde locale yonetimi AppCompat per-app language veya ContextWrapper tabanli bir yapiya tasinmali.
- Dil seciminden sonra MainActivity yeniden baslatiliyor; tum Activity/Fragment metinlerinin secilen dili guncelledigi kontrol edilmeli.
- values-tr/strings.xml ve values/strings.xml karsilastirilarak eksik ceviri anahtarlari kontrol edilmeli. Turkce cevirilerde anlamsal/yazim hatalari var; ornegin "Complete offer" cevirisi dogal degil ve bazi metinler hatali/eksik.
- Dil secim ekraninda API basarisizligi ve bos cevap icin kullaniciya hata durumu gosterilmiyor.

4.5. Ana ekran ve profil performansi
- HomeNew.java ekran acilisinda teklif ve banner isteklerini baslatiyor. homeOffer global liste bos degilse yeniden istek atmiyor; bu cache davranisinin stale veri/yenileme durumlari test edilmeli.
- Retrofit isteklerinde hata callback'leri bazi ekranlarda bos. Yukleniyor gostergesi hata durumunda kapanmayabilir ve kullanici sonsuz yukleme gorebilir.
- Profile.java profil metni SharedPreferences'tan, profil resmi Glide ile yukleniyor; sosyal linkler ayri API verisiyle dolduruluyor. Profilin gec acilmasi icin ilk bakilacak yerler ag istekleri, resim indirme, fragment lifecycle ve loading state.
- Profil ve ana ekran icin network gecikmesi, bos cevap, timeout, ekran donmesi ve tekrar giris senaryolari loglanip olculmeli.
- Bu kod incelemesi tek basina 10-15 saniyelik profil gecikmesinin kesin nedenini kanitlamiyor.

4.6. AndroidManifest
- POST_NOTIFICATIONS izni tanimli; Android 13+ icin runtime izin isteme akisi kontrol edilmeli.
- INTERNET ve ACCESS_NETWORK_STATE tanimli.
- READ_EXTERNAL_STORAGE yalnizca maxSdk 32 icin tanimli; guncel Android surumlerinde dosya secimi gerekiyorsa Photo Picker/uygun medya izinleri kullanilmali.
- allowBackup=true. Hassas oturum verileri SharedPreferences'ta tutuldugu icin backup kurallari ve yedekleme davranisi guvenlik acisindan kontrol edilmeli.
- Google Mobile Ads APPLICATION_ID test reklam kimligi olarak gorunuyor. Canli yayin icin dogru uygulama kimligi sunucu/manifest stratejisiyle ayarlanmali.

5. BACKEND / LARAVEL BULGULARI

5.1. Eski platform bagimliliklari
- composer.json Laravel ^8.0 ve PHP ^7.2.5 gerektiriyor.
- PHP 7.2 ve Laravel 8 eski/EOL surumlardir. Barindirma ortami, guvenlik yamalari ve paket uyumlulugu kontrol edilerek desteklenen PHP/Laravel surumlerine planli guncelleme yapilmali.
- Guncelleme tek adimda yapilmamali; once staging ortaminda composer testleri ve API regresyon testleri calistirilmali.

5.2. API is mantigi
- UserAuth.php giris/kayit, token ve kullanici bilgisi islemlerini yapiyor.
- RequestHandler.php sayisal type degerlerine gore odul, gorev, spin, video, web ve redeem fonksiyonlarini yonlendiriyor. Bu sayilar Android tarafindaki Fun.data(...) cagri degerleriyle merkezi bir protokol dokumaninda eslestirilmeli.
- Rewards.php icinde coin bakiyesi DB::raw ile artiriliyor ve transaction kullaniliyor; bu olumlu. Ancak tum odul fonksiyonlari icin kullanici yetkilendirmesi, gorev kaniti, tekrar oynatma (replay), eszamanli istek ve limit kontrolleri ayri ayri denetlenmeli.
- Task.php checkSpinLimit fonksiyonunda count degeri kullanici sayisi - limit olarak hesaplanmis. Ekranda kalan hak sayisi bekleniyorsa isaret ters; istemci beklentisiyle dogrulanmali.
- Task.php ve Rewards.php icindeki limit/coin degerleri .env uzerinden geliyor. Env anahtar adlari tutarli olmali (ornegin web_limit/video_limit kullanimi ile .env satirlari eslestirilmeli).
- Kullanici IP kontrolunde HTTP_X_FORWARDED_FOR gibi istemci tarafindan taklit edilebilen header'lar dogrudan kullaniliyor. Yalnizca guvenilir reverse proxy ayarlari uzerinden IP okunmali.
- Odul, referans, redeem ve profil degistirme endpoint'leri icin server-side validation ve authorization testleri yazilmali.

5.3. Backend kurulum ve dagitim
- .env.example dosyasi bulunmuyor.
- routes/web.php ve routes/api.php ile public/index.php main dalda yok gorunuyor.
- Laravel storage ve bootstrap/cache yazma izinleri, public web root, APP_DEBUG=false ve HTTPS ayarlari deploy kontrol listesine alinmali.
- Database/db.sql buyuk bir SQL dump; staging veritabaninda temiz kurulum ve migration/upgrade senaryolari denenmeli. Dump icindeki gercek kullanici verisi veya sifre hashleri bulunup bulunmadigi ayrica denetlenmeli.

6. VERITABANI VE REPO DUZENI
- Database/db.sql ve 6.2 to 6.3 db update.sql birlikte bulunuyor. Kurulum sirasinin ve desteklenen schema versiyonunun README'de belgelenmesi gerekiyor.
- AndroidRewardApp/app/src/main/res/layout/ altinda Java kaynak koduna benzeyen dosyalar/dizinler (Config, Responsemodel, restApi, ui, util vb.) bulunuyor. Bunlar Android resource dizininde olmamali; eski/kopya kaynak mi, build'e yanlislikla dahil mi kontrol edilmeli. Gercek Java kaynaklari app/src/main/java altinda.
- Android .idea proje metadata dosyalari ve buyuk IDE codebase dosyasi repoya girmis. Gereksiz IDE metadata temizlenip .gitignore genisletilmeli.
- admin_panel/public altinda check.php gibi dogrudan erisilebilir yardimci dosyalar var. check.php icerigi ve uretim ortaminda gerekli olup olmadigi guvenlik acisindan incelenmeli; gerekli degilse kaldirilmali.
- Koku kapsayan README yok; repo kurulum, Android build, backend kurulum, API adresi, DB import, test ve deploy adimlarini anlatan ana README eklenmeli.
- CI (GitHub Actions) workflow dosyasi gorunmuyor. Android build ve PHP lint/test icin otomatik pipeline eklenmeli.

7. ONCELIK SIRASI / IS PLANI

P0 - Hemen:
1) admin_panel/.env icindeki tum gercek kimlik bilgilerini ifsa olmus kabul edip yenile.
2) .env dosyasini Git gecmisinden temizle; .gitignore ve .env.example duzenle.
3) Android API_KEY degerini rotasyona al/sinirla; repodaki acik degeri kaldir.
4) Laravel routes/web.php, routes/api.php ve public/index.php dosyalarinin eksikligini dogrula ve geri getir.
5) Uygulamanin gercek API URL'sinin HTTPS oldugunu dogrula; cleartext'i kapat.

P1 - Build ve calisma:
6) Gradle wrapper ekle; duplicate include satirini temizle; dinamik '+' dependency surumunu sabitle.
7) Android release build al; PHP composer install ve artisan route:list/test komutlarini staging'de calistir.
8) Session sifre saklamayi kaldir; ACTYPE atamasini duzelt.
9) Retrofit interceptor, null donus ve hata/loading callback'lerini duzelt.
10) Login/kayit, profil, dil, teklif, spin, scratch, oyun, redeem ve logout icin regresyon testleri yaz.

P2 - Kalite:
11) Dil kaynaklarini karsilastir, Turkce metinleri duzelt.
12) Profil ve ana ekran acilisini olc; resim/API isteklerini optimize et.
13) Fazla/tekrarlanan Java kaynaklarini ve .idea dosyalarini temizle.
14) Ana README ve GitHub Actions ekle.
15) Laravel/PHP surum yukseltmesini ayri dalda planla.

8. TEST LISTESI
- Android: temiz clone + Gradle sync + debug/release assemble.
- Android: Android 13, 14, 15 ve 16 hedef cihaz/emulator; bildirim izni, edge-to-edge, geri tusu ve ekran donmesi.
- Android: yavas internet, internet yok, timeout, API 4xx/5xx, bos JSON, profil resmi 404.
- Android: cikis/giris, dil degistirme, uygulama yeniden baslatma ve token yenileme.
- Backend: kayit, yanlis sifre, dogru sifre, OTP, token iptali, kullanici silme.
- Backend: spin/scratch/quiz gunluk limitleri; ayni odul isteginin tekrari; eszamanli istek.
- Backend: yetkisiz kullanici ile baska kullanici verisine erisim denemesi.
- Backend: redeem, bakiye hareketleri ve transaction rollback.
- Deploy: APP_DEBUG=false, HTTPS, env secrets, storage izinleri, DB yedek/geri yukleme.

9. SONUC
Repo yalnizca Android uygulamasi degil; Android istemci + Laravel backend + SQL veritabani iceriyor.
En buyuk risk kod kalitesinden once gizli bilgilerin public repoda bulunmasi ve Laravel route/front-controller dosyalarinin repo agacinda gorunmemesi.
Ilk olarak P0 maddeleri kapatilmadan uygulamayi canliya almak veya mevcut backend'i bu repo kopyasindan yeniden kurmak onerilmez.
Bu notlar statik incelemeye dayanir; kesin build/runtime hatalari icin derleme ve staging testleri gereklidir.
