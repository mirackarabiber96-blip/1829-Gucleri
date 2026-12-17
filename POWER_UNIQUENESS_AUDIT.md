# 1829 Güçleri — Benzersizlik Tasarım Denetimi

Bu belge, mevcut 100 enum girdisinin 31–100 aralığındaki 69 gücü için yeni, birbirinden ayrılmış mekanik tasarımını tanımlar. Bunlar henüz oyuna uygulanmış veya test edilmiş kabul edilmez. Her mekanik, ilk 31 güçteki temel işlevlerden de ayrılacak şekilde seçilmiştir. Güçler küçük/orta ölçeklidir; dünya yıkımı, geniş alanlı blok silme veya kontrolsüz patlama içermez.

| # | Güç | Yeni temel mekanik |
|---:|---|---|
| 32 | GOLGE_IZI | Oyuncunun son 4 saniyedeki konumlarını kaydeder; tekrar etkinleştirince yalnızca güvenli eski konuma geri sarar. |
| 33 | MOR_CARPISMA | İki hedefi kısa süreli mor bir bağla birbirine bağlar; biri hareket edince diğeri ters yönde çekilir. |
| 34 | BOSLUK_DIKENLERI | Oyuncunun baktığı küçük zeminde 5 sabit, kısa ömürlü diken bloğu çıkarır; temas eden hafifçe seker. |
| 35 | VERI_SURGUNU | Hedefi 3 saniyeliğine yakındaki güvenli, görüş dışı bir noktaya gönderip geri getirir. |
| 36 | CIFT_YARIK | İki ayrı konuma küçük geçit işaretleri koyar; oyuncu bu iki işaret arasında bir kez geçiş yapar. |
| 37 | KIRIK_YANSIMA | Oyuncunun aldığı bir sonraki yakın dövüş darbesini saldırgana düşük hasarla geri yansıtır. |
| 38 | HATA_SARMALI | Hedefin baktığı yönü kısa süreliğine 90 derece döndürür; hareket kontrolünü bozmaz. |
| 39 | PIKSEL_KANCASI | Baktığı bloğa mor kanca fırlatır ve oyuncuyu o noktaya çeker; canlı hedef seçmez. |
| 40 | KOD_MUHRU | Hedefin elindeki aktif eşya kullanımını birkaç saniyeliğine kilitler; hareketini engellemez. |
| 41 | SONSUZ_BASAMAK | Oyuncunun ayaklarının altına yürüdükçe birer birer beliren 6 geçici basamak oluşturur. |
| 42 | CATLAK_PATIKA | Yerde kısa bir çizgi boyunca çatlak işaretleri bırakır; üzerinden geçen dost oyuncuya hız verir. |
| 43 | YANKI_KAPANI | Bir hedefin bulunduğu noktaya görünmez sınır koyar; hedef sınırı geçerse başlangıç noktasına geri döner. |
| 44 | BOYUT_DALGASI | Önündeki dar koridorda canlıları değil, yerdeki gevşek eşya nesnelerini ileri taşır. |
| 45 | KARANLIK_YORUNGE | Oyuncunun çevresinde dönen üç küçük gölge küresi oluşturur; ilk üç gelen mermiyi saptırır. |
| 46 | PARCACIK_KASIRGASI | Yakındaki yerdeki eşya nesnelerini oyuncunun etrafında döndürür, sonra yere güvenle bırakır. |
| 47 | SILK_KOPYA | Oyuncunun 2 saniye önceki konumuna yürüyen ve düşman dikkatini çeken kısa ömürlü sahte görüntüsünü üretir. |
| 48 | GLITCH_MIZRAGI | Düz giden, düşük hasarlı bir mor mızrak fırlatır; ilk canlıya çarpınca kaybolur. |
| 49 | MOR_DEPREM | Oyuncunun etrafındaki küçük yarıçapta zıplayan canlıları yere indirir; blokları kırmaz. |
| 50 | GERCEKLIK_KISKACI | Hedefin mevcut konumunu sabitler, fakat hedef saldırabilir; süre bitince hareketi serbest kalır. |
| 51 | BOSLUK_YIRTIGI | Duvara küçük, tek kişilik bir geçit açar; oyuncu duvarın öbür tarafındaki güvenli boşluğa çıkar. |
| 52 | KARANLIK_IGNE | Tek hedefe isabet eden ince ışın, hedefin görüşünü kısa süre karartır; alan hasarı yoktur. |
| 53 | VERI_SOKUMU | Hedefteki olumlu iksir etkilerinden yalnızca birini kaldırır; hasar vermez. |
| 54 | FAZ_PATIKA | Oyuncu yürürken 4 saniye boyunca yalnızca kendi bıraktığı işaretli karelere basarak kısa bir rota boyunca hızlanır. |
| 55 | YANKI_CARPMASI | Bir bloğa vurulduğunda ses dalgası oluşturur; yakındaki kapı/düğme gibi redstone bileşenlerini kısa süre tetikler. |
| 56 | MOR_CEMBER | Oyuncunun etrafında küçük güvenli alan kurar; içerideki oyuncular geri itilmeye karşı direnç kazanır. |
| 57 | COKEN_ALAN | Küçük bir alandaki canlıların zıplama yüksekliğini kısa süre azaltır; çekim veya hasar yoktur. |
| 58 | KOD_ZINCIRI | Bir hedefe bağlanır; hedef uzaklaşırsa zincir kopar, yaklaşırsa kısa süre yavaşlar. |
| 59 | BOYUT_DUGUMU | Hedeflenen boş alana tek kullanımlık işaret bırakır; 8 saniye içinde tekrar kullanınca oraya ışınlar. |
| 60 | GLITCH_KIRBACI | Önünde kısa menzilli yay çizerek bir kez savurur; hedefin elindeki eşyayı düşürmeden geriye iter. |
| 61 | KIRIK_ZEMIN | Oyuncunun baktığı 3x3 zemini 2 saniyeliğine çatlak görünümlü geçici platforma çevirir; blokları değiştirmez. |
| 62 | HAYALET_KIVILCIM | Oyuncuya 5 saniye boyunca duvar arkasındaki yakın canlıların yönünü gösteren kısa parçacık işaretleri verir. |
| 63 | SILINME_DARBESI | Hedefin üstündeki tek bir zırh parçasının dayanıklılığını az miktarda aşındırır; eşya yok etmez. |
| 64 | VERI_FIRTINASI | Yerdeki küçük eşya yığınlarını dağıtmadan tek noktada toplar. |
| 65 | MOR_PRIZMA | Önüne kısa süreli prizma kalkanı koyar; tek bir mermi veya küçük saldırıyı emer. |
| 66 | BOSLUK_MUHRU | Bir sandık veya fırın gibi blok envanterini 5 saniye kilitler; blok ve içindekiler zarar görmez. |
| 67 | CATLAK_KALKAN | Oyuncuya 3 saniyelik tek vuruşluk kalkan verir; saldırıyı emince kırılır. |
| 68 | FAZ_DALGASI | Oyuncuyu değil, baktığı yöndeki küçük eşya nesnelerini yana kaydırır. |
| 69 | KARANLIK_TUNEL | Oyuncunun önünde 4 blokluk kısa görüş tüneli açar; içinden geçen oyuncu görünmez olur. |
| 70 | PIKSEL_KAPANI | Yere küçük bir tuzak işareti bırakır; ilk düşman basınca 1 saniye havaya kaldırır. |
| 71 | YANKI_SICRAMASI | Oyuncuyu son bastığı katı bloğun üstüne geri sıçratır; yatay ışınlanma yapmaz. |
| 72 | GLITCH_KIVILCIMI | Hedeflediği tek redstone lambasını 5 saniye boyunca yanıp söndürür. |
| 73 | KOD_CEKIMI | Oyuncunun baktığı yerdeki tek bir düşürülmüş eşyayı eline doğru çeker. |
| 74 | BOYUT_SARSINTISI | Yakındaki yaratıkların hedef takibini 2 saniyeliğine sıfırlar; hasar veya itme yoktur. |
| 75 | MOR_SURUKLENME | Oyuncunun baktığı yönde yerde kayan kısa bir mor iz oluşturur; izde yürüyen oyuncu hızlanır. |
| 76 | VERI_KAFESI | Hedefin çevresinde geçici, içinden saldırı geçebilen ama hareketi sınırlayan görsel kafes kurar. |
| 77 | BOSLUK_OKU | Bir hedefe işaret koyar; 5 saniye boyunca hedefin aldığı ilk hasarı azaltır, sonra işaret silinir. |
| 78 | CARPIK_YANKI | Oyuncunun bir sonraki adım sesini yakındaki farklı bir noktadan duyurur; dikkat dağıtır. |
| 79 | HAYALET_PATLAMA | Oyuncunun bulunduğu yerde hasarsız bir sahte patlama görüntüsü oluşturur; yakın yaratıklar kısa süre irkilir. |
| 80 | CATLAK_MIZRAK | Yalnızca zırhlı hedefe karşı küçük ek dayanıklılık aşındırması yapan tek hedefli atış. |
| 81 | SILIK_YORUNGE | Oyuncu 4 saniye boyunca çömelirken yarı saydam olur; saldırı yaparsa etki biter. |
| 82 | KIRILMA_NOKTASI | Baktığı tek cam bloğu kırmadan çatlak görseliyle işaretler; oyuncu isterse sonra normal kırar. |
| 83 | MOR_TIRPAN | Önündeki dar yayda yerdeki bitki ve küçük dekoratif bitkileri biçer; blok/yaratık hasarı yoktur. |
| 84 | KOD_BOZUMU | Hedefin aktif hedef kilidini kaldırır; yaratık yeniden hedef seçmek zorunda kalır. |
| 85 | PIKSEL_CEKIRDEGI | Yere küçük bir çekirdek bırakır; 4 saniye sonra yalnızca görsel bir halka yayar ve kaybolur. |
| 86 | YANKI_PERDESI | Oyuncu çevresinde 3 saniyelik ses perdesi oluşturur; yakındaki sculk sensörleri tetiklenmez. |
| 87 | BOYUT_KIRBACI | Oyuncunun baktığı bir düşürülmüş eşyayı kısa süreliğine başka bir güvenli noktaya taşır. |
| 88 | KARANLIK_KURE | Elde taşınan küçük ışık kaynağını 4 saniye karartır; çevreyi veya dünyayı etkilemez. |
| 89 | VERI_ATIMI | Oyuncunun envanterindeki seçili yuvayı geçici olarak kilitler; eşya kaybolmaz. |
| 90 | GLITCH_SARMALI | Oyuncunun etrafında dönen sahte kopyalar üretir; ilk saldırıdan sonra hepsi dağılır. |
| 91 | BOSLUK_SICRAYISI | Oyuncuyu baktığı yönde değil, baktığı yönün tam tersindeki ilk güvenli zemine kısa sıçratır. |
| 92 | FAZ_KIRILMASI | Hedefin bir sonraki geri tepmesini iptal eder; kendisine hasar vermez. |
| 93 | MOR_COKUS | Hedeflenen küçük alanda düşen mermileri yere indirir; canlılara dokunmaz. |
| 94 | CATLAK_DALGASI | Yerdeki küçük bir alandaki karı, yaprağı ve hafif dekoratif katmanları temizler. |
| 95 | SILINME_ZINCIRI | Bir hedefe işaretler; hedef ölürse yakınındaki tek başka hedefe işaret aktarılır, hasar vermez. |
| 96 | KOPYA_YANSIMA | Oyuncunun baktığı bloğun yalnızca görsel hayalet kopyasını 5 saniyeliğine gösterir. |
| 97 | GERCEKLIK_CATLAGI | Bir blok yüzeyine kısa ömürlü geçit simgesi çizer; oyuncu etkileşince simge kapanır. |
| 98 | KOD_FIRTINASI | Yakındaki açık kapı ve tuzak kapılarını kapatır; blokları kırmaz veya yerinden oynatmaz. |
| 99 | PIKSEL_MUHRU | Oyuncunun seçtiği tek bloğa koruma işareti koyar; 10 saniye boyunca patlama onu kıramaz. |
| 100 | BOYUT_PATIKA | Oyuncunun önünde iki küçük işaret oluşturur; aralarından geçen oyuncu kısa süreli hız kazanır. |

## Uygulama kapısı

- Her güç kendi mekanik koduna bağlanmalı; döngüsel `index % 23` davranışı kaldırılmalı.
- Her güçte hedef türü, menzil, süre, cooldown ve başarısız kullanım koşulları tanımlanmalı.
- Kitap açıklaması, tarif, eşya modeli ve dil anahtarı aynı güç kimliğiyle eşleşmeli.
- Derleme başarılı olmalı; JAR içindeki güç sayısı ve tarif sayısı doğrulanmalı.
- Oyun içi test edilmemiş özellikler test edilmiş gibi sunulmamalı.
