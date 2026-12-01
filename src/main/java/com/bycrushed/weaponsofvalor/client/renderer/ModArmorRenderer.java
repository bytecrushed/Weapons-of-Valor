package com.bycrushed.weaponsofvalor.client.renderer;

import com.bycrushed.weaponsofvalor.item.ModArmorItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.Color;
import software.bernie.geckolib.util.RenderUtil;

public class ModArmorRenderer<T extends ModArmorItem> extends GeoArmorRenderer<T> {
    protected GeoBone cape = null;
    protected GeoBone frontCape = null;
    protected GeoBone leftLegCloth = null;
    protected GeoBone rightLegCloth = null;
    protected GeoBone braid = null;
    protected GeoBone epicFightCape = null;
    private final float crouchingCapeOffset = 3.5f;

    public ModArmorRenderer(GeoModel<T> model) {
        super(model);
    }

    @Override
    public Color getRenderColor(T animatable, float partialTick, int packedLight) {
        return Color.WHITE;
    }

    @Nullable
    public GeoBone getCapeBone(GeoModel<T> model) {
        return model.getBone("armorCape").orElse(null);
    }

    @Nullable
    public GeoBone getFrontCapeBone(GeoModel<T> model) {
        return model.getBone("armorFrontCape").orElse(null);
    }

    @Nullable
    public GeoBone getLeftLegClothBone(GeoModel<T> model) {
        return model.getBone("armorLeftLegCloth").orElse(null);
    }

    @Nullable
    public GeoBone getRightLegClothBone(GeoModel<T> model) {
        return model.getBone("armorRightLegCloth").orElse(null);
    }

    @Nullable
    public GeoBone getBraidBone(GeoModel<T> model) {
        return model.getBone("armorBraid").orElse(null);
    }

    @Nullable
    public GeoBone getEpicFightCapeBone(GeoModel<T> model) {
        return model.getBone("armorCapeEpicFight").orElse(null);
    }

    @Override
    protected void grabRelevantBones(BakedGeoModel bakedModel) {
        super.grabRelevantBones(bakedModel);
        GeoModel<T> model = this.getGeoModel();
        this.cape = this.getCapeBone(model);
        this.frontCape = this.getFrontCapeBone(model);
        this.leftLegCloth = this.getLeftLegClothBone(model);
        this.rightLegCloth = this.getRightLegClothBone(model);
        this.braid = this.getBraidBone(model);
        this.epicFightCape = this.getEpicFightCapeBone(model);
    }

    @Override
    protected void applyBoneVisibilityBySlot(EquipmentSlot currentSlot) {
        super.applyBoneVisibilityBySlot(currentSlot);
        this.setExtraBonesVisible(currentSlot == EquipmentSlot.HEAD, currentSlot == EquipmentSlot.CHEST);
    }

    @Override
    public void applyBoneVisibilityByPart(EquipmentSlot currentSlot, ModelPart currentPart, HumanoidModel<?> model) {
        super.applyBoneVisibilityByPart(currentSlot, currentPart, model);
        this.setExtraBonesVisible(currentPart == model.head, currentPart == model.body);
    }

    @Override
    public void preRender(PoseStack poseStack, T animatable, BakedGeoModel model, @Nullable MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
        if (this.frontCape != null) {
            ModCapePhysics.setFrontLegCapeAngle(this, this.frontCape);
        }
        if (this.cape != null) {
            Entity entity = this.currentEntity;
            if (entity instanceof Player player) {
                ModCapePhysics.applyCapeRotation(player, this.cape, partialTick);
            } else {
                this.cape.updateRotation((float) (-Math.toRadians(5.0)), 0.0f, 0.0f);
            }
        }
        if (this.braid != null && this.currentEntity instanceof Player player) {
            ModCapePhysics.applyBraidRotation(player, this.braid, partialTick);
        }
    }

    @Override
    protected void applyBaseTransformations(HumanoidModel<?> baseModel) {
        super.applyBaseTransformations(baseModel);
        if (this.cape != null) {
            ModelPart bodyPart = baseModel.body;
            float yPos = this.crouching ? bodyPart.y - this.crouchingCapeOffset : bodyPart.y;
            this.cape.updatePosition(bodyPart.x, yPos, bodyPart.z);
        }
        if (this.frontCape != null) {
            ModelPart leftLegPart = baseModel.leftLeg;
            this.frontCape.updatePosition(leftLegPart.x - 1.95f, 13.0f - leftLegPart.y, leftLegPart.z - 0.1f);
        }
        if (this.leftLegCloth != null) {
            ModelPart leftLegPart = baseModel.leftLeg;
            RenderUtil.matchModelPartRot(leftLegPart, this.leftLegCloth);
            this.leftLegCloth.updatePosition(leftLegPart.x - 2.0f, 12.0f - leftLegPart.y, leftLegPart.z);
        }
        if (this.rightLegCloth != null) {
            ModelPart rightLegPart = baseModel.rightLeg;
            RenderUtil.matchModelPartRot(rightLegPart, this.rightLegCloth);
            this.rightLegCloth.updatePosition(rightLegPart.x + 2.0f, 12.0f - rightLegPart.y, rightLegPart.z);
        }
    }

    @Override
    public void setAllVisible(boolean pVisible) {
        super.setAllVisible(pVisible);
        this.setExtraBonesVisible(pVisible, pVisible);
    }

    private void setExtraBonesVisible(boolean headVisible, boolean bodyVisible) {
        boolean showCape = bodyVisible;
        boolean hasEpicCape = this.epicFightCape != null;
        this.setBoneVisible(this.cape, showCape && !hasEpicCape);
        this.setBoneVisible(this.epicFightCape, showCape && hasEpicCape);
        this.setBoneVisible(this.braid, headVisible);
        this.setBoneVisible(this.frontCape, bodyVisible);
        this.setBoneVisible(this.leftLegCloth, bodyVisible);
        this.setBoneVisible(this.rightLegCloth, bodyVisible);
    }
}
