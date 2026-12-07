package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityMeleeBarrage;
import com.github.standobyte.jojo.client.ClientUtil;
import com.github.standobyte.jojo.client.sound.ClientTickingSoundsHelper;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.stream.Stream;

public class RHCPBarrage extends StandEntityMeleeBarrage {
    public RHCPBarrage(Builder builder) {
        super(builder);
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
        if (!world.isClientSide()) {
            RHCPEntity rhcp = (RHCPEntity) standEntity;
            if (rhcp.getTargetHit(false) != null) {
                ActionTarget target = new ActionTarget(rhcp.getTargetHit(false));
                rhcp.setTaskTarget(target);
            }
        }
    }

    @Override
    public void standTickPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        super.standTickPerform(world, standEntity, userPower, task);
        RHCPEntity rhcp = (RHCPEntity) standEntity;
        rhcp.consumeEnergy(4, 2, true);
        if (!world.isClientSide()) {
            rhcp.standCount += 1;
            if (rhcp.getEnergy() <= 0) {
                rhcp.stopTaskWithRecovery();
            }
        }
    }

    @Nullable
    @Override
    public Stream<SoundEvent> getSounds(StandEntity standEntity, IStandPower standPower, Phase phase, StandEntityTask task) {
        if (standEntity instanceof RHCPEntity && ((RHCPEntity) standEntity).getPotency() > 3) {
            return super.getSounds(standEntity, standPower, phase, task);
        }
        return null;
    }

    @Override
    protected void playSoundAtStand(World world, StandEntity standEntity, SoundEvent sound, IStandPower standPower, Phase phase) {
        if (world.isClientSide()) {
            if (canBeCanceled(standPower, standEntity, phase, null)) {
                ClientTickingSoundsHelper.playStandEntityCancelableActionSound(standEntity, sound, this, phase, 1.0F, 1.0F, false);
            }
            else {
                standEntity.playSound(sound, 1.0F, 1.0F, ClientUtil.getClientPlayer());
            }
        }
    }
}
