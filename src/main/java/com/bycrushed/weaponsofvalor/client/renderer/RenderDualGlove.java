package com.bycrushed.weaponsofvalor.client.renderer;

import com.google.gson.JsonElement;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.item.RenderItemBase;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

public class RenderDualGlove extends RenderItemBase {
    public RenderDualGlove(JsonElement jsonElement) {
        super(jsonElement);
    }

    @Override
    public void renderItemInHand(
            ItemStack stack,
            LivingEntityPatch<?> entitypatch,
            InteractionHand hand,
            OpenMatrix4f[] poses,
            MultiBufferSource buffer,
            PoseStack poseStack,
            int packedLight,
            float partialTicks
    ) {
        super.renderItemInHand(stack, entitypatch, hand, poses, buffer, poseStack, packedLight, partialTicks);

        if (hand == InteractionHand.MAIN_HAND) {
            LivingEntity entity = (LivingEntity) entitypatch.getOriginal();
            if (entity.getOffhandItem().isEmpty()) {
                OpenMatrix4f offhandMatrix = this.getCorrectionMatrix(entitypatch, InteractionHand.OFF_HAND, poses);
                if (offhandMatrix != null) {
                    poseStack.pushPose();
                    MathUtils.mulStack(poseStack, offhandMatrix);
                    itemInHandRenderer.renderItem(
                            entity,
                            stack,
                            ItemDisplayContext.THIRD_PERSON_LEFT_HAND,
                            true,
                            poseStack,
                            buffer,
                            packedLight
                    );
                    poseStack.popPose();
                }
            }
        }
    }
}
