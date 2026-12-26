package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.Zoom;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void shxrkk$zoom(CallbackInfoReturnable<Float> cir) {
        if (Zoom.key != null && Zoom.key.isPressed()) cir.setReturnValue(cir.getReturnValue() / 4f);
    }
}
