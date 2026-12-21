# SkyStack - Kalan İnceleme Notları

**Depo:** https://github.com/umttasc52/skystack  
**Dal:** `main`  
**Güncelleme:** 21.12.2026

Aşağıdakiler henüz tamamlanmamış inceleme maddeleridir.

## Android ve oyun
- [ ] `NanoHTTPD.java` yerel sunucusunun erişim kapsamını, dosya yolu doğrulamasını, MIME türlerini ve yaşam döngüsünü incele.
- [ ] `AndroidManifest.xml`, ağ güvenliği yapılandırması, izinler ve exported bileşenleri doğrula.
- [ ] `app/src/main/assets/game/` altındaki JavaScript dosyalarında puan kaydı, yerel depolama ve diğer oyun akışlarını incele.

## Depo temizliği ve taşınabilirlik
- [ ] `.platform/caches/` altındaki önbelleklerin yeniden oluşturulabildiğini doğrula; ardından Git takibinden çıkarılmalarını değerlendir.
- [ ] Büyük PNG görsellerin kullanım çözünürlüğünü kontrol et ve güvenli optimizasyon yap.
- [ ] `.platform/libraries.json`, `.platform/sdks.json` ve diğer ayarlardaki ortama özel mutlak yolların taşınabilirliğini doğrula.

## CI durumu
- CI workflow dosyası kullanıcı isteğiyle kaldırıldı; GitHub Actions üzerinden otomatik derleme/test doğrulaması yapılmıyor.
