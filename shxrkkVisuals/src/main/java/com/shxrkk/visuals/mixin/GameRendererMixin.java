package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.NoRender;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void shxrkk$shake(CallbackInfo ci) {
        if (NoRender.SHAKE.on) ci.cancel();
    }
    @Inject(method = "showFloatingItem", at = @At("HEAD"), cancellable = true)
    private void shxrkk$totem(CallbackInfo ci) {
        if (NoRender.TOTEM.on) ci.cancel();
    }
}
