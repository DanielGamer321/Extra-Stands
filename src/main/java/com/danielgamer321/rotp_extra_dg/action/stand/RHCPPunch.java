package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.github.standobyte.jojo.action.Action;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityLightAttack;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;

import java.util.function.Supplier;

public class RHCPPunch extends StandEntityLightAttack {
    private final Supplier<StandEntityLightAttack> punchOff;

    public RHCPPunch(Builder builder, Supplier<StandEntityLightAttack> punchOff) {
        super(builder.addExtraUnlockable(punchOff));
        this.punchOff = punchOff != null ? punchOff : () -> null;
    }

    @Override
    protected Action<IStandPower> replaceAction(IStandPower power, ActionTarget target) {
        return power.isActive() && power.getStandManifestation() instanceof RHCPEntity ?
                ((RHCPEntity) power.getStandManifestation()).getPotency() < 1 && punchOff.get() != null
                ? punchOff.get() : this : punchOff.get();
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        StandEntity stand = power.isActive() ? (StandEntity) power.getStandManifestation() : null;
        if (power.isActive() && stand instanceof RHCPEntity) {
            RHCPEntity rhcp = (RHCPEntity) stand;
            if (!rhcp.canTravel())
                return super.checkSpecificConditions(user, power, target);
        }
        return ActionConditionResult.NEGATIVE;
    }

    @Override
    public void onTaskSet(World world, StandEntity standEntity, IStandPower standPower, Phase phase, StandEntityTask task, int ticks) {
        super.onTaskSet(world, standEntity, standPower, phase, task, ticks);
        if (!world.isClientSide()) {
            RHCPEntity rhcp = (RHCPEntity) standEntity;
            if (rhcp.getTargetHit(false) != null) {
                ActionTarget target = new ActionTarget(rhcp.getTargetHit(false));
                rhcp.setTaskTarget(target);
            }
        }
    }

    @Override
    public void standPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        super.standPerform(world, standEntity, userPower, task);
        ((RHCPEntity) standEntity).consumeEnergy(10, 5, true);
        if (!world.isClientSide()) {
            ((RHCPEntity) standEntity).standCount += 10;
        }
    }
}
