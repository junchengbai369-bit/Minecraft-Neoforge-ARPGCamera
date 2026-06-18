package com.arpgcamera.client.debug;

import com.arpgcamera.api.ArpgCameraApi;
import com.arpgcamera.api.CameraSnapshot;
import com.arpgcamera.api.MouseWorldHit;
import com.arpgcamera.api.MouseWorldRay;
import com.arpgcamera.client.camera.ArpgCameraController;
import com.arpgcamera.client.input.ArpgMovementState;
import com.arpgcamera.config.ArpgCameraClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.Optional;

public final class ArpgDebugOverlay {
    private ArpgDebugOverlay() {
    }

    public static void render(GuiGraphics guiGraphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!ArpgCameraClientConfig.DEBUG_OVERLAY.get() || minecraft.player == null) {
            return;
        }

        int y = 6;
        y = draw(guiGraphics, "ARPG Camera", y);
        Optional<CameraSnapshot> snapshot = ArpgCameraApi.getCameraSnapshot();
        if (snapshot.isPresent()) {
            CameraSnapshot camera = snapshot.get();
            y = draw(guiGraphics, "projection=" + camera.projectionMode() + " control=" + camera.controlMode(), y);
            y = draw(guiGraphics, String.format("yaw=%.2f pitch=%.2f distance=%.2f", camera.yaw(), camera.pitch(), camera.distance()), y);
            y = draw(guiGraphics, String.format("fov=%.2f orthoHeight=%.2f", camera.perspectiveFov(), camera.orthoHeight()), y);
        } else {
            y = draw(guiGraphics, "camera=<empty>", y);
        }

        Optional<MouseWorldRay> ray = ArpgCameraApi.getMouseRay();
        y = draw(guiGraphics, ray.map(value -> "ray=" + shortVec(value.origin()) + " -> " + shortVec(value.direction())).orElse("ray=<empty>"), y);

        Optional<MouseWorldHit> ground = ArpgCameraApi.getMouseGroundHit();
        y = draw(guiGraphics, ground.map(value -> "ground=" + shortVec(value.position())).orElse("ground=<empty>"), y);

        y = draw(guiGraphics, String.format("move active=%s cameraYaw=%.2f targetYaw=%.2f", ArpgMovementState.hasMovement(), ArpgMovementState.cameraYaw(), ArpgMovementState.targetYaw()), y);
        y = draw(guiGraphics, String.format("moveDir=%s input=(forward %.2f, left %.2f)", shortVec(ArpgMovementState.desiredWorldDirection()), ArpgMovementState.forwardImpulse(), ArpgMovementState.leftImpulse()), y);

        Optional<ArpgCameraController.DebugInfo> debug = ArpgCameraController.getDebugInfo();
        if (debug.isPresent()) {
            ArpgCameraController.DebugInfo info = debug.get();
            y = draw(guiGraphics, "target=" + shortVec(info.targetPosition()), y);
            y = draw(guiGraphics, "desired=" + shortVec(info.desiredCameraPosition()), y);
            y = draw(guiGraphics, "final=" + shortVec(info.finalCameraPosition()), y);
            y = draw(guiGraphics, "cameraBlock=" + info.cameraBlockPos() + " solid=" + info.insideSolidBlock(), y);
            y = draw(guiGraphics, "obstruction=" + (info.hasObstruction() ? shortVec(info.obstructionHitPosition()) : "<none>"), y);
            y = draw(guiGraphics, "look=" + shortVec(info.lookDir()), y);
            y = draw(guiGraphics, "cameraToTarget=" + shortVec(info.cameraToTarget()), y);
            draw(guiGraphics, String.format("dot=%.4f dim=%s player=%s", info.dot(), info.dimension(), shortVec(info.playerPosition())), y);
        }
    }

    private static int draw(GuiGraphics guiGraphics, String text, int y) {
        guiGraphics.drawString(Minecraft.getInstance().font, text, 6, y, 0xFFFFFFFF, true);
        return y + 10;
    }

    private static String shortVec(net.minecraft.world.phys.Vec3 vec) {
        return String.format("(%.2f, %.2f, %.2f)", vec.x, vec.y, vec.z);
    }
}
