package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.TitleArt;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// океан вместо панорамы во всех меню и при загрузке мира
@Mixin({Screen.class, net.minecraft.client.gui.screen.TitleScreen.class})
public class TitleMixin {
    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void shxrkk$ocean(DrawContext context, float delta, CallbackInfo ci) {
        TitleArt.background(context);
        ci.cancel();
    }
}
