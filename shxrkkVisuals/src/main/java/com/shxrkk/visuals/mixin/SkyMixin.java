package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.Skins;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class SkyMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void shxrkk$sky(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Integer> cir) {
        int sky = Skins.skyColor();
        if (sky < 0) return;
        float day = Skins.daylight();
        cir.setReturnValue(0xFF000000 | (int) ((sky >> 16 & 255) * day) << 16
                | (int) ((sky >> 8 & 255) * day) << 8 | (int) ((sky & 255) * day));
    }
}
