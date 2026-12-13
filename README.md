# 1829 Güçleri

Minecraft Java Edition 1.21.4 + Fabric için olağanüstü güçler modu.

## Tasarım yönü

Bu modun hedefi sıradan iksir efektleri veya komutlarla kolayca taklit edilebilen güçler değil; Java tarafında varlıkların konumunu, hareketini ve etkileşimini değiştiren, görsel olaylarla desteklenen özel mekaniklerdir.

## Şu an kayıtlı güçler

1. **Kayboluş** — Yakın çevrede güvenli zemine rastgele sıçrama.
2. **Glitch Küpü** — Hareketli mor blok hedefini takip eder ve çarpışır; aktifken eşya eldeyken canlıya sağ tıklayarak hedef değişir.
3. **Kopya Klon** — 15 saniye koruyucu mob. Şimdilik zombi tabanlı insansı model; özel yarı saydam render denemesi var, oyun içi doğrulama bekliyor.
4. **Zaman Atılması** — Yakındaki canlıların hareketini yavaşlatıp kullanıcıya hız verir.
5. **Free Less** — Glitch Kayması mekaniğini kullanarak güvenli bir noktaya rastgele sıçrar.
6. **HEAS Yıldırım Halkası** — Yakındaki canlılara yıldırım hasarı uygular.
7. **Ametist Kristal Asası** — Yakın hedefe güçlü ses/büyü hasarı verir.
8. **Faz Atılımı** — Bakış yönünde kısa mesafeli konum atılımı.
9. **Şok Dalgası** — Yakındaki canlıları geriye savurur ve hasar verir.
10. **Hiçlik Bariyeri** — Savunma alanı için direnç ve emilim.
11. **Güneş Patlaması** — Çevredeki hedeflere büyü hasarı ve ateş uygular.
12. **Rüzgâr Sıçrayışı** — Şimdilik ileri yönlü hareket gücü.
13. **Gerçeklik Takası** — En yakın canlıyla oyuncunun konumunu ve bakış yönünü değiştirir.
14. **Glitch Kayması** — Güvenli bir konuma rastgele, parçacıklı kısa menzilli ışınlanma.
15. **Piksel Çöküşü** — Yakındaki canlıları oyuncu çevresinde farklı noktalara dağıtır; her hedef kendi konumunda glitch parçacıklarıyla kaybolup yeniden belirir.
16. **Yarık Yürüyüşü** — Bakış doğrultusunda engel boyunca ilerleyebilen, boşluk kontrolü yapan uzun menzilli yarık atılımı.
17. **Yerçekimi Kuyusu** — Yakındaki canlıları merkeze doğru çeker.

**Tasarım temizliği:** Basit can yenileme eşyası kaldırıldı. Yerine Gerçeklik Takası, Glitch Kayması, Piksel Çöküşü ve Yarık Yürüyüşü eklendi. Güçlerin bir kısmı hâlâ ilk prototip düzeyinde; özel animasyonlar, benzersiz çizilmiş ikonlar, kitap GUI'si ve 100 güçlük tam liste tamamlanmadı.

## Derleme

Java 21 ve Gradle 8.11.1 gerekir. Proje kökünde `gradle build` çalıştır. CI derlemesi GitHub Actions üzerinden yapılır.
