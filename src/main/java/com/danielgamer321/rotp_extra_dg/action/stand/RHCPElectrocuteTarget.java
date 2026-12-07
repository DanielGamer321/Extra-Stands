package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityActionModifier;
import com.github.standobyte.jojo.action.stand.punch.IPunch;
import com.github.standobyte.jojo.action.stand.punch.StandEntityPunch;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.network.PacketManager;
import com.github.standobyte.jojo.network.packets.fromserver.TrDirectEntityPosPacket;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.util.mc.damage.DamageUtil;

import com.github.standobyte.jojo.util.mc.damage.StandEntityDamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class RHCPElectrocuteTarget extends StandEntityActionModifier {
    public RHCPElectrocuteTarget(Builder builder) {
        super(builder);
    }

    @Override
    public boolean isUnlocked(IStandPower power) {
        return InitStands.RHCP_RECHARGE.get().isUnlocked(power);
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof RHCPEntity) {
            RHCPEntity rhcp = (RHCPEntity) power.getStandManifestation();
            return ActionConditionResult.noMessage(rhcp.getPotency() != 0 && !rhcp.getAttackAlt());
        }
        return ActionConditionResult.NEGATIVE;
    }

    @Override
    public void standTickRecovery(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        boolean triggerEffect = task.getTicksLeft() <= 1;
        if (task.getAdditionalData().isEmpty(TriggeredFlag.class) && task.getTarget().getType() == ActionTarget.TargetType.ENTITY) {
            Entity entity = task.getTarget().getEntity();
            if (entity.isAlive() && entity instanceof LivingEntity) {
                IPunch punch = standEntity.getLastPunch();
                float damageDealt = punch.getType() == ActionTarget.TargetType.ENTITY ? ((StandEntityPunch) punch).getDamageDealtToLiving() : 0;
                if (damageDealt > 0) {
                    RHCPEntity rhcp = (RHCPEntity) standEntity;
                    DamageUtil.hurtThroughInvulTicks(entity, new StandEntityDamageSource("stand", rhcp, userPower), (float) (0.3F + (rhcp.getPotency() > 1 ? rhcp.getPotency() > 2 ? rhcp.getPotency() > 3 ? 0.1 : 0.043 : 0.02 : 0)));
                    ((LivingEntity) entity).addEffect(new EffectInstance(ModStatusEffects.IMMOBILIZE.get(), 2, 0, false, false, true));
                    rhcp.consumeEnergy(1 + (rhcp.getPotency() > 1 ? rhcp.getPotency() > 2 ? rhcp.getPotency() > 3 ? 0.3F : 0.2F : 0.1F : 0),0, true);
                    if (!(entity instanceof StandEntity) && rhcp.getRecentBlock() != null && triggerEffect && rhcp.isManuallyControlled()) {
                        BlockPos pos = rhcp.getRecentBlock();
                        Vector3d vec = new Vector3d(pos.getX() + 0.5, pos.getY() + 0.01, pos.getZ() + 0.5);
                        rhcp.setRecentBlock(rhcp.getRecentBlock());
                        if (rhcp.distanceToSqr(vec) < 4 && RHCPGettingIntoTheMechanism.isConductorBlock(world, pos)) {
                            rhcp.setTargetHit(entity.getId(), true);
                            RHCPGettingIntoTheMechanism.EnterTheBlock(world, standEntity, pos);
                            rhcp.setNoGravity(rhcp.standHasNoGravity());
                            entity.teleportTo(vec.x(), vec.y(), vec.z());
                            if (!world.isClientSide()) {
                                PacketManager.sendToClientsTracking(new TrDirectEntityPosPacket(rhcp.getId(), vec), rhcp);
                            }
                        }
                    }
                }
            }
        }
        if (triggerEffect) {
            task.getAdditionalData().push(TriggeredFlag.class, new TriggeredFlag());
        }
    }

    protected class TriggeredFlag {}
}
