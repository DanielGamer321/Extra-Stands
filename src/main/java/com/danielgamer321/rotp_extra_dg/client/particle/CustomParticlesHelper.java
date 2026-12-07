package com.danielgamer321.rotp_extra_dg.client.particle;

import com.danielgamer321.rotp_extra_dg.init.InitParticles;
import com.github.standobyte.jojo.util.mc.reflection.ClientReflection;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.settings.ParticleStatus;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

public abstract class CustomParticlesHelper {
    
    private static final Map<ResourceLocation, IAnimatedSprite> SPRITE_SETS = new HashMap<>();
    
    public static void saveSprites(Minecraft mc) {
        Map<ResourceLocation, ? extends IAnimatedSprite> spritesMap = ClientReflection.getSpriteSets(mc.particleEngine);
        CustomParticlesHelper.saveSprites(spritesMap, InitParticles.RHCP_PARTICLE.get());
        CustomParticlesHelper.saveSprites(spritesMap, InitParticles.RHCP_FLASH.get());
    }
    
    public static IAnimatedSprite getSavedSpriteSet(ParticleType<?> particleType) {
        return SPRITE_SETS.get(ForgeRegistries.PARTICLE_TYPES.getKey(particleType));
    }
    
    private static void saveSprites(Map<ResourceLocation, ? extends IAnimatedSprite> sprites, ParticleType<?> particleType) {
        ResourceLocation key = ForgeRegistries.PARTICLE_TYPES.getKey(particleType);
        SPRITE_SETS.put(key, sprites.get(key));
    }
    
    public static void createRedstoneParticle(IParticleData type, Entity entity, double x, double y, double z) {
        IAnimatedSprite sprite = getSavedSpriteSet(type.getType());
        if (sprite != null) {
            RHCPParticle particle = RHCPParticle.createCustomParticle(
                    sprite, Minecraft.getInstance().level, entity, x, y, z);
            addParticle(particle, new Vector3d(x, y, z), false, false);
        }
        else {
            Minecraft.getInstance().level.addParticle(type, x, y, z, 0, 0, 0);
        }
    }

    public static void createRHCPFlash(IParticleData type, Entity user, double x, double y, double z) {
        IAnimatedSprite sprite = getSavedSpriteSet(type.getType());
        if (sprite != null) {
            RHCPFlashParticle particle = RHCPFlashParticle.createFlash(
                    sprite, Minecraft.getInstance().level, user, x, y, z);
            addParticle(particle, new Vector3d(x, y, z), false, false);
        }
        else {
            Minecraft.getInstance().level.addParticle(type, x, y, z, 0, 0, 0);
        }
    }

    public static void createParticlesEmitter(Entity entity, IParticleData type, int ticks) {
        Minecraft.getInstance().particleEngine.createTrackingEmitter(entity, type, ticks);
    }
    
    public static boolean addParticle(Particle particle, Vector3d particlePos, boolean overrideLimiter, boolean alwaysVisible) {
        Minecraft mc = Minecraft.getInstance();
        ActiveRenderInfo activerenderinfo = mc.gameRenderer.getMainCamera();
        if (activerenderinfo.isInitialized() && mc.particleEngine != null && activerenderinfo.getPosition().distanceToSqr(particlePos) < 1024.0D) {
            if (alwaysVisible || calculateParticleLevel(mc, mc.level, alwaysVisible) != ParticleStatus.MINIMAL) {
                mc.particleEngine.add(particle);
                return true;
            } 
        }
        return false;
    }
    
    private static ParticleStatus calculateParticleLevel(Minecraft mc, ClientWorld world, boolean overrideLimiter) {
        ParticleStatus status = mc.options.particles;
        if (overrideLimiter && status == ParticleStatus.MINIMAL && world.random.nextInt(10) == 0) {
            status = ParticleStatus.DECREASED;
        }

        if (status == ParticleStatus.DECREASED && world.random.nextInt(3) == 0) {
            status = ParticleStatus.MINIMAL;
        }

        return status;
    }
}
