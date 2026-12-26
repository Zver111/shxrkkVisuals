package com.shxrkk.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

public class PvpHud {
    private static final int WHITE = 0xFFFFFFFF, BG = 0xB0101016;
    public static long lastHit;
    private static LivingEntity lastTarget;
    private static float shownHp;

    // панель со срезанными углами и полоской цвета темы
    public static void panel(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x + 1, y, x + w - 1, y + h, BG);
        ctx.fill(x, y + 1, x + 1, y + h - 1, BG);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, BG);
        ctx.fill(x + 1, y, x + w - 1, y + 1, Theme.color());
    }

    public static void target(DrawContext ctx, LivingEntity target, int x, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        float hp = MathHelper.clamp(target.getHealth() / target.getMaxHealth(), 0, 1);
        if (target != lastTarget) {
            lastTarget = target;
            shownHp = hp;
        }
        shownHp += (hp - shownHp) * 0.1f; // плавная полоска

        panel(ctx, x, y, 130, 34);
        int tx = x + 6;
        if (target instanceof AbstractClientPlayerEntity player) {
            PlayerSkinDrawer.draw(ctx, player.getSkinTextures(), x + 5, y + 5, 24);
            tx = x + 34;
        }
        String name = font.trimToWidth(target.getName().getString(), x + 124 - tx);
        ctx.drawTextWithShadow(font, name, tx, y + 6, WHITE);
        String text = String.format("%.1f HP", target.getHealth() + target.getAbsorptionAmount());
        ctx.drawTextWithShadow(font, text, tx, y + 17, 0xFFBBBBCC);
        ctx.fill(tx, y + 28, x + 124, y + 31, 0xFF33333D);
        ctx.fill(tx, y + 28, tx + (int) ((x + 124 - tx) * shownHp), y + 31, Theme.color());
    }

    public static void render(DrawContext ctx, MinecraftClient mc, int w, int h) {
        var font = mc.textRenderer;
        var player = mc.player;
        long now = System.currentTimeMillis();

        if (Module.LOW_HP.enabled && !player.isCreative() && !player.isSpectator()
                && player.getHealth() + player.getAbsorptionAmount() <= 8) {
            int alpha = 70 + (int) (40 * Math.sin(now / 150.0));
            int red = alpha << 24 | 0xFF2020;
            ctx.fillGradient(0, 0, w, h / 5, red, 0x00FF2020);
            ctx.fillGradient(0, h - h / 5, w, h, 0x00FF2020, red);
        }

        if (Module.HITMARKER.enabled && now - lastHit < 200
                && mc.options.getPerspective().isFirstPerson()) {
            int cx = w / 2, cy = h / 2;
            for (int i = 4; i < 9; i++) {
                for (int sx = -1; sx <= 1; sx += 2)
                    for (int sy = -1; sy <= 1; sy += 2)
                        ctx.fill(cx + sx * i, cy + sy * i, cx + sx * i + 1, cy + sy * i + 1, WHITE);
            }
        }

        if (Module.ITEM_COUNT.enabled) {
            Item[] items = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENDER_PEARL};
            for (int i = 0; i < items.length; i++) {
                int count = player.getInventory().count(items[i]);
                int x = w / 2 - 190 + i * 22, y = h - 20;
                ctx.drawItem(new ItemStack(items[i]), x, y);
                ctx.getMatrices().push();
                ctx.getMatrices().translate(0, 0, 200); // цифра поверх иконки
                ctx.drawTextWithShadow(font, String.valueOf(count), x + 10, y + 9,
                        count > 0 ? WHITE : 0xFFFF5555);
                ctx.getMatrices().pop();
            }
        }

        if (Module.DURABILITY.enabled) {
            int y = 34;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
                ItemStack stack = player.getEquippedStack(slot);
                if (!stack.isDamageable()
                        || stack.getMaxDamage() - stack.getDamage() > stack.getMaxDamage() / 10) continue;
                ctx.drawCenteredTextWithShadow(font,
                        "Ломается: " + stack.getName().getString(), w / 2, y, 0xFFFF5555);
                y += 11;
            }
        }

        if (Module.PING.enabled && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
            if (entry != null) {
                String text = "Ping: " + entry.getLatency() + " ms";
                ctx.drawTextWithShadow(font, text, w / 2 - font.getWidth(text) / 2, 22, WHITE);
            }
        }

        if (Module.COMPASS.enabled) {
            String[] sides = {"Ю", "ЮЗ", "З", "СЗ", "С", "СВ", "В", "ЮВ"};
            panel(ctx, w / 2 - 70, 3, 140, 15);
            for (int i = 0; i < sides.length; i++) {
                float delta = MathHelper.wrapDegrees(i * 45 - player.getYaw());
                if (Math.abs(delta) > 60) continue;
                ctx.drawCenteredTextWithShadow(font, sides[i], w / 2 + (int) delta, 7,
                        Math.abs(delta) < 15 ? Theme.color() : WHITE);
            }
        }
    }
}
