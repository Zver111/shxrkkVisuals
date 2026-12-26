package com.shxrkk.visuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

// Одно нажатие = один обмен предмета во второй руке
public class AutoSwap {
    private static final String[] NAMES = {"Тотем/Яблоко", "Тотем/Щит", "Яблоко/Щит", "Тотем/Голова"};
    private static final Item[][] PAIRS = {
            {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE},
            {Items.TOTEM_OF_UNDYING, Items.SHIELD},
            {Items.GOLDEN_APPLE, Items.SHIELD},
            {Items.TOTEM_OF_UNDYING, Items.PLAYER_HEAD}
    };

    private static int index() { return Math.floorMod(Config.get("swap", 0), PAIRS.length); }
    public static String pairName() { return NAMES[index()]; }
    public static void nextPair() { Config.set("swap", (index() + 1) % PAIRS.length); }

    public static void register() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "AutoSwap", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "shxrkkVisuals"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean pressed = false;
            while (key.wasPressed()) pressed = true;
            if (pressed && Module.AUTOSWAP.enabled) swap(mc);
        });
    }

    private static void swap(MinecraftClient mc) {
        if (mc.player == null || mc.interactionManager == null || mc.currentScreen != null
                || mc.player.isSpectator()
                || mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        Item[] pair = PAIRS[index()];
        Item want = mc.player.getOffHandStack().isOf(pair[0]) ? pair[1] : pair[0];
        for (int i = 0; i < 36; i++) {
            if (!mc.player.getInventory().getStack(i).isOf(want)) continue;
            int slot = i < 9 ? i + 36 : i; // хотбар в окне инвентаря это слоты 36-44
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 40,
                    SlotActionType.SWAP, mc.player);
            return;
        }
        mc.player.sendMessage(Text.literal("AutoSwap: нет нужного предмета"), true);
    }
}
