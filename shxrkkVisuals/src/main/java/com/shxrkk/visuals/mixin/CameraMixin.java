package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.FreeLook;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {
    @ModifyArgs(method = "update", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V", ordinal = 0))
    private void shxrkk$rotate(Args args) {
        if (!FreeLook.active) return;
        args.set(0, FreeLook.yaw);
        args.set(1, FreeLook.pitch);
    }
}
