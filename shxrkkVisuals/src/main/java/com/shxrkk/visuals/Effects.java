package com.shxrkk.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Effects {
    private record Ring(Vec3d pos, long time) {}
    private static final List<Ring> rings = new ArrayList<>();
    private static final LinkedList<Vec3d> trail = new LinkedList<>();
    private static final long start = System.currentTimeMillis();
    private static LivingEntity attacked;
    private static long attackedAt;
    private static Vec3d last;
    private static boolean wasGround;
    private static double speed;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(Effects::tick);
        WorldRenderEvents.AFTER_ENTITIES.register(Effects::world);
        HudRenderCallback.EVENT.register((ctx, counter) -> hud(ctx));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof LivingEntity living) {
                attacked = living;
                attackedAt = System.currentTimeMillis();
                if (Fx.HIT_FX.on())
                    for (int i = 0; i < Opt.get("F:HIT_FX", "count", 40); i++)
                        world.addParticle(particle("F:HIT_FX", 0), living.getX(), living.getY() + 1, living.getZ(),
                                world.random.nextGaussian() * 0.15, world.random.nextGaussian() * 0.15,
                                world.random.nextGaussian() * 0.15);
            }
            return ActionResult.PASS;
        });
    }

    private static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) { last = null; trail.clear(); rings.clear(); return; }
        Vec3d pos = mc.player.getPos();
        if (last != null) speed = Math.hypot(pos.x - last.x, pos.z - last.z) * 20;
        last = pos;
        if (Fx.JUMP.on() && wasGround && !mc.player.isOnGround() && mc.player.getVelocity().y > 0)
            rings.add(new Ring(pos, System.currentTimeMillis()));
        wasGround = mc.player.isOnGround();
        trail.add(pos);
        while (trail.size() > Opt.get("F:TRAIL", "len", 30)) trail.removeFirst();
        var random = mc.world.random;
        if (Fx.SNOW.on())
            for (int i = 0; i < Opt.get("F:SNOW", "count", 4); i++)
                mc.world.addParticle(ParticleTypes.SNOWFLAKE, pos.x + random.nextDouble() * 16 - 8,
                        pos.y + random.nextDouble() * 6, pos.z + random.nextDouble() * 16 - 8, 0, -0.04, 0);
        if (Fx.AURA.on() && random.nextInt(3) == 0)
            mc.world.addParticle(particle("F:AURA", 2), pos.x + random.nextDouble() * 1.6 - 0.8,
                    pos.y + random.nextDouble() * 2, pos.z + random.nextDouble() * 1.6 - 0.8, 0, 0.02, 0);
        if (Fx.STEPS.on() && mc.player.isOnGround() && speed > 1)
            mc.world.addParticle(particle("F:STEPS", 0), pos.x, pos.y + 0.1, pos.z, 0, 0, 0);
        if (Fx.FIREFLY.on() && random.nextInt(2) == 0)
            mc.world.addParticle(particle("F:FIREFLY", 0), pos.x + random.nextDouble() * 20 - 10,
                    pos.y + random.nextDouble() * 4, pos.z + random.nextDouble() * 20 - 10, 0, 0.01, 0);
        if (attacked != null && !attacked.isAlive()) {
            if (Fx.KILL.on() && System.currentTimeMillis() - attackedAt < 3000)
                for (int i = 0; i < Opt.get("F:KILL", "count", 40); i++)
                    mc.world.addParticle(particle("F:KILL", 0), attacked.getX(), attacked.getY() + 1,
                            attacked.getZ(), random.nextGaussian() * 0.3, random.nextGaussian() * 0.3,
                            random.nextGaussian() * 0.3);
            attacked = null;
        }
    }

    private static void world(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || context.consumers() == null) return;
        VertexConsumer buf = context.consumers().getBuffer(RenderLayer.getDebugLineStrip(2.0));
        MatrixStack matrices = context.matrixStack();
        matrices.push();
        Vec3d cam = context.camera().getPos();
        matrices.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = matrices.peek().getPositionMatrix();
        float delta = context.tickCounter().getTickDelta(false);
        long now = System.currentTimeMillis();
        int color = Theme.color();

        rings.removeIf(r -> now - r.time() > 700);
        for (Ring r : rings) circle(buf, m, r.pos().add(0, 0.05, 0), (0.3 + (now - r.time()) / 500.0) * size("F:JUMP"), Opt.color("F:JUMP"));
        if (Fx.TRAIL.on() && trail.size() > 1)
            strip(buf, m, trail.stream().map(v -> v.add(0, 0.15, 0)).toList(), Opt.color("F:TRAIL"));
        if (Fx.TARGET_RING.on() && attacked != null && attacked.isAlive() && now - attackedAt < 3000) {
            double h = attacked.getHeight() * (0.5 + 0.5 * Math.sin(now / 300.0));
            circle(buf, m, attacked.getLerpedPos(delta).add(0, h, 0), attacked.getWidth(), Opt.color("F:TARGET_RING"));
        }
        if (!mc.options.getPerspective().isFirstPerson()) {
            Vec3d p = mc.player.getLerpedPos(delta);
            if (Fx.HALO.on()) circle(buf, m, p.add(0, mc.player.getHeight() + 0.35, 0), 0.3 * size("F:HALO"), Opt.color("F:HALO"));
            if (Fx.ORBS.on())
                for (int i = 0; i < Opt.get("F:ORBS", "count", 3); i++) {
                    double a = now / 400.0 + i * Math.PI * 2 / Opt.get("F:ORBS", "count", 3);
                    circle(buf, m, p.add(Math.cos(a) * 0.8, 1 + Math.sin(a * 2) * 0.3, Math.sin(a) * 0.8), 0.08, Opt.color("F:ORBS"));
                }
        }
        if (Fx.PULSE.on())
            for (int i = 0; i < 3; i++) {
                double t = (now / 1200.0 + i / 3.0) % 1;
                circle(buf, m, mc.player.getLerpedPos(delta).add(0, 0.05, 0), t * 1.2 * size("F:PULSE"), Opt.color("F:PULSE"));
            }
        if (Fx.MARK.on() && attacked != null && attacked.isAlive() && now - attackedAt < 5000) {
            Vec3d top = attacked.getLerpedPos(delta).add(0, attacked.getHeight() + 0.6, 0);
            double s = 0.2 * size("F:MARK"), a = now / 300.0, dx = Math.cos(a) * s, dz = Math.sin(a) * s;
            strip(buf, m, List.of(top.add(0, s * 1.5, 0), top.add(dx, 0, dz), top.add(0, -s * 1.5, 0),
                    top.add(-dx, 0, -dz), top.add(0, s * 1.5, 0)), Opt.color("F:MARK"));
        }
        if (!mc.options.getPerspective().isFirstPerson()) {
            Vec3d p = mc.player.getLerpedPos(delta);
            if (Fx.SPIRAL.on()) {
                List<Vec3d> points = new ArrayList<>();
                for (int i = 0; i <= 80; i++) {
                    double a = i * 0.25 + now / 250.0, r = 0.7 * size("F:SPIRAL");
                    points.add(p.add(Math.cos(a) * r, i * 0.025, Math.sin(a) * r));
                }
                strip(buf, m, points, Opt.color("F:SPIRAL"));
            }
            if (Fx.WINGS.on()) {
                double yaw = Math.toRadians(mc.player.bodyYaw), flap = 0.35 + 0.2 * Math.sin(now / 250.0);
                Vec3d side = new Vec3d(Math.cos(yaw), 0, Math.sin(yaw));
                Vec3d back = new Vec3d(Math.sin(yaw), 0, -Math.cos(yaw));
                Vec3d root = p.add(back.multiply(0.2)).add(0, 1.2, 0);
                double[][] shape = {{0, 0}, {0.5, 0.6}, {1.2, 0.7}, {0.9, 0.2}, {1.0, -0.2}, {0.6, -0.1}, {0.55, -0.5}, {0, -0.2}};
                for (int dir : new int[]{-1, 1}) {
                    List<Vec3d> points = new ArrayList<>();
                    for (double[] v : shape)
                        points.add(root.add(side.multiply(dir * v[0] * size("F:WINGS")))
                                .add(back.multiply(v[0] * flap)).add(0, v[1] * size("F:WINGS"), 0));
                    points.add(root);
                    strip(buf, m, points, Opt.color("F:WINGS"));
                }
            }
        }
        matrices.pop();
    }

    private static double size(String key) { return Opt.get(key, "size", 100) / 100.0; }

    private static net.minecraft.particle.SimpleParticleType particle(String key, int def) {
        net.minecraft.particle.SimpleParticleType[] types = {ParticleTypes.END_ROD, ParticleTypes.FLAME,
                ParticleTypes.HEART, ParticleTypes.NOTE, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.CHERRY_LEAVES,
                ParticleTypes.SNOWFLAKE, ParticleTypes.HAPPY_VILLAGER};
        return types[Math.floorMod(Opt.get(key, "type", def), types.length)];
    }

    private static void circle(VertexConsumer buf, Matrix4f m, Vec3d c, double radius, int color) {
        List<Vec3d> points = new ArrayList<>();
        for (int i = 0; i <= 40; i++) {
            double a = Math.PI * 2 * i / 40;
            points.add(c.add(Math.cos(a) * radius, 0, Math.sin(a) * radius));
        }
        strip(buf, m, points, color);
    }

    // прозрачные точки по краям, чтобы отдельные линии не соединялись
    private static void strip(VertexConsumer buf, Matrix4f m, List<Vec3d> points, int color) {
        point(buf, m, points.get(0), color & 0xFFFFFF);
        for (Vec3d p : points) point(buf, m, p, color);
        point(buf, m, points.get(points.size() - 1), color & 0xFFFFFF);
    }

    private static void point(VertexConsumer buf, Matrix4f m, Vec3d p, int color) {
        buf.vertex(m, (float) p.x, (float) p.y, (float) p.z).color(color);
    }

    private static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        List<String> lines = new ArrayList<>();
        if (Fx.SPEED.on()) lines.add(String.format("Скорость: %.1f б/с", speed));
        if (Fx.CLOCK.on()) lines.add(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        if (Fx.BIOME.on()) lines.add(mc.world.getBiome(mc.player.getBlockPos()).getKey()
                .map(k -> k.getValue().getPath()).orElse("?"));
        if (Fx.SESSION.on()) {
            long sec = (System.currentTimeMillis() - start) / 1000;
            lines.add(String.format("В игре: %d:%02d:%02d", sec / 3600, sec / 60 % 60, sec % 60));
        }
        Extra.lines(mc, lines);
        int y = h - 12;
        for (String line : lines) {
            ctx.drawTextWithShadow(mc.textRenderer, line, w - mc.textRenderer.getWidth(line) - 4, y, Theme.color());
            y -= 11;
        }
        if (Fx.SLOT.on())
            ctx.drawBorder(w / 2 - 92 + mc.player.getInventory().selectedSlot * 20, h - 23, 24, 24, Opt.color("F:SLOT"));
    }
}
