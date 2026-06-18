package com.arpgcamera.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record MouseWorldHit(
        Vec3 position,
        MouseHitType type,
        Optional<BlockPos> blockPos,
        double distance
) {
}
