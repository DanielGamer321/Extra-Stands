package com.danielgamer321.rotp_extra_dg.client.ui.actionshud;

import com.danielgamer321.rotp_extra_dg.RotpExtraAddon;
import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.AddonStands;
import com.github.standobyte.jojo.action.ActionTarget;
import com.github.standobyte.jojo.client.ClientModSettings;
import com.github.standobyte.jojo.client.ClientUtil;
import com.github.standobyte.jojo.client.ui.BlitFloat;
import com.github.standobyte.jojo.client.ui.actionshud.ActionsOverlayGui;
import com.github.standobyte.jojo.client.ui.actionshud.ActionsOverlayGui.PositionConfig;
import com.github.standobyte.jojo.power.IPower;
import com.github.standobyte.jojo.power.IPower.PowerClassification;
import com.github.standobyte.jojo.power.impl.stand.IStandManifestation;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

import static com.github.standobyte.jojo.client.ui.actionshud.ActionsOverlayGui.noHudRender;

@SuppressWarnings("deprecation")
public class BatteryOverlayGui extends AbstractGui {
    public static final ResourceLocation BATERY_LOCATION = new ResourceLocation(RotpExtraAddon.MOD_ID, "textures/gui/battery.png");
    
    protected static BatteryOverlayGui instance = null;
    protected final Minecraft mc;
    private ActionsOverlayGui actionsOverlay;

    private static PowerClassification standPower = null;
    private IPower<?, ?> selectedPower;
    private List<IPower<?, ?>> powersPresent = new ArrayList<>();
    
    protected BatteryOverlayGui(Minecraft mc) {
        this.mc = mc;
    }

    public static void init(Minecraft mc) {
        if (instance == null) {
            try {
                instance = new BatteryOverlayGui(mc);
                MinecraftForge.EVENT_BUS.register(instance);
            }
            catch (Throwable e) {
                RotpExtraAddon.getLogger().error(e);
            }
        }
    }

    public void setActionsOverlay(ActionsOverlayGui instance) {
        this.actionsOverlay = instance;
    }

    private void powersPresent(IPower<?, ?> power) {
        if (power != null && power.hasPower()) {
            selectedPower = power;
            standPower = power.getPowerClassification();
        }
    }
    
    public static BatteryOverlayGui getInstance() {
        return instance;
    }
    
    protected ActionTarget _target;
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void render(RenderGameOverlayEvent.Pre event) {
        _target = null;
        if (noHudRender(mc)) {
            return;
        }
        RenderGameOverlayEvent.ElementType elementTypeRender = event.getType();
        
        MatrixStack matrixStack = event.getMatrixStack();
        float partialTick = event.getPartialTicks();
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        
        switch (elementTypeRender) {
        case ALL:
            RenderSystem.enableRescaleNormal();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);

            renderIconBarAtCrosshair(matrixStack, screenWidth, screenHeight, partialTick);
            
            RenderSystem.disableRescaleNormal();
            RenderSystem.disableBlend();
            break;
        default:
            break;
        }
    }
    
    protected void renderIconBarAtCrosshair(MatrixStack matrixStack, int screenWidth, int screenHeight, float partialTick) {
        int xLeft = screenWidth / 2 - 24;
        int xRight = screenWidth / 2 + 8;
        int yPos = screenHeight / 2 - 8;

        if (actionsOverlay != null && actionsOverlay.getCurrentPower() != null && actionsOverlay.getCurrentMode() == PowerClassification.STAND) {
            IStandPower standPower = (IStandPower) actionsOverlay.getCurrentPower();
            if (standPower.isActive()) {
                boolean isRHCPUser = standPower.getType() == AddonStands.RHCP.getStandType();
                if (isRHCPUser) {
                    mc.getTextureManager().bind(BATERY_LOCATION);
                    IStandManifestation stand = standPower.getStandManifestation();
                    if (stand instanceof RHCPEntity) {
                        float energyValue = ((RHCPEntity) stand).getEnergy(partialTick);
                        float potency = ((RHCPEntity) stand).getPotency();
                        if (energyValue > 0) {
                            PositionConfig hotbarsPosConfig = ClientModSettings.getSettingsReadOnly().hotbarsPosition;
                            boolean hotbarsConfig = hotbarsPosConfig == PositionConfig.TOP_LEFT || hotbarsPosConfig == PositionConfig.LEFT;
                            int xPos = hotbarsConfig ? xRight + 1 : xLeft - 1;
                            int x = hotbarsConfig ? 4 : 0;
                            int y = potency == 5 ? 80 : potency == 4 ? 60 : potency == 3 ? 40 : potency == 2 ? 20 : 0;
                            renderFilledIcon(matrixStack, xPos, yPos - 1, false, energyValue, x, 0, energyValue > 0.75 ? 90 + x :
                                    energyValue > 0.5 ? 72 + x : energyValue > 0.25 ? 54 + x : energyValue > 0.125 ? 36 + x : 18 + x, y,
                                    18, 18,0xFFFFFF);
                        }
                    }
                }
            }
        }
    }

    protected void renderFilledIcon(MatrixStack matrixStack, int x, int y, boolean translucent, float fill,
                                    int texX, int texY, int fillTexX, int fillTexY, int texWidth, int texHeight, int color) {
        blit(matrixStack, x, y, texX, texY, texWidth, texHeight);
        float[] rgb = ClientUtil.rgb(color);
        float alpha = 1.0F;
        if (translucent) {
            for (int i = 0; i < 3; i++) {
                rgb[i] *= 0.5F;
            }
            alpha = 0.75F;
        }
        RenderSystem.color4f(rgb[0], rgb[1], rgb[2], alpha);
        float px = 18F * fill;
        blitFloat(matrixStack, x, y + texHeight - px, fillTexX, fillTexY + texHeight - px, texWidth, px);
        if (translucent) {
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    protected void blitFloat(MatrixStack pMatrixStack, float pX, float pY,
                             float pUOffset, float pVOffset, float pUWidth, float pVHeight) {
        BlitFloat.blitFloat(pMatrixStack,
                pX, pY, this.getBlitOffset(),
                pUOffset, pVOffset, pUWidth, pVHeight, 256, 256);
    }
}
