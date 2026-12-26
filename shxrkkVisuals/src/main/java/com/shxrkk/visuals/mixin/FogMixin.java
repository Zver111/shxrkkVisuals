package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.Skins;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.world.World;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class FogMixin {
    // туман на горизонте в цвет неба; под водой и в лаве не трогаем
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true, require = 0)
    private static void shxrkk$fog(CallbackInfoReturnable<Vector4f> cir) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int sky = Skins.skyColor();
        if (sky < 0 || mc.world == null || mc.world.getRegistryKey() != World.OVERWORLD
                || mc.gameRenderer.getCamera().getSubmersionType() != CameraSubmersionType.NONE) return;
        float day = Skins.daylight();
        cir.setReturnValue(new Vector4f((sky >> 16 & 255) / 255f * day, (sky >> 8 & 255) / 255f * day,
                (sky & 255) / 255f * day, cir.getReturnValue().w));
    }
}
