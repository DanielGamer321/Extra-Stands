package com.danielgamer321.rotp_extra_dg.client.render.entity.renderer.stand;

import com.danielgamer321.rotp_extra_dg.RotpExtraAddon;
import com.danielgamer321.rotp_extra_dg.client.render.entity.model.stand.JJFModel;
import com.danielgamer321.rotp_extra_dg.entity.stand.stands.JJFEntity;
import com.github.standobyte.jojo.client.render.entity.model.stand.StandModelRegistry;
import com.github.standobyte.jojo.client.render.entity.renderer.stand.StandEntityRenderer;

import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class JumpinJackFlashRenderer extends StandEntityRenderer<JJFEntity, JJFModel> {
    
    public JumpinJackFlashRenderer(EntityRendererManager renderManager) {
        super(renderManager,
                StandModelRegistry.registerModel(new ResourceLocation(RotpExtraAddon.MOD_ID, "jumpin_jack_flash"), JJFModel::new),
                new ResourceLocation(RotpExtraAddon.MOD_ID, "textures/entity/stand/jumpin_jack_flash.png"), 0);
    }
}
