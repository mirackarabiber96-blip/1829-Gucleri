package com.bilgicom.gucleri;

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
        access(player).gucleri$setPurpleXpTenths(Math.max(0, value));
    }

    public static int get(PlayerEntity player) {
        return readTenths(player) / 10;
    }

    public static String getDisplay(PlayerEntity player) {
        int tenths = readTenths(player);
        return tenths % 10 == 0 ? Integer.toString(tenths / 10) : (tenths / 10) + ".5";
    }

    public static int getProgressTenths(PlayerEntity player) {
        return Math.min(readTenths(player), BAR_CAPACITY * 10);
    }

    public static boolean has(PlayerEntity player, int amount) {
        return amount >= 0 && get(player) >= amount;
    }

    public static boolean spend(PlayerEntity player, int amount) {
        if (amount < 0 || !has(player, amount)) return false;
        writeTenths(player, readTenths(player) - amount * 10);
        return true;
    }

    public static void add(PlayerEntity player, int amount) {
        if (amount > 0) writeTenths(player, (int)Math.min(Integer.MAX_VALUE, (long)readTenths(player) + (long)amount * 10L));
    }

    public static void remove(PlayerEntity player, int amount) {
        if (amount > 0) writeTenths(player, Math.max(0, readTenths(player) - amount * 10));
    }

    // Normal XP kazanımı aynen kalır; kazanılan miktarın yarısı mor XP'ye eklenir.
    // Ondalık yarımları kaybetmemek için XP'nin onda biri hassasiyetinde saklanır.
    public static void addFromVanillaOrb(PlayerEntity player, int vanillaXp) {
        if (vanillaXp > 0) writeTenths(player, (int)Math.min(Integer.MAX_VALUE, (long)readTenths(player) + (long)vanillaXp * 5L));
    }
}