package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.client.particle.CustomParticlesHelper;
import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.InitParticles;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.client.ClientUtil;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.power.impl.stand.StandUtil;
import com.github.standobyte.jojo.util.general.LazySupplier;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;
import java.util.stream.Stream;

public class RHCPBoost extends StandEntityAction {
    public RHCPBoost(Builder builder) {
        super(builder);
    }

    @Override
    protected ActionConditionResult checkSpecificConditions(LivingEntity user, IStandPower power, ActionTarget target) {
        if (power.isActive() && power.getStandManifestation() instanceof StandEntity) {
            RHCPEntity rhcp = (RHCPEntity) power.getStandManifestation();
            if (rhcp.getPotency() < 5 && rhcp.getEnergy() > 100)
                return super.checkSpecificConditions(user, power, target);
        }
        return ActionConditionResult.NEGATIVE;
    }

    @Override
    public void standTickPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        super.standTickPerform(world, standEntity, userPower, task);
        RHCPEntity rhcp = (RHCPEntity) standEntity;
        int ticksHeld = task.getTick();
        if (rhcp.getPotency() < 5 && userPower.getUser() != null) {
            LivingEntity user = userPower.getUser();
            if (ticksHeld % 5 == 0) {
                increasePotency(world, user, rhcp, ticksHeld / 5);
            }
        }
    }

    public void increasePotency(World world, LivingEntity user, RHCPEntity rhcp, int flashStrength) {
        rhcp.setPotency(rhcp.getPotency() + 1);
        if (!rhcp.canTravel()) {
            int range = 16;
            if (!world.isClientSide()) {
                List<LivingEntity> entities = rhcp.level.getEntitiesOfClass(LivingEntity.class, rhcp.getBoundingBox().inflate(range), living ->
                        living.isAlive() && canSeeStands(living) && living.canSee(rhcp) && !living.is(user) && !living.is(rhcp));
                if (!entities.isEmpty()) {
                    entities.forEach(entity -> {
                        if (rhcp.distanceTo(entity) < 5) {
                            entity.addEffect(new EffectInstance(Effects.BLINDNESS, 25 * flashStrength, 0, true, true, false));
                        } else {
                            entity.addEffect(new EffectInstance(Effects.BLINDNESS, 10 * flashStrength, 0, true, true, false));
                        }
                        if (!(entity instanceof PlayerEntity) && !(entity instanceof StandEntity)) {
                            entity.addEffect(new EffectInstance(ModStatusEffects.STUN.get(), 8 * flashStrength, 0, true, true, false));
                        }
                    });
                }
            }
            if (user.level.isClientSide() && ClientUtil.canSeeStands()) {
                CustomParticlesHelper.createRHCPFlash(InitParticles.RHCP_FLASH.get(), rhcp, rhcp.getX(), rhcp.getY(0.5D), rhcp.getZ());
            }
        }
    }

    public static boolean canSeeStands(LivingEntity user) {
        return StandUtil.isEntityStandUser(user) || user.hasEffect(ModStatusEffects.SPIRIT_VISION.get());
    }

    @Override
    public int getStandRecoveryTicks(IStandPower standPower, StandEntity standEntity) {
        return 3;
    }

    @Override
    protected boolean isCancelable(IStandPower standPower, StandEntity standEntity, @Nullable StandEntityAction newAction, Phase phase) {
        return phase == Phase.RECOVERY || super.isCancelable(standPower, standEntity, newAction, phase);
    }

    private final LazySupplier<ResourceLocation> offTex =
            new LazySupplier<>(() -> makeIconVariant(this, "_off"));
    @Override
    public ResourceLocation getIconTexturePath(@Nullable IStandPower power) {
        if (power != null && getPotency(power)) {
            return offTex.get();
        }
        else {
            return super.getIconTexturePath(power);
        }
    }

    private boolean getPotency(IStandPower power) {
        if (power.isActive() && power.getStandManifestation() instanceof StandEntity) {
            return ((RHCPEntity) power.getStandManifestation()).getPotency() == 0;
        }
        return true;
    }



    @Deprecated
    private ResourceLocation offTexPath;
    @Deprecated
    @Override
    public ResourceLocation getTexture(IStandPower power) {
        ResourceLocation resLoc = getRegistryName();
        if (getPotency(power)) {
            if (offTexPath == null) {
                offTexPath = new ResourceLocation(resLoc.getNamespace(), resLoc.getPath() + "_off");
            }
            resLoc = offTexPath;
        }
        return resLoc;
    }

    @Deprecated
    @Override
    public Stream<ResourceLocation> getTexLocationstoLoad() {
        ResourceLocation resLoc = getRegistryName();
        return Stream.of(resLoc, new ResourceLocation(resLoc.getNamespace(), resLoc.getPath() + "_off"));
    }
}
