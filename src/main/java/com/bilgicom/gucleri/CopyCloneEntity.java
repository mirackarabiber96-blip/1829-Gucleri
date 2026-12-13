package com.bilgicom.gucleri;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public final class CopyCloneEntity extends PathAwareEntity {
    public CopyCloneEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.setFireImmune(true);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.MAX_HEALTH, 26.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.30)
                .add(EntityAttributes.ATTACK_DAMAGE, 4.0)
                .add(EntityAttributes.FOLLOW_RANGE, 28.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.18, true));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.75));
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(8, new LookAroundGoal(this));
    }

    public static final class Model extends EntityModel<LivingEntityRenderState> {
        private final ModelPart head;
        private final ModelPart body;
        private final ModelPart leftArm;
        private final ModelPart rightArm;
        private final ModelPart leftLeg;
        private final ModelPart rightLeg;

        public Model(ModelPart root) {
            super(root);
            this.head=root.getChild("head");
            this.body=root.getChild("body");
            this.leftArm=root.getChild("left_arm");
            this.rightArm=root.getChild("right_arm");
            this.leftLeg=root.getChild("left_leg");
            this.rightLeg=root.getChild("right_leg");
        }

        public static TexturedModelData getTexturedModelData() {
            ModelData data=new ModelData();
            ModelPartData root=data.getRoot();
            root.addChild("head",ModelPartBuilder.create().uv(0,0).cuboid(-4,-8,-4,8,8,8),ModelTransform.pivot(0,0,0));
            root.addChild("body",ModelPartBuilder.create().uv(0,16).cuboid(-4,0,-2,8,12,4),ModelTransform.pivot(0,0,0));
            root.addChild("right_arm",ModelPartBuilder.create().uv(24,16).cuboid(-3,-2,-2,4,12,4),ModelTransform.pivot(-5,2,0));
            root.addChild("left_arm",ModelPartBuilder.create().uv(40,16).cuboid(-1,-2,-2,4,12,4),ModelTransform.pivot(5,2,0));
            root.addChild("right_leg",ModelPartBuilder.create().uv(0,32).cuboid(-2,0,-2,4,12,4),ModelTransform.pivot(-2,12,0));
            root.addChild("left_leg",ModelPartBuilder.create().uv(16,32).cuboid(-2,0,-2,4,12,4),ModelTransform.pivot(2,12,0));
            return TexturedModelData.of(data,64,64);
        }

        @Override
        public void setAngles(LivingEntityRenderState state) {
            this.head.yaw=state.relativeHeadYaw*(float)(Math.PI/180.0);
            this.head.pitch=state.pitch*(float)(Math.PI/180.0);
            this.rightArm.pitch=(float)Math.cos(state.age*.09F)*.12F;
            this.leftArm.pitch=-(float)Math.cos(state.age*.09F)*.12F;
        }
    }

    public static final class Renderer extends MobEntityRenderer<CopyCloneEntity, LivingEntityRenderState> {
        public Renderer(EntityRendererFactory.Context context) {
            super(context,new Model(context.getPart(new net.minecraft.client.render.entity.model.EntityModelLayer(
                    Identifier.of(GucleriMod.MOD_ID,"kopya_klon"),"main"))),.35F);
        }

        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }

        @Override
        public Identifier getTexture(LivingEntityRenderState state) {
            return Identifier.of(GucleriMod.MOD_ID,"textures/entity/kopya_klon.png");
        }

        @Override
        public void updateRenderState(CopyCloneEntity entity, LivingEntityRenderState state, float tickDelta) {
            super.updateRenderState(entity,state,tickDelta);
        }
    }
}