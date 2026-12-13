package com.bilgicom.gucleri;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public final class PowerItem extends Item {
    public enum Power {
        KAYBOLUS(200), GLITCH_KUPU(300), KOPYA_KLON(700),
        ZAMAN_ATILMASI(400), FREE_LESS(500), HEAS_YILDIRIM_HALKASI(600),
        AMETIST_KRISTAL_ASASI(240), PHASE_DASH(300), SHOCKWAVE(400), VOID_BARRIER(600), SOLAR_FLARE(500), WIND_BURST(240), REALITY_SWAP(500), GLITCH_SHIFT(260), PIXEL_COLLAPSE(600), RIFT_WALK(420), GRAVITY_WELL(600);

        final int cooldown;
        Power(int cooldown) { this.cooldown = cooldown; }
    }

    private final Power power;

    public PowerItem(Settings settings, Power power) {
        super(settings);
        this.power = power;
    }

    @Override
    public ActionResult use(World world, net.minecraft.entity.player.PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return ActionResult.SUCCESS;
        boolean used = switch (power) {
            case KAYBOLUS -> vanish(world, user);
            case GLITCH_KUPU -> PowerCompanions.summonCube(world, user);
            case KOPYA_KLON -> PowerCompanions.summonClone(world, user);
            case ZAMAN_ATILMASI -> timeShift(world, user);
            case FREE_LESS -> glitchShift(world, user);
            case HEAS_YILDIRIM_HALKASI -> lightningRing(world, user);
            case AMETIST_KRISTAL_ASASI -> amethyst(world, user);
            case PHASE_DASH -> phaseDash(world, user);
            case SHOCKWAVE -> shockwave(world, user);
            case VOID_BARRIER -> voidBarrier(user);
            case SOLAR_FLARE -> solarFlare(world, user);
            case WIND_BURST -> riftWalk(world, user);
            case REALITY_SWAP -> realitySwap(world, user);
            case GLITCH_SHIFT -> dimensionalRift(world, user);
            case PIXEL_COLLAPSE -> pixelCollapse(world, user);
            case RIFT_WALK -> riftWalk(world, user);
            case GRAVITY_WELL -> gravityWell(world, user);
        };
        if (used) user.getItemCooldownManager().set(stack, power.cooldown);
        return ActionResult.SUCCESS;
    }

    private boolean vanish(World world, net.minecraft.entity.player.PlayerEntity user) {
        Random random = world.getRandom();
        for (int i = 0; i < 24; i++) {
            double x = user.getX() + random.nextInt(11) - 5;
            double z = user.getZ() + random.nextInt(11) - 5;
            int y = (int)Math.floor(user.getY()) + random.nextInt(7) - 3;
            BlockPos feet = BlockPos.ofFloored(x, y, z);
            BlockPos head = feet.up();
            if (y > world.getBottomY() && y + 1 < world.getTopY(Heightmap.Type.WORLD_SURFACE, feet.getX(), feet.getZ())
                    && world.getBlockState(feet).isAir() && world.getBlockState(head).isAir()
                    && world.getBlockState(feet.down()).isSolidBlock(world, feet.down())
                    && world.getBlockState(feet.down()).getFluidState().isEmpty()
                    && world.getBlockState(feet).getFluidState().isEmpty()
                    && world.getBlockState(head).getFluidState().isEmpty()) {
                user.requestTeleport(x + 0.5, y, z + 0.5);
                return true;
            }
        }
        return false;
    }

    private boolean glitch(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target = nearest(world, user, 8.0);
        if (target == null) return false;
        damage(world, target, world.getDamageSources().magic(), 8.0F);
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
            damage(world, living, world.getDamageSources().lightningBolt(), 6.0F);
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 80, 0));
            hit++;
        }
        return hit > 0;
    }

    private boolean amethyst(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target = nearest(world, user, 12.0);
        if (target == null) return false;
        damage(world, target, world.getDamageSources().sonicBoom(user), 10.0F);
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 1));
        return true;
    }


    private boolean phaseDash(World world, net.minecraft.entity.player.PlayerEntity user) {
        var direction = user.getRotationVector().normalize();
        for (int step = 6; step >= 1; step--) {
            double x = user.getX() + direction.x * step;
            double y = user.getY() + direction.y * step;
            double z = user.getZ() + direction.z * step;
            BlockPos feet = BlockPos.ofFloored(x, y, z);
            if (world.getBlockState(feet).isAir() && world.getBlockState(feet.up()).isAir()
                    && world.getBlockState(feet).getFluidState().isEmpty()) {
                user.requestTeleport(x, y, z);
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 50, 1));
                return true;
            }
        }
        return false;
    }

    private boolean shockwave(World world, net.minecraft.entity.player.PlayerEntity user) {
        int hits = 0;
        for (var entity : world.getOtherEntities(user, user.getBoundingBox().expand(5.0),
                e -> e instanceof LivingEntity living && living.isAlive())) {
            LivingEntity target = (LivingEntity) entity;
            var away = target.getPos().subtract(user.getPos()).normalize();
            damage(world, target, world.getDamageSources().playerAttack(user), 5.0F);
            target.addVelocity(away.x * 1.15, 0.45, away.z * 1.15);
            hits++;
        }
        return hits > 0;
    }

    private boolean voidBarrier(net.minecraft.entity.player.PlayerEntity user) {
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 240, 2));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 240, 3));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 240, 0));
        return true;
    }

    private boolean solarFlare(World world, net.minecraft.entity.player.PlayerEntity user) {
        int hits = 0;
        for (var entity : world.getOtherEntities(user, user.getBoundingBox().expand(7.0),
                e -> e instanceof LivingEntity living && living.isAlive())) {
            LivingEntity target = (LivingEntity) entity;
            damage(world, target, world.getDamageSources().magic(), 6.0F);
            target.setOnFireFor(4);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 50, 0));
            hits++;
        }
        return hits > 0;
    }

    private boolean windBurst(World world, net.minecraft.entity.player.PlayerEntity user) {
        user.addVelocity(user.getRotationVector().x * 1.4, 0.65, user.getRotationVector().z * 1.4);
        user.fallDistance = 0;
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 100, 0));
        return true;
    }


    private boolean realitySwap(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target = nearest(world, user, 16.0);
        if (target == null) return false;
        double px = user.getX(), py = user.getY(), pz = user.getZ();
        float playerYaw = user.getYaw(), playerPitch = user.getPitch();
        double tx = target.getX(), ty = target.getY(), tz = target.getZ();
        float targetYaw = target.getYaw(), targetPitch = target.getPitch();
        if (!world.getBlockState(BlockPos.ofFloored(tx, ty, tz)).isAir()
                || !world.getBlockState(BlockPos.ofFloored(tx, ty + 1, tz)).isAir()) return false;
        user.requestTeleport(tx, ty, tz);
        target.requestTeleport(px, py, pz);
        user.setYaw(targetYaw); user.setPitch(targetPitch);
        target.setYaw(playerYaw); target.setPitch(playerPitch);
        particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL, px, py + 1, pz, 35, .5, .8, .5, .08);
        particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL, tx, ty + 1, tz, 35, .5, .8, .5, .08);
        world.playSound(null, BlockPos.ofFloored(px, py, pz), net.minecraft.sound.SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                net.minecraft.sound.SoundCategory.PLAYERS, 1.2F, .65F);
        return true;
    }

    private boolean glitchShift(World world, net.minecraft.entity.player.PlayerEntity user) {
        Random random = world.getRandom();
        for (int attempt = 0; attempt < 40; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = 3 + random.nextDouble() * 9;
            double x = user.getX() + Math.cos(angle) * radius;
            double z = user.getZ() + Math.sin(angle) * radius;
            int y = BlockPos.ofFloored(user.getX(), user.getY(), user.getZ()).getY()
                    + random.nextInt(7) - 3;
            BlockPos feet = BlockPos.ofFloored(x, y, z);
            if (world.getBlockState(feet).isAir() && world.getBlockState(feet.up()).isAir()
                    && world.getBlockState(feet.down()).isSolidBlock(world, feet.down())
                    && world.getBlockState(feet).getFluidState().isEmpty()
                    && world.getBlockState(feet.down()).getFluidState().isEmpty()) {
                double oldX = user.getX(), oldY = user.getY(), oldZ = user.getZ();
                particles(world,net.minecraft.particle.ParticleTypes.PORTAL, oldX, oldY + .9, oldZ,
                        28, .35, .7, .35, .1);
                user.requestTeleport(x, y, z);
                particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL, x, y + .9, z,
                        36, .4, .8, .4, .12);
                world.playSound(null, feet, net.minecraft.sound.SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                        net.minecraft.sound.SoundCategory.PLAYERS, 1.0F, 1.4F);
                return true;
            }
        }
        return false;
    }

    private boolean pixelCollapse(World world, net.minecraft.entity.player.PlayerEntity user) {
        var targets = world.getOtherEntities(user, user.getBoundingBox().expand(9.0),
                e -> e instanceof LivingEntity living && living.isAlive());
        if (targets.isEmpty()) return false;
        int moved = 0;
        for (var entity : targets) {
            double angle = world.getRandom().nextDouble() * Math.PI * 2;
            double radius = 2.5 + world.getRandom().nextDouble() * 3.5;
            double x = user.getX() + Math.cos(angle) * radius;
            double z = user.getZ() + Math.sin(angle) * radius;
            int y = BlockPos.ofFloored(user.getX(), user.getY(), user.getZ()).getY();
            BlockPos feet = BlockPos.ofFloored(x, y, z);
            if (world.getBlockState(feet).isAir() && world.getBlockState(feet.up()).isAir()
                    && world.getBlockState(feet.down()).isSolidBlock(world, feet.down())) {
                particles(world,net.minecraft.particle.ParticleTypes.PORTAL,
                        entity.getX(), entity.getY() + .8, entity.getZ(), 16, .3, .5, .3, .08);
                entity.requestTeleport(x, y, z);
                damage(world, entity, world.getDamageSources().magic(), 4.0F);
                moved++;
            }
        }
        world.playSound(null, user.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_RESPAWN_ANCHOR_CHARGE,
                net.minecraft.sound.SoundCategory.PLAYERS, 1.1F, .7F);
        return moved > 0;
    }

    private boolean riftWalk(World world, net.minecraft.entity.player.PlayerEntity user) {
        var direction = user.getRotationVector().normalize();
        double distance = 0;
        for (double step = 1; step <= 12; step += .5) {
            double x = user.getX() + direction.x * step;
            double y = user.getY() + direction.y * step;
            double z = user.getZ() + direction.z * step;
            BlockPos feet = BlockPos.ofFloored(x, y, z);
            if (!world.getBlockState(feet).isAir() || !world.getBlockState(feet.up()).isAir()
                    || !world.getBlockState(feet).getFluidState().isEmpty()) break;
            distance = step;
        }
        if (distance < 2) return false;
        double x = user.getX() + direction.x * distance;
        double y = user.getY() + direction.y * distance;
        double z = user.getZ() + direction.z * distance;
        particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                user.getX(), user.getY() + .9, user.getZ(), 40, .35, .7, .35, .08);
        user.requestTeleport(x, y, z);
        particles(world,net.minecraft.particle.ParticleTypes.PORTAL, x, y + .9, z,
                40, .35, .7, .35, .08);
        world.playSound(null, BlockPos.ofFloored(x, y, z), net.minecraft.sound.SoundEvents.BLOCK_END_PORTAL_SPAWN,
                net.minecraft.sound.SoundCategory.PLAYERS, .8F, 1.2F);
        return true;
    }


    private boolean dimensionalRift(World world, net.minecraft.entity.player.PlayerEntity user) {
        int affected = 0;
        double radius = 6.0;
        for (var entity : world.getOtherEntities(user, user.getBoundingBox().expand(radius),
                e -> e instanceof LivingEntity living && living.isAlive())) {
            LivingEntity target = (LivingEntity) entity;
            damage(world, target, world.getDamageSources().magic(), 7.0F);
            target.addVelocity(0, 0.9, 0);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 1));
            particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                    target.getX(), target.getY() + 0.8, target.getZ(), 24, 0.35, 0.7, 0.35, 0.12);
            affected++;
        }
        particles(world, net.minecraft.particle.ParticleTypes.PORTAL,
                user.getX(), user.getY() + 1.0, user.getZ(), 70, 1.2, 1.0, 1.2, 0.2);
        world.playSound(null, user.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_END_PORTAL_SPAWN,
                net.minecraft.sound.SoundCategory.PLAYERS, 1.2F, 0.75F);
        return true;
    }

    private boolean gravityWell(World world, net.minecraft.entity.player.PlayerEntity user) {
        int hits = 0;
        for (var entity : world.getOtherEntities(user, user.getBoundingBox().expand(8.0),
                e -> e instanceof LivingEntity living && living.isAlive())) {
            LivingEntity target = (LivingEntity) entity;
            var pull = user.getPos().subtract(target.getPos()).normalize();
            target.addVelocity(pull.x * 0.85, 0.18, pull.z * 0.85);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 2));
            hits++;
        }
        return hits > 0;
    }


    private void damage(World world, net.minecraft.entity.Entity target, net.minecraft.entity.damage.DamageSource source, float amount) {
        if (world instanceof ServerWorld serverWorld) target.damage(serverWorld, source, amount);
    }

    private void particles(World world, net.minecraft.particle.SimpleParticleType particle,
                           double x, double y, double z, int count,
                           double spreadX, double spreadY, double spreadZ, double speed) {
        if (world instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(particle, x, y, z, count, spreadX, spreadY, spreadZ, speed);
        }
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
