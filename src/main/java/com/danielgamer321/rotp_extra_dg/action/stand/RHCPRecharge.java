package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.client.particle.CustomParticlesHelper;
import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.InitParticles;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.entity.stand.StandPose;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import com.google.common.collect.Sets;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Direction;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;

public class RHCPRecharge extends StandEntityAction {
    public static final StandPose RECHARGE_POSE = new StandPose("recharge", false);

    public RHCPRecharge(Builder builder) {
        super(builder);
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof StandEntity) {
            RHCPEntity rhcp = (RHCPEntity) power.getStandManifestation();
            if (rhcp.getEnergy() < rhcp.maxEnergy() && (!getSourceEntities(rhcp, 3).isEmpty() ||
                    !getSourceBlocks(rhcp).isEmpty() || !getSourceLightning(rhcp, 3).isEmpty())) {
                return super.checkSpecificConditions(user, power, target);
            }
            return ActionConditionResult.NEGATIVE;
        }
        else if (!getSourceEntities(user, 3).isEmpty() || !getSourceBlocks(user).isEmpty() || !getSourceLightning(user, 3).isEmpty()) {
            return super.checkSpecificConditions(user, power, target);
        }
        return ActionConditionResult.NEGATIVE;
    }

    private static List<LivingEntity> getSourceEntities(LivingEntity entity, double range) {
        return entity.level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(range),
                living -> living.isAlive() && hasGeneratingItem(living));
    }

    private static boolean hasGeneratingItem(LivingEntity entity) {
        ItemStack MainHand = entity.getMainHandItem();
        ItemStack Offhand = entity.getOffhandItem();
        return TheItemGeneratesEnergy(MainHand) || TheItemGeneratesEnergy(Offhand);
    }

    private static boolean TheItemGeneratesEnergy(ItemStack stack) {
        Item item = stack.getItem();
        return item == Items.REDSTONE_BLOCK || item == Items.REDSTONE_TORCH;
    }

    private static Set<BlockPos> getSourceBlocks(LivingEntity entity) {
        Set<BlockPos> blocks = Sets.newHashSet();
        AxisAlignedBB axisalignedbb = entity.getBoundingBox().inflate(3);
        BlockPos blockpos = new BlockPos(axisalignedbb.minX + 0.001D, axisalignedbb.minY + 0.001D, axisalignedbb.minZ + 0.001D);
        BlockPos blockpos1 = new BlockPos(axisalignedbb.maxX - 0.001D, axisalignedbb.maxY - 0.001D, axisalignedbb.maxZ - 0.001D);
        BlockPos.Mutable blockpos$mutable = new BlockPos.Mutable();
        World world = entity.level;
        if (world.hasChunksAt(blockpos, blockpos1)) {
            for(int i = blockpos.getX(); i <= blockpos1.getX(); ++i) {
                for(int j = blockpos.getY(); j <= blockpos1.getY(); ++j) {
                    for(int k = blockpos.getZ(); k <= blockpos1.getZ(); ++k) {
                        blockpos$mutable.set(i, j, k);
                        if (getSignalFromBlock(world, blockpos$mutable) > 0) {
                            blocks.add(blockpos$mutable);
                        }
                    }
                }
            }
        }
        return blocks;
    }

    // ============================================================
    // 检测闪电特效 (LightningBoltEntity)
    // ============================================================
    private static List<LightningBoltEntity> getSourceLightning(LivingEntity entity, double range) {
        return entity.level.getEntitiesOfClass(
                LightningBoltEntity.class,
                entity.getBoundingBox().inflate(range),
                lightning -> lightning.isAlive() && !lightning.removed
        );
    }
    // ============================================================

    private static float getSignalFromBlock(World world, BlockPos pos) {
        float signal = 0;
        signal = Math.max(signal, world.getSignal(pos, Direction.DOWN));
        if (signal >= 15) {
            return signal;
        } else {
            signal = Math.max(signal, world.getSignal(pos, Direction.UP));
            if (signal >= 15) {
                return signal;
            } else {
                signal = Math.max(signal, world.getSignal(pos, Direction.NORTH));
                if (signal >= 15) {
                    return signal;
                } else {
                    signal = Math.max(signal, world.getSignal(pos, Direction.SOUTH));
                    if (signal >= 15) {
                        return signal;
                    } else {
                        signal = Math.max(signal, world.getSignal(pos, Direction.WEST));
                        if (signal >= 15) {
                            return signal;
                        } else {
                            signal = Math.max(signal, world.getSignal(pos, Direction.EAST));
                            return signal;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void standTickPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        energyCharge(world, standEntity, null, 3, false);
    }

    public static void energyCharge(World world, StandEntity stand, @Nullable BlockPos standPos, double range, boolean passive) {
        RHCPEntity rhcp = (RHCPEntity) stand;
        float maxEnergy = rhcp.maxEnergy();

        if (rhcp.getEnergy() < maxEnergy) {

            // ============================================================
            // 从闪电特效吸收能量 - 瞬间加满
            // ============================================================
            List<LightningBoltEntity> lightningBolts = getSourceLightning(rhcp, 3);
            if (!lightningBolts.isEmpty()) {
                for (LightningBoltEntity lightning : lightningBolts) {
                    if (passive) {
                        rhcp.absorbLightningEnergy(300);
                    }
                    else {
                        // 直接加满能量
                        rhcp.setEnergy(maxEnergy);
                    }

                    // 移除闪电
                    lightning.remove();

                    // 如果能量满了，提升 potency
                    if (rhcp.getEnergy() >= 400 && rhcp.getPotency() < 5) {
                        rhcp.setPotency(rhcp.getPotency() + 1);
                    }

                    // 粒子特效（客户端）
                    if (world.isClientSide()) {
                        for (int i = 0; i < 30; i++) {
                            CustomParticlesHelper.createRedstoneParticle(InitParticles.RHCP_PARTICLE.get(), rhcp,
                                    rhcp.getRandomX(3), rhcp.getRandomY() + 0.5D, rhcp.getRandomZ(3)
                            );
                        }
                    }

                    // 吸收完闪电后直接返回
                    return;
                }
            }
            // ============================================================

            if (rhcp.getUserPower() != null && rhcp.getUserPower().getResolveLevel() < 4 && standPos != null) {
                rhcp.setEnergy(Math.min((rhcp.getEnergy() + (getSignalFromBlock(rhcp.level, standPos) / 2)), maxEnergy));
            }
            else {
                if (!getSourceEntities(rhcp, range).isEmpty()) {
                    getSourceEntities(rhcp, range).forEach(entity -> {
                        ItemStack itemToRecharge = entity.getMainHandItem();
                        ItemStack itemToRecharge2 = entity.getOffhandItem();
                        float energy = 0;
                        if (TheItemGeneratesEnergy(itemToRecharge)) {
                            energy += passive ? 2.5F : 7.5F;
                        }
                        if (TheItemGeneratesEnergy(itemToRecharge2)) {
                            energy += passive ? 2.5F : 7.5F;
                        }
                        rhcp.setEnergy(Math.min((rhcp.getEnergy() + energy), maxEnergy));
                    });
                }
                if (!getSourceBlocks(rhcp).isEmpty()) {
                    AxisAlignedBB axisalignedbb = rhcp.getBoundingBox().inflate(3);
                    BlockPos blockpos = new BlockPos(axisalignedbb.minX + 0.001D, axisalignedbb.minY + 0.001D, axisalignedbb.minZ + 0.001D);
                    BlockPos blockpos1 = new BlockPos(axisalignedbb.maxX - 0.001D, axisalignedbb.maxY - 0.001D, axisalignedbb.maxZ - 0.001D);
                    BlockPos.Mutable pos = new BlockPos.Mutable();
                    if (world.hasChunksAt(blockpos, blockpos1)) {
                        for(int i = blockpos.getX(); i <= blockpos1.getX(); ++i) {
                            for(int j = blockpos.getY(); j <= blockpos1.getY(); ++j) {
                                for(int k = blockpos.getZ(); k <= blockpos1.getZ(); ++k) {
                                    pos.set(i, j, k);
                                    if (getSignalFromBlock(world, pos) > 0) {
                                        float passiveSignal = getSignalFromBlock(rhcp.level, pos) / 6;
                                        float energy = passive ? passiveSignal : getSignalFromBlock(rhcp.level, pos) / 2;
                                        rhcp.setEnergy(Math.min((rhcp.getEnergy() + energy), maxEnergy));
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public int getStandRecoveryTicks(IStandPower standPower, StandEntity standEntity) {
        return 3;
    }

    @Override
    protected boolean isCancelable(IStandPower standPower, StandEntity standEntity, @Nullable StandEntityAction newAction, Phase phase) {
        return phase == Phase.RECOVERY || super.isCancelable(standPower, standEntity, newAction, phase);
    }
}