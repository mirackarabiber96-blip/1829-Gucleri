package com.bilgicom.gucleri;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GucleriMod implements ModInitializer {
    public static final String MOD_ID = "1829_gucleri";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item KAYBOLUS = register("kaybolus");
    public static final Item GLITCH_KUPU = register("glitch_kupu");
    public static final Item KOPYA_KLON = register("kopya_klon");
    public static final Item ZAMAN_ATILMASI = register("zaman_atilmasi");
    public static final Item FREE_LESS = register("free_less");
    public static final Item HEAS_YILDIRIM_HALKASI = register("heas_yildirim_halkasi");
    public static final Item AMETIST_KRISTAL_ASASI = register("ametist_kristal_asasi");
    public static final Item GUC_KITABI = register("1829_guc_kitabi");

    private static Item register(String name) {
        return Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name), new Item(new Item.Settings()));
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(KAYBOLUS);
            entries.add(GLITCH_KUPU);
            entries.add(KOPYA_KLON);
            entries.add(ZAMAN_ATILMASI);
            entries.add(FREE_LESS);
            entries.add(HEAS_YILDIRIM_HALKASI);
            entries.add(AMETIST_KRISTAL_ASASI);
            entries.add(GUC_KITABI);
        });
        LOGGER.info("1829 Güçleri başlatıldı. İlk 8 eşya kaydedildi.");
    }
}
