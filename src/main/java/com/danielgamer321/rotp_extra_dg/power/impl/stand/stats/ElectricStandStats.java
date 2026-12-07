package com.danielgamer321.rotp_extra_dg.power.impl.stand.stats;

import com.github.standobyte.jojo.power.impl.stand.stats.StandStats;
import net.minecraft.network.PacketBuffer;

public class ElectricStandStats extends StandStats {
    public final float maxEnergy;
    
    protected ElectricStandStats(Builder builder) {
        super(builder);
        this.maxEnergy = builder.maxEnergy;
    }
    
    protected ElectricStandStats(PacketBuffer buf) {
        super(buf);
        this.maxEnergy = buf.readFloat();
    }
    
    @Override
    public void write(PacketBuffer buf) {
        super.write(buf);
        buf.writeFloat(maxEnergy);
    }
    
    public float getMaxEnergy() {
        return maxEnergy;
    }
    
    static {
        registerFactory(ElectricStandStats.class, ElectricStandStats::new);
    }
    
    

    public static class Builder extends AbstractBuilder<Builder, ElectricStandStats> {
        private float maxEnergy = 4000;

        @Override
        public Builder power(double powerBase, double powerMax) {
            return super.power(powerBase, powerMax <= powerBase ? 18.0 : powerMax);
        }

        @Override
        public Builder speed(double speedBase, double speedMax) {
            return super.speed(speedBase, speedMax <= speedBase ? 18.0 : speedMax);
        }

        public Builder maxEnergy(float maxEnergy) {
            maxEnergy = maxEnergy < 4000 ? 4000 : maxEnergy;
            this.maxEnergy = maxEnergy;
            return getThis();
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        @Override
        protected ElectricStandStats createStats() {
            return new ElectricStandStats(this);
        }
    }
}
