package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.JJFEntity;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityActionModifier;
import com.github.standobyte.jojo.action.stand.punch.IPunch;
import com.github.standobyte.jojo.action.stand.punch.StandEntityPunch;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.entity.stand.StandStatFormulas;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;

public class JJFFollowupShot extends StandEntityActionModifier {
    public JJFFollowupShot(Builder builder) {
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
    public void standTickRecovery(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        boolean triggerEffect = task.getTicksLeft() == StandStatFormulas.getHeavyAttackRecovery(standEntity.getAttackSpeed(), standEntity.getLastHeavyFinisherValue()) - 5;
        if (((JJFEntity) standEntity).getFollowupShot()) {
            IPunch punch = standEntity.getLastPunch();
            Entity target = punch.getType() == ActionTarget.TargetType.ENTITY ? ((StandEntityPunch) punch).target : null;
            if (!world.isClientSide() && triggerEffect) {
                JJFCentrifugalShot.shoot(standEntity, userPower.getResolveLevel() > 3, target);
            }
        }
    }
}
