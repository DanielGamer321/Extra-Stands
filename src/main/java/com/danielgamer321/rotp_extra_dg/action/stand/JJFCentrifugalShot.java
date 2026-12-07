package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.action.stand.effect.JJFGravityRemovedEffect;
import com.danielgamer321.rotp_extra_dg.entity.stand.stands.JJFEntity;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class JJFCentrifugalShot extends StandEntityAction {
    public JJFCentrifugalShot(Builder builder) {
        super(builder);
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof StandEntity) {
            JJFEntity jjf = (JJFEntity) power.getStandManifestation();
            if (jjf.getIronNuggets() + jjf.getGoldNuggets() > 0) {
                return super.checkSpecificConditions(user, power, target);
            }
        }
        return ActionConditionResult.NEGATIVE;
    }

    @Override
    public void onTaskSet(World world, StandEntity standEntity, IStandPower standPower, Phase phase, StandEntityTask task, int ticks) {
        if (!world.isClientSide() && !((JJFEntity) standEntity).centrifugesReady()) {
            standPower.consumeStamina(15F);
        }
    }

    @Override
    public int getStandWindupTicks(IStandPower standPower, StandEntity standEntity) {
        return ((JJFEntity) standEntity).centrifugesReady() ? 10 : 15;
    }

    @Override
    public void standPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        if (!world.isClientSide()) {
            shoot(standEntity, userPower.getResolveLevel() > 2, null);
        }
        LivingEntity user = standEntity.getUser();
        if (user != null && JJFGravityRemovedEffect.hasGravityRemoved(user)) {
            user.hasImpulse = true;
            user.setJumping(true);
            Vector3d leap = Vector3d.directionFromRotation(user.xRot, user.yRot).scale(-1);
            user.setDeltaMovement(leap.x, leap.y, leap.z);
        }
    }

    public static void shoot(StandEntity stand, boolean canBounce, @Nullable Entity target) {
        JJFEntity jjf = (JJFEntity) stand;
        jjf.activateCentrifuges(true);
//            Vector3d vec = new Vector3d(-0.3, -0.2, 0.55);
        int amountToShoot = jjf.getIronNuggets() + jjf.getGoldNuggets();
        if (jjf.itsInTwoHandedMode() && amountToShoot > 1) {
            amountToShoot = Math.min(amountToShoot, 12);
            for (int i = 0; i < amountToShoot; i++) {
                Vector3d vec;
                if (i == 0 || i == 2 || i == 4 || i == 6 || i == 8 || i == 10) {
                    vec = i == 0 ? new Vector3d(-0.35, -0.1, 0.55) :
                            i == 2 ? new Vector3d(-0.25, -0.1, 0.55) :
                                    i == 4 ? new Vector3d(-0.4, -0.2, 0.55) :
                                            i == 6 ? new Vector3d(-0.2, -0.2, 0.55) :
                                                    i == 8 ? new Vector3d(-0.35, -0.3, 0.55) :
                                                            new Vector3d(-0.25, -0.3, 0.55);
                }
                else {
                    vec = i == 1 ? new Vector3d(0.35, -0.1, 0.55) :
                            i == 3 ? new Vector3d(0.25, -0.1, 0.55) :
                                    i == 5 ? new Vector3d(0.4, -0.2, 0.55) :
                                            i == 7 ? new Vector3d(0.2, -0.2, 0.55) :
                                                    i == 9 ? new Vector3d(0.35, -0.3, 0.55) :
                                                            new Vector3d(0.25, -0.3, 0.55);
                }
                jjf.shoot(vec, 1.5F, canBounce, target);
            }
        }
        else {
            amountToShoot = Math.min(amountToShoot, 6);
            for (int i = 0; i < amountToShoot; i++) {
                Vector3d vec = i == 0 ? new Vector3d(-0.35, -0.1, 0.55) :
                        i == 1 ? new Vector3d(-0.25, -0.1, 0.55) :
                                i == 2 ? new Vector3d(-0.4, -0.2, 0.55) :
                                        i == 3 ? new Vector3d(-0.2, -0.2, 0.55) :
                                                i == 4 ? new Vector3d(-0.35, -0.3, 0.55) :
                                                        new Vector3d(-0.25, -0.3, 0.55);
                jjf.shoot(vec, 1.5F, canBounce, target);
            }
        }
    }

    @Override
    protected boolean standKeepsTarget(ActionTarget target) {
        return true;
    }

    @Override
    public float getStaminaCost(IStandPower stand) {
        float cost = super.getStaminaCost(stand);
        if (stand.isActive() && stand.getStandManifestation() instanceof StandEntity) {
            JJFEntity jjf = (JJFEntity) stand.getStandManifestation();
            cost = jjf.itsInTwoHandedMode() ? cost * 2 : cost;
        }
        return cost;
    }
}
