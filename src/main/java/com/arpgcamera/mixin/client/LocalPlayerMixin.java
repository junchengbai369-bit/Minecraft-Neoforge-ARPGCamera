package com.arpgcamera.mixin.client;

import com.arpgcamera.client.input.ArpgMovementController;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/ClientHooks;onMovementInputUpdate(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/client/player/Input;)V", shift = At.Shift.AFTER), require = 1)
    private void arpgcamera$applyMovementAfterInputUpdate(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        ArpgMovementController.applyCameraRelativeMovement(player, player.input);
    }
}
