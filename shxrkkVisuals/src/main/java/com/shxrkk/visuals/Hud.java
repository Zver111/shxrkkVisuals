package com.shxrkk.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

public class Hud {
    private static final int WHITE = 0xFFFFFFFF, BG = 0x90000000;

    private static final java.util.List<Long> leftClicks = new java.util.ArrayList<>(),
            rightClicks = new java.util.ArrayList<>();
    private static boolean leftWas, rightWas;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();

        int y = 4;
        push(ctx, 0);
        if (Module.WATERMARK.enabled) y = line(ctx, "shxrkkVisuals", y, Theme.color());
        if (Module.FPS.enabled) y = line(ctx, "FPS: " + mc.getCurrentFps(), y, WHITE);
        if (Module.COORDS.enabled) {
            String pos = String.format("XYZ: %d %d %d [%s]", mc.player.getBlockX(), mc.player.getBlockY(),
                    mc.player.getBlockZ(), mc.player.getHorizontalFacing().asString());
            line(ctx, pos, y, WHITE);
        }

        ctx.getMatrices().pop();

        push(ctx, 1);
        if (Module.ARRAY_LIST.enabled) {
            int ay = 4;
            for (Module m : Module.values()) {
                if (!m.enabled) continue;
                int tw = mc.textRenderer.getWidth(m.title);
                ctx.fill(w - tw - 8, ay - 2, w, ay + 10, BG);
                ctx.drawTextWithShadow(mc.textRenderer, m.title, w - tw - 4, ay, Theme.color());
                ay += 12;
            }
        }

        ctx.getMatrices().pop();

        push(ctx, 2);
        if (Module.KEYSTROKES.enabled) {
            key(ctx, mc.options.forwardKey, "W", 26, h - 70, 20);
            key(ctx, mc.options.leftKey, "A", 4, h - 48, 20);
            key(ctx, mc.options.backKey, "S", 26, h - 48, 20);
            key(ctx, mc.options.rightKey, "D", 48, h - 48, 20);
            key(ctx, mc.options.jumpKey, "SPACE", 4, h - 26, 64);
        }

        ctx.getMatrices().pop();

        push(ctx, 3);
        if (Module.ARMOR.enabled) {
            int ay = h - 20;
            for (ItemStack stack : mc.player.getArmorItems()) {
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, w / 2 + 95, ay);
                if (stack.isDamageable()) {
                    int left = stack.getMaxDamage() - stack.getDamage();
                    float part = (float) left / stack.getMaxDamage();
                    int color = part > 0.5f ? 0xFF55FF55 : part > 0.2f ? 0xFFFFFF55 : 0xFFFF5555;
                    ctx.drawTextWithShadow(mc.textRenderer, String.valueOf(left), w / 2 + 114, ay + 4, color);
                }
                ay -= 18;
            }
        }
        ctx.getMatrices().pop();

        push(ctx, 5);
        if (Module.INVENTORY.enabled) {
            int ix = w / 2 - 82, iy = h - 118;
            ctx.fill(ix, iy, ix + 164, iy + 56, BG);
            for (int i = 0; i < 27; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i + 9);
                int sx = ix + 2 + (i % 9) * 18, sy = iy + 2 + (i / 9) * 18;
                ctx.drawItem(stack, sx, sy);
                ctx.drawStackOverlay(mc.textRenderer, stack, sx, sy);
            }
        }
        ctx.getMatrices().pop();

        push(ctx, 4);
        if (Module.TARGET.enabled && mc.targetedEntity instanceof LivingEntity target) {
            int x = w / 2 + 12, ty = h / 2 + 12;
            float hp = Math.max(0, Math.min(1, target.getHealth() / target.getMaxHealth()));
            ctx.fill(x, ty, x + 110, ty + 30, BG);
            ctx.drawTextWithShadow(mc.textRenderer, target.getName(), x + 5, ty + 5, WHITE);
            ctx.fill(x + 5, ty + 20, x + 105, ty + 25, 0xFF333333);
            ctx.fill(x + 5, ty + 20, x + 5 + (int) (100 * hp), ty + 25, Theme.color());
        }

        ctx.getMatrices().pop();

        boolean left = mc.options.attackKey.isPressed(), right = mc.options.useKey.isPressed();
        long now = System.currentTimeMillis();
        if (left && !leftWas) leftClicks.add(now);
        if (right && !rightWas) rightClicks.add(now);
        leftWas = left;
        rightWas = right;
        leftClicks.removeIf(t -> now - t > 1000);
        rightClicks.removeIf(t -> now - t > 1000);
        if (Module.CPS.enabled) {
            push(ctx, 2);
            ctx.drawTextWithShadow(mc.textRenderer, "CPS " + leftClicks.size() + " | " + rightClicks.size(),
                    4, h - 82, WHITE);
            ctx.getMatrices().pop();
        }

        if (Module.POTIONS.enabled) {
            push(ctx, 6);
            int py = h / 2 - 60;
            for (var effect : mc.player.getStatusEffects()) {
                int sec = effect.getDuration() / 20;
                String time = effect.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
                String name = effect.getEffectType().value().getName().getString();
                if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
                py = line(ctx, name + "  " + time, py, !effect.isInfinite() && sec < 10 ? 0xFFFF5555 : WHITE);
            }
            ctx.getMatrices().pop();
        }

        if (Module.CROSSHAIR.enabled && mc.options.getPerspective().isFirstPerson()) {
            int cx = w / 2, cy = h / 2;
            ctx.fill(cx - 7, cy, cx - 2, cy + 1, Theme.color());
            ctx.fill(cx + 3, cy, cx + 8, cy + 1, Theme.color());
            ctx.fill(cx, cy - 7, cx + 1, cy - 2, Theme.color());
            ctx.fill(cx, cy + 3, cx + 1, cy + 8, Theme.color());
        }
    }

    private static void push(DrawContext ctx, int element) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(HudLayout.x[element], HudLayout.y[element], 0);
    }

    private static int line(DrawContext ctx, String text, int y, int color) {
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, 4, y, color);
        return y + 11;
    }

    private static void key(DrawContext ctx, KeyBinding key, String name, int x, int y, int width) {
        boolean down = key.isPressed();
        ctx.fill(x, y, x + width, y + 20, down ? Theme.color() : BG);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, name,
                x + width / 2, y + 6, WHITE);
    }
}
