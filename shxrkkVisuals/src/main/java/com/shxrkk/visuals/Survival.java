package com.shxrkk.visuals;

import net.minecraft.block.CropBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import java.util.List;

public enum Survival {
    FULLBRIGHT("FullBright"), SPRINT("Авто-спринт"), FOOD("Сытость"),
    DAYTIME("Время до ночи"), BLOCK("Инфо о блоке"), MOBS("Мобы рядом");

    public final String title;
    Survival(String title) { this.title = title; }
    public boolean on() { return Config.get("sv:" + name(), 0) == 1; }
    public void toggle() { Config.set("sv:" + name(), on() ? 0 : 1); }

    private static boolean sprinting;

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) return;

        // ночное зрение только на клиенте; настоящий эффект от зелья не трогаем
        var vision = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        boolean ours = vision != null && vision.isInfinite() && !vision.shouldShowIcon();
        if (FULLBRIGHT.on() && vision == null)
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION,
                    -1, 0, true, false, false));
        else if (!FULLBRIGHT.on() && ours)
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);

        if (SPRINT.on() && mc.currentScreen == null) {
            mc.options.sprintKey.setPressed(true);
            sprinting = true;
        } else if (sprinting) {
            mc.options.sprintKey.setPressed(false);
            sprinting = false;
        }
    }

    public static void lines(MinecraftClient mc, List<String> lines) {
        var player = mc.player;
        if (FOOD.on()) {
            var hunger = player.getHungerManager();
            lines.add(String.format("Еда: %d/20, насыщение: %.1f",
                    hunger.getFoodLevel(), hunger.getSaturationLevel()));
            if (hunger.getFoodLevel() <= 6) lines.add("! Пора поесть");
        }
        if (DAYTIME.on()) {
            // в сутках 24000 тиков, мобы начинают появляться около 13000
            long time = Math.floorMod(mc.world.getTimeOfDay(), 24000L);
            boolean night = time >= 13000 && time < 23000;
            long left = Math.floorMod((night ? 23000 : 13000) - time, 24000L) / 20;
            lines.add(String.format("%s: %d:%02d", night ? "До утра" : "До ночи", left / 60, left % 60));
        }
        if (BLOCK.on() && mc.crosshairTarget instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            var state = mc.world.getBlockState(hit.getBlockPos());
            String text = state.getBlock().getName().getString();
            if (state.getBlock() instanceof CropBlock crop)
                text += crop.isMature(state) ? " (созрело)" : " (растёт)";
            lines.add(text);
        }
        if (MOBS.on()) {
            int count = 0;
            double creeper = 100;
            for (var entity : mc.world.getEntities()) {
                double far = entity.distanceTo(player);
                if (!(entity instanceof Monster) || far > 16) continue;
                count++;
                if (entity instanceof CreeperEntity) creeper = Math.min(creeper, far);
            }
            if (count > 0) lines.add("Враждебных рядом: " + count);
            if (creeper < 8) lines.add(String.format("! Крипер в %.0f м", creeper));
        }
    }
}
