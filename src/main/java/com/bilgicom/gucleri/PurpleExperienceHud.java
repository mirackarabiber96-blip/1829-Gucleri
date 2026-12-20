package com.bilgicom.gucleri;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;

public final class PurpleExperienceHud {
    private PurpleExperienceHud() {}

    public static void register() {
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> render(drawContext));
    }

    private static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null || client.options.hudHidden) return;

        int center = client.getWindow().getScaledWidth() / 2;
        // Vanilla XP çubuğunun hemen üstünde, onunla aynı genişlik ve merkezde.
        int y = client.getWindow().getScaledHeight() - 51;
        int width = 182;
        int x = center - width / 2;
        int progress = PurpleExperience.getProgressTenths(player);
        int fill = progress <= 0 ? 0 : Math.max(1, Math.min(width, progress * width / (PurpleExperience.BAR_CAPACITY * 10)));

        context.fill(x, y, x + width, y + 5, 0xC0000000);
        context.fill(x, y, x + fill, y + 5, 0xFF8B35D6);
        String label = "Mor XP: " + PurpleExperience.getDisplay(player) + " XP";
        context.drawText(client.textRenderer, label, center - client.textRenderer.getWidth(label) / 2,
                y - 11, 0xFFD79BFF, true);
    }
}