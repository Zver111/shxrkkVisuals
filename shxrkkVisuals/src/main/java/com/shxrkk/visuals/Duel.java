package com.shxrkk.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;

// ПвП-подсказки: только то, что игрок и так может увидеть
public enum Duel {
    CRIT("Крит готов"), SPRINT("Сброс спринта"), MY_HP("Моё HP под прицелом"), SUPPLIES("Расходники"),
    ACCURACY("Точность ударов"), TAKEN("Полученный урон"), SUMMARY("Итоги боя"),
    GEAR("Снаряжение цели"), SHIELD("Щит сбит"), NO_TOTEM("Нет тотема в руке");

    public final String title;
    Duel(String title) { this.title = title; }
    public boolean on() { return Config.get("duel:" + name(), 1) == 1; }
    public void toggle() { Config.set("duel:" + name(), on() ? 0 : 1); }

    private static final int BG = 0xE0121219;
    private static int swings, hits, fightHits;
    private static float lastHp = -1, taken, fightTaken;
    private static long lastAction, fightStart, takenTime, hitTime;
    private static boolean attackWas, fighting;
    private static LivingEntity target;
    private static String summary = "";
    private static long summaryTime;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, result) -> {
            if (world.isClient && entity instanceof LivingEntity living) {
                target = living;
                hitTime = System.currentTimeMillis();
                action();
                hits++;
                fightHits++;
            }
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) { lastHp = -1; fighting = false; return; }
            boolean attack = mc.options.attackKey.isPressed() && mc.currentScreen == null;
            if (attack && !attackWas) swings++;
            attackWas = attack;
            float hp = mc.player.getHealth() + mc.player.getAbsorptionAmount();
            if (lastHp >= 0 && hp < lastHp) {
                taken = lastHp - hp;
                takenTime = System.currentTimeMillis();
                if (fighting) fightTaken += taken;
            }
            lastHp = hp;
            long now = System.currentTimeMillis();
            if (fighting && now - lastAction > 6000) {   // 6 секунд тишины: бой окончен
                fighting = false;
                summary = String.format("Ударов %d  •  получено %.1f  •  %d с", fightHits, fightTaken,
                        (lastAction - fightStart) / 1000);
                summaryTime = now;
            }
        });
        HudRenderCallback.EVENT.register((ctx, counter) -> hud(ctx));
    }

    private static void action() {
        lastAction = System.currentTimeMillis();
        if (!fighting) {
            fighting = true;
            fightStart = lastAction;
            fightHits = 0;
            fightTaken = 0;
        }
    }

    private static void pill(DrawContext ctx, String text, int cx, int y, int color) {
        var font = MinecraftClient.getInstance().textRenderer;
        int width = font.getWidth(text) + 12;
        Ui.glass(ctx, cx - width / 2, y, width, 14, BG);
        ctx.drawCenteredTextWithShadow(font, text, cx, y + 3, color);
    }

    private static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        var p = mc.player;
        var font = mc.textRenderer;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int cx = w / 2, cy = h / 2;
        long now = System.currentTimeMillis();

        if (CRIT.on() && !p.isOnGround() && p.getVelocity().y < 0 && !p.isTouchingWater() && !p.isClimbing()
                && p.getAttackCooldownProgress(0f) > 0.9f && !p.isSprinting())
            pill(ctx, "КРИТ", cx, cy + 30, 0xFFFFD84A);
        if (SPRINT.on() && p.isSprinting() && now - hitTime < 500)
            pill(ctx, "отпусти W", cx, cy + 46, 0xFF7FE8FF);
        if (MY_HP.on() && !p.isCreative() && !p.isSpectator()) {
            float hp = p.getHealth() + p.getAbsorptionAmount();
            ctx.drawCenteredTextWithShadow(font, String.format("%.1f ❤", hp), cx - 34, cy - 4,
                    hp > 12 ? 0xFF6CFF8A : hp > 6 ? 0xFFFFD84A : 0xFFFF5555);
        }
        if (TAKEN.on() && now - takenTime < 900)
            ctx.drawCenteredTextWithShadow(font, String.format("-%.1f", taken), cx - 34,
                    cy - 16 - (int) ((now - takenTime) / 60), 0xFFFF5555);
        if (SUPPLIES.on()) {
            Item[] items = {Items.ENDER_PEARL, Items.EXPERIENCE_BOTTLE, Items.SPLASH_POTION, Items.ARROW};
            var inv = p.getInventory();
            int x = cx + 98 + 44;
            for (Item item : items) {
                int total = 0;
                for (int i = 0; i < inv.size(); i++)
                    if (inv.getStack(i).isOf(item)) total += inv.getStack(i).getCount();
                if (total == 0) continue;
                Ui.glass(ctx, x, h - 20, 40, 18, BG);
                ctx.drawItem(new ItemStack(item), x + 1, h - 19);
                ctx.drawTextWithShadow(font, "" + total, x + 20, h - 15, 0xFFFFFFFF);
                x += 43;
            }
        }
        if (ACCURACY.on() && swings > 0)
            pill(ctx, "Точность " + Math.min(100, hits * 100 / swings) + "%", cx, 24, Theme.color());
        if (SUMMARY.on() && now - summaryTime < 6000 && !summary.isEmpty())
            pill(ctx, summary, cx, cy - 56, 0xFFFFFFFF);
        if (GEAR.on() && target instanceof PlayerEntity && target.isAlive() && now - hitTime < 5000) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                    EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
            Ui.glass(ctx, cx + 20, cy + 70, 112, 22, BG);
            for (int i = 0; i < slots.length; i++)
                ctx.drawItem(target.getEquippedStack(slots[i]), cx + 23 + i * 18, cy + 73);
        }
        if (SHIELD.on() && p.getItemCooldownManager().isCoolingDown(new ItemStack(Items.SHIELD)))
            pill(ctx, "Щит сбит!", cx, cy + 62, 0xFFFF7A4A);
        if (NO_TOTEM.on() && p.getInventory().contains(new ItemStack(Items.TOTEM_OF_UNDYING))
                && !p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)
                && !p.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING) && p.getHealth() <= 10)
            pill(ctx, "Возьми тотем!", cx, cy - 74, 0xFFFF5555);
    }
}
