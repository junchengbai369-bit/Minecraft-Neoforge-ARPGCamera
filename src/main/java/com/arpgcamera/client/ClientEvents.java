package com.arpgcamera.client;

import com.arpgcamera.client.debug.ArpgDebugOverlay;
import com.arpgcamera.client.input.ClickMoveController;
import com.arpgcamera.client.input.ClickMoveTargetRenderer;
import com.arpgcamera.client.input.ArpgInputController;
import com.arpgcamera.client.input.ArpgMovementController;
import com.arpgcamera.client.mouse.ArpgMouseTargetController;
import com.arpgcamera.client.projection.ArpgProjectionController;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        ArpgInputController.clientTick();
        ClickMoveController.clientTick();
    }

    @SubscribeEvent
    public static void onClientTickPost(ClientTickEvent.Post event) {
        ArpgMovementController.clientTickPost();
        ArpgMouseTargetController.clientTick();
    }

    @SubscribeEvent
    public static void onMovementInputUpdate(MovementInputUpdateEvent event) {
        ArpgMovementController.movementInputUpdate(event);
    }

    @SubscribeEvent
    public static void onMouseButtonPre(InputEvent.MouseButton.Pre event) {
        ClickMoveController.mouseButtonPre(event);
    }

    @SubscribeEvent
    public static void onInteractionKeyMapping(InputEvent.InteractionKeyMappingTriggered event) {
        if (ArpgInputController.shouldKeepMouseReleased() && event.isAttack()) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        ArpgProjectionController.computeFov(event);
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        ArpgDebugOverlay.render(event.getGuiGraphics());
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        ClickMoveTargetRenderer.render(event);
    }
}
