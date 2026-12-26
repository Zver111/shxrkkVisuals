package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.NoRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class GlowMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void shxrkk$glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (NoRender.GLOW.on) cir.setReturnValue(false);
    }
}
