package com.danielgamer321.rotp_extra_dg.init;

import com.danielgamer321.rotp_extra_dg.RotpExtraAddon;
import com.danielgamer321.rotp_extra_dg.action.stand.effect.*;
import com.github.standobyte.jojo.action.stand.effect.StandEffectType;

import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;

@Mod.EventBusSubscriber(modid = RotpExtraAddon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class InitStandEffects {
    public static final DeferredRegister<StandEffectType<?>> STAND_EFFECTS = DeferredRegister.create(
            (Class<StandEffectType<?>>) ((Class<?>) StandEffectType.class), RotpExtraAddon.MOD_ID);

    public static final RegistryObject<StandEffectType<JJFGravityRemovedEffect>> GRAVITY_REMOVED = STAND_EFFECTS.register("gravity_removed",
            () -> new StandEffectType<>(JJFGravityRemovedEffect::new));
}
