package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.InitSounds;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.action.stand.StandEntityHeavyAttack;
import com.github.standobyte.jojo.action.stand.StandEntityLightAttack;
import com.github.standobyte.jojo.action.stand.punch.StandEntityPunch;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.entity.stand.StandPose;
import com.github.standobyte.jojo.entity.stand.StandStatFormulas;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.util.mc.damage.StandEntityDamageSource;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class RHCPCounterattack extends StandEntityLightAttack {
    public static final StandPose COUNTERATTACK_POSE = new StandPose("counterattack", true);
    public static final StandPose BLITZ_ATTACK_POSE = new StandPose("blitz_attack", true);

    public RHCPCounterattack(Builder builder) {
        super(builder);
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
            rhcp.ticksEvaded += getStandWindupTicks(standPower, standEntity);
        }
    }

    @Override
    public void standPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        super.standPerform(world, standEntity, userPower, task);
        ((RHCPEntity) standEntity).consumeEnergy(15, 7.5F, true);
        if (!world.isClientSide()) {
            ((RHCPEntity) standEntity).standCount += 10;
        }
    }

    @Override
    public StandEntityPunch punchEntity(StandEntity stand, Entity target, StandEntityDamageSource dmgSource) {
        RHCPEntity rhcp = (RHCPEntity) stand;
        return rhcp.getAttackAlt() ? new Counterattack(stand, target, dmgSource)
                .damage(StandStatFormulas.getLightAttackDamage(stand.getAttackDamage()) * 2)
                .reduceKnockback(0)
                .addFinisher(0.1F)
                .impactSound(InitSounds.RHCP_CUT) : new Counterattack(stand, target, dmgSource)
                .damage(StandStatFormulas.getLightAttackDamage(stand.getAttackDamage()))
                .addKnockback(stand.guardCounter())
                .addFinisher(0.1F)
                .impactSound(InitSounds.RHCP_PUNCH_LIGHT);
    }

    @Override
    public int getStandWindupTicks(IStandPower standPower, StandEntity standEntity) {
        double speed = standEntity.getAttackSpeed();
        return StandStatFormulas.getLightAttackWindup(speed, 1F, standEntity.guardCounter(), false);
    }

    @Override
    protected boolean isCancelable(IStandPower standPower, StandEntity standEntity, @Nullable StandEntityAction newAction, Phase phase) {
        return (phase == Phase.RECOVERY && newAction == InitStands.RHCP_DODGE.get()) || super.isCancelable(standPower, standEntity, newAction, phase);
    }

    @Override
    protected void onTaskStopped(World world, StandEntity standEntity, IStandPower standPower, StandEntityTask task, @Nullable StandEntityAction newAction) {
        ((RHCPEntity) standEntity).standCount = -1;
    }

    public static class Counterattack extends StandEntityHeavyAttack.HeavyPunchInstance {

        public Counterattack(StandEntity stand, Entity target, StandEntityDamageSource dmgSource) {
            super(stand, target, dmgSource);
        }

        @Override
        protected boolean onAttack(StandEntity stand, Entity target, StandEntityDamageSource dmgSource, float damage) {
            return super.onAttack(stand, target, dmgSource, damage);
        }

        @Override
        protected void afterAttack(StandEntity stand, Entity target, StandEntityDamageSource dmgSource, StandEntityTask task, boolean hurt, boolean killed) {
            RHCPEntity rhcp = (RHCPEntity) stand;
            if (hurt) {
                if (!stand.level.isClientSide() && target instanceof StandEntity && !killed) {
                    StandEntity standTarget = (StandEntity) target;
                    if (standTarget.getCurrentTask().isPresent() && standTarget.getCurrentTaskAction().stopOnHeavyAttack(this)) {
                        standTarget.stopTaskWithRecovery();
                    }
                }
                if (target instanceof LivingEntity && rhcp.getAttackAlt()) {
                    ActionTarget livingTarget = new ActionTarget(target);
                    rhcp.electricDash(livingTarget, true, false, 0, 0);
                    if (!stand.level.isClientSide() && target instanceof StandEntity && !killed) {
                        ((StandEntity) target).setTaskTarget(new ActionTarget(null));
                    }
                    else if (!stand.level.isClientSide() && target instanceof MobEntity && !killed) {
                        ((MobEntity) target).setTarget(null);
                    }
                }
            }
        }
    }
}
