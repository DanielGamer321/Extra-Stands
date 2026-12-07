package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.action.stand.effect.JJFGravityRemovedEffect;
import com.danielgamer321.rotp_extra_dg.init.InitStandEffects;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandAction;
import com.github.standobyte.jojo.action.stand.effect.StandEffectInstance;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.power.impl.stand.StandEffectsTracker;
import com.github.standobyte.jojo.util.general.LazySupplier;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.stream.Stream;

public class JJFRemovingGravity extends StandAction {
    public JJFRemovingGravity(Builder builder) {
        super(builder);
    }

    @Override
    protected void perform(World world, LivingEntity user, IStandPower power, ActionTarget target) {
        if (!world.isClientSide()) {
            if (JJFGravityRemovedEffect.hasGravityRemoved(user)) {
                StandEffectsTracker.getEffectsTargetedBy(user, InitStandEffects.GRAVITY_REMOVED.get())
                        .forEach(StandEffectInstance::remove);
            }
            else {
                JJFGravityRemovedEffect effect = power.getContinuousEffects().
                        getOrCreateEffect(InitStandEffects.GRAVITY_REMOVED.get(), user);
                effect.userVariant = true;
                effect.fullGrTicks = 80;
            }
        }
    }

    private final LazySupplier<ResourceLocation> altTex =
            new LazySupplier<>(() -> makeIconVariant(this, "_on"));
    @Override
    public ResourceLocation getIconTexturePath(@Nullable IStandPower power) {
        if (power != null && getStatus(power)) {
            return altTex.get();
        }
        else {
            return super.getIconTexturePath(power);
        }
    }

    private boolean getStatus(IStandPower power) {
        LivingEntity user = power.getUser();
        return JJFGravityRemovedEffect.hasGravityRemoved(user);
    }



    @Deprecated
    private ResourceLocation altTexPath;
    @Deprecated
    @Override
    public ResourceLocation getTexture(IStandPower power) {
        ResourceLocation resLoc = getRegistryName();
        if (getStatus(power)) {
            if (altTexPath == null) {
                altTexPath = new ResourceLocation(resLoc.getNamespace(), resLoc.getPath() + "_on");
            }
            resLoc = altTexPath;
        }
        return resLoc;
    }

    @Deprecated
    @Override
    public Stream<ResourceLocation> getTexLocationstoLoad() {
        ResourceLocation resLoc = getRegistryName();
        return Stream.of(resLoc, new ResourceLocation(resLoc.getNamespace(), resLoc.getPath() + "_on"));
    }
}
