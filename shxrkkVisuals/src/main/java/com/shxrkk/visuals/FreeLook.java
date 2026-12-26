package com.shxrkk.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;

public class FreeLook {
    public static boolean active;
    public static float yaw, pitch;
    private static Perspective before;

    public static void tick(MinecraftClient mc, boolean keyDown) {
        boolean want = keyDown && mc.player != null && mc.currentScreen == null;
        if (want == active) return;
        active = want;
        if (want) {
            yaw = mc.player.getYaw();
            pitch = mc.player.getPitch();
            before = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        } else {
            mc.options.setPerspective(before);
        }
    }
}
