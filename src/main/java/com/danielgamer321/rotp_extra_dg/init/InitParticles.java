package com.danielgamer321.rotp_extra_dg.init;

import com.danielgamer321.rotp_extra_dg.RotpExtraAddon;

import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.ParticleType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class InitParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, RotpExtraAddon.MOD_ID);
    
    public static final RegistryObject<BasicParticleType> RHCP_PARTICLE = PARTICLES.register("rhcp_particle", () -> new BasicParticleType(false));
    public static final RegistryObject<BasicParticleType> RHCP_FLASH = PARTICLES.register("rhcp_flash", () -> new BasicParticleType(false));
}
