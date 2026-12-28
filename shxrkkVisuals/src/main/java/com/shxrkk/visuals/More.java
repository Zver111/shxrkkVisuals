package com.shxrkk.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public enum More {
    SHARK_PET("Акула-питомец"), EARS("Ушки (F5)"), CROWN("Корона (F5)"), AURA("Аура темы (F5)"),
    DEMON_WINGS("Крылья демона (F5)"), HITBOX("Хитбокс цели"), ARROWS("Следы стрел"),
    APPLES("Счётчик яблок"), AFK("Таймер AFK"), DAMAGE("Цифры урона"), BLOCKS("Счётчик блоков"),
    WORLD_CLOCK("Игровые часы"), KILLS("Убийства за сессию"), DIRECTION("Сторона света у прицела");

    public final String title;
    More(String title) { this.title = title; }
    public boolean on() { return Config.get("more:" + name(), 0) == 1; }
    public void toggle() { Config.set("more:" + name(), on() ? 0 : 1); }

    private static Entity target;
    private static long hit, moved = System.currentTimeMillis();
    private static Vec3d lastPos;
    private static float lastYaw;
    private static boolean photo;
    private static float lastHealth, damage;
    private static long damageTime;
    private static int kills;
    private static Entity counted;

    public static void register() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Фоторежим", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "shxrkkVisuals"));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, result) -> {
            if (world.isClient) {
                if (target != entity && entity instanceof net.minecraft.entity.LivingEntity living)
                    lastHealth = living.getHealth();
                target = entity;
                hit = System.currentTimeMillis();
            }
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) {   // прячем HUD и делаем камеру плавной
                photo = !photo;
                mc.options.hudHidden = photo;
                mc.options.smoothCameraEnabled = photo;
            }
            if (mc.player == null || mc.world == null) return;
            if (target instanceof net.minecraft.entity.LivingEntity living && System.currentTimeMillis() - hit < 3000) {
                if (living.getHealth() < lastHealth) {
                    damage = lastHealth - living.getHealth();
                    damageTime = System.currentTimeMillis();
                }
                lastHealth = living.getHealth();
                if (!living.isAlive() && counted != living) {
                    kills++;
                    counted = living;
                }
            }
            if (lastPos == null || lastPos.squaredDistanceTo(mc.player.getPos()) > 0.001 || lastYaw != mc.player.getYaw())
                moved = System.currentTimeMillis();
            lastPos = mc.player.getPos();
            lastYaw = mc.player.getYaw();
            if (ARROWS.on())
                for (Entity e : mc.world.getEntities())
                    if (e instanceof PersistentProjectileEntity && e.getVelocity().lengthSquared() > 0.1)
                        mc.world.addParticle(ParticleTypes.END_ROD, e.getX(), e.getY(), e.getZ(), 0, 0, 0);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(More::world);
        HudRenderCallback.EVENT.register((ctx, counter) -> hud(ctx));
    }

    // ломаная линия: точки заданы тройками x, y, z вокруг base и повёрнуты на yaw
    private static void line(VertexConsumer buf, Matrix4f m, Vec3d base, double yaw, int color, double... p) {
        double cos = Math.cos(yaw), sin = Math.sin(yaw);
        for (int i = -3; i <= p.length; i += 3) {
            int j = Math.max(0, Math.min(p.length - 3, i));
            boolean edge = i < 0 || i >= p.length;   // прозрачные концы, чтобы фигуры не соединялись
            buf.vertex(m, (float) (base.x + p[j] * cos - p[j + 2] * sin), (float) (base.y + p[j + 1]),
                    (float) (base.z + p[j] * sin + p[j + 2] * cos)).color(edge ? color & 0xFFFFFF : color);
        }
    }

    private static void world(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || context.consumers() == null) return;
        VertexConsumer buf = context.consumers().getBuffer(RenderLayer.getDebugLineStrip(2.0));
        var matrices = context.matrixStack();
        matrices.push();
        Vec3d cam = context.camera().getPos();
        matrices.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = matrices.peek().getPositionMatrix();
        float delta = context.tickCounter().getTickDelta(false);
        double t = System.currentTimeMillis() % 1_000_000 / 1000.0;
        Vec3d p = mc.player.getLerpedPos(delta);
        double body = Math.toRadians(mc.player.bodyYaw);
        double h = mc.player.getHeight();
        int color = Theme.color();

        if (SHARK_PET.on()) {   // плавает по кругу носом вперёд
            Vec3d s = p.add(Math.cos(t) * 1.4, 1.6 + Math.sin(t * 2) * 0.15, Math.sin(t) * 1.4);
            double tail = Math.sin(t * 9) * 0.08;
            line(buf, m, s, t, color, 0, 0, 0.45, 0, 0.12, 0.15, 0, 0.3, -0.05, 0, 0.12, -0.12, 0, 0.05, -0.3,
                    tail, 0.22, -0.55, tail, 0, -0.42, tail, -0.15, -0.52, 0, -0.04, -0.3, 0, -0.1, 0.1, 0, 0, 0.45);
            line(buf, m, s, t, color, -0.25, -0.12, -0.05, 0, -0.02, 0.1, 0.25, -0.12, -0.05);
        }
        if (!mc.options.getPerspective().isFirstPerson()) {
            if (EARS.on())
                for (int d : new int[]{-1, 1})
                    line(buf, m, p.add(0, h, 0), body, color, d * 0.08, 0, 0, d * 0.22, 0.25, 0, d * 0.28, -0.02, 0);
            if (CROWN.on()) {
                double[] points = new double[51];
                for (int i = 0; i <= 16; i++) {
                    double a = Math.PI * 2 * i / 16;
                    points[i * 3] = Math.cos(a) * 0.28;
                    points[i * 3 + 1] = i % 2 == 0 ? 0.05 : 0.22;
                    points[i * 3 + 2] = Math.sin(a) * 0.28;
                }
                line(buf, m, p.add(0, h + 0.05, 0), body, 0xFFFFD84A, points);
            }
            if (AURA.on())
                for (int k = 0; k < 2; k++) {
                    double[] points = new double[99];
                    for (int i = 0; i <= 32; i++) {
                        double a = Math.PI * 2 * i / 32;
                        points[i * 3] = Math.cos(a) * 0.8;
                        points[i * 3 + 1] = 0.9 + Math.sin(a + t * 3 + k * Math.PI) * 0.7;
                        points[i * 3 + 2] = Math.sin(a) * 0.8;
                    }
                    line(buf, m, p, 0, color, points);
                }
            if (DEMON_WINGS.on()) {
                double f = 0.2 + 0.15 * Math.sin(t * 4);
                for (int d : new int[]{-1, 1})
                    line(buf, m, p.add(0, 1.2, 0), body, 0xFFD0303C, 0, 0, -0.2, d * 0.5, 0.7, -0.2 - f * 0.5,
                            d * 1.4, 0.5, -0.2 - f * 1.4, d, 0.2, -0.2 - f, d * 1.1, -0.35, -0.2 - f * 1.1,
                            d * 0.65, -0.05, -0.2 - f * 0.65, d * 0.55, -0.55, -0.2 - f * 0.55, 0, -0.2, -0.2);
            }
        }
        if (HITBOX.on() && target != null && target.isAlive() && System.currentTimeMillis() - hit < 5000) {
            Box b = target.getBoundingBox().offset(target.getLerpedPos(delta).subtract(target.getPos()));
            for (double y : new double[]{b.minY, b.maxY})
                line(buf, m, Vec3d.ZERO, 0, color, b.minX, y, b.minZ, b.maxX, y, b.minZ, b.maxX, y, b.maxZ,
                        b.minX, y, b.maxZ, b.minX, y, b.minZ);
            for (double x : new double[]{b.minX, b.maxX})
                for (double z : new double[]{b.minZ, b.maxZ})
                    line(buf, m, Vec3d.ZERO, 0, color, x, b.minY, z, x, b.maxY, z);
        }
        matrices.pop();
    }

    private static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        if (APPLES.on()) {
            int gold = 0, ench = 0;
            var inv = mc.player.getInventory();
            for (int i = 0; i < inv.size(); i++) {
                ItemStack s = inv.getStack(i);
                if (s.isOf(Items.GOLDEN_APPLE)) gold += s.getCount();
                if (s.isOf(Items.ENCHANTED_GOLDEN_APPLE)) ench += s.getCount();
            }
            Ui.glass(ctx, w - 82, h - 120, 78, 22, 0xE0141419);
            ctx.drawItem(new ItemStack(Items.GOLDEN_APPLE), w - 78, h - 117);
            ctx.drawTextWithShadow(mc.textRenderer, "" + gold, w - 60, h - 113, 0xFFFFFFFF);
            ctx.drawItem(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE), w - 40, h - 117);
            ctx.drawTextWithShadow(mc.textRenderer, "" + ench, w - 22, h - 113, 0xFFFFFFFF);
        }
        var font = mc.textRenderer;
        long age = System.currentTimeMillis() - damageTime;
        if (DAMAGE.on() && age < 900)   // число всплывает вверх
            ctx.drawTextWithShadow(font, String.format("-%.1f", damage), w / 2 + 12, h / 2 - 8 - (int) (age / 50),
                    0xFFFF5555);
        ItemStack held = mc.player.getMainHandStack();
        if (BLOCKS.on() && held.getItem() instanceof net.minecraft.item.BlockItem) {
            int total = 0;
            var all = mc.player.getInventory();
            for (int i = 0; i < all.size(); i++)
                if (all.getStack(i).isOf(held.getItem())) total += all.getStack(i).getCount();
            ctx.drawCenteredTextWithShadow(font, "Блоков: " + total, w / 2, h / 2 + 22, 0xFFFFFFFF);
        }
        if (WORLD_CLOCK.on() && mc.world != null) {
            long ticks = (mc.world.getTimeOfDay() + 6000) % 24000;
            ctx.drawCenteredTextWithShadow(font, String.format("%02d:%02d", ticks / 1000, ticks % 1000 * 60 / 1000),
                    w / 2 + 120, 8, Theme.color());
        }
        if (KILLS.on())
            ctx.drawCenteredTextWithShadow(font, "Убийств: " + kills, w / 2 - 120, 8, Theme.color());
        if (DIRECTION.on()) {
            String[] sides = {"Ю", "З", "С", "В"};
            int side = Math.floorMod(Math.round(mc.player.getYaw() / 90f), 4);
            ctx.drawCenteredTextWithShadow(font, sides[side], w / 2, h / 2 - 20, Theme.color());
        }
        long idle = (System.currentTimeMillis() - moved) / 1000;
        if (AFK.on() && idle >= 30)
            ctx.drawCenteredTextWithShadow(mc.textRenderer, String.format("AFK %d:%02d", idle / 60, idle % 60),
                    w / 2, h / 2 - 60, Theme.color());
    }
}
