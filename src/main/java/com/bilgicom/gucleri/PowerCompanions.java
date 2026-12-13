package com.bilgicom.gucleri;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.ZombieEntity;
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

import java.util.*;

public final class PowerCompanions {
    private static final String CUBE_TAG="1829_glitch_cube";
    private static final String CLONE_TAG="1829_copy_clone";
    private static final Map<UUID,Integer> LIFETIMES=new HashMap<>();
    private static final Map<UUID,Task> TASKS=new HashMap<>();
    private static final List<Barrier> BARRIERS=new ArrayList<>();

    private record Task(UUID owner,int ticks,String kind,Vec3d direction,int broken) {}
    private record SavedBlock(BlockPos pos,BlockState state) {}
    private record Barrier(ServerWorld world,List<SavedBlock> blocks,int ticks) {}

    private PowerCompanions(){}

    public static void register(){
        ServerTickEvents.END_WORLD_TICK.register(PowerCompanions::tick);
        UseEntityCallback.EVENT.register((player,world,hand,entity,hit)->{
            if(world.isClient||hand!=Hand.MAIN_HAND||!(entity instanceof LivingEntity target))return ActionResult.PASS;
            if(!player.getStackInHand(hand).isOf(GucleriMod.GLITCH_KUPU))return ActionResult.PASS;
            var cubes=world.getEntitiesByClass(ItemEntity.class,player.getBoundingBox().expand(24),
                    e->e.getCommandTags().contains(CUBE_TAG)&&e.getCommandTags().contains("owner:"+player.getUuid()));
            if(cubes.isEmpty())return ActionResult.PASS;
            ItemEntity cube=cubes.get(0);
            cube.getCommandTags().stream().filter(t->t.startsWith("target:")).toList().forEach(cube::removeCommandTag);
            cube.addCommandTag("target:"+target.getUuid());
            player.sendMessage(Text.literal("§dGlitch Küpü yeni hedefini seçti!"),true);
            return ActionResult.SUCCESS;
        });
    }

    public static boolean summonCube(World world,PlayerEntity owner){
        if(world.isClient||!(world instanceof ServerWorld sw))return false;
        LivingEntity target=nearestTarget(sw,owner,18);
        if(target==null)return false;
        ItemEntity cube=new ItemEntity(sw,owner.getX(),owner.getY()+1.2,owner.getZ(),
                new ItemStack(GucleriMod.GLITCH_KUPU));
        cube.setNoGravity(true);
        cube.setPickupDelay(1200);
        cube.addCommandTag(CUBE_TAG);
        cube.addCommandTag("owner:"+owner.getUuid());
        cube.addCommandTag("target:"+target.getUuid());
        sw.spawnEntity(cube);
        LIFETIMES.put(cube.getUuid(),120);
        return true;
    }

    public static boolean summonClone(World world,PlayerEntity owner){
        if(world.isClient||!(world instanceof ServerWorld sw))return false;
        ZombieEntity clone=new ZombieEntity(sw);
        clone.refreshPositionAndAngles(owner.getX()+1.2,owner.getY(),owner.getZ()+.5,owner.getYaw(),0);
        clone.setBaby(false);
        clone.setCustomName(Text.literal("Kopya Klon"));
        clone.setCustomNameVisible(false);
        clone.setPersistent();
        clone.setCanPickUpLoot(false);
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
        TASKS.put(target.getUuid(),new Task(owner.getUuid(),38,"pixel",backward,0));
        target.setVelocity(0,1.05,0);
        target.velocityModified=true;
        target.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                net.minecraft.entity.effect.StatusEffects.SLOW_FALLING,18,0));
        particles(world,ParticleTypes.REVERSE_PORTAL,target.getX(),target.getY()+.7,target.getZ(),45);
    }

    public static boolean makeTemporaryBarrier(World world,PlayerEntity owner){
        if(world.isClient||!(world instanceof ServerWorld sw))return false;
        BlockPos center=owner.getBlockPos();
        List<BlockPos> positions=new ArrayList<>();
        positions.add(center); positions.add(center.up());
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
            if(dx==0&&dz==0)continue;
            positions.add(center.add(dx,0,dz));
        }
        List<SavedBlock> saved=new ArrayList<>();
        for(BlockPos pos:positions){
            BlockState old=sw.getBlockState(pos);
            if(old.isOf(Blocks.BEDROCK)||old.getHardness(sw,pos)<0)continue;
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
        for(ItemEntity cube:world.getEntitiesByClass(ItemEntity.class,new net.minecraft.util.math.Box(
                -3.0E7,-2048,-3.0E7,3.0E7,2048,3.0E7),e->e.getCommandTags().contains(CUBE_TAG)))tickCube(world,cube);
        for(ZombieEntity clone:world.getEntitiesByClass(ZombieEntity.class,new net.minecraft.util.math.Box(
                -3.0E7,-2048,-3.0E7,3.0E7,2048,3.0E7),e->e.getCommandTags().contains(CLONE_TAG)))tickClone(world,clone);
        tickTasks(world);
        tickBarriers(world);
    }

    private static void tickCube(ServerWorld world,ItemEntity cube){
        if(!LIFETIMES.containsKey(cube.getUuid())){cube.discard();return;}
        PlayerEntity owner=owner(world,cube);
        if(owner==null||!owner.isAlive()){cube.discard();LIFETIMES.remove(cube.getUuid());return;}
        LivingEntity target=taggedTarget(world,cube);
        if(target==null||!target.isAlive())target=nearestTarget(world,owner,24);
        if(target==null){cube.discard();LIFETIMES.remove(cube.getUuid());return;}
        if(!cube.getCommandTags().contains("target:"+target.getUuid())){
            cube.getCommandTags().stream().filter(t->t.startsWith("target:")).toList().forEach(cube::removeCommandTag);
            cube.addCommandTag("target:"+target.getUuid());
        }
        Vec3d delta=target.getBoundingBox().getCenter().subtract(cube.getPos());
        double distance=delta.length();
        if(distance<1.0){
            for(Entity e:world.getOtherEntities(cube,cube.getBoundingBox().expand(2.5),
                    q->q instanceof LivingEntity l&&l.isAlive())){
                ((LivingEntity)e).damage(world,world.getDamageSources().magic(),8);
                Vec3d away=e.getPos().subtract(cube.getPos()).normalize();
                e.addVelocity(away.x*.65,.35,away.z*.65);
            }
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL,cube.getX(),cube.getY(),cube.getZ(),70,.8,.8,.8,.18);
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,cube.getX(),cube.getY(),cube.getZ(),35,.6,.6,.6,.12);
            world.playSound(null,cube.getBlockPos(),SoundEvents.ENTITY_GENERIC_EXPLODE.value(),SoundCategory.PLAYERS,1.2F,.8F);
            cube.discard();LIFETIMES.remove(cube.getUuid());return;
        }
        Vec3d step=delta.normalize().multiply(Math.min(.52,distance));
        cube.refreshPositionAfterTeleport(cube.getX()+step.x,cube.getY()+step.y,cube.getZ()+step.z);
        if(world.getTime()%2==0){
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL,cube.getX(),cube.getY(),cube.getZ(),5,.12,.12,.12,.03);
            world.spawnParticles(ParticleTypes.END_ROD,cube.getX(),cube.getY(),cube.getZ(),1,.04,.04,.04,.01);
        }
        if(!countdown(cube))cube.discard();
    }

    private static void tickClone(ServerWorld world,ZombieEntity clone){
        if(!alive(clone))return;
        PlayerEntity owner=owner(world,clone);
        if(owner==null||!owner.isAlive()){clone.discard();LIFETIMES.remove(clone.getUuid());return;}
        clone.setFireTicks(0);
        clone.extinguish();
        LivingEntity target=owner.getAttacking();
        if(target==null||!target.isAlive())target=owner.getAttacker();
        if(target!=null&&target.isAlive()&&target!=owner){
            clone.setTarget(target);clone.getNavigation().startMovingTo(target,1.25);
        }else{
            clone.setTarget(null);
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

    private static void tickTasks(ServerWorld world){
        Iterator<Map.Entry<UUID,Task>> it=TASKS.entrySet().iterator();
        while(it.hasNext()){
            var entry=it.next(); Entity e=world.getEntity(entry.getKey()); Task t=entry.getValue();
            PlayerEntity owner=world.getPlayerByUuid(t.owner());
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
            }else if(t.kind().equals("pixel")){
                int elapsed=38-t.ticks();
                if(elapsed==18){
                    target.setVelocity(t.direction().x*1.7,.18,t.direction().z*1.7);
                    target.velocityModified=true;
                    target.damage(world,world.getDamageSources().magic(),20.0F);
                    world.spawnParticles(ParticleTypes.REVERSE_PORTAL,target.getX(),target.getY()+.8,target.getZ(),65,.5,.7,.5,.15);
                    world.playSound(null,target.getBlockPos(),SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK,SoundCategory.PLAYERS,1.3F,.65F);
                }
                if(elapsed>=18&&elapsed<=34&&target.horizontalCollision){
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