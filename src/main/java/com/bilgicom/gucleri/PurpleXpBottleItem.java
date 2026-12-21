package com.bilgicom.gucleri;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public final class PurpleXpBottleItem extends Item {
    public PurpleXpBottleItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return ActionResult.SUCCESS;

        PurpleExperience.add(user, 5);
        if (!user.getAbilities().creativeMode) stack.decrement(1);
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ITEM_BOTTLE_EMPTY, SoundCategory.PLAYERS, 1.0F, 0.85F);
        user.sendMessage(Text.literal("§d+5.0 Mor XP"), true);
        return ActionResult.SUCCESS;
    }
}