package com.bilgicom.gucleri;

import net.minecraft.entity.player.PlayerEntity;

public final class PurpleExperience {
    private PurpleExperience() {}

    private static PurpleExperienceAccess access(PlayerEntity player) {
        return (PurpleExperienceAccess) player;
    }

    private static int readTenths(PlayerEntity player) {
        return access(player).gucleri$getPurpleXpTenths();
    }

    private static void writeTenths(PlayerEntity player, int value) {
        access(player).gucleri$setPurpleXpTenths(Math.max(0, value));
    }

    // The number shown is the number of complete purple XP points.
    public static int get(PlayerEntity player) {
        return readTenths(player) / 10;
    }

    // Ten cells represent the next whole purple XP point.
    public static int getProgressTenths(PlayerEntity player) {
        return readTenths(player) % 10;
    }

    public static boolean has(PlayerEntity player, int amount) {
        return amount >= 0 && readTenths(player) >= (long) amount * 10L;
    }

    public static boolean spend(PlayerEntity player, int amount) {
        if (amount < 0 || !has(player, amount)) return false;
        writeTenths(player, readTenths(player) - amount * 10);
        return true;
    }

    public static void add(PlayerEntity player, int amount) {
        if (amount > 0) writeTenths(player, (int)Math.min(Integer.MAX_VALUE, (long)readTenths(player) + (long)amount * 10L));
    }

    public static void addTenths(PlayerEntity player, int tenths) {
        if (tenths > 0) writeTenths(player, (int)Math.min(Integer.MAX_VALUE, (long)readTenths(player) + tenths));
    }

    public static void remove(PlayerEntity player, int amount) {
        if (amount > 0) writeTenths(player, Math.max(0, readTenths(player) - amount * 10));
    }

    // Vanilla XP remains unchanged; half of each collected orb is added to purple XP.
    public static void addFromVanillaOrb(PlayerEntity player, int vanillaXp) {
        if (vanillaXp > 0) addTenths(player, vanillaXp * 5);
    }
}