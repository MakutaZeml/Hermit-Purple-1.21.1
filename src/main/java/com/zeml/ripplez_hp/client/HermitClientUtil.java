package com.zeml.ripplez_hp.client;

import com.github.standobyte.jojo.client.ClientGlobals;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.SummonedStand;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class HermitClientUtil {

    public static void vertex(PoseStack.Pose pose, VertexConsumer vertexConsumer,
                              int packedLight, int packedOverlay, float red, float green, float blue, float alpha,
                              float offsetX, float offsetY, float offsetZ,
                              float texU, float texV,
                              float normalX, float normalY, float normalZ) {

        vertexConsumer
                .addVertex(pose.pose(), offsetX, offsetY, offsetZ)
                .setColor(red, green, blue, alpha)
                .setUv(texU, texV)
                .setOverlay(packedOverlay)
                .setUv2(packedLight & 65535, packedLight >> 16 & 65535)
                .setNormal(pose, normalX, normalY, normalZ);
    }

    public static void renderLivingHermitThorns(Entity entity, Vec3 vecPos, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, float alpha, int color) {
        if (!ClientGlobals.canSeeStands || entity.isInvisible()) {
            return;
        }

        poseStack.pushPose();
        double d0 = (double) (entity.getPreciseBodyRotation(partialTick) * 0.017453292F) + 1.5707963267948966;
        Vec3 vec31 = new Vec3(0, entity.getBbHeight() * 3 / 4, 0);
        double d1 = Math.cos(d0) * vec31.z + Math.sin(d0) * vec31.x;
        double d2 = Math.sin(d0) * vec31.z - Math.cos(d0) * vec31.x;
        double d3 = Mth.lerp(partialTick, entity.xo, entity.getX()) + d1;
        double d4 = Mth.lerp(partialTick, entity.yo, entity.getY()) + vec31.y;
        double d5 = Mth.lerp(partialTick, entity.zo, entity.getZ()) + d2;
        poseStack.translate(d1, vec31.y, d2);
        float f = (float) (vecPos.x - d3);
        float f1 = (float) (vecPos.y - d4);
        float f2 = (float) (vecPos.z - d5);
        VertexConsumer vertexconsumer = bufferSource.getBuffer(RenderType.leash());
        Matrix4f matrix4f = poseStack.last().pose();
        float f4 = Mth.invSqrt(f * f + f2 * f2) * 0.025F / 2.0F;
        float f5 = f2 * f4;
        float f6 = f * f4;
        BlockPos blockpos = BlockPos.containing(vecPos);
        BlockPos blockpos1 = BlockPos.containing(vec31);
        int i = getBlockLightL(entity.level(), blockpos);
        int j = getBlockLightL(entity.level(), blockpos1);
        int k = entity.level().getBrightness(LightLayer.SKY, blockpos);
        int l = entity.level().getBrightness(LightLayer.SKY, blockpos1);

        int j1;
        for (j1 = 0; j1 <= 24; ++j1) {
            HermitClientUtil.addVertexPair(vertexconsumer, matrix4f, f, f1, f2, i, j, k, l, 0.025F, 0.025F, f5, f6, j1, false, color, alpha);
        }

        for (j1 = 24; j1 >= 0; --j1) {
            HermitClientUtil.addVertexPair(vertexconsumer, matrix4f, f, f1, f2, i, j, k, l, 0.025F, 0.0F, f5, f6, j1, true, color, alpha);
        }
        poseStack.popPose();
    }

    public static void addVertexPair(VertexConsumer buffer, Matrix4f pose, float startX, float startY, float startZ,
                                     int entityBlockLight, int holderBlockLight, int entitySkyLight, int holderSkyLight,
                                     float yOffset, float dy, float dx, float dz, int index, boolean reverse, int color, float alpha) {
        float f = (float) index / 24.0F;
        int i = (int) Mth.lerp(f, (float) entityBlockLight, (float) holderBlockLight);
        int j = (int) Mth.lerp(f, (float) entitySkyLight, (float) holderSkyLight);
        int k = LightTexture.pack(i, j);
        float f1 = index % 2 == (reverse ? 1 : 0) ? 0.7F : 1.0F;
        float f2 = (((color & 0xFFFFFF) >> 16) & 0xFF) * f1;
        float f3 = (((color & 0xFFFFFF) >> 8) & 0xFF) * f1;
        float f4 = ((color & 0xFFFFFF) & 0xFF) * f1;
        float f5 = startX * f;
        float f6 = startY > 0.0F ? startY * f * f : startY - startY * (1.0F - f) * (1.0F - f);
        float f7 = startZ * f;
        buffer.addVertex(pose, f5 - dx, f6 + dy, f7 + dz).setColor(f2 / 255, f3 / 255, f4 / 255, alpha).setLight(k);
        buffer.addVertex(pose, f5 + dx, f6 + yOffset - dy, f7 - dz).setColor(f2 / 255, f3 / 255, f4 / 255, alpha).setLight(k);
    }

    public static int getBlockLightL(Level level, BlockPos pos) {
        return level.getBrightness(LightLayer.BLOCK, pos);
    }


}
