package com.shxrkk.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import java.util.*;

public class Pvp {
    private static final Map<UUID, Integer> pops = new HashMap<>();
    private static final long[] cooldownStart = new long[2];
    private static Entity target;
    private static double reach;
    private static long hitTime;
    private static boolean warned;

    public static void totemPop(Entity entity) {
        if (entity != MinecraftClient.getInstance().player) pops.merge(entity.getUuid(), 1, Integer::sum);
    }

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof LivingEntity) {
                Vec3d eye = player.getEyePos();
                Box box = entity.getBoundingBox();
                reach = eye.distanceTo(new Vec3d(MathHelper.clamp(eye.x, box.minX, box.maxX),
                        MathHelper.clamp(eye.y, box.minY, box.maxY), MathHelper.clamp(eye.z, box.minZ, box.maxZ)));
                target = entity;
                hitTime = System.currentTimeMillis();
            }
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) { pops.clear(); target = null; return; }
            // после своей смерти счёт начинается заново
            if (!mc.player.isAlive()) pops.clear();
            boolean broken = !lowArmor(mc).isEmpty();
            if (broken && !warned && PvpFx.ARMOR_WARN.on())
                mc.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 1f, 0.6f);
            warned = broken;
        });
        HudRenderCallback.EVENT.register((ctx, counter) -> hud(ctx));
    }

    // броня, у которой осталось меньше 10% прочности
    private static List<ItemStack> lowArmor(MinecraftClient mc) {
        List<ItemStack> list = new ArrayList<>();
        for (ItemStack s : mc.player.getArmorItems())
            if (s.isDamageable() && s.getMaxDamage() - s.getDamage() < s.getMaxDamage() / 10) list.add(s);
        return list;
    }

    private static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        var font = mc.textRenderer;
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;

        float charge = mc.player.getAttackCooldownProgress(0f);
        if (PvpFx.ATTACK_CD.on() && charge < 1f) {
            ctx.fill(cx - 10, cy + 11, cx + 10, cy + 14, 0x90000000);
            ctx.fill(cx - 10, cy + 11, cx - 10 + (int) (20 * charge), cy + 14, Theme.color());
        }

        if (PvpFx.ITEM_CD.on()) {
            ItemStack[] items = {new ItemStack(Items.ENDER_PEARL), new ItemStack(Items.CHORUS_FRUIT)};
            long now = System.currentTimeMillis();
            int x = cx - 60;
            for (int i = 0; i < items.length; i++) {
                float left = mc.player.getItemCooldownManager().getCooldownProgress(items[i], 0f);
                if (left <= 0) { cooldownStart[i] = 0; continue; }
                if (cooldownStart[i] == 0) cooldownStart[i] = now;
                // секунды считаются по скорости, с которой убывает кулдаун
                double passed = (now - cooldownStart[i]) / 1000.0;
                String text = left < 0.98f && passed > 0.1
                        ? String.format("%.1f с", passed * left / (1 - left)) : "...";
                ctx.drawItem(items[i], x, cy + 20);
                ctx.drawTextWithShadow(font, text, x + 19, cy + 24, Theme.color());
                x -= 55;
            }
        }

        if (PvpFx.ARMOR_WARN.on() && !lowArmor(mc).isEmpty()) {
            ctx.drawCenteredTextWithShadow(font, "Броня сейчас сломается!", cx, cy - 40, 0xFFFF5555);
            int x = cx - lowArmor(mc).size() * 9;
            for (ItemStack s : lowArmor(mc)) { ctx.drawItem(s, x, cy - 30); x += 18; }
        }

        if (target != null && System.currentTimeMillis() - hitTime < 10000) {
            if (PvpFx.REACH.on())
                ctx.drawTextWithShadow(font, String.format("Дистанция: %.2f", reach), cx + 16, cy - 14, Theme.color());
            if (PvpFx.TOTEMS.on())
                ctx.drawTextWithShadow(font, "Тотемов " + target.getName().getString() + ": "
                        + pops.getOrDefault(target.getUuid(), 0), cx + 16, cy - 26, 0xFFFFD84A);
        }
    }
}
