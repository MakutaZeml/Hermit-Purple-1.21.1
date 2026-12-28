package com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.divination;

import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.mechanics.voiceline.VoiceLineServerSide;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandUtil;
import com.zeml.ripplez_hp.core.packets.client.SetColorPacket;
import com.zeml.ripplez_hp.init.AddonDataAttachmentTypes;
import com.zeml.ripplez_hp.init.AddonSoundEvents;
import com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.HermitAction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.MapItemColor;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class MapDivinationAbility extends HermitAction {


    public MapDivinationAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, Divination::new);
        usageGroup = AbilityUsageGroup.UTILITY;
        setDefaultPhaseLength(ActionPhase.WINDUP, 20);
        setDefaultPhaseLength(ActionPhase.PERFORM, 1);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        LivingEntity user = context.getUser();
        if (user != null && user.getItemInHand(InteractionHand.OFF_HAND).is(Items.MAP) &&
                user.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
            return ConditionCheck.POSITIVE;
        }
        return ConditionCheck.NEGATIVE;
    }


    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
        if (action.getPowerUser() instanceof LivingEntity livingEntity && livingEntity.getMainArm() == HumanoidArm.LEFT) {
            return ActionAnimIdentifier.getOrCreate(abilityId.nameInMoveset().concat("_l"), false);
        }
        return super.getEntityAnim(action);
    }

    public static class Divination extends EntityActionInstance {
        protected BlockPos blockPos;
        protected String target;
        protected Entity entity;

        public Divination(EntityActionType ability) {
            super(ability);
        }


        public Item itemNeeded() {
            return Items.MAP.asItem();
        }

        @Nullable
        public TagKey<Item> tagNeeded() {
            return null;
        }

        @Override
        public void onSetPhase(ActionPhase newPhase) {
            StandPower power = StandPower.get(performer);
            if (Objects.requireNonNull(newPhase) == ActionPhase.WINDUP) {
                if (level().isClientSide) {
                    StandSkin skin = StandSkinsLoader.getCurSkin();
                    if (skin != null) {
                        PacketDistributor.sendToServer(new SetColorPacket(skin.getColors().text_white_bg()));
                    }
                }
                if (power != null) {
                    ItemStack itemStack = performer.getItemInHand(InteractionHand.OFF_HAND);
                    if (isStackRight(itemStack)) {
                        switch (performer.getData(AddonDataAttachmentTypes.HERMIT_DATA).getMode()) {
                            case 4 -> {
                                blockPos = DoxingHelper.structurePos(performer);
                                String data = performer.getData(AddonDataAttachmentTypes.HERMIT_DATA).getTarget().split(":")[1];
                                data = data.replace("_", " ");
                                target = data;
                            }
                            case 5 -> {
                                blockPos = DoxingHelper.biomesPos(performer);
                                String biome = "biome.";
                                target = Component.translatable(biome.concat(performer.getData(AddonDataAttachmentTypes.HERMIT_DATA).getTarget().replace(":", "."))).getString();
                            }
                            default -> {
                                Entity entity = DoxingHelper.HPLivingObjectives(performer);
                                if (entity != null) {
                                    blockPos = entity.getOnPos();
                                    target = entity.getName().getString();
                                    this.entity = entity;
                                }
                            }
                        }
                    }
                }
            }
        }

        public boolean isStackRight(ItemStack stack) {
            return stack.is(itemNeeded()) || (tagNeeded() != null && stack.is(tagNeeded()));
        }


        @Override
        public void actionPerformStart() {
            ItemStack itemStack = performer.getItemInHand(InteractionHand.OFF_HAND);
            StandPower standPower = StandPower.get(performer);
            if (blockPos != null && isStackRight(itemStack)) {
                if (!level().isClientSide) {
                    byte scale = performer.isShiftKeyDown() ? (byte) 0 : (byte) 2;
                    itemStack.setCount(itemStack.getCount() - 1);
                    ServerLevel serverLevel = (ServerLevel) level();
                    ItemStack map = MapItem.create(level(), blockPos.getX(), blockPos.getZ(), scale, true, true);
                    MapItem.renderBiomePreviewMap(serverLevel, map);
                    MapItemSavedData.addTargetDecoration(map, blockPos, "+", MapDecorationTypes.RED_X);
                    String displayName = "filled_map.divination";
                    map.set(DataComponents.ITEM_NAME, Component.translatable(displayName, target));
                    map.set(DataComponents.MAP_COLOR, new MapItemColor(performer.getData(AddonDataAttachmentTypes.HERMIT_DATA).getColor()));
                    performer.setItemInHand(InteractionHand.MAIN_HAND, map);
                    if (standPower != null) {
                        standPower.addExp(.2F);
                    }
                    VoiceLineServerSide.play(performer, AddonSoundEvents.DIVINATION, 0, false);
                    StandUtil.broadcastSound((ServerLevel) level(), performer.position(), AddonSoundEvents.SUMMON_HP, true, standPower, performer.getSoundSource(), 1, 1);
                    if (performer.getData(AddonDataAttachmentTypes.HERMIT_DATA).getMode() > 4 || this.entity == performer) {
                        setPhaseStart(ActionPhase.RECOVERY);
                    }
                }
            }
        }

        @Override
        public void actionPerformEnd() {
            blockPos = null;
            target = null;
        }
    }
}