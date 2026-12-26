package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.FreeLook;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class LookMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void shxrkk$look(double dx, double dy, CallbackInfo ci) {
        if (!FreeLook.active || (Object) this != MinecraftClient.getInstance().player) return;
        FreeLook.yaw += (float) dx * 0.15f;
        FreeLook.pitch = Math.max(-90f, Math.min(90f, FreeLook.pitch + (float) dy * 0.15f));
        ci.cancel();
    }
}
