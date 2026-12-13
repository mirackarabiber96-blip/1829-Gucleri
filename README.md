# 1829 Güçleri

Minecraft Java Edition **1.21.4** ve **Fabric** için geliştirilen güç eşyaları modu.

## Eklenen güçler

Şu an kayıtlı 14 güç eşyası var:

1. **Kayboluş** — Yakın çevrede güvenli bir zemine ışınlanma.
2. **Glitch Küpü** — Mor blok biçimindeki hareketli varlık hedefini takip eder; çarpışınca hasar verir. Aktifken eldeki eşya ile canlıya sağ tıklayarak hedef değiştirilir.
3. **Kopya Klon** — 15 saniyelik koruyucu mob. Sahibinin hedefini takip edip saldırır; doğrudan spawn egg olarak verilmez. Şu an zombi tabanlı model kullanır; mor yarı saydam özel render denemesi eklendi ancak oyun içi doğrulaması bekliyor.
4. **Zaman Atılması** — Yakındaki canlıları yavaşlatır, kullanıcıya hız verir.
5. **Free Less** — Havalanma, yavaş düşüş ve hız.
6. **HEAS Yıldırım Halkası** — Yakındaki canlılara alan hasarı verir.
7. **Ametist Kristal Asası** — Yakın hedefe güçlü büyü hasarı verir.
8. **Faz Atılımı** — Bakış yönünde boş alana kısa menzilli atılım.
9. **Şok Dalgası** — Çevredeki canlıları geriye savurur ve hasar verir.
10. **Hiçlik Bariyeri** — Direnç, emilim ve ateş direnci sağlar.
11. **Güneş Patlaması** — Yakındaki hedefleri yakar, kör eder ve hasar verir.
12. **Rüzgâr Sıçrayışı** — Oyuncuyu ileri fırlatır ve yavaş düşüş verir.
13. **Yaşam Akışı** — Yenilenme, emilim ve doygunluk sağlar.
14. **Yerçekimi Kuyusu** — Yakındaki canlıları kullanıcıya çeker ve yavaşlatır.

## Geliştirme notları

- Her güç ayrı eşya olarak kayıtlıdır.
- Eşya adları Türkçedir ve item model JSON dosyaları eklidir; modeller şu anda vanilla ikon dokularını kullanır, özel çizilmiş ikonlar değildir.
- Mor klon render mixin'i eklendi; alfa/tint görünümü Minecraft 1.21.4 istemcisinde henüz oyun içi test edilmedi.
- Glitch Küpü ve klon sistemlerinin oyun içi davranışı da henüz doğrulanmadı.
- 100 gücün tamamı, özel güç kitabı arayüzü, özel ses/animasyon paketi ve tam özel modeller henüz tamamlanmadı.

## Derleme

Java 21 ve Gradle 8.11.1 ile:

```sh
gradle build
```

GitHub Actions, başarılı derlemede JAR dosyasını `1829_Gucleri` adlı artifact olarak yükler.
