package com.bilgicom.gucleri.mixin;

import com.bilgicom.gucleri.mixin.PurpleExperienceAccess;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerPurpleExperienceMixin implements PurpleExperienceAccess {
    @Unique private int gucleri$purpleXpTenths;

    @Override public int gucleri$getPurpleXpTenths() { return gucleri$purpleXpTenths; }
    @Override public void gucleri$setPurpleXpTenths(int value) { gucleri$purpleXpTenths = Math.max(0, value); }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void gucleri$savePurpleXp(NbtCompound nbt, CallbackInfo ci) {
        nbt.putInt("GucleriPurpleXpTenths", gucleri$purpleXpTenths);
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void gucleri$loadPurpleXp(NbtCompound nbt, CallbackInfo ci) {
        gucleri$purpleXpTenths = Math.max(0, nbt.getInt("GucleriPurpleXpTenths"));
    }
}
