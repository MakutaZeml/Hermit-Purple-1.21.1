package com.zeml.ripplez_hp.mixin.client;

import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery;
import com.github.standobyte.jojo.powersystem.entityaction.ActionOBB;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.v1_21_4_stuff.renderstate.LivingEntityRenderState;
import com.zeml.ripplez_hp.core.HermitPurpleAddon;
import com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.grapple.GrappleBlockAbility;
import com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.grapple.GrappleEntityAbility;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import team.unnamed.mocha.runtime.value.ObjectValue;

@Mixin(value = AnimMolangQuery.class, remap = false)
public abstract class AnimMolangQueryMixin implements ObjectValue {

    @Mixin(value = AnimMolangQuery.AnimMolangVariables.class, remap = false)
    public static class AnimMolangVariablesMixin {

        @Inject(method = "Lcom/github/standobyte/jojo/client/entityanim/molang/AnimMolangQuery$AnimMolangVariables;extract(Lnet/minecraft/world/entity/LivingEntity;F)Lcom/github/standobyte/jojo/client/entityanim/molang/AnimMolangQuery$AnimMolangVariables;"
                , at = @At("RETURN"), cancellable = true)
        private static void onExtract(LivingEntity entity, float partialTick, CallbackInfoReturnable<AnimMolangQuery.AnimMolangVariables> ci) {
            if (LivingComponentAction.getCurEntityAction(entity) instanceof GrappleBlockAbility.GrapplingBlock action && action.getPhase() == ActionPhase.PERFORM) {
                AnimMolangQuery.AnimMolangVariables state = AnimMolangQuery.AnimMolangVariables.reusedState;

                state.xRot = LivingEntityRenderState.getXRot(entity, partialTick);
                Vec3 vec = action.endPos;
                if (vec != null) {
                    double pitch = Math.atan(-(vec.y - entity.getY()) / vec.subtract(entity.position()).horizontalDistance());
                    state.yRot = (float) Math.toDegrees(pitch);

                    /** This is the other rot **/
                    double degYaw = (float) Math.toDegrees(Math.atan2(vec.z - entity.getZ(), vec.x - entity.getX())) + 90;
                    double rot = entity.getYRot()%360;
                    float deltaRot = (float) ((degYaw - rot));
                    if (Math.abs(deltaRot) > 180) {
                        deltaRot = deltaRot%180;
                    }

                    state.extendablePartLength = deltaRot;



                    ci.setReturnValue(state);
                }

            }

        }

    }
}