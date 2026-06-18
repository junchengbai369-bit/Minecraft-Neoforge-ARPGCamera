package com.arpgcamera.mixin.client;

import com.arpgcamera.client.projection.ArpgProjectionController;
import com.arpgcamera.client.projection.OrthographicProjection;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getProjectionMatrix", at = @At("HEAD"), cancellable = true)
    private void arpgcamera$getProjectionMatrix(double fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (ArpgProjectionController.shouldUseOrthographic()) {
            cir.setReturnValue(OrthographicProjection.currentMatrix());
        }
    }
}
