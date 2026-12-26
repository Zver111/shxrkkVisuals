package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.NoRender;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InGameHud.class)
public class HudCleanMixin {
    @Inject(method = "renderScoreboardSidebar*", at = @At("HEAD"), cancellable = true)
    private void shxrkk$scoreboard(CallbackInfo ci) {
        if (NoRender.SCOREBOARD.on) ci.cancel();
    }
    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void shxrkk$effects(CallbackInfo ci) {
        if (NoRender.EFFECTS.on) ci.cancel();
    }
    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void shxrkk$vignette(CallbackInfo ci) {
        if (NoRender.VIGNETTE.on) ci.cancel();
    }
}
