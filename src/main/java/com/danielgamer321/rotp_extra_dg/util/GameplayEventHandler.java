package com.danielgamer321.rotp_extra_dg.util;

import com.danielgamer321.rotp_extra_dg.RotpExtraAddon;
import com.danielgamer321.rotp_extra_dg.RotpExtraConfig;
import com.danielgamer321.rotp_extra_dg.action.stand.RHCPDodge;
import com.danielgamer321.rotp_extra_dg.action.stand.StoneFreeUserBarrier;
import com.danielgamer321.rotp_extra_dg.capability.entity.EntityUtilCapProvider;
import com.danielgamer321.rotp_extra_dg.capability.entity.LivingUtilCapProvider;
import com.danielgamer321.rotp_extra_dg.capability.entity.ProjectileUtilCapProvider;
import com.danielgamer321.rotp_extra_dg.entity.KWBlockEntity;
import com.danielgamer321.rotp_extra_dg.entity.damaging.projectile.KWItemEntity;
import com.danielgamer321.rotp_extra_dg.entity.damaging.projectile.ownerbound.SFULeadEntity;
import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.entity.stand.stands.TheHandEntity;
import com.danielgamer321.rotp_extra_dg.init.AddonStands;
import com.danielgamer321.rotp_extra_dg.init.InitEffects;
import com.danielgamer321.rotp_extra_dg.init.InitSounds;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.danielgamer321.rotp_extra_dg.power.impl.stand.type.KraftWorkStandType;
import com.danielgamer321.rotp_extra_dg.power.impl.stand.type.StoneFreeStandType;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.action.stand.StandEntityHeavyAttack;
import com.github.standobyte.jojo.action.stand.StandEntityMeleeBarrage;
import com.github.standobyte.jojo.entity.damaging.DamagingEntity;
import com.github.standobyte.jojo.entity.itemprojectile.BladeHatEntity;
import com.github.standobyte.jojo.entity.itemprojectile.StandArrowEntity;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.power.impl.stand.StandUtil;
import com.github.standobyte.jojo.power.impl.stand.type.EntityStandType;
import com.github.standobyte.jojo.util.mc.MCUtil;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.network.play.server.SPlayEntityEffectPacket;
import net.minecraft.network.play.server.SRemoveEntityEffectPacket;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.stats.Stats;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.GameType;
import net.minecraft.world.server.ServerChunkProvider;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

import java.util.List;
import java.util.Map;

import static com.danielgamer321.rotp_extra_dg.action.stand.KraftWorkLockYourself.binding;
import static com.danielgamer321.rotp_extra_dg.action.stand.KraftWorkPlaceProjectile.placeProjectile;

@EventBusSubscriber(modid = RotpExtraAddon.MOD_ID)
public class GameplayEventHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingTick(LivingEvent.LivingUpdateEvent event) {
        LivingEntity entity = event.getEntityLiving();
        IStandPower.getStandPowerOptional(entity).ifPresent(power -> {
            if (IStandPower.getStandPowerOptional(entity).map(stand -> !stand.hasPower() ||
                    stand.getType() != AddonStands.KRAFT_WORK.getStandType()).orElse(false)) {
                releaseFromLock(entity);
            }
        });
        entity.getCapability(LivingUtilCapProvider.CAPABILITY).ifPresent(cap -> {
            cap.tick();
        });
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        PlayerEntity player = event.player;
        switch (event.phase) {
            case START:
                if (InitEffects.isLocked(player)) {
                    player.setSprinting(false);
                }
                break;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onEntityJoinWorld(EntityJoinWorldEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof LivingEntity && RotpExtraConfig.getCommonConfigInstance(false).saveRHCPData.get()) {
            LivingEntity user = (LivingEntity) event.getEntity();
            user.getCapability(LivingUtilCapProvider.CAPABILITY).ifPresent(cap -> cap.saveRHCPData(0, 0));
        }
    }

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        LivingEntity entity = (LivingEntity) event.getEntity();
        float heal = event.getAmount();
        float erased = entity.getCapability(EntityUtilCapProvider.CAPABILITY).map(cap -> cap.getErased()).orElse(0F);
        if (entity.hasEffect(InitEffects.ERASED.get())) {
            if (entity.getHealth() >= entity.getMaxHealth() - erased) {
                event.setCanceled(true);
            }
            else if (entity.getHealth() + heal > entity.getMaxHealth() - erased) {
                event.setAmount(heal - ((entity.getHealth() + heal) - (entity.getMaxHealth() - erased)));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void LockedPlayerInteraction(PlayerInteractEvent event) {
        if (event.isCancelable() && InitEffects.lockedArms(event.getPlayer())) {
            event.setCanceled(true);
            event.setCancellationResult(ActionResultType.FAIL);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void StoneFreeLeadInteract(PlayerInteractEvent.EntityInteract event) {
        PlayerEntity user = event.getPlayer();
        if (!user.level.isClientSide()) {
            boolean hasShield = user.getMainHandItem().getItem() instanceof ShieldItem || user.getOffhandItem().getItem() instanceof ShieldItem;
            if (StoneFreeUserBarrier.theHandIsFree(user.getMainHandItem()) && !hasShield && event.getTarget() instanceof MobEntity) {
                MobEntity mob = (MobEntity) event.getTarget();
                if (mob.canBeLeashed(user)) {
                    IStandPower.getStandPowerOptional(user).ifPresent(power -> {
                        if (IStandPower.getStandPowerOptional(user).map(stand ->
                                stand.hasPower() && stand.getType() == AddonStands.STONE_FREE.getStandType()).orElse(false) &&
                                ((StoneFreeStandType<?>) power.getType()).getPlacedBarriersCount(power) < StoneFreeUserBarrier.getMaxBarriersPlaceable(power) &&
                                InitStands.STONE_FREE_USER_STRING_BIND.get().isUnlocked(power)) {
                            List<SFULeadEntity> stings = StoneFreeStandType.stingsTiedToEntities(user);
                            boolean isLeashed = mob.getCapability(LivingUtilCapProvider.CAPABILITY).map(cap -> cap.isLeashed()).orElse(false);
                            if (user.isShiftKeyDown()) {
                                if ((stings.isEmpty() || stings.stream().anyMatch(sting -> sting.getEntityAttachedTo() != mob)) && !isLeashed) {
                                    power.consumeStamina(10F);
                                    SFULeadEntity lead = new SFULeadEntity(mob.level, user);
                                    user.level.addFreshEntity(lead);
                                    lead.attachToEntity(mob);
                                    mob.getCapability(LivingUtilCapProvider.CAPABILITY).ifPresent(cap -> cap.setLeashed(true));
                                    MCUtil.playSound(user.level, null, user, InitSounds.STONE_FREE_GRAPPLE_CATCH.get(),
                                            SoundCategory.AMBIENT, 1.0F, 1.0F, StandUtil::playerCanHearStands);
                                }
                            }
                            else {
                                if (isLeashed && !stings.isEmpty() && stings.stream().anyMatch(sting -> sting.getEntityAttachedTo() == mob)) {
                                    stings.forEach(sting -> {
                                        if (sting.getEntityAttachedTo() == mob) {
                                            mob.getCapability(LivingUtilCapProvider.CAPABILITY).ifPresent(cap -> cap.setLeashed(false));
                                            sting.remove();
                                        }
                                    });
                                }
                            }
                        }
                    });
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void PlayerInteractionWithTheLockedEntity(PlayerInteractEvent.EntityInteractSpecific event) {
        Entity entity = event.getTarget();
        boolean lock = entity.getCapability(EntityUtilCapProvider.CAPABILITY).map(cap -> cap.getPositionLocking()).orElse(false);
        if (event.isCancelable() && lock) {
            event.setCanceled(true);
            event.setCancellationResult(ActionResultType.FAIL);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void PlayerInteractionWithTheLockedBlock(PlayerInteractEvent.RightClickBlock event) {
        BlockPos eventPos = event.getHitVec().getBlockPos();
        List<KWBlockEntity> check = event.getWorld().getEntitiesOfClass(KWBlockEntity.class,
                new AxisAlignedBB(Vector3d.atCenterOf(eventPos), Vector3d.atCenterOf(eventPos)));
        if (event.isCancelable() && !check.isEmpty()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void ItemPickupInLock(EntityItemPickupEvent event) {
        if (InitEffects.shiftLocked(event.getPlayer()) || InitEffects.lockedArms(event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void lockedBlockInteract(BlockEvent.BlockToolInteractEvent event) {
        BlockPos eventPos = event.getPos();
        List<KWBlockEntity> check = event.getWorld().getEntitiesOfClass(KWBlockEntity.class,
                new AxisAlignedBB(Vector3d.atCenterOf(eventPos), Vector3d.atCenterOf(eventPos)));
        if (event.isCancelable() && !check.isEmpty()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void releaseLock(LivingConversionEvent.Post event) {
        if (event.getOutcome() instanceof MobEntity) {
            LivingEntity pre = event.getEntityLiving();
            MobEntity converted = (MobEntity) event.getOutcome();
            if (converted.isNoAi() && InitEffects.IADisabled(pre) && !InitEffects.IADisabled(converted)) {
                converted.setNoAi(false);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PlayerEntity player = event.getPlayer();
        if (player instanceof ServerPlayerEntity) {
            releaseFromLock((ServerPlayerEntity)player);
        }
    }

    private static void releaseFromLock(LivingEntity user) {
        String lock_id = String.valueOf(user.getUUID());
        MCUtil.getAllEntities(user.level).forEach(entity -> {
            if (entity.getTags().contains(lock_id)) {
                boolean positionLocking = entity.getCapability(EntityUtilCapProvider.CAPABILITY).map(cap -> cap.getPositionLocking()).orElse(false);
                if (positionLocking) {
                    if (entity instanceof LivingEntity && !(entity instanceof ArmorStandEntity)) {
                        LivingEntity lockedEntity = (LivingEntity) entity;
                        ItemStack helmet = lockedEntity.getItemBySlot(EquipmentSlotType.HEAD);
                        ItemStack chestplace = lockedEntity.getItemBySlot(EquipmentSlotType.CHEST);
                        ItemStack leggings = lockedEntity.getItemBySlot(EquipmentSlotType.LEGS);
                        ItemStack boots = lockedEntity.getItemBySlot(EquipmentSlotType.FEET);
                        lockedEntity.removeEffect(InitEffects.LOCKED_MAIN_HAND.get());
                        lockedEntity.removeEffect(InitEffects.LOCKED_OFF_HAND.get());
                        binding(user, true, helmet);
                        lockedEntity.removeEffect(InitEffects.LOCKED_HELMET.get());
                        binding(user, true, chestplace);
                        lockedEntity.removeEffect(InitEffects.LOCKED_CHESTPLATE.get());
                        binding(user, true, leggings);
                        lockedEntity.removeEffect(InitEffects.LOCKED_LEGGINGS.get());
                        binding(user, true, boots);
                        lockedEntity.removeEffect(InitEffects.LOCKED_POSITION.get());
                        lockedEntity.removeEffect(InitEffects.TRANSPORT_LOCKED.get());
                        lockedEntity.removeEffect(InitEffects.FULL_TRANSPORT_LOCKED.get());
                        KraftWorkStandType.setPositionLockingServerSide(entity, false);
                        KraftWorkStandType.TagServerSide(lockedEntity, lock_id, false);
                    }
                    else if (entity instanceof ProjectileEntity) {
                        ProjectileEntity projectile = (ProjectileEntity) entity;
                        int kineticEnergy = projectile.getCapability(ProjectileUtilCapProvider.CAPABILITY).map(cap -> cap.getKineticEnergy()).orElse(0);
                        Vector3d velocity = projectile instanceof FireworkRocketEntity ?
                                projectile.getDeltaMovement().normalize().add(user.level.random.nextGaussian() * (double)0.0075F * (double)0.0F, user.level.random.nextGaussian() * (double)0.0075F * (double)0.0F, user.level.random.nextGaussian() * (double)0.0075F * (double)0.0F).scale((double)3.15F) :
                                projectile.getDeltaMovement().normalize().add(user.level.random.nextGaussian() * (double)0.0075F * (double)0.0F, user.level.random.nextGaussian() * (double)0.0075F * (double)0.0F,
                                        user.level.random.nextGaussian() * (double)0.0075F * (double)0.0F).scale((double)Math.min((0.143F * kineticEnergy), 3.15F));
                        KraftWorkStandType.ReleaseProjectile(user, projectile, kineticEnergy, velocity);
                        projectile.setNoGravity(false);
                    }
                    else {
                        KraftWorkStandType.setPositionLockingServerSide(entity, false);
                        KraftWorkStandType.setCanUpdateServerSide(entity, true);
                        entity.setNoGravity(false);
                        KraftWorkStandType.TagServerSide(entity, lock_id, false);
                    }
                    if (entity.isVehicle()) {
                        for(Entity passengers : entity.getPassengers()) {
                            if (passengers instanceof LivingEntity) {
                                LivingEntity living = (LivingEntity) passengers;
                                living.removeEffect(InitEffects.TRANSPORT_LOCKED.get());
                            }
                        }
                    }
                }
            }
        });
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void handleDeath(LivingDeathEvent event) {
        if (!event.getEntity().level.isClientSide()) {
            LivingEntity dead = event.getEntityLiving();;
            IStandPower.getStandPowerOptional(dead).ifPresent(power -> {
                if (IStandPower.getStandPowerOptional(dead).map(stand -> stand.hasPower() &&
                        stand.getType() == AddonStands.KRAFT_WORK.getStandType()).orElse(false)) {
                    releaseFromLock(dead);
                }
            });
            projectileTotem(event);
        }
    }

    private static void projectileTotem(LivingDeathEvent event) {
        if (event.getSource().isProjectile()) {
            Entity entity = event.getSource().getDirectEntity();
            if (event.getSource().getDirectEntity() != null && entity instanceof KWItemEntity && ((KWItemEntity)entity).getItem().getItem() == Items.TOTEM_OF_UNDYING) {
                KWItemEntity projectile = (KWItemEntity) entity;
                LivingEntity dead = event.getEntityLiving();
                if (dead instanceof ServerPlayerEntity) {
                    ServerPlayerEntity serverplayerentity = (ServerPlayerEntity) dead;
                    serverplayerentity.awardStat(Stats.ITEM_USED.get(Items.TOTEM_OF_UNDYING));
                    CriteriaTriggers.USED_TOTEM.trigger(serverplayerentity, projectile.getItem());
                }
                event.setCanceled(true);
                dead.setHealth(1);
                dead.removeAllEffects();
                dead.addEffect(new EffectInstance(Effects.REGENERATION, 900, 1));
                dead.addEffect(new EffectInstance(Effects.ABSORPTION, 100, 1));
                dead.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 800, 0));
                dead.level.broadcastEntityEvent(dead, (byte)35);
                projectile.remove();
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void damageReduction(LivingHurtEvent event) {
        DamageSource dmgSource = event.getSource();
        LivingEntity target = event.getEntityLiving();
        if (dmgSource.getDirectEntity() != null) {
            Entity entity = dmgSource.getDirectEntity();
            IStandPower.getStandPowerOptional(target).ifPresent(power -> {
                if (IStandPower.getStandPowerOptional(target).map(stand ->
                        stand.hasPower() && stand.getType() == AddonStands.KRAFT_WORK.getStandType()).orElse(false) && ((KraftWorkStandType<?>) power.getType()).getStatus(power)
                        && InitStands.KRAFT_WORK_BI_STATUS.get().isUnlocked(power)) {
                    if ((dmgSource.isProjectile() && !(entity instanceof DamagingEntity && ((DamagingEntity)entity).standDamage())) ||
                            (isMelee(dmgSource) && entity instanceof LivingEntity && !(((LivingEntity)entity).getMainHandItem().isEmpty() ||
                                    AddonInteractionUtil.isStandItem(((LivingEntity)entity).getMainHandItem())))) {
                        if (!dmgSource.isBypassArmor() && !(entity instanceof StandEntity)) {
                            event.setAmount(((KraftWorkStandType<?>) power.getType()).KWReduceDamageAmount(power, event.getAmount()));
                            power.consumeStamina(30F);
                        }
                        if (dmgSource.isProjectile()) {
                            if (entity instanceof StandArrowEntity || entity instanceof TridentEntity || entity instanceof BladeHatEntity ||
                                    (entity instanceof KWItemEntity && !((KWItemEntity)entity).willBeRemovedOnEntityHit())) {
                                String lock_id = String.valueOf(target.getUUID());
                                KraftWorkStandType.setPositionLockingServerSide(entity, true);
                                KraftWorkStandType.TagServerSide(entity, lock_id, true);
                                entity.getCapability(ProjectileUtilCapProvider.CAPABILITY).ifPresent(cap -> cap.setKineticEnergy(0));
                            }
                        }
                        else if (isMelee(dmgSource) && entity instanceof LivingEntity && !(entity instanceof StandEntity)) {
                            String lock_id = String.valueOf(target.getUUID());
                            LivingEntity living = (LivingEntity) entity;
                            living.addEffect(new EffectInstance(InitEffects.LOCKED_MAIN_HAND.get(), 19999980, 0, false, false, true));
                            KraftWorkStandType.setPositionLockingServerSide(entity, true);
                            KraftWorkStandType.TagServerSide(entity, lock_id, true);
                        }
//                        else if (isMelee(dmgSource) && entity instanceof StandEntity) {
//                            StandEntity stand = (StandEntity) entity;
//                            ItemStack item = stand.getMainHandItem();
//                            if (!item.isEmpty()) {
//                                placeProjectile(target.level, target, stand, item, power);
//                                item.shrink(1);
//                            }
//                        }
                        power.addLearningProgressPoints(InitStands.KRAFT_WORK_BI_STATUS.get(), 0.001F);
                    }
                }
                else if (!dmgSource.isBypassArmor() && IStandPower.getStandPowerOptional(target).map(stand ->
                        stand.hasPower() && stand.getType() == AddonStands.STONE_FREE.getStandType()).orElse(false) &&
                        ((StoneFreeStandType<?>) power.getType()).getPlacedBarriersCount(power) > 0) {
                    event.setAmount(((StoneFreeStandType<?>) power.getType()).SFReduceDamageAmount(
                            power, power.getUser(), dmgSource, event.getAmount()));
                }
            });
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamage(LivingDamageEvent event) {
        LivingEntity target = event.getEntityLiving();
        target.removeEffect(InitEffects.SURPRISE.get());
        IStandPower.getStandPowerOptional(target).ifPresent(power ->{
            if (power.getType() == AddonStands.THE_HAND.getStandType() && power.isActive() &&
                    power.getStandManifestation() instanceof TheHandEntity) {
                TheHandEntity theHand = (TheHandEntity) power.getStandManifestation();
                if (theHand.getCurrentTaskAction() == InitStands.THE_HAND_ERASE.get() &&
                        theHand.getCurrentTaskPhase().get() == StandEntityAction.Phase.BUTTON_HOLD) {
                    theHand.wasInterrupted = true;
                }
            }
        });
    }

    private static boolean isMelee(DamageSource dmgSource) {
        return !dmgSource.isExplosion() && !dmgSource.isFire() && !dmgSource.isMagic() &&
                !dmgSource.isProjectile();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurt(LivingAttackEvent event) {
        DamageSource source = event.getSource();
        LivingEntity targetEntity = event.getEntityLiving();

        if (targetEntity instanceof RHCPEntity) {
            RHCPEntity rhcp = (RHCPEntity) targetEntity;

            boolean isLightningDamage = false;
            float energyAmount = 0F;

            if (source == DamageSource.LIGHTNING_BOLT) {
                isLightningDamage = true;
                energyAmount = 300.0F;
            }

            if (source == DamageSource.IN_FIRE ||
                    source == DamageSource.ON_FIRE ||
                    source == DamageSource.LAVA ||
                    source == DamageSource.HOT_FLOOR) {
                isLightningDamage = true;
                energyAmount = 40.0F + (rhcp.getPotency() * 5.0F);
            }

            if (source.getDirectEntity() instanceof LightningBoltEntity) {
                isLightningDamage = true;
                energyAmount = 250.0F + (rhcp.getPotency() * 30.0F);
            }

            String damageMsg = source.getMsgId();
            if (damageMsg != null) {
                String lowerMsg = damageMsg.toLowerCase();
                String[] keywords = {"lightning", "electric", "thunder", "bolt", "electrico", "电", "雷"};
                for (String keyword : keywords) {
                    if (lowerMsg.contains(keyword)) {
                        isLightningDamage = true;
                        energyAmount = 100.0F + (rhcp.getPotency() * 15.0F);
                        break;
                    }
                }
            }

            Entity directEntity = source.getDirectEntity();
            if (directEntity != null) {
                String entityName = directEntity.getName().getString().toLowerCase();
                String[] keywords = {"lightning", "trueno", "rayo", "electrico", "电", "雷"};
                for (String keyword : keywords) {
                    if (entityName.contains(keyword)) {
                        isLightningDamage = true;
                        energyAmount = 80.0F + (rhcp.getPotency() * 10.0F);
                        break;
                    }
                }
            }

            if (isLightningDamage && rhcp.getPotency() > 0 && rhcp.getEnergy() < rhcp.maxEnergy()) {
                rhcp.absorbLightningEnergy(energyAmount);

                event.setCanceled(true);
                return;
            }
        }

        if (RHCPDodge.onStandAttacked(event)) {
            event.setCanceled(true);
            RHCPEntity rhcp = (RHCPEntity) event.getEntityLiving();
            StandEntityAction counterattack = InitStands.RHCP_COUNTERATTACK.get();
            StandEntityAction blitzAttack = InitStands.RHCP_BLITZ_ATTACK.get();
            Entity attacker = event.getSource().getDirectEntity();
            boolean shift = rhcp.getUser() != null && rhcp.getUser().isShiftKeyDown();
            if (((attacker instanceof LivingEntity && RHCPDodge.hasIntegratedStand((LivingEntity) attacker)) ||
                    attacker instanceof StandEntity) && rhcp.getCurrentTaskAction() != counterattack &&
                    rhcp.getCurrentTaskAction() != blitzAttack) {
                double speedDifference = RHCPDodge.speedDifference(rhcp, (LivingEntity) attacker);
                ActionTarget actionTarget = new ActionTarget(attacker);
                double cost = RHCPDodge.additionalCost(rhcp, (LivingEntity) attacker);
                if (speedDifference > 3 && shift) {
                    rhcp.setTargetHit(attacker.getId(), false);
                    rhcp.standCount = 20;
                    rhcp.setAttackAlt(true);
                    rhcp.stopTask();
                    rhcp.counterattack(blitzAttack, actionTarget);
                }
                else if (speedDifference > 1.5 && shift) {
                    rhcp.electricDash(actionTarget, true, false, 0, 0);
                    if (attacker instanceof StandEntity) {
                        ((StandEntity) attacker).setTaskTarget(new ActionTarget(null));
                    }
                    else if (attacker instanceof MobEntity) {
                        ((MobEntity) attacker).setTarget(null);
                    }
                    rhcp.setRot(attacker.yRot, rhcp.xRot);
                }
                else if (speedDifference > 0.5) {
                    rhcp.setTargetHit(attacker.getId(), false);
                    rhcp.standCount = 20;
                    rhcp.stopTask();
                    rhcp.counterattack(counterattack, actionTarget);
                    rhcp.electricDash(actionTarget, true, true, 0, attacker.yRot);
                    if (cost > 0) {
                        rhcp.consumeEnergy((float) cost, 0, true);
                    }
                }
                else if (((StandEntity) attacker).getCurrentTaskAction() instanceof StandEntityMeleeBarrage ||
                        RHCPDodge.noStandBarrage((LivingEntity) attacker)) {
                    rhcp.electricDash(actionTarget, true, true, 2, attacker.yRot);
                }
                else {
                    rhcp.electricDash(actionTarget, true, true, 0, attacker.yRot);
                    if (cost > 0) {
                        rhcp.consumeEnergy((float) cost, 0, true);
                    }
                }
                if (speedDifference >= -0.5 && attacker instanceof StandEntity) {
                    rhcp.evadeHeavyKnockback = ((StandEntity) attacker).getCurrentTaskAction() instanceof StandEntityHeavyAttack;
                }
            }
        }
        IStandPower.getStandPowerOptional(event.getEntityLiving()).ifPresent(power -> {
            if (IStandPower.getStandPowerOptional(event.getEntityLiving()).map(stand -> stand.hasPower() &&
                    stand.getType() == AddonStands.RHCP.getStandType()).orElse(false)) {
                if (power.isActive() && power.getStandManifestation() instanceof RHCPEntity) {
                    RHCPEntity rhcp = (RHCPEntity) power.getStandManifestation();
                    if (rhcp.getCurrentTaskAction() == InitStands.RHCP_DODGE.get() && rhcp.getCurrentTaskPhase().get() ==
                            StandEntityAction.Phase.RECOVERY) {
                        rhcp.stopTaskWithRecovery();
                    }
                }
            }
        });
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityKnockback(LivingKnockBackEvent event) {
        if (event.getEntityLiving() instanceof RHCPEntity && ((RHCPEntity) event.getEntityLiving()).evadeHeavyKnockback) {
            ((RHCPEntity) event.getEntityLiving()).evadeHeavyKnockback = false;
            event.setStrength(0);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPotionAdded(PotionEvent.PotionAddedEvent event) {
        EntityStandType.giveEffectSharedWithStand(event.getEntityLiving(), event.getPotionEffect());

        Entity entity = event.getEntity();
        EffectInstance effectInstance = event.getPotionEffect();
        if (!entity.level.isClientSide()) {
            if (InitEffects.isEffectTracked(effectInstance.getEffect())) {
                ((ServerChunkProvider) entity.getCommandSenderWorld().getChunkSource()).broadcast(entity,
                        new SPlayEntityEffectPacket(entity.getId(), effectInstance));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void trackedPotionRemoved(PotionEvent.PotionRemoveEvent event) {
        EntityStandType.removeEffectSharedWithStand(event.getEntityLiving(), event.getPotion());

        Entity entity = event.getEntity();
        if (!entity.level.isClientSide() && event.getPotionEffect() != null && InitEffects.isEffectTracked(event.getPotionEffect().getEffect())) {
            ((ServerChunkProvider) entity.getCommandSenderWorld().getChunkSource()).broadcast(entity,
                    new SRemoveEntityEffectPacket(entity.getId(), event.getPotion()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void trackedPotionExpired(PotionEvent.PotionExpiryEvent event) {
        EntityStandType.removeEffectSharedWithStand(event.getEntityLiving(), event.getPotionEffect().getEffect());

        Entity entity = event.getEntity();
        if (!entity.level.isClientSide() && InitEffects.isEffectTracked(event.getPotionEffect().getEffect())) {
            ((ServerChunkProvider) entity.getCommandSenderWorld().getChunkSource()).broadcast(entity,
                    new SRemoveEntityEffectPacket(entity.getId(), event.getPotionEffect().getEffect()));
        }
    }

    @SubscribeEvent
    public static void syncTrackedEffects(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof LivingEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
            LivingEntity tracked = (LivingEntity) event.getTarget();
            for (Map.Entry<Effect, EffectInstance> effectEntry : tracked.getActiveEffectsMap().entrySet()) {
                if (InitEffects.isEffectTracked(effectEntry.getKey())) {
                    player.connection.send(new SPlayEntityEffectPacket(tracked.getId(), effectEntry.getValue()));
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGameModeChange(PlayerEvent.PlayerChangeGameModeEvent event) {
        if (event.getNewGameMode() == GameType.CREATIVE) {
            PlayerEntity player = event.getPlayer();
            player.removeEffect(InitEffects.LOCKED_MAIN_HAND.get());
            player.removeEffect(InitEffects.LOCKED_OFF_HAND.get());
            player.removeEffect(InitEffects.LOCKED_HELMET.get());
            player.removeEffect(InitEffects.LOCKED_CHESTPLATE.get());
            player.removeEffect(InitEffects.LOCKED_LEGGINGS.get());
            player.removeEffect(InitEffects.LOCKED_POSITION.get());
            player.removeEffect(InitEffects.TRANSPORT_LOCKED.get());
            player.removeEffect(InitEffects.FULL_TRANSPORT_LOCKED.get());
        }
    }
}
