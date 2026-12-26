package com.shxrkk.visuals.mixin;

import com.shxrkk.visuals.Config;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class ViewModelMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void shxrkk$move(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
            float swing, ItemStack item, float equip, MatrixStack matrices,
            VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.push();
        float side = hand == Hand.MAIN_HAND ? 1f : -1f;
        matrices.translate(side * Config.get("vm0", 0) * 0.1f,
                Config.get("vm1", 0) * 0.1f, Config.get("vm2", 0) * 0.1f);
        float s = 1f + Config.get("vm3", 0) * 0.1f;
        matrices.scale(s, s, s);
    }
    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void shxrkk$restore(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
            float swing, ItemStack item, float equip, MatrixStack matrices,
            VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
