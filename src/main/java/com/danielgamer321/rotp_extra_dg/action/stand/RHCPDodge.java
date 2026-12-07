package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.github.standobyte.jojo.action.Action;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.non_stand.*;
import com.github.standobyte.jojo.action.player.ContinuousActionInstance;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.action.stand.StandEntityHeavyAttack;
import com.github.standobyte.jojo.action.stand.StandEntityMeleeBarrage;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.entity.stand.StandPose;
import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.init.power.non_stand.hamon.ModHamonActions;
import com.github.standobyte.jojo.init.power.non_stand.pillarman.ModPillarmanActions;
import com.github.standobyte.jojo.init.power.non_stand.vampirism.ModVampirismActions;
import com.github.standobyte.jojo.init.power.non_stand.zombie.ModZombieActions;
import com.github.standobyte.jojo.power.impl.nonstand.INonStandPower;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

import javax.annotation.Nullable;

public class RHCPDodge extends StandEntityAction {
    public static final StandPose TAUNT_POSE = new StandPose("taunt", false);

    public RHCPDodge(Builder builder) {
        super(builder);
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof StandEntity && user.invulnerableTime < 1) {
            RHCPEntity rhcp = (RHCPEntity) power.getStandManifestation();
            if (rhcp.getPotency() > 0 && (rhcp.isManuallyControlled() || rhcp.isRemotePositionFixed()) &&
                    rhcp.invulnerableTime < 1 && !rhcp.canTravel())
                return super.checkSpecificConditions(user, power, target);
        }
        return ActionConditionResult.NEGATIVE;
    }

    @Override
    public void standTickPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        RHCPEntity rhcp = ((RHCPEntity) standEntity);
        rhcp.ticksEvaded++;
        rhcp.consumeEnergy(1,0,true);
        if (!world.isClientSide() && rhcp.getEnergy() <= 0) {
            rhcp.stopTaskWithRecovery();
        }
    }

    public static boolean onStandAttacked(LivingAttackEvent event) {
        Entity attacker = event.getSource().getDirectEntity();
        LivingEntity targetLiving = event.getEntityLiving();
        DamageSource source = event.getSource();
        if (((attacker instanceof LivingEntity && hasIntegratedStand((LivingEntity) attacker)) ||
                attacker instanceof StandEntity) && targetLiving instanceof StandEntity && !source.isExplosion()) {
            StandEntity stand = (StandEntity) targetLiving;
            if (dodge(stand) && !(stand.invulnerableTime > 0 || (stand.getUser() != null && stand.getUser().invulnerableTime > 0))) {
                return speedDifference(stand, (LivingEntity) attacker) >= -0.5;
            }
        }
        return false;
    }

    public static boolean hasIntegratedStand(LivingEntity attacker) {
        return attacker.hasEffect(ModStatusEffects.INTEGRATED_STAND.get());
    }

    public static boolean hasIntegratedStand(ProjectileEntity attacker) {
        Entity Owner = attacker.getOwner();
        return Owner instanceof LivingEntity && ((LivingEntity) Owner).hasEffect(ModStatusEffects.INTEGRATED_STAND.get());
    }

    public static boolean dodge(StandEntity stand) {
        boolean dodge = stand.getCurrentTaskAction() == InitStands.RHCP_DODGE.get();
        boolean noRecovery = dodge ? stand.getCurrentTaskPhase().get() != Phase.RECOVERY : true;
        return (dodge || stand.getCurrentTaskAction() == InitStands.RHCP_COUNTERATTACK.get() ||
                stand.getCurrentTaskAction() == InitStands.RHCP_BLITZ_ATTACK.get()) && noRecovery;
    }

    public static double speedDifference(StandEntity stand, LivingEntity attacker) {
        double speedDifference;
        boolean heavy;
        boolean barrage;
        if (attacker instanceof StandEntity) {
            StandEntity standAttacker = (StandEntity) attacker;
            heavy = standAttacker.getCurrentTaskAction() instanceof StandEntityHeavyAttack;
            barrage = standAttacker.getCurrentTaskAction() instanceof StandEntityMeleeBarrage;
            speedDifference = stand.getAttackSpeed() - standAttacker.getAttackSpeed();
            return heavy ? speedDifference + 1 : barrage ? speedDifference - 0.5 : speedDifference;
        }
        speedDifference = stand.getAttackSpeed() - noStandSpeed(attacker);
        heavy = ContinuousActionInstance.getCurrentAction(attacker).filter(action ->
                action.getAction() == ModHamonActions.HAMON_BEAT.get()).map(action ->
                (HamonOverdriveBeat.Instance) action).isPresent() || ContinuousActionInstance.getCurrentAction(attacker).
                filter(action -> action.getAction() == ModHamonActions.HAMON_SUNLIGHT_YELLOW_OVERDRIVE.get()).
                map(action -> (HamonSunlightYellowOverdrive.Instance) action).isPresent() ||
                ContinuousActionInstance.getCurrentAction(attacker).filter(action ->
                        action.getAction() == ModHamonActions.JONATHAN_SCARLET_OVERDRIVE.get()).map(action ->
                        (HamonScarletOverdrive.Instance) action).isPresent() || ContinuousActionInstance.getCurrentAction(attacker).
                filter(action -> action.getAction() == ModPillarmanActions.PILLARMAN_HEAVY_PUNCH.get()).
                map(action -> (PillarmanHeavyPunch.Instance) action).isPresent() ||
                ContinuousActionInstance.getCurrentAction(attacker).filter(action ->
                        action.getAction() == ModPillarmanActions.PILLARMAN_BLADE_SLASH.get()).map(action ->
                        (PillarmanBladeSlash.Instance) action).isPresent() || ContinuousActionInstance.getCurrentAction(attacker).
                filter(action -> action.getAction() == ModVampirismActions.VAMPIRISM_CLAW_LACERATE.get()).
                map(action -> (VampirismClawLacerate.Instance) action).isPresent() ||
                ContinuousActionInstance.getCurrentAction(attacker).filter(action ->
                        action.getAction() == ModZombieActions.ZOMBIE_CLAW_LACERATE.get()).map(action ->
                        (ZombieClawLacerate.Instance) action).isPresent();
        barrage = noStandBarrage(attacker);
        return heavy ? speedDifference + 1 : barrage ? speedDifference - 0.5 : speedDifference;
    }

    public static boolean noStandBarrage(LivingEntity entity) {
        return INonStandPower.getNonStandPowerOptional(entity).map(power -> {
            Action<?> heldAction = power.getHeldAction(true);
            return heldAction == ModPillarmanActions.PILLARMAN_BLADE_BARRAGE.get() ||
                    heldAction == ModHamonActions.JONATHAN_OVERDRIVE_BARRAGE.get() ||
                    heldAction == ModHamonActions.JONATHAN_SUNLIGHT_YELLOW_OVERDRIVE_BARRAGE.get();
        }).orElse(false);
    }

    public static double noStandSpeed(LivingEntity entity){
        return entity instanceof PlayerEntity ? entity.getAttributeValue(Attributes.ATTACK_SPEED) :
                entity.getAttributeValue(Attributes.MOVEMENT_SPEED) * 16;
    }

    public static float additionalCost(RHCPEntity rhcp, LivingEntity attacker) {
        return (float) (attacker instanceof StandEntity ? (((StandEntity) attacker).getAttackSpeed() - rhcp.minimumSpeed()) / 1.25 :
                        (RHCPDodge.noStandSpeed(attacker) - rhcp.minimumSpeed()) / 1.25);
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
