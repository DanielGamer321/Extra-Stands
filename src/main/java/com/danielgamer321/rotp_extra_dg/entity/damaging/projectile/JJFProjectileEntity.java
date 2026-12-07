package com.danielgamer321.rotp_extra_dg.entity.damaging.projectile;

import com.danielgamer321.rotp_extra_dg.RotpExtraAddon;
import com.danielgamer321.rotp_extra_dg.init.InitEntities;
import com.github.standobyte.jojo.action.ActionTarget.TargetType;
import com.github.standobyte.jojo.entity.damaging.projectile.BlockShardEntity;
import com.github.standobyte.jojo.entity.damaging.projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.util.mc.MCUtil;
import com.github.standobyte.jojo.util.mod.JojoModUtil;

import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.Direction;
import net.minecraft.util.EntityPredicates;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.LinkedList;
import java.util.List;

public class JJFProjectileEntity extends ModdedProjectileEntity {
    private static final DataParameter<Boolean> CAN_BOUNCE = EntityDataManager.defineId(JJFProjectileEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> BOUNCE = EntityDataManager.defineId(JJFProjectileEntity.class, DataSerializers.BOOLEAN);
    public final List<Vector3d> tracePos = new LinkedList<>();
    public Vector3d initialPos;
    private TexVariant projectileTexVariant = TexVariant.IRON;

    public JJFProjectileEntity(LivingEntity shooter, World world) {
        super(InitEntities.JJF_PROJECTILE.get(), shooter, world);
    }

    public JJFProjectileEntity(EntityType<? extends JJFProjectileEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CAN_BOUNCE, false);
        entityData.define(BOUNCE, false);
    }

    public boolean itAlreadyBounced() {
        return entityData.get(BOUNCE);
    }

    public void couldBounce(boolean bounce) {
        entityData.set(CAN_BOUNCE, bounce);
    }

    @Override
    public int ticksLifespan() {
        return 60;
    }

    @Override
    public float getBaseDamage() {
        return 2F;
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return 0.3F;
    }

    @Override
    protected boolean hurtTarget(Entity target, @Nullable LivingEntity owner) {
        if (super.hurtTarget(target, owner)) {
            if (target instanceof LivingEntity) {
                LivingEntity livingTarget = (LivingEntity) target;
                float bleedingChance = BlockShardEntity.glassShardBleedingChance(livingTarget) * 0.5F;
                if (random.nextFloat() < bleedingChance * (getBaseDamage() / 1.5F)) {
                    BlockShardEntity.glassShardBleeding(livingTarget);
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean standDamage() {
        return false;
    }
    
    @Override
    public void tick() {
        super.tick();
        if (tickCount == 15) {
            setNoGravity(false);
        }
        if (level.isClientSide()) {
            Vector3d pos = position();
            boolean addPos = true;
            if (tracePos.size() > 1) {
                Vector3d lastPos = tracePos.get(tracePos.size() - 1);
                addPos &= pos.distanceToSqr(lastPos) >= 0.0625;
            }
            if (addPos) {
                tracePos.add(pos);
            }
        }
    }

    @Override
    protected double getGravityAcceleration() {
        return 1.5;
    }
    
    
    @Override
    public boolean hasDeflectedVisuals() {
        return true;
    }
    
    @Override
    public void setIsDeflected(Vector3d deflectVec, Vector3d deflectPos) {
        super.setIsDeflected(deflectVec, deflectPos);
        if (level.isClientSide()) {
            setDeltaMovement(deflectVec);
            tracePos.add(deflectPos);
        }
    }

    @Override
    protected void onHitBlock(BlockRayTraceResult blockRayTraceResult) {
        if (!level.isClientSide() && isAlive()) {
            BlockPos blockPos = blockRayTraceResult.getBlockPos();
            LivingEntity owner = getOwner();
            boolean brokenBlock = owner != null && !JojoModUtil.canEntityDestroy((ServerWorld) level, blockPos, level.getBlockState(blockPos), owner) ?
                    false : destroyBlock(blockRayTraceResult);
            if (!brokenBlock) {
                if (entityData.get(CAN_BOUNCE)) {
                    BlockState blockState = level.getBlockState(blockPos);
                    SoundType soundType = blockState.getSoundType(level, blockPos, this);
                    level.playSound(null, blockPos, soundType.getHitSound(), SoundCategory.BLOCKS, (soundType.getVolume() + 1.0F) / 8.0F, soundType.getPitch() * 0.5F);
                    Direction hitFace = blockRayTraceResult.getDirection();
                    entityData.set(BOUNCE, ricochet(hitFace));
                    couldBounce(false);
                }
            }
            else {
                super.onHitBlock(blockRayTraceResult);
            }
        }
    }

    private boolean ricochet(Direction hitSurfaceDirection) {
        if (hitSurfaceDirection != null) {
            Vector3d motion = getDeltaMovement();
            Vector3d motionNew;
            switch (hitSurfaceDirection.getAxis()) {
                case X:
                    motionNew = new Vector3d(-motion.x, motion.y, motion.z);
                    break;
                case Y:
                    motionNew = new Vector3d(motion.x, -motion.y, motion.z);
                    break;
                case Z:
                    motionNew = new Vector3d(motion.x, motion.y, -motion.z);
                    break;
                default:
                    return false;
            }
            if (JojoModUtil.rayTrace(position(), motionNew, 16, level, this,
                    EntityPredicates.NO_SPECTATORS.and(EntityPredicates.ENTITY_STILL_ALIVE), 1.0, 0).getType() == RayTraceResult.Type.MISS) {
                return false;
            }
            setDeltaMovement(motionNew);
            rotateTowardsMovement(1.0F);
            return true;
        }
        return false;
    }

    protected boolean blockDestroyed;
    @Override
    protected void afterBlockHit(BlockRayTraceResult blockRayTraceResult, boolean blockDestroyed) {
        this.blockDestroyed = blockDestroyed;
        if (blockDestroyed) {
            if (!level.isClientSide()) {
                setDeltaMovement(getDeltaMovement().scale(0.9));
                checkHit();
            }
        }
        else {
            BlockPos blockPos = blockRayTraceResult.getBlockPos();
            BlockState blockState = level.getBlockState(blockPos);
            blockSound(blockPos, blockState);
        }
    }
    
    private void blockSound(BlockPos blockPos, BlockState blockState) {
        SoundType soundType = blockState.getSoundType(level, blockPos, this);
//        level.playSound(null, blockPos, soundType.getHitSound(), SoundCategory.BLOCKS, 1.0F, soundType.getPitch() * 0.5F);
    }
    
    @Override
    protected void breakProjectile(TargetType targetType, RayTraceResult hitTarget) {
        if (!(targetType == TargetType.BLOCK && entityData.get(CAN_BOUNCE) && blockDestroyed)) {
            super.breakProjectile(targetType, hitTarget);
        }
    }

    public void setProjectileType(TexVariant type) {
        this.projectileTexVariant = type;
    }

    public ResourceLocation getProjectileTexture() {
        return projectileTexVariant.texPath;
    }

    public static enum TexVariant {
        IRON(new ResourceLocation(RotpExtraAddon.MOD_ID, "textures/entity/projectiles/projectile_trace.png")),
        GOLD(new ResourceLocation(RotpExtraAddon.MOD_ID, "textures/entity/projectiles/golden_projectile_trace.png"));

        private final ResourceLocation texPath;
        private TexVariant(ResourceLocation texPath) {
            this.texPath = texPath;
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        projectileTexVariant = MCUtil.nbtGetEnum(nbt, "ProjectileType", TexVariant.class);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        MCUtil.nbtPutEnum(nbt, "ProjectileType", projectileTexVariant);
    }

    @Override
    public void writeSpawnData(PacketBuffer buffer) {
        super.writeSpawnData(buffer);
        buffer.writeEnum(projectileTexVariant);
    }
    
    @Override
    public void readSpawnData(PacketBuffer additionalData) {
        super.readSpawnData(additionalData);
        initialPos = position();
        projectileTexVariant = additionalData.readEnum(TexVariant.class);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }
}