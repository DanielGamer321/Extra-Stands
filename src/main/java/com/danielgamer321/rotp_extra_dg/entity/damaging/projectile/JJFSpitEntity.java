package com.danielgamer321.rotp_extra_dg.entity.damaging.projectile;

import com.danielgamer321.rotp_extra_dg.action.stand.effect.JJFGravityRemovedEffect;
import com.danielgamer321.rotp_extra_dg.init.AddonStands;
import com.danielgamer321.rotp_extra_dg.init.InitEntities;
import com.danielgamer321.rotp_extra_dg.init.InitStandEffects;
import com.github.standobyte.jojo.entity.damaging.projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class JJFSpitEntity extends ModdedProjectileEntity {

    public JJFSpitEntity(LivingEntity shooter, World world) {
        super(InitEntities.JJF_SPIT.get(), shooter, world);
    }

    public JJFSpitEntity(EntityType<? extends JJFSpitEntity> type, World world) {
        super(type, world);
    }

    @Override
    public boolean standDamage() {
        return false;
    }
    
    @Override
    public float getBaseDamage() {
        return 0F;
    }

    @Override
    public int ticksLifespan() {
        return 500;
    }

    @Override
    protected float getMaxHardnessBreakable() {
        return 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (constVelocity() && !isNoGravity()) {
            Vector3d currentMove = this.getDeltaMovement();
            this.setDeltaMovement(currentMove.x, currentMove.y - 0.03D, currentMove.z);
        }
    }

    @Override
    protected void onHitEntity(EntityRayTraceResult entityRayTraceResult) {
        Entity target = entityRayTraceResult.getEntity();
        if (target instanceof PlayerEntity) {
            super.onHitEntity(entityRayTraceResult);
        }
        else if (target instanceof LivingEntity) {
            LivingEntity entity = (LivingEntity) target;
            removeGravity(getOwner(), entity);
        }
    }

    @Override
    protected void afterEntityHit(EntityRayTraceResult entityRayTraceResult, boolean entityHurt) {
        if (entityHurt) {
            Entity target = entityRayTraceResult.getEntity();
            if (target instanceof LivingEntity) {
                LivingEntity entity = (LivingEntity) target;
                removeGravity(getOwner(), entity);
            }
        }
    }

    private void removeGravity(@Nullable LivingEntity owner, LivingEntity target) {
        if (owner != null && owner.isAlive()) {
            IStandPower.getStandPowerOptional(owner).ifPresent(power -> {
                if (IStandPower.getStandPowerOptional(owner).map(stand -> stand.hasPower() &&
                        stand.getType() == AddonStands.JJF.getStandType()).orElse(false)) {
                    JJFGravityRemovedEffect effect = power.getContinuousEffects().
                            getOrCreateEffect(InitStandEffects.GRAVITY_REMOVED.get(), target);
                    effect.center = true;
                }
            });
        }
    }
}
