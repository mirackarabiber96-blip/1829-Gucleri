package com.bilgicom.gucleri;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.player.PlayerEntity;

public final class PurpleExperience {
    private static final String TAG_PREFIX = "1829_purple_xp_tenths:";
    public static final int BAR_CAPACITY = 100;

    private PurpleExperience() {}

    private static int readTenths(PlayerEntity player) {
        for (String tag : player.getScoreboardTags()) {
            if (tag.startsWith(TAG_PREFIX)) {
                try { return Math.max(0, Integer.parseInt(tag.substring(TAG_PREFIX.length()))); }
                catch (NumberFormatException ignored) { return 0; }
            }
        }
        return 0;
    }

    private static void writeTenths(PlayerEntity player, int value) {
        Set<String> old = new HashSet<>();
        for (String tag : player.getScoreboardTags()) {
            if (tag.startsWith(TAG_PREFIX)) old.add(tag);
        }
        old.forEach(player::removeScoreboardTag);
        player.addScoreboardTag(TAG_PREFIX + Math.max(0, value));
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
        if (vanillaXp <= 0) return;
        // 10% of collected vanilla XP; tenths preserve fractional progress.
        writeTenths(player, readTenths(player) + vanillaXp);
    }
}
