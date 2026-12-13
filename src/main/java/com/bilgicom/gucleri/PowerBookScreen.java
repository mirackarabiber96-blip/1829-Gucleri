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
        {"Glitch Küpü","Hedefe süzülen küp çarpınca glitch patlaması yapar.","15 sn","Amethyst + redstone + mor boya"},
        {"Kopya Klon","Sana eşlik eden koruyucu bir kopya çağırır.","35 sn","Totem + amethyst + mor boya"},
        {"Free Less","4 blok yüksel, beklemeden 6 blok ileri atıl.","20 sn","Feather + slime + mor boya"},
        {"HEAS Yıldırım Halkası","Çevrendeki sekiz yönde yıldırım indirir.","30 sn","Lightning rod + copper + amethyst"},
        {"Faz Kontrolü","Baktığın canlıyı 3 saniye boyunca yönlendir.","25 sn","Echo shard + ender pearl + mor boya"},
        {"Şok Dalgası","Sonic Boom ile yakındaki canlıları savurur.","20 sn","Sculk sensor + gunpowder + amethyst"},
        {"Hiçlik Bariyeri","2 saniyelik geçici mor bariyer ve koruma sağlar.","30 sn","Glass + obsidian + amethyst"},
        {"Gerçeklik Takası","Baktığın bloğun kopyasını envanterine alır.","30 sn","Amethyst + diamond + paper"},
        {"Boyutsal Çatlak","Yakındaki düşmanları havaya savuran çatlak açar.","26 sn","Ender pearl + crying obsidian + dye"},
        {"Piksel Çöküşü","Hedefi yükseltir, mor yumrukla geriye fırlatır.","35 sn","Nether star + amethyst + gunpowder"},
        {"Yarık Yürüyüşü","İleri ışınlan, varışta güvenli patlama oluştur.","21 sn","Ender pearl + chorus fruit + obsidian"},
        {"Yerçekimi Kuyusu","Hedefi blokların içinden çekip 5 sn yanında tutar.","25 sn","Heavy core + amethyst + lead"},
        {"Zihin Kırılması","Hedefin görüşünü ve dengesini kısa süre bozar.","21 sn","Spider eye + echo shard + dye"},
        {"Mor Tekillik","Yakındaki canlıları merkezine doğru çeker.","30 sn","Ender eye + amethyst + black dye"},
        {"Veri Sıçraması","Kısa ve keskin bir boyut atlaması yap.","14 sn","Chorus fruit + redstone + dye"},
        {"Kod Patlaması","Yakındaki hedeflere mor enerji darbesi gönderir.","26 sn","TNT + amethyst + glowstone"},
        {"Ters Akış","Hedefi senden uzağa güçlü biçimde savurur.","15 sn","Piston + slime + amethyst"},
        {"Glitch Kapanı","Hedefi kısa süreliğine yavaşlatıp işaretler.","18 sn","Cobweb + sculk + purple dye"},
        {"Kod Yağmuru","Yakındaki düşmanlara yukarıdan enerji darbeleri indirir.","25 sn","Dispenser + amethyst + redstone"},
        {"Boyut Çengeli","Baktığın canlıyı kendine doğru çeker.","21 sn","Fishing rod + ender pearl + dye"},
        {"Kütle Sıfırlama","Hedefi havada hafifletip süzülmeye zorlar.","20 sn","Feather + phantom membrane + amethyst"},
        {"Hayalet Adım","Baktığın yönde kısa mesafeli faz geçişi yapar.","11 sn","Ender pearl + glass + dye"},
        {"Veri Patlaması","Çevrene güçlü bir mor enerji darbesi yayar.","24 sn","Fire charge + amethyst + gunpowder"},
        {"Çatlak Zırh","Hedefin gücünü ve hareketini geçici azaltır.","18 sn","Anvil + echo shard + dye"},
        {"Yankı Zinciri","İlk hedefi vurur, yakındaki ikinci hedefe sıçrar.","22 sn","Sculk catalyst + amethyst + redstone"},
        {"Boşluk Dalgası","Çevrendeki canlıları dışarı doğru fırlatır.","21 sn","Piston + obsidian + purple dye"},
        {"Piksel Fırtınası","Mor parçacık fırtınasıyla alan hasarı verir.","27 sn","Amethyst cluster + gunpowder + dye"},
        {"Gerçeklik Çivisi","Baktığın canlıyı kısa süre yerinde sabitler.","18 sn","Iron nugget + chain + amethyst"},
        {"Faz Kafesi","Hedefi mor faz enerjisiyle kısa süre hapseder.","25 sn","Iron bars + ender pearl + dye"},
        {"Silinme Alanı","Yakınındaki düşmanları körleştirip zayıflatır.","30 sn","Ink sac + sculk + amethyst"},
        {"Gölge İzi","Yakınında kısa bir gölge sıçraması oluşturur.","13 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Mor Çarpışma","Hedefi mor enerjiyle geriye savurur.","16 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Boşluk Dikenleri","Hedefin çevresinde hasar veren boşluk kıymıkları belirir.","21 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Veri Sürgünü","Baktığın canlıyı kısa süreliğine bulunduğu yerden uzaklaştırır.","24 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Çift Yarık","İki ardışık boyut sıçraması yapar.","26 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Kırık Yansıma","Hedefe yansıyan mor enerji darbesi gönderir.","18 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Hata Sarmalı","Hedefi glitch parçacıklarıyla sarıp yavaşlatır.","20 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Piksel Kancası","Baktığın canlıyı kendine doğru çeker.","22 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Kod Mührü","Hedefin hareketini kısa süreliğine mühürler.","15 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Sonsuz Basamak","Seni yukarı taşıyan kısa bir faz sıçraması yapar.","27 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Çatlak Patika","İleri doğru kısa bir çatlak yolu açar.","19 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Yankı Kapanı","Hedefi yankı alanında yavaşlatır.","21 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Boyut Dalgası","Çevrendeki canlıları boyut dalgasıyla iter.","25 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Karanlık Yörünge","Canlıları karanlık bir yörüngeye çeker.","23 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Parçacık Kasırgası","Mor parçacık kasırgası alan hasarı verir.","30 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Silik Kopya","Kısa süreli koruma ve görünmezlik sağlar.","35 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Glitch Mızrağı","Baktığın hedefe sert bir enerji darbesi yollar.","26 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Mor Deprem","Yerde mor bir şok dalgası oluşturur.","24 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Gerçeklik Kıskacı","Hedefi yerinde tutan gerçeklik bağları kurar.","28 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Boşluk Yırtığı","Yakınında hasar veren bir boşluk yarığı açar.","21 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Karanlık İğne","Hedefe delici karanlık enerji gönderir.","18 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Veri Sökümü","Hedefin gücünü zayıflatır.","22 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Faz Patikası","Kısa süreli faz geçişi sağlar.","15 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Yankı Çarpması","Hedefe yankı darbesi vurur.","19 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Mor Çember","Çevrende mor bir savunma çemberi kurar.","23 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Çöken Alan","Yakındaki canlıları merkeze doğru çeker.","25 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Kod Zinciri","Bir hedefi işaretler ve yakınındaki diğer hedefe sıçrar.","26 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Boyut Düğümü","Hedefin çevresinde kısa süreli boyut düğümü kurar.","20 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Glitch Kırbacı","Hedefi güçlü biçimde geriye savurur.","21 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Kırık Zemin","Yakındaki düşmanları sarsan bir zemin kırılması oluşturur.","24 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Hayalet Kıvılcım","Seni kısa süreliğine görünmez yapar.","18 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Silinme Darbesi","Hedefe hasar verip görüşünü bozar.","27 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Veri Fırtınası","Geniş alanda mor enerji fırtınası çıkarır.","29 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Mor Prizma","Hedefe üç yönlü enerji darbesi gönderir.","21 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Boşluk Mührü","Hedefi kısa süreliğine sabitler.","25 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Çatlak Kalkan","Sana kısa süreli direnç ve koruma verir.","23 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Faz Dalgası","Çevrendeki canlıları faz enerjisiyle savurur.","17 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Karanlık Tünel","İleri yönde kısa bir karanlık geçiş yapar.","21 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Piksel Kapanı","Hedefi mor piksel kafesine hapseder.","25 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Yankı Sıçraması","Hızlı bir yankı ışınlanması yapar.","18 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Glitch Kıvılcımı","Hedefe küçük ama hızlı bir glitch darbesi verir.","19 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Kod Çekimi","Baktığın canlıyı sana doğru çeker.","22 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Boyut Sarsıntısı","Yakındaki canlılara boyut sarsıntısı verir.","26 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Mor Sürüklenme","Hedefi yana doğru sürükler.","24 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Veri Kafesi","Hedefi kısa süreliğine yavaşlatıp işaretler.","28 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Boşluk Oku","Hedefe uzak mesafeli boşluk darbesi gönderir.","21 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Çarpık Yankı","Hedefin hareketini tersine savurur.","25 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Hayalet Patlama","Yakınındaki canlılara görünmez enerji patlaması yapar.","27 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Çatlak Mızrak","Baktığın hedefe güçlü bir çatlak saldırısı yapar.","30 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Silik Yörünge","Hedefi çevrende dönen bir yörüngeye alır.","23 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Kırılma Noktası","Tek hedefe yüksek hasarlı bir kırılma darbesi verir.","21 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Mor Tırpan","Önündeki düşmanları geriye savurur.","19 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Kod Bozumu","Hedefin etkilerini bozup zayıflatır.","26 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Piksel Çekirdeği","Küçük bir mor çekirdek patlaması oluşturur.","22 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Yankı Perdesi","Sana kısa süreli koruma ve görünmezlik verir.","25 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Boyut Kırbacı","Hedefi sana doğru çekip savurur.","24 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Karanlık Küre","Karanlık bir küreyle yakındaki canlıları yavaşlatır.","21 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Veri Atımı","Önüne doğru enerji dalgası fırlatır.","28 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Glitch Sarmalı","Hedefi glitch enerjisiyle havaya kaldırır.","30 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Boşluk Sıçrayışı","Kısa mesafeli güvenli bir boyut sıçraması yapar.","20 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Faz Kırılması","Hedefi kısa süreliğine faz alanında kilitler.","26 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Mor Çöküş","Yakındaki hedefleri yere doğru bastırır.","23 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Çatlak Dalgası","Geniş bir çatlak dalgası gönderir.","29 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Silinme Zinciri","Birden fazla hedefi art arda zayıflatır.","27 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Kopya Yansıma","Sana kısa süreli bir yansıma koruması verir.","25 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Gerçeklik Çatlağı","Hedefin yanında gerçeklik yarığı açar.","22 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Kod Fırtınası","Alanı mor enerji fırtınasıyla doldurur.","26 sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Piksel Mührü","Hedefi kısa süreliğine mühürler.","NaN sn","Craft: Amethyst + Mor boya + Ender incisi"},
        {"Boyut Patikası","Hedefe doğru boyutsal bir sıçrama yapar.","NaN sn","Craft: Amethyst + Mor boya + Ender incisi"},
    };

    private int page = 0;

    public PowerBookScreen() { super(Text.literal("1829 Güç Kitabı V0.3.0")); }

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
            default -> new String[]{"amethyst_shard","purple_dye","ender_pearl"};
        };
    }

    private void drawWrapped(DrawContext context, String value, int x, int y, int width, int color, int maxLines) {
        int lineY = y;
        int count = 0;
        for (OrderedText line : this.textRenderer.wrapLines(Text.literal(value), width)) {
            if (count++ >= maxLines) break;
            context.drawTextWithShadow(this.textRenderer, line, x, lineY, color);
            lineY += 10;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int w = Math.min(620, this.width - 12);
        int h = Math.min(400, this.height - 12);
        int left = (this.width - w) / 2, top = (this.height - h) / 2;
        int right = left + w, bottom = top + h;
        context.fill(left, top, right, bottom, 0xF010071E);
        context.fill(left + 3, top + 3, right - 3, bottom - 3, 0xF0251042);
        context.fill(left + 5, top + 5, right - 5, top + 8, 0xFFB45CFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "1829 GÜÇ KİTABI • V0.3.0", this.width / 2, top + 13, 0xFFF0D7FF);
        context.drawCenteredTextWithShadow(this.textRenderer, "Güç açıklamaları ve görselli üretim tarifleri", this.width / 2, top + 27, 0xFFCDB4F5);

        int cardW = (w - 34) / 2;
        int cardH = (h - 78) / 2;
        for (int i = 0; i < 4; i++) {
            int index = page * 4 + i;
            if (index >= POWERS.length) break;
            int col = i % 2, row = i / 2;
            int x = left + 10 + col * (cardW + 8);
            int y = top + 43 + row * (cardH + 6);
            context.fill(x, y, x + cardW, y + cardH, 0xCC160B2C);
            context.fill(x, y, x + cardW, y + 2, 0xFF8F3DCE);
            ItemStack power = powerStack(index);
            context.drawItem(power, x + 7, y + 7);
            String[] p = POWERS[index];
            context.drawTextWithShadow(this.textRenderer, (index + 1) + ". " + p[0], x + 29, y + 10, 0xFFFFD7FF);
            drawWrapped(context, p[1], x + 7, y + 32, cardW - 14, 0xFFF0E7FF, 2);
            context.drawTextWithShadow(this.textRenderer, "Bekleme: " + (PowerItem.Power.values()[index].cooldown / 20) + " sn", x + 7, y + cardH - 42, 0xFFC9A9FF);
            context.drawTextWithShadow(this.textRenderer, "Üretim:", x + 7, y + cardH - 26, 0xFFB6E9FF);
            String[] recipe = recipe(index);
            for (int j = 0; j < recipe.length; j++) {
                ItemStack item = ingredient(recipe[j]);
                int itemX = x + 57 + j * 22;
                int itemY = y + cardH - 31;
                context.drawItem(item, itemX, itemY);
                if (mouseX >= itemX && mouseX < itemX + 16 && mouseY >= itemY && mouseY < itemY + 16) {
                    context.drawItemTooltip(this.textRenderer, item, mouseX, mouseY);
                }
            }
        }
        int pages = (POWERS.length + 3) / 4;
        context.drawCenteredTextWithShadow(this.textRenderer, "◀ Önceki", left + 52, bottom - 18, 0xFFE9CCFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "Sayfa " + (page + 1) + " / " + pages, this.width / 2, bottom - 18, 0xFFE9CCFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "Sonraki ▶", right - 52, bottom - 18, 0xFFE9CCFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int w = Math.min(620, this.width - 12), h = Math.min(400, this.height - 12);
            int left = (this.width - w) / 2, right = left + w, bottom = (this.height + h) / 2;
            int pages = (POWERS.length + 3) / 4;
            if (mouseY >= bottom - 28 && mouseY <= bottom && mouseX < left + 110) {
                page = Math.max(0, page - 1);
                return true;
            }
            if (mouseY >= bottom - 28 && mouseY <= bottom && mouseX > right - 110) {
                page = Math.min(pages - 1, page + 1);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean shouldPause(){return false;}
}