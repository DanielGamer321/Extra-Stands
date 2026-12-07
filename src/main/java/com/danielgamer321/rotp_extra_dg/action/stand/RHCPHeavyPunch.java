package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.InitSounds;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.action.stand.StandEntityActionModifier;
import com.github.standobyte.jojo.action.stand.StandEntityHeavyAttack;
import com.github.standobyte.jojo.action.stand.punch.StandEntityPunch;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.util.mc.damage.StandEntityDamageSource;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.stream.Stream;

public class RHCPHeavyPunch extends StandEntityHeavyAttack {

    public RHCPHeavyPunch(Builder builder) {
        super(builder);
    }

    @Override
    protected StandEntityActionModifier getRecoveryFollowup(IStandPower standPower, StandEntity standEntity) {
        return InitStands.RHCP_ELECTROCUTE_TARGET.get();
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        StandEntity stand = power.isActive() ? (StandEntity) power.getStandManifestation() : null;
        if (power.isActive() && stand instanceof RHCPEntity) {
            RHCPEntity rhcp = (RHCPEntity) stand;
            if (rhcp.getPotency() > 0 && !rhcp.canTravel())
                return super.checkSpecificConditions(user, power, target);
        }
        return ActionConditionResult.NEGATIVE;
    }

    @Override
    public void onTaskSet(World world, StandEntity standEntity, IStandPower standPower, Phase phase, StandEntityTask task, int ticks) {
        super.onTaskSet(world, standEntity, standPower, phase, task, ticks);
        if (!world.isClientSide()) {
            RHCPEntity rhcp = (RHCPEntity) standEntity;
            if (rhcp.getAttackAlt() || rhcp.getTargetHit(false) != null) {
                rhcp.standCount += 25;
                if (rhcp.getAttackAlt()) {
                    rhcp.setAttackAlt(true);
                }
                if (rhcp.getTargetHit(false) != null) {
                    ActionTarget target = new ActionTarget(rhcp.getTargetHit(false));
                    rhcp.setTaskTarget(target);
                }
            }
        }
    }

    @Override
    public void standPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        super.standPerform(world, standEntity, userPower, task);
        ((RHCPEntity) standEntity).consumeEnergy(50, 25, true);
    }

    @Override
    public StandEntityPunch punchEntity(StandEntity stand, Entity target, StandEntityDamageSource dmgSource) {
        double strength = stand.getAttackDamage();
        RHCPEntity rhcp = (RHCPEntity) stand;
        float armorPiercing = rhcp.getPotency() <= 0 ? 0 : (float) stand.getAttackDamage() * (0.01F + (0.00125F * (rhcp.getPotency() - 1)));
        return rhcp.getAttackAlt() ? super.punchEntity(stand, target, dmgSource)
                .addKnockback(0.5F + (float) strength / (8 - stand.getLastHeavyFinisherValue() * 4)) :
                super.punchEntity(stand, target, dmgSource)
                .armorPiercing(armorPiercing)
                .addKnockback(rhcp.getAttackAlt() ? 0.5F + (float) strength / (8 - stand.getLastHeavyFinisherValue() * 4) : 0)
                .impactSound(InitSounds.RHCP_PUNCH_HEAVY_ENTITY);
    }

    @Nullable
    @Override
    public Stream<SoundEvent> getSounds(StandEntity standEntity, IStandPower standPower, Phase phase, StandEntityTask task) {
        if (standEntity instanceof RHCPEntity && ((RHCPEntity) standEntity).getAttackAlt()) {
            return super.getSounds(standEntity, standPower, phase, task);
        }
        return null;
    }

    @Override
    protected void onTaskStopped(World world, StandEntity standEntity, IStandPower standPower, StandEntityTask task, @Nullable StandEntityAction newAction) {
        if (!world.isClientSide() && standEntity instanceof RHCPEntity) {
            ((RHCPEntity) standEntity).standCount = -1;
        }
    }
}
