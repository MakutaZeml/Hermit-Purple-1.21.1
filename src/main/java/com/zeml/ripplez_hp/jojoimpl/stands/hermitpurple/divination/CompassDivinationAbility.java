package com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.divination;

import com.github.standobyte.jojo.mechanics.voiceline.VoiceLineServerSide;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.AvailableAbilities;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandUtil;
import com.zeml.ripplez_hp.init.AddonDataAttachmentTypes;
import com.zeml.ripplez_hp.init.AddonSoundEvents;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.LodestoneTracker;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class CompassDivinationAbility extends MapDivinationAbility {

    public CompassDivinationAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        createActionObj = CompassDivination::new;
        setDefaultPhaseLength(ActionPhase.PERFORM, 200);
        setDefaultPhaseLength(ActionPhase.RECOVERY,5);
    }

    @Override
    public Ability replaceWithSubAbility(Power<?> context, AvailableAbilities abilities) {
        StandPower standPower = PowerClass.STAND.cast(context);
        if (context.getUser() != null && context.getUser().getItemInHand(InteractionHand.OFF_HAND).is(Items.COMPASS)
                && standPower != null) {
            abilities.replaceOtherAbilityWith(context, "hp_doxx", this);
        }
        return super.replaceWithSubAbility(context, abilities);
    }


    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        LivingEntity user = context.getUser();
        if (user != null && user.getItemInHand(InteractionHand.OFF_HAND).is(Items.COMPASS) &&
                user.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
            return ConditionCheck.POSITIVE;
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class CompassDivination extends MapDivinationAbility.Divination {
        private ItemStack brujula;

        public CompassDivination(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onButtonStopHold() {
            if (getPhase() == ActionPhase.PERFORM) {
                setPhase(ActionPhase.RECOVERY,0);
                syncPhaseChanges();
            }
        }

        @Override
        public void actionPerformStart() {
            ItemStack itemStack = performer.getItemInHand(InteractionHand.OFF_HAND);
            StandPower standPower = StandPower.get(performer);
            if (blockPos != null && isStackRight(itemStack) && standPower != null) {
                brujula = itemStack.copyWithCount(1);
                itemStack.shrink(1);
                Optional<GlobalPos> globalPos;
                if (performer.getData(AddonDataAttachmentTypes.HERMIT_DATA).getMode() < 4 && entity != null && entity != performer) {
                    globalPos = Optional.of(new GlobalPos(entity.level().dimension(), blockPos));
                } else if (entity == performer && performer instanceof Player player) {
                    globalPos = player.getLastDeathLocation();
                } else {
                    globalPos = Optional.of(new GlobalPos(this.level().dimension(), blockPos));
                }
                if (globalPos.isPresent()) {
                    if (!level().isClientSide) {
                        LodestoneTracker tracker = new LodestoneTracker(globalPos, false);
                        String displayName = "filled_map.divination";
                        brujula.set(DataComponents.LODESTONE_TRACKER, tracker);
                        brujula.set(DataComponents.ITEM_NAME, Component.translatable(displayName, target));
                        performer.setItemInHand(InteractionHand.MAIN_HAND, itemStack);
                        performer.setItemInHand(InteractionHand.OFF_HAND, brujula);
                        standPower.addExp(.25f);
                        VoiceLineServerSide.play(performer, AddonSoundEvents.DIVINATION, 0, false);
                        StandUtil.broadcastSound((ServerLevel) level(), performer.position(), AddonSoundEvents.SUMMON_HP, true, standPower, performer.getSoundSource(), 1, 1);

                        if (performer.getData(AddonDataAttachmentTypes.HERMIT_DATA).getMode() > 4) {
                            setPhase(ActionPhase.RECOVERY, 1);
                            syncPhaseChanges();
                        }
                    }
                } else {
                    setPhase(ActionPhase.RECOVERY, 1);
                    syncPhaseChanges();
                }
            }
        }

        @Override
        public void actionTick() {
            if (getPhase() == ActionPhase.PERFORM && curPhaseTick > 2) {
                if (!this.level().isClientSide && brujula != null && curPhaseTick % 20 == 1 && this.entity != null) {
                    GlobalPos globalPos = new GlobalPos(entity.level().dimension(), this.entity.getOnPos());
                    LodestoneTracker tracker = new LodestoneTracker(Optional.of(globalPos), false);
                    this.brujula.set(DataComponents.LODESTONE_TRACKER, tracker);
                    StandPower standPower = StandPower.get(performer);
                    if (standPower != null) {
                        standPower.addExp(.07F);
                    }
                }
            }
        }

        @Override
        public Item itemNeeded() {
            return Items.COMPASS;
        }


        @Override
        public boolean canBeCancelledInto(@Nullable EntityActionType cancellingAbility) {
            return phase == ActionPhase.PERFORM || super.canBeCancelledInto(cancellingAbility);
        }
    }
}