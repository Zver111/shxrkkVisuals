package com.shxrkk.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import java.util.List;

public enum Extra {
    DEATH("Точка смерти"), SLOTS("Свободные слоты"), LIGHT("Уровень света"),
    NETHER("Коорд. Незера"), ARROWS("Счётчик стрел"), COMBO("Комбо"),
    SPARKS("Цветные искры удара"), STEPS_COLOR("Цветной след"), GLOW("Свечение краёв"),
    HOTBAR("Рамка хотбара"), CINEMA("Кинополосы");

    public final String title;
    Extra(String title) { this.title = title; }
    public boolean on() { return Config.get("ex:" + name(), 0) == 1; }
    public void toggle() { Config.set("ex:" + name(), on() ? 0 : 1); }

    private static BlockPos death;
    private static Object deathWorld;
    private static int combo;
    private static long comboTime;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(Survival::tick);
        HudRenderCallback.EVENT.register((ctx, counter) -> overlay(ctx));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof LivingEntity) {
                long now = System.currentTimeMillis();
                combo = now - comboTime < 3000 ? combo + 1 : 1;
                comboTime = now;
                if (SPARKS.on()) for (int i = 0; i < 14; i++)
                    dust(entity.getX() + world.random.nextGaussian() * 0.35,
                            entity.getBodyY(0.5) + world.random.nextGaussian() * 0.35,
                            entity.getZ() + world.random.nextGaussian() * 0.35, 1f);
            }
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.world == null) { death = null; combo = 0; return; }
            if (mc.player.hurtTime > 0) combo = 0;
            if (STEPS_COLOR.on() && mc.player.isOnGround() && mc.player.age % 2 == 0
                    && mc.player.getVelocity().horizontalLengthSquared() > 0.003)
                dust(mc.player.getX(), mc.player.getY() + 0.1, mc.player.getZ(), 0.9f);
            if (!mc.player.isAlive()) {
                death = mc.player.getBlockPos();
                deathWorld = mc.world.getRegistryKey();
            }
        });
    }

    private static void dust(double x, double y, double z, float size) {
        ShxrkkVisuals.spawningHit = true; // не скрывать через No Render
        MinecraftClient.getInstance().particleManager.addParticle(
                new DustParticleEffect(Theme.color() & 0xFFFFFF, size), x, y, z, 0, 0, 0);
        ShxrkkVisuals.spawningHit = false;
    }

    private static void overlay(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int rgb = Theme.color() & 0xFFFFFF;
        if (GLOW.on()) {
            ctx.fillGradient(0, 0, w, h / 6, 0x50000000 | rgb, rgb);
            ctx.fillGradient(0, h - h / 6, w, h, rgb, 0x50000000 | rgb);
        }
        if (HOTBAR.on()) ctx.drawBorder(w / 2 - 93, h - 24, 186, 24, 0xFF000000 | rgb);
        if (CINEMA.on()) {
            ctx.fill(0, 0, w, h / 12, 0xFF000000);
            ctx.fill(0, h - h / 12, w, h, 0xFF000000);
        }
    }

    public static void lines(MinecraftClient mc, List<String> lines) {
        Survival.lines(mc, lines);
        var player = mc.player;
        BlockPos pos = player.getBlockPos();
        if (DEATH.on() && death != null && mc.world.getRegistryKey() == deathWorld) {
            int far = (int) Math.sqrt(pos.getSquaredDistance(death));
            lines.add("Смерть: " + death.getX() + " " + death.getY() + " " + death.getZ() + " (" + far + " м)");
        }
        if (SLOTS.on()) {
            int free = 0;
            for (int i = 0; i < 36; i++) if (player.getInventory().getStack(i).isEmpty()) free++;
            lines.add("Свободно слотов: " + free);
        }
        if (LIGHT.on()) lines.add("Свет блоков: " + mc.world.getLightLevel(LightType.BLOCK, pos));
        if (NETHER.on() && mc.world.getRegistryKey() != World.END) {
            boolean nether = mc.world.getRegistryKey() == World.NETHER;
            int x = nether ? pos.getX() * 8 : Math.floorDiv(pos.getX(), 8);
            int z = nether ? pos.getZ() * 8 : Math.floorDiv(pos.getZ(), 8);
            lines.add((nether ? "Обычный мир: " : "Незер: ") + x + " " + z);
        }
        if (ARROWS.on()) {
            var inv = player.getInventory();
            lines.add("Стрелы: " + (inv.count(Items.ARROW) + inv.count(Items.SPECTRAL_ARROW)
                    + inv.count(Items.TIPPED_ARROW)));
        }
        if (COMBO.on() && combo > 1 && System.currentTimeMillis() - comboTime < 3000)
            lines.add("Комбо: x" + combo);
    }
}
