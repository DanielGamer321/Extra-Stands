package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.network.PacketManager;
import com.github.standobyte.jojo.network.packets.fromclient.ClToggleStandManualControlPacket;
import com.github.standobyte.jojo.network.packets.fromserver.TrDirectEntityPosPacket;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.power.impl.stand.StandUtil;
import com.github.standobyte.jojo.util.general.ObjectWrapper;
import com.github.standobyte.jojo.util.mc.MCUtil;
import com.github.standobyte.jojo.util.mod.JojoModUtil;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class RHCPElectricDash extends StandEntityAction {

    public RHCPElectricDash(Builder builder) {
        super(builder);
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof RHCPEntity) {
            RHCPEntity rhcp = (RHCPEntity) power.getStandManifestation();
            if (rhcp.getPotency() > 0 && rhcp.getTargetHit(false) == null && !rhcp.canTravel() &&
                    !(rhcp.getPotency() > 3 && rhcp.getCurrentTaskAction() == InitStands.RHCP_COMBO_PUNCH.get())) {
                return super.checkSpecificConditions(user, power, target);
            }
        }
        return ActionConditionResult.NEGATIVE;
    }

    @Override
    public void onTaskSet(World world, StandEntity standEntity, IStandPower standPower, Phase phase, StandEntityTask task, int ticks) {
        if (!standEntity.isManuallyControlled() && standEntity.getUser() instanceof PlayerEntity) {
            StandUtil.setManualControl((PlayerEntity) standEntity.getUser(), !standEntity.isManuallyControlled(), true);
        }
    }

    @Override
    public ActionTarget targetBeforePerform(World world, LivingEntity user, IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof RHCPEntity) {
            RHCPEntity rhcp = (RHCPEntity) power.getStandManifestation();
            double maxDistance = getMaxDistance(rhcp);
            return ActionTarget.fromRayTraceResult(rhcp.precisionRayTrace(rhcp.isManuallyControlled() ? rhcp : user,
                    maxDistance, 0));
        }
        return super.targetBeforePerform(world, user, power, target);
    }

    public static double maxRange(RHCPEntity rhcp) {
        return effectiveRange(rhcp, 3 * rhcp.getPotency());
    }

    private static double effectiveRange(RHCPEntity rhcp, double range) {
        double distance = range;
        distance = distance * calcEfficiency(distance, rhcp.getEnergy());
        return distance;
    }

    public static double calcEfficiency(double value, float energy) {
        return Math.min(30 * value, energy) / (30 * value);
    }

    @Override
    protected void preTaskInit(World world, IStandPower standPower, StandEntity standEntity, ActionTarget target) {
        electricDash(world, standEntity, target, isPositionedBehindTheTarget(standPower), false, 0, 0);
    }

    public static void electricDash(World world, StandEntity stand, ActionTarget target, boolean shift, boolean mustDodge, int dodge, float yRot) {
        RHCPEntity rhcp = (RHCPEntity) stand;
        double maxDistance = getMaxDistance(rhcp);
        ActionTarget finalTarget = target;
        if (target.getType() == ActionTarget.TargetType.ENTITY && target.getEntity() instanceof StandEntity && shift) {
            StandEntity standTarget = (StandEntity) target.getEntity();
            if (standTarget.getUser() != null && standTarget.getUser().position().distanceTo(stand.position()) <= maxDistance) {
                finalTarget = new ActionTarget( standTarget.getUser());
            }
        }
        ObjectWrapper<ActionTarget> targetMutable = new ObjectWrapper<>(finalTarget);
        Vector3d pos = calcPos(rhcp, targetMutable, maxDistance, shift, mustDodge, dodge, yRot);

        rhcp.level.getEntitiesOfClass(MobEntity.class, rhcp.getBoundingBox().inflate(8),
                        mob -> mob.getTarget() == rhcp
                                && mob.getLookAngle().dot(mob.getEyePosition(1).subtract(pos)) >= 0)
                .forEach(mob -> {
                    MCUtil.loseTarget(mob, rhcp);
                });

        if (finalTarget.getType() == ActionTarget.TargetType.ENTITY) {
            rhcp.setTargetHit(finalTarget.getEntity().getId(), false);
        }
        if (pos != null) {
            double distanceForCost = stand.position().distanceTo(pos);
            double cost = (30 * maxRange(rhcp)) * ((30 * distanceForCost) / (30 * maxRange(rhcp)));
            if (mustDodge) {
                cost = dodge == 0 ? 0 : dodge == 1 ? cost / 3 : cost / 2;
            }
            rhcp.consumeEnergy((float) cost, 0, true);
            stand.moveTo(pos.x, pos.y, pos.z);
            if (!world.isClientSide()) {
                PacketManager.sendToClientsTracking(new TrDirectEntityPosPacket(stand.getId(), pos), stand);
            }
        }
    }

    public static double getMaxDistance(RHCPEntity rhcp) {
        return getMaxDistance(rhcp, maxRange(rhcp));
    }

    private static double getMaxDistance(RHCPEntity rhcp, double maxRange) {
        double distance = 0;
        double speed = rhcp.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1;
        switch (rhcp.getPotency()) {
            case 1:
                distance = maxRange * (speed / (rhcp.stats.getBaseMovementSpeed() * 1.2));
                break;
            case 2:
                distance = maxRange * (speed / (rhcp.stats.getBaseMovementSpeed() * 1.4));
                break;
            case 3:
                distance = maxRange * (speed / (rhcp.stats.getBaseMovementSpeed() * 1.6));
                break;
            case 4:
                distance = maxRange * (speed / (rhcp.stats.getBaseMovementSpeed() * 1.8));
                break;
            case 5:
                distance = maxRange * (speed / (rhcp.stats.getBaseMovementSpeed() * 2));
                break;

        }
        return distance;
    }

    public static Vector3d calcPos(RHCPEntity rhcp, ObjectWrapper<ActionTarget> initialTarget, double maxDistance, boolean shift, boolean mustDodge, int dodge, float yRot) {
        Vector3d blinkPos = null;
        ActionTarget target = initialTarget.get();
        double maxRange = effectiveRange(rhcp, 1.5D);
        if (mustDodge) {
            Vector3d dodgeA = calcPos(rhcp, getMaxDistance(rhcp, effectiveRange(rhcp, 3)), yRot);
            Vector3d dodgeB = calcPos(rhcp, getMaxDistance(rhcp, maxRange), yRot + 90);
            Vector3d dodgeC = calcPos(rhcp, getMaxDistance(rhcp, maxRange), yRot - 90);
            boolean BC = dodgeB != null && dodgeC != null && rhcp.position().distanceTo(dodgeB) > rhcp.position().distanceTo(dodgeC) &&
                    rhcp.position().distanceTo(dodgeB) > 0.6D;
            boolean CB = dodgeB != null && dodgeC != null && rhcp.position().distanceTo(dodgeB) < rhcp.position().distanceTo(dodgeC) &&
                    rhcp.position().distanceTo(dodgeC) > 0.6D;
            boolean Random = dodgeB != null && dodgeC != null && rhcp.position().distanceTo(dodgeB) == rhcp.position().distanceTo(dodgeC) &&
                    rhcp.position().distanceTo(dodgeB) > 0.6D && rhcp.position().distanceTo(dodgeC) > 0.6D;
            boolean random = rhcp.level.random.nextFloat() >= 0.5F;
            if (dodge == 1) {
                dodgeA = calcPos(rhcp, getMaxDistance(rhcp, maxRange), rhcp.yRot);
                Vector3d dodgeD = calcPos(rhcp, getMaxDistance(rhcp, maxRange), yRot);
                if (Random) {
                    IStandPower power = rhcp.getUserPower();
                    if (power != null) {
                        int cooldown = random ? getCooldown(rhcp.position().distanceTo(dodgeB), rhcp.getPotency(), power) :
                                getCooldown(rhcp.position().distanceTo(dodgeC), rhcp.getPotency(), power);
                        power.setCooldownTimer(InitStands.RHCP_ELECTRIC_DASH.get(), cooldown / 2);
                    }
                    return random ? dodgeB : dodgeC;
                }
                else if (BC) {
                    IStandPower power = rhcp.getUserPower();
                    if (power != null) {
                        power.setCooldownTimer(InitStands.RHCP_ELECTRIC_DASH.get(),
                                getCooldown(rhcp.position().distanceTo(dodgeB), rhcp.getPotency(), power) / 2);
                    }
                    return dodgeB;
                }
                else if (CB) {
                    IStandPower power = rhcp.getUserPower();
                    if (power != null) {
                        power.setCooldownTimer(InitStands.RHCP_ELECTRIC_DASH.get(),
                                getCooldown(rhcp.position().distanceTo(dodgeC), rhcp.getPotency(), power) / 2);
                    }
                    return dodgeC;
                }
                else if (dodgeD != null && rhcp.position().distanceTo(dodgeD) > 0.6D) {
                    IStandPower power = rhcp.getUserPower();
                    if (power != null) {
                        power.setCooldownTimer(InitStands.RHCP_ELECTRIC_DASH.get(),
                                getCooldown(rhcp.position().distanceTo(dodgeD), rhcp.getPotency(), power) / 2);
                    }
                    return dodgeD;
                }
                else if (dodgeA != null && rhcp.position().distanceTo(dodgeA) > 0.6D) {
                    IStandPower power = rhcp.getUserPower();
                    if (power != null) {
                        power.setCooldownTimer(InitStands.RHCP_ELECTRIC_DASH.get(),
                                getCooldown(rhcp.position().distanceTo(dodgeA), rhcp.getPotency(), power) / 2);
                    }
                    return calcPos(rhcp, getMaxDistance(rhcp, maxRange), rhcp.yRot);
                }
            }
            else if (dodge == 2) {
                if (dodgeA != null && dodgeB != null && dodgeC != null && rhcp.position().distanceTo(dodgeA) > rhcp.position().distanceTo(dodgeB) &&
                        rhcp.position().distanceTo(dodgeA) > rhcp.position().distanceTo(dodgeC)) {
                    IStandPower power = rhcp.getUserPower();
                    if (power != null) {
                        int cooldown = getCooldown(rhcp.position().distanceTo(dodgeA), rhcp.getPotency(), power);
                        power.setCooldownTimer(InitStands.RHCP_DODGE.get(), Math.min((MathHelper.ceil(cooldown) + rhcp.ticksEvaded), 400));
                        power.setCooldownTimer(InitStands.RHCP_ELECTRIC_DASH.get(), cooldown / 2);
                    }
                    return dodgeA;
                }
                else if (Random) {
                    IStandPower power = rhcp.getUserPower();
                    if (power != null) {
                        int cooldown = random ? getCooldown(rhcp.position().distanceTo(dodgeB), rhcp.getPotency(), power) :
                                getCooldown(rhcp.position().distanceTo(dodgeC), rhcp.getPotency(), power);
                        power.setCooldownTimer(InitStands.RHCP_ELECTRIC_DASH.get(), cooldown / 2);
                    }
                    return random ? dodgeB : dodgeC;
                }
                else if (BC) {
                    IStandPower power = rhcp.getUserPower();
                    if (power != null) {
                        power.setCooldownTimer(InitStands.RHCP_ELECTRIC_DASH.get(),
                                getCooldown(rhcp.position().distanceTo(dodgeB), rhcp.getPotency(), power) / 2);
                    }
                    return dodgeB;
                }
                else if (CB) {
                    IStandPower power = rhcp.getUserPower();
                    if (power != null) {
                        power.setCooldownTimer(InitStands.RHCP_ELECTRIC_DASH.get(),
                                getCooldown(rhcp.position().distanceTo(dodgeC), rhcp.getPotency(), power) / 2);
                    }
                    return dodgeC;
                }
            }
            return calcPos(rhcp, getMaxDistance(rhcp, effectiveRange(rhcp, 0.1D)), yRot + (random ? 90 : -90));
        }
        if (target.getType() == ActionTarget.TargetType.EMPTY) {
            RayTraceResult rayTrace = JojoModUtil.rayTrace(rhcp, maxDistance,
                    entity -> entity instanceof LivingEntity && entity != rhcp.getUser());
            if (rayTrace.getType() == RayTraceResult.Type.MISS) {
                blinkPos = rayTrace.getLocation();
            }
            target = ActionTarget.fromRayTraceResult(rayTrace);
        }
        initialTarget.set(target);

        switch (target.getType()) {
            case ENTITY:
                blinkPos = getEntityTargetPos(rhcp, target.getEntity(), shift);
                break;
            case BLOCK:
                BlockPos blockPosTargeted = target.getBlockPos();
                blinkPos = Vector3d.atBottomCenterOf(rhcp.level.isEmptyBlock(blockPosTargeted.above()) ? blockPosTargeted.above() : blockPosTargeted.relative(target.getFace()));
                break;
            default:
                Vector3d pos = blinkPos;
                if (pos != null) {
                    BlockPos blockPos = new BlockPos(pos);
                    while (rhcp.level.isEmptyBlock(blockPos.below()) && blockPos.getY() > 0) {
                        blockPos = blockPos.below();
                    }
                    blinkPos = new Vector3d(pos.x, blockPos.getY() > 0 ? blockPos.getY() : rhcp.position().y, pos.z);
                }
                break;
        }

        if (blinkPos != null) {
            IStandPower power = rhcp.getUserPower();
            StandEntityAction dash = InitStands.RHCP_ELECTRIC_DASH.get();
            if (power != null) {
                int cooldown = getCooldown(rhcp.position().distanceTo(blinkPos), rhcp.getPotency(),power);
                power.setCooldownTimer(dash, power.getCooldownTimer(dash) > 0 ? power.getCooldownTimer(dash) + cooldown : cooldown);
            }
        }
        return blinkPos;
    }

    public static int getCooldown(double distance, int potency, IStandPower power) {
        if (power.isUserCreative()) {
            return 0;
        }
        return MathHelper.ceil(distance * (20 - (2 * (potency - 1))));
    }

    public static Vector3d calcPos(RHCPEntity rhcp, double maxDistance, float yRot) {
        Vector3d blinkPos = null;
        RayTraceResult rayTrace = JojoModUtil.rayTraceMultipleEntities(rhcp.getEyePosition(1.0F),
                calculateViewVector(rhcp.getViewXRot(1.0F), yRot), maxDistance, rhcp.level, rhcp,
                entity -> entity instanceof LivingEntity && entity != rhcp.getUser(),
                RayTraceContext.BlockMode.OUTLINE, 0, 0)[0];
        if (rayTrace.getType() == RayTraceResult.Type.MISS) {
            blinkPos = rayTrace.getLocation();
        }

        Vector3d pos = blinkPos;
        if (pos != null) {
            BlockPos blockPos = new BlockPos(pos);
            while (rhcp.level.isEmptyBlock(blockPos.below()) && blockPos.getY() > 0) {
                blockPos = blockPos.below();
            }
            return new Vector3d(pos.x, blockPos.getY() > 0 ? blockPos.getY() : rhcp.position().y, pos.z);
        }
        return blinkPos;
    }

    protected static Vector3d calculateViewVector(float x, float y) {
        float f = x * ((float)Math.PI / 180F);
        float f1 = -y * ((float)Math.PI / 180F);
        float f2 = MathHelper.cos(f1);
        float f3 = MathHelper.sin(f1);
        float f4 = MathHelper.cos(f);
        float f5 = MathHelper.sin(f);
        return new Vector3d((double)(f3 * f4), (double)(-f5), (double)(f2 * f4));
    }

    protected static Vector3d getEntityTargetPos(RHCPEntity rhcp, Entity target, boolean shift) {
        Vector3d pos;
        if (shift) {
            pos = target.position()
                    .subtract(Vector3d.directionFromRotation(0, target.yRot)
                            .scale(target.getBbWidth() + rhcp.getBbWidth()));
        }
        else {
            double distance = target.getBbWidth() + rhcp.getBbWidth();
            pos = rhcp.distanceToSqr(target) > distance * distance ? target.position().subtract(rhcp.getLookAngle().scale(distance)) : rhcp.position();
        }

        return pos;
    }

    @Override
    protected void onTaskStopped(World world, StandEntity standEntity, IStandPower standPower, StandEntityTask task, @Nullable StandEntityAction newAction) {
        RHCPEntity rhcp = (RHCPEntity) standEntity;
        if (world.isClientSide() && !standEntity.isManuallyControlled())
            PacketManager.sendToServer(new ClToggleStandManualControlPacket());
        if (rhcp.getPotency() > 0) {
            if (rhcp.getPotency() > 0) {
                rhcp.standCount = 5;
                rhcp.setAttackAlt(true);
            }
        }
    }

    private static boolean isPositionedBehindTheTarget(IStandPower standPower) {
        return JojoModUtil.useShiftVar(standPower.getUser());
    }

//    @Override
//    public boolean noAdheringToUserOffset(IStandPower standPower, StandEntity standEntity) {
//        return true;
//    }

//    @Override
//    protected boolean standKeepsTarget(ActionTarget target) {
//        return true;
//    }
}
