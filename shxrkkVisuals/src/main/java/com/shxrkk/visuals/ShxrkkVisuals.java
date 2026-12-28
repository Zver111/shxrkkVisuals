package com.shxrkk.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class ShxrkkVisuals implements ClientModInitializer {
    public static boolean spawningHit;

    @Override
    public void onInitializeClient() {
        Module.load();
        TitleArt.register();
        Plus.register();
        Glass.register();
        More.register();
        Duel.register();
        Zoom.key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Zoom (держать)", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "shxrkkVisuals"));
        Config.load();
        KeyBinding freeLook = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "FreeLook (держать)", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "shxrkkVisuals"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Binds.tick(mc);
            FreeLook.tick(mc, freeLook.isPressed());
        });
        AutoSwap.register();
        Effects.register();
        Extra.register();
        Pvp.register();
        HudLayout.load();
        NoRender.load();
        Skins.load();

        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Меню shxrkkVisuals", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "shxrkkVisuals"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new MenuScreen());
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> Hud.render(ctx));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient) return ActionResult.PASS;
            PvpHud.lastHit = System.currentTimeMillis();
            if (Module.HIT_PARTICLES.enabled) {
                var particles = MinecraftClient.getInstance().particleManager;
                var random = world.random;
                spawningHit = true;
                for (int i = 0; i < 16; i++) {
                    particles.addParticle(ParticleTypes.END_ROD,
                            entity.getX(), entity.getBodyY(0.5), entity.getZ(),
                            random.nextGaussian() * 0.12, random.nextGaussian() * 0.12,
                            random.nextGaussian() * 0.12);
                }
                spawningHit = false;
            }
            return ActionResult.PASS;
        });

        WorldRenderEvents.AFTER_ENTITIES.register(this::chinaHat);
    }

    // Шляпа видна только на своём персонаже в виде от третьего лица (F5)
    private void chinaHat(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Module.CHINA_HAT.enabled || mc.player == null || context.consumers() == null
                || mc.options.getPerspective().isFirstPerson() || mc.player.isInvisible()) return;

        Vec3d pos = mc.player.getLerpedPos(context.tickCounter().getTickDelta(false))
                .subtract(context.camera().getPos());
        float base = mc.player.getHeight();

        MatrixStack matrices = context.matrixStack();
        matrices.push();
        matrices.translate(pos.x, pos.y, pos.z);
        Matrix4f m = matrices.peek().getPositionMatrix();
        VertexConsumer buf = context.consumers().getBuffer(RenderLayer.getDebugLineStrip(2.0));

        int parts = 48;
        for (int i = 0; i <= parts; i++) {
            double a = Math.PI * 2 * i / parts;
            float x = (float) Math.cos(a) * 0.006f * Opt.get("M:CHINA_HAT", "size", 100), z = (float) Math.sin(a) * 0.006f * Opt.get("M:CHINA_HAT", "size", 100);
            buf.vertex(m, x, base, z).color(Opt.color("M:CHINA_HAT"));
            buf.vertex(m, 0, base + 0.3f, 0).color(Opt.color("M:CHINA_HAT"));
            buf.vertex(m, x, base, z).color(Opt.color("M:CHINA_HAT"));
        }
        matrices.pop();
    }
}
