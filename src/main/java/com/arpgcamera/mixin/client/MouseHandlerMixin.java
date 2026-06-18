package com.arpgcamera.mixin.client;

import com.arpgcamera.client.input.ArpgInputController;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Redirect(method = "onPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MouseHandler;grabMouse()V"), require = 0)
    private void arpgcamera$skipGrabMouseInMouseMode(MouseHandler mouseHandler) {
        if (!ArpgInputController.shouldKeepMouseReleased()) {
            mouseHandler.grabMouse();
        }
    }
}
