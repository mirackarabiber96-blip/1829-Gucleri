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
        // Ten distinct cells sit just above the red hearts.
        int y = client.getWindow().getScaledHeight() - 53;
        int cellWidth = 16;
        int cellHeight = 6;
        int gap = 2;
        int totalWidth = cellWidth * 10 + gap * 9;
        int x = center - totalWidth / 2;
        int progress = PurpleExperience.getProgressTenths(player);

        for (int i = 0; i < 10; i++) {
            int cellX = x + i * (cellWidth + gap);
            context.fill(cellX, y, cellX + cellWidth, y + cellHeight, 0xC0000000);
            if (i < progress) {
                context.fill(cellX + 1, y + 1, cellX + cellWidth - 1, y + cellHeight - 1, 0xFF9B42E8);
            }
        }

        String label = "Mor XP: " + PurpleExperience.get(player) + " XP";
        context.drawText(client.textRenderer, label, center - client.textRenderer.getWidth(label) / 2,
                y - 11, 0xFFD79BFF, true);
    }
}