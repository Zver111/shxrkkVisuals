package com.shxrkk.visuals;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;

// Акула и подпись в главном меню
public class TitleArt {
    // B - спина, W - брюхо, E - глаз, T - зубы
    private static final String[] SHARK = {
            "...........BB...........",
            "..........BBB...........",
            "B........BBBB...........",
            "BB.....BBBBBBBBBBB......",
            ".BB..BBBBBBBBBBBBBBBB...",
            "..BBBBBBBBBBBBBBBBEBBBB.",
            "..BBBBBBBBBBBBBBBBBBBBBB",
            ".BB..BWWWWWWWWWWWTWTWT..",
            "BB.....WWWWWWWWWWWWWW...",
            "B.........BBB...........",
            "..........BB............"
    };

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof TitleScreen)
                ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> draw(ctx));
        });
    }

    private static void draw(DrawContext ctx) {
        var font = MinecraftClient.getInstance().textRenderer;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int side = w / 2 - 110;                 // свободное место слева от кнопок
        if (side < 60) return;
        int size = Math.max(2, Math.min(5, side / 28));
        int x = (side - 24 * size) / 2 + 4;
        int y = h / 2 - 6 * size + (int) (Math.sin(System.currentTimeMillis() / 400.0) * 3);

        for (int row = 0; row < SHARK.length; row++) {
            for (int col = 0; col < SHARK[row].length(); col++) {
                int color = switch (SHARK[row].charAt(col)) {
                    case 'B' -> Theme.color();
                    case 'W', 'T' -> 0xFFEAF6FF;
                    case 'E' -> 0xFF10141A;
                    default -> 0;
                };
                if (color != 0)
                    ctx.fill(x + col * size, y + row * size, x + (col + 1) * size, y + (row + 1) * size, color);
            }
        }
        int center = x + 12 * size;
        ctx.drawCenteredTextWithShadow(font, "Shxrkk Visuals", center, y + 12 * size, Theme.color());
        ctx.drawCenteredTextWithShadow(font, "made by alksasj123", center, y + 12 * size + 12, 0xFFAAAAAA);
    }
}
