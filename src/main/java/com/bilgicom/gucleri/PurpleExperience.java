package com.bilgicom.gucleri;

import com.bilgicom.gucleri.mixin.PurpleExperienceAccess;
import net.minecraft.entity.player.PlayerEntity;

public final class PurpleExperience {
    public static final int BAR_CAPACITY = 100;
    private PurpleExperience() {}

    private static PurpleExperienceAccess access(PlayerEntity player) {
        return (PurpleExperienceAccess) player;
    }

    private static int readTenths(PlayerEntity player) {
        return access(player).gucleri$getPurpleXpTenths();
    }

    private static void writeTenths(PlayerEntity player, int value) {
        access(player).gucleri$setPurpleXpTenths(value);
    }

    public static int get(PlayerEntity player) {
        return readTenths(player) / 10;
    }

    public static int getProgressTenths(PlayerEntity player) {
        return readTenths(player) % (BAR_CAPACITY * 10);
    }

    public static boolean has(PlayerEntity player, int amount) {
        return amount >= 0 && get(player) >= amount;
    }

    public static boolean spend(PlayerEntity player, int amount) {
        if (amount < 0 || !has(player, amount)) return false;
        writeTenths(player, readTenths(player) - amount * 10);
        return true;
    }

    public static void addFromVanillaOrb(PlayerEntity player, int vanillaXp) {
        if (vanillaXp > 0) writeTenths(player, readTenths(player) + vanillaXp);
    }
}
