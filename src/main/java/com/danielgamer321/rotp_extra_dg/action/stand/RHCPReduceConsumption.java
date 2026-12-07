package com.danielgamer321.rotp_extra_dg.action.stand;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.github.standobyte.jojo.action.ActionConditionResult;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.action.stand.StandEntityAction;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.entity.stand.StandEntityTask;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.util.general.LazySupplier;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.stream.Stream;

public class RHCPReduceConsumption extends StandEntityAction {
    public RHCPReduceConsumption(Builder builder) {
        super(builder);
    }

    @Override
    protected ActionConditionResult checkStandConditions(StandEntity stand, IStandPower power, ActionTarget target) {
        RHCPEntity rhcp = (RHCPEntity) stand;
        if (rhcp.getPotency() > 1)
            return super.checkStandConditions(stand, power, target);
        return ActionConditionResult.NEGATIVE;
    }

    @Override
    public void standPerform(World world, StandEntity standEntity, IStandPower userPower, StandEntityTask task) {
        RHCPEntity rhcp = (RHCPEntity) standEntity;
        rhcp.setPotency(rhcp.getPotency() - 1);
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
