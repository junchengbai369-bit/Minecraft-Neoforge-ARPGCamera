package com.arpgcamera.client.camera;

import com.arpgcamera.api.CameraSnapshot;
import com.arpgcamera.api.ControlModeView;
import com.arpgcamera.api.ProjectionModeView;
import com.arpgcamera.ArpgCameraMod;
import com.arpgcamera.config.ArpgCameraClientConfig;
import com.arpgcamera.mixin.client.CameraAccess;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class ArpgCameraController {
    private static Vec3 smoothedTarget;
    private static CameraSnapshot lastSnapshot;
    private static DebugInfo lastDebugInfo;
    private static long lastDebugLogTick = -1L;

    private ArpgCameraController() {
    }

    public static void apply(Camera camera, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (minecraft.level == null || player == null) {
            smoothedTarget = null;
            lastSnapshot = null;
            lastDebugInfo = null;
            return;
        }

        CameraSettings settings = CameraSettings.current();
        if (!settings.enabled()) {
            lastSnapshot = null;
            lastDebugInfo = null;
            return;
        }

        double x = Mth.lerp(partialTick, player.xOld, player.getX());
        double y = Mth.lerp(partialTick, player.yOld, player.getY()) + settings.targetYOffset();
        double z = Mth.lerp(partialTick, player.zOld, player.getZ());
        Vec3 target = new Vec3(x, y, z);

        double smoothing = Mth.clamp(settings.smoothing(), 0.0D, 1.0D);
        if (smoothedTarget == null || smoothing <= 0.0D) {
            smoothedTarget = target;
        } else {
            smoothedTarget = smoothedTarget.lerp(target, smoothing);
        }

        float yaw = (float) settings.yaw();
        float pitch = (float) settings.pitch();
        Vec3 look = Vec3.directionFromRotation(pitch, yaw).normalize();
        Vec3 position = smoothedTarget.subtract(look.scale(settings.distance()));
        DebugInfo debugInfo = createDebugInfo(minecraft, player, settings, smoothedTarget, position, position, look, yaw, pitch);

        CameraAccess access = (CameraAccess) camera;
        access.arpgcamera$setRotation(yaw, pitch);
        access.arpgcamera$setPosition(position.x, position.y, position.z);

        lastDebugInfo = debugInfo;
        logDebugInfo(minecraft, debugInfo);
        lastSnapshot = new CameraSnapshot(
                position,
                smoothedTarget,
                yaw,
                pitch,
                settings.distance(),
                ProjectionModeView.fromInternal(settings.projectionMode()),
                settings.perspectiveFov(),
                settings.orthoHeight(),
                ControlModeView.fromInternal(settings.controlMode())
        );
    }

    public static Optional<CameraSnapshot> getSnapshot() {
        return Optional.ofNullable(lastSnapshot);
    }

    public static Optional<DebugInfo> getDebugInfo() {
        return Optional.ofNullable(lastDebugInfo);
    }

    private static DebugInfo createDebugInfo(Minecraft minecraft, LocalPlayer player, CameraSettings settings, Vec3 target, Vec3 desiredPosition, Vec3 finalPosition, Vec3 look, float yaw, float internalPitch) {
        BlockPos cameraBlockPos = BlockPos.containing(finalPosition);
        BlockState cameraBlockState = minecraft.level.getBlockState(cameraBlockPos);
        boolean insideSolidBlock = !cameraBlockState.getCollisionShape(minecraft.level, cameraBlockPos).isEmpty();

        BlockHitResult obstructionHit = minecraft.level.clip(new ClipContext(
                target,
                desiredPosition,
                ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE,
                player
        ));
        Vec3 obstructionPosition = obstructionHit.getType() == HitResult.Type.MISS ? null : obstructionHit.getLocation();
        Vec3 cameraToTarget = target.subtract(finalPosition).normalize();
        double dot = look.dot(cameraToTarget);

        return new DebugInfo(
                settings.enabled(),
                settings.projectionMode().name(),
                yaw,
                settings.pitch(),
                internalPitch,
                settings.distance(),
                target,
                desiredPosition,
                finalPosition,
                cameraBlockPos,
                cameraBlockState.toString(),
                insideSolidBlock,
                obstructionPosition,
                look,
                cameraToTarget,
                dot,
                minecraft.level.dimension().location().toString(),
                player.position()
        );
    }

    private static void logDebugInfo(Minecraft minecraft, DebugInfo info) {
        if (minecraft.level == null || !ArpgCameraClientConfig.DEBUG_CAMERA_LOG.get()) {
            return;
        }

        long gameTime = minecraft.level.getGameTime();
        if (gameTime == lastDebugLogTick || gameTime % 20L != 0L) {
            return;
        }

        lastDebugLogTick = gameTime;
        double cameraHeightDelta = info.finalCameraPosition().y - info.targetPosition().y;
        ArpgCameraMod.LOGGER.info(
                "ARPG camera debug: player={} target={} yaw={} pitch={} distance={} lookDir={} desiredCameraPos={} finalCameraPos={} finalCameraPos.y-target.y={} cameraToTarget={} dot={}",
                shortVec(info.playerPosition()),
                shortVec(info.targetPosition()),
                info.yaw(),
                info.pitchConfig(),
                info.distance(),
                shortVec(info.lookDir()),
                shortVec(info.desiredCameraPosition()),
                shortVec(info.finalCameraPosition()),
                String.format("%.4f", cameraHeightDelta),
                shortVec(info.cameraToTarget()),
                String.format("%.4f", info.dot())
        );
        ArpgCameraMod.LOGGER.info(
                "ARPG camera assertions: cameraAboveTarget={} lookDirDown={} dotOk={}",
                cameraHeightDelta > 0.0D,
                info.lookDir().y < 0.0D,
                info.dot() > 0.95D
        );
        ArpgCameraMod.LOGGER.info(
                "ARPG camera extra: enabled={} projection={} pitchInternal={} blockPos={} block={} insideSolid={} obstruction={} dimension={}",
                info.enabled(),
                info.projectionMode(),
                info.pitchInternal(),
                info.cameraBlockPos(),
                info.cameraBlockState(),
                info.insideSolidBlock(),
                info.obstructionHitPosition() == null ? "<none>" : shortVec(info.obstructionHitPosition()),
                info.dimension()
        );
    }

    private static String shortVec(Vec3 vec) {
        return String.format("(%.2f, %.2f, %.2f)", vec.x, vec.y, vec.z);
    }

    public record DebugInfo(
            boolean enabled,
            String projectionMode,
            float yaw,
            double pitchConfig,
            float pitchInternal,
            double distance,
            Vec3 targetPosition,
            Vec3 desiredCameraPosition,
            Vec3 finalCameraPosition,
            BlockPos cameraBlockPos,
            String cameraBlockState,
            boolean insideSolidBlock,
            Vec3 obstructionHitPosition,
            Vec3 lookDir,
            Vec3 cameraToTarget,
            double dot,
            String dimension,
            Vec3 playerPosition
    ) {
        public boolean hasObstruction() {
            return obstructionHitPosition != null;
        }
    }
}
