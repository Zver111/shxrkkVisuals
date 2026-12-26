package com.shxrkk.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import java.util.List;

public enum Extra {
    DEATH("Точка смерти"), SLOTS("Свободные слоты"), LIGHT("Уровень света"),
    NETHER("Коорд. Незера"), ARROWS("Счётчик стрел"), COMBO("Комбо");

    public final String title;
    Extra(String title) { this.title = title; }
    public boolean on() { return Config.get("ex:" + name(), 0) == 1; }
    public void toggle() { Config.set("ex:" + name(), on() ? 0 : 1); }

    private static BlockPos death;
    private static Object deathWorld;
    private static int combo;
    private static long comboTime;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof LivingEntity) {
                long now = System.currentTimeMillis();
                combo = now - comboTime < 3000 ? combo + 1 : 1;
                comboTime = now;
            }
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.world == null) { death = null; combo = 0; return; }
            if (mc.player.hurtTime > 0) combo = 0;
            if (!mc.player.isAlive()) {
                death = mc.player.getBlockPos();
                deathWorld = mc.world.getRegistryKey();
            }
        });
    }

    public static void lines(MinecraftClient mc, List<String> lines) {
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
