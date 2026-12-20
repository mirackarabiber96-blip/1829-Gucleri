package com.bilgicom.gucleri.mixin;

import com.bilgicom.gucleri.CombinedPowerItem;
import com.bilgicom.gucleri.PowerItem;
import com.bilgicom.gucleri.PurpleExperience;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ForgingScreenHandler;
import net.minecraft.screen.Property;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AnvilScreenHandler.class)
public abstract class AnvilPowerMixin {
    @Shadow @Final private Property levelCost;
    @Shadow @Final protected PlayerEntity player;

    private ForgingScreenHandlerAccessor gucleri$access() {
        return (ForgingScreenHandlerAccessor) this;
    }

    @Inject(method = "updateResult", at = @At("HEAD"), cancellable = true)
    private void gucleri$combinePowers(CallbackInfo ci) {
        Inventory input = gucleri$access().gucleri$getInput();
        ItemStack first = input.getStack(0);
        ItemStack second = input.getStack(1);
        if (CombinedPowerItem.isCombined(first) || CombinedPowerItem.isCombined(second)) {
            gucleri$access().gucleri$getOutput().setStack(0, ItemStack.EMPTY);
            levelCost.set(0);
            ci.cancel();
            return;
        }
        if (!(first.getItem() instanceof PowerItem firstItem)
                || !(second.getItem() instanceof PowerItem secondItem)) return;

        CraftingResultInventory output = gucleri$access().gucleri$getOutput();
        PowerItem.Power a = firstItem.getPower();
        PowerItem.Power b = secondItem.getPower();
        if (first.getCount() != 1 || second.getCount() != 1
                || !CombinedPowerItem.compatible(a, b)) {
            output.setStack(0, ItemStack.EMPTY);
            levelCost.set(0);
            player.sendMessage(
                    Text.literal("§cBu iki güç birleştirilemez: uyumsuz veya performans riski taşıyor."), true);
            ci.cancel();
            return;
        }
        output.setStack(0, CombinedPowerItem.create(a, b));
        levelCost.set(0);
        ci.cancel();
    }

    @Inject(method = "canTakeOutput", at = @At("HEAD"), cancellable = true)
    private void gucleri$checkPurpleXp(PlayerEntity player, boolean present,
            CallbackInfoReturnable<Boolean> cir) {
        ItemStack result = gucleri$access().gucleri$getOutput().getStack(0);
        if (CombinedPowerItem.isCombined(result)) {
            PowerItem.Power a = CombinedPowerItem.getPower(result, CombinedPowerItem.FIRST);
            PowerItem.Power b = CombinedPowerItem.getPower(result, CombinedPowerItem.SECOND);
            cir.setReturnValue(CombinedPowerItem.compatible(a, b)
                    && PurpleExperience.has(player, CombinedPowerItem.cost(a, b)));
        }
    }

    @Inject(method = "onTakeOutput", at = @At("HEAD"))
    private void gucleri$chargePurpleXp(PlayerEntity player, ItemStack stack, CallbackInfo ci) {
        if (CombinedPowerItem.isCombined(stack)) {
            PowerItem.Power a = CombinedPowerItem.getPower(stack, CombinedPowerItem.FIRST);
            PowerItem.Power b = CombinedPowerItem.getPower(stack, CombinedPowerItem.SECOND);
            if (CombinedPowerItem.compatible(a, b)) {
                PurpleExperience.spend(player, CombinedPowerItem.cost(a, b));
            }
        }
    }
}
