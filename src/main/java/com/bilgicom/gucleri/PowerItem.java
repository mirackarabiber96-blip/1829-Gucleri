package com.bilgicom.gucleri;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public final class PowerItem extends Item {
    public enum Power {
        KAYBOLUS(200), GLITCH_KUPU(300), KOPYA_KLON(700),
        ZAMAN_ATILMASI(400), FREE_LESS(500), HEAS_YILDIRIM_HALKASI(600),
        AMETIST_KRISTAL_ASASI(240);

        final int cooldown;
        Power(int cooldown) { this.cooldown = cooldown; }
    }

    private final Power power;

    public PowerItem(Settings settings, Power power) {
        super(settings);
        this.power = power;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, net.minecraft.entity.player.PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack);
        boolean used = switch (power) {
            case KAYBOLUS -> vanish(world, user);
            case GLITCH_KUPU -> PowerCompanions.summonCube(world, user);
            case KOPYA_KLON -> PowerCompanions.summonClone(world, user);
            case ZAMAN_ATILMASI -> timeShift(world, user);
            case FREE_LESS -> freeLess(user);
            case HEAS_YILDIRIM_HALKASI -> lightningRing(world, user);
            case AMETIST_KRISTAL_ASASI -> amethyst(world, user);
        };
        if (used) user.getItemCooldownManager().set(this, power.cooldown);
        return TypedActionResult.success(stack);
    }

    private boolean vanish(World world, net.minecraft.entity.player.PlayerEntity user) {
        Random random = world.getRandom();
        for (int i = 0; i < 24; i++) {
            double x = user.getX() + random.nextInt(11) - 5;
            double z = user.getZ() + random.nextInt(11) - 5;
            int y = (int)Math.floor(user.getY()) + random.nextInt(7) - 3;
            BlockPos feet = BlockPos.ofFloored(x, y, z);
            BlockPos head = feet.up();
            if (world.getBlockState(feet).isAir() && world.getBlockState(head).isAir()
                    && world.getBlockState(feet.down()).isSolidBlock(world, feet.down())
                    && world.getBlockState(feet).getFluidState().isEmpty()) {
                user.requestTeleport(x + 0.5, y, z + 0.5);
                return true;
            }
        }
        return false;
    }

    private boolean glitch(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target = nearest(world, user, 8.0);
        if (target == null) return false;
        target.damage(world.getDamageSources().magic(), 8.0F);
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 2));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0));
        return true;
    }

    private boolean protect(net.minecraft.entity.player.PlayerEntity user) {
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 300, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 300, 2));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 1));
        return true;
    }

    private boolean timeShift(World world, net.minecraft.entity.player.PlayerEntity user) {
        int affected = 0;
        for (var entity : world.getOtherEntities(user, user.getBoundingBox().expand(10.0),
                e -> e instanceof LivingEntity living && living.isAlive())) {
            ((LivingEntity)entity).addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 160, 3));
            affected++;
        }
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 1));
        return affected > 0;
    }

    private boolean freeLess(net.minecraft.entity.player.PlayerEntity user) {
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 50, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 240, 0));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 240, 1));
        return true;
    }

    private boolean lightningRing(World world, net.minecraft.entity.player.PlayerEntity user) {
        int hit = 0;
        for (var entity : world.getOtherEntities(user, user.getBoundingBox().expand(6.0),
                e -> e instanceof LivingEntity living && living.isAlive())) {
            LivingEntity living = (LivingEntity)entity;
            living.damage(world.getDamageSources().lightningBolt(), 6.0F);
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 80, 0));
            hit++;
        }
        return hit > 0;
    }

    private boolean amethyst(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target = nearest(world, user, 12.0);
        if (target == null) return false;
        target.damage(world.getDamageSources().sonicBoom(), 10.0F);
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 1));
        return true;
    }

    private LivingEntity nearest(World world, net.minecraft.entity.player.PlayerEntity user, double range) {
        return world.getOtherEntities(user, user.getBoundingBox().expand(range),
                e -> e instanceof LivingEntity living && living.isAlive())
                .stream().filter(e -> e instanceof LivingEntity)
                .map(e -> (LivingEntity)e)
                .min((a, b) -> Double.compare(user.squaredDistanceTo(a), user.squaredDistanceTo(b)))
                .orElse(null);
    }
}
