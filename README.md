# 1829 Güçleri

Minecraft Java Edition **1.21.4** ve **Fabric** için geliştirilen güç eşyaları modu.

## Şu anki geliştirme durumu

- İlk 7 güç eşyasının temel aktivasyon mekanikleri eklendi.
- **Glitch Küpü:** Mor beton blok görünümünde gerçek bir hareketli FallingBlockEntity oluşturur; sahibinin yakınındaki canlı hedefi takip eder, çarpınca hasar verir ve portal parçacıkları/amethyst sesi çıkarır. Eşya eldeyken bir canlıya sağ tıklanırsa aktif küpün hedefi değişir.
- **Kopya Klon:** 300 tick (15 saniye) yaşayan, normal yetişkin zombi boyutunda bir koruyucu mob oluşturur. Sahibinin saldırdığı veya sahibine saldırmış canlıyı hedefler; sahibi yakınında kalır ve süre bitince parçacıklarla kaybolur. Şu an özel oyuncu modeli/yarı saydam render henüz eklenmedi; geçici olarak vanilla zombi modeli kullanır. Klon için spawn egg kaydedilmemiştir.
- Diğer beş güç için ilk seviye mekanikler eklendi.

Bu sürüm hâlâ geliştirme aşamasındadır. 100 gücün tamamı, özel kitap arayüzü, özel model/texture/ses paketi ve tam görsel efektler bitmiş değildir. Henüz başarılı bir Gradle derlemesi veya oyun içi test doğrulanmamıştır.

## Derleme

Java 21 ve Gradle 8.10 gereklidir:

```sh
gradle build
```

Derleme çıktısı `build/libs/` altında oluşur.
