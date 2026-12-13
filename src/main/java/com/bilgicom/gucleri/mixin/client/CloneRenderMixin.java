package com.bilgicom.gucleri.mixin.client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class CloneRenderMixin {
    private static boolean is1829Clone(LivingEntityRenderState state) {
        return state.customName != null
                && state.customName.getString().equals("Kopya Klon");
    }

    @Inject(method = "getRenderLayer", at = @At("HEAD"), cancellable = true)
    private void gucleri$translucentPurpleLayer(LivingEntityRenderState state,
            boolean showBody, boolean translucent, boolean showOutline,
            CallbackInfoReturnable<RenderLayer> cir) {
        if (is1829Clone(state) && showBody) {
            cir.setReturnValue(RenderLayer.getEntityTranslucent(
                    Identifier.of("minecraft", "textures/entity/zombie/zombie.png")));
        }
    }

    @Inject(method = "getMixColor", at = @At("HEAD"), cancellable = true)
    private void gucleri$purpleTint(LivingEntityRenderState state,
            CallbackInfoReturnable<Integer> cir) {
        if (is1829Clone(state)) {
            cir.setReturnValue(0xA07035D8);
        }
    }
}
