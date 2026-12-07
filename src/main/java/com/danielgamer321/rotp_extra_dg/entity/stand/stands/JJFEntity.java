package com.danielgamer321.rotp_extra_dg.entity.stand.stands;

import com.danielgamer321.rotp_extra_dg.entity.damaging.projectile.JJFProjectileEntity;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityType;
import com.github.standobyte.jojo.util.general.MathUtil;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.HandSide;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class JJFEntity extends StandEntity {
    private static final DataParameter<Boolean> TWO_HANDED_MODE = EntityDataManager.defineId(JJFEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> IRON_COUNT = EntityDataManager.defineId(JJFEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> GOLD_COUNT = EntityDataManager.defineId(JJFEntity.class, DataSerializers.INT);
    private static final DataParameter<Boolean> ACTIVATED_CENTRIFUGES = EntityDataManager.defineId(JJFEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> FOLLOWUP_SHOT = EntityDataManager.defineId(JJFEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Integer> SHOT_COUNT = EntityDataManager.defineId(JJFEntity.class, DataSerializers.INT);
    private int activeTicks = -1;
    public JJFEntity(StandEntityType<JJFEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TWO_HANDED_MODE, false);
        entityData.define(IRON_COUNT, 0);
        entityData.define(GOLD_COUNT, 0);
        entityData.define(ACTIVATED_CENTRIFUGES, false);
        entityData.define(FOLLOWUP_SHOT, false);
        entityData.define(SHOT_COUNT, 1);
    }

    public boolean itsInTwoHandedMode() {
        return entityData.get(TWO_HANDED_MODE);
    }

    public void setTwoHandedMode(boolean twoHandedMode) {
        entityData.set(TWO_HANDED_MODE, twoHandedMode);
    }

    public int getIronNuggets() {
        return entityData.get(IRON_COUNT);
    }

    public void setIronNuggets(int count) {
        entityData.set(IRON_COUNT, count);
    }

    public boolean itsReloadingL() {
        return this.getCurrentTaskAction() == InitStands.JJF_RECHARGE.get() && this.getUser() != null &&
                this.getUser().getMainArm() == HandSide.LEFT;
    }

    public boolean itsReloadingR() {
        return this.getCurrentTaskAction() == InitStands.JJF_RECHARGE.get() && this.getUser() != null &&
                this.getUser().getMainArm() == HandSide.RIGHT;
    }

    public int getGoldNuggets() {
        return entityData.get(GOLD_COUNT);
    }

    public void setGoldNuggets(int count) {
        entityData.set(GOLD_COUNT, count);
    }

    public boolean centrifugesReady() {
        return entityData.get(ACTIVATED_CENTRIFUGES);
    }

    public boolean centrifugesRunning() {
        return centrifugesReady() || getCurrentTaskAction() == InitStands.JJF_CENTRIFUGAL_SHOT.get() ||
                getCurrentTaskAction() == InitStands.JJF_CENTRIFUGAL_BARRAGE.get();
    }

    public void activateCentrifuges(boolean activate) {
        entityData.set(ACTIVATED_CENTRIFUGES, activate);
        if (activate) {
            activeTicks = 100;
        }
    }

    public boolean getFollowupShot() {
        return entityData.get(FOLLOWUP_SHOT);
    }

    public void setFollowupShot(boolean followup) {
        entityData.set(FOLLOWUP_SHOT, followup);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide() && getCurrentTaskAction() != InitStands.JJF_CENTRIFUGAL_SHOT.get() &&
                getCurrentTaskAction() != InitStands.JJF_CENTRIFUGAL_BARRAGE.get()) {
            if (--activeTicks == 0) {
                activateCentrifuges(false);
                activeTicks = -1;
            }
        }
    }

    public void shoot(Vector3d vec, float damage, boolean canBounce, @Nullable Entity target) {
        Vector3d pos = this.getEyePosition(1.0F).add(vec.add(
                        Vector3d.ZERO.xRot(-this.xRot * MathUtil.DEG_TO_RAD))
                .yRot(-this.yRot * MathUtil.DEG_TO_RAD));
        float goldenChance = (float) getGoldNuggets() / (getIronNuggets() + getGoldNuggets());
        JJFProjectileEntity projectile = new JJFProjectileEntity(this, this.level) {
            @Override
            public float getBaseDamage() {
                return itAlreadyBounced() ? damage * 0.75F : damage;
            }
        };
        projectile.couldBounce(canBounce);
        projectile.setPos(pos.x, pos.y, pos.z);
        if (level.random.nextFloat() <= goldenChance) {
            setGoldNuggets(getGoldNuggets() - 1);
            projectile.setProjectileType(JJFProjectileEntity.TexVariant.GOLD);
        }
        else {
            setIronNuggets(getIronNuggets() - 1);
        }
        if (target != null) {
            Vector3d targetPos = target.position();
            Vector3d shootVec = new Vector3d(targetPos.x, targetPos.y, targetPos.z).subtract(pos);
            projectile.shoot(shootVec.x, shootVec.y, shootVec.z, 2F, this.getProjectileInaccuracy(0.21F));
            this.addProjectile(projectile);
        }
        else {
            this.shootProjectile(projectile, 2F, 0.21F);
        }
    }

    public int getShotCount() {
        return entityData.get(SHOT_COUNT);
    }

    public void setShotCount(int count) {
        entityData.set(SHOT_COUNT, count);
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        if (!level.isClientSide()) {
            Vector3d pos = this.getBoundingBox().getCenter();
            if (getIronNuggets() > 0) {
                ItemStack nuggetStack = new ItemStack(Items.IRON_NUGGET);
                nuggetStack.setCount(getIronNuggets());
                ItemEntity ironNuggets = new ItemEntity(level, pos.x, pos.y, pos.z, nuggetStack);
                level.addFreshEntity(ironNuggets);
            }
            if (getGoldNuggets() > 0) {
                ItemStack nuggetStack = new ItemStack(Items.GOLD_NUGGET);
                nuggetStack.setCount(getGoldNuggets());
                ItemEntity goldNuggets = new ItemEntity(level, pos.x, pos.y, pos.z, nuggetStack);
                level.addFreshEntity(goldNuggets);
            }
        }
    }
}
