package com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.grapple;

import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.client.sound.sounds.EntityLingeringSoundInstance;
import com.github.standobyte.jojo.mechanics.voiceline.VoiceLineServerSide;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.util.functions.JojoModUtil;
import com.zeml.ripplez_hp.core.packets.server.SomeHowSyncEndPosPacket;
import com.zeml.ripplez_hp.init.AddonSoundEvents;
import com.zeml.ripplez_hp.init.HermitTags;
import com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.HermitAction;
import com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.grapple.entity.GrappleBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;


public class GrappleBlockAbility extends HermitAction {
    public GrappleBlockAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, GrapplingBlock::new);
        setDefaultPhaseLength(ActionPhase.BUTTON_CHARGE, 7);
        setDefaultPhaseLength(ActionPhase.WINDUP, 30);
        setDefaultPhaseLength(ActionPhase.PERFORM, Integer.MAX_VALUE);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 10);
        usageGroup = AbilityUsageGroup.UTILITY;
    }

    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
       /* if (action.getPowerUser() != null && !action.getPowerUser().onGround()) {
            return ActionAnimIdentifier.getOrCreate(abilityId.nameInMoveset().concat("_air"), false);
        }*/
        return super.getEntityAnim(action);
    }

    public static class GrapplingBlock extends EntityActionInstance {
        protected GrappleBlockEntity grappleBlock;
        public Vec3 endPos;

        public GrapplingBlock(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onActionSet(@Nullable EntityActionInstance prevAction) {


        }

        @Override
        public void actionTick() {
            switch (getPhase()) {
                case WINDUP -> {
                    windUpStuff();
                }
                case PERFORM -> {
                    performStuff();
                }
                case RECOVERY -> {
                    performer.resetFallDistance();
                    if (grappleBlock != null) {
                        grappleBlock.remove(Entity.RemovalReason.DISCARDED);
                        grappleBlock = null;
                    }
                }
            }

        }

        public void windUpStuff() {
            if (grappleBlock != null) {
                endPos = grappleBlock.position();

                double length = grappleBlock.getDeltaMovement().length();
                Vec3 view = performer.getViewVector(phasePartialTick).normalize().scale(length);
                grappleBlock.setDeltaMovement(view);

                if (grappleBlock.isAttached()) {
                    setPhase(ActionPhase.PERFORM, 0);
                    syncPhaseChanges();
                } else if (curPhaseTick > 20) {
                    setPhase(ActionPhase.RECOVERY, 0);
                    syncPhaseChanges();
                }

            }
        }

        public void performStuff() {
            StandPower power = StandPower.get(performer);
            if (endPos != null) {
                if (power != null) {
                    if (!level().isClientSide) {
                        if ((level().getBlockState(grappleBlock.blockPosition()).isAir()) && curPhaseTick > 5) {
                            setPhase(ActionPhase.RECOVERY, 0);
                            syncPhaseChanges();
                        }
                    }
                    Entity dragged = performer.getVehicle() != null ? performer.getVehicle() : performer;
                    dragged.resetFallDistance();
                    Vec3 vecTo = endPos.subtract(performer.position().add(0, 1.5, 0));
                    if (vecTo.length() > 1) {
                        dragTarget(dragged, vecTo.normalize().multiply(1.5, 1.5, 1.5));
                        power.addExp(.01f);
                        power.consumeStamina(2);
                    } else {
                        dragTarget(dragged, Vec3.ZERO);
                    }
                }

            }
            if (power == null || !power.isSummoned()) {
                setPhase(ActionPhase.RECOVERY, 0);
                syncPhaseChanges();
            }
        }


        public @Nullable Vec3 getEndPos() {
            return endPos;
        }

        @Override
        public void onSetPhase(ActionPhase newPhase) {
            switch (newPhase) {
                case WINDUP -> {
                    grappleBlock = new GrappleBlockEntity(performer, level());
                    grappleBlock.shootFromRotation(performer, 1.5f, 1);
                    level().addFreshEntity(grappleBlock);

                    StandPower power = StandPower.get(performer);
                    if (power != null && level().isClientSide) {
                        ClientsideSoundsHelper.playNonVanillaClassSound(new EntityLingeringSoundInstance(ClientsideSoundsHelper.withStandSkin(
                                AddonSoundEvents.HP_VINE_THROW.get(), power),
                                performer.getSoundSource(), 1, 1, performer, level()));
                    }
                    BlockPos pos = performer.blockPosition();
                    boolean thisIsntTheCar = false;
                    for (int i = 0; i < 5; i++) {
                        if (level().getBlockState(pos).is(HermitTags.Blocks.NOT_CAR)) {
                            thisIsntTheCar = true;
                            break;
                        }
                        pos = pos.below();
                    }

                    if (thisIsntTheCar && !performer.onGround() && !level().isClientSide()) {
                        VoiceLineServerSide.play(performer, AddonSoundEvents.THE_CAR, 0, false);
                    }
                }
                case PERFORM -> {
                    if (!level().isClientSide)
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new SomeHowSyncEndPosPacket(performer.getId(), this.id, endPos));
                }
            }


        }


        public void performThis(double distance, Vec3 end) {
            this.endPos = end;
        }


        @Override
        public void onButtonStopHold() {
            if (getPhase() != ActionPhase.RECOVERY) {
                setPhase(ActionPhase.RECOVERY, 0);
                syncPhaseChanges();
            }
            if (grappleBlock != null) {
                grappleBlock.remove(Entity.RemovalReason.DISCARDED);
                grappleBlock = null;
            }

        }

        protected void dragTarget(Entity entity, Vec3 vec) {
            entity = entity.getRootVehicle();
            doDragEntity(entity, vec);
            if (entity instanceof StandEntity) {
                LivingEntity standUser = ((StandEntity) entity).getUser();
                if (standUser != null) {
                    doDragEntity(entity, vec);
                }
            }
        }


        private void doDragEntity(Entity entity, Vec3 vec) {
            if (!level().isClientSide) {
                entity.setDeltaMovement(vec);
                JojoModUtil.forceSyncMotion(entity);
            }
        }

        @Override
        public boolean canBeCancelledInto(@Nullable EntityActionType cancellingAbility) {
            if (cancellingAbility instanceof WeakGrappleBlockInput) {
                return false;
            }
            return super.canBeCancelledInto(cancellingAbility);
        }

        public GrappleBlockEntity getGrappleBlock() {
            return grappleBlock;
        }
    }


}