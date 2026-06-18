package com.arpgcamera.api;

import net.minecraft.world.phys.Vec3;

public record MouseWorldRay(
        Vec3 origin,
        Vec3 direction,
        double maxDistance
) {
}
