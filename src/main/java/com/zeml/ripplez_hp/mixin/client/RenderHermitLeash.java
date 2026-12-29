package com.zeml.ripplez_hp.mixin.client;

import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.SummonedStand;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zeml.ripplez_hp.client.HermitClientUtil;
import com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.grapple.SingleGrappleAction;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityRenderer.class)
public abstract class RenderHermitLeash<T extends Entity> {


    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(T p_entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo callbackInfo) {
        if (p_entity instanceof LivingEntity livingEntity) {
            LivingComponentAction action = LivingComponentAction.getComponent(livingEntity);
            if (action.getAction() instanceof SingleGrappleAction grapplingBlock && grapplingBlock.getEndPos() != null && action.getAction().getPhase() != ActionPhase.RECOVERY) {
                int color = 0xc573fb;
                float alpha = 1;
                StandPower power = StandPower.get(livingEntity);
                if (power != null) {
                    StandSkin skin = StandSkinsLoader.getInstance().getSkin(power);
                    if (power.getSummonedStand() instanceof SummonedStand.SyncableSummonedStand stand) {
                        alpha = stand.unsummonAlpha(partialTick);
                    }
                    if (skin != null) {
                        color = skin.getColors().secondary();
                    }
                }
                HermitClientUtil.renderLivingHermitThorns(livingEntity, grapplingBlock.getEndPos(), partialTick, poseStack, bufferSource, alpha, color);
            }
        }
    }


    //The Only reason I'm using Entity Render and not Living Render
    @Shadow
    protected abstract int getBlockLightLevel(T entity, BlockPos blockPos);


    @Inject(method = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z"
            , at = @At("RETURN"), cancellable = true
    )
    private void onShouldRender(T livingEntity, Frustum camera, double camX, double camY, double camZ, CallbackInfoReturnable<Boolean> ci) {
        if (livingEntity instanceof LivingEntity user) {
            LivingComponentAction action = LivingComponentAction.getComponent(user);
            if (action.getAction() instanceof SingleGrappleAction grapplingBlock && grapplingBlock.getEndPos() != null && action.getAction().getPhase() != ActionPhase.RECOVERY) {
                AABB aabb = livingEntity.getBoundingBoxForCulling().inflate(grapplingBlock.getEndPos().distanceTo(user.position()) * 1.2);
                ci.setReturnValue(camera.isVisible(aabb));
            }
        }
    }


}