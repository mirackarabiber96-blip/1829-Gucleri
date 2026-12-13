package com.bilgicom.gucleri;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.TypeFilter;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PowerCompanions {
    private static final String CUBE_TAG = "1829_glitch_cube";
    private static final String CLONE_TAG = "1829_copy_clone";
    private static final Map<UUID, Integer> LIFETIMES = new HashMap<>();

    private PowerCompanions() {}

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(PowerCompanions::tick);
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient || hand != Hand.MAIN_HAND || !(entity instanceof LivingEntity target)) {
                return ActionResult.PASS;
            }
            if (!player.getStackInHand(hand).isOf(GucleriMod.GLITCH_KUPU)) return ActionResult.PASS;
            var cubes = world.getEntitiesByClass(FallingBlockEntity.class,
                    player.getBoundingBox().expand(24), e -> e.getCommandTags().contains(CUBE_TAG)
                            && e.getCommandTags().contains("owner:" + player.getUuid()));
            if (cubes.isEmpty()) return ActionResult.PASS;
            FallingBlockEntity cube = cubes.get(0);
            cube.getCommandTags().stream().filter(t -> t.startsWith("target:")).toList().forEach(cube::removeCommandTag);
            cube.addCommandTag("target:" + target.getUuid());
            player.sendMessage(Text.literal("§dGlitch Küpü yeni hedefini seçti!"), true);
            return ActionResult.SUCCESS;
        });
    }

    public static boolean summonCube(World world, PlayerEntity owner) {
        if (world.isClient || !(world instanceof ServerWorld serverWorld)) return false;
        var target = nearestTarget(serverWorld, owner, 18.0);
        if (target == null) return false;
        var cube = FallingBlockEntity.spawnFromBlock(serverWorld, owner.getBlockPos().up(2),
                Blocks.PURPLE_CONCRETE.getDefaultState());
        cube.setNoGravity(true);
        cube.setVelocity(0, 0, 0);
        cube.addCommandTag(CUBE_TAG);
        cube.addCommandTag("owner:" + owner.getUuid());
        cube.addCommandTag("target:" + target.getUuid());
        LIFETIMES.put(cube.getUuid(), 300);
        return true;
    }

    public static boolean summonClone(World world, PlayerEntity owner) {
        if (world.isClient || !(world instanceof ServerWorld serverWorld)) return false;
        ZombieEntity clone = new ZombieEntity(serverWorld);
        clone.refreshPositionAndAngles(owner.getX() + 1.2, owner.getY(), owner.getZ() + 0.5, owner.getYaw(), 0);
        clone.setBaby(false);
        clone.setCustomName(Text.literal("§dKopya Klon"));
        clone.setCustomNameVisible(false);
        clone.setPersistent();
        clone.setCanPickUpLoot(false);
        clone.setGlowing(false);
        clone.addCommandTag(CLONE_TAG);
        clone.addCommandTag("owner:" + owner.getUuid());
        clone.setGlowing(true);
        if (!serverWorld.spawnEntity(clone)) return false;
        LIFETIMES.put(clone.getUuid(), 300);
        owner.sendMessage(Text.literal("§dselam, ben senin kopya klonunun, seni korumaya hazırım."), false);
        return true;
    }

    private static void tick(ServerWorld world) {
        for (FallingBlockEntity cube : world.getEntitiesByType(
                TypeFilter.instanceOf(FallingBlockEntity.class),
                e -> e.getCommandTags().contains(CUBE_TAG))) {
            tickCube(world, cube);
        }
        for (ZombieEntity clone : world.getEntitiesByType(
                TypeFilter.instanceOf(ZombieEntity.class),
                e -> e.getCommandTags().contains(CLONE_TAG))) {
            tickClone(world, clone);
        }
    }

    private static void tickCube(ServerWorld world, FallingBlockEntity cube) {
        if (!alive(cube)) return;
        PlayerEntity owner = owner(world, cube);
        if (owner == null || !owner.isAlive()) { cube.discard(); LIFETIMES.remove(cube.getUuid()); return; }
        LivingEntity target = taggedTarget(world, cube);
        if (target == null || !target.isAlive()) target = nearestTarget(world, owner, 24.0);
        if (target == null) { cube.discard(); LIFETIMES.remove(cube.getUuid()); return; }
        if (!cube.getCommandTags().contains("target:" + target.getUuid())) {
            cube.getCommandTags().stream().filter(t -> t.startsWith("target:")).toList().forEach(cube::removeCommandTag);
            cube.addCommandTag("target:" + target.getUuid());
        }
        Vec3d delta = target.getBoundingBox().getCenter().subtract(cube.getPos());
        double distance = delta.length();
        if (distance < 1.15) {
            target.damage(world.getDamageSources().magic(), 9.0F);
            target.addVelocity(0, 0.32, 0);
            world.spawnParticles(ParticleTypes.PORTAL, cube.getX(), cube.getY() + 0.35, cube.getZ(),
                    32, 0.55, 0.55, 0.55, 0.18);
            world.playSound(null, cube.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                    SoundCategory.PLAYERS, 1.4F, 0.65F);
            cube.discard();
            LIFETIMES.remove(cube.getUuid());
            return;
        }
        Vec3d velocity = delta.normalize().multiply(0.38);
        cube.setVelocity(velocity);
        if (world.getTime() % 3 == 0) {
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL, cube.getX(), cube.getY() + 0.35, cube.getZ(),
                    2, 0.12, 0.12, 0.12, 0.02);
        }
        if (cube.horizontalCollision || cube.verticalCollision) {
            cube.setVelocity(velocity.x * 0.7, velocity.y * 0.7, velocity.z * 0.7);
        }
        if (!countdown(cube)) cube.discard();
    }

    private static void tickClone(ServerWorld world, ZombieEntity clone) {
        if (!alive(clone)) return;
        PlayerEntity owner = owner(world, clone);
        if (owner == null || !owner.isAlive()) { clone.discard(); LIFETIMES.remove(clone.getUuid()); return; }
        LivingEntity target = owner.getAttacking();
        if (target == null || !target.isAlive()) target = owner.getAttacker();
        if (target != null && target.isAlive() && target != owner) {
            clone.setTarget(target);
            clone.getNavigation().startMovingTo(target, 1.25);
        } else {
            clone.setTarget(null);
            if (clone.squaredDistanceTo(owner) > 4.0) clone.getNavigation().startMovingTo(owner, 1.15);
        }
        if (world.getTime() % 5 == 0) {
            world.spawnParticles(ParticleTypes.WITCH, clone.getX(), clone.getY() + 0.9, clone.getZ(),
                    2, 0.28, 0.55, 0.28, 0.01);
            world.spawnParticles(ParticleTypes.END_ROD, clone.getX(), clone.getY() + 1.0, clone.getZ(),
                    1, 0.22, 0.48, 0.22, 0.005);
        }
        if (!countdown(clone)) {
            world.spawnParticles(ParticleTypes.PORTAL, clone.getX(), clone.getY() + 0.9, clone.getZ(),
                    28, 0.35, 0.8, 0.35, 0.08);
            world.playSound(null, clone.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                    SoundCategory.PLAYERS, 0.8F, 1.35F);
            clone.discard();
        }
    }

    private static boolean countdown(Entity entity) {
        int left = LIFETIMES.getOrDefault(entity.getUuid(), 300) - 1;
        if (left <= 0) { LIFETIMES.remove(entity.getUuid()); return false; }
        LIFETIMES.put(entity.getUuid(), left);
        return true;
    }

    private static boolean alive(Entity entity) {
        return LIFETIMES.containsKey(entity.getUuid());
    }

    private static PlayerEntity owner(ServerWorld world, Entity entity) {
        for (String tag : entity.getCommandTags()) {
            if (tag.startsWith("owner:")) {
                try {
                    UUID id = UUID.fromString(tag.substring(6));
                    return world.getPlayerByUuid(id);
                } catch (IllegalArgumentException ignored) { return null; }
            }
        }
        return null;
    }

    private static LivingEntity taggedTarget(ServerWorld world, Entity entity) {
        for (String tag : entity.getCommandTags()) {
            if (tag.startsWith("target:")) {
                try {
                    Entity found = world.getEntity(UUID.fromString(tag.substring(7)));
                    if (found instanceof LivingEntity living) return living;
                } catch (IllegalArgumentException ignored) { return null; }
            }
        }
        return null;
    }

    private static LivingEntity nearestTarget(ServerWorld world, PlayerEntity owner, double range) {
        return world.getEntitiesByClass(LivingEntity.class, owner.getBoundingBox().expand(range),
                e -> e != owner && e.isAlive() && !e.isTeammate(owner))
                .stream().min((a, b) -> Double.compare(owner.squaredDistanceTo(a), owner.squaredDistanceTo(b)))
                .orElse(null);
    }
}
