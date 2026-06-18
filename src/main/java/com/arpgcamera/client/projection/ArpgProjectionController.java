package com.arpgcamera.client.projection;

import com.arpgcamera.config.ArpgCameraClientConfig;
import com.arpgcamera.config.ProjectionMode;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;

public final class ArpgProjectionController {
    private ArpgProjectionController() {
    }

    public static void computeFov(ViewportEvent.ComputeFov event) {
        if (ArpgCameraClientConfig.ENABLED.get()
                && ArpgCameraClientConfig.PROJECTION_MODE.get() == ProjectionMode.PERSPECTIVE) {
            event.setFOV(ArpgCameraClientConfig.PERSPECTIVE_FOV.get());
        }
    }

    public static boolean shouldUseOrthographic() {
        Minecraft minecraft = Minecraft.getInstance();
        return ArpgCameraClientConfig.ENABLED.get()
                && ArpgCameraClientConfig.PROJECTION_MODE.get() == ProjectionMode.ORTHOGRAPHIC
                && minecraft.level != null
                && minecraft.player != null;
    }

    public static Matrix4f createOrthographicMatrix() {
        Minecraft minecraft = Minecraft.getInstance();
        int width = Math.max(1, minecraft.getWindow().getWidth());
        int height = Math.max(1, minecraft.getWindow().getHeight());
        double aspect = (double) width / (double) height;
        double orthoHeight = ArpgCameraClientConfig.ORTHO_HEIGHT.get();
        double orthoWidth = orthoHeight * aspect;

        float left = (float) (-orthoWidth * 0.5D);
        float right = (float) (orthoWidth * 0.5D);
        float bottom = (float) (-orthoHeight * 0.5D);
        float top = (float) (orthoHeight * 0.5D);
        return new Matrix4f().setOrtho(left, right, bottom, top, 0.05F, 4096.0F);
    }
}
