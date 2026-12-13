package com.bilgicom.gucleri;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class GucleriMod implements ModInitializer {
    public static final String MOD_ID = "1829_gucleri";

    public static final Item KAYBOLUS = register("kaybolus", PowerItem.Power.KAYBOLUS);
    public static final Item GLITCH_KUPU = register("glitch_kupu", PowerItem.Power.GLITCH_KUPU);
    public static final Item KOPYA_KLON = register("kopya_klon", PowerItem.Power.KOPYA_KLON);
    public static final Item ZAMAN_ATILMASI = register("zaman_atilmasi", PowerItem.Power.ZAMAN_ATILMASI);
    public static final Item FREE_LESS = register("free_less", PowerItem.Power.FREE_LESS);
    public static final Item HEAS_YILDIRIM_HALKASI = register("heas_yildirim_halkasi", PowerItem.Power.HEAS_YILDIRIM_HALKASI);
    public static final Item AMETIST_KRISTAL_ASASI = register("ametist_kristal_asasi", PowerItem.Power.AMETIST_KRISTAL_ASASI);
    public static final Item PHASE_DASH = register("phase_dash", PowerItem.Power.PHASE_DASH);
    public static final Item SHOCKWAVE = register("shockwave", PowerItem.Power.SHOCKWAVE);
    public static final Item VOID_BARRIER = register("void_barrier", PowerItem.Power.VOID_BARRIER);
    public static final Item SOLAR_FLARE = register("solar_flare", PowerItem.Power.SOLAR_FLARE);
    public static final Item WIND_BURST = register("wind_burst", PowerItem.Power.WIND_BURST);
    public static final Item REALITY_SWAP = register("reality_swap", PowerItem.Power.REALITY_SWAP);
    public static final Item GLITCH_SHIFT = register("glitch_shift", PowerItem.Power.GLITCH_SHIFT);
    public static final Item PIXEL_COLLAPSE = register("pixel_collapse", PowerItem.Power.PIXEL_COLLAPSE);
    public static final Item RIFT_WALK = register("rift_walk", PowerItem.Power.RIFT_WALK);
    public static final Item GRAVITY_WELL = register("gravity_well", PowerItem.Power.GRAVITY_WELL);
    public static final Item GUC_KITABI = registerSimple("1829_guc_kitabi");

    private static Item register(String name, PowerItem.Power power) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id, new PowerItem(new Item.Settings().registryKey(key), power));
    }

    private static Item registerSimple(String name) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id, new Item(new Item.Settings().registryKey(key)));
    }

    @Override
    public void onInitialize() {
        PowerCompanions.register();
        RegistryKey<ItemGroup> groupKey = RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of(MOD_ID, "guc_tab"));
        Registry.register(Registries.ITEM_GROUP, groupKey,
                FabricItemGroup.builder()
                        .icon(() -> KAYBOLUS.getDefaultStack())
                        .displayName(Text.literal("1829 Güçleri"))
                        .entries((context, entries) -> {
                            entries.add(GUC_KITABI);
                            entries.add(KAYBOLUS);
                            entries.add(GLITCH_KUPU);
                            entries.add(KOPYA_KLON);
                            entries.add(ZAMAN_ATILMASI);
                            entries.add(FREE_LESS);
                            entries.add(HEAS_YILDIRIM_HALKASI);
                            entries.add(AMETIST_KRISTAL_ASASI);
                            entries.add(PHASE_DASH);
                            entries.add(SHOCKWAVE);
                            entries.add(VOID_BARRIER);
                            entries.add(SOLAR_FLARE);
                            entries.add(WIND_BURST);
                            entries.add(REALITY_SWAP);
                            entries.add(GLITCH_SHIFT);
                            entries.add(PIXEL_COLLAPSE);
                            entries.add(RIFT_WALK);
                            entries.add(GRAVITY_WELL);
                        }).build());
    }
}
