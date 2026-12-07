package com.danielgamer321.rotp_extra_dg.entity.stand.stands;

import com.danielgamer321.rotp_extra_dg.RotpExtraConfig;
import com.danielgamer321.rotp_extra_dg.action.stand.RHCPDodge;
import com.danielgamer321.rotp_extra_dg.action.stand.RHCPElectricDash;
import com.danielgamer321.rotp_extra_dg.capability.entity.LivingUtilCapProvider;
import com.danielgamer321.rotp_extra_dg.client.particle.CustomParticlesHelper;
import com.danielgamer321.rotp_extra_dg.init.InitParticles;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.danielgamer321.rotp_extra_dg.power.impl.stand.stats.ElectricStandStats;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.client.ClientUtil;
import com.github.standobyte.jojo.entity.damaging.projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityType;
import com.github.standobyte.jojo.entity.stand.StandRelativeOffset;
import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.network.PacketManager;
import com.github.standobyte.jojo.network.packets.fromserver.TrDirectEntityPosPacket;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.power.impl.stand.stats.StandStats;
import com.github.standobyte.jojo.util.general.MathUtil;
import com.github.standobyte.jojo.util.mc.CollisionUtil;
import com.github.standobyte.jojo.util.mc.MCUtil;
import com.github.standobyte.jojo.util.mc.damage.DamageUtil;
import com.github.standobyte.jojo.util.mc.damage.StandEntityDamageSource;

import net.minecraft.block.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.state.properties.AttachFace;
import net.minecraft.tags.ITag;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

import static com.danielgamer321.rotp_extra_dg.action.stand.RHCPGettingIntoTheMechanism.getDirectionAction;
import static com.danielgamer321.rotp_extra_dg.action.stand.RHCPGettingIntoTheMechanism.isConductorBlock;
import static com.danielgamer321.rotp_extra_dg.action.stand.RHCPRecharge.energyCharge;

public class RHCPEntity extends StandEntity {
    private static final AttributeModifier MOVEMENT_SPEED_BOOST_1 = new AttributeModifier(
            UUID.fromString("a31ffbee-5a26-4022-a298-59c839e5048d"), "Movement speed boost with Potency 1", 0.2, AttributeModifier.Operation.MULTIPLY_BASE);
    private static final AttributeModifier MOVEMENT_SPEED_BOOST_2 = new AttributeModifier(
            UUID.fromString("c3e4ddb0-daa9-4cbb-acb9-dbc7eecad3f1"), "Movement speed boost with Potency 2", 0.4, AttributeModifier.Operation.MULTIPLY_BASE);
    private static final AttributeModifier MOVEMENT_SPEED_BOOST_3 = new AttributeModifier(
            UUID.fromString("d4987f5f-55e8-45db-9a5e-b2fd0a98c2ec"), "Movement speed boost with Potency 3", 0.6, AttributeModifier.Operation.MULTIPLY_BASE);
    private static final AttributeModifier MOVEMENT_SPEED_BOOST_4 = new AttributeModifier(
            UUID.fromString("8dfd5e42-a578-4f4a-aafd-b86ef965b9f3"), "Movement speed boost with Potency 4", 0.8, AttributeModifier.Operation.MULTIPLY_BASE);
    private static final AttributeModifier MOVEMENT_SPEED_BOOST_5 = new AttributeModifier(
            UUID.fromString("47c93a42-b04f-44f3-97be-5f542d97c000"), "Movement speed boost with Potency 5", 1.0, AttributeModifier.Operation.MULTIPLY_BASE);

    public static final AttributeModifier NO_POWER_MOVEMENT_SPEED_DECREASE = new AttributeModifier(
            UUID.fromString("84331a3b-73f1-4461-b240-6d688897e3f4"), "Movement speed decrease due to low power", -0.88, AttributeModifier.Operation.MULTIPLY_BASE);

    private StandRelativeOffset offsetDefault = StandRelativeOffset.withYOffset(-0.75, 0.5, -0.75);
    private StandRelativeOffset offsetDefaultArmsOnly = StandRelativeOffset.withYOffset(0, 0.5, 0.15);
    private static final DataParameter<Boolean> CAN_TRAVEL = EntityDataManager.defineId(RHCPEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> DIRECTION = EntityDataManager.defineId(RHCPEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> POTENCY = EntityDataManager.defineId(RHCPEntity.class, DataSerializers.INT);
    private static final DataParameter<Boolean> ATTACK_ALT = EntityDataManager.defineId(RHCPEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> TARGET_HIT = EntityDataManager.defineId(RHCPEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> TARGET_TO_KILL = EntityDataManager.defineId(RHCPEntity.class, DataSerializers.INT);
    private static final DataParameter<Boolean> CHASE = EntityDataManager.defineId(RHCPEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> UNSUMMOD_BY_WATER = EntityDataManager.defineId(RHCPEntity.class, DataSerializers.BOOLEAN);
    public float energy = 0;
    public int standCount = -1;
    private float lastTickEnergyVal = 0;
    private float EnergyVal = 0;
    public StandStats stats;
    private BlockPos recentBlock;
    private BlockPos previousBlock;
    public int ticksEvaded = 0;
    public boolean evadeHeavyKnockback = false;
    public boolean noPhysicsTarget = true;

    public RHCPEntity(StandEntityType<RHCPEntity> type, World world) {
        super(type, world);
        this.stats = type.getStats();
        setPotency(0);
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (RotpExtraConfig.getCommonConfigInstance(false).saveRHCPData.get()) {
            loadEnergyFromUser();
        }
    }

    public boolean canTravel() {
        return entityData.get(CAN_TRAVEL);
    }

    public void canTravel(boolean canTravel) {
        entityData.set(CAN_TRAVEL, canTravel);
    }

    public void setDirection(int direction) {
        entityData.set(DIRECTION, direction);
    }

    public int getRHCPDirection() {
        return entityData.get(DIRECTION);
    }

    public boolean isInTheBlock() {
        return !level.isEmptyBlock(blockPosition()) && isConductorBlock(level, blockPosition());
    }

    public void setRecentBlock(@Nullable BlockPos newBlockPos) {
        this.recentBlock = newBlockPos;
    }

    @Nullable
    public BlockPos getRecentBlock() {
        return recentBlock;
    }

    public void setPreviousBlock(@Nullable BlockPos newBlockPos) {
        this.previousBlock = newBlockPos;
    }

    @Nullable
    public BlockPos getPreviousBlock() {
        return previousBlock;
    }

    public float getEnergy() {
        return energy;
    }

    public void setEnergy(float value) {
        energy = value;
    }

    public float maxEnergy() {
        return ((ElectricStandStats) this.stats).getMaxEnergy();
    }

    public float getEnergy(float partialTick) {
        return MathHelper.clamp(partialTick, lastTickEnergyVal, EnergyVal);
    }

    public void consumeEnergy(float value, float scaling, boolean conversion) {
        float consumeEnergy = value + ((getUserPower() != null && getUserPower().getResolveLevel() >= 3 ? scaling : scaling * 2) * (getPotency() - 1));
        if (getEnergy() < consumeEnergy && getUser() != null) {
            IStandPower.getStandPowerOptional(getUser()).ifPresent(stand -> {
                stand.consumeStamina(conversion ? 15 * ((consumeEnergy - getEnergy()) / 10) : consumeEnergy - getEnergy());
            });
        }
        float energy = Math.max(0, getEnergy() - consumeEnergy);
        setEnergy(energy);
    }

    public int getPotency() {
        return entityData.get(POTENCY);
    }

    public void setPotency(int value) {
        entityData.set(POTENCY, value);
        updateModifier(getAttribute(Attributes.MOVEMENT_SPEED), NO_POWER_MOVEMENT_SPEED_DECREASE, value == 0);
        updateModifier(getAttribute(Attributes.MOVEMENT_SPEED), MOVEMENT_SPEED_BOOST_1, value == 1);
        updateModifier(getAttribute(Attributes.MOVEMENT_SPEED), MOVEMENT_SPEED_BOOST_2, value == 2);
        updateModifier(getAttribute(Attributes.MOVEMENT_SPEED), MOVEMENT_SPEED_BOOST_3, value == 3);
        updateModifier(getAttribute(Attributes.MOVEMENT_SPEED), MOVEMENT_SPEED_BOOST_4, value == 4);
        updateModifier(getAttribute(Attributes.MOVEMENT_SPEED), MOVEMENT_SPEED_BOOST_5, value == 5);
    }

    public boolean getAttackAlt() {
        return entityData.get(ATTACK_ALT);
    }

    public void setAttackAlt(boolean value) {
        entityData.set(ATTACK_ALT, value);
    }

    @Nullable
    public LivingEntity getTargetHit(boolean targetToKill) {
        if (targetToKill) {
            return entityData.get(TARGET_TO_KILL) != -1 ? (LivingEntity) level.getEntity(entityData.get(TARGET_TO_KILL)) : null;
        }
        return entityData.get(TARGET_HIT) != -1 ? (LivingEntity) level.getEntity(entityData.get(TARGET_HIT)) : null;
    }

    public void setTargetHit(int entityId, boolean targetToKill) {
        if (targetToKill) {
            entityData.set(TARGET_TO_KILL, entityId);
        }
        else {
            entityData.set(TARGET_HIT, entityId);
        }
    }

    public boolean isChasing() {
        return entityData.get(CHASE);
    }

    public void chase(boolean followUp) {
        entityData.set(CHASE, followUp);
    }

    public void LookAtTarget(Vector3d targetPos, float maxAngle) {
        Vector3d targetVec = targetPos.subtract(this.getEyePosition(1.0F));

        float yRot = MathUtil.yRotDegFromVec(targetVec);
        float xRot = MathUtil.xRotDegFromVec(targetVec);

        yRot = this.yRot + MathHelper.clamp(MathHelper.degreesDifference(this.yRot, yRot), -maxAngle, maxAngle);
        xRot = this.xRot + MathHelper.clamp(MathHelper.degreesDifference(this.xRot, xRot), -maxAngle, maxAngle);

        this.setRot(yRot % 360.0F, xRot % 360.0F);
        this.setYHeadRot(yRot);
    }

    public boolean getCauseForUnsummon() {
        return entityData.get(UNSUMMOD_BY_WATER);
    }

    public void forceUnsummoning(boolean force) {
        entityData.set(UNSUMMOD_BY_WATER, force);
    }

    public double minimumSpeed() {
        return this.stats.getBaseAttackSpeed() * getStandEfficiency();
    }

    public void saveEnergyToUser() {
        LivingEntity user = getUser();
        if (user != null) {
            user.getCapability(LivingUtilCapProvider.CAPABILITY).ifPresent(cap -> cap.saveRHCPData(getEnergy(), getPotency()));
        }
    }

    public void loadEnergyFromUser() {
        LivingEntity user = getUser();
        if (user != null) {
            setEnergy(user.getCapability(LivingUtilCapProvider.CAPABILITY).map(cap -> cap.loadRHCPEnergy()).orElse(0F));
            setPotency(user.getCapability(LivingUtilCapProvider.CAPABILITY).map(cap -> cap.loadRHCPPotency()).orElse(0));
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CAN_TRAVEL, false);
        entityData.define(DIRECTION, 0);
        entityData.define(POTENCY, 0);
        entityData.define(ATTACK_ALT, false);
        entityData.define(TARGET_HIT, -1);
        entityData.define(TARGET_TO_KILL, -1);
        entityData.define(CHASE, false);
        entityData.define(UNSUMMOD_BY_WATER, false);
    }

    @Override
    public boolean standHasNoGravity() {
        if (canTravel()) {
            return true;
        }
        return super.standHasNoGravity();
    }

    @Override
    public void modifiersFromResolveLevel(float ratio) {}

    private double getPowerIncrease(double stat, boolean speed) {
        if (getPotency() > 0) {
            double increase = speed ? stats.getDevAttackSpeed(1) + stats.getBaseAttackSpeed() : stats.getDevPower(1) + stats.getBasePower();
            increase = speed ? ((increase / stats.getBaseAttackSpeed()) - 1) / 4 : ((increase / stats.getBasePower()) - 1) / 4;
            return stat * (1 + (increase * (getPotency() - 1)));
        }
        else {
            return stat * 0.5;
        }
    }

    @Override
    public double getAttackDamage() {
        return getPowerIncrease(super.getAttackDamage(), false);
    }

    @Override
    public double getAttackSpeed() {
        return getPowerIncrease(super.getAttackSpeed(), true);
    }

    @Override
    public double getDurability() {
        if (getPotency() > 0) {
            return super.getDurability();
        }
        else {
            return super.getDurability() * 0.25;
        }
    }

    @Override
    protected double leapBaseStrength() {
        return getPotency() > 0 ? getPowerIncrease(super.leapBaseStrength(), false) : 7;
    }

    @Override
    public float getUserWalkSpeed() {
        float factor = super.getUserWalkSpeed();
        if (getUserPower() != null && getUserPower().getResolveLevel() >= 3 && getPotency() > 1 &&
                getCurrentTaskAction() != InitStands.RHCP_RECHARGE.get() && getCurrentTaskAction() != InitStands.RHCP_DODGE.get() &&
                getCurrentTaskAction() != InitStands.RHCP_COUNTERATTACK.get() && getCurrentTaskAction() != InitStands.RHCP_BLITZ_ATTACK.get()) {
            factor += (1 - factor) * (0.25F * (getPotency() - 1));
        }
        return factor;
    }

    @Override
    protected void actuallyHurt(DamageSource dmgSource, float damageAmount) {
        if (this.getCurrentTaskAction() == InitStands.RHCP_DODGE.get() && this.getCurrentTaskPhase().get() != StandEntityAction.Phase.RECOVERY) {
            this.stopTaskWithRecovery();
        }
        super.actuallyHurt(dmgSource, dmgSource.isBypassArmor() ? damageAmount * 0.75F: damageAmount * 0.8F);
    }

    @Override
    protected float standDamageResistance(DamageSource damageSrc, float damageAmount, boolean blockableAngle) {
        if (blockableAngle && isStandBlocking() && getUserPower() != null && getPotency() > 0 &&
                getCurrentTaskAction() == InitStands.RHCP_BLOCK.get()) {
            consumeEnergy(damageAmount < 0 ? 0.1F : damageAmount * 0.1F, 0, false);
        }
        return super.standDamageResistance(damageSrc, damageAmount, blockableAngle);
    }

    @Override
    public void defaultRotation() {
        if (canTravel() || getCurrentTaskAction() == InitStands.RHCP_ELECTRIC_DASH.get()) {
            setYHeadRot(this.yRot);
        }
        else if (getTargetHit(false) != null && isManuallyControlled() && (isChasing() || ((getCurrentTaskAction() == InitStands.RHCP_COUNTERATTACK.get() ||
                getCurrentTaskAction() == InitStands.RHCP_BLITZ_ATTACK.get()) && getCurrentTaskPhase().get() == StandEntityAction.Phase.WINDUP))) {
            ActionTarget target = new ActionTarget(getTargetHit(false));
            this.LookAtTarget(target.getTargetPos(true), 360F);
        }
        else {
            super.defaultRotation();
        }
    }

    public void counterattack(StandEntityAction counterattack, ActionTarget target) {
        this.setTask(counterattack, counterattack.getStandActionTicks(this.getUserPower(), this), StandEntityAction.Phase.WINDUP, target);
    }

    public void absorbLightningEnergy(float baseEnergy) {
        if (level.isClientSide()) return;

        float energyGain = baseEnergy + (getPotency() * 50.0F);
        float newEnergy = Math.min(getEnergy() + energyGain, maxEnergy());
        setEnergy(newEnergy);

        if (level.isClientSide() && ClientUtil.canSeeStands()) {
            for (int i = 0; i < 30; i++) {
                CustomParticlesHelper.createRedstoneParticle(InitParticles.RHCP_PARTICLE.get(), this,
                        getRandomX(3), getRandomY() + 0.5D, getRandomZ(3)
                );
            }
        }

        if (getEnergy() >= 400 && getPotency() < 5) {
            setPotency(getPotency() + 1);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (canTravel() && !level.isClientSide()) {
            BlockPos blockPos = blockPosition();
            if (!isConductorBlock(level, blockPos)) {
                canTravel(false);
                setNoGravity(false);
                setDeltaMovement(0, 0, 0);
                setPose(Pose.STANDING);

                if (getTargetHit(true) != null && getTargetHit(true).isAlive()) {
                    if (getTargetHit(true).noPhysics != this.noPhysicsTarget) {
                        this.noPhysicsTarget = getTargetHit(true).noPhysics;
                        getTargetHit(true).noPhysics = false;
                    }
                    Vector3d exitPos = position().add(1, 0, 0);
                    getTargetHit(true).teleportTo(exitPos.x, exitPos.y, exitPos.z);
                    setTargetHit(-1, true);
                }
                return;
            }

            Vector3d targetPos = new Vector3d(blockPos.getX() + 0.5, blockPos.getY() + 0.01, blockPos.getZ() + 0.5);
            if (distanceToSqr(targetPos) > 0.01) {
                teleportTo(targetPos.x, targetPos.y, targetPos.z);
            }
            setDeltaMovement(0, 0, 0);
            setNoGravity(true);
        }
        else if (!canTravel() && !level.isClientSide()) {
            if (isNoGravity()) {
                setNoGravity(false);
            }
        }

        if (standCount >= 0 && noTask()) {
            standCount--;
        }
        boolean hasUserPower = this.getUserPower() != null;
        if (ticksEvaded > 0 && getCurrentTaskAction() != InitStands.RHCP_DODGE.get() && getCurrentTaskAction() != InitStands.RHCP_COUNTERATTACK.get() &&
                getCurrentTaskAction() != InitStands.RHCP_BLITZ_ATTACK.get() && hasUserPower) {
            getUserPower().setCooldownTimer(InitStands.RHCP_DODGE.get(), this.getUserPower().isUserCreative() ? 10 : Math.min(this.ticksEvaded, 400));
            ticksEvaded = 0;
        }
        if (((hasUserPower && getUserPower().getResolveLevel() >= 4) || isConductorBlock(level, blockPosition())) &&
                getCurrentTaskAction() != InitStands.RHCP_RECHARGE.get()) {
            if (isConductorBlock(level, blockPosition()) && getUserPower().getResolveLevel() < 4) {
                energyCharge(level, this, blockPosition(), 1, true);
            }
            else {
                energyCharge(level, this, null, 3, true);
            }
        }
        int potency = getPotency();
        if (getEnergy() >= 400 && potency == 0) {
            setPotency(1);
        }
        if (potency > 0 && !canTravel()) {
            float rng = (getCurrentTaskAction() == InitStands.RHCP_RECHARGE.get() || getCurrentTaskAction() == InitStands.RHCP_BOOST.get()) &&
                    getCurrentTaskPhase().get() != StandEntityAction.Phase.RECOVERY ? 1 : 1 * ((float) potency / 10F);
            if (level.random.nextFloat() <= rng && level.isClientSide() && ClientUtil.canSeeStands()) {
                int particlesCount = Math.max(MathHelper.ceil(this.getBbWidth() * (this.getBbHeight() * 2 * this.getBbHeight())), 1);
                for (int i = 0; i < particlesCount; i++) {
                    CustomParticlesHelper.createRedstoneParticle(InitParticles.RHCP_PARTICLE.get(), this, this.getRandomX(1), this.getRandomY(), this.getRandomZ(1));
                }
            }
        }
        if (isInWaterOrRain()) {
            consumeEnergy(isInWater() ? 80 : 5, 0, true);
            if (getUser() != null && getEnergy() <= 0) {
                IStandPower.getStandPowerOptional(getUser()).ifPresent(stand -> {
                    if (stand.getStamina() <= 0) {
                        this.moveTo(getUser().position());
                        retractStand(true);
                        forceUnsummoning(true);
                    }
                });
            }
        }
        if (getEnergy() <= 99 && potency > 0 && noTask()) {
            setPotency(0);
        }
        if (getTargetHit(true) != null && getTargetHit(true).isAlive() && this.distanceToSqr(getTargetHit(true)) < 4 && canTravel()) {
            if (getTargetHit(true).noPhysics != this.noPhysicsTarget) {
                this.noPhysicsTarget = getTargetHit(true).noPhysics;
                getTargetHit(true).noPhysics = true;
            }
            getTargetHit(true).setPos(this.position().x, this.position().y, this.position().z);
            getTargetHit(true).addEffect(new EffectInstance(ModStatusEffects.FULL_INVISIBILITY.get(), 10, 0, false, false, false));
            getTargetHit(true).addEffect(new EffectInstance(ModStatusEffects.IMMOBILIZE.get(), 10, 0, false, false, true));
            DamageUtil.hurtThroughInvulTicks(getTargetHit(true), new StandEntityDamageSource("stand", this, getUserPower()), 0.7F);
        }
        else if (getTargetHit(true) != null && !(getTargetHit(true).isAlive() && this.distanceToSqr(getTargetHit(true)) < 4) && canTravel()) {
            if (getTargetHit(true).noPhysics != this.noPhysicsTarget) {
                this.noPhysicsTarget = getTargetHit(true).noPhysics;
                getTargetHit(true).noPhysics = false;
            }
            setTargetHit(-1, true);
        }
        if (getTargetHit(false) != null && getTargetHit(false).isAlive() && standCount < 0) {
            setTargetHit(-1, false);
            chase(false);
            if (getAttackAlt() && getCurrentTaskAction() != InitStands.RHCP_HEAVY_PUNCH.get()) {
                setAttackAlt(false);
            }
        }
        else if (standCount < 0){
            setTargetHit(-1, false);
            chase(false);
            if (getAttackAlt() && getCurrentTaskAction() != InitStands.RHCP_HEAVY_PUNCH.get()) {
                setAttackAlt(false);
            }
        }
        if (getCurrentTaskAction() == InitStands.RHCP_DODGE.get()) {
            List<ProjectileEntity> enemyProjectiles = level.getEntitiesOfClass(ProjectileEntity.class, getBoundingBox().inflate(2),
                    projectile -> ((projectile instanceof  ModdedProjectileEntity && ((ModdedProjectileEntity) projectile).standDamage()) ||
                            RHCPDodge.hasIntegratedStand(projectile)) && !(projectile.getTeam() == this.getTeam() && this.getTeam() != null && !this.getTeam().isAllowFriendlyFire()) &&
                            this.getBoundingBox().getCenter().distanceToSqr(projectile.position()) < 9 - (4 - (4 * (Math.min(projectile.getDeltaMovement().lengthSqr(), 3.15) / 3.15))));
            ProjectileEntity theNearest = null;
            if (!enemyProjectiles.isEmpty()) {
                for (ProjectileEntity projectile : enemyProjectiles) {
                    double distance = this.position().distanceTo(projectile.position());
                    if (theNearest == null || (distance < this.position().distanceTo(theNearest.position()))) {
                        theNearest = projectile;
                    }
                }
                double projectileSpeed = theNearest instanceof ModdedProjectileEntity ? ((ModdedProjectileEntity) theNearest).getSpeedFactor() :
                        theNearest.getDeltaMovement().normalize().length();
                if (this.getAttackSpeed() >= projectileSpeed) {
                    boolean ownerStatus = theNearest instanceof ModdedProjectileEntity ? ((ModdedProjectileEntity) theNearest).getOwner() != null :
                            theNearest.getOwner() instanceof LivingEntity && RHCPDodge.hasIntegratedStand((LivingEntity) theNearest.getOwner());
                    if (ownerStatus) {
                        LivingEntity owner = theNearest instanceof ModdedProjectileEntity ? ((ModdedProjectileEntity) theNearest).getOwner() : (LivingEntity) theNearest.getOwner();
                        if (this.getUser() != null && this.getUser().isShiftKeyDown() && owner.position().distanceTo(this.position()) <= RHCPElectricDash.getMaxDistance(this)) {
                            ActionTarget target = new ActionTarget(owner);
                            double speedDifference = RHCPDodge.speedDifference(this, owner);
                            if (speedDifference > 1.5) {
                                electricDash(target, speedDifference <= 3, false, 0, 0);
                                StandEntityAction blitzAttack = InitStands.RHCP_BLITZ_ATTACK.get();
                                if (speedDifference > 3 && getCurrentTaskAction() != blitzAttack) {
                                    this.setTargetHit(owner.getId(), false);
                                    this.standCount = 20;
                                    this.setAttackAlt(true);
                                    this.counterattack(blitzAttack, target);
                                }
                                else {
                                    electricDash(new ActionTarget(null), false, true, 1, theNearest.yRot);
                                }
                            }
                            else {
                                electricDash(new ActionTarget(null), false, true, 1, theNearest.yRot);
                            }
                        }
                        else {
                            electricDash(new ActionTarget(null), false, true, 1, theNearest.yRot);
                        }
                    }
                    else {
                        electricDash(new ActionTarget(null), false, true, 1, theNearest.yRot);
                    }
                }
            }
        }
        lastTickEnergyVal = EnergyVal;
        EnergyVal = energy / maxEnergy();
    }

    public void electricDash(ActionTarget target, boolean shift, boolean mustDodge, int dodge, float yRot) {
        RHCPElectricDash.electricDash(this.level, this, target, shift, mustDodge, dodge, yRot);
    }

    @Override
    public boolean canBreakBlock(float blockHardness, int blockHarvestLevel) {
        if (getPotency() < 1) {
            return blockHardness <= 1 && blockHarvestLevel <= 0;
        }
        return super.canBreakBlock(blockHardness, blockHarvestLevel);
    }

    @Override
    public boolean isStandBlocking() {
        return super.isStandBlocking();
    }

    private boolean noTask() {
        return getCurrentTaskAction() != InitStands.RHCP_HEAVY_PUNCH.get() && getCurrentTaskAction() != InitStands.RHCP_COMBO_PUNCH.get() &&
                getCurrentTaskAction() != InitStands.RHCP_PUNCH.get() && getCurrentTaskAction() != InitStands.RHCP_PUNCH_OFF.get() &&
                getCurrentTaskAction() != InitStands.RHCP_BARRAGE.get() && getCurrentTaskAction() != InitStands.RHCP_COUNTERATTACK.get() &&
                getCurrentTaskAction() != InitStands.RHCP_BLITZ_ATTACK.get() || (getCurrentTaskPhase().isPresent() && getCurrentTaskPhase().get() == StandEntityAction.Phase.RECOVERY);
    }

    @Override
    public void updatePosition() {
        if (canTravel()) {
            if (isInTheBlock() && !this.isBeingRetracted()) {
                switch (getRHCPDirection()) {
                    case 1:
                        setRot(0F, this.xRot);
                        break;
                    case 2:
                        setRot(90F, this.xRot);
                        break;
                    case 3:
                        setRot(180F, this.xRot);
                        break;
                    case 4:
                        setRot(270F, this.xRot);
                        break;
                }
                setDeltaMovement(0, 0, 0);
            }
            else {
                canTravel(false);
                if (!level.isClientSide()) {
                    this.setPose(Pose.STANDING);
                }
                if (!isManuallyControlled()) {
                    retractStand(false);
                }
                updateNoPhysics();
                setPreviousBlock(null);
            }
        }
        if (isChasing()) {
            if (!level.isClientSide() || isManuallyControlled()) {
                if (getTargetHit(false) != null && getTargetHit(false).isAlive()) {
                    LivingEntity entity = getTargetHit(false);
                    ActionTarget target = new ActionTarget(entity);
                    double speed = getAttributeValue(Attributes.MOVEMENT_SPEED);
                    if (speed > 0) {
                        Vector3d vecFromOwner = target.getTargetPos(true).subtract(this.position());
                        float cost = (float) target.getTargetPos(true).distanceTo(this.position()) * 10;
                        if (this.isTargetInReach(target) && (getCurrentTaskAction() == InitStands.RHCP_PUNCH.get() || getCurrentTaskAction() == InitStands.RHCP_BARRAGE.get() ||
                                getCurrentTaskAction() == InitStands.RHCP_HEAVY_PUNCH.get() || getCurrentTaskAction() == InitStands.RHCP_COMBO_PUNCH.get()) && this.getEnergy() > cost &&
                                isManuallyControlled()) {
                            this.setDeltaMovement(0, 0, 0);
                            this.moveTo(target.getTargetPos(true));
                        }
                        else if (vecFromOwner.length() > 2) {
                            Vector3d vec = vecFromOwner.normalize().scale(vecFromOwner.length() > 5 ? speed * 1.4 : speed * 0.75);
                            cost = (float) vec.length() * 3;
                            if (this.getEnergy() > cost) {
                                this.setDeltaMovement(vec);
                                this.consumeEnergy(cost, cost / 2, true);
                            }
                            else {
                                this.standCount = -1;
                            }
                        }
                        else {
                            this.setDeltaMovement(0, 0, 0);
                            this.moveTo(target.getTargetPos(true));
                        }
                    }
                }
            }
        }
        if (!canTravel() && !isChasing()) {
            super.updatePosition();
        }
    }


    @Override
    public StandRelativeOffset getDefaultOffsetFromUser() {
        return isArmsOnlyMode() ? offsetDefaultArmsOnly : offsetDefault;
    }

    @Override
    public boolean isCloseToUser() {
        LivingEntity user = getUser();
        Vector3d pos = this.position();
        return isManuallyControlled() || isRemotePositionFixed() ? super.isCloseToUser() :user != null && new Vector3d(pos.x, user.position().y + 0.2, pos.z).distanceToSqr(user.position()) < 4;
    }

    @Override
    public boolean isFollowingUser() {
        return super.isFollowingUser() && !canTravel() && !isChasing() && getCurrentTaskAction() != InitStands.RHCP_GETTING_INTO_THE_MECHANISM.get() &&
                getCurrentTaskAction() != InitStands.RHCP_ELECTRIC_DASH.get();
    }

    @Override
    protected boolean shouldHaveNoPhysics() {
        if (canTravel() || getCurrentTaskAction() == InitStands.RHCP_GETTING_INTO_THE_MECHANISM.get()) {
            return true;
        }
        return super.shouldHaveNoPhysics() && !isChasing();
    }

    private boolean prevTickInput = false;
    @Override
    public void moveStandManually(float strafe, float forward, boolean jumping, boolean sneaking) {
        if (canTravel()) {
            if (isManuallyControlled() && canMoveManually()) {
                strafe = getManualMovementLocks().strafe(strafe);
                forward = getManualMovementLocks().forward(forward);
                jumping = getManualMovementLocks().up(jumping);
                sneaking = getManualMovementLocks().down(sneaking);
                boolean input = jumping || sneaking || forward != 0 || strafe != 0;
                if (input) {
                    int standDirection = getRHCPDirection();
                    if (strafe != 0 && standCount == -1) {
                        switch (getRHCPDirection()) {
                            case 1:
                                standDirection = strafe < 0 ? 2 : 4;
                                break;
                            case 2:
                                standDirection = strafe < 0 ? 3 : 1;
                                break;
                            case 3:
                                standDirection = strafe < 0 ? 4 : 2;
                                break;
                            case 4:
                                standDirection = strafe < 0 ? 1 : 3;
                                break;
                        }
                        setDirection(standDirection);
                        standCount = 5;
                    }
                    if (!prevTickInput) {
                        setDeltaMovement(Vector3d.ZERO);
                    }
                    if (isConductorBlock(level, blockPosition())) {
                        BlockPos pos = blockPosition();
                        BlockState state;
                        Block block;
                        BlockPos nextPos = null;
                        if (forward != 0) {
                            state = level.getBlockState(pos);
                            block = state.getBlock();
                            boolean south;
                            boolean west;
                            boolean north;
                            boolean east;
                            int cardinalPoint = getCardinalPoint(block, state, false, false, false);
                            BlockPos southPos = new BlockPos(pos.getX(), pos.getY(), pos.getZ() + 1);
                            BlockPos southR = new BlockPos(pos.getX() - 1, pos.getY(), pos.getZ() + 1);
                            BlockPos southL = new BlockPos(pos.getX() + 1, pos.getY(), pos.getZ() + 1);
                            BlockPos westPos = new BlockPos(pos.getX() - 1, pos.getY(), pos.getZ());
                            BlockPos westR = new BlockPos(pos.getX() - 1, pos.getY(), pos.getZ() - 1);
                            BlockPos westL = new BlockPos(pos.getX() - 1, pos.getY(), pos.getZ() + 1);
                            BlockPos northPos = new BlockPos(pos.getX(), pos.getY(), pos.getZ() - 1);
                            BlockPos northR = new BlockPos(pos.getX() + 1, pos.getY(), pos.getZ() - 1);
                            BlockPos northL = new BlockPos(pos.getX() - 1, pos.getY(), pos.getZ() - 1);
                            BlockPos eastPos = new BlockPos(pos.getX() + 1, pos.getY(), pos.getZ());
                            BlockPos eastR = new BlockPos(pos.getX() + 1, pos.getY(), pos.getZ() + 1);
                            BlockPos eastL = new BlockPos(pos.getX() + 1, pos.getY(), pos.getZ() - 1);
                            BlockPos southPredi = new BlockPos(pos.getX(), pos.getY(), pos.getZ() + 2);
                            BlockPos westPredi = new BlockPos(pos.getX() - 2, pos.getY(), pos.getZ());
                            BlockPos northPredi = new BlockPos(pos.getX(), pos.getY(), pos.getZ() - 2);
                            BlockPos eastPredi = new BlockPos(pos.getX() + 2, pos.getY(), pos.getZ());
                            if (block instanceof RedstoneWireBlock) {
                                RedstoneWireBlock red = (RedstoneWireBlock) block;
                                cardinalPoint = getCardinalPoint(block, state, true, false, false);
                                south = state.getValue(red.SOUTH).isConnected() || (!level.isEmptyBlock(southPos) &&
                                        isConductorBlock(level, new BlockPos(pos.getX(), pos.getY() + 1, pos.getZ() + 1))) ||
                                        isConductorBlock(level, new BlockPos(pos.getX(), pos.getY() - 1, pos.getZ() + 1)) ||
                                        isConductorBlock(level, southR) || isConductorBlock(level, southL) ||
                                        (isConductorBlock(level, southPredi) && getCardinalPoint(level.getBlockState(southPredi).getBlock(),
                                                level.getBlockState(southPredi), true, false, false) == 1) ||
                                        (isConductorBlock(level, southPredi) && getCardinalPoint(level.getBlockState(southPredi).getBlock(),
                                                level.getBlockState(southPredi), true, false, true) == 3 && !level.isEmptyBlock(southPos));
                                west =  state.getValue(red.WEST).isConnected() || (!level.isEmptyBlock(westPos) &&
                                        isConductorBlock(level, new BlockPos(pos.getX() - 1, pos.getY() + 1, pos.getZ()))) ||
                                        isConductorBlock(level, new BlockPos(pos.getX() - 1, pos.getY() - 1, pos.getZ())) ||
                                        isConductorBlock(level, westR) || isConductorBlock(level, westL) ||
                                        (isConductorBlock(level, westPredi) && getCardinalPoint(level.getBlockState(westPredi).getBlock(),
                                                level.getBlockState(westPredi), true, false, false) == 2) ||
                                        (isConductorBlock(level, westPredi) && getCardinalPoint(level.getBlockState(westPredi).getBlock(),
                                                level.getBlockState(westPredi), true, false, true) == 4 && !level.isEmptyBlock(westPos));
                                north = state.getValue(red.NORTH).isConnected() || (!level.isEmptyBlock(northPos) &&
                                        isConductorBlock(level, new BlockPos(pos.getX(), pos.getY() + 1, pos.getZ() - 1))) ||
                                        isConductorBlock(level, new BlockPos(pos.getX(), pos.getY() - 1, pos.getZ() - 1)) ||
                                        isConductorBlock(level, northR) || isConductorBlock(level, northL) ||
                                        (isConductorBlock(level, northPredi) && getCardinalPoint(level.getBlockState(northPredi).getBlock(),
                                                level.getBlockState(northPredi), true, false, false) == 3) ||
                                        (isConductorBlock(level, northPredi) && getCardinalPoint(level.getBlockState(northPredi).getBlock(),
                                                level.getBlockState(northPredi), true, false, true) == 1 && !level.isEmptyBlock(northPos));
                                east = state.getValue(red.EAST).isConnected() || (!level.isEmptyBlock(eastPos) &&
                                        isConductorBlock(level, new BlockPos(pos.getX() + 1, pos.getY() + 1, pos.getZ()))) ||
                                        isConductorBlock(level, new BlockPos(pos.getX() + 1, pos.getY() - 1, pos.getZ())) ||
                                        isConductorBlock(level, eastR) || isConductorBlock(level, eastL) ||
                                        (isConductorBlock(level, eastPredi) && getCardinalPoint(level.getBlockState(eastPredi).getBlock(),
                                                level.getBlockState(eastPredi), true, false, false) == 4) ||
                                        (isConductorBlock(level, eastPredi) && getCardinalPoint(level.getBlockState(eastPredi).getBlock(),
                                                level.getBlockState(eastPredi), true, false, true) == 2 && !level.isEmptyBlock(eastPos));
                            }
                            else {
                                south = isConductorBlock(level, southPos) || cardinalPoint == 3 || (!level.isEmptyBlock(southPos) &&
                                        isConductorBlock(level, new BlockPos(pos.getX(), pos.getY() + 1, pos.getZ() + 1))) ||
                                        isConductorBlock(level, new BlockPos(pos.getX(), pos.getY() - 1, pos.getZ() + 1)) ||
                                        (isConductorBlock(level, southR) && diodeCaseR(standDirection, forward, cardinalPoint, southR)) ||
                                        (isConductorBlock(level, southL) && diodeCaseL(standDirection, forward, cardinalPoint, southL)) ||
                                        (isConductorBlock(level, southPredi) && getCardinalPoint(level.getBlockState(southPredi).getBlock(),
                                                level.getBlockState(southPredi), true, false, false) == 1) ||
                                        (isConductorBlock(level, southPredi) && getCardinalPoint(level.getBlockState(southPredi).getBlock(),
                                                level.getBlockState(southPredi), true, false, true) == 3 && !level.isEmptyBlock(southPos));
                                west = isConductorBlock(level, westPos) || cardinalPoint == 4 || (!level.isEmptyBlock(westPos) &&
                                        isConductorBlock(level, new BlockPos(pos.getX() - 1, pos.getY() + 1, pos.getZ()))) ||
                                        isConductorBlock(level, new BlockPos(pos.getX() - 1, pos.getY() - 1, pos.getZ())) ||
                                        (isConductorBlock(level, westR) && diodeCaseR(standDirection, forward, cardinalPoint, westR)) ||
                                        (isConductorBlock(level, westL) && diodeCaseL(standDirection, forward, cardinalPoint, westL)) ||
                                        (isConductorBlock(level, westPredi) && getCardinalPoint(level.getBlockState(westPredi).getBlock(),
                                                level.getBlockState(westPredi), true, false, false) == 2) ||
                                        (isConductorBlock(level, westPredi) && getCardinalPoint(level.getBlockState(westPredi).getBlock(),
                                                level.getBlockState(westPredi), true, false, true) == 4 && !level.isEmptyBlock(westPos));
                                north = isConductorBlock(level, northPos) || cardinalPoint == 1 || (!level.isEmptyBlock(northPos) &&
                                        isConductorBlock(level, new BlockPos(pos.getX(), pos.getY() + 1, pos.getZ() - 1))) ||
                                        isConductorBlock(level, new BlockPos(pos.getX(), pos.getY() - 1, pos.getZ() - 1)) ||
                                        (isConductorBlock(level, northR) && diodeCaseR(standDirection, forward, cardinalPoint, northR)) ||
                                        (isConductorBlock(level, northL) && diodeCaseL(standDirection, forward, cardinalPoint, northL)) ||
                                        (isConductorBlock(level, northPredi) && getCardinalPoint(level.getBlockState(northPredi).getBlock(),
                                                level.getBlockState(northPredi), true, false, false) == 3) ||
                                        (isConductorBlock(level, northPredi) && getCardinalPoint(level.getBlockState(northPredi).getBlock(),
                                                level.getBlockState(northPredi), true, false, true) == 1 && !level.isEmptyBlock(northPos));
                                east = isConductorBlock(level, eastPos) || cardinalPoint == 2 || (!level.isEmptyBlock(eastPos) &&
                                        isConductorBlock(level, new BlockPos(pos.getX() + 1, pos.getY() + 1, pos.getZ()))) ||
                                        isConductorBlock(level, new BlockPos(pos.getX() + 1, pos.getY() - 1, pos.getZ())) ||
                                        (isConductorBlock(level, eastR) && diodeCaseR(standDirection, forward, cardinalPoint, eastR)) ||
                                        (isConductorBlock(level, eastL) && diodeCaseL(standDirection, forward, cardinalPoint, eastL)) ||
                                        (isConductorBlock(level, eastPredi) && getCardinalPoint(level.getBlockState(eastPredi).getBlock(),
                                                level.getBlockState(eastPredi), true, false, false) == 4) ||
                                        (isConductorBlock(level, eastPredi) && getCardinalPoint(level.getBlockState(eastPredi).getBlock(),
                                                level.getBlockState(eastPredi), true, false, true) == 2 && !level.isEmptyBlock(eastPos));
                            }
                            south = (standDirection == 2 ? forward > 0 ? !west : !east : standDirection == 4 ? forward > 0 ? !east : !west : true) && south;
                            west = (standDirection == 1 ? forward > 0 ? !south : !north : standDirection == 3 ? forward > 0 ? !north : !south : true) && west;
                            north = (standDirection == 2 ? forward > 0 ? !west : !east : standDirection == 4 ? forward > 0 ? !east : !west : true) && north;
                            east = (standDirection == 1 ? forward > 0 ? !south : !north : standDirection == 3 ? forward > 0 ? !north : !south : true) && east;
                            switch (getRHCPDirection()) {
                                case 1:
                                    if (south || north) {
                                        nextPos = smartMove(pos, nextPos, forward, jumping, south, north, west, east, cardinalPoint, true);
                                        if ((nextPos == null || !isConductorBlock(level, nextPos)) && (west || east)) {
                                            nextPos = smartMove(pos, nextPos, forward, jumping, south, north, west, east, cardinalPoint, false);
                                            setDirection(west && east ? getRHCPDirection() : forward > 0 ? west ? 2 : 4 : west ? 4 : 2);
                                        }
                                    }
                                    break;
                                case 2:
                                    if (west || east) {
                                        nextPos = smartMove(pos, nextPos, forward, jumping, west, east, north, south, cardinalPoint, true);
                                        if ((nextPos == null || !isConductorBlock(level, nextPos)) && (south || north)) {
                                            nextPos = smartMove(pos, nextPos, forward, jumping, west, east, north, south, cardinalPoint, false);
                                            setDirection(south && north ? getRHCPDirection() : forward > 0 ? north ? 3 : 1 : north ? 1 : 3);
                                        }
                                    }
                                    break;
                                case 3:
                                    if (south || north) {
                                        nextPos = smartMove(pos, nextPos, forward, jumping, north, south, east, west, cardinalPoint, true);
                                        if ((nextPos == null || !isConductorBlock(level, nextPos)) && (west || east)) {
                                            nextPos = smartMove(pos, nextPos, forward, jumping, north, south, east, west, cardinalPoint, false);
                                            setDirection(west && east ? getRHCPDirection() : forward > 0 ? east ? 4 : 2 : east ? 2 : 4);
                                        }
                                    }
                                    break;
                                case 4:
                                    if (west || east) {
                                        nextPos = smartMove(pos, nextPos, forward, jumping, east, west, south, north, cardinalPoint, true);
                                        if ((nextPos == null || !isConductorBlock(level, nextPos)) && (south || north)) {
                                            nextPos = smartMove(pos, nextPos, forward, jumping, east, west, south, north, cardinalPoint, false);
                                            setDirection(south && north ? getRHCPDirection() : forward > 0 ? south ? 1 : 3 : south ? 3 : 1);
                                        }
                                    }
                                    break;
                            }
                            if (nextPos != null && !level.isEmptyBlock(nextPos) && isConductorBlock(level, nextPos)) {
                                Vector3d vec = new Vector3d(nextPos.getX() + 0.5, nextPos.getY() + 0.01, nextPos.getZ() + 0.5);
                                if (blockPosition() != nextPos) {
                                    setPreviousBlock(blockPosition());
                                    if (!level.isClientSide()) {
                                        setPreviousBlock(blockPosition());
                                    }
                                }
                                moveTo(vec.x(), vec.y(), vec.z());
                                if (!level.isClientSide()) {
                                    PacketManager.sendToClientsTracking(new TrDirectEntityPosPacket(getId(), vec), this);
                                }
                            }
                        }
                        else if (jumping) {
                            state = level.getBlockState(pos);
                            block = state.getBlock();
                            nextPos = new BlockPos(pos.getX(), pos.getY() + 1, pos.getZ());
                            BlockState nextState = level.getBlockState(nextPos);
                            Block nextBlock = nextState.getBlock();
                            BlockPos topPos = new BlockPos(nextPos.getX(), nextPos.getY() + 1, nextPos.getZ());
                            BlockState topState = level.getBlockState(topPos);
                            Block topBlock = topState.getBlock();
                            if (isConductorBlock(level, nextPos)) {
                                Vector3d vec = new Vector3d(nextPos.getX() + 0.5, nextPos.getY() + 0.01, nextPos.getZ() + 0.5);
                                if (blockPosition() != nextPos) {
                                    setPreviousBlock(blockPosition());
                                    if (!level.isClientSide()) {
                                        setPreviousBlock(blockPosition());
                                    }
                                }
                                moveTo(vec.x(), vec.y(), vec.z());
                                if (!level.isClientSide()) {
                                    PacketManager.sendToClientsTracking(new TrDirectEntityPosPacket(getId(), vec), this);
                                }
                            }
                            else if (!level.isEmptyBlock(nextPos) && ((block instanceof AbstractButtonBlock &&
                                    ((AttachFace) state.getValue(((AbstractButtonBlock) block).FACE)) == AttachFace.CEILING) ||
                                    (block instanceof LeverBlock && ((AttachFace) state.getValue(((LeverBlock) block).FACE)) == AttachFace.CEILING) ||
                                    block instanceof RedstoneTorchBlock || (topBlock instanceof AbstractButtonBlock &&
                                    ((AttachFace) topState.getValue(((AbstractButtonBlock) topBlock).FACE)) == AttachFace.FLOOR) ||
                                    (topBlock instanceof LeverBlock && ((AttachFace) topState.getValue(((LeverBlock) topBlock).FACE)) == AttachFace.FLOOR) ||
                                    topBlock instanceof AbstractPressurePlateBlock) &&
                                    nextBlock.getShape(nextState, level, nextPos, ISelectionContext.empty()) == VoxelShapes.block()) {
                                if (!level.isEmptyBlock(topPos) && isConductorBlock(level, topPos) && !(topBlock instanceof RedstoneDiodeBlock)) {
                                    Vector3d vec = new Vector3d(topPos.getX() + 0.5, topPos.getY() + 0.01, topPos.getZ() + 0.5);
                                    if (blockPosition() != nextPos) {
                                        setPreviousBlock(blockPosition());
                                        if (!level.isClientSide()) {
                                            setPreviousBlock(blockPosition());
                                        }
                                    }
                                    moveTo(vec.x(), vec.y(), vec.z());
                                    if (!level.isClientSide()) {
                                        PacketManager.sendToClientsTracking(new TrDirectEntityPosPacket(getId(), vec), this);
                                    }
                                }
                            }
                        }
                        else if (sneaking) {
                            state = level.getBlockState(pos);
                            block = state.getBlock();
                            nextPos = new BlockPos(pos.getX(), pos.getY() - 1, pos.getZ());
                            BlockState nextState = level.getBlockState(nextPos);
                            Block nextBlock = nextState.getBlock();
                            BlockPos downPos = new BlockPos(nextPos.getX(), nextPos.getY() - 1, nextPos.getZ());
                            BlockState downState = level.getBlockState(downPos);
                            Block downBlock = downState.getBlock();
                            if (isConductorBlock(level, nextPos)) {
                                Vector3d vec = new Vector3d(nextPos.getX() + 0.5, nextPos.getY() + 0.01, nextPos.getZ() + 0.5);
                                if (blockPosition() != nextPos) {
                                    setPreviousBlock(blockPosition());
                                    if (!level.isClientSide()) {
                                        setPreviousBlock(blockPosition());
                                    }
                                }
                                moveTo(vec.x(), vec.y(), vec.z());
                                if (!level.isClientSide()) {
                                    PacketManager.sendToClientsTracking(new TrDirectEntityPosPacket(getId(), vec), this);
                                }
                            }
                            else if (!level.isEmptyBlock(nextPos) && (((block instanceof AbstractButtonBlock &&
                                    ((AttachFace) state.getValue(((AbstractButtonBlock) block).FACE)) == AttachFace.FLOOR) || (block instanceof LeverBlock &&
                                    ((AttachFace) state.getValue(((LeverBlock) block).FACE)) == AttachFace.FLOOR) || block instanceof AbstractPressurePlateBlock) ||
                                    ((downBlock instanceof AbstractButtonBlock && ((AttachFace) downState.getValue(((AbstractButtonBlock) downBlock).FACE)) ==
                                            AttachFace.CEILING) || (downBlock instanceof LeverBlock && ((AttachFace) downState.getValue(((LeverBlock) downBlock).FACE)) ==
                                            AttachFace.CEILING) || (downBlock instanceof RedstoneTorchBlock && !(block instanceof RedstoneWallTorchBlock)))) &&
                                    nextBlock.getShape(nextState, level, nextPos, ISelectionContext.empty()) == VoxelShapes.block()) {
                                if (!level.isEmptyBlock(downPos) && isConductorBlock(level, downPos) && !(downBlock instanceof RedstoneDiodeBlock)) {
                                    Vector3d vec = new Vector3d(downPos.getX() + 0.5, downPos.getY() + 0.01, downPos.getZ() + 0.5);
                                    if (blockPosition() != nextPos) {
                                        setPreviousBlock(blockPosition());
                                        if (!level.isClientSide()) {
                                            setPreviousBlock(blockPosition());
                                        }
                                    }
                                    moveTo(vec.x(), vec.y(), vec.z());
                                    if (!level.isClientSide()) {
                                        PacketManager.sendToClientsTracking(new TrDirectEntityPosPacket(getId(), vec), this);
                                    }
                                }
                            }
                        }
                    }
                }
                else if (prevTickInput) {
                    setDeltaMovement(Vector3d.ZERO);
                }
                prevTickInput = input;
            }
        }
        else if (isChasing()) {
            strafe = getManualMovementLocks().strafe(strafe);
            forward = getManualMovementLocks().forward(forward);
            jumping = getManualMovementLocks().up(jumping);
            if (jumping || forward != 0 || strafe != 0) {
                setTargetHit(-1, false);
                chase(false);
                if (getAttackAlt() && getCurrentTaskAction() != InitStands.RHCP_HEAVY_PUNCH.get()) {
                    setAttackAlt(false);
                }
            }
        }
        else if (!this.isNoGravity()) {
            if (isManuallyControlled() && canMoveManually()) {
                strafe = getManualMovementLocks().strafe(strafe);
                forward = getManualMovementLocks().forward(forward);
                jumping = getManualMovementLocks().up(jumping);
                sneaking = getManualMovementLocks().down(sneaking);
                boolean input = jumping || sneaking || forward != 0 || strafe != 0;
                this.jumping = jumping;
                double motionY = this.getDeltaMovement().y;
                if (input) {
                    double speed = getAttributeValue(Attributes.MOVEMENT_SPEED);
                    if (sneaking) {
                        speed /= 2;
                    }
                    if (!prevTickInput) {
                        setDeltaMovement(0, motionY, 0);
                    }
                    else {
                        Vector3d motion = getAbsoluteMotion(new Vector3d((double)strafe, motionY , (double)forward), speed, this.yRot)
                                .scale(getUserWalkSpeed() * manualMovementSpeed);
                        setDeltaMovement(motion);
                        if (!motion.equals(new Vector3d(0, motionY, 0))) {
                            consumeEnergy(0.1F, 0.05F, true);
                        }
                    }
                }
                else if (prevTickInput) {
                    setDeltaMovement(0, motionY, 0);
                }
                prevTickInput = input;
            }
        }
        else {
            super.moveStandManually(strafe, forward, jumping, sneaking);
            if (!this.getDeltaMovement().equals(new Vector3d(0, 0, 0))) {
                if (!(CollisionUtil.collide(this, new Vector3d(0, -1, 0)).y > -1 &&
                        this.isOnGround())) {
                    consumeEnergy(0.25F, 0.125F, true);
                }
            }
        }
    }

    private boolean diodeCaseR(int direction, float forward, int buttonOrLever, BlockPos R) {
        int diodeR = getDiodeValue(R);
        return diodeR != 0 && diodeR < 5 ? (direction == 1 && buttonOrLever == 2 && (forward > 0 ? diodeR == 1 : diodeR == 3)) || (direction == 2 &&
                buttonOrLever == 3 && (forward > 0 ? diodeR == 2 : diodeR == 4)) || (direction == 3 && buttonOrLever == 4 && (forward > 0 ? diodeR == 3 : diodeR == 1)) ||
                (direction == 4 && buttonOrLever == 1 && (forward > 0 ? diodeR == 4 : diodeR == 2)) : true;
    }

    private boolean diodeCaseL(int direction, float forward, int buttonOrLever, BlockPos L) {
        int diodeL = getDiodeValue(L);
        return diodeL != 0 && diodeL < 5 ? (direction == 1 && buttonOrLever == 4 && (forward > 0 ? diodeL == 1 : diodeL == 3)) || (direction == 2 &&
                buttonOrLever == 1 && (forward > 0 ? diodeL == 2 : diodeL == 4)) || (direction == 3 && buttonOrLever == 2 && (forward > 0 ? diodeL == 3 : diodeL == 1)) ||
                (direction == 4 && buttonOrLever == 3 && (forward > 0 ? diodeL == 4 : diodeL == 2)) : true;
    }

    private BlockPos smartMove(BlockPos currentPos, BlockPos nextPos, float forward, boolean jumping, boolean front, boolean back, boolean right, boolean left, int buttonOrLever, boolean thereIsAWay) {
        BlockPos topPos = new BlockPos(currentPos.getX(), currentPos.getY() + 1, currentPos.getZ());
        BlockPos nextPosAgain;
        boolean direction = getRHCPDirection() == 1 || getRHCPDirection() == 4;
        boolean directionX = getRHCPDirection() == 2 || getRHCPDirection() == 4;
        boolean canGoUp = level.isEmptyBlock(topPos) || !fullBlock(topPos);
        boolean canGoDown;
        if (thereIsAWay) {
            nextPos = forward > 0 && front ? new BlockPos(currentPos.getX() + (directionX ? direction ? 1 : -1 : 0), currentPos.getY(), currentPos.getZ() + (directionX ? 0 : direction ? 1 : -1)) :
                    forward < 0 && back ? new BlockPos(currentPos.getX() + (directionX ? direction ? -1 : 1 : 0), currentPos.getY(), currentPos.getZ() + (directionX ? 0 : direction ? -1 : 1)) : null;
            canGoDown = nextPos != null && (level.isEmptyBlock(nextPos) || !fullBlock(nextPos));
            if (nextPos != null && !isConductorBlock(level, nextPos)) {
                BlockPos nextPosVariant = forward > 0 ? new BlockPos(currentPos.getX() + (directionX ? direction ? 2 : -2 : 0), currentPos.getY(), currentPos.getZ() + (directionX ? 0 : direction ? 2 : -2))
                        : new BlockPos(currentPos.getX() + (directionX ? direction ? -2 : 2 : 0), currentPos.getY(), currentPos.getZ() + (directionX ? 0 : direction ? -2 : 2));
                int cardinalPoint = getCardinalPoint(level.getBlockState(nextPosVariant).getBlock(), level.getBlockState(nextPosVariant), false,buttonOrLever != 0, false);
                int torch = level.getBlockState(currentPos).getBlock() instanceof RedstoneWallTorchBlock ? getCardinalPoint(level.getBlockState(currentPos).getBlock(), level.getBlockState(currentPos), true, true, false) :
                        level.getBlockState(nextPosVariant).getBlock() instanceof RedstoneWallTorchBlock ? getCardinalPoint(level.getBlockState(nextPosVariant).getBlock(), level.getBlockState(nextPosVariant), false, true, false) : 0;
                int diode = level.getBlockState(nextPosVariant).getBlock() instanceof RedstoneDiodeBlock ? getDiodeValue(nextPosVariant) : 0;
                boolean torchRot = (cardinalPoint == 1 && buttonOrLever == 3) || (cardinalPoint == 2 && buttonOrLever == 4) || (cardinalPoint == 3 && buttonOrLever == 1) || (cardinalPoint == 4 && buttonOrLever == 2) || (torch == 1 && cardinalPoint == 3) ||
                        (torch == 2 && cardinalPoint == 4) || (torch == 3 && cardinalPoint == 1) || (torch == 4 && cardinalPoint == 2) || torch == 0;
                boolean diodeRot = (getRHCPDirection() == buttonOrLever && diode == buttonOrLever) || (getRHCPDirection() == 1 && buttonOrLever == 3 && diode == 3) || (getRHCPDirection() == 2 && buttonOrLever == 4 && diode == 4) || (getRHCPDirection() == 3 && buttonOrLever == 1 && diode == 1) ||
                        (getRHCPDirection() == 4 && buttonOrLever == 2 && diode == 2) || (getRHCPDirection() == 1 && buttonOrLever == 1 && diode == 3) || (getRHCPDirection() == 2 && buttonOrLever == 2 && diode == 4) || (getRHCPDirection() == 3 && buttonOrLever == 3 && diode == 1) ||
                        (getRHCPDirection() == 4 && buttonOrLever == 4 && diode == 2);
                boolean canCross = diode != 0 && diode < 5 && cardinalPoint != 0 && torch < 1 ? diodeRot : (forward > 0 ? torchRot && (getRHCPDirection() == cardinalPoint || (getRHCPDirection() == 1 && buttonOrLever == 3) || (getRHCPDirection() == 2 && buttonOrLever == 4) ||
                        (getRHCPDirection() == 3 && buttonOrLever == 1) || (getRHCPDirection() == 4 && buttonOrLever == 2)) : torchRot && ((getRHCPDirection() == 1 && cardinalPoint == 3) || (getRHCPDirection() == 2 && cardinalPoint == 4) || (getRHCPDirection() == 3 && cardinalPoint == 1) ||
                        (getRHCPDirection() == 4 && cardinalPoint == 2) || getRHCPDirection() == buttonOrLever)) && buttonOrLever < 5 && cardinalPoint < 5;

                BlockPos rightPredi = new BlockPos(nextPos.getX() + (directionX ? 0 : direction ? -1 : 1), nextPos.getY(), nextPos.getZ() + (directionX ? direction ? 1 : -1 : 0));
                int cardinalPointR = getCardinalPoint(level.getBlockState(rightPredi).getBlock(), level.getBlockState(rightPredi), false,buttonOrLever != 0, false);
                int diodeR = getDiodeValue(rightPredi);
                BlockPos leftPredi = new BlockPos(nextPos.getX() + (directionX ? 0 : direction ? 1 : -1), nextPos.getY(), nextPos.getZ() + (directionX ? direction ? -1 : 1 : 0));
                int cardinalPointL = getCardinalPoint(level.getBlockState(leftPredi).getBlock(), level.getBlockState(leftPredi), false,buttonOrLever != 0, false);
                int diodeL = getDiodeValue(leftPredi);
                BlockPos nextPosAlt = buttonOrLever != 0 ? forward > 0 ? new BlockPos(nextPos.getX() + (directionX ? 0 : buttonOrLever == 2 ? 1 : buttonOrLever == 4 ? -1 : 0), nextPos.getY(), nextPos.getZ() + (directionX ? buttonOrLever == 1 ? -1 :
                        buttonOrLever == 3 ? 1 : 0 : 0)) : new BlockPos(nextPos.getX() + (directionX ? 0 : buttonOrLever == 2 ? 1 : buttonOrLever == 4 ? -1 : 0), nextPos.getY(), nextPos.getZ() + (directionX ? buttonOrLever == 1 ? -1 :
                        buttonOrLever == 3 ? 1 : 0 : 0)) : (cardinalPointR == 1 && cardinalPointL == 3) || (cardinalPointR == 3 && cardinalPointL == 1) || (cardinalPointR == 2 && cardinalPointL == 4) || (cardinalPointR == 4 && cardinalPointL == 2) ? nextPos :
                        isConductorBlock(level, rightPredi) && ((getRHCPDirection() == 1 && cardinalPointR == 2 && ((forward > 0 ? torch == 3 : torch == 1) || torch == 0)) || (getRHCPDirection() == 2 && cardinalPointR == 3 && ((forward > 0 ? torch == 4 : torch == 2) || torch == 0)) ||
                                (getRHCPDirection() == 3 && cardinalPointR == 4 && ((forward > 0 ? torch == 1 : torch == 3) || torch == 0)) || (getRHCPDirection() == 4 && cardinalPointR == 1 && ((forward > 0 ? torch == 2 : torch == 4) || torch == 0)) || (forward > 0 ? getRHCPDirection() == cardinalPointR :
                                (getRHCPDirection() == 1 && cardinalPointR == 3) || (getRHCPDirection() == 2 && cardinalPointR == 4) || (getRHCPDirection() == 3 && cardinalPointR == 1) || (getRHCPDirection() == 4 && cardinalPointR == 2))) ? rightPredi : isConductorBlock(level, leftPredi) ? leftPredi : nextPos;

                boolean a = diodeR != 0 && diodeR < 5 ? (getRHCPDirection() == 1 && buttonOrLever == 2 && (forward > 0 ? diodeR == 1 : diodeR == 3)) || (getRHCPDirection() == 2 && buttonOrLever == 3 && (forward > 0 ? diodeR == 2 : diodeR == 4)) || (getRHCPDirection() == 3 && buttonOrLever == 4 &&
                        (forward > 0 ? diodeR == 3 : diodeR == 1)) || (getRHCPDirection() == 4 && buttonOrLever == 2 && (forward > 0 ? diodeR == 4 : diodeR == 2)) : (forward > 0 ? getRHCPDirection() == cardinalPointR :
                        (getRHCPDirection() == 1 && cardinalPointR == 3) || (getRHCPDirection() == 2 && cardinalPointR == 4) || (getRHCPDirection() == 3 && cardinalPointR == 1) || (getRHCPDirection() == 4 && cardinalPointR == 2));

                boolean checkAlt = forward > 0 ? (getRHCPDirection() == 1 && (cardinalPointL == 1 || cardinalPointR == 1) && !(cardinalPointL == 1 && cardinalPointR == 1)) || (getRHCPDirection() == 2 && (cardinalPointL == 2 || cardinalPointR == 2) && !(cardinalPointL == 2 &&
                        cardinalPointR == 2)) || (getRHCPDirection() == 3 && (cardinalPointL == 3 || cardinalPointR == 3) && !(cardinalPointL == 3 && cardinalPointR == 3)) || (getRHCPDirection() == 4 && (cardinalPointL == 4 || cardinalPointR == 4) && !(cardinalPointL == 4 && cardinalPointR == 4)) :
                        (getRHCPDirection() == 1 && (cardinalPointL == 3 || cardinalPointR == 3) && !(cardinalPointL == 3 && cardinalPointR == 3)) || (getRHCPDirection() == 2 && (cardinalPointL == 4 || cardinalPointR == 4) && !(cardinalPointL == 4 && cardinalPointR == 4)) ||
                                (getRHCPDirection() == 3 && (cardinalPointL == 1 || cardinalPointR == 1) && !(cardinalPointL == 1 && cardinalPointR == 1)) || (getRHCPDirection() == 4 && (cardinalPointL == 2 || cardinalPointR == 2) && !(cardinalPointL == 2 && cardinalPointR == 2));

                boolean checkBoL = forward > 0 ? (getRHCPDirection() == 1 && ((buttonOrLever == 2 && (diodeR == 1 || diodeL == 3 || cardinalPointL == 1 || cardinalPointL == 0)) || (buttonOrLever == 4 && (diodeR == 3 || diodeL == 1 || cardinalPointR == 1 || cardinalPointR == 0)))) || (getRHCPDirection() == 2 &&
                        ((buttonOrLever == 1 && (diodeR == 4 || diodeL == 2 || cardinalPointR == 2 || cardinalPointR == 0)) || (buttonOrLever == 3 && (diodeR == 2 || diodeL == 4 || cardinalPointL == 2 || cardinalPointL == 0)))) || (getRHCPDirection() == 3 && ((buttonOrLever == 2 && (diodeR == 1 || diodeL == 3 ||
                        cardinalPointR == 3 || cardinalPointR == 0)) || (buttonOrLever == 4 && (diodeR == 3 || diodeL == 1 || cardinalPointL == 3 || cardinalPointL == 0)))) || (getRHCPDirection() == 4 && ((buttonOrLever == 1 && (diodeR == 4 || diodeL == 2 || cardinalPointL == 4 || cardinalPointL == 0)) ||
                        (buttonOrLever == 3 && (diodeR == 2 || diodeL == 4 || cardinalPointR == 4 || cardinalPointR == 0)))) : (getRHCPDirection() == 1 && ((buttonOrLever == 2 && (diodeR == 3 || diodeL == 1 || cardinalPointL == 3 || cardinalPointL == 0)) || (buttonOrLever == 4 && (diodeR == 1 || diodeL == 3 ||
                        cardinalPointR == 3 || cardinalPointR == 0)))) || (getRHCPDirection() == 2 && ((buttonOrLever == 1 && (diodeR == 2 || diodeL == 4 || cardinalPointR == 4 || cardinalPointR == 0)) || (buttonOrLever == 3 && (diodeR == 4 || diodeL == 2 || cardinalPointL == 4 || cardinalPointL == 0)))) ||
                        (getRHCPDirection() == 3 && ((buttonOrLever == 2 && (diodeR == 3 || diodeL == 1 || cardinalPointR == 1 || cardinalPointR == 0)) || (buttonOrLever == 4 && (diodeR == 1 || diodeL == 3 || cardinalPointL == 1 || cardinalPointL == 0)))) || (getRHCPDirection() == 4 && ((buttonOrLever == 1 &&
                        (diodeR == 2 || diodeL == 4 || cardinalPointL == 2 || cardinalPointL == 0)) || (buttonOrLever == 3 && (diodeR == 4 || diodeL == 2 || cardinalPointR == 2 || cardinalPointR == 0))));

                boolean checkDiode = (getRHCPDirection() == 1 && ((buttonOrLever == 2 && diodeL == 3) || (buttonOrLever == 4 && diodeR == 3))) || (getRHCPDirection() == 2 && ((buttonOrLever == 1 && diodeR == 4) || (buttonOrLever == 3 && diodeL == 4))) ||
                        (getRHCPDirection() == 3 && ((buttonOrLever == 4 && diodeL == 1) || (buttonOrLever == 2 && diodeR == 1))) || (getRHCPDirection() == 4 && ((buttonOrLever == 1 && diodeL == 2) || (buttonOrLever == 3 && diodeR == 2)));

                boolean altRoute = buttonOrLever != 0 ? checkBoL && (((getRHCPDirection() == 1 || getRHCPDirection() == 3) && (buttonOrLever == 2 || buttonOrLever == 4)) || ((getRHCPDirection() == 2 || getRHCPDirection() == 4) && (buttonOrLever == 1 || buttonOrLever == 3))) :
                        ((forward > 0 ? ((cardinalPointR == 1 && torch == 2) || (cardinalPointL == 1 && torch == 4)) || ((cardinalPointL == 2 && torch == 1) || (cardinalPointR == 2 && torch == 3)) || ((cardinalPointL == 3 && torch == 2) || (cardinalPointR == 3 && torch == 4)) ||
                                ((cardinalPointR == 4 && torch == 1) || (cardinalPointL == 4 && torch == 3)) : ((cardinalPointL == 1 && torch == 2) || (cardinalPointR == 1 && torch == 4)) || ((cardinalPointR == 2 && torch == 1) || (cardinalPointL == 2 && torch == 3)) ||
                                ((cardinalPointR == 3 && torch == 2) || (cardinalPointL == 3 && torch == 4)) || ((cardinalPointL == 4 && torch == 1) || (cardinalPointR == 4 && torch == 3))) || torch == 0) && (checkAlt || (getRHCPDirection() == 1 && cardinalPointR == 2) ||
                                (getRHCPDirection() == 2 && cardinalPointR == 3) || (getRHCPDirection() == 3 && cardinalPointR == 4) || (getRHCPDirection() == 4 && cardinalPointR == 1) || (getRHCPDirection() == 1 && cardinalPointL == 4) ||(getRHCPDirection() == 4 && cardinalPointL == 3) ||
                                (getRHCPDirection() == 3 && cardinalPointL == 2) || (getRHCPDirection() == 2 && cardinalPointL == 1));

                nextPosAgain = new BlockPos(nextPos.getX(), nextPos.getY() - 1, nextPos.getZ());
                nextPosAgain = new BlockPos(nextPos.getX(), nextPos.getY() + (canGoDown || canGoUp ? (canGoUp && !canGoDown) || (jumping && canGoUp) || (!isConductorBlock(level, nextPosAgain) && canGoUp) ? 1 : -1 : 0), nextPos.getZ());
                nextPos = right && left ? null : right ? new BlockPos(currentPos.getX() + (directionX ? 0 : direction ? -1 : 1), currentPos.getY(), currentPos.getZ() + (directionX ? direction ? 1 : -1 : 0)) :
                        new BlockPos(currentPos.getX() + (directionX ? 0 : direction ? 1 : -1), currentPos.getY(), currentPos.getZ() + (directionX ? direction ? -1 : 1 : 0));
                nextPos = isConductorBlock(level, nextPosAgain) && (isConductorBlock(level, nextPosVariant) && canCross) ? jumping ? nextPosAgain : nextPosVariant : isConductorBlock(level, nextPosAgain) ? nextPosAgain :
                        isConductorBlock(level, nextPosVariant) && canCross ? nextPosVariant : altRoute ? nextPosAlt : nextPos;
            }
        }
        else {
            nextPos = right && left ? null : right ? new BlockPos(currentPos.getX() + (directionX ? 0 : direction ? -1 : 1), currentPos.getY(), currentPos.getZ() + (directionX ? direction ? 1 : -1 : 0)) :
                    new BlockPos(currentPos.getX() + (directionX ? 0 : direction ? 1 : -1), currentPos.getY(), currentPos.getZ() + (directionX ? direction ? -1 : 1 : 0));
            canGoDown = nextPos != null && (level.isEmptyBlock(nextPos) || !fullBlock(nextPos));
            if (nextPos != null && !isConductorBlock(level, nextPos)) {
                BlockPos nextPosVariant = right ? new BlockPos(currentPos.getX() + (directionX ? 0 : direction ? -2 : 2), currentPos.getY(), currentPos.getZ() + (directionX ? direction ? 2 : -2 : 0)) :
                        new BlockPos(currentPos.getX() + (directionX ? 0 : direction ? 2 : -2), currentPos.getY(), currentPos.getZ() + (directionX ? direction ? -2 : 2 : 0));
                int cardinalPoint = getCardinalPoint(level.getBlockState(nextPosVariant).getBlock(), level.getBlockState(nextPosVariant), true, false, false);
                boolean canCross = right ? (getRHCPDirection() == 1 && cardinalPoint == 2) || (getRHCPDirection() == 2 && cardinalPoint == 3) || (getRHCPDirection() == 3 && cardinalPoint == 4) || (getRHCPDirection() == 4 && cardinalPoint == 1) :
                        (getRHCPDirection() == 1 && cardinalPoint == 4) || (getRHCPDirection() == 4 && cardinalPoint == 3) || (getRHCPDirection() == 3 && cardinalPoint == 2) || (getRHCPDirection() == 2 && cardinalPoint == 1);
                nextPosAgain = new BlockPos(nextPos.getX(), nextPos.getY() - 1, nextPos.getZ());
                nextPosAgain = new BlockPos(nextPos.getX(), nextPos.getY() + (canGoDown || canGoUp ? (canGoUp && !canGoDown) || (jumping && canGoUp) || (!isConductorBlock(level, nextPosAgain) && canGoUp) ? 1 : -1 : 0), nextPos.getZ());
                nextPos = isConductorBlock(level, nextPosAgain) && (isConductorBlock(level, nextPosVariant) && canCross) ? jumping ? nextPosAgain : nextPosVariant : isConductorBlock(level, nextPosAgain) ? nextPosAgain :
                        isConductorBlock(level, nextPosVariant) && canCross ? nextPosVariant : nextPos;
            }
        }
        return nextPos;
    }

    private int getDiodeValue(BlockPos pos) {
        return getCardinalPoint(level.getBlockState(pos).getBlock(), level.getBlockState(pos), false,false, true);
    }

    public boolean fullBlock(@Nullable BlockPos pos) {
        if (pos != null) {
            BlockState state = level.getBlockState(pos);
            Block block = state.getBlock();
            return block.getShape(state, level, pos, ISelectionContext.empty()) == VoxelShapes.block();
        }
        return false;
    }

    private int getCardinalPoint(Block block, BlockState state, boolean onlyWall, boolean onlyTorch, boolean onlyDiode) {
        if (block instanceof AbstractButtonBlock) {
            return onlyTorch || onlyDiode ? 7 : getDirectionAction((AbstractButtonBlock) block, null, null, null, null, state, onlyWall);
        }
        else if (block instanceof LeverBlock) {
            return onlyTorch || onlyDiode ? 7 : getDirectionAction(null, (LeverBlock) block, null, null, null, state, onlyWall);
        }
        else if (block instanceof TripWireHookBlock) {
            return onlyTorch || onlyDiode ? 7 : getDirectionAction(null, null, (TripWireHookBlock) block, null, null, state, true);
        }
        else if (block instanceof RedstoneDiodeBlock) {
            return onlyTorch ? 7 : getDirectionAction(null, null, null, null, (RedstoneDiodeBlock) block, state, true);
        }
        else if (block instanceof RedstoneWallTorchBlock && (onlyTorch || onlyDiode)) {
            return onlyDiode ? 7 : getDirectionAction(null, null, null, (RedstoneWallTorchBlock) block, null, state, true);
        }
        return 0;
    }

    @Override
    public boolean hadInput() {
        return canTravel() ? prevTickInput : super.hadInput();
    }

    private static Vector3d getAbsoluteMotion(Vector3d relative, double speed, float facingYRot) {
        double d0 = relative.lengthSqr();
        if (d0 < 1.0E-7D) {
            return new Vector3d(0, relative.y, 0);
        } else {
            Vector3d vec3d = relative.normalize().scale(speed);
            float yRotSin = MathHelper.sin(facingYRot * ((float)Math.PI / 180F));
            float yRotCos = MathHelper.cos(facingYRot * ((float)Math.PI / 180F));
            return new Vector3d(vec3d.x * (double)yRotCos - vec3d.z * (double)yRotSin, relative.y, vec3d.z * (double)yRotCos + vec3d.x * (double)yRotSin);
        }
    }

    @Override
    protected float getJumpPower() {
        return super.getJumpPower() * (1F + (0.5F * this.getPotency()));
    }

    @Override
    protected void jumpFromGround() {
        consumeEnergy(1.25F, 0.625F, true);
        super.jumpFromGround();
    }

    @Override
    protected void jumpInLiquid(ITag<Fluid> p_180466_1_) {
        consumeEnergy(1.25F, 0.625F, true);
        super.jumpInLiquid(p_180466_1_);
    }

    @Override
    public boolean isPickable() {
        if ((getCurrentTaskAction() == InitStands.RHCP_DODGE.get() || getCurrentTaskAction() == InitStands.RHCP_COUNTERATTACK.get()) &&
                entities().stream().anyMatch(entity -> (entity instanceof ModdedProjectileEntity && ((ModdedProjectileEntity) entity).standDamage() &&
                        ((ModdedProjectileEntity) entity).canBeEvaded(this)) || (entity instanceof ProjectileEntity &&
                        RHCPDodge.hasIntegratedStand((ProjectileEntity) entity)))) {
            return false;
        }
        return super.isPickable() && !canTravel();
    }

    private List<Entity> entities() {
        return level.getEntitiesOfClass(Entity.class, getBoundingBox().inflate(2));
    }

    public AxisAlignedBB getBoundingBox(Pose pose) {
        return this.getBoundingBoxForPose(pose);
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        if (RotpExtraConfig.getCommonConfigInstance(false).saveRHCPData.get()) {
            saveEnergyToUser();
        }
        LivingEntity user = getUser();
        if (!level.isClientSide() && user != null && user.isAlive() && getCauseForUnsummon()) {
            DamageUtil.hurtThroughInvulTicks(user, DamageSource.GENERIC, 2);
            user.addEffect(new EffectInstance(ModStatusEffects.STUN.get(), 40));
        }
        if (getTargetHit(true) != null && getTargetHit(true).noPhysics) {
            getTargetHit(true).noPhysics = false;
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        energy = nbt.getFloat("Energy");

        if (nbt.contains("RecentBlock", MCUtil.getNbtId(CompoundNBT.class))) {
            this.recentBlock = NBTUtil.readBlockPos(nbt.getCompound("RecentBlock"));
        }
        if (nbt.contains("PreviousBlock", MCUtil.getNbtId(CompoundNBT.class))) {
            this.previousBlock = NBTUtil.readBlockPos(nbt.getCompound("PreviousBlock"));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putFloat("Energy", energy);

        if (recentBlock != null) {
            nbt.put("RecentBlock", NBTUtil.writeBlockPos(recentBlock));
        }
        if (previousBlock != null) {
            nbt.put("PreviousBlock", NBTUtil.writeBlockPos(previousBlock));
        }
    }
}