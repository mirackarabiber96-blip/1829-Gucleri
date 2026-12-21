package com.bilgicom.gucleri;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Direction;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.registry.RegistryKey;

import java.util.*;

public final class PowerCompanions {
    private static final String CUBE_TAG="1829_glitch_cube";
    private static final String CLONE_TAG="1829_copy_clone";
    private static final String MINI_COPY_TAG="1829_mini_copy";
    private static final String MINI_COPY_OWNER_PREFIX="1829_mini_owner_";
    private static final String MINI_COPY_TARGET_PREFIX="1829_mini_target_";
    private static final String MINI_COPY_EXPIRES_PREFIX="1829_mini_expires_";
    private static final Map<UUID,Integer> LIFETIMES=new HashMap<>();
    private static final Map<UUID,Task> TASKS=new HashMap<>();
    private static final List<Barrier> BARRIERS=new ArrayList<>();
    private static final Map<UUID,LeapTask> LEAPS=new HashMap<>();
    private static final Map<UUID,Integer> PICKAXE_LIFETIMES=new HashMap<>();
    private static final Set<UUID> AREA_BREAK_GUARD=new HashSet<>();
    private record TemporaryMatterBlock(ServerWorld world, BlockState original, long dueTick) {}
    private static final Map<BlockPos,TemporaryMatterBlock> TEMP_MATTER_BLOCKS=new HashMap<>();
    private record LeapTask(Vec3d origin,int phase,int ticks) {}
    private record StairTask(ServerWorld world,int ticks,int step,List<SavedBlock> previous) {}
    private static final Map<UUID,StairTask> STAIRS=new HashMap<>();
    private record AnchorTask(Vec3d position,float yaw,float pitch,int ticks,boolean wasInvulnerable) {}
    private static final Map<UUID,AnchorTask> ANCHORS=new HashMap<>();
    private record DelayedTask(UUID target,long dueTick) {}
    private static final Map<UUID,DelayedTask> DELAYED=new HashMap<>();
    private record LagTrap(ServerWorld world,Vec3d center,int ticks) {}
    private static final Map<UUID,LagTrap> LAG_TRAPS=new HashMap<>();
    private static final Set<UUID> DAMAGE_CHAIN_ARMED=new HashSet<>();
    private static final Set<UUID> DAMAGE_CHAIN_GUARD=new HashSet<>();
    private record StolenItem(UUID target, ItemStack stack, Hand hand, BlockPos returnPos, long dueTick, RegistryKey<World> dimension) {}
    private static final Map<UUID,StolenItem> STOLEN_ITEMS=new HashMap<>();
    private record GlitchGate(ServerWorld world, List<SavedBlock> blocks, Vec3d center, int ticks, Set<UUID> touched, Vec3d destination) {}
    private static final Map<UUID,GlitchGate> GLITCH_GATES=new HashMap<>();
    private record PrisonTask(ServerWorld world, List<SavedBlock> blocks, BlockPos center, int ticks, UUID owner) {}
    private static final Map<UUID,PrisonTask> DATA_PRISONS=new HashMap<>();
    private record SystemCrashTask(ServerWorld world,long until) {}
    private static final Map<UUID,SystemCrashTask> SYSTEM_CRASH_UNTIL=new HashMap<>();
    private record RealityGlitchTask(ServerWorld world, UUID owner, int ticks, boolean falling) {}
    private static final Map<UUID,RealityGlitchTask> REALITY_GLITCHES=new HashMap<>();
    private record PuppetTask(ServerWorld world,UUID owner,UUID target,Vec3d ownerPos,int ticks) {}
    private static final Map<UUID,PuppetTask> PIXEL_PUPPETS=new HashMap<>();
    private record DimensionEchoTask(ServerWorld world, UUID owner, Vec3d center, int ticks) {}
    private record ReverseBurst(ServerWorld world, int ticks) {}
    private static final Map<UUID, ReverseBurst> REVERSE_BURSTS = new HashMap<>();
    private record SwapBack(ServerWorld world, UUID first, UUID second, Vec3d firstPos, Vec3d secondPos, int ticks) {}
    private static final List<SwapBack> SWAP_BACKS = new ArrayList<>();
    private record GlitchTrap(ServerWorld world, BlockPos pos, UUID owner, int ticks) {}
    private static final Map<UUID, GlitchTrap> GLITCH_TRAPS = new HashMap<>();
    private record FrozenTask(ServerWorld world,Vec3d position,int ticks) {}
    private record MassEchoTask(ServerWorld world,Vec3d direction,int ticks) {}
    private record VoidWaveTask(ServerWorld world,UUID owner,int ticks) {}
    private static final Map<UUID,VoidWaveTask> VOID_WAVES=new HashMap<>();
    private static final Map<UUID,MassEchoTask> MASS_ECHOES=new HashMap<>();
    private static final Map<UUID,FrozenTask> FROZEN_ENTITIES=new HashMap<>();
    private record PurpleMirrorTask(ServerWorld world,int ticks) {}
    private static final Map<UUID,PurpleMirrorTask> PURPLE_MIRRORS=new HashMap<>();
    private record FreeLessTask(ServerWorld world,Vec3d direction,int ticks) {}
    private static final Map<UUID, FreeLessTask> FREE_LESS_TASKS = new HashMap<>();
    private static final Map<UUID,DimensionEchoTask> DIMENSION_ECHOES=new HashMap<>();
    private record SingularityTask(ServerWorld world, UUID owner, Vec3d center, int ticks) {}
    private static final Map<UUID,SingularityTask> SINGULARITIES=new HashMap<>();

    private record Task(UUID owner,int ticks,String kind,Vec3d direction,int broken) {}
    private record SavedBlock(BlockPos pos,BlockState state) {}
    private record Barrier(ServerWorld world,List<SavedBlock> blocks,int ticks) {}

    private PowerCompanions(){}

    public static void register(){
        ServerTickEvents.END_WORLD_TICK.register(PowerCompanions::tick);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient && world instanceof ServerWorld sw) markMiniCopiesTarget(sw, player, entity);
            if (!world.isClient && world instanceof ServerWorld sw && isSystemCrashActive(player)) {
                sw.spawnParticles(ParticleTypes.REVERSE_PORTAL, entity.getX(), entity.getY()+entity.getHeight()*.5,
                        entity.getZ(), 18, .35, .45, .35, .07);
                sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), entity.getY()+entity.getHeight()*.5,
                        entity.getZ(), 10, .25, .35, .25, .04);
            }
            return player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS)
                        && player.getStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS).getAmplifier()==200
                        ? ActionResult.FAIL : ActionResult.PASS;
        });
        UseItemCallback.EVENT.register((player, world, hand) ->
                player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS)
                        && player.getStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS).getAmplifier()==200
                        ? ActionResult.FAIL : ActionResult.PASS);
        ServerLivingEntityEvents.AFTER_DAMAGE.register((target, source, baseDamage, damageTaken, blocked) -> {
            if (blocked || damageTaken <= 0 || !(target.getWorld() instanceof ServerWorld sw)
                    || DAMAGE_CHAIN_GUARD.contains(target.getUuid())) return;
            Entity attacker = source.getAttacker();
            if (!(attacker instanceof PlayerEntity player) || !DAMAGE_CHAIN_ARMED.remove(player.getUuid())) return;
            float splash = damageTaken * 0.5F;
            var nearby = sw.getOtherEntities(target, target.getBoundingBox().expand(2.5),
                    e -> e instanceof LivingEntity living && living.isAlive() && e != player);
            for (Entity other : nearby) {
                if (!(other instanceof LivingEntity living)) continue;
                DAMAGE_CHAIN_GUARD.add(living.getUuid());
                try { living.damage(sw, sw.getDamageSources().magic(), splash); }
                finally { DAMAGE_CHAIN_GUARD.remove(living.getUuid()); }
                sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK,living.getX(),living.getY()+.8,living.getZ(),10,.2,.3,.2,.02);
            }
            sw.spawnParticles(ParticleTypes.REVERSE_PORTAL,target.getX(),target.getY()+.8,target.getZ(),28,.35,.45,.35,.04);
        });
        
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerWorld sw)) return true;
            TemporaryMatterBlock temporary=TEMP_MATTER_BLOCKS.get(pos);
            return temporary==null || temporary.world()!=sw;
        });
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerWorld sw) || !(player instanceof ServerPlayerEntity serverPlayer)) return;
            ItemStack tool=serverPlayer.getMainHandStack();
            if (!isVoidPickaxe(tool) || AREA_BREAK_GUARD.contains(serverPlayer.getUuid())) return;
            Direction face=serverPlayer.getHorizontalFacing();
            AREA_BREAK_GUARD.add(serverPlayer.getUuid());
            try {
                for(int a=-1;a<=1;a++) for(int b=-1;b<=1;b++) {
                    if(a==0&&b==0) continue;
                    BlockPos extra=face.getAxis()==Direction.Axis.X ? pos.add(0,a,b) : pos.add(a,b,0);
                    var extraState=sw.getBlockState(extra);
                    if(extraState.isAir() || extraState.getHardness(sw,extra)<0 || extraState.hasBlockEntity()) continue;
                    sw.breakBlock(extra,true,serverPlayer);
                }
            } finally { AREA_BREAK_GUARD.remove(serverPlayer.getUuid()); }
        });
    }

    public static boolean summonCube(World world,PlayerEntity owner){
        if(world.isClient||!(world instanceof ServerWorld sw))return false;
        ItemEntity cube=new ItemEntity(sw,owner.getX(),owner.getEyeY()-.18,owner.getZ(),
                new ItemStack(GucleriMod.GLITCH_KUPU));
        cube.setNoGravity(true);
        cube.setPickupDelay(1200);
        cube.setVelocity(owner.getRotationVector().normalize().multiply(.62));
        cube.addCommandTag(CUBE_TAG);
        cube.addCommandTag("owner:"+owner.getUuid());
        sw.spawnEntity(cube);
        LIFETIMES.put(cube.getUuid(),80);
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL,cube.getX(),cube.getY(),cube.getZ(),16,.18,.18,.18,.05);
        return true;
    }

    public static boolean summonClone(World world,PlayerEntity owner){
        if(world.isClient||!(world instanceof ServerWorld sw))return false;
        CopyCloneEntity clone=new CopyCloneEntity(GucleriMod.COPY_CLONE_TYPE,sw);
        clone.refreshPositionAndAngles(owner.getX()+1.2,owner.getY(),owner.getZ()+.5,owner.getYaw(),0);
        clone.setCustomName(Text.literal("Kopya Klon"));
        clone.setCustomNameVisible(false);
        clone.setPersistent();
        clone.addCommandTag(CLONE_TAG);
        clone.addCommandTag("owner:"+owner.getUuid());
        if(!sw.spawnEntity(clone))return false;
        LIFETIMES.put(clone.getUuid(),300);
        owner.sendMessage(Text.literal("§dKopya Klon seni korumaya hazır."),false);
        return true;
    }

    public static void startGravityWell(World world,PlayerEntity owner,LivingEntity target){
        TASKS.put(target.getUuid(),new Task(owner.getUuid(),100,"gravity",Vec3d.ZERO,0));
        target.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.SLOWNESS,110,2));
    }

    public static void startControl(World world,PlayerEntity owner,LivingEntity target){
        TASKS.put(target.getUuid(),new Task(owner.getUuid(),60,"control",Vec3d.ZERO,0));
        target.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.GLOWING,65,0));
    }

    public static void startPixelPunch(World world,PlayerEntity owner,LivingEntity target){
        Vec3d backward=owner.getRotationVector().multiply(-1,0,-1).normalize();
        TASKS.put(target.getUuid(),new Task(owner.getUuid(),70,"pixel",backward,0));
        target.setVelocity(0,0,0);
        target.velocityModified=true;
        particles(world,ParticleTypes.REVERSE_PORTAL,target.getX(),target.getY()+.7,target.getZ(),45);
    }

    public static boolean startPixelLeap(World world,PlayerEntity owner){
        if(world.isClient || !(world instanceof ServerWorld)) return false;
        LEAPS.put(owner.getUuid(),new LeapTask(owner.getPos(),0,0));
        owner.setVelocity(0,0,0); owner.velocityModified=true;
        return true;
    }

    public static boolean giveVoidPickaxe(PlayerEntity owner){
        ItemStack tool=new ItemStack(Items.NETHERITE_PICKAXE);
        tool.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME,net.minecraft.text.Text.literal("Hiçlik Kazması").formatted(net.minecraft.util.Formatting.DARK_PURPLE));
        
        if(!owner.getInventory().insertStack(tool)) {
            owner.sendMessage(Text.literal("§cHiçlik Kazması için envanterinde yer açmalısın."),true);
            return false;
        }
        owner.getInventory().markDirty();
        PICKAXE_LIFETIMES.put(owner.getUuid(),200);
        return true;
    }

    private static boolean isVoidPickaxe(ItemStack stack){
        return !stack.isEmpty() && stack.isOf(Items.NETHERITE_PICKAXE)
                && stack.getName().getString().equals("Hiçlik Kazması");
    }

    public static boolean makeTemporaryBarrier(World world,PlayerEntity owner){
        if(world.isClient||!(world instanceof ServerWorld sw))return false;
        BlockPos center=owner.getBlockPos();
        List<BlockPos> positions=new ArrayList<>();
        for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++)for(int dz=-1;dz<=1;dz++){
            if(Math.max(Math.max(Math.abs(dx),Math.abs(dy)),Math.abs(dz))==1){
                positions.add(center.add(dx,dy,dz));
            }
        }
        List<SavedBlock> saved=new ArrayList<>();
        for(BlockPos pos:positions){
            BlockState old=sw.getBlockState(pos);
            if(old.isOf(Blocks.BEDROCK)||old.getHardness(sw,pos)<0||old.hasBlockEntity())continue;
            saved.add(new SavedBlock(pos.toImmutable(),old));
            sw.setBlockState(pos,Blocks.PURPLE_STAINED_GLASS.getDefaultState(),3);
        }
        BARRIERS.add(new Barrier(sw,saved,40));
        owner.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.SPEED,240,1));
        owner.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.FIRE_RESISTANCE,240,0));
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL,owner.getX(),owner.getY()+1,owner.getZ(),55,.9,.8,.9,.08);
        return true;
    }

    private static void tick(ServerWorld world){
        tickDelayed(world);
        tickStolenItems(world);
        tickGlitchGates(world);
        tickDataPrisons(world);
        tickSystemCrash(world);
        tickRealityGlitches(world);
        tickPixelPuppets(world);
        tickDimensionEchoes(world);
        tickSingularities(world);
        tickReverseBursts(world);
        tickSwapBacks(world);
        tickGlitchTraps(world);
        tickFrozenEntities(world);
        tickMassEchoes(world);
        tickVoidWaves(world);
        tickPurpleMirrors(world);
        tickFreeLess(world);
        tickLagTraps(world);
        tickAnchors(world);
        tickStairs(world);
                tickLeaps(world);
        tickPickaxes(world);
        tickMatterBlocks(world);
        // Only scan around online players; the previous world-sized AABB forced
        // the entity index to consider almost every loaded entity on every tick.
        tickMiniCopies(world);
        for(PlayerEntity player : world.getPlayers()){
            net.minecraft.util.math.Box scan = player.getBoundingBox().expand(32.0);
            for(ItemEntity cube : world.getEntitiesByClass(ItemEntity.class, scan,
                    e -> e.getCommandTags().contains(CUBE_TAG) && owner(world,e) == player)){
                tickCube(world,cube);
            }
            for(CopyCloneEntity clone : world.getEntitiesByClass(CopyCloneEntity.class, scan,
                    e -> e.getCommandTags().contains(CLONE_TAG) && owner(world,e) == player)){
                tickClone(world,clone);
            }
        }
        tickTasks(world);
        tickBarriers(world);
    }










    public static boolean startMiniCopyWave(World world, PlayerEntity owner) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return false;
        for (int i = 0; i < 5; i++) {
            CopyCloneEntity copy = GucleriMod.COPY_CLONE_TYPE.create(sw,
                    net.minecraft.entity.SpawnReason.MOB_SUMMONED);
            if (copy == null) continue;
            double angle = (Math.PI * 2.0 * i) / 5.0;
            double x = owner.getX() + Math.cos(angle) * 1.35;
            double z = owner.getZ() + Math.sin(angle) * 1.35;
            copy.refreshPositionAndAngles(x, owner.getY(), z, owner.getYaw(), 0);
            copy.setAiDisabled(true);
            var scaleAttribute = copy.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.SCALE);
            if (scaleAttribute != null) scaleAttribute.setBaseValue(.42);
            copy.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.MAX_HEALTH).setBaseValue(6.0);
            copy.setHealth(6.0F);
            copy.addCommandTag(MINI_COPY_TAG);
            copy.addCommandTag(MINI_COPY_OWNER_PREFIX + owner.getUuid());
            copy.addCommandTag(MINI_COPY_EXPIRES_PREFIX + (sw.getTime() + 100L));
            copy.setPersistent();
            sw.spawnEntity(copy);
        }
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL, owner.getX(), owner.getY()+.6, owner.getZ(),
                65, .8, .5, .8, .06);
        sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, owner.getX(), owner.getY()+.6, owner.getZ(),
                24, .6, .5, .6, .04);
        sw.playSound(null, owner.getBlockPos(), SoundEvents.ENTITY_ZOMBIE_AMBIENT,
                SoundCategory.PLAYERS, .65F, 1.65F);
        owner.sendMessage(Text.literal("§d[MINİK KOPYA DALGASI] §f5 küçük kopya çağrıldı. Bir canlıya vurduğunda etrafında dolanacaklar."), true);
        return true;
    }

    private static void markMiniCopiesTarget(ServerWorld world, PlayerEntity owner, Entity target) {
        if (!(target instanceof LivingEntity living) || !living.isAlive() || target == owner) return;
        String targetTag = MINI_COPY_TARGET_PREFIX + target.getUuid();
        for (Entity entity : world.getOtherEntities(owner, owner.getBoundingBox().expand(16.0),
                e -> e.getCommandTags().contains(MINI_COPY_TAG)
                        && e.getCommandTags().contains(MINI_COPY_OWNER_PREFIX + owner.getUuid()))) {
            entity.getCommandTags().removeIf(tag -> tag.startsWith(MINI_COPY_TARGET_PREFIX));
            entity.addCommandTag(targetTag);
        }
    }

    private static void tickMiniCopies(ServerWorld world) {
        // Mini copies can only orbit their owner or a target hit in melee range.
        // Scan a small area around each online player instead of a world-sized AABB.
        for (PlayerEntity owner : world.getPlayers()) {
            net.minecraft.util.math.Box scan = owner.getBoundingBox().expand(16.0);
            for (CopyCloneEntity copy : world.getEntitiesByClass(CopyCloneEntity.class, scan,
                    e -> e.getCommandTags().contains(MINI_COPY_TAG)
                            && e.getCommandTags().contains(MINI_COPY_OWNER_PREFIX + owner.getUuid()))) {
                if (!owner.isAlive()) { copy.discard(); continue; }
                String expiresTag = copy.getCommandTags().stream()
                        .filter(tag -> tag.startsWith(MINI_COPY_EXPIRES_PREFIX)).findFirst().orElse(null);
                if (expiresTag != null) {
                    try {
                        long expiresAt = Long.parseLong(expiresTag.substring(MINI_COPY_EXPIRES_PREFIX.length()));
                        if (world.getTime() >= expiresAt) { copy.discard(); continue; }
                    } catch (NumberFormatException ignored) { copy.discard(); continue; }
                }
                String targetTag = copy.getCommandTags().stream()
                        .filter(tag -> tag.startsWith(MINI_COPY_TARGET_PREFIX)).findFirst().orElse(null);
                Entity target = null;
                if (targetTag != null) {
                    try { target = world.getEntity(UUID.fromString(targetTag.substring(MINI_COPY_TARGET_PREFIX.length()))); }
                    catch (IllegalArgumentException ignored) { }
                }
                if (target instanceof LivingEntity living && living.isAlive()) {
                    double angle = (world.getTime() * .16) + (copy.getUuid().getLeastSignificantBits() % 1000) * .006;
                    double radius = 1.45 + (Math.abs(copy.getUuid().getMostSignificantBits() % 3) * .22);
                    double x = target.getX() + Math.cos(angle) * radius;
                    double z = target.getZ() + Math.sin(angle) * radius;
                    copy.refreshPositionAndAngles(x, target.getY(), z, (float)(angle * 57.29578) + 90.0F, 0);
                    if (world.getTime() % 8 == 0) {
                        world.spawnParticles(ParticleTypes.REVERSE_PORTAL, x, target.getY() + .45, z, 1, .08, .12, .08, .005);
                    }
                } else {
                    double angle = (world.getTime() * .08) + (copy.getUuid().getLeastSignificantBits() % 1000) * .006;
                    double x = owner.getX() + Math.cos(angle) * 1.35;
                    double z = owner.getZ() + Math.sin(angle) * 1.35;
                    copy.refreshPositionAndAngles(x, owner.getY(), z, owner.getYaw(), 0);
                }
                copy.setTarget(null);
                copy.setHealth(Math.min(copy.getHealth(), 6.0F));
            }
        }
    }

    public static boolean scheduleReverseFlowBurst(World world, LivingEntity target) {
        if (!(world instanceof ServerWorld sw) || !target.isAlive()) return false;
        REVERSE_BURSTS.put(target.getUuid(), new ReverseBurst(sw, 12));
        return true;
    }

    private static void tickReverseBursts(ServerWorld world) {
        Iterator<Map.Entry<UUID, ReverseBurst>> it = REVERSE_BURSTS.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            ReverseBurst task = entry.getValue();
            if (task.world() != world) continue;
            Entity entity = world.getEntity(entry.getKey());
            if (!(entity instanceof LivingEntity target) || !target.isAlive()) { it.remove(); continue; }
            if (task.ticks() > 1) {
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY()+.7, target.getZ(), 5, .25,.35,.25,.02);
                entry.setValue(new ReverseBurst(world, task.ticks()-1));
            } else {
                world.spawnParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY()+.7, target.getZ(), 2, .35,.35,.35,.02);
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY()+.7, target.getZ(), 28, .45,.55,.45,.05);
                target.damage(world, world.getDamageSources().magic(), 4.0F);
                it.remove();
            }
        }
    }

    public static boolean scheduleSwapBack(World world, PlayerEntity player, LivingEntity target,
                                           Vec3d originalPlayerPos, Vec3d originalTargetPos) {
        if (!(world instanceof ServerWorld sw) || !target.isAlive()) return false;
        SWAP_BACKS.add(new SwapBack(sw, player.getUuid(), target.getUuid(),
                originalPlayerPos, originalTargetPos, 100));
        return true;
    }

    private static void tickSwapBacks(ServerWorld world) {
        ListIterator<SwapBack> it = SWAP_BACKS.listIterator();
        while (it.hasNext()) {
            SwapBack task = it.next();
            if (task.world() != world) continue;
            if (task.ticks() > 1) { it.set(new SwapBack(world, task.first(), task.second(), task.firstPos(), task.secondPos(), task.ticks()-1)); continue; }
            Entity first = world.getEntity(task.first()), second = world.getEntity(task.second());
            if (first != null && first.isAlive()) first.requestTeleport(task.firstPos().x, task.firstPos().y, task.firstPos().z);
            if (second instanceof LivingEntity living && living.isAlive()) living.requestTeleport(task.secondPos().x, task.secondPos().y, task.secondPos().z);
            if (first != null) world.spawnParticles(ParticleTypes.REVERSE_PORTAL, task.firstPos().x, task.firstPos().y+1, task.firstPos().z, 35, .35,.5,.35,.04);
            it.remove();
        }
    }

    public static boolean placeGlitchTrap(World world, PlayerEntity owner) {
        if (!(world instanceof ServerWorld sw)) return false;
        BlockPos pos = owner.getBlockPos().down().toImmutable();
        UUID id = UUID.randomUUID();
        GLITCH_TRAPS.put(id, new GlitchTrap(sw, pos, owner.getUuid(), 100));
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL, pos.getX()+.5, pos.getY()+1.02, pos.getZ()+.5, 32, .42,.025,.42,.025);
        sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX()+.5, pos.getY()+1.03, pos.getZ()+.5, 12, .35,.02,.35,.02);
        owner.sendMessage(Text.literal("§d[GLITCH KAPANI] §fAltındaki tuzak 5 saniye boyunca etkin."), true);
        return true;
    }

    private static void tickGlitchTraps(ServerWorld world) {
        Iterator<Map.Entry<UUID, GlitchTrap>> it = GLITCH_TRAPS.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            GlitchTrap trap = entry.getValue();
            if (trap.world() != world) continue;
            boolean triggered = false;
            net.minecraft.util.math.Box area = new net.minecraft.util.math.Box(trap.pos());
            for (Entity entity : world.getOtherEntities(null, area.expand(.35, .25, .35),
                    e -> e instanceof LivingEntity living && living.isAlive() && !e.getUuid().equals(trap.owner()))) {
                LivingEntity victim = (LivingEntity) entity;
                victim.setVelocity(Vec3d.ZERO);
                victim.velocityModified = true;
                victim.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                        net.minecraft.entity.effect.StatusEffects.SLOWNESS, 100, 255));
                FROZEN_ENTITIES.put(victim.getUuid(),new FrozenTask(world,victim.getPos(),100));
                victim.damage(world, world.getDamageSources().magic(), 6.0F);
                world.spawnParticles(ParticleTypes.EXPLOSION, victim.getX(), victim.getY()+.5, victim.getZ(), 1, .1,.1,.1,0);
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL, victim.getX(), victim.getY()+.5, victim.getZ(), 28, .3,.4,.3,.04);
                triggered = true;
                break;
            }
            if (triggered || trap.ticks() <= 1) it.remove();
            else entry.setValue(new GlitchTrap(world, trap.pos(), trap.owner(), trap.ticks()-1));
            if (world.getTime() % 4 == 0 && !triggered) {
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL,
                        trap.pos().getX()+.5, trap.pos().getY()+1.02, trap.pos().getZ()+.5, 5, .38,.02,.38,.015);
            }
        }
    }



    public static boolean startMassEcho(World world,PlayerEntity owner) {
        if(world.isClient || !(world instanceof ServerWorld sw)) return false;
        int affected=0;
        for(Entity entity:sw.getOtherEntities(owner,owner.getBoundingBox().expand(8.0),
                e->e instanceof LivingEntity living && living.isAlive() && e!=owner)) {
            Vec3d direction=entity.getPos().subtract(owner.getPos()).normalize();
            if(direction.lengthSquared()<.001) direction=owner.getRotationVector().multiply(-1,0,-1).normalize();
            MASS_ECHOES.put(entity.getUuid(),new MassEchoTask(sw,direction,8));
            affected++;
        }
        if(affected==0) {
            owner.sendMessage(Text.literal("§cKütle Yankısı için yakınında canlı yok."),true);
            return false;
        }
        sw.spawnParticles(ParticleTypes.EXPLOSION,owner.getX(),owner.getY()+.8,owner.getZ(),3,.5,.5,.5,.04);
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL,owner.getX(),owner.getY()+.8,owner.getZ(),90,1.2,.8,1.2,.08);
        sw.playSound(null,owner.getBlockPos(),SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                SoundCategory.PLAYERS,1.0F,.75F);
        owner.sendMessage(Text.literal("§5[KÜTLE YANKISI] §f"+affected+" canlı geri savruluyor!"),true);
        return true;
    }

    public static boolean startVoidWave(World world,PlayerEntity owner) {
        if(world.isClient || !(world instanceof ServerWorld sw)) return false;
        int affected=0;
        for(Entity entity:sw.getOtherEntities(owner,owner.getBoundingBox().expand(8.0),
                e->e instanceof LivingEntity living && living.isAlive() && e!=owner)) {
            VOID_WAVES.put(entity.getUuid(),new VoidWaveTask(sw,owner.getUuid(),8));
            affected++;
        }
        if(affected==0) {
            owner.sendMessage(Text.literal("§cBoşluk Dalgası için yakınında canlı yok."),true);
            return false;
        }
        sw.spawnParticles(ParticleTypes.SONIC_BOOM,owner.getX(),owner.getY()+1,owner.getZ(),1,0,0,0,0);
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL,owner.getX(),owner.getY()+.8,owner.getZ(),100,1.2,.8,1.2,.09);
        sw.playSound(null,owner.getBlockPos(),SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                SoundCategory.PLAYERS,1.0F,.65F);
        return true;
    }

    private static void tickVoidWaves(ServerWorld world) {
        Iterator<Map.Entry<UUID,VoidWaveTask>> it=VOID_WAVES.entrySet().iterator();
        while(it.hasNext()) {
            var entry=it.next();
            VoidWaveTask task=entry.getValue();
            if(task.world()!=world) continue;
            Entity entity=world.getEntity(entry.getKey());
            PlayerEntity owner=world.getPlayerByUuid(task.owner());
            if(!(entity instanceof LivingEntity living) || !living.isAlive() || owner==null || !owner.isAlive()) {
                it.remove();
                continue;
            }
            Vec3d away=living.getPos().subtract(owner.getPos()).normalize();
            if(away.lengthSquared()<.001) away=owner.getRotationVector().multiply(-1,0,-1).normalize();
            living.setVelocity(away.x*1.55,.72,away.z*1.55);
            living.velocityModified=true;
            if(world.getTime()%2==0) world.spawnParticles(ParticleTypes.REVERSE_PORTAL,
                    living.getX(),living.getY()+.5,living.getZ(),5,.18,.25,.18,.02);
            if(task.ticks()<=1) it.remove();
            else entry.setValue(new VoidWaveTask(world,task.owner(),task.ticks()-1));
        }
    }

    private static void tickMassEchoes(ServerWorld world) {
        Iterator<Map.Entry<UUID,MassEchoTask>> it=MASS_ECHOES.entrySet().iterator();
        while(it.hasNext()) {
            var entry=it.next();
            MassEchoTask task=entry.getValue();
            if(task.world()!=world) continue;
            Entity entity=world.getEntity(entry.getKey());
            if(!(entity instanceof LivingEntity living) || !living.isAlive()) { it.remove(); continue; }
            living.setVelocity(task.direction().x*1.35,.62,task.direction().z*1.35);
            living.velocityModified=true;
            if(world.getTime()%2==0) world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                    living.getX(),living.getY()+.6,living.getZ(),5,.2,.25,.2,.025);
            if(task.ticks()<=1) it.remove();
            else entry.setValue(new MassEchoTask(world,task.direction(),task.ticks()-1));
        }
    }

    private static void tickFrozenEntities(ServerWorld world) {
        Iterator<Map.Entry<UUID,FrozenTask>> it=FROZEN_ENTITIES.entrySet().iterator();
        while(it.hasNext()) {
            var entry=it.next();
            FrozenTask task=entry.getValue();
            if(task.world()!=world) continue;
            Entity entity=world.getEntity(entry.getKey());
            if(!(entity instanceof LivingEntity living) || !living.isAlive()) { it.remove(); continue; }
            living.requestTeleport(task.position().x,task.position().y,task.position().z);
            living.setVelocity(Vec3d.ZERO);
            living.velocityModified=true;
            if(task.ticks()<=1) it.remove();
            else entry.setValue(new FrozenTask(world,task.position(),task.ticks()-1));
        }
    }

    public static boolean startFreeLess(World world, PlayerEntity player) {
        if (!(world instanceof ServerWorld sw)) return false;
        Vec3d look = player.getRotationVector();
        Vec3d direction = new Vec3d(look.x, 0, look.z).normalize();
        if (direction.lengthSquared() < .001) direction = new Vec3d(0,0,1);
        player.setVelocity(direction.x * .34, .38, direction.z * .34);
        player.velocityModified = true;
        player.fallDistance = 0;
        player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.SLOW_FALLING, 35, 0));
        FREE_LESS_TASKS.put(player.getUuid(),new FreeLessTask(sw,direction,12));
        return true;
    }

    private static void tickFreeLess(ServerWorld world) {
        Iterator<Map.Entry<UUID, FreeLessTask>> it = FREE_LESS_TASKS.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            PlayerEntity player = world.getPlayerByUuid(entry.getKey());
            FreeLessTask task = entry.getValue();
            if(task.world()!=world) continue;
            if (player == null || !player.isAlive() || task.ticks() <= 0) { it.remove(); continue; }
            player.setVelocity(task.direction().x*.30,.08,task.direction().z*.30);
            player.velocityModified=true;
            player.fallDistance=0;
            Vec3d back=task.direction().multiply(-.55);
            double x=player.getX()+back.x;
            double z=player.getZ()+back.z;
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL,x,player.getY()+.45,z,5,.12,.16,.12,.025);
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, x, player.getY()+.5, z, 2, .08,.12,.08,.02);
            entry.setValue(new FreeLessTask(world,task.direction(),task.ticks()-1));
        }
    }

    public static boolean activatePurpleMirror(World world, PlayerEntity owner) {
        if (!(world instanceof ServerWorld sw)) return false;
        PURPLE_MIRRORS.put(owner.getUuid(),new PurpleMirrorTask(sw,100));
        world.playSound(null, owner.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                SoundCategory.PLAYERS, 1.0F, 1.35F);
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL, owner.getX(), owner.getY()+1, owner.getZ(), 65, .8,.8,.8,.05);
        owner.sendMessage(Text.literal("§d[MOR AYNA] §f5 saniyelik yansıtma alanı etkin."), true);
        return true;
    }

    private static void tickPurpleMirrors(ServerWorld world) {
        Iterator<Map.Entry<UUID,PurpleMirrorTask>> it=PURPLE_MIRRORS.entrySet().iterator();
        while(it.hasNext()) {
            var entry=it.next();
            PurpleMirrorTask task=entry.getValue();
            if(task.world()!=world) continue;
            PlayerEntity owner=world.getPlayerByUuid(entry.getKey());
            if(owner==null || !owner.isAlive() || task.ticks()<=0) { it.remove(); continue; }
            String reflectedTag = "1829_mirror_reflected_" + owner.getUuid();
            for (Entity entity : world.getOtherEntities(owner,owner.getBoundingBox().expand(7.0),
                    e -> e instanceof net.minecraft.entity.projectile.ProjectileEntity projectile
                            && projectile.getOwner()!=owner
                            && !e.getCommandTags().contains(reflectedTag))) {
                Vec3d velocity = entity.getVelocity();
                entity.setVelocity(-velocity.x * 1.15, Math.max(.12, -velocity.y), -velocity.z * 1.15);
                entity.velocityModified = true;
                entity.addCommandTag(reflectedTag);
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), entity.getY(), entity.getZ(), 12, .2,.2,.2,.04);
                world.spawnParticles(ParticleTypes.END_ROD, entity.getX(), entity.getY(), entity.getZ(), 8, .16,.16,.16,.025);
            }
            if (world.getTime() % 5 == 0) world.spawnParticles(ParticleTypes.REVERSE_PORTAL,
                    owner.getX(), owner.getY()+1, owner.getZ(), 8, .65,.8,.65,.025);
            entry.setValue(new PurpleMirrorTask(world,task.ticks()-1));
        }
    }

    public static boolean startSingularity(World world, PlayerEntity owner) {
        if(world.isClient || !(world instanceof ServerWorld sw)) return false;
        Vec3d direction=owner.getRotationVector().normalize();
        Vec3d center=owner.getPos().add(direction.multiply(3.0)).add(0,1.0,0);
        SINGULARITIES.put(owner.getUuid(),new SingularityTask(sw,owner.getUuid(),center,60));
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL,center.x,center.y,center.z,70,.5,.6,.5,.08);
        sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK,center.x,center.y,center.z,32,.4,.45,.4,.06);
        sw.playSound(null,owner.getBlockPos(),SoundEvents.BLOCK_BEACON_ACTIVATE,SoundCategory.PLAYERS,.9F,.55F);
        owner.sendMessage(Text.literal("§5[MOR TEKİLLİK] §fÖnünde 3 saniyelik çekim alanı açıldı!"),true);
        return true;
    }

    private static void tickSingularities(ServerWorld world) {
        Iterator<Map.Entry<UUID,SingularityTask>> it=SINGULARITIES.entrySet().iterator();
        while(it.hasNext()) {
            var entry=it.next();
            SingularityTask task=entry.getValue();
            if(task.world()!=world) continue;
            PlayerEntity owner=world.getPlayerByUuid(task.owner());
            if(owner==null || !owner.isAlive()) { it.remove(); continue; }
            Vec3d center=task.center();
            if(task.ticks()>1) {
                for(Entity entity:world.getOtherEntities(owner,new net.minecraft.util.math.Box(
                        center.x-4,center.y-4,center.z-4,center.x+4,center.y+4,center.z+4),
                        e->e instanceof LivingEntity living && living.isAlive() && e!=owner)) {
                    Vec3d pull=center.subtract(entity.getPos());
                    if(pull.lengthSquared()>.2) {
                        Vec3d velocity=pull.normalize().multiply(.22);
                        entity.setVelocity(velocity.x,velocity.y*.65,velocity.z);
                        entity.velocityModified=true;
                    }
                }
                if(world.getTime()%2==0) {
                    world.spawnParticles(ParticleTypes.REVERSE_PORTAL,center.x,center.y,center.z,12,.35,.4,.35,.04);
                    world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,center.x,center.y,center.z,5,.25,.3,.25,.025);
                }
                entry.setValue(new SingularityTask(world,task.owner(),center,task.ticks()-1));
            } else {
                for(Entity entity:world.getOtherEntities(owner,new net.minecraft.util.math.Box(
                        center.x-4,center.y-4,center.z-4,center.x+4,center.y+4,center.z+4),
                        e->e instanceof LivingEntity living && living.isAlive() && e!=owner)) {
                    LivingEntity victim=(LivingEntity)entity;
                    victim.damage(world,world.getDamageSources().magic(),8.0F);
                    Vec3d away=victim.getPos().subtract(center).normalize();
                    victim.setVelocity(away.x*1.35,.8,away.z*1.35);
                    victim.velocityModified=true;
                }
                world.spawnParticles(ParticleTypes.EXPLOSION,center.x,center.y,center.z,5,.6,.6,.6,.08);
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL,center.x,center.y,center.z,100,.9,.9,.9,.12);
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,center.x,center.y,center.z,65,.8,.8,.8,.1);
                world.playSound(null,BlockPos.ofFloored(center),SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                        SoundCategory.PLAYERS,1.2F,.7F);
                it.remove();
            }
        }
    }

    public static boolean startDimensionEcho(World world, PlayerEntity owner) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return false;
        Vec3d look = owner.getRotationVector().normalize();
        Vec3d center = owner.getPos().add(look.multiply(6.0)).add(0, 1.0, 0);
        UUID id = UUID.randomUUID();
        DIMENSION_ECHOES.put(id, new DimensionEchoTask(sw, owner.getUuid(), center, 60));
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z,
                90, 1.1, 1.1, 1.1, .08);
        sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z,
                35, .8, .8, .8, .05);
        sw.playSound(null, BlockPos.ofFloored(center), SoundEvents.BLOCK_BEACON_ACTIVATE,
                SoundCategory.PLAYERS, 1.0F, .65F);
        owner.sendMessage(Text.literal("§d[BOYUT YANKISI] §fÖnünde bir yarık açıldı; yakındaki canlılar içine çekiliyor!"), true);
        return true;
    }

    private static void tickDimensionEchoes(ServerWorld world) {
        Iterator<Map.Entry<UUID,DimensionEchoTask>> iterator = DIMENSION_ECHOES.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            DimensionEchoTask task = entry.getValue();
            if (task.world() != world) continue;
            if (task.ticks() > 1) {
                for (Entity entity : world.getOtherEntities(null,
                        new net.minecraft.util.math.Box(task.center().x-8, task.center().y-8, task.center().z-8,
                                task.center().x+8, task.center().y+8, task.center().z+8),
                        e -> e instanceof LivingEntity living && living.isAlive()
                                && !e.getUuid().equals(task.owner())
                                && e.squaredDistanceTo(task.center()) <= 64.0)) {
                    Vec3d pull = task.center().subtract(entity.getPos()).normalize();
                    Vec3d velocity = entity.getVelocity().add(pull.multiply(.105));
                    entity.setVelocity(velocity.x, Math.max(velocity.y, .025), velocity.z);
                    entity.velocityModified = true;
                }
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL, task.center().x, task.center().y,
                        task.center().z, 12, .7, .7, .7, .035);
                if (task.ticks() % 8 == 0) {
                    world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, task.center().x, task.center().y,
                            task.center().z, 8, .55, .55, .55, .025);
                }
                entry.setValue(new DimensionEchoTask(world, task.owner(), task.center(), task.ticks()-1));
            } else {
                for (Entity entity : world.getOtherEntities(null,
                        new net.minecraft.util.math.Box(task.center().x-8, task.center().y-8, task.center().z-8,
                                task.center().x+8, task.center().y+8, task.center().z+8),
                        e -> e instanceof LivingEntity living && living.isAlive()
                                && !e.getUuid().equals(task.owner())
                                && e.squaredDistanceTo(task.center()) <= 64.0)) {
                    Vec3d away = entity.getPos().subtract(task.center()).normalize();
                    entity.setVelocity(away.x*1.65, .85 + Math.max(0, away.y*.35), away.z*1.65);
                    entity.velocityModified = true;
                }
                world.spawnParticles(ParticleTypes.EXPLOSION, task.center().x, task.center().y,
                        task.center().z, 2, .8, .8, .8, .02);
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL, task.center().x, task.center().y,
                        task.center().z, 110, 2.2, 1.8, 2.2, .12);
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, task.center().x, task.center().y,
                        task.center().z, 55, 1.8, 1.2, 1.8, .08);
                world.playSound(null, task.center().x, task.center().y, task.center().z,
                        SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.1F, .7F, world.getRandom().nextLong());
                iterator.remove();
            }
        }
    }

    public static boolean startPixelPuppet(World world, PlayerEntity owner, LivingEntity target) {
        if (world.isClient || !(world instanceof ServerWorld sw) || target == owner || !target.isAlive()
                || owner.squaredDistanceTo(target) > 144 || PIXEL_PUPPETS.containsKey(target.getUuid())) return false;
        PIXEL_PUPPETS.put(target.getUuid(), new PuppetTask(sw,owner.getUuid(),target.getUuid(),owner.getPos(),300));
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY()+target.getHeight()*.5,
                target.getZ(), 35, .35, .55, .35, .06);
        sw.playSound(null, target.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE,
                SoundCategory.PLAYERS, .8F, 1.35F);
        owner.sendMessage(Text.literal("§dPiksel Kuklası: Hedef 15 saniye boyunca hareketlerini taklit edecek."), true);
        return true;
    }

    private static void tickPixelPuppets(ServerWorld world) {
        Iterator<Map.Entry<UUID,PuppetTask>> it=PIXEL_PUPPETS.entrySet().iterator();
        while(it.hasNext()) {
            var entry=it.next();
            PuppetTask task=entry.getValue();
            if(task.world()!=world) continue;
            Entity targetEntity=world.getEntity(task.target());
            PlayerEntity owner=world.getPlayerByUuid(task.owner());
            if (!(targetEntity instanceof LivingEntity target) || !target.isAlive()
                    || owner==null || !owner.isAlive() || task.ticks()<=0) {
                if (targetEntity instanceof LivingEntity target) {
                    world.spawnParticles(ParticleTypes.PORTAL,target.getX(),target.getY()+.8,target.getZ(),20,.3,.5,.3,.04);
                }
                it.remove();
                continue;
            }
            Vec3d movement=owner.getVelocity();
            Vec3d ownerDelta=owner.getPos().subtract(task.ownerPos());
            if(ownerDelta.lengthSquared()>16.0) ownerDelta=ownerDelta.normalize().multiply(4.0);
            if(ownerDelta.lengthSquared()>.0001) {
                Vec3d mirrored=target.getPos().add(ownerDelta);
                target.requestTeleport(mirrored.x,mirrored.y,mirrored.z);
            }
            target.setVelocity(movement.x,movement.y,movement.z);
            target.setYaw(owner.getYaw());
            target.setHeadYaw(owner.getHeadYaw());
            target.setBodyYaw(owner.getBodyYaw());
            target.setPitch(owner.getPitch());
            target.velocityModified=true;
            if(world.getTime()%3==0) {
                Vec3d start=owner.getPos().add(0,owner.getHeight()*.65,0);
                Vec3d end=target.getPos().add(0,target.getHeight()*.65,0);
                Vec3d delta=end.subtract(start);
                for(int i=0;i<=8;i++) {
                    Vec3d point=start.add(delta.multiply(i/8.0));
                    world.spawnParticles(ParticleTypes.REVERSE_PORTAL,point.x,point.y,point.z,1,.025,.025,.025,.005);
                }
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,target.getX(),target.getY()+.8,target.getZ(),2,.18,.3,.18,.01);
            }
            entry.setValue(new PuppetTask(world,task.owner(),task.target(),owner.getPos(),task.ticks()-1));
        }
    }

    public static boolean startRealityGlitch(World world, PlayerEntity owner, LivingEntity aimedTarget) {
        if (world.isClient || !(world instanceof ServerWorld sw) || aimedTarget == owner || !aimedTarget.isAlive()) return false;
        Set<LivingEntity> victims = new LinkedHashSet<>();
        victims.add(aimedTarget);
        for (Entity entity : sw.getOtherEntities(aimedTarget, aimedTarget.getBoundingBox().expand(4.0),
                e -> e instanceof LivingEntity living && living.isAlive() && e != owner)) {
            if (entity instanceof LivingEntity living) victims.add(living);
        }
        int affected = 0;
        for (LivingEntity victim : victims) {
            if (victim == owner || REALITY_GLITCHES.containsKey(victim.getUuid())) continue;
            REALITY_GLITCHES.put(victim.getUuid(), new RealityGlitchTask(sw,owner.getUuid(),100,false));
            victim.setVelocity(0, 0.16, 0);
            victim.velocityModified = true;
            affected++;
        }
        if (affected == 0) {
            owner.sendMessage(Text.literal("§cEtkilenecek uygun canlı bulunamadı."), true);
            return false;
        }
        owner.sendMessage(Text.literal("§d[GERÇEKLİK HATASI] §f" + affected + " canlı 5 saniyeliğine ters yerçekimine yakalandı!"), false);
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL, aimedTarget.getX(), aimedTarget.getY()+.8,
                aimedTarget.getZ(), 90, 2.0, 1.5, 2.0, .09);
        sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, aimedTarget.getX(), aimedTarget.getY()+.8,
                aimedTarget.getZ(), 45, 1.5, 1.0, 1.5, .06);
        sw.playSound(null, aimedTarget.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE,
                SoundCategory.PLAYERS, 1.0F, .55F);
        return true;
    }

    private static void tickRealityGlitches(ServerWorld world) {
        Iterator<Map.Entry<UUID,RealityGlitchTask>> iterator = REALITY_GLITCHES.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            Entity entity = world.getEntity(entry.getKey());
            RealityGlitchTask task = entry.getValue();
            if(task.world()!=world) continue;
            if (!(entity instanceof LivingEntity victim) || !victim.isAlive()) {
                iterator.remove();
                continue;
            }
            if (!task.falling()) {
                if (task.ticks() > 1) {
                    double sway = Math.sin((100 - task.ticks()) * .42) * .12;
                    victim.setVelocity(sway, .13, -sway);
                    victim.velocityModified = true;
                    if (world.getRandom().nextInt(3) == 0) {
                        world.spawnParticles(ParticleTypes.REVERSE_PORTAL, victim.getX(), victim.getY()+.6,
                                victim.getZ(), 4, .25, .3, .25, .025);
                    }
                    entry.setValue(new RealityGlitchTask(world,task.owner(),task.ticks()-1,false));
                } else {
                    victim.setVelocity(0, -1.35, 0);
                    victim.velocityModified = true;
                    world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, victim.getX(), victim.getY()+.5,
                            victim.getZ(), 28, .35, .45, .35, .06);
                    entry.setValue(new RealityGlitchTask(world,task.owner(),12,true));
                }
            } else if (task.ticks() > 1) {
                victim.setVelocity(0, -1.35, 0);
                victim.velocityModified = true;
                entry.setValue(new RealityGlitchTask(world,task.owner(),task.ticks()-1,true));
            } else {
                victim.damage(world, world.getDamageSources().magic(), 8.0F);
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL, victim.getX(), victim.getY()+.4,
                        victim.getZ(), 35, .45, .5, .45, .07);
                world.playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                        SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, .55F, 1.35F, world.getRandom().nextLong());
                iterator.remove();
            }
        }
    }

    public static boolean startSystemCrash(ServerWorld world, PlayerEntity owner) {
        SYSTEM_CRASH_UNTIL.put(owner.getUuid(), new SystemCrashTask(world,world.getTime()+200L));
        PowerItem.halveActiveCooldowns(owner);
        owner.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.SPEED, 200, 1, false, true, true));
        owner.sendMessage(Text.literal("§d[SİSTEM ÇÖKÜŞÜ] §f10 saniye boyunca hızın arttı; güç bekleme süreleri yarıya indi!"), false);
        world.spawnParticles(ParticleTypes.REVERSE_PORTAL, owner.getX(), owner.getY()+1, owner.getZ(), 85, .8, 1, .8, .1);
        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, owner.getX(), owner.getY()+1, owner.getZ(), 45, .7, .8, .7, .08);
        world.playSound(null, owner.getBlockPos(), SoundEvents.BLOCK_BEACON_POWER_SELECT,
                SoundCategory.PLAYERS, 1.0F, .65F);
        return true;
    }

    public static boolean isSystemCrashActive(PlayerEntity player) {
        if (!(player.getWorld() instanceof ServerWorld world)) return false;
        SystemCrashTask task=SYSTEM_CRASH_UNTIL.get(player.getUuid());
        return task!=null && task.world()==world && world.getTime()<task.until();
    }

    private static void tickSystemCrash(ServerWorld world) {
        Iterator<Map.Entry<UUID,SystemCrashTask>> iterator=SYSTEM_CRASH_UNTIL.entrySet().iterator();
        while(iterator.hasNext()) {
            var entry=iterator.next();
            SystemCrashTask task=entry.getValue();
            if(task.world()!=world) continue;
            if(world.getTime()>=task.until()) {
                PlayerEntity player=world.getPlayerByUuid(entry.getKey());
                if(player!=null) player.sendMessage(Text.literal("§8[SİSTEM] §7Çöküş etkisi sona erdi."),true);
                iterator.remove();
            }
        }
    }

    public static boolean startDataPrison(World world, PlayerEntity owner, LivingEntity target) {
        if (world.isClient || !(world instanceof ServerWorld sw) || target == owner || !target.isAlive()) return false;
        if (DATA_PRISONS.containsKey(target.getUuid())) {
            owner.sendMessage(Text.literal("§cBu canlı zaten Veri Hapishanesi'nde."), true);
            return false;
        }
        BlockPos center = target.getBlockPos().toImmutable();
        List<SavedBlock> saved = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue; // Keep the trapped entity's center cell open.
                    BlockPos pos = center.add(x, y, z);
                    if (pos.getY() <= sw.getBottomY() || pos.getY() >= sw.getBottomY() + sw.getHeight()) continue;
                    if (!sw.isChunkLoaded(pos)) continue;
                    BlockState old = sw.getBlockState(pos);
                    if (old.hasBlockEntity()) continue; // Never destroy inventories or block-entity data.
                    saved.add(new SavedBlock(pos.toImmutable(), old));
                    sw.setBlockState(pos, Blocks.PURPLE_STAINED_GLASS.getDefaultState(), 3);
                }
            }
        }
        if (saved.size() < 12) {
            for (SavedBlock block : saved) {
                if (sw.getBlockState(block.pos()).isOf(Blocks.PURPLE_STAINED_GLASS))
                    sw.setBlockState(block.pos(), block.state(), 3);
            }
            owner.sendMessage(Text.literal("§cBurada hapishane kurmak için yeterli alan yok."), true);
            return false;
        }
        DATA_PRISONS.put(target.getUuid(), new PrisonTask(sw, saved, center, 100, owner.getUuid()));
        owner.sendMessage(Text.literal("§d[VERİ] §fHedef 5 saniyeliğine 3×3×3 mor cam hapishaneye kapatıldı."), false);
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL, center.getX()+.5, center.getY()+.5, center.getZ()+.5, 75, 1.1, 1.1, 1.1, .06);
        sw.playSound(null, center, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0F, .65F);
        return true;
    }

    private static void tickDataPrisons(ServerWorld world) {
        Iterator<Map.Entry<UUID,PrisonTask>> iterator = DATA_PRISONS.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            PrisonTask prison = entry.getValue();
            if (prison.world() != world) continue;
            if (prison.ticks() <= 1) {
                for (SavedBlock block : prison.blocks()) {
                    if (world.getBlockState(block.pos()).isOf(Blocks.PURPLE_STAINED_GLASS))
                        world.setBlockState(block.pos(), block.state(), 3);
                }
                world.spawnParticles(ParticleTypes.PORTAL, prison.center().getX()+.5, prison.center().getY()+.5,
                        prison.center().getZ()+.5, 45, 1, 1, 1, .04);
                PlayerEntity owner = world.getPlayerByUuid(prison.owner());
                if (owner != null) owner.sendMessage(Text.literal("§d[VERİ] §fHapishane dağıldı; bloklar eski hâline döndü."), false);
                iterator.remove();
                continue;
            }
            world.spawnParticles(ParticleTypes.END_ROD, prison.center().getX()+.5, prison.center().getY()+.5,
                    prison.center().getZ()+.5, 3, .9, .9, .9, .01);
            entry.setValue(new PrisonTask(world, prison.blocks(), prison.center(), prison.ticks()-1, prison.owner()));
        }
    }

    public static boolean startGlitchGate(World world, PlayerEntity owner) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return false;
        if (GLITCH_GATES.containsKey(owner.getUuid())) {
            owner.sendMessage(Text.literal("§cZaten açık bir Glitch Kapın var."), true);
            return false;
        }
        // A three-wide, two-block-high vertical purple-glass gate appears three blocks ahead.
        Vec3d look = owner.getRotationVector();
        Vec3d forward = new Vec3d(look.x, 0, look.z);
        if (forward.lengthSquared() < 0.001) {
            forward = new Vec3d(owner.getHorizontalFacing().getOffsetX(), 0, owner.getHorizontalFacing().getOffsetZ());
        }
        forward = forward.normalize();
        Vec3d center = owner.getPos().add(forward.multiply(3.0));
        Vec3d right = new Vec3d(-forward.z, 0, forward.x).normalize();
        BlockPos base = BlockPos.ofFloored(center.x, owner.getY(), center.z);
        List<SavedBlock> saved = new ArrayList<>();
        for (int side = -1; side <= 1; side++) {
            for (int height = 0; height < 2; height++) {
                BlockPos pos = base.add((int)Math.round(right.x * side), height, (int)Math.round(right.z * side));
                BlockState old = sw.getBlockState(pos);
                if (!old.isAir() && !old.isReplaceable()) continue;
                if (old.hasBlockEntity()) continue;
                saved.add(new SavedBlock(pos.toImmutable(), old));
                sw.setBlockState(pos, Blocks.PURPLE_STAINED_GLASS.getDefaultState(), 3);
            }
        }
        if (saved.isEmpty()) {
            owner.sendMessage(Text.literal("§cÜç blok önünde portal açılacak uygun alan yok."), true);
            return false;
        }
        GLITCH_GATES.put(owner.getUuid(), new GlitchGate(sw, saved, center, 100, new HashSet<>(), null));
        owner.sendMessage(Text.literal("§d[GLITCH] §fPortal 3 blok önünde açıldı! İçinden geçerek rastgele güvenli bir konuma ışınlan."), false);
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y + 1, center.z, 65, .8, 1.0, .5, .08);
        sw.playSound(null, base, SoundEvents.BLOCK_PORTAL_TRIGGER, SoundCategory.PLAYERS, .9F, .8F);
        return true;
    }

    private static void tickGlitchGates(ServerWorld world) {
        Iterator<Map.Entry<UUID,GlitchGate>> iterator = GLITCH_GATES.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            GlitchGate gate = entry.getValue();
            if (gate.world() != world) continue;
            if (gate.ticks() <= 1) {
                for (SavedBlock block : gate.blocks()) {
                    if (world.getBlockState(block.pos()).isOf(Blocks.PURPLE_STAINED_GLASS))
                        world.setBlockState(block.pos(), block.state(), 3);
                }
                world.spawnParticles(ParticleTypes.PORTAL, gate.center().x, gate.center().y+1, gate.center().z, 35, .5, .8, .5, .05);
                iterator.remove();
                continue;
            }
            Vec3d sharedDestination=gate.destination();
            for (SavedBlock block : gate.blocks()) {
                var box = new net.minecraft.util.math.Box(block.pos());
                for (Entity entity : world.getOtherEntities(null, box,
                        e -> e.isAlive() && !gate.touched().contains(e.getUuid()))) {
                    if(sharedDestination==null) sharedDestination=findRandomSafeGateDestination(world,entity);
                    if(sharedDestination!=null) {
                        gate.touched().add(entity.getUuid());
                        entity.requestTeleport(sharedDestination.x,sharedDestination.y,sharedDestination.z);
                        if(entity instanceof ServerPlayerEntity player)
                            player.sendMessage(Text.literal("§d[GLITCH] §fKapıdaki ortak konuma gönderildin."),true);
                        world.spawnParticles(ParticleTypes.REVERSE_PORTAL,sharedDestination.x,sharedDestination.y+1,sharedDestination.z,30,.4,.7,.4,.06);
                        world.playSound(null,BlockPos.ofFloored(sharedDestination),SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                                SoundCategory.PLAYERS,.8F,.9F);
                    }
                }
            }
            world.spawnParticles(ParticleTypes.END_ROD,gate.center().x,gate.center().y+1,gate.center().z,2,.35,.55,.25,.01);
            entry.setValue(new GlitchGate(world,gate.blocks(),gate.center(),gate.ticks()-1,gate.touched(),sharedDestination));
        }
    }

    private static Vec3d findRandomSafeGateDestination(ServerWorld world, Entity entity) {
        for (int attempt = 0; attempt < 80; attempt++) {
            int x = entity.getBlockX() + world.getRandom().nextInt(129) - 64;
            int z = entity.getBlockZ() + world.getRandom().nextInt(129) - 64;
            BlockPos feet = world.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, world.getBottomY() + world.getHeight() - 1, z));
            if (feet.getY() <= world.getBottomY() || feet.getY()+1 >= world.getBottomY() + world.getHeight()) continue;
            BlockPos floor = feet.down();
            if (!world.getBlockState(feet).isAir() || !world.getBlockState(feet.up()).isAir()) continue;
            if (!world.getBlockState(floor).isSolidBlock(world, floor)) continue;
            if (!world.getBlockState(feet).getFluidState().isEmpty()
                    || !world.getBlockState(feet.up()).getFluidState().isEmpty()) continue;
            return new Vec3d(x + .5, feet.getY(), z + .5);
        }
        return null;
    }

    public static boolean startDimensionThief(World world, PlayerEntity owner, LivingEntity target) {
        if (world.isClient || !(world instanceof ServerWorld sw) || target == owner || !target.isAlive()) return false;
        if (STOLEN_ITEMS.containsKey(owner.getUuid())) return false;
        Hand hand = target.getMainHandStack().isEmpty() ? Hand.OFF_HAND : Hand.MAIN_HAND;
        ItemStack held = target.getStackInHand(hand);
        if (held.isEmpty()) {
            owner.sendMessage(Text.literal("§cHedefin elinde çalınabilecek bir eşya yok."), true);
            return false;
        }
        ItemStack stolen = held.copy();
        BlockPos returnPos = target.getBlockPos().toImmutable();
        target.setStackInHand(hand, ItemStack.EMPTY);
        owner.giveItemStack(stolen.copy());
        STOLEN_ITEMS.put(owner.getUuid(), new StolenItem(target.getUuid(), stolen, hand,
                returnPos, sw.getTime() + 200L, sw.getRegistryKey()));
        owner.sendMessage(Text.literal("§d[BOYUT] §fEşya 10 saniyeliğine sana aktarıldı."), false);
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY()+.8, target.getZ(), 35, .35, .55, .35, .06);
        sw.spawnParticles(ParticleTypes.END_ROD, owner.getX(), owner.getY()+1, owner.getZ(), 18, .25, .4, .25, .04);
        sw.playSound(null, target.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                SoundCategory.PLAYERS, .9F, .55F);
        return true;
    }

    private static void removeBorrowedStack(PlayerEntity owner, ItemStack borrowed) {
        int remaining = borrowed.getCount();
        for (int slot = 0; slot < owner.getInventory().size() && remaining > 0; slot++) {
            ItemStack stack = owner.getInventory().getStack(slot);
            if (stack.isEmpty() || !ItemStack.areItemsAndComponentsEqual(stack, borrowed)) continue;
            int take = Math.min(remaining, stack.getCount());
            stack.decrement(take);
            remaining -= take;
            if (stack.isEmpty()) owner.getInventory().setStack(slot, ItemStack.EMPTY);
        }
        owner.getInventory().markDirty();
    }

    private static void tickStolenItems(ServerWorld world) {
        Iterator<Map.Entry<UUID,StolenItem>> it = STOLEN_ITEMS.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            StolenItem stolen = entry.getValue();
            if (!world.getRegistryKey().equals(stolen.dimension()) || world.getTime() < stolen.dueTick()) continue;
            Entity found = world.getEntity(stolen.target());
            ItemStack returning = stolen.stack().copy();
            PlayerEntity owner = world.getPlayerByUuid(entry.getKey());
            // Remove the borrowed copy from the user's inventory before returning the original.
            // If the user consumed or dropped it, the saved original is still returned exactly once.
            if (owner != null) removeBorrowedStack(owner, stolen.stack());
            if (found instanceof LivingEntity target && target.isAlive()
                    && target.getStackInHand(stolen.hand()).isEmpty()) {
                target.setStackInHand(stolen.hand(), returning);
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY()+.8, target.getZ(), 28, .3, .5, .3, .05);
            } else {
                ItemEntity dropped = new ItemEntity(world, stolen.returnPos().getX()+.5,
                        stolen.returnPos().getY()+.5, stolen.returnPos().getZ()+.5, returning);
                dropped.setPickupDelay(10);
                world.spawnEntity(dropped);
            }
            if (owner != null) owner.sendMessage(Text.literal("§d[BOYUT] §fÇalınan eşya asıl sahibine geri döndü."), false);
            it.remove();
        }
    }

    public static boolean armDamageChain(PlayerEntity owner) {
        DAMAGE_CHAIN_ARMED.add(owner.getUuid());
        owner.sendMessage(Text.literal("§dGüç enjekte edildi."), false);
        return true;
    }

    public static boolean startLagTrap(World world, PlayerEntity owner) {
        if (world.isClient || !(world instanceof ServerWorld sw)) return false;
        LAG_TRAPS.put(owner.getUuid(), new LagTrap(sw,owner.getPos(),100));
        owner.sendMessage(Text.literal("§d[GLITCH] §f4×4 gecikme alanı etkinleştirildi."), false);
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL, owner.getX(), owner.getY()+.15, owner.getZ(),
                90, 2.0, .15, 2.0, .025);
        sw.playSound(null, owner.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                SoundCategory.PLAYERS, .8F, .65F);
        return true;
    }

    private static void tickLagTraps(ServerWorld world) {
        Iterator<Map.Entry<UUID,LagTrap>> it = LAG_TRAPS.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            LagTrap trap = entry.getValue();
            if(trap.world()!=world) continue;
            PlayerEntity owner = world.getPlayerByUuid(entry.getKey());
            if (owner == null || !owner.isAlive()) { it.remove(); continue; }
            Vec3d c = trap.center();
            // A 4x4 horizontal field, extending two blocks vertically.
            var area = new net.minecraft.util.math.Box(c.x-2, c.y-1, c.z-2, c.x+2, c.y+2, c.z+2);
            for (Entity entity : world.getOtherEntities(owner, area, e -> e instanceof LivingEntity living
                    && living.isAlive() && e != owner)) {
                LivingEntity target = (LivingEntity) entity;
                target.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                        net.minecraft.entity.effect.StatusEffects.SLOWNESS, 4, 4, false, false, true));
                int phase = (int)((world.getTime() / 4 + target.getId()) & 3);
                double[][] offsets = {{-1.35,0,-1.35},{1.35,0,-1.35},{1.35,0,1.35},{-1.35,0,1.35}};
                double[] o = offsets[phase];
                double y = Math.max(c.y, Math.min(c.y+1.0, target.getY()));
                target.requestTeleport(c.x+o[0], y, c.z+o[2]);
                target.setVelocity(0, 0, 0);
                target.velocityModified = true;
                if (world.getTime() % 4 == 0)
                    world.spawnParticles(ParticleTypes.REVERSE_PORTAL,target.getX(),target.getY()+.7,target.getZ(),5,.2,.35,.2,.015);
            }
            if (world.getTime() % 5 == 0) {
                for (int i=0;i<16;i++) {
                    double angle=i*Math.PI/8.0;
                    world.spawnParticles(ParticleTypes.END_ROD,c.x+Math.cos(angle)*2.0,c.y+.08,c.z+Math.sin(angle)*2.0,1,0,0,0,0);
                }
            }
            if (trap.ticks() <= 1) {
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL,c.x,c.y+.8,c.z,45,.8,.7,.8,.04);
                it.remove();
            } else {
                entry.setValue(new LagTrap(world,trap.center(),trap.ticks()-1));
            }
        }
    }

    public static boolean scheduleDelayedStrike(World world, LivingEntity target) {
        if(world.isClient || !(world instanceof ServerWorld sw) || !target.isAlive()) return false;
        DELAYED.put(target.getUuid(),new DelayedTask(target.getUuid(),sw.getTime()+40));
        sw.spawnParticles(ParticleTypes.REVERSE_PORTAL,target.getX(),target.getY()+1,target.getZ(),40,.3,.5,.3,.04);
        sw.spawnParticles(ParticleTypes.END_ROD,target.getX(),target.getY()+1,target.getZ(),12,.2,.4,.2,.02);
        return true;
    }

    private static void tickDelayed(ServerWorld world) {
        Iterator<Map.Entry<UUID,DelayedTask>> it=DELAYED.entrySet().iterator();
        while(it.hasNext()) {
            var entry=it.next();
            Entity entity=world.getEntity(entry.getKey());
            if(entity==null) continue;
            if(!(entity instanceof LivingEntity target) || !target.isAlive()) { it.remove(); continue; }
            if(world.getTime()>=entry.getValue().dueTick()) {
                target.damage(world,world.getDamageSources().magic(),6.0F);
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL,target.getX(),target.getY()+.8,target.getZ(),55,.45,.6,.45,.12);
                world.playSound(null,target.getBlockPos(),SoundEvents.ENTITY_PLAYER_ATTACK_CRIT,SoundCategory.PLAYERS,1.0F,.7F);
                it.remove();
            }
        }
    }

    public static boolean startRealityAnchor(World world, PlayerEntity owner) {
        if (world.isClient || !(world instanceof ServerWorld) || ANCHORS.containsKey(owner.getUuid())) return false;
        boolean wasInvulnerable=owner.isInvulnerable();
        ANCHORS.put(owner.getUuid(),new AnchorTask(owner.getPos(),owner.getYaw(),owner.getPitch(),100,wasInvulnerable));
        owner.setInvulnerable(true);
        owner.setVelocity(Vec3d.ZERO);
        owner.velocityModified=true;
        owner.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.SLOWNESS,105,200,false,false,false));
        owner.sendMessage(Text.literal("§5Gerçeklik Çapası etkin: 5 saniye boyunca sabitlendin."),true);
        return true;
    }

    private static void tickAnchors(ServerWorld world) {
        Iterator<Map.Entry<UUID,AnchorTask>> it=ANCHORS.entrySet().iterator();
        while(it.hasNext()) {
            var entry=it.next();
            PlayerEntity player=world.getPlayerByUuid(entry.getKey());
            if(player==null) continue;
            AnchorTask task=entry.getValue();
            if(task.ticks()<=1) {
                player.setInvulnerable(task.wasInvulnerable());
                var effect=player.getStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS);
                if(effect!=null && effect.getAmplifier()==200)
                    player.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS);
                player.sendMessage(Text.literal("§dGerçeklik Çapası sona erdi."),true);
                it.remove();
                continue;
            }
            player.requestTeleport(task.position().x,task.position().y,task.position().z);
            player.setYaw(task.yaw());
            player.setPitch(task.pitch());
            player.setHeadYaw(task.yaw());
            player.setBodyYaw(task.yaw());
            player.setVelocity(Vec3d.ZERO);
            player.velocityModified=true;
            player.setSneaking(false);
            player.setSprinting(false);
            player.setInvulnerable(true);
            entry.setValue(new AnchorTask(task.position(),task.yaw(),task.pitch(),task.ticks()-1,task.wasInvulnerable()));
        }
    }

    public static void markTemporaryMatterBlock(World world, BlockPos pos, BlockState original) {
        if (!(world instanceof ServerWorld sw)) return;
        TEMP_MATTER_BLOCKS.put(pos.toImmutable(),new TemporaryMatterBlock(sw,original,sw.getTime()+100L));
    }

    private static void tickMatterBlocks(ServerWorld world) {
        Iterator<Map.Entry<BlockPos,TemporaryMatterBlock>> it=TEMP_MATTER_BLOCKS.entrySet().iterator();
        while(it.hasNext()) {
            var entry=it.next();
            TemporaryMatterBlock block=entry.getValue();
            if(block.world()!=world || world.getTime()<block.dueTick()) continue;
            BlockPos restorePos=entry.getKey();
            if(!world.isChunkLoaded(restorePos)) continue;
            world.setBlockState(restorePos,block.original(),3);
            it.remove();
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL,entry.getKey().getX()+.5,
                    entry.getKey().getY()+.5,entry.getKey().getZ()+.5,8,.15,.2,.15,.02);
        }
    }

    public static boolean startInfiniteStairs(World world, PlayerEntity owner) {
        if (world.isClient || !(world instanceof ServerWorld)) return false;
        if (STAIRS.containsKey(owner.getUuid())) return false;
        STAIRS.put(owner.getUuid(),new StairTask((ServerWorld)world,0,0,List.of()));
        return true;
    }

    private static void tickStairs(ServerWorld world) {
        Iterator<Map.Entry<UUID,StairTask>> it=STAIRS.entrySet().iterator();
        while(it.hasNext()) {
            var entry=it.next();
            PlayerEntity player=world.getPlayerByUuid(entry.getKey());
            StairTask task=entry.getValue();
            if(task.world()!=world) continue;
            if(player==null || !player.isAlive() || task.ticks()>=100) {
                restoreTemporaryGlass(world,task.previous());
                it.remove();
                continue;
            }
            // Rebuild the 3x3 platform every server tick directly beneath the player's feet.
            // Restore only the exact blocks this power placed; water/replaceable states are preserved.
            restoreTemporaryGlass(world,task.previous());
            BlockPos center=BlockPos.ofFloored(player.getX(),player.getY(),player.getZ()).down();
            List<SavedBlock> placed=new ArrayList<>();
            boolean valid=true;
            for(int x=-1;x<=1;x++) for(int z=-1;z<=1;z++) {
                BlockPos pos=center.add(x,0,z);
                BlockState old=world.getBlockState(pos);
                if (old.hasBlockEntity()) { valid=false; break; }
                placed.add(new SavedBlock(pos.toImmutable(),old));
            }
            if(!valid) {
                restoreTemporaryGlass(world,placed);
                it.remove();
                continue;
            }
            for(SavedBlock saved:placed) {
                markTemporaryMatterBlock(world,saved.pos(),saved.state());
                world.setBlockState(saved.pos(),Blocks.PURPLE_STAINED_GLASS.getDefaultState(),3);
            }
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL,player.getX(),player.getY()-0.05,player.getZ(),5,.7,.05,.7,.01);
            entry.setValue(new StairTask(world,task.ticks()+1,task.step(),placed));
        }
    }

    private static void restoreTemporaryGlass(ServerWorld world,List<SavedBlock> blocks) {
        for(SavedBlock saved:blocks) {
            if(!world.isChunkLoaded(saved.pos())) continue;
            world.setBlockState(saved.pos(),saved.state(),3);
            TEMP_MATTER_BLOCKS.remove(saved.pos());
        }
    }

    private static void tickLeaps(ServerWorld world){
        Iterator<Map.Entry<UUID,LeapTask>> it=LEAPS.entrySet().iterator();
        while(it.hasNext()){
            var entry=it.next(); PlayerEntity player=world.getPlayerByUuid(entry.getKey()); LeapTask task=entry.getValue();
            // This tick callback runs in every dimension; only the owner's current
            // world should advance or finish the leap sequence.
            if(player==null) continue;
            if(!player.isAlive()){it.remove();continue;}
            int tick=task.ticks()+1; int phase=task.phase();
            if(tick>=3){
                if(phase<6){
                    double targetY=task.origin().y + ((phase%2==0)?3.0:0.0);
                    BlockPos feet=BlockPos.ofFloored(player.getX(),targetY,player.getZ());
                    if(world.getBlockState(feet).isAir() && world.getBlockState(feet.up()).isAir()){
                        player.requestTeleport(player.getX(),targetY,player.getZ());
                        world.spawnParticles(ParticleTypes.REVERSE_PORTAL,player.getX(),targetY+1,player.getZ(),24,.35,.5,.35,.08);
                    }
                    phase++;
                } else {
                    player.requestTeleport(task.origin().x,task.origin().y,task.origin().z);
                    world.spawnParticles(ParticleTypes.PORTAL,task.origin().x,task.origin().y+1,task.origin().z,45,.45,.6,.45,.1);
                    it.remove(); continue;
                }
                entry.setValue(new LeapTask(task.origin(),phase,0));
            } else entry.setValue(new LeapTask(task.origin(),phase,tick));
        }
    }

    private static void tickPickaxes(ServerWorld world){
        Iterator<Map.Entry<UUID,Integer>> it=PICKAXE_LIFETIMES.entrySet().iterator();
        while(it.hasNext()){
            var entry=it.next();
            PlayerEntity player=world.getPlayerByUuid(entry.getKey());
            // This method runs once per dimension. Do not consume the timer or
            // discard it while the owner is in another dimension.
            if(player==null) continue;
            int left=entry.getValue()-1;
            if(left<=0){
                for(int slot=0;slot<player.getInventory().size();slot++){
                    ItemStack stack=player.getInventory().getStack(slot);
                    if(isVoidPickaxe(stack)) player.getInventory().setStack(slot,ItemStack.EMPTY);
                }
                player.getInventory().markDirty();
                player.sendMessage(Text.literal("§5[HİÇLİK KAZISI] §fHiçlik Kazması süresi doldu."),true);
                it.remove();
            }else entry.setValue(left);
        }
    }

    private static void tickCube(ServerWorld world,ItemEntity cube){
        if(!LIFETIMES.containsKey(cube.getUuid())){cube.discard();return;}
        PlayerEntity owner=owner(world,cube);
        if(owner==null||!owner.isAlive()){cube.discard();LIFETIMES.remove(cube.getUuid());return;}
        Vec3d velocity=cube.getVelocity();
        if(velocity.lengthSquared()<.001){cube.discard();LIFETIMES.remove(cube.getUuid());return;}
        Vec3d next=cube.getPos().add(velocity);
        var nextBox=cube.getBoundingBox().offset(velocity).expand(.18);
        LivingEntity hit=world.getOtherEntities(cube,nextBox,
                e->e instanceof LivingEntity l&&l.isAlive()&&e!=owner)
                .stream().filter(e->e instanceof LivingEntity).map(e->(LivingEntity)e).findFirst().orElse(null);
        boolean hitBlock=!world.getBlockState(BlockPos.ofFloored(next)).isAir();
        if(hit!=null||hitBlock){
            for(Entity e:world.getOtherEntities(cube,nextBox.expand(2.5),
                    q->q instanceof LivingEntity l&&l.isAlive()&&q!=owner)){
                LivingEntity living=(LivingEntity)e;
                living.damage(world,world.getDamageSources().magic(),8.0F);
                Vec3d away=living.getPos().subtract(next).normalize();
                living.addVelocity(away.x*.7,.35,away.z*.7);
            }
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL,next.x,next.y,next.z,75,.8,.8,.8,.18);
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,next.x,next.y,next.z,40,.6,.6,.6,.12);
            world.playSound(null,BlockPos.ofFloored(next),SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                    SoundCategory.PLAYERS,1.2F,.8F);
            cube.discard();LIFETIMES.remove(cube.getUuid());return;
        }
        cube.refreshPositionAfterTeleport(next.x,next.y,next.z);
        if(world.getTime()%2==0){
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL,cube.getX(),cube.getY(),cube.getZ(),4,.12,.12,.12,.03);
            world.spawnParticles(ParticleTypes.END_ROD,cube.getX(),cube.getY(),cube.getZ(),1,.04,.04,.04,.01);
        }
        if(!countdown(cube))cube.discard();
    }

    private static void tickClone(ServerWorld world,CopyCloneEntity clone){
        if(!alive(clone))return;
        PlayerEntity owner=owner(world,clone);
        if(owner==null||!owner.isAlive()){clone.discard();LIFETIMES.remove(clone.getUuid());return;}

        // The full-size clone only retaliates against the owner's current combat target,
        // the entity currently attacking its owner, or an entity that directly hit the clone.
        LivingEntity target=owner.getAttacking();
        if(!validCloneTarget(target,owner,clone))target=owner.getAttacker();
        if(!validCloneTarget(target,owner,clone))target=clone.getAttacker();
        if(validCloneTarget(target,owner,clone)){
            clone.setTarget(target);
            clone.getNavigation().startMovingTo(target,1.25);
        }else{
            clone.setTarget(null);
            clone.getNavigation().stop();
            if(clone.squaredDistanceTo(owner)>4)clone.getNavigation().startMovingTo(owner,1.15);
        }
        if(world.getTime()%4==0){
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL,clone.getX(),clone.getY()+.9,clone.getZ(),3,.28,.55,.28,.01);
            world.spawnParticles(ParticleTypes.END_ROD,clone.getX(),clone.getY()+1,clone.getZ(),1,.22,.48,.22,.005);
        }
        if(!countdown(clone)){
            world.spawnParticles(ParticleTypes.PORTAL,clone.getX(),clone.getY()+.9,clone.getZ(),35,.35,.8,.35,.08);
            clone.discard();
        }
    }

    private static boolean validCloneTarget(LivingEntity target,PlayerEntity owner,CopyCloneEntity clone){
        return target!=null&&target.isAlive()&&target!=owner&&target!=clone
                &&!(target instanceof CopyCloneEntity)
                &&!target.getCommandTags().contains(CLONE_TAG)
                &&!target.getCommandTags().contains(MINI_COPY_TAG);
    }

    private static void tickTasks(ServerWorld world){
        Iterator<Map.Entry<UUID,Task>> it=TASKS.entrySet().iterator();
        while(it.hasNext()){
            var entry=it.next(); Entity e=world.getEntity(entry.getKey()); Task t=entry.getValue();
            PlayerEntity owner=world.getPlayerByUuid(t.owner());
            // TASKS is shared by all dimensions. A missing entity in this world
            // belongs to another world (or is temporarily unloaded), so do not
            // accidentally erase its active task here.
            if(e==null)continue;
            if(!(e instanceof LivingEntity target)||!target.isAlive()||owner==null||!owner.isAlive()||t.ticks()<=0){it.remove();continue;}
            if(t.kind().equals("gravity")){
                Vec3d delta=owner.getPos().add(0,.8,0).subtract(target.getPos());
                if(delta.length()>1.25){
                    Vec3d step=delta.normalize().multiply(Math.min(.38,delta.length()));
                    target.requestTeleport(target.getX()+step.x,target.getY()+step.y,target.getZ()+step.z);
                }else{
                    Vec3d side=owner.getRotationVector().rotateY((float)Math.PI/2).normalize().multiply(.9);
                    target.requestTeleport(owner.getX()+side.x,owner.getY(),owner.getZ()+side.z);
                }
                if(world.getTime()%5==0)world.spawnParticles(ParticleTypes.REVERSE_PORTAL,target.getX(),target.getY()+.8,target.getZ(),3,.15,.3,.15,.01);
            }else if(t.kind().equals("control")){
                Vec3d look=owner.getRotationVector().normalize().multiply(.38);
                target.setVelocity(look.x,look.y,look.z);target.velocityModified=true;
                if(world.getTime()%5==0)world.spawnParticles(ParticleTypes.END_ROD,target.getX(),target.getY()+.8,target.getZ(),2,.2,.3,.2,.01);
                if(t.ticks()==1){
                    world.spawnParticles(ParticleTypes.EXPLOSION,target.getX(),target.getY()+target.getHeight()*.5,target.getZ(),3,.25,.35,.25,.04);
                    world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,target.getX(),target.getY()+target.getHeight()*.5,target.getZ(),32,.4,.5,.4,.07);
                    target.damage(world,world.getDamageSources().magic(),4.0F);
                    Vec3d burst=target.getPos().subtract(owner.getPos()).normalize();
                    target.setVelocity(burst.x*1.15,.65,burst.z*1.15);
                    target.velocityModified=true;
                    world.playSound(null,target.getBlockPos(),SoundEvents.ENTITY_GENERIC_EXPLODE.value(),SoundCategory.PLAYERS,.8F,1.25F);
                }
            }else if(t.kind().equals("pixel")){
                int elapsed=70-t.ticks();
                if(elapsed<50){
                    BlockPos above=BlockPos.ofFloored(target.getX(),target.getY()+target.getHeight()+.08,target.getZ());
                    if(world.getBlockState(above).isAir()){
                        target.requestTeleport(target.getX(),target.getY()+.06,target.getZ());
                    }
                    if(elapsed%4==0)world.spawnParticles(ParticleTypes.REVERSE_PORTAL,target.getX(),target.getY()+.8,target.getZ(),5,.25,.35,.25,.02);
                }
                if(elapsed==50){
                    target.setVelocity(t.direction().x*1.7,.18,t.direction().z*1.7);
                    target.velocityModified=true;
                    target.damage(world,world.getDamageSources().magic(),20.0F);
                    world.spawnParticles(ParticleTypes.REVERSE_PORTAL,target.getX(),target.getY()+.8,target.getZ(),65,.5,.7,.5,.15);
                    world.playSound(null,target.getBlockPos(),SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK,SoundCategory.PLAYERS,1.3F,.65F);
                }
                if(elapsed>=50&&elapsed<=66&&target.horizontalCollision){
                    int broken=0;
                    Vec3d d=t.direction();
                    for(int i=1;i<=5&&broken<5;i++){
                        BlockPos pos=BlockPos.ofFloored(target.getX()+d.x*i,target.getY()+.5,target.getZ()+d.z*i);
                        BlockState state=world.getBlockState(pos);
                        if(!state.isAir()&&state.getHardness(world,pos)>=0&&!state.hasBlockEntity()){
                            if(world.breakBlock(pos,true,target))broken++;
                        }
                    }
                }
            }
            TASKS.put(entry.getKey(),new Task(t.owner(),t.ticks()-1,t.kind(),t.direction(),t.broken()));
        }
    }

    private static void tickBarriers(ServerWorld world){
        Iterator<Barrier> it=BARRIERS.iterator();
        while(it.hasNext()){
            Barrier b=it.next();
            if(b.world()!=world)continue;
            if(b.ticks()<=1){
                for(SavedBlock s:b.blocks())world.setBlockState(s.pos(),s.state(),3);
                world.playSound(null,b.blocks().isEmpty()?BlockPos.ORIGIN:b.blocks().get(0).pos(),
                        SoundEvents.BLOCK_GLASS_BREAK,SoundCategory.BLOCKS,.8F,1.3F);
                it.remove();
            }else{
                int index=BARRIERS.indexOf(b);
                BARRIERS.set(index,new Barrier(b.world(),b.blocks(),b.ticks()-1));
            }
        }
    }

    private static boolean countdown(Entity e){
        int n=LIFETIMES.getOrDefault(e.getUuid(),300)-1;
        if(n<=0){LIFETIMES.remove(e.getUuid());return false;}
        LIFETIMES.put(e.getUuid(),n);return true;
    }
    private static boolean alive(Entity e){return LIFETIMES.containsKey(e.getUuid());}
    private static PlayerEntity owner(ServerWorld w,Entity e){
        for(String tag:e.getCommandTags())if(tag.startsWith("owner:")){
            try{return w.getPlayerByUuid(UUID.fromString(tag.substring(6)));}catch(IllegalArgumentException ignored){return null;}
        }return null;
    }
    private static LivingEntity taggedTarget(ServerWorld w,Entity e){
        for(String tag:e.getCommandTags())if(tag.startsWith("target:")){
            try{Entity found=w.getEntity(UUID.fromString(tag.substring(7)));if(found instanceof LivingEntity l)return l;}
            catch(IllegalArgumentException ignored){return null;}
        }return null;
    }
    private static LivingEntity nearestTarget(ServerWorld w,PlayerEntity owner,double range){
        return w.getEntitiesByClass(LivingEntity.class,owner.getBoundingBox().expand(range),
                e->e!=owner&&e.isAlive()&&!e.isTeammate(owner))
                .stream().min(Comparator.comparingDouble(owner::squaredDistanceTo)).orElse(null);
    }
    private static void particles(World world,net.minecraft.particle.SimpleParticleType type,double x,double y,double z,int count){
        if(world instanceof ServerWorld sw)sw.spawnParticles(type,x,y,z,count,.35,.55,.35,.08);
    }
}