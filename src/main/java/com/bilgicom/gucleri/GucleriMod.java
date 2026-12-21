package com.bilgicom.gucleri;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.EnumMap;
import java.util.Map;
import java.util.Locale;

public final class GucleriMod implements ModInitializer {
    public static final String MOD_ID = "1829_gucleri";
    public static final EntityType<CopyCloneEntity> COPY_CLONE_TYPE = registerCloneType();

    private static EntityType<CopyCloneEntity> registerCloneType() {
        Identifier id = Identifier.of(MOD_ID, "kopya_klon_entity");
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id);
        return Registry.register(Registries.ENTITY_TYPE, id, EntityType.Builder.create(CopyCloneEntity::new, SpawnGroup.CREATURE)
                .dimensions(0.7F, 1.8F).makeFireImmune().maxTrackingRange(10).build(key));
    }

    public static final Item KAYBOLUS = register("kaybolus", PowerItem.Power.KAYBOLUS);
    public static final Item GLITCH_KUPU = register("glitch_kupu", PowerItem.Power.GLITCH_KUPU);
    public static final Item KOPYA_KLON = register("kopya_klon", PowerItem.Power.KOPYA_KLON);
    public static final Item FREE_LESS = register("free_less", PowerItem.Power.FREE_LESS);
    public static final Item HEAS_YILDIRIM_HALKASI = register("heas_yildirim_halkasi", PowerItem.Power.HEAS_YILDIRIM_HALKASI);
    public static final Item FAZ_KONTROLU = register("faz_kontrolu", PowerItem.Power.FAZ_KONTROLU);
    public static final Item SHOCKWAVE = register("shockwave", PowerItem.Power.SHOCKWAVE);
    public static final Item VOID_BARRIER = register("void_barrier", PowerItem.Power.VOID_BARRIER);
    public static final Item REALITY_SWAP = register("reality_swap", PowerItem.Power.REALITY_SWAP);
    public static final Item GLITCH_SHIFT = register("glitch_shift", PowerItem.Power.GLITCH_SHIFT);
    public static final Item PIXEL_COLLAPSE = register("pixel_collapse", PowerItem.Power.PIXEL_COLLAPSE);
    public static final Item RIFT_WALK = register("rift_walk", PowerItem.Power.RIFT_WALK);
    public static final Item GRAVITY_WELL = register("gravity_well", PowerItem.Power.GRAVITY_WELL);
    public static final Item ZIHIN_KIRILMASI = register("zihin_kirilmasi", PowerItem.Power.ZIHIN_KIRILMASI);
    public static final Item MOR_TEKILLIK = register("mor_tekillik", PowerItem.Power.MOR_TEKILLIK);
    public static final Item VERI_SICRAMASI = register("veri_sicramasi", PowerItem.Power.VERI_SICRAMASI);
    public static final Item KOD_PATLAMASI = register("kod_patlamasi", PowerItem.Power.KOD_PATLAMASI);
    public static final Item TERS_AKIS = register("ters_akis", PowerItem.Power.TERS_AKIS);
    public static final Item GLITCH_KAPANI = register("glitch_kapani", PowerItem.Power.GLITCH_KAPANI);
    public static final Item KOD_YAGMURU = register("kod_yagmuru", PowerItem.Power.KOD_YAGMURU);
    public static final Item BOYUT_CENGELI = register("boyut_cengeli", PowerItem.Power.BOYUT_CENGELI);
    public static final Item KUTLE_SIFIRLAMA = register("kutle_sifirlama", PowerItem.Power.KUTLE_SIFIRLAMA);
    public static final Item HAYALET_ADIM = register("hayalet_adim", PowerItem.Power.HAYALET_ADIM);
    public static final Item VERI_PATLAMASI = register("veri_patlamasi", PowerItem.Power.VERI_PATLAMASI);
    public static final Item CATLAK_ZIRH = register("catlak_zirh", PowerItem.Power.CATLAK_ZIRH);
    public static final Item YANKI_ZINCIRI = register("yanki_zinciri", PowerItem.Power.YANKI_ZINCIRI);
    public static final Item BOSLUK_DALGASI = register("bosluk_dalgasi", PowerItem.Power.BOSLUK_DALGASI);
    public static final Item PIKSEL_FIRTINASI = register("piksel_firtinasi", PowerItem.Power.PIKSEL_FIRTINASI);
    public static final Item GERCEKLIK_CIVISI = register("gerceklik_civisi", PowerItem.Power.GERCEKLIK_CIVISI);
    public static final Item FAZ_KAFESI = register("faz_kafesi", PowerItem.Power.FAZ_KAFESI);
    public static final Item SILINME_ALANI = register("silinme_alani", PowerItem.Power.SILINME_ALANI);
    public static final Item GUC_KITABI = registerSimple("1829_guc_kitabi");
    public static final Item MOR_XP_SISESI = registerPurpleXpBottle();
    public static final Item COMBINED_POWER = registerCombined();
    private static final Map<PowerItem.Power, Item> EXTRA_ITEMS = new EnumMap<>(PowerItem.Power.class);

    private static Item register(String name, PowerItem.Power power) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id, new PowerItem(new Item.Settings().registryKey(key), power));
    }

    private static Item registerPurpleXpBottle() {
        Identifier id = Identifier.of(MOD_ID, "mor_xp_sisesi");
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id, new PurpleXpBottleItem(new Item.Settings().registryKey(key).maxCount(16)));
    }

    private static Item registerCombined() {
        Identifier id = Identifier.of(MOD_ID, "combined_power");
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id, new CombinedPowerItem(new Item.Settings().registryKey(key).maxCount(1)));
    }

    private static Item registerSimple(String name) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id, new Item(new Item.Settings().registryKey(key)));
    }

    @Override
    public void onInitialize() {
        for (PowerItem.Power power : PowerItem.Power.values()) {
            if (power.ordinal() >= 31) EXTRA_ITEMS.put(power, register(power.name().toLowerCase(Locale.ROOT), power));
        }
        FabricDefaultAttributeRegistry.register(COPY_CLONE_TYPE, CopyCloneEntity.createAttributes());
        PowerCompanions.register();
        PurpleExperienceCommands.register();
        V04PowerAbilities.register();
        RegistryKey<ItemGroup> groupKey = RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of(MOD_ID, "guc_tab"));
        Registry.register(Registries.ITEM_GROUP, groupKey,
                FabricItemGroup.builder()
                        .icon(() -> GUC_KITABI.getDefaultStack())
                        .displayName(Text.literal("1829 Güçleri V0.4.5"))
                        .entries((context, entries) -> {
                            entries.add(GUC_KITABI);
                            entries.add(MOR_XP_SISESI);
                            entries.add(KAYBOLUS);
                            entries.add(GLITCH_KUPU);
                            entries.add(KOPYA_KLON);
                            entries.add(FREE_LESS);
                            entries.add(HEAS_YILDIRIM_HALKASI);
                            entries.add(FAZ_KONTROLU);
                            entries.add(SHOCKWAVE);
                            entries.add(VOID_BARRIER);
                            entries.add(REALITY_SWAP);
                            entries.add(GLITCH_SHIFT);
                            entries.add(PIXEL_COLLAPSE);
                            entries.add(RIFT_WALK);
                            entries.add(GRAVITY_WELL);
                            entries.add(ZIHIN_KIRILMASI);
                            entries.add(MOR_TEKILLIK);
                            entries.add(VERI_SICRAMASI);
                            entries.add(KOD_PATLAMASI);
                            entries.add(TERS_AKIS);
                            entries.add(GLITCH_KAPANI);
                            entries.add(KOD_YAGMURU);
                            entries.add(BOYUT_CENGELI);
                            entries.add(KUTLE_SIFIRLAMA);
                            entries.add(HAYALET_ADIM);
                            entries.add(VERI_PATLAMASI);
                            entries.add(CATLAK_ZIRH);
                            entries.add(YANKI_ZINCIRI);
                            entries.add(BOSLUK_DALGASI);
                            entries.add(PIKSEL_FIRTINASI);
                            entries.add(GERCEKLIK_CIVISI);
                            entries.add(FAZ_KAFESI);
                            entries.add(SILINME_ALANI);
                            EXTRA_ITEMS.values().forEach(entries::add);
                        }).build());
    }
}