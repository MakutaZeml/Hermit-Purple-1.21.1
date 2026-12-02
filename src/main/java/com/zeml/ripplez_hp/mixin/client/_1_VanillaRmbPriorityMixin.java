package com.zeml.ripplez_hp.mixin.client;

import com.github.standobyte.jojo.client.input.controlscheme.ClientKey;
import com.github.standobyte.jojo.client.input.interactionclick._1_VanillaRmbPriority;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.entity_puppetcontrol.client.ClientEntityController;
import com.zeml.ripplez_hp.init.HermitDataComponents;
import com.zeml.ripplez_hp.powersystem.standpower.type.EmperorType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = _1_VanillaRmbPriority.class, remap = false)
public class _1_VanillaRmbPriorityMixin {


    @Inject(method = "Lcom/github/standobyte/jojo/client/input/interactionclick/_1_VanillaRmbPriority;forceUseVanillaRMBIfApplicable(Lnet/minecraft/client/Minecraft;Lcom/github/standobyte/jojo/client/input/controlscheme/ClientKey;)Z",
            at = @At("HEAD"), cancellable = true)
    private static void onForcing(Minecraft mc, ClientKey pressedKey, CallbackInfoReturnable<Boolean> ci) {
        LivingEntity useAsEntity = null;
        if (ClientUtil.getCameraEntity() == mc.player) {
            useAsEntity = mc.player;
        } else {
            ClientEntityController controller = ClientEntityController.getInstance();
            if (controller != null && controller.entityAsLiving != null) {
                useAsEntity = controller.entityAsLiving;
            }
        }
        if (useAsEntity != null) {
            StandPower power = StandPower.get(useAsEntity);
            if (power != null && power.getPowerType() instanceof EmperorType) {
                if ((useAsEntity.getMainHandItem().get(HermitDataComponents.EMPEROR) != null && useAsEntity.getUsedItemHand() == InteractionHand.MAIN_HAND) ||
                        (useAsEntity.getUsedItemHand() == InteractionHand.OFF_HAND && useAsEntity.getOffhandItem().get(HermitDataComponents.EMPEROR) != null)) {
                    ci.setReturnValue(false);
                    return;
                }
            }
        }

    }

}