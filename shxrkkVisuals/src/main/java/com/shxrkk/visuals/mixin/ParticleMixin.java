package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.NoRender;
import com.shxrkk.visuals.ShxrkkVisuals;
import net.minecraft.client.particle.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public class ParticleMixin {
    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
    private void shxrkk$particles(CallbackInfo ci) {
        if (NoRender.PARTICLES.on && !ShxrkkVisuals.spawningHit) ci.cancel();
    }
}
