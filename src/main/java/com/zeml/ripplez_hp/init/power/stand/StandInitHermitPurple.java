package com.zeml.ripplez_hp.init.power.stand;

import com.github.standobyte.jojo.client.ui.utils.Orientation;
import com.github.standobyte.jojo.init.power.ModStands;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import com.github.standobyte.jojo.powersystem.standpower.type.SummonedStand;
import com.zeml.ripplez_hp.init.power.AddonStandAbilities;
import com.zeml.ripplez_hp.powersystem.standpower.type.HermitPurpleType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

public class StandInitHermitPurple {
    public static final String SKIN_VIEW_TYPE = "zhermit";

    @ApiStatus.Internal
    public static HermitPurpleType create(ResourceLocation id) {
        return new HermitPurpleType(
                new StandStats.Builder()
                        .power(6)
                        .speed(10)
                        .range(3, 3)
                        .durability(14)
                        .precision(5)
                        .build(),

                new MovesetBuilder()
                        .addAbility("hp_vine", AddonStandAbilities.VINE)
                        .addAbility("hp_vine2", AddonStandAbilities.VINE, vine -> vine.isSubAbility = true)
                        .addAbility("hp_grab", AddonStandAbilities.VINE_GRAB)
                        .addAbility("hp_vine_heavy", AddonStandAbilities.VINE_HEAVY)
                        .addAbility("hp_grapple_block", AddonStandAbilities.GRAPPLING_BLOCK)
                        .addAbility("hp_spider_grapple_block", AddonStandAbilities.GRAPPLING_SPIDER_BLOCK)
                        .addAbility("hp_target", AddonStandAbilities.SELECT_TARGET)
                        .addAbility("hp_doxx", AddonStandAbilities.MAP_DIVINATION)
                        .addAbility("hp_compass", AddonStandAbilities.COMPASS_DIVINATION, compass -> compass.isSubAbility = true)
                        .addAbility("hp_camera", AddonStandAbilities.CAMERA_DIVINATION, camera -> camera.isSubAbility = true)
                        .addAbility("hp_block", AddonStandAbilities.THORNS)
                        .addAbility("hp_weak", AddonStandAbilities.WEAK_BLOCK)
                        .addAbility("hp_grapple_weak", AddonStandAbilities.WEAK_BLOCK_INPUT, weak -> weak.isSubAbility = true)
                        .addAbility("hp_net", AddonStandAbilities.HERMIT_NET)
                        .addAbility("hp_unnet", AddonStandAbilities.HERMIT_UNNET)

                        .makeControlScheme("hotbar")
                        .bind("hp_vine", InputMethod.CLICK, InputKey.LMB)
                        .bind("hp_grab", InputMethod.HOLD, InputKey.LMB)
                        .bind("hp_vine_heavy", InputMethod.CLICK, InputKey.RMB)
                        .bind("hp_grapple_block", InputMethod.HOLD, InputKey.RMB)
                        .bind("hp_spider_grapple_block", InputMethod.HOLD, InputKey.RMB.withModifier(InputKey.Modifier.CONTROL))

                        .makeHotbar(0, ModStands.USE_SPECIAL, ModStands.SWITCH_SPECIAL)
                        .addToHotbar("hp_target", 0, InputMethod.CLICK)
                        .addToHotbar("hp_doxx", 0, InputMethod.CLICK)
                        .addToHotbar("hp_block", 0, InputMethod.HOLD)
                        .addToHotbar("hp_weak", 0, InputMethod.HOLD)
                        .addToHotbar("hp_net", 0, InputMethod.CLICK)
                        .addHotbarSlotVariation("hp_unnet", "hp_net", InputKey.Modifier.SHIFT, InputMethod.CLICK)


                        .finalizeControlScheme()

                        .addSkill(StandUnlockableSkill.startingAbility("hp_vine"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("hp_grab", 50).prerequisiteSkill("hp_vine_heavy"))
                        .addSkill(StandUnlockableSkill.startingAbility("hp_vine_heavy").prerequisiteSkill("hp_vine"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("hp_grapple_block", 75).withAbility("hp_spider_grapple_block").prerequisiteSkill("hp_vine_heavy"))
                        .addSkill(StandUnlockableSkill.startingAbility("hp_doxx").prerequisiteSkill("hp_target"))
                        .addSkill(StandUnlockableSkill.startingAbility("hp_target"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("hp_block", 50).prerequisiteSkill("hp_vine"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("hp_weak", 25))
                        .addSkill(StandUnlockableSkill.unlockableAbility("block_toss", 50).setIncomplete().prerequisiteSkill("hp_grapple_weak"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("hp_grapple_weak", 20).prerequisiteSkill("hp_weak", "hp_grapple_block"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("hp_net", 30).withAbility("hp_unnet").prerequisiteSkill("hp_grapple_block"))
                        .generateSkillTreeUI(layout ->{
                            layout.setPosition("hp_vine",50,32);
                            layout.setPosition("hp_block",50,90);
                            layout.setPosition("hp_vine_heavy",77,30);
                            layout.setPosition("hp_grab",77,90);
                            layout.setPosition("hp_grapple_block",104,40);
                            layout.setPosition("hp_net",104,90);
                            layout.setPosition("hp_grapple_weak",131,50);
                            layout.setPosition("hp_weak",131,90);
                            layout.setPosition("block_toss",158,180);
                            layout.setConnectivityDirection("hp_grapple_weak", "block_toss", Orientation.HORIZONTAL);
                            layout.setPosition("hp_target",60,130);
                            layout.setPosition("hp_doxx",104,170);


                        })
                , id
        ).init(stand -> {
            stand.discStoryPartPriority = 1;
            stand.makeSummonedStandObj = SummonedStand.SyncableSummonedStand::new;
            stand.skinUIType = SKIN_VIEW_TYPE;
        });
    }

}
