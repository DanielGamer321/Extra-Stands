package com.danielgamer321.rotp_extra_dg.client;

import com.danielgamer321.rotp_extra_dg.entity.stand.stands.RHCPEntity;
import com.danielgamer321.rotp_extra_dg.init.AddonStands;
import com.danielgamer321.rotp_extra_dg.init.InitEffects;
import com.github.standobyte.jojo.action.Action;
import com.github.standobyte.jojo.action.player.ContinuousActionInstance;
import com.github.standobyte.jojo.capability.entity.power.StandCapProvider;
import com.github.standobyte.jojo.client.ControllerStand;
import com.github.standobyte.jojo.client.ui.actionshud.ActionsOverlayGui;
import com.github.standobyte.jojo.entity.stand.StandEntity;
import com.github.standobyte.jojo.init.ModEntityTypes;
import com.github.standobyte.jojo.network.PacketManager;
import com.github.standobyte.jojo.network.packets.fromclient.ClOnLeapPacket;
import com.github.standobyte.jojo.power.IPower;
import com.github.standobyte.jojo.power.impl.nonstand.INonStandPower;
import com.github.standobyte.jojo.power.impl.stand.IStandManifestation;
import com.github.standobyte.jojo.power.impl.stand.IStandPower;
import com.github.standobyte.jojo.util.mc.CollisionUtil;
import com.github.standobyte.jojo.util.mc.MCUtil;
import com.github.standobyte.jojo.util.mod.IPlayerLeap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.MovementInput;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Optional;

public class InputHandler {
    private static InputHandler instance = null;

    private Minecraft mc;
    private ActionsOverlayGui actionsOverlay;
    private IStandPower standPower;
    private INonStandPower nonStandPower;

    private InputHandler(Minecraft mc) {
        this.mc = mc;
    }

    public static void init(Minecraft mc) {
        if (instance == null) {
            instance = new InputHandler(mc);
            MinecraftForge.EVENT_BUS.register(instance);
        }
    }

    public static InputHandler getInstance() {
        return instance;
    }

    public boolean isControllingStand() {
        return ControllerStand.getInstance().isControllingStand();
    }

    public void setActionsOverlay(ActionsOverlayGui instance) {
        this.actionsOverlay = instance;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onInputUpdate(InputUpdateEvent event) {
        MovementInput input = event.getMovementInput();

        boolean slowedDown = slowDownFromHeldAction(mc.player, input, standPower);
        slowedDown = slowDownFromHeldAction(mc.player, input, nonStandPower) || slowedDown;
        slowedDown = slowDownFromStandEntity(mc.player, input) || slowedDown;
        slowedDown = slowDownFromContinuousAction(mc.player, input) || slowedDown;
        slowedDown = actionsOverlay.isPlayerOutOfBreath() && slowDown(mc.player, input, 0.8F) || slowedDown;

        if (mc.player != null && !mc.player.isFallFlying()) {
            IPower<?, ?> power = actionsOverlay.getCurrentPower();
            if (power instanceof IStandPower) {
                IStandPower stand = (IStandPower) power;
                if (stand.getType() == AddonStands.RHCP.getStandType() && power.canLeap() && !slowedDown &&
                        stand.isActive() && stand.getStandManifestation() instanceof RHCPEntity) {
                    Entity playerVehicle = mc.player.getVehicle();
                    boolean onGround = false;
                    if (playerVehicle != null && playerVehicle.getType() != ModEntityTypes.ROAD_ROLLER.get()) {
                        onGround = playerVehicle.isOnGround()
                                || playerVehicle.getType() == ModEntityTypes.LEAVES_GLIDER.get()
                                && CollisionUtil.collide(playerVehicle, new Vector3d(0, -1, 0)).y > -1;
                    }
                    onGround |= mc.player.isOnGround();

                    boolean groundLeap = onGround && (mc.player.isPassenger() || input.shiftKeyDown) && input.jumping;

                    if (groundLeap) {
                        float leapStrength = power.leapStrength();
                        if (leapStrength > 0) {
                            if (!mc.player.isPassenger()) {
                                input.shiftKeyDown = false;
                            }
                            input.jumping = false;

                            Entity entity = playerVehicle != null ? playerVehicle : mc.player;
                            PacketManager.sendToServer(new ClOnLeapPacket(power.getPowerClassification()));
                            RHCPEntity rhcp = (RHCPEntity) stand.getStandManifestation();
                            rhcp.consumeEnergy(250, 125, true);
                            IPlayerLeap.onLeapFixWrongMovement(mc.player);
                            if (groundLeap) {
                                MCUtil.leap(entity, leapStrength);
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean slowDownFromStandEntity(PlayerEntity player, MovementInput input) {
        if (standPower == null) return false;
        IStandManifestation stand = standPower.getStandManifestation();
        if (stand instanceof StandEntity) {
            StandEntity standEntity = (StandEntity) stand;
            float speed = standEntity.getUserWalkSpeed();
            return slowDown(player, input, speed);
        }
        return false;
    }

    private boolean slowDownFromHeldAction(PlayerEntity player, MovementInput input, IPower<?, ?> power) {
        if (power == null) return false;
        Action<?> heldAction = power.getHeldAction();
        if (heldAction != null) {
            float speed = heldAction.getHeldWalkSpeed();
            return slowDown(player, input, speed);
        }
        return false;
    }

    private boolean slowDownFromContinuousAction(PlayerEntity player, MovementInput input) {
        Optional<ContinuousActionInstance<?, ?>> action = ContinuousActionInstance.getCurrentAction(player);
        if (action.isPresent()) {
            float speed = action.get().getWalkSpeed();
            return slowDown(player, input, speed);
        }
        return false;
    }

    private boolean slowDown(PlayerEntity player, MovementInput input, float speed) {
        if (speed < 1.0F) {
            input.leftImpulse *= speed;
            input.forwardImpulse *= speed;
            player.setSprinting(false);
            KeyBinding.set(mc.options.keySprint.getKey(), false);
            if (speed == 0) {
                input.jumping = false;
            }
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public void handleKeyBindings(TickEvent.ClientTickEvent event) {
        if (mc.overlay != null || (mc.screen != null && !mc.screen.passEvents) || mc.level == null || mc.player.isSpectator()) {
            return;
        }

        if (event.phase == TickEvent.Phase.START) {
            tickEffects();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void MovementInputlock(InputUpdateEvent event) {
        if (InitEffects.isLocked(mc.player)) {
            MovementInput input = event.getMovementInput();
            if (!isControllingStand()) {
                input.forwardImpulse = 0;
                input.leftImpulse = 0;
                input.jumping = false;
                input.up = false;
                input.down = false;
                input.right = false;
                input.left = false;
            }
            if (InitEffects.shiftLocked(mc.player) && (!isControllingStand() ||
                    mc.player.hasEffect(InitEffects.TRANSPORT_LOCKED.get()))) {
                input.shiftKeyDown = false;
            }
        }
    }

    private boolean wasStunned = false;
    private double prevSensitivity = 0.5;
    private static final double ZERO_SENSITIVITY = -1.0 / 3.0;
    @SubscribeEvent
    public void setMouseSensitivity(TickEvent.ClientTickEvent event) {
        if (mc.player == null) {
            if (mc.options.sensitivity <= ZERO_SENSITIVITY) {
                mc.options.sensitivity = prevSensitivity;
            }
            return;
        }

        if (mc.player.hasEffect(InitEffects.LOCKED_HELMET.get()) && !isControllingStand()) {
            if (!wasStunned) {
                prevSensitivity = mc.options.sensitivity;
                wasStunned = true;
            }
            mc.options.sensitivity = ZERO_SENSITIVITY;
            return;
        }
        else if (wasStunned) {
            mc.options.sensitivity = prevSensitivity;
            wasStunned = false;
        }
    }

    private boolean mouseButtonsLocked = false;
    private InputMappings.Input lmbKey;
    private InputMappings.Input rmbKey;
    private InputMappings.Input helpKey;

    public void mouseButtonsLockedTick() {
        if (!mouseButtonsLocked) {
            helpKey = mc.options.keySpectatorOutlines.getDefaultKey();
            lmbKey = mc.options.keyAttack.getKey();
            rmbKey = mc.options.keyUse.getKey();
            mouseButtonsLocked = true;
        }

        if (mc.options.keyAttack.getKey() != helpKey || mc.options.keyUse.getKey() != helpKey) {
            if (mc.player.hasEffect(InitEffects.LOCKED_OFF_HAND.get())) {
                mc.options.keyUse.setKey(helpKey);
            }
            if (mc.player.hasEffect(InitEffects.LOCKED_MAIN_HAND.get())) {
                mc.options.keyAttack.setKey(helpKey);
            }
            KeyBinding.resetMapping();
        }
    }

    public void mouseButtonsLockedEnd() {
        if (mouseButtonsLocked) {
            mc.options.keyAttack.setKey(lmbKey);
            mc.options.keyUse.setKey(rmbKey);
            mouseButtonsLocked = false;
            KeyBinding.resetMapping();
        }
    }

    private boolean ItemButtonsLocked = false;
    private InputMappings.Input swapKey;
    private InputMappings.Input dropKey;
    private InputMappings.Input nonStandModeKey;

    public void ItemButtonsLockedTick() {
        if (!ItemButtonsLocked) {
            helpKey = mc.options.keySpectatorOutlines.getDefaultKey();
            swapKey = mc.options.keySwapOffhand.getKey();
            dropKey = mc.options.keyDrop.getKey();
            nonStandModeKey = com.github.standobyte.jojo.client.InputHandler.getInstance().nonStandMode.getKey();
            ItemButtonsLocked = true;
        }

        if (mc.options.keySwapOffhand.getKey() != helpKey || mc.options.keyDrop.isDown()) {
            if (mc.player.hasEffect(InitEffects.LOCKED_MAIN_HAND.get())) {
                mc.options.keyDrop.setKey(helpKey);
            }
            com.github.standobyte.jojo.client.InputHandler.getInstance().nonStandMode.setKey(helpKey);
            mc.options.keySwapOffhand.setKey(helpKey);
            KeyBinding.resetMapping();
        }
    }

    public void ItemButtonsLockedEnd() {
        if (ItemButtonsLocked) {
            mc.options.keySwapOffhand.setKey(swapKey);
            mc.options.keyDrop.setKey(dropKey);
            com.github.standobyte.jojo.client.InputHandler.getInstance().nonStandMode.setKey(nonStandModeKey);
            ItemButtonsLocked = false;
            KeyBinding.resetMapping();
        }
    }

    private boolean inventoryButtonLocked = false;
    private InputMappings.Input inventory;

    public void inventoryButtonLockedTick() {
        if (!inventoryButtonLocked) {
            helpKey = mc.options.keySpectatorOutlines.getDefaultKey();
            inventory = mc.options.keyInventory.getKey();
            inventoryButtonLocked = true;
        }

        if (mc.options.keyInventory.getKey() != helpKey) {
            mc.options.keyInventory.setKey(helpKey);
            KeyBinding.resetMapping();
        }
    }

    public void inventoryButtonLockedEnd() {
        if (inventoryButtonLocked) {
            mc.options.keyInventory.setKey(inventory);
            inventoryButtonLocked = false;
            KeyBinding.resetMapping();
        }
    }

    private void tickEffects() {
        if (mc.player != null && InitEffects.lockedArms(mc.player)) {
            ActionsOverlayGui overlay = ActionsOverlayGui.getInstance();
            if (IPower.PowerClassification.NON_STAND == overlay.getCurrentMode()) {
                if (mc.player.getCapability(StandCapProvider.STAND_CAP).map(cap -> cap.hasPower()).orElse(false)) {
                    overlay.setMode(IPower.PowerClassification.STAND);
                }
                else {
                    overlay.setMode(null);
                }
            }
            if (!isControllingStand() || IPower.PowerClassification.STAND != overlay.getCurrentMode()) {
                mouseButtonsLockedTick();
            }
            else {
                mouseButtonsLockedEnd();
            }
            ItemButtonsLockedTick();
        }
        else {
            mouseButtonsLockedEnd();
            ItemButtonsLockedEnd();
        }
        if (mc.player != null && InitEffects.lockedInventory(mc.player)) {
            inventoryButtonLockedTick();
        }
        else {
            inventoryButtonLockedEnd();
        }
    }
}
