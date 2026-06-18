package com.arpgcamera.client.mouse;

import com.arpgcamera.api.MouseWorldRay;
import com.arpgcamera.config.ArpgCameraClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class ArpgMouseTargetController {
    private ArpgMouseTargetController() {
    }

    public static void clientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!ArpgCameraClientConfig.ENABLED.get() || minecraft.level == null || minecraft.player == null) {
            return;
        }

        Optional<MouseWorldRay> rayOptional = MouseWorldService.getMouseRay();
        if (rayOptional.isEmpty()) {
            return;
        }

        MouseWorldRay ray = rayOptional.get();
        Vec3 origin = ray.origin();
        Vec3 end = origin.add(ray.direction().scale(ray.maxDistance()));
        BlockHitResult blockHit = minecraft.level.clip(new ClipContext(
                origin,
                end,
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE,
                minecraft.player
        ));

        double maxEntityDistanceSqr = ray.maxDistance() * ray.maxDistance();
        if (blockHit.getType() != HitResult.Type.MISS) {
            maxEntityDistanceSqr = blockHit.getLocation().distanceToSqr(origin);
        }

        EntityHitResult entityHit = pickEntity(minecraft, origin, end, maxEntityDistanceSqr);
        HitResult hitResult = chooseNearest(origin, blockHit, entityHit, end);

        minecraft.hitResult = hitResult;
        minecraft.crosshairPickEntity = entityHit != null && hitResult == entityHit ? entityHit.getEntity() : null;
    }

    private static EntityHitResult pickEntity(Minecraft minecraft, Vec3 origin, Vec3 end, double maxDistanceSqr) {
        AABB searchBox = new AABB(origin, end).inflate(1.0D);
        return ProjectileUtil.getEntityHitResult(
                minecraft.player,
                origin,
                end,
                searchBox,
                entity -> isPickableTarget(minecraft.player, entity),
                maxDistanceSqr
        );
    }

    private static boolean isPickableTarget(Entity player, Entity entity) {
        return entity != player && !entity.isSpectator() && entity.isPickable();
    }

    private static HitResult chooseNearest(Vec3 origin, BlockHitResult blockHit, EntityHitResult entityHit, Vec3 end) {
        if (entityHit == null) {
            return blockHit;
        }
        if (blockHit.getType() == HitResult.Type.MISS) {
            return entityHit;
        }

        double blockDistance = blockHit.getLocation().distanceToSqr(origin);
        double entityDistance = entityHit.getLocation().distanceToSqr(origin);
        if (entityDistance <= blockDistance) {
            return entityHit;
        }
        return blockHit.getType() == HitResult.Type.MISS
                ? BlockHitResult.miss(end, Direction.getNearest(end.x - origin.x, end.y - origin.y, end.z - origin.z), BlockPos.containing(end))
                : blockHit;
    }
}
