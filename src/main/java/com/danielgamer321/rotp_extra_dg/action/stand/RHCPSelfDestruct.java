package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.network.PacketManager;
import com.github.standobyte.jojo.network.packets.fromserver.TrDirectEntityPosPacket;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.util.mc.MCUtil;

import net.minecraft.block.TNTBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

import java.util.List;

public class RHCPSelfDestruct extends StandEntityAction {
    public RHCPSelfDestruct(Builder builder) {
        super(builder);
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof StandEntity) {
            StandEntity stand = (StandEntity) power.getStandManifestation();
            if (RHCPGettingIntoTheMechanism.gadgetBlock(user.level, stand.blockPosition()))
                return super.checkSpecificConditions(user, power, target);
        }
        return ActionConditionResult.NEGATIVE;
    }

    @Override
    public void standPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        RHCPEntity rhcp = (RHCPEntity) standEntity;
        if (!world.isClientSide()) {
            BlockPos blockPos = rhcp.blockPosition();
            Vector3d pos = Vector3d.atCenterOf(blockPos);
            float range = 1.5F;
            if (!(world.getBlockState(blockPos).getBlock() instanceof TNTBlock)) {
                AxisAlignedBB aabb = new AxisAlignedBB(blockPos).inflate(range);
                List<Entity> targets = world.getEntities(rhcp, aabb);
                targets.forEach(entity -> {
                    entity.hurt(DamageSource.explosion((Explosion) null), 0.2F * (3F * range * range - (float) entity.distanceToSqr(pos)));
                });
                MCUtil.destroyBlock(world, blockPos, false, null);
            }
            world.explode(null, rhcp.getX(), rhcp.getY(), rhcp.getZ(), range / 6, Explosion.Mode.BREAK);
        }
        BlockPos pos = rhcp.getPreviousBlock();
        if (pos != null && RHCPGettingIntoTheMechanism.isConductorBlock(world, pos)) {
            Vector3d vec = new Vector3d(pos.getX() + 0.5, pos.getY() + 0.01, pos.getZ() + 0.5);
            rhcp.moveTo(vec.x(), vec.y(), vec.z());
            if (!world.isClientSide()) {
                PacketManager.sendToClientsTracking(new TrDirectEntityPosPacket(rhcp.getId(), vec), rhcp);
            }
        }
    }
}
