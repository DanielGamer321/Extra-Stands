package com.danielgamer321.rotp_extra_dg.client.particle;

import com.github.standobyte.jojo.entity.stand.StandEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.math.MathHelper;

import javax.annotation.Nullable;

public class RHCPParticle extends SpriteTexturedParticle {
    private final IAnimatedSprite sprites;
    private final Entity entity;
    
    private RHCPParticle(ClientWorld world, @Nullable Entity entity, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, IAnimatedSprite pSprites) {
        super(world, x, y, z, xSpeed, ySpeed, zSpeed);
        this.entity = entity instanceof StandEntity ? entity : null;
        this.sprites = pSprites;
        this.xd *= (double)0.1F;
        this.yd *= (double)0.1F;
        this.zd *= (double)0.1F;
        this.rCol = 1;
        this.gCol = 0;
        this.bCol = 0;
        this.quadSize *= 0.75F * 0.5F;
        int i = (int)(8.0D / (Math.random() * 0.8D + 0.2D));
        this.lifetime = (int)Math.max((float)i * 0.5F, 1.0F);
        this.setSpriteFromAge(pSprites);
    }

    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public float getQuadSize(float pScaleFactor) {
        return this.quadSize * MathHelper.clamp(((float)this.age + pScaleFactor) / (float)this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void render(IVertexBuilder vertexBuilder, ActiveRenderInfo camera, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.cameraEntity != null && mc.cameraEntity == entity && mc.options.getCameraType() == PointOfView.FIRST_PERSON) {
            return;
        }
        super.render(vertexBuilder, camera, partialTick);
    }

    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.setSpriteFromAge(this.sprites);
            this.move(this.xd, this.yd, this.zd);
            if (this.y == this.yo) {
                this.xd *= 1.1D;
                this.zd *= 1.1D;
            }

            this.xd *= (double)0.96F;
            this.yd *= (double)0.96F;
            this.zd *= (double)0.96F;
            if (this.onGround) {
                this.xd *= (double)0.7F;
                this.zd *= (double)0.7F;
            }

        }
    }


    public static RHCPParticle createCustomParticle(IAnimatedSprite sprites, ClientWorld world, Entity entity, double x, double y, double z) {
        RHCPParticle particle = new RHCPParticle(world, entity, x, y, z, 0, 0, 0, sprites);
        return particle;
    }

    public static class Factory implements IParticleFactory<BasicParticleType> {
        private final IAnimatedSprite sprite;

        public Factory(IAnimatedSprite sprite) {
            this.sprite = sprite;
        }

        @Override
        public Particle createParticle(BasicParticleType type, ClientWorld world, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            RHCPParticle particle = new RHCPParticle(world, null, x, y, z, xSpeed, ySpeed, zSpeed, sprite);
            particle.pickSprite(sprite);
            return particle;
        }
    }

}
