package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class RHCPExit extends StandEntityAction {

    public RHCPExit(Builder builder) {
        super(builder);
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof StandEntity) {
            RHCPEntity rhcp = (RHCPEntity) power.getStandManifestation();
            if (rhcp.canTravel()) {
                BlockPos pos = rhcp.blockPosition();
                BlockPos southPos = new BlockPos(pos.getX(), pos.getY(), pos.getZ() + 1);
                BlockPos westPos = new BlockPos(pos.getX() - 1, pos.getY(), pos.getZ());
                BlockPos northPos = new BlockPos(pos.getX(), pos.getY(), pos.getZ() - 1);
                BlockPos eastPos = new BlockPos(pos.getX() + 1, pos.getY(), pos.getZ());
                BlockPos highPos = new BlockPos(pos.getX(), pos.getY() + 1, pos.getZ());
                BlockPos lowPos = new BlockPos(pos.getX(), pos.getY() - 1, pos.getZ());
                if (fullBlock(user.level, pos) && fullBlock(user.level, southPos) && fullBlock(user.level, westPos) &&
                        fullBlock(user.level, northPos) && fullBlock(user.level, eastPos) && fullBlock(user.level, highPos) &&
                        fullBlock(user.level, lowPos)) {
                    return ActionConditionResult.NEGATIVE;
                }
                return super.checkSpecificConditions(user, power, target);
            }
        }
        return ActionConditionResult.NEGATIVE;
    }

    @Override
    public void standPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        if (standEntity instanceof RHCPEntity) {
            RHCPEntity rhcp = (RHCPEntity) standEntity;
            Vector3d vec = rhcp.position();

            rhcp.canTravel(false);
            if (!world.isClientSide()) {
                rhcp.setPose(Pose.STANDING);
                rhcp.setRecentBlock(rhcp.blockPosition());
            }
            Vector3d newPos = new Vector3d(rhcp.getX(), rhcp.getY(), rhcp.getZ());
            if (fullBlock(rhcp.level, rhcp.blockPosition())) {
                newPos = lookForAWayOut(world, rhcp.getRHCPDirection(), newPos, rhcp.getUser());
            }
            rhcp.setPos(newPos.x, newPos.y, newPos.z);

            // 处理被拖入线路的实体 - 释放出来
            if (rhcp.getTargetHit(true) != null && rhcp.getTargetHit(true).isAlive()) {
                if (rhcp.getTargetHit(true).noPhysics != rhcp.noPhysicsTarget) {
                    rhcp.noPhysicsTarget = rhcp.getTargetHit(true).noPhysics;
                    rhcp.getTargetHit(true).noPhysics = false;
                }
//                Vector3d exitPos = vec.add(1, 0, 0);
                Vector3d exitPos = newPos.add(1, 0, 0);
                rhcp.getTargetHit(true).teleportTo(exitPos.x, exitPos.y, exitPos.z);
                rhcp.setTargetHit(-1, true);
            }

            // ============================================================
            // 修复：离开线路后强制恢复重力和物理
            // ============================================================
            rhcp.setNoGravity(false);
            rhcp.updateNoPhysics();
            rhcp.setDeltaMovement(0, 0, 0);
            // ============================================================
            rhcp.setPreviousBlock(null);
        }
    }

    private Vector3d lookForAWayOut(World world, int direction, Vector3d pos, LivingEntity user) {
        Vector3d southPos = new Vector3d(pos.x, pos.y, pos.z + 1);
        Vector3d westPos = new Vector3d(pos.x - 1, pos.y, pos.z);
        Vector3d northPos = new Vector3d(pos.x, pos.y, pos.z - 1);
        Vector3d eastPos = new Vector3d(pos.x + 1, pos.y, pos.z);
        Vector3d highPos = new Vector3d(pos.x, pos.y + 1, pos.z);
        Vector3d lowPos = new Vector3d(pos.x, pos.y - 1, pos.z);
        Vector3d newPos = pos;
        switch (direction) {
            case 1:
                if (!fullBlock(world, new BlockPos(southPos))) {
                    newPos = southPos;
                }
                else if (!fullBlock(world, new BlockPos(westPos)) || !fullBlock(world, new BlockPos(eastPos))) {
                    newPos = !fullBlock(world, new BlockPos(westPos)) ? westPos : eastPos;
                }
                else if (!fullBlock(world, new BlockPos(northPos))) {
                    newPos = northPos;
                }
                else if (!fullBlock(world, new BlockPos(highPos)) || !fullBlock(world, new BlockPos(lowPos))) {
                    if (user != null && user.isShiftKeyDown()) {
                        newPos = !fullBlock(world, new BlockPos(lowPos)) ? lowPos : highPos;
                    }
                    else {
                        newPos = !fullBlock(world, new BlockPos(highPos)) ? highPos : lowPos;
                    }
                }
                break;
            case 2:
                if (!fullBlock(world, new BlockPos(westPos))) {
                    newPos = westPos;
                }
                else if (!fullBlock(world, new BlockPos(southPos)) || !fullBlock(world, new BlockPos(northPos))) {
                    newPos = !fullBlock(world, new BlockPos(southPos)) ? southPos : northPos;
                }
                else if (!fullBlock(world, new BlockPos(eastPos))) {
                    newPos = eastPos;
                }
                else if (!fullBlock(world, new BlockPos(highPos)) || !fullBlock(world, new BlockPos(lowPos))) {
                    if (user != null && user.isShiftKeyDown()) {
                        newPos = !fullBlock(world, new BlockPos(lowPos)) ? lowPos : highPos;
                    }
                    else {
                        newPos = !fullBlock(world, new BlockPos(highPos)) ? highPos : lowPos;
                    }
                }
                break;
            case 3:
                if (!fullBlock(world, new BlockPos(northPos))) {
                    newPos = northPos;
                }
                else if (!fullBlock(world, new BlockPos(eastPos)) || !fullBlock(world, new BlockPos(westPos))) {
                    newPos = !fullBlock(world, new BlockPos(eastPos)) ? eastPos : westPos;
                }
                else if (!fullBlock(world, new BlockPos(southPos))) {
                    newPos = southPos;
                }
                else if (!fullBlock(world, new BlockPos(highPos)) || !fullBlock(world, new BlockPos(lowPos))) {
                    if (user != null && user.isShiftKeyDown()) {
                        newPos = !fullBlock(world, new BlockPos(lowPos)) ? lowPos : highPos;
                    }
                    else {
                        newPos = !fullBlock(world, new BlockPos(highPos)) ? highPos : lowPos;
                    }
                }
                break;
            case 4:
                if (!fullBlock(world, new BlockPos(eastPos))) {
                    newPos = eastPos;
                }
                else if (!fullBlock(world, new BlockPos(northPos)) || !fullBlock(world, new BlockPos(southPos))) {
                    newPos = !fullBlock(world, new BlockPos(northPos)) ? northPos : southPos;
                }
                else if (!fullBlock(world, new BlockPos(southPos))) {
                    newPos = southPos;
                }
                else if (!fullBlock(world, new BlockPos(highPos)) || !fullBlock(world, new BlockPos(lowPos))) {
                    if (user != null && user.isShiftKeyDown()) {
                        newPos = !fullBlock(world, new BlockPos(lowPos)) ? lowPos : highPos;
                    }
                    else {
                        newPos = !fullBlock(world, new BlockPos(highPos)) ? highPos : lowPos;
                    }
                }
                break;
        }
        return newPos;
    }

    private boolean fullBlock(World world, BlockPos pos) {
        return world.getBlockState(pos).getBlock().getShape(world.getBlockState(pos),
                world, pos, ISelectionContext.empty()) == VoxelShapes.block();
    }
}