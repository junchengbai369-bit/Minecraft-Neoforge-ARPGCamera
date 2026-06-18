package com.arpgcamera.client.mouse;

import com.arpgcamera.api.ArpgCameraApi;
import com.arpgcamera.api.CameraSnapshot;
import com.arpgcamera.api.MouseHitType;
import com.arpgcamera.api.MouseWorldHit;
import com.arpgcamera.api.MouseWorldRay;
import com.arpgcamera.api.ProjectionModeView;
import com.arpgcamera.config.ArpgCameraClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class MouseRaycaster {
    private MouseRaycaster() {
    }

    public static Optional<MouseWorldRay> createMouseRay() {
        Minecraft minecraft = Minecraft.getInstance();
        Optional<CameraSnapshot> snapshotOptional = ArpgCameraApi.getCameraSnapshot();
        if (minecraft.level == null || minecraft.player == null || snapshotOptional.isEmpty()) {
            return Optional.empty();
        }

        CameraSnapshot snapshot = snapshotOptional.get();
        double width = Math.max(1, minecraft.getWindow().getScreenWidth());
        double height = Math.max(1, minecraft.getWindow().getScreenHeight());
        double ndcX = (minecraft.mouseHandler.xpos() / width) * 2.0D - 1.0D;
        double ndcY = 1.0D - (minecraft.mouseHandler.ypos() / height) * 2.0D;

        Vec3 forward = Vec3.directionFromRotation(snapshot.pitch(), snapshot.yaw()).normalize();
        Vec3 worldUp = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = forward.cross(worldUp);
        if (right.lengthSqr() < 1.0E-6D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            right = right.normalize();
        }
        Vec3 up = right.cross(forward).normalize();
        double maxDistance = ArpgCameraClientConfig.MOUSE_RAY_DISTANCE.get();

        if (snapshot.projectionMode() == ProjectionModeView.ORTHOGRAPHIC) {
            double aspect = width / height;
            double halfHeight = snapshot.orthoHeight() * 0.5D;
            double halfWidth = halfHeight * aspect;
            Vec3 origin = snapshot.position()
                    .add(right.scale(ndcX * halfWidth))
                    .add(up.scale(ndcY * halfHeight));
            return Optional.of(new MouseWorldRay(origin, forward, maxDistance));
        }

        double aspect = width / height;
        double tanY = Math.tan(Math.toRadians(snapshot.perspectiveFov()) * 0.5D);
        Vec3 direction = forward
                .add(right.scale(ndcX * tanY * aspect))
                .add(up.scale(ndcY * tanY))
                .normalize();
        return Optional.of(new MouseWorldRay(snapshot.position(), direction, maxDistance));
    }

    public static Optional<MouseWorldHit> getGroundHit() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Optional<MouseWorldRay> rayOptional = createMouseRay();
        if (minecraft.level == null || player == null || rayOptional.isEmpty()) {
            return Optional.empty();
        }

        MouseWorldRay ray = rayOptional.get();
        double groundY = player.getY();
        double dy = ray.direction().y;
        if (Math.abs(dy) < 1.0E-6D) {
            return Optional.empty();
        }

        double t = (groundY - ray.origin().y) / dy;
        if (t < 0.0D || t > ray.maxDistance()) {
            return Optional.empty();
        }

        Vec3 hit = ray.origin().add(ray.direction().scale(t));
        return Optional.of(new MouseWorldHit(hit, MouseHitType.GROUND_PLANE, Optional.empty(), t));
    }

    public static Optional<MouseWorldHit> getBlockHit() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Optional<MouseWorldRay> rayOptional = createMouseRay();
        if (minecraft.level == null || player == null || rayOptional.isEmpty()) {
            return Optional.empty();
        }

        MouseWorldRay ray = rayOptional.get();
        Vec3 end = ray.origin().add(ray.direction().scale(ray.maxDistance()));
        BlockHitResult result = minecraft.level.clip(new ClipContext(
                ray.origin(),
                end,
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE,
                player
        ));
        if (result.getType() == HitResult.Type.MISS) {
            return Optional.empty();
        }

        double distance = result.getLocation().distanceTo(ray.origin());
        return Optional.of(new MouseWorldHit(
                result.getLocation(),
                MouseHitType.BLOCK,
                Optional.of(result.getBlockPos()),
                distance
        ));
    }
}
