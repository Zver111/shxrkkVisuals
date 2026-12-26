package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.NoRender;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InGameOverlayRenderer.class)
public class FireMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private static void shxrkk$start(MatrixStack matrices, VertexConsumerProvider consumers, CallbackInfo ci) {
        if (NoRender.FIRE.on) { ci.cancel(); return; }
        matrices.push();
        if (NoRender.LOW_FIRE.on) matrices.translate(0f, -0.3f, 0f);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void shxrkk$end(MatrixStack matrices, VertexConsumerProvider consumers, CallbackInfo ci) {
        if (!NoRender.FIRE.on) matrices.pop();
    }
}
