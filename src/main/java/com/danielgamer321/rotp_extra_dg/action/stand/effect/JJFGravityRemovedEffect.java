package com.danielgamer321.rotp_extra_dg.action.stand.effect;

import com.danielgamer321.rotp_extra_dg.init.InitStandEffects;
import com.danielgamer321.rotp_extra_dg.util.AddonInteractionUtil;
import com.github.standobyte.jojo.action.stand.effect.StandEffectInstance;
import com.github.standobyte.jojo.action.stand.effect.StandEffectType;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.init.power.non_stand.ModPowers;
import com.github.standobyte.jojo.power.impl.nonstand.INonStandPower;
import com.github.standobyte.jojo.power.impl.stand.StandEffectsTracker;
import com.github.standobyte.jojo.util.mc.MCUtil;
import com.github.standobyte.jojo.util.mc.damage.DamageUtil;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Map;

public class JJFGravityRemovedEffect extends StandEffectInstance {
    private boolean originalGravity = false;
    private boolean levitate = false;
    private int drownTicks = 20;
    private int bleedingTicks = 0;
    private double range = 0D;
    @Nullable
    public LivingEntity centralEntity;
    public int fullGrTicks = 0;
    public boolean center = false;
    public boolean userVariant = false;
    public JJFGravityRemovedEffect() {
        this(InitStandEffects.GRAVITY_REMOVED.get());
    }

    public JJFGravityRemovedEffect(StandEffectType<?> effectType) {
        super(effectType);
    }

    public void setCentralEntity(@Nullable LivingEntity centralEntity) {
        this.centralEntity = centralEntity;
    }

    @Override
    protected void start() {
        if (!world.isClientSide() && getTargetLiving() != null) {
            originalGravity = getTargetLiving().isNoGravity();
        }
    }

    @Override
    protected void tick() {
        if (center || userVariant) {
            if (!userPower.consumeStamina((float) ((range / 40) + 1), true)) {
                if (!world.isClientSide()) {
                    remove();
                    return;
                }
            }
        }
        if (++fullGrTicks >= 60) {
            LivingEntity target = getTargetLiving();
            if (target != null) {
                if (target.isAlive()) {
                    if (AddonInteractionUtil.getInvestedEntity(target) > 0) {
                        Effect inversion = null;
                        Map<Effect, EffectInstance> map = target.getActiveEffectsMap();
                        for (Effect effect : map.keySet()) {
                            if (AddonInteractionUtil.CM_INVERSION.equals(effect.getRegistryName())) {
                                inversion = effect;
                            }
                        }
                        if (inversion != null)
                            target.removeEffect(inversion);
                    }
                    if (fullGrTicks >= 120 && (!target.isNoGravity() || levitate) && fullGrTicks < 160) {
                        Vector3d motion = target.getDeltaMovement();
                        if (target instanceof PlayerEntity) {
                            target.setDeltaMovement(motion.x, 0.03D, motion.z);
                            if (!world.isClientSide()) {
                                target.setNoGravity(true);
                            }
                        }
                        else {
                            if (!world.isClientSide()) {
                                target.setDeltaMovement(motion.x, 0.03D, motion.z);
                                target.setNoGravity(true);
                            }
                        }
                        levitate = fullGrTicks < 159;
                    }
                    else if (!world.isClientSide() && !target.isOnGround()) {
                        target.setNoGravity(true);
                        target.fallDistance = 0.0F;
                    }
                    if (fullGrTicks >= 120) {
                        if (target.hasEffect(Effects.MOVEMENT_SLOWDOWN)) {
                            EffectInstance slowness = target.getEffect(Effects.MOVEMENT_SLOWDOWN);
                            if (slowness != null && slowness.getAmplifier() < 2 ) {
                                addSlowness(target);
                            }
                            else if (slowness != null && slowness.getDuration() < 100) {
                                addSlowness(target);
                            }
                        }
                        else {
                            addSlowness(target);
                        }
                    }
                    if (center && fullGrTicks > 160) {
                        if (range <= 40) {
                            range += 0.2D;
                        }
                        MCUtil.getAllEntities(world).forEach(entity -> {
                            if (entity instanceof LivingEntity) {
                                LivingEntity living = (LivingEntity) entity;
                                if (!hasGravityRemoved(living) && insideTheZone(target, entity)) {
                                    JJFGravityRemovedEffect effect = getUserPower().getContinuousEffects()
                                            .getOrCreateEffect(InitStandEffects.GRAVITY_REMOVED.get(), living);
                                    effect.fullGrTicks = 119;
                                    effect.setCentralEntity(target);
                                }
                                else if (hasGravityRemoved(living) && !insideTheZone(target, entity)) {
                                    StandEffectsTracker.getEffectsTargetedBy(living, InitStandEffects.GRAVITY_REMOVED.get()).forEach(effect -> {
                                        if (!world.isClientSide() && effect.centralEntity != entity && !effect.userVariant) {
                                            effect.remove();
                                        }
                                    });
                                }
                                if (!world.isClientSide()) {
                                    if (insideTheZone(target, entity) && !(living instanceof StandEntity) && fullGrTicks > 500) {
                                        DamageUtil.hurtThroughInvulTicks(living, DamageSource.GENERIC, fullGrTicks > 650 ? 0.2F :
                                                fullGrTicks > 600 ? 0.15F : fullGrTicks > 550 ? 0.1F : 0.05F);
                                        if (--drownTicks == 0) {
                                            target.setAirSupply(target.getAirSupply() - 2);
                                            if (INonStandPower.getNonStandPowerOptional(target)
                                                    .map(power -> power.getType() == ModPowers.HAMON.get()).orElse(false)) {
                                                target.setAirSupply(target.getAirSupply() - 2);
                                            }
                                            drownTicks = 20;
                                        }
                                    }
                                }
                            }
                        });
                    }
                    if (!world.isClientSide()) {
                        if (target.hasEffect(ModStatusEffects.BLEEDING.get())) {
                            EffectInstance bleeding = target.getEffect(ModStatusEffects.BLEEDING.get());
                            if (bleeding != null) {
                                int lvl = bleeding.getAmplifier();
                                int duration = bleeding.getDuration();
                                if (duration < 100) {
                                    duration = Math.min(duration + 2, 100);
                                }
                                int ticksToGetWorse = (int) (40 + (80 * target.getArmorCoverPercentage()));
                                if (++bleedingTicks == ticksToGetWorse && lvl < 4) {
                                    lvl += 1;
                                    bleedingTicks = 0;
                                }
                                EffectInstance newBleeding = new EffectInstance(ModStatusEffects.BLEEDING.get(), duration, lvl,
                                        false, false, true, bleeding);
                                target.addEffect(newBleeding);
                            }
                        }
                        else if (AddonInteractionUtil.getWRBleeding(target) > 0 && AddonInteractionUtil.getMIHBleeding(target) > 0 &&
                                AddonInteractionUtil.getKCBleeding(target) > 0 && AddonInteractionUtil.getCreamBleeding(target) > 0) {

                            if (AddonInteractionUtil.getWRBleeding(target) > 0) {
                                Effect bleeding = null;
                                Map<Effect, EffectInstance> map = target.getActiveEffectsMap();
                                for (Effect effect : map.keySet()) {
                                    if (AddonInteractionUtil.WR_BLEEDING.equals(effect.getRegistryName())) {
                                        bleeding = effect;
                                    }
                                }
                                if (bleeding != null) {
                                    EffectInstance oldBleending = new EffectInstance(bleeding);
                                    EffectInstance newBleeding = new EffectInstance(ModStatusEffects.BLEEDING.get(), oldBleending.getDuration(),
                                            0, false, false, true);
                                    target.addEffect(newBleeding);
                                    target.removeEffect(bleeding);
                                }
                            }
                            if (AddonInteractionUtil.getMIHBleeding(target) > 0) {
                                Effect bleeding = null;
                                Map<Effect, EffectInstance> map = target.getActiveEffectsMap();
                                for (Effect effect : map.keySet()) {
                                    if (AddonInteractionUtil.MIH_BLEEDING.equals(effect.getRegistryName())) {
                                        bleeding = effect;
                                    }
                                }
                                if (bleeding != null) {
                                    EffectInstance oldBleending = new EffectInstance(bleeding);
                                    EffectInstance newBleeding = new EffectInstance(ModStatusEffects.BLEEDING.get(), oldBleending.getDuration(),
                                            0, false, false, true);
                                    target.addEffect(newBleeding);
                                    target.removeEffect(bleeding);
                                }
                            }
                            if (AddonInteractionUtil.getKCBleeding(target) > 0) {
                                Effect bleeding = null;
                                Map<Effect, EffectInstance> map = target.getActiveEffectsMap();
                                for (Effect effect : map.keySet()) {
                                    if (AddonInteractionUtil.KC_BLEEDING.equals(effect.getRegistryName())) {
                                        bleeding = effect;
                                    }
                                }
                                if (bleeding != null) {
                                    EffectInstance oldBleending = new EffectInstance(bleeding);
                                    EffectInstance newBleeding = new EffectInstance(ModStatusEffects.BLEEDING.get(), oldBleending.getDuration(),
                                            0, false, false, true);
                                    target.addEffect(newBleeding);
                                    target.removeEffect(bleeding);
                                }
                            }
                            if (AddonInteractionUtil.getCreamBleeding(target) > 0) {
                                Effect bleeding = null;
                                Map<Effect, EffectInstance> map = target.getActiveEffectsMap();
                                for (Effect effect : map.keySet()) {
                                    if (AddonInteractionUtil.CREAM_BLEEDING.equals(effect.getRegistryName())) {
                                        bleeding = effect;
                                    }
                                }
                                if (bleeding != null) {
                                    EffectInstance oldBleending = new EffectInstance(bleeding);
                                    EffectInstance newBleeding = new EffectInstance(ModStatusEffects.BLEEDING.get(), oldBleending.getDuration(),
                                            0, false, false, true);
                                    target.addEffect(newBleeding);
                                    target.removeEffect(bleeding);
                                }
                            }
                        }
                    }
                }
                else {
                    MCUtil.getAllEntities(world).forEach(entity -> {
                        if (entity instanceof LivingEntity) {
                            LivingEntity living = (LivingEntity) entity;
                            if (hasGravityRemoved(living)) {
                                StandEffectsTracker.getEffectsTargetedBy(living, InitStandEffects.GRAVITY_REMOVED.get()).forEach(effect -> {
                                    if (effect.centralEntity == target) {
                                        effect.remove();
                                    }
                                });
                            }
                        }
                    });
                }
            }
        }
    }

    public boolean insideTheZone(LivingEntity center, Entity entity) {
        return center.distanceToSqr(entity) <= (range * range) / 4;
    }

    private void addSlowness(LivingEntity target) {
        target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 100, userVariant ? 1 : 2, false, false,
                true));
    }

    public static boolean hasGravityRemoved(LivingEntity target) {
        return StandEffectsTracker.getEffectsTargetedBy(target, InitStandEffects.GRAVITY_REMOVED.get()).findAny().isPresent();
    }

    @Override
    protected void stop() {
        LivingEntity target = getTargetLiving();
        if (target != null) {
            if (!world.isClientSide()) {
                if (target instanceof StandEntity) {
                    StandEntity standTarget = (StandEntity) getTarget();
                    getTarget().setNoGravity(standTarget.standHasNoGravity());
                }
                else {
                    target.setNoGravity(originalGravity);
                }
                if (target.hasEffect(Effects.MOVEMENT_SLOWDOWN)) {
                    EffectInstance slowness = target.getEffect(Effects.MOVEMENT_SLOWDOWN);
                    if (slowness != null && slowness.getAmplifier() < 2 ) {
                        target.removeEffect(Effects.MOVEMENT_SLOWDOWN);
                    }
                    else if (slowness != null && slowness.getAmplifier() <= 2 && slowness.getDuration() <= 100) {
                        target.removeEffect(Effects.MOVEMENT_SLOWDOWN);
                    }
                }
                else {
                    addSlowness(target);
                }
            }
            MCUtil.getAllEntities(world).forEach(entity -> {
                if (entity instanceof LivingEntity) {
                    LivingEntity living = (LivingEntity) entity;
                    if (hasGravityRemoved(living)) {
                        StandEffectsTracker.getEffectsTargetedBy(living, InitStandEffects.GRAVITY_REMOVED.get()).forEach(effect -> {
                            if (effect.centralEntity == target) {
                                effect.remove();
                            }
                        });
                    }
                }
            });
        }
    }

    @Override
    protected boolean needsTarget() {
        return true;
    }

    @Override
    protected void writeAdditionalSaveData(CompoundNBT nbt) {
        if (centralEntity != null) {
            nbt.putUUID("CentralEntity" ,centralEntity.getUUID());
        }
        nbt.putBoolean("OriginalGravity", originalGravity);
        nbt.putBoolean("Levitate", levitate);
        nbt.putInt("FullGrTicks", fullGrTicks);
        nbt.putInt("DrownTicks", drownTicks);
        nbt.putInt("BleedingTicks", bleedingTicks);
        nbt.putDouble("Range", range);
        nbt.putBoolean("Center", center);
        nbt.putBoolean("UserVariant", userVariant);
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT nbt) {
        if (nbt.hasUUID("CentralEntity")) {
            Entity entity = ((ServerWorld) world).getEntity(nbt.getUUID("CentralEntity"));
            if (entity instanceof LivingEntity) {
                setCentralEntity((LivingEntity) entity);
            }
        }
        originalGravity = nbt.getBoolean("OriginalGravity");
        levitate = nbt.getBoolean("Levitate");
        fullGrTicks = nbt.getInt("FullGrTicks");
        drownTicks = nbt.getInt("DrownTicks");
        bleedingTicks = nbt.getInt("BleedingTicks");
        range = nbt.getDouble("Range");
        center = nbt.getBoolean("Center");
        userVariant = nbt.getBoolean("UserVariant");
    }
}
