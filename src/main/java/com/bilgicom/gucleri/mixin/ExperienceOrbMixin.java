package com.bilgicom.gucleri.mixin;

import com.bilgicom.gucleri.PurpleExperience;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrbEntity.class)
public abstract class ExperienceOrbMixin {
    @Inject(method = "onPlayerCollision", at = @At("HEAD"))
    private void gucleri$collectPurpleExperience(PlayerEntity player, CallbackInfo ci) {
        ExperienceOrbEntity orb = (ExperienceOrbEntity) (Object) this;
        if (!player.getWorld().isClient) {
            PurpleExperience.addFromVanillaOrb(player, orb.getExperienceAmount());
        }
    }
}
