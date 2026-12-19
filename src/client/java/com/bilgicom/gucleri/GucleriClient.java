package com.bilgicom.gucleri;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;

public final class GucleriClient implements ClientModInitializer {
    private static float anchorYaw;
    private static float anchorPitch;
    private static boolean anchorCaptured;

    @Override
    public void onInitializeClient() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient && player.getStackInHand(hand).isOf(GucleriMod.GUC_KITABI)) {
                MinecraftClient.getInstance().setScreen(new PowerBookScreen());
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                anchorCaptured = false;
                return;
            }
            var effect = client.player.getStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS);
            boolean anchored = effect != null && effect.getAmplifier() == 200;
            if (anchored) {
                if (!anchorCaptured) {
                    anchorYaw = client.player.getYaw();
                    anchorPitch = client.player.getPitch();
                    anchorCaptured = true;
                }
                client.player.setYaw(anchorYaw);
                client.player.setPitch(anchorPitch);
                client.player.setHeadYaw(anchorYaw);
                client.player.setBodyYaw(anchorYaw);
                client.player.setVelocity(0, 0, 0);
            } else {
                anchorCaptured = false;
            }
        });
    }
}
