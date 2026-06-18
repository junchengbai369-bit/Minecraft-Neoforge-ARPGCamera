package com.arpgcamera.mixin.client;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Camera.class)
public interface CameraAccess {
    @Invoker("setPosition")
    void arpgcamera$setPosition(double x, double y, double z);

    @Invoker("setRotation")
    void arpgcamera$setRotation(float yRot, float xRot);
}
