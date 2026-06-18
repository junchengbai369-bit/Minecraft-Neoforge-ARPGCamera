package com.arpgcamera.client.input;

import com.arpgcamera.api.MouseWorldHit;
import com.arpgcamera.client.mouse.MouseWorldService;
import com.arpgcamera.config.ArpgCameraClientConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;

import java.util.Optional;

public final class ClickMoveController {
    private ClickMoveController() {
    }

    public static void clientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!isAvailable(minecraft)) {
            stopClickSprint(minecraft.player);
            ClickMoveState.clear();
        }
    }

    public static void mouseButtonPre(InputEvent.MouseButton.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!isAvailable(minecraft)
                || event.getAction() != InputConstants.PRESS
                || event.getButton() != ArpgCameraClientConfig.CLICK_TO_MOVE_BUTTON.get().glfwButton()) {
            return;
        }

        Optional<Vec3> target = resolveTarget();
        if (target.isEmpty()) {
            return;
        }

        ClickMoveState.setTarget(target.get());
        event.setCanceled(true);
    }

    public static boolean hasKeyboardMovement(net.minecraft.client.player.Input input) {
        return input.up || input.down || input.left || input.right;
    }

    public static boolean isAvailable(Minecraft minecraft) {
        return ArpgCameraClientConfig.ENABLED.get()
                && ArpgCameraClientConfig.CLICK_TO_MOVE_ENABLED.get()
                && ArpgCameraClientConfig.RELEASE_MOUSE_IN_ARPG_MODE.get()
                && minecraft.level != null
                && minecraft.player != null
                && minecraft.screen == null;
    }

    public static void stopClickSprint(LocalPlayer player) {
        if (player != null && ClickMoveState.sprinting()) {
            player.setSprinting(false);
        }
        ClickMoveState.setSprinting(false);
    }

    private static Optional<Vec3> resolveTarget() {
        Optional<MouseWorldHit> blockHit = MouseWorldService.getBlockHit();
        if (blockHit.isPresent()) {
            return Optional.of(blockHit.get().position());
        }
        return MouseWorldService.getGroundHit().map(MouseWorldHit::position);
    }
}
