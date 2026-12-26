package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class SwingMixin {
    @Unique private float shxrkk$progress;

    // Ванильной анимации передаём 0, а настоящее значение запоминаем (ordinal 2 = swingProgress)
    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float shxrkk$noVanillaSwing(float swingProgress) {
        shxrkk$progress = swingProgress;
        var player = MinecraftClient.getInstance().player;
        boolean plainHand = player == null || player.getMainHandStack().isEmpty()
                || player.getMainHandStack().isOf(Items.FILLED_MAP);
        return Module.DOWN_SWING.enabled && !plainHand ? 0f : swingProgress;
    }

    @Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true)
    private void shxrkk$swingDown(MatrixStack matrices, Arm arm, float ignored, CallbackInfo ci) {
        if (!Module.DOWN_SWING.enabled) return;
        float power = MathHelper.sin(MathHelper.sqrt(shxrkk$progress) * (float) Math.PI);
        float side = arm == Arm.RIGHT ? 1f : -1f;
        switch (com.shxrkk.visuals.Opt.get("M:DOWN_SWING", "anim", 0)) {
            case 1 -> {   // рубящий
                matrices.translate(0f, 0.1f * power, -0.1f * power);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-100f * power));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-20f * side * power));
            }
            case 2 -> {   // тычок
                matrices.translate(0f, 0.05f * power, -0.6f * power);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-15f * power));
            }
            case 3 -> matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(360f * side * shxrkk$progress));
            default -> {
                matrices.translate(0f, -0.2f * power, 0f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-60f * power));
            }
        }
        ci.cancel();
    }
}
