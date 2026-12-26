package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.TitleArt;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplashOverlay.class)
public class SplashMixin {
    @Shadow private float progress;
    @Shadow private long reloadCompleteTime;

    @Inject(method = "render", at = @At("TAIL"))
    private void shxrkk$loading(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        float done = reloadCompleteTime > -1 ? (Util.getMeasuringTimeMs() - reloadCompleteTime) / 1000f : 0f;
        TitleArt.loading(context, progress, done);
    }
}
