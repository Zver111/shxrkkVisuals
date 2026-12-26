package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.TitleArt;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class TitleMixin {
    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void shxrkk$ocean(DrawContext context, float delta, CallbackInfo ci) {
        if ((Object) this instanceof TitleScreen) {
            TitleArt.background(context);
            ci.cancel();
        }
    }
}
