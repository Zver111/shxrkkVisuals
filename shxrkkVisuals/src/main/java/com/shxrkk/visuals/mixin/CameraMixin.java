package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.FreeLook;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    // сразу после того, как игра повернула камеру за игроком, поворачиваем по-своему
    @Inject(method = "update", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V",
            ordinal = 0, shift = At.Shift.AFTER))
    private void shxrkk$rotate(CallbackInfo ci) {
        if (FreeLook.active) setRotation(FreeLook.yaw, FreeLook.pitch);
    }
}
