package com.bilgicom.gucleri;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.minecraft.nbt.NbtCompound;

public final class CombinedPowerItem extends Item {
    public CombinedPowerItem(Settings settings) { super(settings); }

    public static final String FIRST = "PowerA";
    public static final String SECOND = "PowerB";

    public static boolean isCombined(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof CombinedPowerItem;
    }

    public static PowerItem.Power getPower(ItemStack stack, String key) {
        if (!isCombined(stack)) return null;
        NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
        if (!nbt.contains(key)) return null;
        try { return PowerItem.Power.valueOf(nbt.getString(key)); }
        catch (IllegalArgumentException ex) { return null; }
    }

    public static int cost(PowerItem.Power a, PowerItem.Power b) {
        return 10 + (a.cooldown + b.cooldown + 99) / 100;
    }

    public static boolean compatible(PowerItem.Power a, PowerItem.Power b) {
        if (a == null || b == null || a == b) return false;
        return SAFE.contains(a) && SAFE.contains(b);
    }

    private static final java.util.Set<PowerItem.Power> SAFE = java.util.EnumSet.of(
            PowerItem.Power.KAYBOLUS, PowerItem.Power.GLITCH_KUPU,
            PowerItem.Power.FREE_LESS, PowerItem.Power.HEAS_YILDIRIM_HALKASI,
            PowerItem.Power.FAZ_KONTROLU, PowerItem.Power.SHOCKWAVE,
            PowerItem.Power.VOID_BARRIER, PowerItem.Power.REALITY_SWAP,
            PowerItem.Power.GLITCH_SHIFT, PowerItem.Power.PIXEL_COLLAPSE,
            PowerItem.Power.RIFT_WALK, PowerItem.Power.GRAVITY_WELL,
            PowerItem.Power.ZIHIN_KIRILMASI, PowerItem.Power.VERI_SICRAMASI,
            PowerItem.Power.KOD_PATLAMASI, PowerItem.Power.TERS_AKIS,
            PowerItem.Power.GLITCH_KAPANI, PowerItem.Power.BOYUT_CENGELI,
            PowerItem.Power.KUTLE_SIFIRLAMA, PowerItem.Power.HAYALET_ADIM,
            PowerItem.Power.VERI_PATLAMASI, PowerItem.Power.CATLAK_ZIRH,
            PowerItem.Power.YANKI_ZINCIRI, PowerItem.Power.BOSLUK_DALGASI,
            PowerItem.Power.GERCEKLIK_CIVISI, PowerItem.Power.FAZ_KAFESI,
            PowerItem.Power.VERI_TARAMASI, PowerItem.Power.PIKSEL_HASADI,
            PowerItem.Power.MOR_YAKALAYICI, PowerItem.Power.YANKI_KESICI,
            PowerItem.Power.YANKI_KAYDI, PowerItem.Power.MOR_AYNA,
            PowerItem.Power.KOD_ARINDIRMA, PowerItem.Power.FAZ_GORUSU,
            PowerItem.Power.BOYUT_DIKISI, PowerItem.Power.VERI_CEKIMI,
            PowerItem.Power.HATA_SILGECI, PowerItem.Power.RUH_HIRSIZI
    );

    public static ItemStack create(PowerItem.Power a, PowerItem.Power b) {
        ItemStack stack = new ItemStack(GucleriMod.COMBINED_POWER);
        NbtCompound data = new NbtCompound();
        data.putString(FIRST, a.name());
        data.putString(SECOND, b.name());
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(data));
        stack.set(DataComponentTypes.CUSTOM_NAME,
                Text.literal("§d" + displayName(a) + " + " + displayName(b)));
        return stack;
    }

    private static String displayName(PowerItem.Power power) {
        return power.name().toLowerCase(java.util.Locale.ROOT).replace('_', ' ');
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return ActionResult.SUCCESS;
        PowerItem.Power a = getPower(stack, FIRST);
        PowerItem.Power b = getPower(stack, SECOND);
        if (!compatible(a, b)) {
            user.sendMessage(Text.literal("§cBu birleşik güç verisi geçersiz."), true);
            return ActionResult.FAIL;
        }
        PowerItem executor = (PowerItem) GucleriMod.KAYBOLUS;
        boolean firstUsed = executor.activateAbility(world, user, a);
        boolean secondUsed = firstUsed && executor.activateAbility(world, user, b);
        if (firstUsed || secondUsed) {
            int cooldown = Math.max(a.cooldown, b.cooldown) + Math.min(a.cooldown, b.cooldown) / 2;
            user.getItemCooldownManager().set(stack, cooldown);
        }
        return ActionResult.SUCCESS;
    }
}
