# SkyStack — Görsel Kimlik Yenileme Planı

## Durum
- [x] Konsept seçimi tamamlandı: **C**
- [x] C konseptinin ilk ikon görseli üretildi.
- [x] Splash ekranı yönü belirlendi.
- [ ] Üretim kalitesinde ayrı Android varlıklarının hazırlanması.
- [ ] Android kaynaklarına entegrasyon.
- [ ] Cihaz ve derleme testleri.

## 1. Seçilen konsept: C

**Kimlik:** Modern, dinamik ve teknoloji odaklı.

**Ana sembol:** Mavi-mor geçişli, şerit formunda stilize “S” harfi.

**Görsel dil:** Koyu gece laciverti zemin, mor ışık dalgaları, parlak mavi geçişler, temiz ve yüksek kontrastlı yüzeyler. İkon üzerinde metin kullanılmayacak.

## 2. Renk paleti

| Kullanım | Renk |
|---|---|
| Ana mor | #8B5CF6 |
| Ana mavi | #0EA5E9 |
| Turkuaz vurgu | #22D3EE |
| Koyu arka plan | #0F172A |
| Açık metin | #F8FAFC |

Renkler nihai varlık üretiminde referans alınacak; farklı ekranlarda kontrast kontrolü yapılacak.

## 3. Uygulama ikonu

- Android adaptive icon formatı kullanılacak.
- Ön plan: S sembolü, şeffaf arka plan.
- Arka plan: koyu lacivert/mor yüzey ve kontrollü dalga motifleri.
- Sembol Android adaptive icon güvenli alanında kalacak.
- Daire, kare ve yuvarlatılmış maske kırpmaları kontrol edilecek.
- Play Store için ayrıca 512×512 PNG hazırlanacak.
- Manifest şu anda `android:icon="@mipmap/icon"` kullanıyor. Kaynak isimleri doğrulanmadan manifest değiştirilmeyecek.

## 4. Splash screen

- Koyu lacivert zemin ve mor/mavi dalga detayları.
- Merkezde S sembolü; altında SkyStack yazısı.
- Gerekiyorsa kısa ve sade yükleme göstergesi.
- Android 12+ sistem SplashScreen API/tema özellikleriyle uyum.
- Eski Android sürümleri için tutarlı fallback.
- Çift splash, siyah/beyaz flaş ve yapay bekleme olmayacak.

## 5. Hazırlanacak varlıklar

- Adaptive icon foreground ve background.
- Gerekli mipmap kaynakları.
- 512×512 mağaza ikonu.
- Splash arka planı ve tema kaynakları.
- Gerekirse tek renkli bildirim simgesi.

Konsept görselleri sunum/referans amaçlıdır; doğrudan Android kaynak dosyası olarak kullanılmayacaktır. Ayrı ve doğru ölçülerde varlıklar hazırlanacaktır.

## 6. Uygulama sırası

1. [x] Konsept C seçildi.
2. [x] İlk ikon taslağı oluşturuldu.
3. [x] Splash görsel yönü oluşturuldu.
4. [ ] Mevcut Android ikon/tema kaynaklarının tam envanterini çıkar.
5. [ ] Nihai ikon katmanlarını ve splash varlıklarını üret.
6. [ ] Android kaynaklarına entegre et.
7. [ ] Manifest ve tema bağlantılarını kontrol et.
8. [ ] Derleme ve cihaz testlerini yap.
9. [ ] Kullanılmayan eski varlıkları referans kontrolünden sonra temizle.

## 7. Kabul kriterleri

- İkon küçük boyutlarda ayırt edilebilir ve tüm adaptive maskelerde düzgün görünür.
- Splash ekranı ikonla aynı marka kimliğini taşır.
- Android 12+ ve önceki sürümlerde açılış tutarlı çalışır.
- Açılışta çift ekran, boş ekran veya gereksiz gecikme oluşmaz.
- Reklam, satın alma, API ve oyun akışı etkilenmez.
- Android derlemesi başarılı olur.

## 8. Henüz yapılmayanlar

Şu aşamada yalnızca konsept ve ilk tasarım yönü belirlenmiştir. Nihai PNG/XML kaynakları repoya eklenmedi ve Android entegrasyonu yapılmadı.
