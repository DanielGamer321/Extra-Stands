package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.init.InitStandEffects;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandAction;
import com.github.standobyte.jojo.action.stand.effect.StandEffectInstance;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.power.impl.stand.StandEffectsTracker;
import com.github.standobyte.jojo.util.mod.JojoModUtil;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class JJFRestoreGravity extends StandAction {

    public JJFRestoreGravity(Builder builder) {
        super(builder);
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        RayTraceResult rayTrace = rayTrace(user.level, user, power);
        if (rayTrace.getType() == RayTraceResult.Type.ENTITY) {
            Entity targetEntity = ((EntityRayTraceResult) rayTrace).getEntity();
            if (targetEntity instanceof LivingEntity) {
                LivingEntity LivingTarget = (LivingEntity) targetEntity;
                if (StandEffectsTracker.getEffectsTargetedBy(LivingTarget, InitStandEffects.GRAVITY_REMOVED.get()).anyMatch(effect -> effect.center)) {
                    return super.checkSpecificConditions(user, power, target);
                }
            }
        }
        return ActionConditionResult.NEGATIVE;
    }

    @Override
    protected void perform(World world, LivingEntity user, IStandPower power, ActionTarget target) {
        if (!world.isClientSide()) {
            RayTraceResult rayTrace = rayTrace(world, user, power);
            if (rayTrace.getType() == RayTraceResult.Type.ENTITY) {
                Entity targetEntity = ((EntityRayTraceResult) rayTrace).getEntity();
                if (targetEntity instanceof LivingEntity) {
                    LivingEntity LivingTarget = (LivingEntity) targetEntity;
                    if (StandEffectsTracker.getEffectsTargetedBy(LivingTarget, InitStandEffects.GRAVITY_REMOVED.get()).anyMatch(effect -> effect.center)) {
                        StandEffectsTracker.getEffectsTargetedBy(LivingTarget, InitStandEffects.GRAVITY_REMOVED.get()).forEach(StandEffectInstance::remove);
                    }
                }
            }
        }
    }

    private RayTraceResult rayTrace(World world, LivingEntity user, IStandPower power) {
        LivingEntity entity = power.getStandManifestation() instanceof StandEntity &&
                ((StandEntity) power.getStandManifestation()).isManuallyControlled() ? (StandEntity) power.getStandManifestation() : user;
        return JojoModUtil.rayTrace(entity.getEyePosition(1.0F), entity.getLookAngle(), 30, world,
                entity, e -> !((power.getStandManifestation() instanceof StandEntity && e.is((StandEntity) power.getStandManifestation())) ||
                        e.is(user)), 0, 0);
    }
}
