package com.danielgamer321.rotp_extra_dg.client.render.entity.renderer.stand;

import com.danielgamer321.rotp_extra_dg.RotpExtraAddon;
import com.danielgamer321.rotp_extra_dg.client.render.entity.model.stand.RHCPModel;
import com.danielgamer321.rotp_extra_dg.client.render.entity.renderer.stand.layer.RHCPGlowLayer;
import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.github.standobyte.jojo.client.render.entity.model.stand.StandModelRegistry;
import com.github.standobyte.jojo.client.render.entity.renderer.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.standskin.StandSkinsManager;

import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

import java.util.Optional;

public class RHCPRenderer extends StandEntityRenderer<RHCPEntity, RHCPModel> {
    private static final ResourceLocation on = new ResourceLocation(RotpExtraAddon.MOD_ID, "textures/entity/stand/rhcp.png");
    private static final ResourceLocation off = new ResourceLocation(RotpExtraAddon.MOD_ID, "textures/entity/stand/rhcp_off.png");
    private static ResourceLocation currentTexture = on;

    public RHCPRenderer(EntityRendererManager renderManager) {
        super(renderManager,
                StandModelRegistry.registerModel(new ResourceLocation(RotpExtraAddon.MOD_ID, "rhcp"), RHCPModel::new),
                new ResourceLocation(RotpExtraAddon.MOD_ID, "textures/entity/stand/rhcp_off.png"), 0);
        addLayer(new RHCPGlowLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(RHCPEntity entity) {
        if (entity.getPotency() == 0) {
            currentTexture = off;
        }
        else {
            currentTexture = on;
        }
        return super.getTextureLocation(entity);
    }

    @Override
    public ResourceLocation getTextureLocation(Optional<ResourceLocation> standSkin) {
        return StandSkinsManager.getInstance()
                .getRemappedResPath(manager -> manager.getStandSkin(standSkin), currentTexture);
    }

    @Override
    protected boolean isBodyVisible(RHCPEntity entity) {
        return super.isBodyVisible(entity) && !entity.canTravel();
    }
}
