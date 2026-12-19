package com.bilgicom.gucleri;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Identifier;

public final class CopyCloneRenderer extends MobEntityRenderer<CopyCloneEntity, CopyCloneRenderer.CloneState, CopyCloneRenderer.Model> {
    public static final EntityModelLayer MODEL_LAYER = new EntityModelLayer(
            Identifier.of(GucleriMod.MOD_ID, "kopya_klon"), "main");

    public static final class CloneState extends LivingEntityRenderState {
        public boolean miniCopy;
    }

    public CopyCloneRenderer(EntityRendererFactory.Context context) {
        super(context, new Model(context.getPart(MODEL_LAYER)), .35F);
    }

    @Override
    public CloneState createRenderState() {
        return new CloneState();
    }

    @Override
    public void updateRenderState(CopyCloneEntity entity, CloneState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.miniCopy = entity.getCommandTags().contains("1829_mini_copy");
    }

    @Override
    public Identifier getTexture(CloneState state) {
        return Identifier.of(GucleriMod.MOD_ID, state.miniCopy
                ? "textures/entity/minik_kopya.png"
                : "textures/entity/kopya_klon.png");
    }

    public static final class Model extends EntityModel<CloneState> {
        private final ModelPart head;
        private final ModelPart leftArm;
        private final ModelPart rightArm;

        public Model(ModelPart root) {
            super(root);
            head = root.getChild("head");
            leftArm = root.getChild("left_arm");
            rightArm = root.getChild("right_arm");
        }

        public static TexturedModelData getTexturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            root.addChild("head", ModelPartBuilder.create().uv(0,0).cuboid(-4,-8,-4,8,8,8), ModelTransform.pivot(0,0,0));
            root.addChild("body", ModelPartBuilder.create().uv(16,16).cuboid(-4,0,-2,8,12,4), ModelTransform.pivot(0,0,0));
            root.addChild("right_arm", ModelPartBuilder.create().uv(40,16).cuboid(-3,-2,-2,4,12,4), ModelTransform.pivot(-5,2,0));
            root.addChild("left_arm", ModelPartBuilder.create().uv(32,48).cuboid(-1,-2,-2,4,12,4), ModelTransform.pivot(5,2,0));
            root.addChild("right_leg", ModelPartBuilder.create().uv(0,16).cuboid(-2,0,-2,4,12,4), ModelTransform.pivot(-2,12,0));
            root.addChild("left_leg", ModelPartBuilder.create().uv(16,48).cuboid(-2,0,-2,4,12,4), ModelTransform.pivot(2,12,0));
            return TexturedModelData.of(data,64,64);
        }

        @Override
        public void setAngles(CloneState state) {
            head.yaw = state.yawDegrees * (float)(Math.PI/180.0);
            head.pitch = state.pitch * (float)(Math.PI/180.0);
            rightArm.pitch = (float)Math.cos(state.age * .09F) * .12F;
            leftArm.pitch = -(float)Math.cos(state.age * .09F) * .12F;
        }
    }
}
