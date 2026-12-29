package com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.client.renderer;

import com.github.standobyte.jojo.client.ClientGlobals;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.SummonedStand;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zeml.ripplez_hp.client.HermitClientUtil;
import com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.grapple.entity.GrappleBlockEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class GrappleBlockRenderer extends SimpleEntityRenderer<GrappleBlockEntity, EntityModel<GrappleBlockEntity>> {
    public GrappleBlockRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager);
    }


    @Override
    public void render(GrappleBlockEntity entity, float yRotation, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (!entity.isInvisible() && entity.getOwner() != null && ClientGlobals.canSeeStands) {
            int color = 0xc573fb;
            float alpha = 1;
            if (entity.standPower() != null) {
                StandPower power = entity.standPower();
                StandSkin skin = StandSkinsLoader.getInstance().getSkin(power);
                if (power.getSummonedStand() instanceof SummonedStand.SyncableSummonedStand stand) {
                    alpha = stand.unsummonAlpha(partialTick);
                }
                if (skin != null) {
                    color = skin.getColors().secondary();
                }
            }
            Vec3 position = entity.getOwner().getPosition(partialTick).add(0, entity.getOwner().getBbHeight() * 3 / 4, 0);
            HermitClientUtil.renderLivingHermitThorns(entity, position, partialTick, poseStack, buffer, alpha, color);


        }
        super.render(entity, yRotation, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public boolean shouldRender(GrappleBlockEntity livingEntity, Frustum camera, double camX, double camY, double camZ) {
        if (!livingEntity.shouldRender(camX, camY, camZ)) {
            return false;
        } else if (livingEntity.noCulling) {
            return true;
        } else {
            double range = livingEntity.getOwner() == null ? 20 : livingEntity.getOwner().distanceTo(livingEntity);
            AABB aabb = livingEntity.getBoundingBoxForCulling().inflate(.75 + range * 1.5);

            if (aabb.hasNaN() || aabb.getSize() == 0.0) {
                aabb = new AABB(livingEntity.getX() - 2.0, livingEntity.getY() - 2.0, livingEntity.getZ() - 2.0, livingEntity.getX() + 2.0, livingEntity.getY() + 2.0, livingEntity.getZ() + 2.0);
            }
            return camera.isVisible(aabb);
        }
    }


}