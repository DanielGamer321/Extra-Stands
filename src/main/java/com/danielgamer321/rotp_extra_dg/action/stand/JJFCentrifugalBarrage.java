package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.JJFEntity;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.entity.stand.StandPose;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class JJFCentrifugalBarrage extends StandEntityAction {
    public static final StandPose RANGED_BARRAGE = new StandPose("rangedBarrage", false);
    public JJFCentrifugalBarrage(Builder builder) {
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
    public void standTickPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        if (!world.isClientSide()) {
            JJFEntity jjf = (JJFEntity) standEntity;
//            Vector3d vec = new Vector3d(-0.3, -0.2, 0.55);
            int count = jjf.getShotCount();
            if (task.getTick() > 19 && !jjf.centrifugesReady()) {
                jjf.activateCentrifuges(true);
            }
            float damage = jjf.centrifugesReady() ? 1.125F : 1F;
            if (jjf.itsInTwoHandedMode() && jjf.getIronNuggets() + jjf.getGoldNuggets() > 1) {
                Vector3d vec1 = count == 1 ? new Vector3d(-0.35, -0.1, 0.55) :
                        count == 2 ? new Vector3d(-0.25, -0.1, 0.55) :
                                count == 3 ? new Vector3d(-0.4, -0.2, 0.55) :
                                        count == 4 ? new Vector3d(-0.2, -0.2, 0.55) :
                                                count == 5 ? new Vector3d(-0.35, -0.3, 0.55) :
                                                        new Vector3d(-0.25, -0.3, 0.55);
                Vector3d vec2 = count == 1 ? new Vector3d(0.35, -0.1, 0.55) :
                        count == 2 ? new Vector3d(0.25, -0.1, 0.55) :
                                count == 3 ? new Vector3d(0.4, -0.2, 0.55) :
                                        count == 4 ? new Vector3d(0.2, -0.2, 0.55) :
                                                count == 5 ? new Vector3d(0.35, -0.3, 0.55) :
                                                        new Vector3d(0.25, -0.3, 0.55);
                jjf.shoot(vec1, damage, false, null);
                jjf.shoot(vec2, damage, false, null);
            }
            else {
                Vector3d vec = count == 1 ? new Vector3d(-0.35, -0.1, 0.55) :
                        count == 2 ? new Vector3d(-0.25, -0.1, 0.55) :
                                count == 3 ? new Vector3d(-0.4, -0.2, 0.55) :
                                        count == 4 ? new Vector3d(-0.2, -0.2, 0.55) :
                                                count == 5 ? new Vector3d(-0.35, -0.3, 0.55) :
                                                        new Vector3d(-0.25, -0.3, 0.55);
                jjf.shoot(vec, damage, false, null);
            }
            jjf.setShotCount(count == 6 ? 1 : count + 1);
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
