package com.bilgicom.gucleri;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import java.util.*;

public final class V04PowerAbilities {
    private V04PowerAbilities() {}
    private record Spirit(UUID owner, UUID target, int age) {}
    private record Shards(UUID owner, UUID target, int age, int hits) {}
    private record Capsule(UUID target, Vec3d origin, boolean wasInvulnerable, int age) {}
    private record Crystal(BlockPos pos, long expires, UUID target, int age) {}
    private record Hands(UUID owner, int age) {}
    private record Vanish(UUID target, boolean wasInvulnerable, int age) {}
    private record SoulThief(UUID owner, UUID target, int age) {}
    private record SoulPrison(Vec3d velocity, boolean aiDisabled, int age) {}
    private record Freeze(UUID owner, Vec3d center, int age) {}
    private static final Map<UUID,Spirit> SPIRITS=new HashMap<>();
    private static final Map<UUID,Shards> SHARDS=new HashMap<>();
    private static final Map<UUID,Long> SOUL_ECHO_LIFETIMES=new HashMap<>();
    private static final Map<UUID,Capsule> CAPSULES=new HashMap<>();
    private static final Map<UUID,Crystal> CRYSTALS=new HashMap<>();
    private static final Map<UUID,Map<BlockPos,BlockState>> CRYSTAL_SHELLS=new HashMap<>();
    private static final Map<UUID,Hands> HANDS=new HashMap<>();
    private static final Map<UUID,Vanish> VANISHES=new HashMap<>();
    private static final Map<UUID,SoulThief> SOUL_THIEVES=new HashMap<>();
    private static final Map<UUID,SoulPrison> SOUL_PRISONS=new HashMap<>();
    private static final Map<UUID,Freeze> FREEZES=new HashMap<>();
    private static final Map<UUID,UUID> SOUL_LINKS=new HashMap<>();
    private static final Map<UUID,Vec3d> FROZEN_VELOCITIES=new HashMap<>();
    private static final Map<UUID,Boolean> FROZEN_AI_STATES=new HashMap<>();

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(V04PowerAbilities::tick);
        ServerLivingEntityEvents.AFTER_DAMAGE.register((target, source, base, taken, blocked) -> {
            if(blocked || taken<=0) return;
            UUID linked=SOUL_LINKS.get(target.getUuid());
            if(linked==null || !(target.getWorld() instanceof ServerWorld sw)) return;
            Entity other=sw.getEntity(linked);
            if(other instanceof LivingEntity living && living.isAlive())
                living.damage(sw,sw.getDamageSources().magic(),taken*.5F);
        });
    }

    private static LivingEntity target(World world, PlayerEntity player, double range) {
        Vec3d start=player.getCameraPosVec(1), end=start.add(player.getRotationVector().multiply(range));
        return world.getOtherEntities(player,player.getBoundingBox().stretch(player.getRotationVector().multiply(range)).expand(1),
                e->e instanceof LivingEntity l && l.isAlive() && e!=player).stream()
                .map(e->(LivingEntity)e).filter(e->e.getBoundingBox().expand(.3).raycast(start,end).isPresent())
                .min(Comparator.comparingDouble(player::squaredDistanceTo)).orElse(null);
    }
    private static boolean server(World w){return !w.isClient && w instanceof ServerWorld;}
    private static void burst(ServerWorld w, Vec3d p, int count) {
        w.spawnParticles(ParticleTypes.REVERSE_PORTAL,p.x,p.y,p.z,count,.45,.6,.45,.08);
        w.spawnParticles(ParticleTypes.ELECTRIC_SPARK,p.x,p.y,p.z,Math.max(4,count/2),.35,.5,.35,.06);
        w.playSound(null,BlockPos.ofFloored(p),SoundEvents.ENTITY_GENERIC_EXPLODE.value(),SoundCategory.PLAYERS,.8F,1.15F);
    }

    // A travelling purple wisp steals the target's movement for five seconds.
    public static boolean soulThief(World w, PlayerEntity owner) {
        if(!server(w)) return false;
        LivingEntity target=target(w,owner,20);
        if(target==null) {
            owner.sendMessage(Text.literal("§c20 blok içinde baktığın bir canlı yok."),true);
            return false;
        }
        if(SOUL_THIEVES.values().stream().anyMatch(s->s.owner().equals(owner.getUuid()))) return false;
        SOUL_THIEVES.put(owner.getUuid(),new SoulThief(owner.getUuid(),target.getUuid(),0));
        owner.sendMessage(Text.literal("§5Ruh Hırsızı hedefe doğru gönderildi."),true);
        w.playSound(null,owner.getBlockPos(),SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,SoundCategory.PLAYERS,.8F,.65F);
        return true;
    }

    // 1: Seven sequential dimensional shards.
    public static boolean dimensionShards(World w, PlayerEntity owner) {
        if(!server(w)) return false; LivingEntity t=target(w,owner,18); if(t==null)return false;
        SHARDS.put(owner.getUuid(),new Shards(owner.getUuid(),t.getUuid(),0,0));
        return true;
    }

    // 2: A spectral wisp travels from the caster and detonates on contact.
    public static boolean shadowVerdict(World w, PlayerEntity owner) {
        if(!server(w))return false; LivingEntity t=target(w,owner,20); if(t==null)return false;
        SPIRITS.put(owner.getUuid(),new Spirit(owner.getUuid(),t.getUuid(),0));
        owner.sendMessage(Text.literal("§5Gölge ruhu hedefe gönderildi."),true); return true;
    }

    // 3: Damage to the spectral mark is echoed to its original body.
    public static boolean soulChain(World w, PlayerEntity owner) {
        if(!server(w))return false; LivingEntity t=target(w,owner,18); if(t==null)return false;
        CopyCloneEntity echo=GucleriMod.COPY_CLONE_TYPE.create((ServerWorld)w,net.minecraft.entity.SpawnReason.MOB_SUMMONED);
        if(echo==null)return false;
        echo.refreshPositionAndAngles(t.getX()+.7,t.getY(),t.getZ()+.7,t.getYaw(),0);
        echo.setAiDisabled(true);
        var scale=echo.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.SCALE);
        if(scale!=null)scale.setBaseValue(.55);
        echo.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.MAX_HEALTH).setBaseValue(6.0);
        echo.setHealth(6.0F);
        echo.setCustomName(Text.literal("§dRuh Yankısı"));
        echo.setCustomNameVisible(false);
        echo.addCommandTag("1829_soul_echo");
        if(!((ServerWorld)w).spawnEntity(echo))return false;
        SOUL_LINKS.put(echo.getUuid(),t.getUuid());
        SOUL_ECHO_LIFETIMES.put(echo.getUuid(),((ServerWorld)w).getTime()+120L);
        ((ServerWorld)w).spawnParticles(ParticleTypes.SOUL,t.getX(),t.getY()+1,t.getZ(),32,.4,.6,.4,.04);
        owner.sendMessage(Text.literal("§5Ruh yankısı oluşturuldu. Ona verilen hasarın yarısı asıl hedefe aktarılır."),true);
        return true;
    }

    // 4: Target is safely lifted, blinded, then returned to the detonation point.
    public static boolean skyCapsule(World w, PlayerEntity owner) {
        if(!server(w))return false; LivingEntity t=target(w,owner,18); if(t==null)return false;
        CAPSULES.put(t.getUuid(),new Capsule(t.getUuid(),t.getPos(),t.isInvulnerable(),0));
        t.setInvulnerable(true);
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS,100,0,false,false,true));
        ((ServerWorld)w).spawnParticles(ParticleTypes.REVERSE_PORTAL,t.getX(),t.getY()+t.getHeight()/2,t.getZ(),50,.65,.8,.65,.05);
        return true;
    }

    // 5: A placed crystal triggers on the first nearby living entity.
    public static boolean errorCrystal(World w, PlayerEntity owner) {
        if(!server(w))return false;
        BlockPos p=owner.getBlockPos().offset(owner.getHorizontalFacing(),2);
        CRYSTALS.put(owner.getUuid(),new Crystal(p,((ServerWorld)w).getTime()+200,null,0));
        ((ServerWorld)w).spawnParticles(ParticleTypes.END_ROD,p.getX()+.5,p.getY()+.7,p.getZ()+.5,24,.18,.3,.18,.01);
        return true;
    }

    // 6: Twin void hands retaliate against entities attacking the owner.
    public static boolean voidHands(World w, PlayerEntity owner) {
        if(!server(w))return false; HANDS.put(owner.getUuid(),new Hands(owner.getUuid(),0)); return true;
    }

    // 7: Brief pixel erasure, followed by a safe reappearance.
    public static boolean entityErase(World w, PlayerEntity owner) {
        if(!server(w))return false; LivingEntity t=target(w,owner,16); if(t==null)return false;
        VANISHES.put(t.getUuid(),new Vanish(t.getUuid(),t.isInvulnerable(),0));
        t.setInvulnerable(true);
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY,60,0,false,false,true));
        return true;
    }

    // 8: Local time fracture; owner remains unaffected.
    public static boolean timeFracture(World w, PlayerEntity owner) {
        if(!server(w))return false; FREEZES.put(owner.getUuid(),new Freeze(owner.getUuid(),owner.getPos(),0)); return true;
    }

    // 9: Reverse the target's current motion and view direction.
    public static boolean reverseUniverse(World w, PlayerEntity owner) {
        if(!server(w))return false; LivingEntity t=target(w,owner,16); if(t==null)return false;
        Vec3d v=t.getVelocity(); t.setVelocity(-v.x,Math.max(.15,-v.y),-v.z); t.velocityModified=true;
        t.setYaw(t.getYaw()+180); t.setHeadYaw(t.getHeadYaw()+180);
        ((ServerWorld)w).spawnParticles(ParticleTypes.REVERSE_PORTAL,t.getX(),t.getY()+.8,t.getZ(),35,.35,.45,.35,.04);
        return true;
    }

    // 10: A delayed echo detonates behind the target after a short pursuit.
    public static boolean voidEcho(World w, PlayerEntity owner) {
        if(!server(w))return false; LivingEntity t=target(w,owner,18); if(t==null)return false;
        Vec3d p=t.getPos().subtract(owner.getRotationVector().multiply(2));
        ((ServerWorld)w).spawnParticles(ParticleTypes.PORTAL,p.x,p.y+1,p.z,50,.35,.6,.35,.05);
        t.damage((ServerWorld)w,((ServerWorld)w).getDamageSources().magic(),5.0F);
        t.addVelocity(0,.75,0); t.velocityModified=true; return true;
    }

    private static void drawEnergyHand(ServerWorld w, PlayerEntity p, Vec3d right, Vec3d forward, int side) {
        Vec3d palm=p.getPos().add(right.multiply(side*.92)).add(forward.multiply(.12)).add(0,.62,0);
        // A bright voxel-like palm and five clearly separated fingers.
        for(int x=-1;x<=1;x++) for(int y=0;y<=2;y++) {
            Vec3d point=palm.add(right.multiply(x*.075)).add(0,y*.075,0);
            w.spawnParticles(ParticleTypes.END_ROD,point.x,point.y,point.z,1,0,0,0,0);
            w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,point.x,point.y,point.z,1,0,0,0,0);
        }
        for(int finger=0;finger<4;finger++) {
            double offset=(finger-1.5)*.105;
            int length=(finger==1||finger==2)?5:4;
            for(int step=1;step<=length;step++) {
                Vec3d point=palm.add(right.multiply(offset)).add(0,.15+step*.085,0);
                w.spawnParticles(ParticleTypes.END_ROD,point.x,point.y,point.z,1,0,0,0,0);
                if(step%2==0) w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,point.x,point.y,point.z,1,0,0,0,0);
            }
        }
        // Thumb angles outward so the silhouette reads as a hand, not a column.
        for(int step=1;step<=3;step++) {
            Vec3d point=palm.add(right.multiply(side*step*.085)).add(0,.12+step*.045,0);
            w.spawnParticles(ParticleTypes.END_ROD,point.x,point.y,point.z,1,0,0,0,0);
            w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,point.x,point.y,point.z,1,0,0,0,0);
        }
    }

    private static void tick(ServerWorld w) {
        Iterator<Map.Entry<UUID,SoulThief>> thieves=SOUL_THIEVES.entrySet().iterator();
        while(thieves.hasNext()) {
            var entry=thieves.next(); SoulThief thief=entry.getValue();
            Entity rawOwner=w.getEntity(thief.owner()),rawTarget=w.getEntity(thief.target());
            if(!(rawOwner instanceof PlayerEntity caster) || !(rawTarget instanceof LivingEntity victim) || !victim.isAlive()) {
                thieves.remove(); continue;
            }
            Vec3d from=caster.getCameraPosVec(1).add(caster.getRotationVector().multiply(.65));
            Vec3d to=victim.getPos().add(0,victim.getHeight()*.5,0);
            Vec3d delta=to.subtract(from);
            Vec3d point=from.add(delta.normalize().multiply(Math.min(delta.length(),1.55)));
            w.spawnParticles(ParticleTypes.SOUL,point.x,point.y,point.z,7,.09,.12,.09,.015);
            w.spawnParticles(ParticleTypes.REVERSE_PORTAL,point.x,point.y,point.z,4,.06,.08,.06,.01);
            if(delta.lengthSquared()<2.5 || thief.age()>=24) {
                Vec3d center=victim.getPos().add(0,victim.getHeight()*.5,0);
                burst(w,center,24);
                if(!SOUL_PRISONS.containsKey(victim.getUuid())) {
                    boolean disabled=victim instanceof MobEntity mob && mob.isAiDisabled();
                    SOUL_PRISONS.put(victim.getUuid(),new SoulPrison(victim.getVelocity(),disabled,0));
                    if(victim instanceof MobEntity mob) mob.setAiDisabled(true);
                }
                victim.setVelocity(Vec3d.ZERO); victim.velocityModified=true;
                victim.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,105,255,false,false,true));
                victim.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST,105,250,false,false,true));
                w.playSound(null,victim.getBlockPos(),SoundEvents.BLOCK_CHAIN_PLACE,SoundCategory.PLAYERS,1F,.7F);
                thieves.remove(); continue;
            }
            entry.setValue(new SoulThief(thief.owner(),thief.target(),thief.age()+1));
        }
        Iterator<Map.Entry<UUID,SoulPrison>> prisons=SOUL_PRISONS.entrySet().iterator();
        while(prisons.hasNext()) {
            var entry=prisons.next(); UUID id=entry.getKey(); SoulPrison prison=entry.getValue();
            Entity raw=w.getEntity(id);
            if(!(raw instanceof LivingEntity victim) || !victim.isAlive()) { prisons.remove(); continue; }
            double y=victim.getY()+victim.getHeight()*.5;
            for(int segment=0;segment<8;segment++) {
                double angle=w.getTime()*.16+segment*Math.PI/4;
                double x=victim.getX()+Math.cos(angle)*.72, z=victim.getZ()+Math.sin(angle)*.72;
                w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,x,y,z,2,.015,.08,.015,0);
                w.spawnParticles(ParticleTypes.END_ROD,x,y,z,1,0,.04,0,0);
            }
            victim.setVelocity(Vec3d.ZERO); victim.velocityModified=true;
            if(victim instanceof PlayerEntity player) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,3,255,false,false,true));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST,3,250,false,false,true));
            }
            if(prison.age()>=99) {
                victim.removeStatusEffect(StatusEffects.SLOWNESS);
                victim.removeStatusEffect(StatusEffects.JUMP_BOOST);
                victim.setVelocity(prison.velocity()); victim.velocityModified=true;
                if(victim instanceof MobEntity mob) mob.setAiDisabled(prison.aiDisabled());
                burst(w,victim.getPos().add(0,victim.getHeight()*.5,0),18);
                w.playSound(null,victim.getBlockPos(),SoundEvents.BLOCK_CHAIN_BREAK,SoundCategory.PLAYERS,.9F,1.1F);
                prisons.remove(); continue;
            }
            entry.setValue(new SoulPrison(prison.velocity(),prison.aiDisabled(),prison.age()+1));
        }
        Iterator<Map.Entry<UUID,Shards>> shards=SHARDS.entrySet().iterator();
        while(shards.hasNext()){
            var e=shards.next();Shards s=e.getValue();
            Entity owner=w.getEntity(s.owner()),raw=w.getEntity(s.target());
            if(!(owner instanceof PlayerEntity p)||!(raw instanceof LivingEntity target)||!target.isAlive()||s.hits()>=7){shards.remove();continue;}
            if(s.age()%4==0){
                Vec3d from=p.getPos().add(0,1.0,0),to=target.getPos().add(0,target.getHeight()*.55,0);
                Vec3d point=from.lerp(to,Math.min(1.0,(s.hits()+1)/7.0));
                w.spawnParticles(ParticleTypes.END_ROD,point.x,point.y,point.z,8,.12,.12,.12,.02);
                w.spawnParticles(ParticleTypes.REVERSE_PORTAL,point.x,point.y,point.z,4,.08,.08,.08,.01);
                target.damage(w,w.getDamageSources().magic(),1.0F);
                if(s.hits()==6){burst(w,to,28);Vec3d push=to.subtract(from).normalize();target.addVelocity(push.x*.8,.25,push.z*.8);target.velocityModified=true;}
                e.setValue(new Shards(s.owner(),s.target(),s.age()+1,s.hits()+1));
            } else e.setValue(new Shards(s.owner(),s.target(),s.age()+1,s.hits()));
        }
        Iterator<Map.Entry<UUID,Long>> soulLife=SOUL_ECHO_LIFETIMES.entrySet().iterator();
        while(soulLife.hasNext()){
            var e=soulLife.next();
            if(w.getTime()>=e.getValue()){
                Entity echo=w.getEntity(e.getKey());if(echo!=null)echo.discard();
                SOUL_LINKS.remove(e.getKey());soulLife.remove();
            }
        }
        Iterator<Map.Entry<UUID,Spirit>> spirits=SPIRITS.entrySet().iterator();
        while(spirits.hasNext()){
            var e=spirits.next(); Spirit s=e.getValue(); Entity owner=w.getEntity(s.owner()), target=w.getEntity(s.target());
            if(!(owner instanceof PlayerEntity p) || !(target instanceof LivingEntity t) || !t.isAlive()){spirits.remove();continue;}
            Vec3d from=p.getPos().add(0,1,0), to=t.getPos().add(0,t.getHeight()*.5,0), delta=to.subtract(from);
            Vec3d at=from.add(delta.multiply(Math.min(1,(s.age()+1)*.14)));
            w.spawnParticles(ParticleTypes.SOUL,at.x,at.y,at.z,5,.12,.15,.12,.015);
            if(s.age()>=7 || at.squaredDistanceTo(to)<1.0){burst(w,to,55);t.damage(w,w.getDamageSources().magic(),8);Vec3d away=to.subtract(from).normalize();t.addVelocity(away.x*1.5,.7,away.z*1.5);t.velocityModified=true;spirits.remove();}
            else e.setValue(new Spirit(s.owner(),s.target(),s.age()+1));
        }
        Iterator<Map.Entry<UUID,Capsule>> caps=CAPSULES.entrySet().iterator();
        while(caps.hasNext()){
            var e=caps.next(); Capsule c=e.getValue(); Entity raw=w.getEntity(c.target());
            if(!(raw instanceof LivingEntity t) || !t.isAlive()){caps.remove();continue;}
            if(c.age()<40){
                double a=w.getTime()*.25;
                for(int i=0;i<4;i++){double x=t.getX()+Math.cos(a+i*Math.PI/2)*.8,z=t.getZ()+Math.sin(a+i*Math.PI/2)*.8;
                    w.spawnParticles(ParticleTypes.END_ROD,x,t.getY()+.8,z,2,.03,.2,.03,.005);}
                if(c.age()==39){burst(w,t.getPos().add(0,t.getHeight()/2,0),40);t.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION,60,200,false,false,true));}
            } else if(c.age()>=100){
                t.teleport(w,c.origin().x,c.origin().y,c.origin().z,Set.of(),t.getYaw(),t.getPitch(),true);
                t.setVelocity(Vec3d.ZERO); t.setInvulnerable(c.wasInvulnerable()); t.removeStatusEffect(StatusEffects.LEVITATION);
                burst(w,c.origin(),20);caps.remove();continue;
            }
            e.setValue(new Capsule(c.target(),c.origin(),c.wasInvulnerable(),c.age()+1));
        }
        Iterator<Map.Entry<UUID,Crystal>> crystals=CRYSTALS.entrySet().iterator();
        while(crystals.hasNext()){
            var e=crystals.next(); Crystal c=e.getValue();
            if(w.getTime()>c.expires()){
                Map<BlockPos,BlockState> shell=CRYSTAL_SHELLS.remove(e.getKey());
                if(shell!=null)shell.forEach((pos,state)->w.setBlockState(pos,state,3));
                crystals.remove();continue;
            }
            Vec3d center=Vec3d.ofCenter(c.pos());
            if(c.target()==null){
                if(w.getTime()%5==0)w.spawnParticles(ParticleTypes.END_ROD,center.x,center.y,center.z,3,.18,.25,.18,.01);
                LivingEntity hit=w.getEntitiesByClass(LivingEntity.class,new net.minecraft.util.math.Box(c.pos()).expand(1.35),l->l.isAlive()).stream().findFirst().orElse(null);
                if(hit!=null){
                    Map<BlockPos,BlockState> shell=new HashMap<>();
                    BlockPos base=hit.getBlockPos();
                    for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)for(int dy=0;dy<=2;dy++){
                        if(Math.abs(dx)!=1 && Math.abs(dz)!=1 && dy!=2)continue;
                        BlockPos bp=base.add(dx,dy,dz);
                        if(w.getBlockState(bp).isReplaceable()){
                            shell.put(bp.toImmutable(),w.getBlockState(bp));
                            w.setBlockState(bp,Blocks.PURPLE_STAINED_GLASS.getDefaultState(),3);
                        }
                    }
                    CRYSTAL_SHELLS.put(e.getKey(),shell);
                    w.spawnParticles(ParticleTypes.REVERSE_PORTAL,hit.getX(),hit.getY()+.7,hit.getZ(),24,.25,.45,.25,.03);
                    e.setValue(new Crystal(c.pos(),c.expires(),hit.getUuid(),0));
                }
            } else {
                Entity target=w.getEntity(c.target());
                if(target instanceof LivingEntity living && living.isAlive()){
                    w.spawnParticles(ParticleTypes.END_ROD,living.getX(),living.getY()+.8,living.getZ(),4,.35,.55,.35,.02);
                    if(c.age()>=40){
                        Map<BlockPos,BlockState> shell=CRYSTAL_SHELLS.remove(e.getKey());
                        if(shell!=null)shell.forEach((pos,state)->w.setBlockState(pos,state,3));
                        w.spawnParticles(ParticleTypes.FLASH,living.getX(),living.getY()+.8,living.getZ(),1,0,0,0,0);
                        w.spawnParticles(ParticleTypes.END_ROD,living.getX(),living.getY()+.8,living.getZ(),45,.5,.7,.5,.06);
                        w.playSound(null,living.getBlockPos(),SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,SoundCategory.PLAYERS,1F,.7F);
                        crystals.remove();continue;
                    }
                    e.setValue(new Crystal(c.pos(),c.expires(),c.target(),c.age()+1));
                } else {
                    Map<BlockPos,BlockState> shell=CRYSTAL_SHELLS.remove(e.getKey());
                    if(shell!=null)shell.forEach((pos,state)->w.setBlockState(pos,state,3));
                    crystals.remove();
                }
            }
        }
        Iterator<Map.Entry<UUID,Hands>> hands=HANDS.entrySet().iterator();
        while(hands.hasNext()){
            var e=hands.next(); Hands h=e.getValue(); Entity raw=w.getEntity(h.owner());
            if(!(raw instanceof PlayerEntity p) || h.age()>=60){hands.remove();continue;}
            Vec3d right=p.getRotationVector().rotateY((float)Math.PI/2).normalize();
            Vec3d forward=p.getRotationVector().normalize();
            if(w.getTime()%2==0){
                for(int side:new int[]{-1,1}) drawEnergyHand(w,p,right,forward,side);
            }
            if(w.getTime()%3==0){
                Entity recentAttacker=p.getAttacker();
                if(recentAttacker instanceof LivingEntity attacker && attacker.isAlive()
                        && p.squaredDistanceTo(attacker)<=16.0){
                    Vec3d away=attacker.getPos().subtract(p.getPos()).normalize();
                    attacker.addVelocity(away.x*1.8,.9,away.z*1.8);attacker.velocityModified=true;
                    Vec3d handAxis=p.getRotationVector().rotateY((float)Math.PI/2).normalize();
                    for(int side:new int[]{-1,1}){
                        Vec3d hand=p.getPos().add(handAxis.multiply(side*.8)).add(0,.85,0);
                        w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,hand.x,hand.y,hand.z,12,.16,.18,.16,.02);
                        w.spawnParticles(ParticleTypes.REVERSE_PORTAL,hand.x,hand.y,hand.z,8,.12,.18,.12,.02);
                    }
                    w.spawnParticles(ParticleTypes.REVERSE_PORTAL,attacker.getX(),attacker.getY()+.5,attacker.getZ(),20,.25,.4,.25,.03);
                }
            }
            e.setValue(new Hands(h.owner(),h.age()+1));
        }
        Iterator<Map.Entry<UUID,Vanish>> van=VANISHES.entrySet().iterator();
        while(van.hasNext()){
            var e=van.next();Vanish v=e.getValue();Entity raw=w.getEntity(v.target());
            if(!(raw instanceof LivingEntity t)){van.remove();continue;}
            if(v.age()>=60){t.removeStatusEffect(StatusEffects.INVISIBILITY);t.setInvulnerable(v.wasInvulnerable());w.spawnParticles(ParticleTypes.REVERSE_PORTAL,t.getX(),t.getY()+.8,t.getZ(),45,.4,.6,.4,.05);van.remove();continue;}
            if(w.getTime()%4==0)w.spawnParticles(ParticleTypes.PORTAL,t.getX(),t.getY()+t.getHeight()/2,t.getZ(),5,.25,.4,.25,.02);
            e.setValue(new Vanish(v.target(),v.wasInvulnerable(),v.age()+1));
        }
        Iterator<Map.Entry<UUID,Freeze>> freezes=FREEZES.entrySet().iterator();
        while(freezes.hasNext()){
            var e=freezes.next();Freeze f=e.getValue();Entity raw=w.getEntity(f.owner());
            if(!(raw instanceof PlayerEntity p)||f.age()>=80){freezes.remove();continue;}
            for(Entity entity:w.getOtherEntities(p,p.getBoundingBox().expand(7),x->x instanceof LivingEntity l && l.isAlive() && x!=p)){
                if(!FROZEN_VELOCITIES.containsKey(entity.getUuid())){
                    FROZEN_VELOCITIES.put(entity.getUuid(),entity.getVelocity());
                    if(entity instanceof MobEntity mob){FROZEN_AI_STATES.put(entity.getUuid(),mob.isAiDisabled());mob.setAiDisabled(true);}
                }
                entity.setVelocity(Vec3d.ZERO);entity.velocityModified=true;
                if(entity instanceof PlayerEntity frozenPlayer){
                    frozenPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,5,255,false,false,true));
                    frozenPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST,5,250,false,false,true));
                }
                if(w.getTime()%4==0)w.spawnParticles(ParticleTypes.REVERSE_PORTAL,entity.getX(),entity.getY()+.7,entity.getZ(),2,.1,.2,.1,0);
            }
            if(f.age()>=79){
                for(var frozen:FROZEN_VELOCITIES.entrySet()){
                    Entity entity=w.getEntity(frozen.getKey());
                    if(entity!=null){
                        entity.setVelocity(frozen.getValue());entity.velocityModified=true;
                        if(entity instanceof MobEntity mob)mob.setAiDisabled(FROZEN_AI_STATES.getOrDefault(entity.getUuid(),false));
                        if(entity instanceof PlayerEntity frozenPlayer){frozenPlayer.removeStatusEffect(StatusEffects.SLOWNESS);frozenPlayer.removeStatusEffect(StatusEffects.JUMP_BOOST);}
                    }
                }
                FROZEN_VELOCITIES.clear();FROZEN_AI_STATES.clear();
            }
            e.setValue(new Freeze(f.owner(),f.center(),f.age()+1));
        }
    }
}
