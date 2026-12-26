package com.shxrkk.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

// Клавиша берёт предмет в руку. Жемчуг и заряд ветра в быстром режиме кидаются сразу.
public enum ItemBinds {
    PEARL("Эндер-жемчуг", Items.ENDER_PEARL), GAPPLE("Золотое яблоко", Items.GOLDEN_APPLE),
    EGAPPLE("Чарка", Items.ENCHANTED_GOLDEN_APPLE), TOTEM("Тотем", Items.TOTEM_OF_UNDYING),
    CHORUS("Хорус", Items.CHORUS_FRUIT), POTION("Взрывное зелье", Items.SPLASH_POTION),
    SHIELD("Щит", Items.SHIELD), BOW("Лук", Items.BOW), CROSSBOW("Арбалет", Items.CROSSBOW),
    TRIDENT("Трезубец", Items.TRIDENT), WIND("Заряд ветра", Items.WIND_CHARGE),
    FIREWORK("Фейерверк", Items.FIREWORK_ROCKET);

    public final String title;
    private final Item item;
    ItemBinds(String title, Item item) { this.title = title; this.item = item; }

    private static int previous = -1;

    public static boolean quick() { return Config.get("quick", 1) == 1; }

    // взять, кинуть и вернуть то, что было в руке
    private void throwAndReturn(MinecraftClient mc) {
        if (mc.currentScreen != null) return;
        var inv = mc.player.getInventory();
        int slot = -1;
        for (int i = 0; i < 36 && slot < 0; i++)
            if (inv.getStack(i).isOf(item)) slot = i;
        if (slot < 0) {
            mc.player.sendMessage(Text.literal("Нет предмета: " + title), true);
            return;
        }
        if (mc.player.getItemCooldownManager().isCoolingDown(inv.getStack(slot))) return;
        int held = inv.selectedSlot;
        int sync = mc.player.playerScreenHandler.syncId;
        if (slot < 9) inv.selectedSlot = slot;
        else mc.interactionManager.clickSlot(sync, slot, held, SlotActionType.SWAP, mc.player);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.player.swingHand(Hand.MAIN_HAND);
        if (slot < 9) inv.selectedSlot = held;
        else mc.interactionManager.clickSlot(sync, slot, held, SlotActionType.SWAP, mc.player);
    }

    public void take(MinecraftClient mc) {
        if (mc.player == null || mc.interactionManager == null || mc.player.isSpectator()
                || mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        var inv = mc.player.getInventory();
        if ((this == PEARL || this == WIND) && quick()) {
            throwAndReturn(mc);
            return;
        }
        if (inv.getStack(inv.selectedSlot).isOf(item)) {
            if (previous >= 0) inv.selectedSlot = previous;
            previous = -1;
            return;
        }
        for (int i = 0; i < 9; i++) {
            if (!inv.getStack(i).isOf(item)) continue;
            previous = inv.selectedSlot;
            inv.selectedSlot = i;
            return;
        }
        for (int i = 9; i < 36; i++) {
            if (!inv.getStack(i).isOf(item)) continue;
            // из рюкзака: меняем местами с тем, что сейчас в руке
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, inv.selectedSlot,
                    SlotActionType.SWAP, mc.player);
            previous = -1;
            return;
        }
        mc.player.sendMessage(Text.literal("Нет предмета: " + title), true);
    }
}
