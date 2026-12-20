# SkyStack — Görsel Kimlik Yenileme Planı

## 1. Amaç

SkyStack'in uygulama simgesi, açılış ekranı ve uygulama içi ilk açılış deneyimini tek bir görsel dil altında yenilemek. Tasarım modern, akılda kalıcı, küçük boyutlarda okunabilir ve oyunun mevcut atmosferiyle uyumlu olmalı.

Bu dosya tasarım ve uygulama planıdır. Nihai görseller onaylanmadan mevcut kaynak dosyaları değiştirilmemelidir.

## 2. Tasarım yönü

- **Ana fikir:** SkyStack adını çağrıştıran, gökyüzü ve üst üste yükselen blok/kule fikrini birleştiren özgün bir sembol.
- **Stil:** Minimal, temiz, güçlü silüet; gereksiz küçük ayrıntı ve metin yok.
- **Renk yaklaşımı:** Derin gece mavisi/lacivert ana zemin; gök mavisi ve turkuaz geçişler; vurgu için kontrollü sıcak bir ışık rengi kullanılabilir.
- **Kontrast:** Açık ve koyu arka planlarda, ayrıca küçük uygulama simgesi boyutlarında net görünmeli.
- **Tutarlılık:** İkon, splash screen ve varsa yükleme ekranı aynı renk paletini, sembolü ve ışık dilini kullanmalı.

## 3. Uygulama simgesi (Launcher Icon)

### Tasarım gereksinimleri
- SkyStack'e özel, başka oyunların genel kule/blok ikonlarına benzemeyen ayırt edici bir sembol.
- Android adaptive icon yapısına uygun ön plan ve arka plan katmanları.
- Sembol güvenli alanın içinde kalmalı; daire, kare ve yuvarlatılmış maske kırpmalarında bozulmamalı.
- Çok küçük boyutta da tanınmalı.
- İkon üzerinde zorunlu olmadıkça yazı veya ince detay kullanılmamalı.

### Teslim edilecek dosyalar
- Adaptive icon foreground (vektör veya yüksek çözünürlüklü PNG).
- Adaptive icon background.
- Gerekli mipmap yoğunlukları / Android kaynakları.
- Play Store için 512×512 PNG.
- Şeffaflık, kenar boşluğu ve maske uyumluluğu kontrol edilmiş son sürüm.

### Mevcut entegrasyon
AndroidManifest.xml şu anda android:icon="@mipmap/icon" kullanıyor. Yeni ikon hazırlanırken mevcut kaynak adı ve referansları kontrol edilmeli; manifest yalnızca yeni kaynak yapısı kesinleştiğinde güncellenmeli.

## 4. Splash screen (Açılış ekranı)

### Tasarım gereksinimleri
- İkonun ana sembolü merkezde veya optik merkeze yakın konumda.
- Sade arka plan; ikonla aynı renk paleti ve görsel atmosfer.
- Uygulama adı yalnızca kompozisyona katkı sağlıyorsa kullanılmalı.
- Kısa ve dikkat dağıtmayan geçiş; uzun animasyon veya gereksiz bekleme olmamalı.
- Android 12+ sistem SplashScreen davranışıyla uyumlu olmalı.
- Eski Android sürümlerinde de tutarlı görünüm sağlanmalı.

### Teknik yaklaşım
- Android 12+ için sistem splash screen API/tema özellikleri kullanılmalı.
- Önce mevcut Theme.Game, tema kaynakları ve MainActivity açılış akışı incelenmeli.
- Oyun/WebView içeriği hazır olana kadar gerekiyorsa aynı marka dilinde hafif bir başlangıç görünümü kullanılmalı; çift splash veya siyah/beyaz flaş oluşmamalı.
- Splash ekranı, uygulama yüklenmesini yapay olarak geciktirmemeli.

## 5. Ek görsel varlıklar

İkon ve splash ile birlikte aşağıdakiler de kontrol edilecek:
- Oyun içi yükleme ekranı ve varsa logo kullanımı.
- Açılışta görünen arka plan/boş ekran renkleri.
- Uygulama sonlandırma/yeniden açılış geçişleri.
- Gerekirse bildirim küçük simgesi (launcher ikonundan ayrı, tek renkli Android notification icon).

## 6. Uygulama aşamaları

1. **Mevcut durum denetimi:** Android kaynaklarında ikon, tema, splash ve oyun yükleme görsellerinin konumlarını belirle.
2. **Konsept:** Aynı marka fikrini taşıyan 2–3 ikon yönü hazırla; küçük boyut ve adaptive mask testi yap.
3. **Seçim:** Bir ikon yönünü ana tasarım olarak belirle; renk ve sembol kararlarını sabitle.
4. **Splash tasarımı:** Seçilen ikonla uyumlu statik açılış ekranı ve gerekiyorsa hafif geçiş tasarla.
5. **Android entegrasyonu:** Adaptive icon kaynaklarını, splash tema kaynaklarını ve manifest/Activity bağlantılarını güncelle.
6. **Kontrol:** Android 8–15 aralığında ikon maskeleri, Android 12+ splash, farklı ekran yoğunlukları ve açılış geçişlerini test et.
7. **Temizlik:** Kullanılmayan eski ikon/splash dosyalarını yalnızca tüm referanslar doğrulandıktan sonra kaldır.

## 7. Kabul kriterleri

- İkon tüm launcher maskelerinde kırpılmadan ve net görünür.
- 48 dp civarı küçük gösterimde sembol ayırt edilebilir.
- Splash ekranı ikonla aynı görsel kimliği taşır.
- Android 12+ sistem splash kurallarına uyar.
- Açılışta siyah/beyaz flaş, çift splash veya gereksiz gecikme oluşmaz.
- Mevcut oyun ekranı, reklam, satın alma ve API işlevleri etkilenmez.
- Kaynaklar doğru yoğunluklarda ve doğru Android resource klasörlerinde bulunur.

## 8. Kapsam dışı

Bu çalışma mevcut oyun mekaniğini, oyun içi arayüzü veya API sistemini yeniden tasarlamayı kapsamaz. Bu alanlarda değişiklik ancak görsel tutarlılık için zorunlu ve ayrıca onaylanmışsa yapılır.

## 9. Henüz kesinleştirilmeyen kararlar

- Ana sembolün kule/blok geometrisinin kesin biçimi.
- Nihai renk kodları ve ışık/gradient kullanımı.
- İkon üzerinde SkyStack yazısının kullanılıp kullanılmayacağı.
- Splash ekranının yalnızca statik mi olacağı, yoksa çok kısa bir animasyon içerip içermeyeceği.

**Sıradaki adım:** Önce ikon için 2–3 görsel konsept hazırlanacak. Seçilen konsept kesinleşmeden Android kaynaklarına uygulanmayacak.
