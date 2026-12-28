package com.shxrkk.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public enum Glass {
    ISLAND("Dynamic Island"), FPS_GRAPH("График FPS"), SPEED_GRAPH("График скорости"),
    TARGET("Стеклянный TargetHUD"), HIT_RING("Кольцо удара"), MOUSE("Кнопки мыши"),
    HAND("Карточка предмета"), MOVE("Статус движения"), FOOD_WARN("Мало еды"), RAINBOW("Переливающаяся рамка"),
    KEYBINDS("Список биндов"), POTION_CARD("Карточка зелий");

    public final String title;
    Glass(String title) { this.title = title; }
    public boolean on() {
        // карточки в новом стиле включены сразу
        boolean byDefault = this == ISLAND || this == TARGET || this == KEYBINDS || this == POTION_CARD;
        return Config.get("glass:" + name(), byDefault ? 1 : 0) == 1;
    }
    public void toggle() { Config.set("glass:" + name(), on() ? 0 : 1); }

    private static final int BG = 0xE0141419;
    private static final int[] fps = new int[50], speed = new int[50];
    private static long sample, hit;
    private static double lastX, lastZ;
    private static LivingEntity target;
    private static float shownHp;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, result) -> {
            if (world.isClient && entity instanceof LivingEntity living) {
                target = living;
                hit = System.currentTimeMillis();
            }
            return ActionResult.PASS;
        });
        HudRenderCallback.EVENT.register((ctx, counter) -> hud(ctx));
    }

    private static void addBind(java.util.List<String[]> list, String id, String title, boolean on) {
        int code = Config.get(id, -1);
        if (code < 0) return;
        String key = net.minecraft.client.util.InputUtil.fromKeyCode(code, 0).getLocalizedText().getString();
        list.add(new String[]{title, key, on ? "on" : null});
    }

    private static void graph(DrawContext ctx, int y, int[] data, String label) {
        var font = MinecraftClient.getInstance().textRenderer;
        Ui.glass(ctx, 4, y, 108, 36, BG);
        int max = 1;
        for (int v : data) max = Math.max(max, v);
        for (int i = 0; i < data.length; i++) {
            int tall = data[i] * 20 / max;
            ctx.fill(8 + i * 2, y + 32 - tall, 9 + i * 2, y + 32, Theme.color());
        }
        ctx.drawTextWithShadow(font, label, 9, y + 3, 0xFFFFFFFF);
    }

    private static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        var font = mc.textRenderer;
        var p = mc.player;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        long now = System.currentTimeMillis();

        if (now - sample >= 100) {
            double moved = Math.hypot(p.getX() - lastX, p.getZ() - lastZ);
            System.arraycopy(fps, 1, fps, 0, fps.length - 1);
            System.arraycopy(speed, 1, speed, 0, speed.length - 1);
            fps[fps.length - 1] = mc.getCurrentFps();
            speed[speed.length - 1] = moved > 20 ? 0 : (int) (moved * 1000 / Math.max(100, now - sample) * 10);
            lastX = p.getX();
            lastZ = p.getZ();
            sample = now;
        }

        if (ISLAND.on()) {
            var entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            String text = "shxrkk  •  " + p.getName().getString() + "  •  "
                    + (entry == null ? 0 : entry.getLatency()) + " ms  •  " + mc.getCurrentFps() + " FPS  •  "
                    + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            int width = font.getWidth(text) + 24, y = Module.COMPASS.enabled ? 30 : 5;
            Ui.glass(ctx, w / 2 - width / 2, y, width, 18, 0xE0141419);
            ctx.drawCenteredTextWithShadow(font, text, w / 2, y + 5, Theme.color());
        }
        if (FPS_GRAPH.on()) graph(ctx, h / 2 + 10, fps, "FPS " + fps[fps.length - 1]);
        if (SPEED_GRAPH.on()) graph(ctx, h / 2 + 50, speed, "Скорость " + speed[speed.length - 1] / 10f);

        if (TARGET.on() && target != null && target.isAlive() && now - hit < 5000) {
            int x = w / 2 + 20, y = h / 2 + 34;
            float part = Math.max(0f, Math.min(1f, target.getHealth() / target.getMaxHealth()));
            shownHp += (part - shownHp) * 0.08f;
            Ui.glass(ctx, x, y, 124, 34, BG);
            ctx.drawTextWithShadow(font, target.getName(), x + 8, y + 6, 0xFFFFFFFF);
            String health = (int) Math.ceil(target.getHealth()) + "hp";
            ctx.drawTextWithShadow(font, health, x + 116 - font.getWidth(health), y + 6, Theme.color());
            Ui.glass(ctx, x + 8, y + 20, 108, 7, 0x80000000);
            Ui.glass(ctx, x + 8, y + 20, (int) (108 * shownHp), 7, Theme.color());
        }
        if (HIT_RING.on() && now - hit < 300) {
            float t = (now - hit) / 300f;
            int radius = 5 + (int) (10 * t), color = (int) (255 * (1 - t)) << 24 | Theme.color() & 0xFFFFFF;
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40;
                int x = w / 2 + (int) Math.round(Math.cos(a) * radius), y = h / 2 + (int) Math.round(Math.sin(a) * radius);
                ctx.fill(x, y, x + 1, y + 1, color);
            }
        }
        if (MOUSE.on()) {
            Ui.glass(ctx, 72, h - 48, 22, 26, mc.options.attackKey.isPressed() ? Theme.color() : BG);
            Ui.glass(ctx, 96, h - 48, 22, 26, mc.options.useKey.isPressed() ? Theme.color() : BG);
            ctx.drawCenteredTextWithShadow(font, "Л", 83, h - 39, 0xFFFFFFFF);
            ctx.drawCenteredTextWithShadow(font, "П", 107, h - 39, 0xFFFFFFFF);
        }
        if (KEYBINDS.on()) {
            java.util.List<String[]> binds = new java.util.ArrayList<>();
            for (Module m : Module.values()) addBind(binds, "M:" + m.name(), m.title, m.enabled);
            for (NoRender n : NoRender.values()) addBind(binds, "N:" + n.name(), n.title, n.on);
            if (!binds.isEmpty()) {
                Ui.glass(ctx, 4, 44, 120, 20 + binds.size() * 12, BG);
                ctx.drawTextWithShadow(font, "Keybinds", 12, 50, Theme.color());
                int y = 63;
                for (String[] bind : binds) {
                    ctx.drawTextWithShadow(font, font.trimToWidth(bind[0], 76), 12, y, bind[2] != null ? 0xFFFFFFFF : 0xFF77778A);
                    ctx.drawTextWithShadow(font, bind[1], 116 - font.getWidth(bind[1]), y, 0xFFB0B0C0);
                    y += 12;
                }
            }
        }
        var effects = p.getStatusEffects();
        if (POTION_CARD.on() && !effects.isEmpty()) {
            int x = w - 144, y = h / 2 - 50;
            Ui.glass(ctx, x, y, 140, 20 + effects.size() * 12, BG);
            ctx.drawTextWithShadow(font, "Potions", x + 8, y + 6, Theme.color());
            y += 19;
            for (var effect : effects) {
                int sec = effect.getDuration() / 20;
                String time = effect.isInfinite() ? "∞" : sec / 60 + "m" + sec % 60 + "s";
                String name = effect.getEffectType().value().getName().getString()
                        + (effect.getAmplifier() > 0 ? " " + (effect.getAmplifier() + 1) : "");
                ctx.fill(x + 7, y, x + 9, y + 8, 0xFF000000 | effect.getEffectType().value().getColor());
                ctx.drawTextWithShadow(font, font.trimToWidth(name, 88), x + 13, y, 0xFFFFFFFF);
                ctx.drawTextWithShadow(font, time, x + 132 - font.getWidth(time), y, 0xFFB0B0C0);
                y += 12;
            }
        }
        ItemStack stack = p.getMainHandStack();
        if (HAND.on() && !stack.isEmpty()) {
            Ui.glass(ctx, w - 134, h - 92, 130, 26, BG);
            ctx.drawItem(stack, w - 128, h - 87);
            String info = stack.isDamageable() ? "прочность " + (stack.getMaxDamage() - stack.getDamage())
                    : "x" + stack.getCount();
            ctx.drawTextWithShadow(font, font.trimToWidth(stack.getName().getString(), 100), w - 108, h - 88, 0xFFFFFFFF);
            ctx.drawTextWithShadow(font, info, w - 108, h - 78, Theme.color());
        }
        if (MOVE.on()) {
            String state = p.isSneaking() ? "Крадусь" : p.isSprinting() ? "Бег" : "Шаг";
            Ui.glass(ctx, w / 2 - 164, h - 20, 56, 16, BG);
            ctx.drawCenteredTextWithShadow(font, state, w / 2 - 136, h - 16, Theme.color());
        }
        if (FOOD_WARN.on() && !p.isCreative() && p.getHungerManager().getFoodLevel() <= 6)
            ctx.drawCenteredTextWithShadow(font, "Пора поесть!", w / 2, h / 2 + 76, 0xFFFFB04A);
        if (RAINBOW.on()) {
            for (int i = 0; i < w; i += 4) {
                int color = 0xC0000000 | java.awt.Color.HSBtoRGB((i / (float) w + now % 4000 / 4000f), 0.7f, 1f) & 0xFFFFFF;
                ctx.fill(i, 0, i + 4, 2, color);
                ctx.fill(i, h - 2, i + 4, h, color);
            }
        }
    }
}
