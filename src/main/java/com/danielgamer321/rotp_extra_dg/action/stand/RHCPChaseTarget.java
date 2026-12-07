package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityActionModifier;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;

public class RHCPChaseTarget extends StandEntityActionModifier {
    public RHCPChaseTarget(Builder builder) {
        super(builder);
    }

    @Override
    public boolean isUnlocked(IStandPower power) {
        return InitStands.RHCP_ELECTRIC_DASH.get().isUnlocked(power);
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof RHCPEntity) {
            RHCPEntity rhcp = (RHCPEntity) power.getStandManifestation();
            return ActionConditionResult.noMessage(rhcp.getPotency() > 3);
        }
        return ActionConditionResult.NEGATIVE;
    }

    @Override
    public void standTickRecovery(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        boolean triggerEffect = task.getTicksLeft() <= 1;
        RHCPEntity rhcp = (RHCPEntity) standEntity;
        if (task.getAdditionalData().isEmpty(TriggeredFlag.class) && rhcp.getTargetHit(false) != null && rhcp.getTargetHit(false).isAlive()) {
            rhcp.chase(true);
            rhcp.setAttackAlt(true);
        }
        else {
            rhcp.setTargetHit(-1, false);
            rhcp.chase(false);
            rhcp.setAttackAlt(false);
        }
        if (triggerEffect) {
            task.getAdditionalData().push(TriggeredFlag.class, new TriggeredFlag());
        }
    }

    protected class TriggeredFlag {}
}
