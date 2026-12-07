package com.danielgamer321.rotp_extra_dg.power.impl.stand.type;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.github.standobyte.jojo.action.stand.StandAction;
import com.github.standobyte.jojo.client.standskin.StandSkinsManager;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.power.impl.stand.stats.StandStats;
import com.github.standobyte.jojo.power.impl.stand.type.EntityStandType;

import com.github.standobyte.jojo.util.mod.JojoModUtil;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

import javax.annotation.Nullable;

public class ElectricStandType<T extends StandStats> extends EntityStandType<T> {
    private ResourceLocation iconTexture;

    public ElectricStandType(int color, ITextComponent partName,
                              StandAction[] attacks, StandAction[] abilities,
                              Class<T> statsClass, T defaultStats, @Nullable StandTypeOptionals additions) {
        super(color, partName, attacks, abilities, statsClass, defaultStats, additions);
    }

    protected ElectricStandType(AbstractBuilder<?, T> builder) {
        super(builder);
    }

    @Override
    public float getStaminaRegen(IStandPower power) {
        if (power.isActive() && power.getStandManifestation() instanceof RHCPEntity) {
            switch (((RHCPEntity) power.getStandManifestation()).getPotency()) {
                case 1:
                    return super.getStaminaRegen(power) * 3.5F;
                case 2:
                    return super.getStaminaRegen(power) * 3F;
                case 3:
                    return super.getStaminaRegen(power) * 2.5F;
                case 4:
                    return super.getStaminaRegen(power) * 2F;
                case 5:
                    return super.getStaminaRegen(power) * 1.5F;
                default:
                    return super.getStaminaRegen(power) * 0.75F;
            }
        }
        else {
            return super.getStaminaRegen(power);
        }
    }

    @Override
    public ResourceLocation getIconTexture(@Nullable IStandPower power) {
        if (iconTexture == null) {
            iconTexture = JojoModUtil.makeTextureLocation("power", getRegistryName().getNamespace(), getRegistryName().getPath());
        }

        if (power != null && power.getStandManifestation() instanceof RHCPEntity) {
            RHCPEntity rhcp = (RHCPEntity) power.getStandManifestation();
            iconTexture = rhcp.getPotency() > 0 ? JojoModUtil.makeTextureLocation("power", getRegistryName().getNamespace(), getRegistryName().getPath()) :
                    JojoModUtil.makeTextureLocation("power", getRegistryName().getNamespace(), getRegistryName().getPath() + "_off");
        }
        else {
            iconTexture = JojoModUtil.makeTextureLocation("power", getRegistryName().getNamespace(), getRegistryName().getPath());
        }

        if (power != null && power.getType() == this) {
            return StandSkinsManager.getInstance().getRemappedResPath(
                    manager -> manager.getStandSkin(power.getStandInstance().get()), iconTexture);
        }

         return this.iconTexture;
    }

    public static class Builder<T extends StandStats> extends AbstractBuilder<Builder<T>, T> {

        @Override
        protected Builder<T> getThis() {
            return this;
        }

        @Override
        public ElectricStandType<T> build() {
            return new ElectricStandType<>(this);
        }

    }
}