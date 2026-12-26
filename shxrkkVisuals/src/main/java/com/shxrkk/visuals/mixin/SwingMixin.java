package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.Module;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class SwingMixin {
    @Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true)
    private void shxrkk$swingDown(MatrixStack matrices, Arm arm, float swingProgress, CallbackInfo ci) {
        if (!Module.DOWN_SWING.enabled) return;
        float power = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
        matrices.translate(0f, -0.2f * power, 0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-60f * power));
        ci.cancel();
    }
}
