package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.InitSounds;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.action.stand.StandEntityActionModifier;
import com.github.standobyte.jojo.action.stand.punch.StandEntityPunch;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.util.general.LazySupplier;
import com.github.standobyte.jojo.util.mc.damage.StandEntityDamageSource;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.stream.Stream;

public class RHCPComboPunch extends RHCPHeavyPunch {

    public RHCPComboPunch(Builder builder) {
        super(builder);
    }

    @Override
    protected StandEntityActionModifier getRecoveryFollowup(IStandPower standPower, StandEntity standEntity) {
        return InitStands.RHCP_CHASE_TARGET.get();
    }

    @Override
    public StandEntityPunch punchEntity(StandEntity stand, Entity target, StandEntityDamageSource dmgSource) {
        double strength = stand.getAttackDamage();
        RHCPEntity rhcp = (RHCPEntity) stand;
        int potency = rhcp.getPotency();
        if (rhcp.getPotency() > 3 && target instanceof LivingEntity) {
            rhcp.setTargetHit(target.getId(), false);
            rhcp.standCount = 20;
        }
        return super.punchEntity(stand, target, dmgSource)
                .armorPiercing(0)
                .addKnockback(potency > 3 ? 0.5F + (float) strength / (8 - stand.getLastHeavyFinisherValue() * 4) :
                        3.5F / (8 - stand.getLastHeavyFinisherValue() * 4))
                .impactSound(InitSounds.RHCP_PUNCH_HEAVY);
    }

    protected boolean isCancelable(IStandPower standPower, StandEntity standEntity, @Nullable StandEntityAction newAction, Phase phase) {
        RHCPEntity rhcp = (RHCPEntity) standEntity;
        return rhcp.getPotency() > 3 ? (newAction == InitStands.RHCP_PUNCH.get() || newAction == InitStands.RHCP_BARRAGE.get()
                || newAction == InitStands.RHCP_HEAVY_PUNCH.get() || newAction == InitStands.RHCP_COMBO_PUNCH.get()
                || newAction == InitStands.RHCP_BLOCK.get() || newAction == InitStands.RHCP_ELECTRIC_DASH.get())
                || super.isCancelable(standPower, standEntity, newAction, phase) : super.isCancelable(standPower, standEntity, newAction, phase);
    }

    @Override
    protected void onTaskStopped(World world, StandEntity standEntity, IStandPower standPower, StandEntityTask task, @Nullable StandEntityAction newAction) {}

    @Override
    public String getTranslationKey(IStandPower power, ActionTarget target) {
        String key = super.getTranslationKey(power, target);
        if (getPotency(power)) {
            key += ".alt";
        }
        return key;
    }

    private final LazySupplier<ResourceLocation> altTex =
            new LazySupplier<>(() -> makeIconVariant(this, "_alt"));
    @Override
    public ResourceLocation getIconTexturePath(@Nullable IStandPower power) {
        if (power != null && getPotency(power)) {
            return altTex.get();
        }
        else {
            return super.getIconTexturePath(power);
        }
    }

    private boolean getPotency(IStandPower power) {
        if (power.isActive() && power.getStandManifestation() instanceof StandEntity) {
            return ((RHCPEntity) power.getStandManifestation()).getPotency() > 3;
        }
        return false;
    }



    @Deprecated
    private ResourceLocation altTexPath;
    @Deprecated
    @Override
    public ResourceLocation getTexture(IStandPower power) {
        ResourceLocation resLoc = getRegistryName();
        if (getPotency(power)) {
            if (altTexPath == null) {
                altTexPath = new ResourceLocation(resLoc.getNamespace(), resLoc.getPath() + "_alt");
            }
            resLoc = altTexPath;
        }
        return resLoc;
    }

    @Deprecated
    @Override
    public Stream<ResourceLocation> getTexLocationstoLoad() {
        ResourceLocation resLoc = getRegistryName();
        return Stream.of(resLoc, new ResourceLocation(resLoc.getNamespace(), resLoc.getPath() + "_alt"));
    }
}
