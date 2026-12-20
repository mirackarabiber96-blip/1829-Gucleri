package com.bilgicom.gucleri;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.Comparator;

public final class PowerItem extends Item {
    public enum Power {
        KAYBOLUS(200), GLITCH_KUPU(300), KOPYA_KLON(700), FREE_LESS(400),
        HEAS_YILDIRIM_HALKASI(600), FAZ_KONTROLU(500), SHOCKWAVE(400),
        VOID_BARRIER(600), REALITY_SWAP(600), GLITCH_SHIFT(520),
        PIXEL_COLLAPSE(700), RIFT_WALK(420), GRAVITY_WELL(500),
        ZIHIN_KIRILMASI(420), MOR_TEKILLIK(600), VERI_SICRAMASI(280),
        KOD_PATLAMASI(520), TERS_AKIS(300), GLITCH_KAPANI(360),
        KOD_YAGMURU(500), BOYUT_CENGELI(420), KUTLE_SIFIRLAMA(400),
        HAYALET_ADIM(220), VERI_PATLAMASI(480), CATLAK_ZIRH(360),
        YANKI_ZINCIRI(440), BOSLUK_DALGASI(420), PIKSEL_FIRTINASI(540),
        GERCEKLIK_CIVISI(360), FAZ_KAFESI(500), SILINME_ALANI(600),
        VERI_TARAMASI(500),
        PIKSEL_HASADI(360),
        HATA_SILGECI(300),
        MOR_YAKALAYICI(420),
        YANKI_KESICI(360), YANKI_KAYDI(500), MOR_AYNA(420), KOD_ARINDIRMA(600), FAZ_GORUSU(500), BOYUT_DIKISI(700),
        VARLIK_TAKASI(600), VERI_CEKIMI(400), PIKSEL_SICRAYISI(500), HICLIK_KAZISI(2400), MADDE_BUKUCU(700), KOPYA_SANDIK(1200), SONSUZ_BASAMAK(900), GERCEKLIK_CAPASI(1800), KUTLE_YANKISI(900), IZ_SOKUCU(700), BOYUT_DARBESI(600), PIKSEL_YAGMURU(800), GECIKMELI_DARBE(700), ALAN_CARPTIRMASI(1000), LAG_TUZAGI(1200), HASAR_ZINCIRI(900), BOYUT_HIRSIZI(1200), GLITCH_KAPISI(1000), VERI_HAPISHANESI(1200), SISTEM_COKUSU(1800), GERCEKLIK_HATASI(1500), PIKSEL_KUKLASI(700), BOYUT_YANKISI(900), MINIK_KOPYA_DALGASI(900), BOYUT_PARCALANMASI(800), GOLGE_HUKMU(700), RUH_ZINCIRI(900), GOK_KAPSULU(1400), HATA_KRISTALI(1000), HICLIK_ELLERI(900), VARLIK_SILINISI(800), ZAMAN_CATLAGI(1200), TERS_EVREN(700), HATA_YANKISI(900), RUH_HIRSIZI(800);

        public final int cooldown;
        Power(int cooldown) { this.cooldown = cooldown; }
    }

    private final Power power;

    public static void halveActiveCooldowns(net.minecraft.entity.player.PlayerEntity player) {
        for(int slot=0;slot<player.getInventory().size();slot++) {
            ItemStack stack=player.getInventory().getStack(slot);
            if(stack.isEmpty() || !(stack.getItem() instanceof PowerItem powerItem)) continue;
            float progress=player.getItemCooldownManager().getCooldownProgress(stack,0.0F);
            if(progress>=1.0F) continue;
            int remaining=Math.max(1,Math.round((1.0F-progress)*powerItem.power.cooldown));
            player.getItemCooldownManager().set(stack,Math.max(1,remaining/2));
        }
    }

    public Power getPower() { return power; }

    public PowerItem(Settings settings, Power power) {
        super(settings);
        this.power = power;
    }

    @Override
    public ActionResult use(World world, net.minecraft.entity.player.PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return ActionResult.SUCCESS;
        boolean used = activateAbility(world, user, power);
        if (used) user.getItemCooldownManager().set(stack, PowerCompanions.isSystemCrashActive(user) ? Math.max(1, power.cooldown / 2) : power.cooldown);
        return ActionResult.SUCCESS;
    }

    public boolean activateAbility(World world, net.minecraft.entity.player.PlayerEntity user, Power selectedPower) {
        return switch (selectedPower) {
            case KAYBOLUS -> vanish(world, user);
            case GLITCH_KUPU -> PowerCompanions.summonCube(world, user);
            case KOPYA_KLON -> PowerCompanions.summonClone(world, user);
            case FREE_LESS -> PowerCompanions.startFreeLess(world, user);
            case HEAS_YILDIRIM_HALKASI -> lightningRing(world, user);
            case FAZ_KONTROLU -> control(world, user);
            case SHOCKWAVE -> shockwave(world, user);
            case VOID_BARRIER -> PowerCompanions.makeTemporaryBarrier(world, user);
            case REALITY_SWAP -> realitySwap(world, user);
            case GLITCH_SHIFT -> dimensionalRift(world, user);
            case PIXEL_COLLAPSE -> pixelCollapse(world, user);
            case RIFT_WALK -> riftWalk(world, user);
            case GRAVITY_WELL -> gravityWell(world, user);
            case ZIHIN_KIRILMASI -> mindBreak(world, user);
            case MOR_TEKILLIK -> PowerCompanions.startSingularity(world, user);
            case VERI_SICRAMASI -> dataLeap(world, user);
            case KOD_PATLAMASI -> codeBurst(world, user);
            case TERS_AKIS -> reverseFlow(world, user);
            case GLITCH_KAPANI -> glitchTrap(world, user);
            case KOD_YAGMURU -> codeRain(world, user);
            case BOYUT_CENGELI -> dimensionHook(world, user);
            case KUTLE_SIFIRLAMA -> massZero(world, user);
            case HAYALET_ADIM -> ghostStep(world, user);
            case VERI_PATLAMASI -> dataExplosion(world, user);
            case CATLAK_ZIRH -> crackedArmor(world, user);
            case YANKI_ZINCIRI -> echoChain(world, user);
            case BOSLUK_DALGASI -> PowerCompanions.startVoidWave(world, user);
            case PIKSEL_FIRTINASI -> pixelStorm(world, user);
            case GERCEKLIK_CIVISI -> realityPin(world, user);
            case FAZ_KAFESI -> phaseCage(world, user);
            case SILINME_ALANI -> eraseField(world, user);
            case VERI_TARAMASI -> dataScan(world, user);
            case PIKSEL_HASADI -> pixelHarvest(world, user);
            case HATA_SILGECI -> glitchEraser(world, user);
            case MOR_YAKALAYICI -> purpleCollector(world, user);
            case YANKI_KESICI -> echoCutter(world, user);
            case YANKI_KAYDI -> echoBookmark(world, user);
            case MOR_AYNA -> purpleMirror(world, user);
            case KOD_ARINDIRMA -> { LivingEntity target = lookedAt(world, user, 16); if (target == null) { user.sendMessage(net.minecraft.text.Text.literal("§cÖnünde temizlenecek bir canlı yok."), true); yield false; } yield codeCleanse(target); }
            case FAZ_GORUSU -> phaseSight(world, user);
            case BOYUT_DIKISI -> dimensionStitch(world, user);
            case VARLIK_TAKASI -> entitySwap(world, user);
            case VERI_CEKIMI -> dataVacuum(world, user);
            case PIKSEL_SICRAYISI -> pixelLeap(world, user);
            case HICLIK_KAZISI -> codeAccelerator(user);
            case MADDE_BUKUCU -> matterBender(world, user);
            case KOPYA_SANDIK -> copyChest(world, user);
            case SONSUZ_BASAMAK -> PowerCompanions.startInfiniteStairs(world, user);
            case GERCEKLIK_CAPASI -> PowerCompanions.startRealityAnchor(world, user);
            case KUTLE_YANKISI -> PowerCompanions.startMassEcho(world,user);
            case IZ_SOKUCU -> trailBreaker(world,user);
            case BOYUT_DARBESI -> dimensionPulse(world,user);
            case PIKSEL_YAGMURU -> pixelRain(world,user);
            case GECIKMELI_DARBE -> delayedStrike(world,user);
            case ALAN_CARPTIRMASI -> areaWarp(world,user);
            case LAG_TUZAGI -> PowerCompanions.startLagTrap(world,user);
            case HASAR_ZINCIRI -> PowerCompanions.armDamageChain(user);
            case BOYUT_HIRSIZI -> { LivingEntity target = lookedAt(world, user, 18); if (target == null) { user.sendMessage(net.minecraft.text.Text.literal("§cÖnünde hedef yok."), true); yield false; } yield PowerCompanions.startDimensionThief(world, user, target); }
            case GLITCH_KAPISI -> { LivingEntity target = lookedAt(world, user, 18); if (target == null) { user.sendMessage(net.minecraft.text.Text.literal("§cÖnünde hedef yok."), true); yield false; } yield PowerCompanions.startGlitchGate(world, user, target); }
            case VERI_HAPISHANESI -> { LivingEntity target = lookedAt(world, user, 18); if (target == null) { user.sendMessage(net.minecraft.text.Text.literal("§cÖnünde hedef yok."), true); yield false; } yield PowerCompanions.startDataPrison(world, user, target); }
            case SISTEM_COKUSU -> PowerCompanions.startSystemCrash((net.minecraft.server.world.ServerWorld) world, user);
            case GERCEKLIK_HATASI -> { LivingEntity target = lookedAt(world, user, 8); if (target == null) { user.sendMessage(net.minecraft.text.Text.literal("§c8 blok içinde baktığın yönde hedef yok."), true); yield false; } yield PowerCompanions.startRealityGlitch(world, user, target); }
            case PIKSEL_KUKLASI -> { LivingEntity target = lookedAt(world, user, 12); if (target == null) { user.sendMessage(net.minecraft.text.Text.literal("§c12 blok içinde baktığın bir canlı yok."), true); yield false; } yield PowerCompanions.startPixelPuppet(world, user, target); }
            case BOYUT_YANKISI -> PowerCompanions.startDimensionEcho(world, user);
            case MINIK_KOPYA_DALGASI -> PowerCompanions.startMiniCopyWave(world, user);
            case BOYUT_PARCALANMASI -> V04PowerAbilities.dimensionShards(world,user);
            case GOLGE_HUKMU -> V04PowerAbilities.shadowVerdict(world,user);
            case RUH_ZINCIRI -> V04PowerAbilities.soulChain(world,user);
            case GOK_KAPSULU -> V04PowerAbilities.skyCapsule(world,user);
            case HATA_KRISTALI -> V04PowerAbilities.errorCrystal(world,user);
            case HICLIK_ELLERI -> V04PowerAbilities.voidHands(world,user);
            case VARLIK_SILINISI -> V04PowerAbilities.entityErase(world,user);
            case ZAMAN_CATLAGI -> V04PowerAbilities.timeFracture(world,user);
            case TERS_EVREN -> V04PowerAbilities.reverseUniverse(world,user);
            case HATA_YANKISI -> V04PowerAbilities.voidEcho(world,user);
            case RUH_HIRSIZI -> V04PowerAbilities.soulThief(world,user);
        };
    }


    private static final java.util.Map<java.util.UUID, BlockPos> SELECTED_CHESTS = new java.util.HashMap<>();

    private boolean copyChest(World world, net.minecraft.entity.player.PlayerEntity user) {
        BlockPos selected = SELECTED_CHESTS.get(user.getUuid());
        if (selected == null) {
            var hit = user.raycast(6, 0, false);
            if (!(hit instanceof BlockHitResult blockHit)) return false;
            BlockPos clicked = blockHit.getBlockPos();
            var state = world.getBlockState(clicked);
            if (!(state.getBlock() instanceof net.minecraft.block.ChestBlock)
                    || state.get(net.minecraft.block.ChestBlock.CHEST_TYPE) != net.minecraft.block.enums.ChestType.SINGLE) {
                user.sendMessage(net.minecraft.text.Text.literal("§cÖnce tekli bir sandığa bakmalısın."), true);
                return false;
            }
            SELECTED_CHESTS.put(user.getUuid(), clicked.toImmutable());
            user.sendMessage(net.minecraft.text.Text.literal("§aHedef seçildi"), false);
            return false;
        }
        if (!(world.getBlockState(selected).getBlock() instanceof net.minecraft.block.ChestBlock)) {
            SELECTED_CHESTS.remove(user.getUuid());
            user.sendMessage(net.minecraft.text.Text.literal("§cSeçilen sandık artık bulunamıyor."), true);
            return false;
        }
        BlockPos destination = user.getBlockPos().offset(user.getHorizontalFacing(), 3);
        if (!world.getBlockState(destination).isAir() || !world.getBlockState(destination.up()).isAir()) {
            user.sendMessage(net.minecraft.text.Text.literal("§cÜç blok ileride yer yok."), true);
            return false;
        }
        var sourceEntity = world.getBlockEntity(selected);
        if (!(sourceEntity instanceof net.minecraft.block.entity.ChestBlockEntity source)) {
            SELECTED_CHESTS.remove(user.getUuid());
            return false;
        }
        var sourceState = world.getBlockState(selected);
        world.setBlockState(destination, sourceState
                .with(net.minecraft.block.ChestBlock.CHEST_TYPE, net.minecraft.block.enums.ChestType.SINGLE)
                .with(net.minecraft.block.ChestBlock.FACING, user.getHorizontalFacing().getOpposite()), 3);
        var targetEntity = world.getBlockEntity(destination);
        if (!(targetEntity instanceof net.minecraft.block.entity.ChestBlockEntity target)) {
            world.setBlockState(destination, Blocks.AIR.getDefaultState(), 3);
            return false;
        }
        for (int slot = 0; slot < source.size(); slot++) target.setStack(slot, source.getStack(slot).copy());
        // Inventory contents are transferred; custom block-entity naming is not exposed by this 1.21.4 API.
        target.markDirty();
        source.clear();
        world.setBlockState(selected, Blocks.AIR.getDefaultState(), 3);
        SELECTED_CHESTS.remove(user.getUuid());
        particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                destination.getX() + .5, destination.getY() + .5, destination.getZ() + .5, 45);
        world.playSound(null, destination, net.minecraft.sound.SoundEvents.BLOCK_CHEST_OPEN,
                net.minecraft.sound.SoundCategory.PLAYERS, 1.0F, .7F);
        return true;
    }


    private boolean massEcho(World world, net.minecraft.entity.player.PlayerEntity user) {
        int count = 0;
        for (Entity entity : world.getOtherEntities(user, user.getBoundingBox().expand(7.0),
                e -> e instanceof LivingEntity living && living.isAlive())) {
            Vec3d away = entity.getPos().subtract(user.getPos()).normalize();
            ((LivingEntity) entity).setVelocity(away.x * 1.65, 1.05, away.z * 1.65);
            entity.velocityModified = true;
            entity.fallDistance = 0;
            count++;
        }
        particles(world, net.minecraft.particle.ParticleTypes.EXPLOSION, user.getX(), user.getY()+.7, user.getZ(), 2);
        particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL, user.getX(), user.getY()+1, user.getZ(), 85);
        return count > 0;
    }
    private boolean trailBreaker(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target=lookedAt(world,user,18); if(target==null)return false;
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING,160,0));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,50,1));
        particles(world,net.minecraft.particle.ParticleTypes.PORTAL,target.getX(),target.getY()+1,target.getZ(),55);
        return true;
    }
    private boolean dimensionPulse(World world, net.minecraft.entity.player.PlayerEntity user) {
        Vec3d dir=user.getRotationVector().normalize(); int hits=0;
        for(Entity e:world.getOtherEntities(user,user.getBoundingBox().stretch(dir.multiply(7)).expand(1.4),
                q->q instanceof LivingEntity l&&l.isAlive())) {
            Vec3d delta=e.getPos().subtract(user.getPos());
            if(delta.dotProduct(dir)<0)continue;
            e.setVelocity(dir.x*1.45,.25+dir.y*.4,dir.z*1.45); e.velocityModified=true; hits++;
            particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,e.getX(),e.getY()+.8,e.getZ(),14);
        }
        particles(world,net.minecraft.particle.ParticleTypes.SONIC_BOOM,user.getX()+dir.x*2,user.getY()+1+dir.y*2,user.getZ()+dir.z*2,1);
        return hits>0;
    }
    private boolean pixelRain(World world, net.minecraft.entity.player.PlayerEntity user) {
        if(!(world instanceof ServerWorld sw))return false;
        Vec3d look=user.getRotationVector().normalize();
        BlockPos center=BlockPos.ofFloored(user.getX()+look.x*6,user.getY()+look.y*6,user.getZ()+look.z*6);
        int count=0;
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
            double px=center.getX()+x+.5,pz=center.getZ()+z+.5;
            sw.spawnParticles(net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,px,center.getY()+5,pz,8,.12,.2,.12,.04);
            sw.spawnParticles(net.minecraft.particle.ParticleTypes.END_ROD,px,center.getY()+3,pz,2,.08,.15,.08,.02);
            count++;
        }
        world.playSound(null,center,net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,net.minecraft.sound.SoundCategory.PLAYERS,1,.7F);
        return count>0;
    }
    private boolean delayedStrike(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target=lookedAt(world,user,18);
        if(target==null)return false;
        return PowerCompanions.scheduleDelayedStrike(world,target);
    }

    private boolean areaWarp(World world, net.minecraft.entity.player.PlayerEntity user) {
        int count=0;
        for(Entity e:world.getOtherEntities(user,user.getBoundingBox().expand(5),q->q instanceof LivingEntity l&&l.isAlive())) {
            Vec3d v=e.getVelocity();
            e.setVelocity(-v.x,Math.max(.18,-v.y),-v.z); e.velocityModified=true; count++;
            particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,e.getX(),e.getY()+.7,e.getZ(),12);
        }
        return count>0;
    }

    private boolean matterBender(World world, net.minecraft.entity.player.PlayerEntity user) {
        var hitResult = user.raycast(12, 0, false);
        if (!(hitResult instanceof BlockHitResult hit)) return false;
        BlockPos center = hit.getBlockPos();
        net.minecraft.block.Block[] pool = {
                Blocks.STONE, Blocks.COBBLESTONE, Blocks.DEEPSLATE, Blocks.COBBLED_DEEPSLATE,
                Blocks.ANDESITE, Blocks.DIORITE, Blocks.GRANITE, Blocks.TUFF,
                Blocks.CALCITE, Blocks.AMETHYST_BLOCK, Blocks.PURPLE_TERRACOTTA,
                Blocks.MAGENTA_TERRACOTTA, Blocks.PURPLE_CONCRETE, Blocks.CRYING_OBSIDIAN,
                Blocks.PRISMARINE, Blocks.END_STONE, Blocks.BLACKSTONE
        };
        int changed = 0;
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
            BlockPos pos = switch (hit.getSide().getAxis()) {
                case X -> center.add(0, a, b);
                case Y -> center.add(a, 0, b);
                case Z -> center.add(a, b, 0);
            };
            var state = world.getBlockState(pos);
            if (state.isAir() || state.hasBlockEntity() || state.getHardness(world, pos) < 0
                    || state.isOf(Blocks.BEDROCK) || state.isOf(Blocks.END_PORTAL)
                    || state.isOf(Blocks.END_PORTAL_FRAME) || state.isOf(Blocks.NETHER_PORTAL)) continue;
            net.minecraft.block.Block replacement = pool[world.getRandom().nextInt(pool.length)];
            if (replacement == state.getBlock()) replacement = pool[(world.getRandom().nextInt(pool.length - 1) + 1) % pool.length];
            PowerCompanions.markTemporaryMatterBlock(world,pos,state);
            world.setBlockState(pos, replacement.getDefaultState(), 3);
            changed++;
        }
        if (changed == 0) return false;
        particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                center.getX() + .5, center.getY() + .5, center.getZ() + .5, 55);
        world.playSound(null, center, net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                net.minecraft.sound.SoundCategory.PLAYERS, 1.0F, .65F);
        return true;
    }

    private boolean vanish(World world, net.minecraft.entity.player.PlayerEntity user) {
        for (int i = 0; i < 32; i++) {
            double x = user.getX() + world.getRandom().nextInt(11) - 5;
            double z = user.getZ() + world.getRandom().nextInt(11) - 5;
            int y = BlockPos.ofFloored(user.getX(), user.getY(), user.getZ()).getY()
                    + world.getRandom().nextInt(7) - 3;
            BlockPos feet = BlockPos.ofFloored(x, y, z);
            if (safeSpace(world, feet)) {
                particles(world, net.minecraft.particle.ParticleTypes.PORTAL, user.getX(), user.getY()+1, user.getZ(), 30);
                user.requestTeleport(x + .5, y, z + .5);
                particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL, x+.5, y+1, z+.5, 36);
                return true;
            }
        }
        return false;
    }

    private boolean freeLess(net.minecraft.entity.player.PlayerEntity user) {
        Vec3d look = user.getRotationVector().normalize();
        Vec3d forward = new Vec3d(look.x, 0, look.z).normalize();
        user.setVelocity(forward.x * 1.45, 0.16, forward.z * 1.45);
        user.velocityModified = true;
        user.fallDistance = 0;
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 35, 0));
        if (user.getWorld() instanceof ServerWorld sw) {
            Vec3d back = forward.multiply(-0.45);
            for (int i = 0; i < 7; i++) {
                double t = i * .45;
                sw.spawnParticles(net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                        user.getX()+back.x*t, user.getY()+.45-t*.025, user.getZ()+back.z*t,
                        5, .12, .18, .12, .025);
                sw.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK,
                        user.getX()+back.x*t, user.getY()+.5-t*.025, user.getZ()+back.z*t,
                        2, .08, .12, .08, .015);
            }
        }
        return true;
    }

    private boolean lightningRing(World world, net.minecraft.entity.player.PlayerEntity user) {
        if (!(world instanceof ServerWorld server)) return false;
        double[][] dirs = {{1,0},{-1,0},{0,1},{0,-1},{.707,.707},{.707,-.707},{-.707,.707},{-.707,-.707}};
        for (double[] d : dirs) {
            LightningEntity bolt = new LightningEntity(EntityType.LIGHTNING_BOLT, world);
            bolt.refreshPositionAfterTeleport(user.getX()+d[0]*2, user.getY(), user.getZ()+d[1]*2);
            bolt.setCosmetic(true);
            server.spawnEntity(bolt);
        }
        particles(world, net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK, user.getX(), user.getY()+1, user.getZ(), 45);
        return true;
    }

    private boolean control(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target = lookedAt(world, user, 18);
        if (target == null) return false;
        PowerCompanions.startControl(world, user, target);
        particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY()+1, target.getZ(), 36);
        return true;
    }

    private boolean shockwave(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target = lookedAt(world, user, 18);
        if (target == null) return false;
        Vec3d start = user.getCameraPosVec(1.0F);
        Vec3d end = target.getPos().add(0, target.getHeight() * .55, 0);
        Vec3d delta = end.subtract(start);
        int steps = Math.max(12, (int)(delta.length() * 8));
        for (int i = 0; i <= steps; i++) {
            Vec3d point = start.add(delta.multiply(i / (double)steps));
            if (world instanceof ServerWorld sw) {
                sw.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK,
                        point.x, point.y, point.z, 2, .025, .025, .025, .01);
                if (i % 3 == 0) sw.spawnParticles(net.minecraft.particle.ParticleTypes.END_ROD,
                        point.x, point.y, point.z, 1, .015, .015, .015, .005);
            }
        }
        damage(world, target, world.getDamageSources().sonicBoom(user), 7);
        particles(world, net.minecraft.particle.ParticleTypes.SONIC_BOOM,
                end.x, end.y, end.z, 1);
        return true;
    }

    private boolean realitySwap(World world, net.minecraft.entity.player.PlayerEntity user) {
        var hitResult=user.raycast(24,0,false);
        if (!(hitResult instanceof BlockHitResult hit)) return false;
        var state=world.getBlockState(hit.getBlockPos());
        if (state.isAir() || state.getBlock().asItem() == net.minecraft.item.Items.AIR) return false;
        ItemStack copy=new ItemStack(state.getBlock().asItem());
        if (!user.getInventory().insertStack(copy)) user.dropItem(copy,false);
        particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                hit.getPos().x,hit.getPos().y,hit.getPos().z,28);
        world.playSound(null,hit.getBlockPos(),net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                net.minecraft.sound.SoundCategory.PLAYERS,1,.8F);
        return true;
    }

    private boolean dimensionalRift(World world, net.minecraft.entity.player.PlayerEntity user) {
        int hits=0;
        for (Entity entity:world.getOtherEntities(user,user.getBoundingBox().expand(6),
                e->e instanceof LivingEntity living && living.isAlive())) {
            LivingEntity target=(LivingEntity)entity;
            damage(world,target,world.getDamageSources().magic(),7);
            target.addVelocity(0,.85,0);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS,100,1));
            particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,target.getX(),target.getY()+1,target.getZ(),22);
            hits++;
        }
        particles(world,net.minecraft.particle.ParticleTypes.PORTAL,user.getX(),user.getY()+1,user.getZ(),65);
        return hits>0;
    }

    private boolean pixelCollapse(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target=lookedAt(world,user,18);
        if(target==null)return false;
        PowerCompanions.startPixelPunch(world,user,target);
        return true;
    }

    private boolean riftWalk(World world, net.minecraft.entity.player.PlayerEntity user) {
        Vec3d look=user.getRotationVector();
        Vec3d horizontal=new Vec3d(look.x,0,look.z).normalize();
        if(horizontal.lengthSquared()<.001)return false;
        BlockPos destination=null;
        // Search from far to near for a safe landing spot; do not let a steep
        // camera angle force the destination into the ground or the sky.
        for(int distance=12;distance>=2&&destination==null;distance--){
            for(int dy=2;dy>=-3;dy--){
                BlockPos feet=BlockPos.ofFloored(user.getX()+horizontal.x*distance,
                        user.getY()+dy,user.getZ()+horizontal.z*distance);
                if(safeSpace(world,feet)){destination=feet;break;}
            }
        }
        if(destination==null){
            user.sendMessage(net.minecraft.text.Text.literal("§cYarık için güvenli bir çıkış noktası bulunamadı."),true);
            return false;
        }
        double x=destination.getX()+.5,y=destination.getY(),z=destination.getZ()+.5;
        Vec3d origin=user.getPos();
        user.requestTeleport(x,y,z);
        user.setVelocity(Vec3d.ZERO);
        user.velocityModified=true;
        user.fallDistance=0;
        particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,origin.x,origin.y+1,origin.z,45);
        particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,x,y+1,z,55);
        world.playSound(null,destination,net.minecraft.sound.SoundEvents.BLOCK_END_PORTAL_SPAWN,
                net.minecraft.sound.SoundCategory.PLAYERS,1.2F,.7F);
        for(Entity e:world.getOtherEntities(user,new Box(x-2,y-1,z-2,x+2,y+3,z+2),
                q->q instanceof LivingEntity living && living.isAlive())){
            damage(world,e,world.getDamageSources().magic(),6);
            e.addVelocity(0,.45,0);
            e.velocityModified=true;
        }
        return true;
    }

    private boolean gravityWell(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target=lookedAt(world,user,18);
        if(target==null)return false;
        PowerCompanions.startGravityWell(world,user,target);
        particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,target.getX(),target.getY()+1,target.getZ(),40);
        return true;
    }

    private boolean mindBreak(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target=lookedAt(world,user,16); if(target==null)return false;
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA,140,1));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS,80,0));
        damage(world,target,world.getDamageSources().magic(),4);
        particles(world,net.minecraft.particle.ParticleTypes.WITCH,target.getX(),target.getY()+1,target.getZ(),35);
        return true;
    }
    private boolean singularity(World world, net.minecraft.entity.player.PlayerEntity user) {
        int affected = 0;
        for (Entity entity : world.getOtherEntities(user, user.getBoundingBox().expand(2.6),
                e -> e instanceof LivingEntity living && living.isAlive())) {
            LivingEntity target = (LivingEntity) entity;
            damage(world, target, world.getDamageSources().magic(), 8.0F);
            Vec3d away = target.getPos().subtract(user.getPos()).normalize();
            target.setVelocity(away.x * .85, .55, away.z * .85);
            target.velocityModified = true;
            particles(world, net.minecraft.particle.ParticleTypes.EXPLOSION,
                    target.getX(), target.getY()+.7, target.getZ(), 1);
            particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                    target.getX(), target.getY()+.7, target.getZ(), 24);
            affected++;
        }
        particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                user.getX(), user.getY()+1, user.getZ(), 55);
        return affected > 0;
    }
    private boolean dataLeap(World world, net.minecraft.entity.player.PlayerEntity user) {
        Vec3d v=user.getRotationVector().normalize();
        user.requestTeleport(user.getX()+v.x*5,user.getY()+Math.max(-1,Math.min(2,v.y*3)),user.getZ()+v.z*5);
        particles(world,net.minecraft.particle.ParticleTypes.PORTAL,user.getX(),user.getY()+1,user.getZ(),35);
        return true;
    }
    private boolean codeBurst(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity center = lookedAt(world, user, 16);
        if (center == null) return false;
        int hitCount = 0;
        for (Entity entity : world.getOtherEntities(center, center.getBoundingBox().expand(3.2),
                e -> e instanceof LivingEntity living && living.isAlive() && e != user)) {
            LivingEntity victim = (LivingEntity) entity;
            damage(world, victim, world.getDamageSources().magic(), 5.0F);
            Vec3d away = victim.getPos().subtract(center.getPos()).normalize();
            victim.setVelocity(away.x * 1.0, .55, away.z * 1.0);
            victim.velocityModified = true;
            hitCount++;
        }
        damage(world, center, world.getDamageSources().magic(), 6.0F);
        particles(world, net.minecraft.particle.ParticleTypes.EXPLOSION, center.getX(), center.getY()+.8, center.getZ(), 2);
        particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL, center.getX(), center.getY()+.8, center.getZ(), 65);
        return true;
    }
    private boolean reverseFlow(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target = lookedAt(world, user, 16);
        if (target == null) return false;
        Vec3d direction = target.getPos().subtract(user.getPos()).normalize();
        target.setVelocity(direction.x * 1.65, .48, direction.z * 1.65);
        target.velocityModified = true;
        return PowerCompanions.scheduleReverseFlowBurst(world, target);
    }
    private boolean glitchTrap(World world, net.minecraft.entity.player.PlayerEntity user) {
        return PowerCompanions.placeGlitchTrap(world, user);
    }
    private boolean codeRain(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target = lookedAt(world, user, 20);
        if (target == null || !(world instanceof ServerWorld sw)) return false;
        Vec3d center = target.getPos();
        for (int i = 0; i < 18; i++) {
            double angle = world.getRandom().nextDouble() * Math.PI * 2;
            double radius = world.getRandom().nextDouble() * 3.2;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            for (int step = 0; step < 8; step++) {
                double y = center.y + 5.5 - step * .65;
                sw.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK, x, y, z, 2, .04,.04,.04,.01);
                if (step % 2 == 0) sw.spawnParticles(net.minecraft.particle.ParticleTypes.REVERSE_PORTAL, x, y, z, 2, .07,.07,.07,.015);
            }
        }
        for (Entity entity : world.getOtherEntities(target, target.getBoundingBox().expand(3.5),
                e -> e instanceof LivingEntity living && living.isAlive() && e != user)) {
            damage(world, entity, world.getDamageSources().magic(), 4.0F);
        }
        damage(world, target, world.getDamageSources().magic(), 4.0F);
        world.playSound(null, target.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_BEACON_POWER_SELECT,
                net.minecraft.sound.SoundCategory.PLAYERS, 1.0F, .55F);
        return true;
    }
    private boolean dimensionHook(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target = lookedAt(world, user, 18);
        if (target == null) return false;
        Vec3d direction = user.getPos().add(0, .7, 0).subtract(target.getPos()).normalize();
        target.setVelocity(direction.x * 1.35, .42, direction.z * 1.35);
        target.velocityModified = true;
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0));
        Vec3d start = user.getCameraPosVec(1.0F);
        Vec3d end = target.getPos().add(0, target.getHeight()*.55, 0);
        Vec3d line = end.subtract(start);
        int steps = Math.max(8, (int)(line.length()*6));
        if (world instanceof ServerWorld sw) for (int i=0;i<=steps;i++) {
            Vec3d point = start.add(line.multiply(i/(double)steps));
            sw.spawnParticles(net.minecraft.particle.ParticleTypes.REVERSE_PORTAL, point.x,point.y,point.z, 2,.02,.02,.02,.01);
            if (i%3==0) sw.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK, point.x,point.y,point.z, 1,.015,.015,.015,.005);
        }
        particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                target.getX(), target.getY()+target.getHeight()*.55, target.getZ(), 24);
        return true;
    }
    private boolean massZero(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity t=lookedAt(world,user,18); if(t==null)return false;
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION,80,1));
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING,120,0));
        return true;
    }
    private boolean ghostStep(World world, net.minecraft.entity.player.PlayerEntity user) {
        Vec3d look=user.getRotationVector();
        Vec3d horizontal=new Vec3d(look.x,0,look.z).normalize();
        if(horizontal.lengthSquared()<.001)return false;
        // Prefer the farthest clear landing spot, then fall back to nearer spots.
        for(int distance=7;distance>=2;distance--){
            int baseY=user.getBlockY();
            for(int dy=1;dy>=-2;dy--){
                BlockPos feet=BlockPos.ofFloored(user.getX()+horizontal.x*distance,
                        baseY+dy,user.getZ()+horizontal.z*distance);
                if(!safeSpace(world,feet))continue;
                double x=feet.getX()+.5,z=feet.getZ()+.5,y=feet.getY();
                user.requestTeleport(x,y,z);
                user.setVelocity(Vec3d.ZERO);
                user.velocityModified=true;
                user.fallDistance=0;
                particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,x,y+1,z,38);
                particles(world,net.minecraft.particle.ParticleTypes.END_ROD,x,y+.7,z,14);
                return true;
            }
        }
        user.sendMessage(net.minecraft.text.Text.literal("§cÖnünde ışınlanabileceğin güvenli bir nokta yok."),true);
        return false;
    }
    private boolean dataExplosion(World world, net.minecraft.entity.player.PlayerEntity user) {
        return areaDamage(world,user,6,8,1.2);
    }
    private boolean crackedArmor(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity t=lookedAt(world,user,16); if(t==null)return false;
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS,160,2));
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,100,1));
        return true;
    }
    private boolean echoChain(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity current = lookedAt(world, user, 18);
        if (current == null) return false;
        java.util.Set<java.util.UUID> struck = new java.util.HashSet<>();
        struck.add(current.getUuid());
        Vec3d previous = current.getPos().add(0, current.getHeight()*.55, 0);
        for (int link = 0; link < 4 && current != null; link++) {
            damage(world, current, world.getDamageSources().magic(), 3.5F);
            Vec3d nextPoint = current.getPos().add(0, current.getHeight()*.55, 0);
            Vec3d line = nextPoint.subtract(previous);
            int steps = Math.max(4, (int)(line.length()*6));
            if (world instanceof ServerWorld sw) for (int i=0;i<=steps;i++) {
                Vec3d point = previous.add(line.multiply(i/(double)steps));
                sw.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK, point.x,point.y,point.z, 2,.02,.02,.02,.01);
            }
            previous = nextPoint;
            LivingEntity from = current;
            current = world.getOtherEntities(from, from.getBoundingBox().expand(5.0),
                    e -> e instanceof LivingEntity living && living.isAlive() && e != user && !struck.contains(e.getUuid()))
                    .stream().filter(e -> e instanceof LivingEntity).map(e -> (LivingEntity)e)
                    .min(Comparator.comparingDouble(from::squaredDistanceTo)).orElse(null);
            if (current != null) struck.add(current.getUuid());
        }
        return true;
    }
    private boolean voidWave(World world, net.minecraft.entity.player.PlayerEntity user) {
        int count = 0;
        for (Entity entity : world.getOtherEntities(user, user.getBoundingBox().expand(8.0),
                e -> e instanceof LivingEntity living && living.isAlive())) {
            Vec3d away = entity.getPos().subtract(user.getPos()).normalize();
            entity.setVelocity(away.x * 1.85, .95, away.z * 1.85);
            entity.velocityModified = true;
            count++;
        }
        particles(world, net.minecraft.particle.ParticleTypes.SONIC_BOOM, user.getX(), user.getY()+1, user.getZ(), 1);
        particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL, user.getX(), user.getY()+1, user.getZ(), 90);
        return count > 0;
    }
    private boolean pixelStorm(World world, net.minecraft.entity.player.PlayerEntity user) {
        if (world instanceof ServerWorld sw) {
            for (int ring = 1; ring <= 4; ring++) {
                double radius = ring * 1.7;
                for (int i = 0; i < 24; i++) {
                    double angle = (Math.PI * 2.0 * i / 24.0) + ring * .35;
                    double x = user.getX() + Math.cos(angle) * radius;
                    double z = user.getZ() + Math.sin(angle) * radius;
                    double y = user.getY() + .35 + (i % 4) * .42;
                    sw.spawnParticles(net.minecraft.particle.ParticleTypes.REVERSE_PORTAL, x,y,z, 2,.08,.12,.08,.025);
                    if (i % 2 == 0) sw.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK, x,y+.2,z, 1,.04,.08,.04,.015);
                }
            }
            sw.spawnParticles(net.minecraft.particle.ParticleTypes.EXPLOSION, user.getX(),user.getY()+.8,user.getZ(), 2,.7,.5,.7,.02);
        }
        world.playSound(null, user.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                net.minecraft.sound.SoundCategory.PLAYERS, 1.0F, .55F);
        return areaDamage(world, user, 7.0, 5.0F, .85);
    }
    private boolean realityPin(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity t=lookedAt(world,user,18); if(t==null)return false;
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,120,7));
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING,120,0));
        return true;
    }
    private boolean phaseCage(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity t=lookedAt(world,user,16); if(t==null)return false;
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,100,4));
        t.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS,100,1));
        particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,t.getX(),t.getY()+1,t.getZ(),65);
        return true;
    }
    private boolean eraseField(World world, net.minecraft.entity.player.PlayerEntity user) {
        int n=0;
        for(Entity e:world.getOtherEntities(user,user.getBoundingBox().expand(6),q->q instanceof LivingEntity l&&l.isAlive())){
            LivingEntity t=(LivingEntity)e;
            t.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY,60,0));
            t.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS,60,0));
            damage(world,t,world.getDamageSources().magic(),3); n++;
        }
        particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,user.getX(),user.getY()+1,user.getZ(),55);
        return n>0;
    }



    // Finds nearby ore blocks and briefly marks their exact positions with purple particles.
    private boolean dataScan(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target = lookedAt(world, user, 24);
        if (target == null) {
            user.sendMessage(net.minecraft.text.Text.literal("§cTaranacak bir canlıya bakmalısın."), true);
            return false;
        }
        double maxHealth = target.getMaxHealth();
        double health = Math.max(0.0, target.getHealth());
        double distance = Math.sqrt(user.squaredDistanceTo(target));
        user.sendMessage(net.minecraft.text.Text.literal(String.format(java.util.Locale.ROOT,
                "§d[VERİ TARAMASI] §f%s §7| §c%.1f / %.1f HP §7| §b%.1f blok",
                target.getName().getString(), health, maxHealth, distance)), false);
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                    target.getX(), target.getY()+target.getHeight()*.55, target.getZ(), 38,.3,.45,.3,.04);
            sw.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK,
                    target.getX(), target.getY()+target.getHeight()*.55, target.getZ(), 16,.2,.3,.2,.025);
        }
        return true;
    }

    // Applies a real bone-meal growth pulse to the exact block being targeted.
    private boolean pixelHarvest(World world, net.minecraft.entity.player.PlayerEntity user) {
        if (!(world instanceof ServerWorld sw)) return false;
        var hit = user.raycast(12, 0, false);
        if (!(hit instanceof BlockHitResult blockHit)) return false;
        BlockPos pos = blockHit.getBlockPos();
        var state = sw.getBlockState(pos);
        ItemStack boneMeal = new ItemStack(Items.BONE_MEAL);
        boolean applied = BoneMealItem.useOnFertilizable(boneMeal, sw, pos);
        if (!applied && (state.isOf(Blocks.GRASS_BLOCK) || state.isOf(Blocks.MOSS_BLOCK)
                || state.isOf(Blocks.PODZOL) || state.isOf(Blocks.MYCELIUM))) {
            applied = BoneMealItem.useOnGround(boneMeal, sw, pos, blockHit.getSide());
        }
        if (!applied && state.isOf(Blocks.DIRT) && sw.getBlockState(pos.up()).isAir()) {
            applied = BoneMealItem.useOnGround(boneMeal, sw, pos, blockHit.getSide());
        }
        if (applied) {
            BoneMealItem.createParticles(sw, pos, 24);
            particles(sw, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                    pos.getX()+.5, pos.getY()+.8, pos.getZ()+.5, 24);
            sw.playSound(null, pos, net.minecraft.sound.SoundEvents.ITEM_BONE_MEAL_USE,
                    net.minecraft.sound.SoundCategory.BLOCKS, .8F, 1.0F);
        }
        return applied;
    }

    // Erases fire blocks in a modest radius without damaging terrain or entities.
    private boolean glitchEraser(World world, net.minecraft.entity.player.PlayerEntity user) {
        if (!(world instanceof ServerWorld sw)) return false;
        BlockPos center=user.getBlockPos();
        int removed=0;
        for(BlockPos pos:BlockPos.iterate(center.add(-8,-5,-8),center.add(8,5,8))){
            var state=sw.getBlockState(pos);
            if(state.isOf(Blocks.FIRE)||state.isOf(Blocks.SOUL_FIRE)){
                sw.removeBlock(pos,false);
                removed++;
            }
        }
        // Also erase hostile projectiles so the ability has a visible combat use.
        for(Entity entity:sw.getOtherEntities(user,user.getBoundingBox().expand(10.0),
                e->e instanceof net.minecraft.entity.projectile.ProjectileEntity)){
            entity.discard();
            removed++;
            sw.spawnParticles(net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                    entity.getX(),entity.getY(),entity.getZ(),8,.15,.2,.15,.02);
        }
        particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                user.getX(),user.getY()+1,user.getZ(),40);
        user.sendMessage(net.minecraft.text.Text.literal(removed>0
                ?"§5[HATA SİLGECİ] §fAteş ve düşman mermileri silindi."
                :"§7Yakında silinecek ateş veya düşman mermisi yok."),true);
        return true;
    }

    // Pulls loose item entities into the player's inventory; it does not affect mobs.
    private boolean purpleCollector(World world, net.minecraft.entity.player.PlayerEntity user) {
        int collected = 0;
        for (Entity entity : world.getOtherEntities(user, user.getBoundingBox().expand(8),
                e -> e instanceof net.minecraft.entity.ItemEntity)) {
            net.minecraft.entity.ItemEntity item = (net.minecraft.entity.ItemEntity) entity;
            ItemStack moving = item.getStack().copy();
            if (user.getInventory().insertStack(moving)) {
                item.discard();
                collected++;
            } else if (moving.getCount() != item.getStack().getCount()) {
                item.setStack(moving);
                collected++;
            }
        }
        particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                user.getX(), user.getY()+1, user.getZ(), 26);
        return collected > 0;
    }

    // Cancels nearby hostile projectiles without affecting living entities or blocks.
    private boolean echoCutter(World world, net.minecraft.entity.player.PlayerEntity user) {
        int cleared = 0;
        for (Entity entity : world.getOtherEntities(user, user.getBoundingBox().expand(10.0),
                e -> e instanceof net.minecraft.entity.projectile.ProjectileEntity)) {
            entity.discard();
            cleared++;
        }
        particles(world,net.minecraft.particle.ParticleTypes.SONIC_BOOM,user.getX(),user.getY()+1,user.getZ(),1);
        particles(world,net.minecraft.particle.ParticleTypes.END_ROD,user.getX(),user.getY()+1,user.getZ(),55);
        particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,user.getX(),user.getY()+1,user.getZ(),45);
        world.playSound(null,user.getBlockPos(),net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                net.minecraft.sound.SoundCategory.PLAYERS,.8F,1.7F);
        user.sendMessage(net.minecraft.text.Text.literal("§d[YANKI KESİCİ] §f"+cleared+" mermi yok edildi."),true);
        return cleared>0;
    }


    private static final java.util.Map<java.util.UUID, Vec3d> ECHO_BOOKMARKS = new java.util.HashMap<>();
    private static final java.util.Map<java.util.UUID, net.minecraft.registry.RegistryKey<World>> ECHO_BOOKMARK_DIMENSIONS = new java.util.HashMap<>();

    private boolean echoBookmark(World world, net.minecraft.entity.player.PlayerEntity user) {
        Vec3d saved = ECHO_BOOKMARKS.get(user.getUuid());
        if (saved == null) {
            ECHO_BOOKMARKS.put(user.getUuid(), user.getPos());
            ECHO_BOOKMARK_DIMENSIONS.put(user.getUuid(), world.getRegistryKey());
            particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                    user.getX(), user.getY()+1, user.getZ(), 55);
            user.sendMessage(net.minecraft.text.Text.literal("§a[YANKI KAYDI] §fKonumun kaydedildi."), true);
            return true;
        }
        if (!world.getRegistryKey().equals(ECHO_BOOKMARK_DIMENSIONS.get(user.getUuid()))) {
            user.sendMessage(net.minecraft.text.Text.literal("§cKayıtlı konum başka bir boyutta."), true);
            return false;
        }
        BlockPos origin = BlockPos.ofFloored(saved);
        BlockPos destination = null;
        for (int radius = 0; radius <= 4 && destination == null; radius++) {
            for (int dy = 0; dy >= -3 && destination == null; dy--) {
                for (int dx = -radius; dx <= radius && destination == null; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        BlockPos candidate = origin.add(dx, dy, dz);
                        if (safeSpace(world, candidate)) { destination = candidate.toImmutable(); break; }
                    }
                }
            }
        }
        if (destination == null) {
            user.sendMessage(net.minecraft.text.Text.literal("§cKayıtlı noktanın çevresinde güvenli yer bulunamadı."), true);
            return false;
        }
        user.requestTeleport(destination.getX()+.5,destination.getY(),destination.getZ()+.5);
        user.setVelocity(Vec3d.ZERO);
        user.velocityModified=true;
        user.fallDistance=0;
        ECHO_BOOKMARKS.remove(user.getUuid());
        ECHO_BOOKMARK_DIMENSIONS.remove(user.getUuid());
        particles(world, net.minecraft.particle.ParticleTypes.PORTAL,
                destination.getX()+.5, destination.getY()+1, destination.getZ()+.5, 65);
        world.playSound(null, destination, net.minecraft.sound.SoundEvents.BLOCK_BEACON_ACTIVATE,
                net.minecraft.sound.SoundCategory.PLAYERS, .8F, 1.3F);
        return true;
    }
    private boolean purpleMirror(World world, net.minecraft.entity.player.PlayerEntity user) {
        return PowerCompanions.activatePurpleMirror(world, user);
    }
    private boolean codeCleanse(LivingEntity target) {
        var effects = java.util.List.of(StatusEffects.POISON, StatusEffects.WITHER,
                StatusEffects.BLINDNESS, StatusEffects.NAUSEA, StatusEffects.SLOWNESS,
                StatusEffects.WEAKNESS, StatusEffects.MINING_FATIGUE, StatusEffects.HUNGER,
                StatusEffects.LEVITATION, StatusEffects.DARKNESS, StatusEffects.BAD_OMEN,
                StatusEffects.UNLUCK, StatusEffects.INFESTED, StatusEffects.OOZING,
                StatusEffects.WEAVING);
        boolean removed = false;
        for (var effect : effects) removed |= target.removeStatusEffect(effect);
        if (removed) {
            particles(target.getWorld(), net.minecraft.particle.ParticleTypes.END_ROD,
                    target.getX(), target.getY()+target.getHeight()*.6, target.getZ(), 28);
            target.getWorld().playSound(null, target.getBlockPos(),
                    net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                    net.minecraft.sound.SoundCategory.PLAYERS, .8F, 1.5F);
        }
        return removed;
    }
    private boolean phaseSight(World world, net.minecraft.entity.player.PlayerEntity user) {
        // 300 ticks = 15 seconds. Glowing outlines remain visible through solid blocks.
        for (Entity entity : world.getOtherEntities(user, user.getBoundingBox().expand(24),
                e -> e instanceof LivingEntity living && living.isAlive()
                        && !(e instanceof net.minecraft.entity.player.PlayerEntity))) {
            ((LivingEntity) entity).addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 300, 0));
        }
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 300, 0));
        particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                user.getX(), user.getY()+1, user.getZ(), 45);
        return true;
    }
    private boolean dimensionStitch(World world, net.minecraft.entity.player.PlayerEntity user) {
        ItemStack chosen=ItemStack.EMPTY;
        // The power itself occupies the main hand, so repair the offhand first,
        // then the most damaged repairable item in the inventory.
        ItemStack offhand=user.getOffHandStack();
        if(!offhand.isEmpty()&&offhand.isDamageable()&&offhand.getDamage()>0) chosen=offhand;
        if(chosen.isEmpty()){
            int bestDamage=0;
            for(int slot=0;slot<user.getInventory().size();slot++){
                ItemStack candidate=user.getInventory().getStack(slot);
                if(candidate.isEmpty()||!candidate.isDamageable()||candidate.getDamage()<=bestDamage)continue;
                chosen=candidate;bestDamage=candidate.getDamage();
            }
        }
        if(chosen.isEmpty()) {
            user.sendMessage(net.minecraft.text.Text.literal("§cOnarılabilecek hasarlı bir eşya bulamadım."),true);
            return false;
        }
        int repaired=Math.max(1,chosen.getMaxDamage()/5);
        chosen.setDamage(Math.max(0,chosen.getDamage()-repaired));
        particles(world,net.minecraft.particle.ParticleTypes.END_ROD,user.getX(),user.getY()+1,user.getZ(),35);
        world.playSound(null,user.getBlockPos(),net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,net.minecraft.sound.SoundCategory.PLAYERS,.9F,1.4F);
        user.sendMessage(net.minecraft.text.Text.literal("§d[BOYUT DİKİŞİ] §fEşyanın dayanıklılığı onarıldı."),true);
        return true;
    }


    private boolean entitySwap(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target = lookedAt(world, user, 18);
        if (target == null || !target.isAlive()) return false;
        Vec3d playerPos = user.getPos(), targetPos = target.getPos();
        user.requestTeleport(targetPos.x, targetPos.y, targetPos.z);
        target.requestTeleport(playerPos.x, playerPos.y, playerPos.z);
        particles(world, net.minecraft.particle.ParticleTypes.PORTAL, playerPos.x, playerPos.y+1, playerPos.z, 35);
        particles(world, net.minecraft.particle.ParticleTypes.REVERSE_PORTAL, targetPos.x, targetPos.y+1, targetPos.z, 35);
        return PowerCompanions.scheduleSwapBack(world, user, target, playerPos, targetPos);
    }
    private boolean dataVacuum(World world, net.minecraft.entity.player.PlayerEntity user) {
        LivingEntity target=lookedAt(world,user,16);
        if(target==null || target==user || !target.isAlive()) return false;
        Vec3d pull=user.getPos().add(0,user.getHeight()*.55,0)
                .subtract(target.getPos().add(0,target.getHeight()*.5,0));
        Vec3d direction=pull.normalize();
        target.setVelocity(direction.x*1.45,Math.max(.18,direction.y*.9),direction.z*1.45);
        target.velocityModified=true;
        damage(world,target,world.getDamageSources().magic(),6.0F);
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED,100,0));
        if(world instanceof ServerWorld sw) {
            Vec3d from=target.getPos().add(0,target.getHeight()*.55,0);
            Vec3d to=user.getPos().add(0,user.getHeight()*.55,0);
            Vec3d delta=to.subtract(from);
            int steps=Math.max(12,(int)(delta.length()*9));
            for(int i=0;i<=steps;i++) {
                Vec3d point=from.add(delta.multiply(i/(double)steps));
                sw.spawnParticles(net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,
                        point.x,point.y,point.z,3,.025,.025,.025,.015);
                if(i%3==0) sw.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK,
                        point.x,point.y,point.z,1,.01,.01,.01,.005);
            }
            sw.spawnParticles(net.minecraft.particle.ParticleTypes.EXPLOSION,
                    target.getX(),target.getY()+target.getHeight()*.5,target.getZ(),1,.2,.2,.2,.02);
            sw.playSound(null,target.getBlockPos(),net.minecraft.sound.SoundEvents.BLOCK_BEACON_POWER_SELECT,
                    net.minecraft.sound.SoundCategory.PLAYERS,.8F,.8F);
        }
        user.sendMessage(net.minecraft.text.Text.literal("§5[VERİ ÇEKİMİ] §fHedef sana doğru çekildi; hız kazandın."),true);
        return true;
    }
    private boolean codeAccelerator(net.minecraft.entity.player.PlayerEntity user) {
        return PowerCompanions.giveVoidPickaxe(user);
    }
    private boolean pixelLeap(World world, net.minecraft.entity.player.PlayerEntity user) {
        return PowerCompanions.startPixelLeap(world,user);
    }

    private boolean areaDamage(World world, net.minecraft.entity.player.PlayerEntity user,double radius,float damage,double knockback) {
        int n=0;
        for(Entity e:world.getOtherEntities(user,user.getBoundingBox().expand(radius),q->q instanceof LivingEntity l&&l.isAlive())){
            damage(world,e,world.getDamageSources().magic(),damage);
            Vec3d v=e.getPos().subtract(user.getPos()).normalize(); e.addVelocity(v.x*knockback,.25,v.z*knockback); n++;
        }
        particles(world,net.minecraft.particle.ParticleTypes.REVERSE_PORTAL,user.getX(),user.getY()+1,user.getZ(),45);
        return n>0;
    }
    private LivingEntity lookedAt(World world, net.minecraft.entity.player.PlayerEntity user,double range) {
        Vec3d start=user.getCameraPosVec(1), end=start.add(user.getRotationVector().multiply(range));
        Box box=user.getBoundingBox().stretch(user.getRotationVector().multiply(range)).expand(1.0);
        return world.getOtherEntities(user,box,e->e instanceof LivingEntity l&&l.isAlive())
                .stream().map(e->(LivingEntity)e)
                .filter(e->e.getBoundingBox().expand(.3).raycast(start,end).isPresent())
                .min(Comparator.comparingDouble(user::squaredDistanceTo)).orElse(null);
    }
    private boolean safeSpace(World world,BlockPos feet) {
        return feet.getY()>world.getBottomY() && world.getBlockState(feet).isAir()
                && world.getBlockState(feet.up()).isAir()
                && world.getBlockState(feet.down()).isSolidBlock(world,feet.down())
                && world.getBlockState(feet).getFluidState().isEmpty();
    }
    private void damage(World world,Entity target,net.minecraft.entity.damage.DamageSource source,float amount) {
        if(world instanceof ServerWorld sw)target.damage(sw,source,amount);
    }
    private void particles(World world,net.minecraft.particle.SimpleParticleType type,double x,double y,double z,int count) {
        if(world instanceof ServerWorld sw)sw.spawnParticles(type,x,y,z,count,.35,.55,.35,.08);
    }
}