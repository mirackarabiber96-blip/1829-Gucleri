package com.bilgicom.gucleri;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;

public final class GucleriClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(CopyCloneEntity.MODEL_LAYER, CopyCloneEntity.Model::getTexturedModelData);
        EntityRendererRegistry.register(GucleriMod.COPY_CLONE_TYPE, CopyCloneEntity.Renderer::new);
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient && player.getStackInHand(hand).isOf(GucleriMod.GUC_KITABI)) {
                MinecraftClient.getInstance().setScreen(new PowerBookScreen());
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
}
