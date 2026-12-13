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

    public static final Item KAYBOLUS = register("kaybolus", PowerItem.Power.KAYBOLUS);
    public static final Item GLITCH_KUPU = register("glitch_kupu", PowerItem.Power.GLITCH_KUPU);
    public static final Item KOPYA_KLON = register("kopya_klon", PowerItem.Power.KOPYA_KLON);
    public static final Item ZAMAN_ATILMASI = register("zaman_atilmasi", PowerItem.Power.ZAMAN_ATILMASI);
    public static final Item FREE_LESS = register("free_less", PowerItem.Power.FREE_LESS);
    public static final Item HEAS_YILDIRIM_HALKASI = register("heas_yildirim_halkasi", PowerItem.Power.HEAS_YILDIRIM_HALKASI);
    public static final Item AMETIST_KRISTAL_ASASI = register("ametist_kristal_asasi", PowerItem.Power.AMETIST_KRISTAL_ASASI);
    public static final Item GUC_KITABI = Registry.register(Registries.ITEM,
            Identifier.of(MOD_ID, "1829_guc_kitabi"), new Item(new Item.Settings()));

    private static Item register(String name, PowerItem.Power power) {
        return Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name),
                new PowerItem(new Item.Settings(), power));
    }

    @Override
    public void onInitialize() {
        PowerCompanions.register();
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
        LOGGER.info("1829 Güçleri: ilk 7 güç etkinleştirildi.");
    }
}
