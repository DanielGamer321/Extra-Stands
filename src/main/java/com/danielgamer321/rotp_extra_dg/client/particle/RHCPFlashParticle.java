package com.danielgamer321.rotp_extra_dg.client.particle;

import com.github.standobyte.jojo.client.ClientUtil;
import com.github.standobyte.jojo.client.standskin.StandSkinsManager;
import com.github.standobyte.jojo.entity.stand.StandEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;

import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.math.MathHelper;

import javax.annotation.Nullable;

public class RHCPFlashParticle extends SpriteTexturedParticle {
    private final IAnimatedSprite sprite;
    
    private RHCPFlashParticle(ClientWorld world, @Nullable Entity entity, double x, double y, double z, IAnimatedSprite pSprite) {
        super(world, x, y, z);
        this.sprite = pSprite;
        if (entity instanceof StandEntity && ((StandEntity) entity).getUserPower() != null) {
            this.setColor(StandSkinsManager.getUiColor(((StandEntity) entity).getUserPower()));
        }
        this.lifetime = 5;
        this.setSpriteFromAge(pSprite);
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public void setColor(int color) {
        int[] rgb = ClientUtil.rgbInt(color);
        super.setColor((float) rgb[0] / 255, (float) rgb[1] / 255, (float) rgb[2] / 255);
    }
    
    @Override
    protected int getLightColor(float partialTick) {
        return ClientUtil.MAX_MODEL_LIGHT;
    }

    @Override
    public void render(IVertexBuilder pBuffer, ActiveRenderInfo pRenderInfo, float pPartialTicks) {
        this.setAlpha(0.6F - ((float)this.age + pPartialTicks - 1.0F) * 0.25F * 0.5F);
        super.render(pBuffer, pRenderInfo, pPartialTicks);
    }

    @Override
    public float getQuadSize(float pScaleFactor) {
        return 7.1F * MathHelper.sin(((float)this.age + pScaleFactor - 1.0F) * 0.25F * (float)Math.PI);
    }


    public static RHCPFlashParticle createFlash(IAnimatedSprite sprites, ClientWorld world, Entity entity, double x, double y, double z) {
        RHCPFlashParticle particle = new RHCPFlashParticle(world, entity, x, y, z, sprites);
        return particle;
    }

    public static class Factory implements IParticleFactory<BasicParticleType> {
        private final IAnimatedSprite spriteSet;

        public Factory(IAnimatedSprite sprite) {
            this.spriteSet = sprite;
        }

        @Override
        public Particle createParticle(BasicParticleType type, ClientWorld world, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            RHCPFlashParticle particle = new RHCPFlashParticle(world, null, x, y, z, spriteSet);
            particle.pickSprite(spriteSet);
            return particle;
        }
    }

}
