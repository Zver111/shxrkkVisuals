package com.shxrkk.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import java.util.*;

public class Binds {
    private static final Set<String> held = new HashSet<>();

    public static void tick(MinecraftClient mc) {
        for (Module m : Module.values())
            if (pressed(mc, "M:" + m.name())) { m.enabled = !m.enabled; Module.save(); }
        for (NoRender n : NoRender.values())
            if (pressed(mc, "N:" + n.name())) { n.on = !n.on; NoRender.save(); }
        for (Survival s : Survival.values())
            if (pressed(mc, "S:" + s.name())) s.toggle();
        for (ItemBinds b : ItemBinds.values())
            if (pressed(mc, "I:" + b.name())) b.take(mc);
    }

    private static boolean pressed(MinecraftClient mc, String id) {
        int code = Config.get(id, -1);
        if (code < 0 || !InputUtil.isKeyPressed(mc.getWindow().getHandle(), code)) {
            held.remove(id);
            return false;
        }
        return held.add(id) && mc.currentScreen == null;
    }
}
