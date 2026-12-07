package com.danielgamer321.rotp_extra_dg.client.render.entity.renderer.stand.layer;

import com.danielgamer321.rotp_extra_dg.RotpExtraAddon;
import com.danielgamer321.rotp_extra_dg.client.render.entity.model.stand.RHCPModel;
import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.github.standobyte.jojo.client.ClientUtil;
import com.github.standobyte.jojo.client.ResourcePathChecker;
import com.github.standobyte.jojo.client.render.entity.renderer.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.render.entity.renderer.stand.layer.StandModelLayerRenderer;
import com.github.standobyte.jojo.client.standskin.StandSkinsManager;

import net.minecraft.util.ResourceLocation;

import java.util.Optional;

public class RHCPGlowLayer extends StandModelLayerRenderer<RHCPEntity, RHCPModel> {
    private final ResourcePathChecker texturePathCheck;
    private static final ResourceLocation textureGlow = new ResourceLocation(RotpExtraAddon.MOD_ID, "textures/entity/stand/glow/rhcp.png");;

    public RHCPGlowLayer(StandEntityRenderer<RHCPEntity, RHCPModel> entityRenderer) {
        this(entityRenderer, null);
    }

    protected RHCPGlowLayer(StandEntityRenderer<RHCPEntity, RHCPModel> entityRenderer, RHCPModel model) {
        super(entityRenderer, model == null, model, textureGlow);
        this.texturePathCheck = ResourcePathChecker.getOrCreate(texture);
    }
    
    @Override
    public ResourceLocation getLayerTexture(Optional<ResourceLocation> standSkin) {
        return skinContainsGlow(standSkin).orElse(StandSkinsManager.getInstance()
                .getRemappedResPath(manager -> manager.getStandSkin(standSkin), textureGlow));
    }
    
    @Override
    public int getPackedLight(int packedLight) {
        return ClientUtil.MAX_MODEL_LIGHT;
    }
    
    private Optional<ResourceLocation> skinContainsGlow(Optional<ResourceLocation> standSkin) {
        if (!standSkin.isPresent()) {
            return Optional.empty();
        }
        return StandSkinsManager.getInstance()
                .getStandSkin(standSkin)
                .map(skin -> skin.getRemappedResPath(textureGlow))
                .flatMap(resource -> resource.resourceExists() ? Optional.of(resource.getPath()) : Optional.empty());
    }
    
    
    
    @Override
    public boolean shouldRender(RHCPEntity entity, Optional<ResourceLocation> standSkin) {
        if (entity != null) {
            if (entity.getPotency() >= 1) {
                return texturePathCheck.resourceExists() || skinContainsGlow(standSkin).isPresent();
            }
        }
        return false;
    }
}
