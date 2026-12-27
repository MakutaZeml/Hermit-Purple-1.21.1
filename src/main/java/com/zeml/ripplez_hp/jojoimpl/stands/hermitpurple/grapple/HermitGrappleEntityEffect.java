package com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.grapple;

import com.github.standobyte.jojo.customobjects.entity_projectile.ThrownBlockEntity;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.util.functions.JojoModUtil;
import com.zeml.ripplez_hp.core.HermitPurpleAddon;
import net.minecraft.server.commands.ParticleCommand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import static com.zeml.ripplez_hp.jojoimpl.stands.hermitpurple.grapple.SpiderManBlockAbility.SpiderMan.allMightyPotentialCode;

public class HermitGrappleEntityEffect extends StandEffectInstance {
    private double distance;
    private boolean mobNoGravity;

    public HermitGrappleEntityEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
    }

    @Override
    protected void start() {
        if (getTarget() != null && getStandUser() != null) {
            distance = Math.sqrt(getTarget().distanceToSqr(getStandUser().position().add(0, getStandUser().getBbHeight() * 3 / 4, 0)));
            mobNoGravity = getTarget().isNoGravity();
        }
    }

    @Override
    protected void tick() {
        if (getStandUser() instanceof LivingEntity user) {
            if (getTarget() instanceof LivingEntity target) {
                Entity dragged = target;
                if (target.getVehicle() != null) {
                    dragged = target.getVehicle();
                }

                target.resetFallDistance();
                if (target instanceof Mob psycho) {
                    HermitPurpleAddon.getLogger().debug("?!?");
                    psycho.getNavigation().stop();
                }
                HermitPurpleAddon.getLogger().debug("Delta movement {} {} {}", target.getDeltaMovement(), target.onGround(), target.getDeltaMovement().length());
                double ratio = distance > 5 ? 1 : .75;
                distance = Math.max(3.5, distance - ratio);
                if (user.distanceTo(target) > distance + 1.5) {
                    betterLeash(dragged, user.position().add(0, user.getBbHeight() * .75, 0), distance);
                }
                if (user.distanceTo(target) > distance) {
                    allMightyPotentialCode(dragged, user.position(), 0);
                }
                userPower.addExp(.03f);
                userPower.consumeStamina(5);

            } else if (getTarget() instanceof Entity target) {
                Entity dragged = target;
                if (target.getVehicle() != null) {
                    dragged = target.getVehicle();
                }

                Vec3 lookVec = user.getLookAngle();
                Vec3 startPos = user.getEyePosition();
                double distance = 3.0;
                Vec3 endPos = startPos.add(lookVec.scale(distance));
                Vec3 vecTo = endPos.subtract(target.position().add(0, target.getBbHeight() / 2, 0));
                if (vecTo.length() > 1) {
                    dragTarget(dragged, vecTo.normalize());
                } else {
                    dragTarget(dragged, vecTo);
                }


                userPower.addExp(.01f);
                userPower.consumeStamina(3);
            } else if (getTarget() == null) {
                this.remove();
            }
        }
    }

    @Override
    protected void stop() {

    }

    @Override
    public void remove() {
        super.remove();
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
        if (entity != null) {
            entity.setDeltaMovement(vec);
            if (!entity.level().isClientSide) {

            }
        }

    }

    protected static void betterLeash(Entity user, Vec3 pos, double distance) {
        double d0 = (pos.x - user.getX()) / distance;
        double d1 = (pos.y - user.getY()) / distance;
        double d2 = (pos.z - user.getZ()) / distance;
        if (!user.level().isClientSide) {
            user.setDeltaMovement(Math.copySign(d0 * d0 * 0.4, d0), Math.copySign(d1 * d1 * 0.4, d1), Math.copySign(d2 * d2 * 0.4, d2));
            JojoModUtil.forceSyncMotion(user);
        }
    }
}