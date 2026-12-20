package com.bilgicom.gucleri;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class PowerBookScreen extends Screen {
    private static final String[][] POWERS = {
        {"Kayboluş","Yakın çevrende güvenli bir noktaya kaybol.","10 sn","Ender incisi + mor boya + obsidyen"},
        {"Glitch Küpü","Rengârenk 3D küpü fırlatır; hedefe çarpınca kontrollü glitch patlaması oluşturur.","15 sn","Amethyst + redstone + mor boya"},
        {"Kopya Klon","Sana eşlik eder; yalnızca senin saldırdığın veya kendisine saldıran canlılara karşılık verir. Kendine ya da sana saldırmaz.","35 sn","Totem + amethyst + mor boya"},
        {"Free Less","Seni baktığın yöne doğru ileri fırlatır; kısa süre süzülürken arkanda mor parçacık izi bırakır.","20 sn","Feather + slime + mor boya"},
        {"HEAS Yıldırım Halkası","Çevrende sekiz noktada zararsız görsel yıldırım oluşturur.","30 sn","Lightning rod + copper + amethyst"},
        {"Faz Kontrolü","Baktığın canlıyı 3 saniye yönlendirir; süre bitince patlayarak hasar almasını ve geriye savrulmasını sağlar.","25 sn","Echo shard + ender pearl + mor boya"},
        {"Şok Dalgası","Baktığın canlıya kadar uzanan elektrik ışını gönderir ve hedefe ses darbesi vurur.","20 sn","Sculk sensor + gunpowder + amethyst"},
        {"Hiçlik Bariyeri","Çevrende 2 saniyelik mor koruma kabuğu oluşturur.","30 sn","Glass + obsidian + amethyst"},
        {"Gerçeklik Takası","Baktığın bloğun kopyasını envanterine alır; aslı kalır.","30 sn","Amethyst + diamond + paper"},
        {"Boyutsal Çatlak","Yakındaki düşmanları boyutsal enerjiyle havaya savurur.","26 sn","Ender pearl + crying obsidian + dye"},
        {"Piksel Çöküşü","Hedefi 3 blok yükseltir, havada tutar ve geriye fırlatır.","35 sn","Nether star + amethyst + gunpowder"},
        {"Yarık Yürüyüşü","Önünde güvenli bir nokta bulup oraya geçer; varışta yakındaki canlıları yarık enerjisiyle savurur.","21 sn","Ender pearl + chorus fruit + obsidian"},
        {"Yerçekimi Kuyusu","Hedefi kendine çeker ve kısa süre yanında tutar.","25 sn","Heavy core + amethyst + lead"},
        {"Zihin Kırılması","Hedefin görüşünü ve dengesini kısa süre bozar.","21 sn","Spider eye + echo shard + dye"},
        {"Mor Tekillik","3 blok önünde 3 saniyelik mor tekillik açar; yakındaki canlıları içine çeker, sonunda patlayıp savurur. Sana hasar vermez.","30 sn","Ender eye + amethyst + black dye"},
        {"Veri Sıçraması","Kısa ve keskin bir boyut atlaması yap.","14 sn","Chorus fruit + redstone + dye"},
        {"Kod Patlaması","Baktığın hedefin çevresinde mor enerji patlaması oluşturur ve yakındaki canlıları savurur.","26 sn","TNT + amethyst + glowstone"},
        {"Ters Akış","Baktığın canlıyı güçlü biçimde iter; itişin sonunda üzerinde mor patlama oluşur.","15 sn","Piston + slime + amethyst"},
        {"Glitch Kapanı","Altındaki bloğa 5 saniyelik tuzak kurar; sana değmeyen canlı 3 kalp hasar alır ve donar.","18 sn","Cobweb + sculk + purple dye"},
        {"Kod Yağmuru","Baktığın canlının çevresine yukarıdan mor elektrik parçacıkları yağdırır.","25 sn","Dispenser + amethyst + redstone"},
        {"Boyut Çengeli","Baktığın canlıyı mor enerji ipiyle kendine çeker ve hedefe doğru görünür bir boyut ışını uzatır.","21 sn","Fishing rod + ender pearl + dye"},
        {"Kütle Sıfırlama","Hedefi havada hafifletip süzülmeye zorlar.","20 sn","Feather + phantom membrane + amethyst"},
        {"Hayalet Adım","Baktığın yönde güvenli bir noktaya 2–7 blok arası faz geçişi yapar.","11 sn","Ender pearl + glass + dye"},
        {"Veri Patlaması","Çevrene mor enerji darbesi yayar.","24 sn","Fire charge + amethyst + gunpowder"},
        {"Çatlak Zırh","Hedefin gücünü ve hareketini geçici azaltır.","18 sn","Anvil + echo shard + dye"},
        {"Yankı Zinciri","Baktığın hedeften başlayarak yakındaki en fazla 4 canlı arasında enerji zinciri kurar.","22 sn","Sculk catalyst + amethyst + redstone"},
        {"Boşluk Dalgası","8 blok çevrendeki canlıları 8 tick boyunca güçlü boşluk kuvvetiyle senden uzağa savurur.","21 sn","Piston + obsidian + purple dye"},
        {"Piksel Fırtınası","Çevrende dört halkalı mor piksel fırtınası oluşturur ve yakındaki canlılara hasar verir.","27 sn","Amethyst cluster + gunpowder + dye"},
        {"Gerçeklik Çivisi","Baktığın canlıyı kısa süre yerinde sabitler.","18 sn","Iron nugget + chain + amethyst"},
        {"Faz Kafesi","Hedefi mor faz enerjisiyle kısa süre hapseder.","25 sn","Iron bars + ender pearl + dye"},
        {"Silinme Alanı","Yakınındaki düşmanları körleştirip zayıflatır.","30 sn","Ink sac + sculk + amethyst"},
        {"Veri Taraması","Baktığın canlının sağlık durumunu ve sana olan uzaklığını tarayıp gösterir.","25 sn","Amethyst + spyglass + mor boya"},
        {"Piksel Hasadı","Baktığın olgun ekinleri küçük bir alanda toplar.","18 sn","Iron hoe + amethyst + wheat"},
        {"Hata Silgeci","Yakınındaki ateşi, ruh ateşini ve düşman mermilerini mor enerjiyle siler.","15 sn","Fire charge + amethyst + snowball"},
        {"Mor Yakalayıcı","Yakındaki düşmüş eşyaları envanterine çeker.","21 sn","Hopper + amethyst + mor boya"},
        {"Yankı Kesici","10 blok çevrendeki fırlatılmış mermileri yok eden mor ses halkası yayar; kaç mermi sildiğini gösterir.","18 sn","Shield + echo shard + amethyst"},
        {"Yankı Kaydı","Noktayı kaydet; yeniden etkinleştirince oraya güvenli şekilde dön.","25 sn","Echo shard + ender pearl + mor boya"},
        {"Mor Ayna","5 saniyelik yansıtma alanı açar; alana giren mermileri geri sektirir.","21 sn","Amethyst + shield + glass"},
        {"Kod Arındırma","Baktığın canlıdaki zehir, zayıflık, körlük ve diğer olumsuz efektleri temizler.","30 sn","Honey bottle + amethyst + milk bucket"},
        {"Faz Görüşü","Gece görüşü kazan ve yakındaki canlıları görünür kıl.","25 sn","Spyglass + glowstone dust + amethyst"},
        {"Boyut Dikişi","Envanterindeki en hasarlı onarılabilir eşyanın dayanıklılığının bir bölümünü geri yükler.","35 sn","Phantom membrane + amethyst + iron ingot"},
        {"Varlık Takası","Baktığın canlıyla yer değiştirir; 5 saniye sonra ikinizi eski konumlarınıza döndürür.","30 sn","Ender pearl + amethyst + chorus fruit"},
        {"Veri Çekimi","Baktığın canlıyı enerji ışınıyla kendine doğru çeker, 3 kalp hasar verir ve sana 5 saniye hız kazandırır.","20 sn","Experience bottle + amethyst + hopper"},
        {"Hiçlik Kazısı","10 saniyeliğine 3×3 kazı yapan özel netherit kazması verir.","120 sn","Redstone + diamond pickaxe + amethyst"},
        {"Piksel Sıçrayışı","3 blok yukarı ve aşağı sıçrama hareketini üç kez yapar, ardından başlangıç noktasına döner.","25 sn","Slime block + feather + amethyst"},
        {"Madde Bükücü","Baktığın yüzeydeki 3×3 blokları rastgele güvenli bloklara dönüştürür; 5 saniye sonra eski hâllerine döner ve bu sırada kırılamazlar.","35 sn","Amethyst + redstone + purple dye"},
        {"Kopya Sandık","İlk kullanımda sandığı seçer; ikinci kullanımda içindekilerle 3 blok önüne taşır.","60 sn","Chest + amethyst shard + purple dye"},
        {"Sonsuz Basamak","Zıplarken, yürürken, düşerken veya sudayken altında 3×3 mor cam platform oluşturur; 5 saniye sonra eski bloklar geri gelir.","45 sn","Glass + amethyst shard + purple dye"},
        {"Gerçeklik Çapası","5 saniye boyunca hareketini, bakışını ve hasar almanı kilitler.","90 sn","Obsidian + amethyst + clock"},
        {"Kütle Yankısı","7 blok çevrendeki canlıları 8 tick boyunca tekrarlanan kütle kuvvetiyle havaya ve dışarı savurur.","45 sn","Heavy core + amethyst + purple dye"},
        {"İz Sökücü","Baktığın hedefi işaretleyip kısa süre yavaşlatır; izi görünür kılar.","35 sn","Echo shard + glow ink + amethyst"},
        {"Boyut Darbesi","Önündeki dar koridorda boyutsal itme dalgası gönderir.","30 sn","Piston + crying obsidian + amethyst"},
        {"Piksel Yağmuru","İleri hedef alanın üzerinde mor parçacık yağmuru oluşturur.","40 sn","Amethyst cluster + glass + purple dye"},
        {"Gecikmeli Darbe","İşaretlediğin hedefe kısa gecikmeyle ikinci bir enerji darbesi gönderir.","35 sn","Redstone + echo shard + amethyst"},
        {"Alan Çarpıtması","Yakındaki canlıların hareket yönünü tersine çevirir.","50 sn","Compass + chorus fruit + purple dye"},
        {"Lag Tuzağı","4×4 alanda 5 saniye boyunca mor parçacıklar oluşturur; sana dokunmayan canlıları alan içinde savurup yavaşlatır.","60 sn","Sculk sensor + amethyst shard + purple dye"},
        {"Hasar Zinciri","Gücü etkinleştir; vurduğun ilk hedefe verdiğin hasarın yarısı 5 blok çevresindeki diğer canlılara da aktarılır.","45 sn","Chain + amethyst shard + redstone"},
        {"Boyut Hırsızı","Baktığın canlının elindeki eşyayı 10 saniyeliğine alır; süre bitince senden çıkarıp asıl sahibine geri verir.","60 sn","Ender pearl + amethyst shard + purple dye"},
        {"Glitch Kapısı","3 blok önünde 3 blok genişliğinde ve 2 blok yüksekliğinde dikey mor cam portal açar. Portala doğru koşup içinden geçince rastgele güvenli bir konuma ışınlanırsın.","50 sn","Purple stained glass + ender pearl + amethyst shard"},
        {"Veri Hapishanesi","Baktığın canlıyı 3×3×3 mor cam kafese kapatır. 5 saniye sonra kafes dağılır ve eski bloklar geri yüklenir.","60 sn","Iron bars + amethyst shard + purple dye"},
        {"Sistem Çöküşü","10 saniye Hız II kazanırsın; mevcut ve yeni güç bekleme sürelerin yarıya iner. Vuruşlarında glitch parçacıkları çıkar.","90 sn","Redstone block + echo shard + amethyst shard"},
        {"Gerçeklik Hatası","Baktığın hedefin çevresindeki canlıların yerçekimini 5 saniye tersine çevirir; ardından yere çakılıp 4 kalp hasar alırlar.","75 sn","Crying obsidian + echo shard + amethyst shard"},
        {"Piksel Kuklası","Baktığın canlı 15 saniye boyunca konum hareketlerini, hızını ve baktığın yönü taklit eder; aranızda mor enerji ipleri oluşur.","35 sn","String + amethyst shard + purple dye"},
        {"Boyut Yankısı","6 blok önünde yarık açar; 8 blok çevresindeki canlıları 3 saniye içine çeker, ardından patlayarak dışarı savurur. Sana etki etmez.","45 sn","Ender eye + echo shard + crying obsidian"},
        {"Minik Kopya Dalgası","5 küçük, zombi duruşlu kopya çağırır. Her biri 3 kalplidir, saldırmaz; sen bir canlıya vurunca çevresinde dolanır ve 5 saniye sonra kaybolur.","45 sn","Echo shard + rotten flesh + purple dye"},
        {"Boyut Parçalanması","Yedi mor gerçeklik parçası hedefe sırayla çarpar ve onu geri savurur.","40 sn","Amethyst shard + prismarine shard + purple dye"},
        {"Gölge Hükmü","İçinden çıkan mor ruh baktığın canlıya koşar; dokununca patlayıp hedefe hasar verir.","35 sn","Soul sand + echo shard + purple dye"},
        {"Ruh Zinciri","Baktığın canlıyla ruh bağı kurar; ona verdiğin hasarın yarısı diğer bağlı hedefe yansır.","45 sn","Echo shard + soul sand + amethyst shard"},
        {"Gök Kapsülü","Hedefi mor cam kapsüle alır; 2 saniye sonra patlar, hasarsız şekilde çok yükseğe çıkarır ve kör eder. 3 saniye sonra geri getirir.","70 sn","Purple stained glass + levitation potion + ender pearl"},
        {"Hata Kristali","Önüne tuzak kristali bırakır. Yaklaşan ilk canlı boğulmadan mor mini kapsüle alınır; 2 saniye sonra kapsül parlar.","50 sn","Amethyst cluster + purple stained glass + sculk sensor"},
        {"Hiçlik Elleri","Sağında ve solunda iki mor el belirir; sana saldıran canlıları yakalayıp fırlatır. 3 saniye sürer.","45 sn","Soul soil + phantom membrane + amethyst shard"},
        {"Varlık Silinişi","Baktığın canlı 3 saniyeliğine mor piksellere dönüşerek kaybolur, sonra geri belirir.","40 sn","Dragon breath + echo shard + purple dye"},
        {"Zaman Çatlağı","Yakınındaki düşmanları 4 saniye dondurur; sen hareket etmeye devam edersin.","60 sn","Clock + amethyst shard + sculk sensor"},
        {"Ters Evren","Baktığın canlının hareketini ve yönünü tersine çevirir.","35 sn","Ender pearl + warped fungus + purple dye"},
        {"Hata Yankısı","Hedefin arkasında gecikmeli bir yankı patlaması oluşturur ve onu havaya savurur.","45 sn","Echo shard + fire charge + amethyst shard"},
        {"Ruh Hırsızı","Elinden çıkan mor ruh baktığın canlıya uçar. Çarpınca mor zincirler hedefi sarar ve 5 saniye boyunca hareketini tamamen kilitler.","40 sn","Echo shard + chain + soul lantern"},
    };

    private int page = 0;

    public PowerBookScreen() { super(Text.literal("1829 Güç Kitabı V0.4.5")); }

    private static ItemStack powerStack(int index) {
        PowerItem.Power[] powers = PowerItem.Power.values();
        if (index < 0 || index >= powers.length) return ItemStack.EMPTY;
        Identifier id = Identifier.of(GucleriMod.MOD_ID, powers[index].name().toLowerCase(java.util.Locale.ROOT));
        return new ItemStack(Registries.ITEM.get(id));
    }

    private static ItemStack ingredient(String id) {
        return new ItemStack(Registries.ITEM.get(Identifier.of("minecraft", id)));
    }

    private static String[] recipe(int index) {
        return switch (index) {
            case 0 -> new String[]{"ender_pearl","purple_dye","obsidian"};
            case 1 -> new String[]{"amethyst_shard","redstone","purple_dye"};
            case 2 -> new String[]{"totem_of_undying","amethyst_shard","purple_dye"};
            case 3 -> new String[]{"feather","slime_ball","purple_dye"};
            case 4 -> new String[]{"lightning_rod","copper_ingot","amethyst_shard"};
            case 5 -> new String[]{"echo_shard","ender_pearl","purple_dye"};
            case 6 -> new String[]{"sculk_sensor","gunpowder","amethyst_shard"};
            case 7 -> new String[]{"glass","obsidian","amethyst_shard"};
            case 8 -> new String[]{"amethyst_shard","diamond","paper"};
            case 9 -> new String[]{"ender_pearl","crying_obsidian","purple_dye"};
            case 10 -> new String[]{"nether_star","amethyst_shard","gunpowder"};
            case 11 -> new String[]{"ender_pearl","chorus_fruit","obsidian"};
            case 12 -> new String[]{"heavy_core","amethyst_shard","lead"};
            case 13 -> new String[]{"spider_eye","echo_shard","purple_dye"};
            case 14 -> new String[]{"ender_eye","amethyst_shard","black_dye"};
            case 15 -> new String[]{"chorus_fruit","redstone","purple_dye"};
            case 16 -> new String[]{"tnt","amethyst_shard","glowstone_dust"};
            case 17 -> new String[]{"piston","slime_ball","amethyst_shard"};
            case 18 -> new String[]{"cobweb","sculk","purple_dye"};
            case 19 -> new String[]{"dispenser","amethyst_shard","redstone"};
            case 20 -> new String[]{"fishing_rod","ender_pearl","purple_dye"};
            case 21 -> new String[]{"feather","phantom_membrane","amethyst_shard"};
            case 22 -> new String[]{"ender_pearl","glass","purple_dye"};
            case 23 -> new String[]{"fire_charge","amethyst_shard","gunpowder"};
            case 24 -> new String[]{"anvil","echo_shard","purple_dye"};
            case 25 -> new String[]{"sculk_catalyst","amethyst_shard","redstone"};
            case 26 -> new String[]{"piston","obsidian","purple_dye"};
            case 27 -> new String[]{"amethyst_cluster","gunpowder","purple_dye"};
            case 28 -> new String[]{"iron_nugget","chain","amethyst_shard"};
            case 29 -> new String[]{"iron_bars","ender_pearl","purple_dye"};
            case 30 -> new String[]{"ink_sac","sculk","amethyst_shard"};
            case 31 -> new String[]{"amethyst_shard","spyglass","purple_dye"};
            case 32 -> new String[]{"iron_hoe","amethyst_shard","wheat"};
            case 33 -> new String[]{"fire_charge","amethyst_shard","snowball"};
            case 34 -> new String[]{"hopper","amethyst_shard","purple_dye"};
            case 35 -> new String[]{"shield","echo_shard","amethyst_shard"};
            case 36 -> new String[]{"echo_shard","ender_pearl","purple_dye"};
            case 37 -> new String[]{"amethyst_shard","shield","glass"};
            case 38 -> new String[]{"honey_bottle","amethyst_shard","milk_bucket"};
            case 39 -> new String[]{"spyglass","glowstone_dust","amethyst_shard"};
            case 40 -> new String[]{"phantom_membrane","amethyst_shard","iron_ingot"};
            case 41 -> new String[]{"ender_pearl","amethyst_shard","chorus_fruit"};
            case 42 -> new String[]{"experience_bottle","amethyst_shard","hopper"};
            case 43 -> new String[]{"slime_block","feather","amethyst_shard"};
            case 44 -> new String[]{"redstone","diamond_pickaxe","amethyst_shard"};
            case 45 -> new String[]{"amethyst_shard","redstone","purple_dye"};
            case 46 -> new String[]{"chest","amethyst_shard","purple_dye"};
            case 47 -> new String[]{"glass","amethyst_shard","purple_dye"};
            case 48 -> new String[]{"obsidian","amethyst_shard","clock"};
            case 49 -> new String[]{"heavy_core","amethyst_shard","purple_dye"};
            case 50 -> new String[]{"echo_shard","glow_ink_sac","amethyst_shard"};
            case 51 -> new String[]{"piston","crying_obsidian","amethyst_shard"};
            case 52 -> new String[]{"amethyst_cluster","glass","purple_dye"};
            case 53 -> new String[]{"redstone","echo_shard","amethyst_shard"};
            case 54 -> new String[]{"compass","chorus_fruit","purple_dye"};
            case 55 -> new String[]{"sculk_sensor","amethyst_shard","purple_dye"};
            case 56 -> new String[]{"chain","amethyst_shard","redstone"};
            case 57 -> new String[]{"ender_pearl","amethyst_shard","purple_dye"};
            case 58 -> new String[]{"purple_stained_glass","ender_pearl","amethyst_shard"};
            case 59 -> new String[]{"iron_bars","amethyst_shard","purple_dye"};
            case 60 -> new String[]{"redstone_block","echo_shard","amethyst_shard"};
            case 61 -> new String[]{"crying_obsidian","echo_shard","amethyst_shard"};
            case 62 -> new String[]{"string","amethyst_shard","purple_dye"};
            case 63 -> new String[]{"ender_eye","echo_shard","crying_obsidian"};
            case 64 -> new String[]{"echo_shard","rotten_flesh","purple_dye"};
            case 65 -> new String[]{"amethyst_shard","prismarine_shard","purple_dye"};
            case 66 -> new String[]{"soul_sand","echo_shard","purple_dye"};
            case 67 -> new String[]{"echo_shard","soul_sand","amethyst_shard"};
            case 68 -> new String[]{"purple_stained_glass","ender_pearl","amethyst_shard"};
            case 69 -> new String[]{"amethyst_cluster","purple_stained_glass","sculk_sensor"};
            case 70 -> new String[]{"soul_soil","phantom_membrane","amethyst_shard"};
            case 71 -> new String[]{"dragon_breath","echo_shard","purple_dye"};
            case 72 -> new String[]{"clock","amethyst_shard","sculk_sensor"};
            case 73 -> new String[]{"ender_pearl","warped_fungus","purple_dye"};
            case 74 -> new String[]{"echo_shard","fire_charge","amethyst_shard"};
            case 75 -> new String[]{"echo_shard","chain","soul_lantern"};
            default -> new String[]{"amethyst_shard","purple_dye","ender_pearl"};
        };
    }

    private int drawWrapped(DrawContext context,String value,int x,int y,int width,int color,int maxLines) {
        int lineY=y;
        int count=0;
        for(OrderedText line:this.textRenderer.wrapLines(Text.literal(value),width)) {
            if(count>=maxLines) break;
            context.drawTextWithShadow(this.textRenderer,line,x,lineY,color);
            lineY+=10;
            count++;
        }
        return count;
    }

    @Override
    public void render(DrawContext context,int mouseX,int mouseY,float delta) {
        context.fill(0,0,this.width,this.height,0xE9080412);
        int w=Math.min(760,this.width-20);
        int h=Math.min(650,this.height-20);
        int left=(this.width-w)/2,top=(this.height-h)/2;
        int right=left+w,bottom=top+h;

        // Mor kapak ve parlayan sayfa çerçevesi
        context.fill(left-5,top-5,right+5,bottom+5,0xFF160626);
        context.fill(left-2,top-2,right+2,bottom+2,0xFF8B4CC4);
        context.fill(left,top,right,bottom,0xFF211039);
        context.fill(left+7,top+7,right-7,bottom-7,0xFF170B29);

        context.drawCenteredTextWithShadow(this.textRenderer,"1829 • MOR GÜÇLER KİTABI V0.4.5",this.width/2,top+13,0xFFFFE8FF);
        context.drawCenteredTextWithShadow(this.textRenderer,"GÜÇ ARŞİVİ  •  HER SAYFADA 1 GÜÇ",this.width/2,top+28,0xFFD9B5FF);

        int pageTop=top+48,pageBottom=bottom-42;
        int index=page;
        if(index<POWERS.length) {
            String[] data=POWERS[index];
            int pad=left+18;
            int split=left+(w*53)/100;
            int panelTop=pageTop+8;
            int panelBottom=pageBottom-8;

            // Sol sayfa: güç kimliği, işlevi ve bekleme süresi
            context.fill(pad,panelTop,split-8,panelBottom,0xFFE7D8F5);
            context.fill(pad+2,panelTop+2,split-10,panelBottom-2,0xFFF5EDFA);
            context.drawTextWithShadow(this.textRenderer,(index+1)+". "+data[0],pad+12,panelTop+13,0xFF57218A);
            ItemStack power=powerStack(index);
            context.drawItem(power,pad+12,panelTop+34);
            context.drawTextWithShadow(this.textRenderer,"BEKLEME SÜRESİ",pad+42,panelTop+35,0xFF67319A);
            context.drawTextWithShadow(this.textRenderer,(PowerItem.Power.values()[index].cooldown/20)+" saniye",pad+42,panelTop+49,0xFF34204B);

            context.drawTextWithShadow(this.textRenderer,"GÜCÜN İŞLEVİ",pad+12,panelTop+82,0xFF67319A);
            drawWrapped(context,data[1],pad+12,panelTop+98,split-pad-34,0xFF34204B,14);

            // Sağ sayfa: bu güce ait gerçek malzemeleri 3x3 crafting düzeninde göster
            int recipeLeft=split+7;
            context.fill(recipeLeft,panelTop,right-18,panelBottom,0xFF2B1248);
            context.fill(recipeLeft+2,panelTop+2,right-20,panelBottom-2,0xFF3A1B5B);
            context.drawCenteredTextWithShadow(this.textRenderer,"CRAFT TARİFİ",recipeLeft+(right-18-recipeLeft)/2,panelTop+14,0xFFFFE8FF);
            context.drawCenteredTextWithShadow(this.textRenderer,"3×3 ÜRETİM MASASI",recipeLeft+(right-18-recipeLeft)/2,panelTop+29,0xFFD9B5FF);

            String[] ingredients=recipe(index);
            int cell=32,gridSize=cell*3;
            int gridX=recipeLeft+((right-18-recipeLeft)-gridSize)/2;
            int gridY=panelTop+68;
            for(int slot=0;slot<9;slot++) {
                int gx=gridX+(slot%3)*cell;
                int gy=gridY+(slot/3)*cell;
                context.fill(gx,gy,gx+29,gy+29,0xFF8A64A8);
                context.fill(gx+2,gy+2,gx+27,gy+27,0xFFEFE6F7);
                // Tarifin üç bileşeni orta sıradaki sol-orta-sağ yuvalara yerleşir.
                int ingredientIndex=slot-3;
                if(ingredientIndex>=0&&ingredientIndex<ingredients.length) {
                    ItemStack item=ingredient(ingredients[ingredientIndex]);
                    context.drawItem(item,gx+6,gy+6);
                    if(mouseX>=gx&&mouseX<gx+29&&mouseY>=gy&&mouseY<gy+29)
                        context.drawItemTooltip(this.textRenderer,item,mouseX,mouseY);
                }
            }
            context.drawCenteredTextWithShadow(this.textRenderer,"Malzemeler doğru yuvalarda",recipeLeft+(right-18-recipeLeft)/2,gridY+gridSize+13,0xFFFFD9FF);
            context.drawCenteredTextWithShadow(this.textRenderer,"Güç eşyası",recipeLeft+(right-18-recipeLeft)/2,gridY+gridSize+35,0xFFFFE8FF);
            context.drawItem(power,recipeLeft+(right-18-recipeLeft)/2-8,gridY+gridSize+49);
        }

        context.fill(left+12,bottom-31,right-12,bottom-9,0xFF2B1248);
        context.drawCenteredTextWithShadow(this.textRenderer,"◀",left+42,bottom-23,0xFFFFE7FF);
        context.drawCenteredTextWithShadow(this.textRenderer,"SAYFA "+(page+1)+" / "+POWERS.length,this.width/2,bottom-23,0xFFFFE7FF);
        context.drawCenteredTextWithShadow(this.textRenderer,"▶",right-42,bottom-23,0xFFFFE7FF);
        super.render(context,mouseX,mouseY,delta);
    }

    @Override
    public boolean mouseClicked(double mouseX,double mouseY,int button) {
        if(button==0) {
            int w=Math.min(760,this.width-20),h=Math.min(650,this.height-20);
            int left=(this.width-w)/2,right=left+w,bottom=(this.height+h)/2;
            if(mouseY>=bottom-34&&mouseY<=bottom&&mouseX<left+125) {
                page=Math.max(0,page-1);
                return true;
            }
            if(mouseY>=bottom-34&&mouseY<=bottom&&mouseX>right-125) {
                page=Math.min(POWERS.length-1,page+1);
                return true;
            }
        }
        return super.mouseClicked(mouseX,mouseY,button);
    }

    @Override public boolean shouldPause(){return false;}
}