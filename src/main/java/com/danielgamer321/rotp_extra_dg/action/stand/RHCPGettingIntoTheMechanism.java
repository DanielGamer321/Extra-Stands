package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.github.standobyte.jojo.action.Action;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandAction;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.network.PacketManager;
import com.github.standobyte.jojo.network.packets.fromclient.ClToggleStandManualControlPacket;
import com.github.standobyte.jojo.network.packets.fromserver.TrDirectEntityPosPacket;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.block.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.state.properties.AttachFace;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class RHCPGettingIntoTheMechanism extends StandEntityAction {
    public RHCPGettingIntoTheMechanism(Builder builder) {
        super(builder);
    }

    @Override
    protected Action<IStandPower> replaceAction(IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof StandEntity) {
            StandEntity stand = (StandEntity) power.getStandManifestation();
            if (stand instanceof RHCPEntity && ((RHCPEntity) stand).canTravel()) {
                return InitStands.RHCP_EXIT.get();
            }
        }
        return super.replaceAction(power, target);
    }

    @Override
    public StandAction[] getExtraUnlockable() {
        return new StandAction[] {InitStands.RHCP_EXIT.get() };
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof StandEntity) {
            if (((RHCPEntity) power.getStandManifestation()).canTravel())
                return ActionConditionResult.NEGATIVE;
        }
        BlockPos pos = target.getBlockPos();
        if (pos != null && (conductorBlock(user.level, pos) || gadgetBlock(user.level, pos))) {
            return super.checkSpecificConditions(user, power, target);
        }
        return ActionConditionResult.NEGATIVE;
    }

    public static boolean isConductorBlock(World world, BlockPos pos) {
        return conductorBlock(world, pos) || gadgetBlock(world, pos);
    }

    private static boolean conductorBlock(World world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        return block instanceof RedstoneWireBlock || block instanceof RedstoneBlock ||
                block instanceof RedstoneDiodeBlock || block instanceof RedstoneTorchBlock ||
                block instanceof TargetBlock || block instanceof LecternBlock ||
                block instanceof TrappedChestBlock || block instanceof AbstractButtonBlock ||
                block instanceof DoorBlock || block instanceof TrapDoorBlock ||
                block instanceof FenceGateBlock || block instanceof HopperBlock ||
                block instanceof TripWireHookBlock || block instanceof LeverBlock ||
                block instanceof AbstractPressurePlateBlock;
    }

    public static boolean gadgetBlock(World world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        return (block instanceof DirectionalBlock && !(block instanceof EndRodBlock)) ||
                block instanceof DaylightDetectorBlock || block instanceof DispenserBlock ||
                block instanceof RedstoneLampBlock || block instanceof TNTBlock ||
                block instanceof DetectorRailBlock || block instanceof PoweredRailBlock ||
                block instanceof NoteBlock;
    }

    @Override
    public TargetRequirement getTargetRequirement() {
        return TargetRequirement.BLOCK;
    }

    @Override
    public void standTickPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        if (!world.isClientSide()) {
            BlockPos pos = task.getTarget().getBlockPos();
            EnterTheBlock(world, standEntity, pos);
        }
    }

    @Override
    public void standPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        BlockPos pos = task.getTarget().getBlockPos();
        if (pos != null) {
            RHCPEntity rhcp = (RHCPEntity) standEntity;
            if (!world.isClientSide()) {
                BlockState state = world.getBlockState(pos);
                Block block = state.getBlock();
                Entity entity = standEntity.getUser() != null ? standEntity.isManuallyControlled() ? standEntity : standEntity.getUser() : standEntity;
                boolean south;
                boolean west;
                boolean north;
                boolean east;
                if (block instanceof RedstoneWireBlock) {
                    RedstoneWireBlock red = (RedstoneWireBlock) block;
                    south = (entity.getYHeadRot() < 90 || ((entity.getYHeadRot() - 360) > -90 && (entity.getYHeadRot() - 360) < 90)) && state.getValue(red.SOUTH).isConnected();
                    west = (entity.getYHeadRot() - 90) < 90 && state.getValue(red.WEST).isConnected();
                    north = (entity.getYHeadRot() - 180) < 90 && state.getValue(red.NORTH).isConnected();
                    east = (entity.getYHeadRot() - 270) < 90 && state.getValue(red.EAST).isConnected();
                }
                else {
                    int cardinalPoint = 0;
                    if (block instanceof AbstractButtonBlock) {
                        cardinalPoint = getDirectionAction((AbstractButtonBlock) block, null, null, null, null, state, false);
                    }
                    else if (block instanceof LeverBlock) {
                        cardinalPoint = getDirectionAction(null, (LeverBlock) block, null, null, null, state, false);
                    }
                    else if (block instanceof TripWireHookBlock) {
                        cardinalPoint = getDirectionAction(null, null, (TripWireHookBlock) block, null, null, state, false);
                    }
                    else if (block instanceof RedstoneWallTorchBlock) {
                        cardinalPoint = getDirectionAction(null, null, null, (RedstoneWallTorchBlock) block, null, state, false);
                    }
                    else if (block instanceof RedstoneDiodeBlock) {
                        cardinalPoint = getDirectionAction(null, null, null, null, (RedstoneDiodeBlock) block, state, false);
                    }
                    south = ((isConductorBlock(world, new BlockPos(pos.getX(), pos.getY(), pos.getZ() + 1)) ||
                            isConductorBlock(world, new BlockPos(pos.getX(), pos.getY() + 1, pos.getZ() + 1)) ||
                            isConductorBlock(world, new BlockPos(pos.getX(), pos.getY() - 1, pos.getZ() + 1)) ||
                            cardinalPoint == 1 || cardinalPoint == 5 || cardinalPoint == 6) && (entity.getYHeadRot() < 90 ||
                            ((entity.getYHeadRot() - 360) > -90 && (entity.getYHeadRot() - 360) < 90))) || (entity.getYHeadRot() < 90 ||
                            ((entity.getYHeadRot() - 360) > -90 && (entity.getYHeadRot() - 360) < 90));
                    west =  ((isConductorBlock(world, new BlockPos(pos.getX() - 1, pos.getY(), pos.getZ())) ||
                            isConductorBlock(world, new BlockPos(pos.getX() - 1, pos.getY() + 1, pos.getZ())) ||
                            isConductorBlock(world, new BlockPos(pos.getX() - 1, pos.getY() - 1, pos.getZ())) ||
                            cardinalPoint == 2 || cardinalPoint == 5 || cardinalPoint == 6) && (entity.getYHeadRot() - 90) < 90) ||
                            (entity.getYHeadRot() - 90) < 90;
                    north = ((isConductorBlock(world, new BlockPos(pos.getX(), pos.getY(), pos.getZ() - 1)) ||
                            isConductorBlock(world, new BlockPos(pos.getX(), pos.getY() + 1, pos.getZ() - 1)) ||
                            isConductorBlock(world, new BlockPos(pos.getX(), pos.getY() - 1, pos.getZ() - 1)) ||
                            cardinalPoint == 3 || cardinalPoint == 5 || cardinalPoint == 6) && (entity.getYHeadRot() - 180) < 90) ||
                            (entity.getYHeadRot() - 180) < 90;
                    east = ((isConductorBlock(world, new BlockPos(pos.getX() + 1, pos.getY(), pos.getZ())) ||
                            isConductorBlock(world, new BlockPos(pos.getX() + 1, pos.getY() + 1, pos.getZ())) ||
                            isConductorBlock(world, new BlockPos(pos.getX() + 1, pos.getY() - 1, pos.getZ())) ||
                            cardinalPoint == 4 || cardinalPoint == 5 || cardinalPoint == 6) && (entity.getYHeadRot() - 270) < 90) ||
                            (entity.getYHeadRot() - 270) < 90;
                }
                if (south || west || north || east) {
                    float south2 = entity.getYHeadRot();
                    float west2 = entity.getYHeadRot() - 90;
                    float north2 = entity.getYHeadRot() - 180;
                    float east2 = entity.getYHeadRot() - 270;
                    if ((south2 > -45 || south2 < 45 || (south2 - 360) > - 45 || (south2 - 360) < 45) && south) {
                        rhcp.setDirection(3);
                    }
                    else if ((north2 > -45 || north2 < 45) && north) {
                        rhcp.setDirection(1);
                    }
                    else if ((west2 > -45 || west2 < 45) && west) {
                        rhcp.setDirection(4);
                    }
                    else if ((east2 > -45 || east2 < 45) && east) {
                        rhcp.setDirection(2);
                    }
                }

            }
            if (world.isClientSide() && !standEntity.isManuallyControlled()) {
                PacketManager.sendToServer(new ClToggleStandManualControlPacket());
            }
            rhcp.setNoGravity(rhcp.standHasNoGravity());
            rhcp.standCount = 0;
        }
    }

    public static void EnterTheBlock(World world, StandEntity stand, BlockPos pos) {
        if (!world.isClientSide() && pos != null) {
            RHCPEntity rhcp = (RHCPEntity) stand;
            rhcp.setRecentBlock(pos);
            Vector3d vec = new Vector3d(pos.getX() + 0.5, pos.getY() + 0.01, pos.getZ() + 0.5);
            rhcp.teleportTo(vec.x(), vec.y(), vec.z());
            PacketManager.sendToClientsTracking(new TrDirectEntityPosPacket(rhcp.getId(), vec), rhcp);
            rhcp.canTravel(true);
            rhcp.setDeltaMovement(0, 0, 0);
            rhcp.setPose(Pose.SLEEPING);
            // 修复：进入线路后禁用重力
            rhcp.setNoGravity(true);
            rhcp.setNoPhysics(true);
        }
    }

    public static int getDirectionAction(@Nullable AbstractButtonBlock button, @Nullable LeverBlock lever, @Nullable TripWireHookBlock hook,
                                         @Nullable RedstoneWallTorchBlock torch, @Nullable RedstoneDiodeBlock diode, BlockState state, boolean onlyWall) {
        if (button != null || lever != null) {
            switch (lever != null ? (AttachFace) state.getValue(lever.FACE) : (AttachFace) state.getValue(button.FACE)) {
                case FLOOR:
                    return onlyWall ? 0 : 5;
                case WALL:
                    Direction direction = lever != null ? state.getValue(lever.FACING) : state.getValue(button.FACING);
                    switch(direction) {
                        case SOUTH:
                            return 1;
                        case WEST:
                            return 2;
                        case NORTH:
                            return 3;
                        case EAST:
                            return 4;
                    }
                case CEILING:
                    return onlyWall ? 0 : 6;
            }
        }
        if (hook != null || torch != null || diode != null) {
            Direction direction = hook != null ? state.getValue(hook.FACING) : torch != null ? state.getValue(torch.FACING) : state.getValue(diode.FACING);
            switch(direction) {
                case SOUTH:
                    return 1;
                case WEST:
                    return 2;
                case NORTH:
                    return 3;
                case EAST:
                    return 4;
            }
        }
        return 0;
    }
}