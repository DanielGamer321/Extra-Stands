package com.danielgamer321.rotp_extra_dg.client;

import com.danielgamer321.rotp_extra_dg.RotpExtraAddon;
import com.danielgamer321.rotp_extra_dg.client.particle.CustomParticlesHelper;
import com.danielgamer321.rotp_extra_dg.client.particle.RHCPFlashParticle;
import com.danielgamer321.rotp_extra_dg.client.particle.RHCPParticle;
import com.danielgamer321.rotp_extra_dg.client.render.entity.layerrenderer.*;
import com.danielgamer321.rotp_extra_dg.client.render.entity.renderer.KWBlockRenderer;
import com.danielgamer321.rotp_extra_dg.client.render.entity.renderer.damaging.extending.*;
import com.danielgamer321.rotp_extra_dg.client.render.entity.renderer.damaging.projectile.JJFProjectileRenderer;
import com.danielgamer321.rotp_extra_dg.client.render.entity.renderer.damaging.projectile.JJFSpitRenderer;
import com.danielgamer321.rotp_extra_dg.client.render.entity.renderer.damaging.projectile.KWBlockLaunchedRenderer;
import com.danielgamer321.rotp_extra_dg.client.render.entity.renderer.damaging.projectile.KWItemRenderer;
import com.danielgamer321.rotp_extra_dg.client.render.entity.renderer.stand.*;
import com.danielgamer321.rotp_extra_dg.client.ui.actionshud.BatteryOverlayGui;
import com.danielgamer321.rotp_extra_dg.client.ui.marker.AquaNecklaceMarker;
import com.danielgamer321.rotp_extra_dg.client.ui.marker.StoneFreeBarrierDetectionMarker;
import com.danielgamer321.rotp_extra_dg.init.AddonStands;
import com.danielgamer321.rotp_extra_dg.init.InitEntities;
import com.danielgamer321.rotp_extra_dg.init.InitParticles;
import com.danielgamer321.rotp_extra_dg.init.InitStands;
import com.github.standobyte.jojo.client.playeranim.PlayerAnimationHandler;
import com.github.standobyte.jojo.client.ui.actionshud.ActionsOverlayGui;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;

import com.github.standobyte.jojo.client.ui.standstats.StandStatsRenderer;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.power.impl.stand.stats.StandStats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.entity.PlayerRenderer;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.Map;

@EventBusSubscriber(modid = RotpExtraAddon.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientInit {
    
    @SubscribeEvent
    public static void onFMLClientSetup(FMLClientSetupEvent event) {
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.KW_ITEM.get(), KWItemRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.KW_BLOCK.get(), KWBlockRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.KW_BLOCK_LAUNCHED.get(), KWBlockLaunchedRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.SF_STRING.get(), SFStringRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.SFU_STRING.get(), SFUStringRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.SFU_STRING_SWEEP.get(), SFUStringSweepRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.SFU_STRING_WHIP.get(), SFUStringWhipRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.SFU_LEAD.get(), SFULeadRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.SF_EXTENDED_PUNCH.get(), SFExtendedPunchRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.SFU_STRING_SPIKE.get(), SFUStringSpikeRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.SF_GRAPPLING_STRING.get(), SFGrapplingStringRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.SFU_GRAPPLING_STRING.get(), SFUGrapplingStringRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.SFU_BARRIER.get(), SFUBarrierRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.JJF_PROJECTILE.get(), JJFProjectileRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(InitEntities.JJF_SPIT.get(), JJFSpitRenderer::new);

        RenderingRegistry.registerEntityRenderingHandler(AddonStands.AQUA_NECKLACE.getEntityType(), AquaNecklaceRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(AddonStands.THE_HAND.getEntityType(), TheHandRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(AddonStands.RHCP.getEntityType(), RHCPRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(AddonStands.KRAFT_WORK.getEntityType(), KraftWorkRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(AddonStands.STONE_FREE.getEntityType(), StoneFreeRenderer::new);

        StandStatsRenderer.overrideCosmeticStats(
                InitStands.STAND_RHCP.getStandType().getRegistryName(),
                new StandStatsRenderer.ICosmeticStandStats() {
                    @Override
                    public double statConvertedValue(StandStatsRenderer.StandStat stat, IStandPower standData, StandStats stats, float statLeveling) {
                        switch (stat) {
                            case STRENGTH:
                                return StandStatsRenderer.ICosmeticStandStats.super.statConvertedValue(stat, standData, stats, statLeveling) -
                                        (stats.getDevPower(statLeveling) / 3);
                            case SPEED:
                                return StandStatsRenderer.ICosmeticStandStats.super.statConvertedValue(stat, standData, stats, statLeveling) -
                                        (stats.getDevAttackSpeed(statLeveling) / 3);
                            default:
                                return StandStatsRenderer.ICosmeticStandStats.super.statConvertedValue(stat, standData, stats, statLeveling);
                        }
                    }
                    @Override public String statRankLetter(StandStatsRenderer.StandStat stat, IStandPower standData, double statConvertedValue) {
                        switch (stat) {
                            case RANGE:
                                if (statConvertedValue > 6.9) {
                                    return "A";
                                }
                                else {
                                    return StandStatsRenderer.getRankFromConvertedValue(statConvertedValue);
                                }
                            default:
                                return StandStatsRenderer.getRankFromConvertedValue(statConvertedValue);
                        }
                    }
                });

        RenderingRegistry.registerEntityRenderingHandler(AddonStands.JJF.getEntityType(), JumpinJackFlashRenderer::new);
        StandStatsRenderer.overrideCosmeticStats(
                InitStands.JJF_STAND.getStandType().getRegistryName(),
                new StandStatsRenderer.ICosmeticStandStats() {
                    @Override public double statConvertedValue(StandStatsRenderer.StandStat stat, IStandPower standData, StandStats stats, float statLeveling) {
                        switch (stat) {
                            case RANGE:
                                return 4.12;
                            default:
                                return StandStatsRenderer.ICosmeticStandStats.super.statConvertedValue(stat, standData, stats, statLeveling);
                        }
                    }
                });

        event.enqueueWork(() -> {
            Minecraft mc = event.getMinecraftSupplier().get();
            
            ClientEventHandler.init(mc);
            ActionsOverlayGui.init(mc);
            BatteryOverlayGui.init(mc);
            BatteryOverlayGui.getInstance().setActionsOverlay(ActionsOverlayGui.getInstance());
            InputHandler.init(mc);
            InputHandler.getInstance().setActionsOverlay(ActionsOverlayGui.getInstance());

            Map<String, PlayerRenderer> skinMap = mc.getEntityRenderDispatcher().getSkinMap();
            addLayers(skinMap.get("default"), false);
            addLayers(skinMap.get("slim"), true);
            mc.getEntityRenderDispatcher().renderers.values().forEach(ClientInit::addLayersToEntities);

            MarkerRenderer.Handler.addRenderer(new AquaNecklaceMarker(mc));
            MarkerRenderer.Handler.addRenderer(new StoneFreeBarrierDetectionMarker(mc));

            PlayerAnimationHandler.initAnimator();
        });
    }


    @SubscribeEvent
    public static void onMcConstructor(ParticleFactoryRegisterEvent event) {
        Minecraft mc = Minecraft.getInstance();
        mc.particleEngine.register(InitParticles.RHCP_PARTICLE.get(),                RHCPParticle.Factory::new);
        mc.particleEngine.register(InitParticles.RHCP_FLASH.get(),                RHCPFlashParticle.Factory::new);

        CustomParticlesHelper.saveSprites(mc);
    }

    private static void addLayers(PlayerRenderer renderer, boolean slim) {
        addLivingLayers(renderer);
        addBipedLayers(renderer);
    }

    private static <T extends LivingEntity, M extends BipedModel<T>> void addLayersToEntities(EntityRenderer<?> renderer) {
        if (renderer instanceof LivingRenderer<?, ?>) {
            addLivingLayers((LivingRenderer<T, ?>) renderer);
            if (((LivingRenderer<?, ?>) renderer).getModel() instanceof BipedModel<?>) {
                addBipedLayers((LivingRenderer<T, M>) renderer);
            }
        }
    }

    private static <T extends LivingEntity, M extends EntityModel<T>> void addLivingLayers(LivingRenderer<T, M> renderer) {
        renderer.addLayer(new StringDecompositionLayer<>(renderer));
        renderer.addLayer(new MobiusStripLayer<>(renderer));
    }

    private static <T extends LivingEntity, M extends BipedModel<T>> void addBipedLayers(LivingRenderer<T, M> renderer) {
    }
}
