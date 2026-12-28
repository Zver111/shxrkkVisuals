package com.shxrkk.visuals;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;

// Подводное главное меню с акулами
public class TitleArt {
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
                ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                    logo(ctx);
                    buttons(ctx, s);
                });
        });
    }

    // рисуется вместо панорамы, позади кнопок
    public static void background(DrawContext ctx) {
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        double time = System.currentTimeMillis() % 1_000_000 / 1000.0;
        ctx.fillGradient(0, 0, w, h, 0xFF0B3A63, 0xFF01040A);
        for (int i = 0; i < 6; i++) {          // лучи света
            double top = w * (i + 0.5) / 6 + Math.sin(time * 0.4 + i) * 20;
            for (int y = 0; y < h * 3 / 4; y += 4) {
                int x = (int) (top + y * 0.35);
                int alpha = (int) (26 * (1 - y / (h * 0.75)));
                ctx.fill(x, y, x + 10 + y / 12, y + 4, alpha << 24 | 0x9FE8FF);
            }
        }
        shark(ctx, (time * 14) % (w + 200) - 100, h * 0.18, 2, 0x70);
        shark(ctx, (time * 24 + 300) % (w + 300) - 150, h * 0.72, 3, 0xA0);
        shark(ctx, (time * 9 + 600) % (w + 160) - 80, h * 0.48, 1, 0x50);
        for (int i = 0; i < 45; i++) {         // пузыри
            double speed = 12 + i % 7 * 5;
            int y = h - (int) ((time * speed + i * 97) % (h + 10));
            int x = (int) ((i * 137) % w + Math.sin(time + i) * 6);
            int size = 1 + i % 3;
            ctx.fill(x, y, x + size, y + size, 0x66CFF4FF);
        }
        for (int i = 0; i < w / 14; i++) {     // водоросли
            int tall = 18 + i * 29 % 40;
            for (int j = 0; j < tall; j += 3) {
                int x = i * 14 + (int) (Math.sin(time * 1.3 + i + j * 0.09) * j / 8);
                ctx.fill(x, h - j - 3, x + 3, h - j, 0xCC0D4F3C);
            }
        }
        ctx.fillGradient(0, h - 30, w, h, 0x00000000, 0xDD000000);
    }

    // экран загрузки игры и ресурсов: только фигуры, шрифт тут ещё может быть не готов
    public static void loading(DrawContext ctx, float progress, float done) {
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        if (done >= 1f) {   // плавно исчезаем
            int alpha = (int) (255 * Math.max(0f, 2f - done));
            if (alpha > 0) ctx.fill(0, 0, w, h, alpha << 24 | 0x041226);
            return;
        }
        background(ctx);
        shark(ctx, w / 2.0 - 60, h / 2.0 - 50, 5, 0xFF);
        int left = w / 2 - 100, y = h / 2 + 30;
        ctx.fill(left - 1, y - 1, left + 201, y + 7, 0xFF9FE8FF);
        ctx.fill(left, y, left + 200, y + 6, 0xFF041226);
        ctx.fill(left, y, left + (int) (200 * Math.min(1f, progress)), y + 6, Theme.color());
    }

    private static void shark(DrawContext ctx, double sx, double sy, int size, int alpha) {
        double time = System.currentTimeMillis() % 1_000_000 / 1000.0;
        for (int row = 0; row < SHARK.length; row++) {
            for (int col = 0; col < SHARK[row].length(); col++) {
                int color = switch (SHARK[row].charAt(col)) {
                    case 'B' -> Theme.color() & 0xFFFFFF;
                    case 'W', 'T' -> 0xEAF6FF;
                    case 'E' -> 0x10141A;
                    default -> -1;
                };
                if (color < 0) continue;
                int x = (int) sx + col * size;       // хвост качается сильнее головы
                int y = (int) (sy + row * size + Math.sin(time * 5 + col * 0.25) * size * (24 - col) / 16.0);
                ctx.fill(x, y, x + size, y + size, alpha << 24 | color);
            }
        }
    }

    // стеклянные кнопки поверх ванильных
    private static void buttons(DrawContext ctx, net.minecraft.client.gui.screen.Screen screen) {
        var font = MinecraftClient.getInstance().textRenderer;
        for (var b : net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen)) {
            if (!b.visible) continue;
            int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
            boolean hover = b.isHovered();
            if (w < 50) {   // маленькие кнопки с значками: только рамка
                ctx.drawBorder(x - 1, y - 1, w + 2, h + 2, hover ? Theme.color() : 0x80FFFFFF);
                continue;
            }
            Ui.glass(ctx, x, y, w, h, hover ? 0xF5262638 : 0xF0121219);
            if (hover) {
                ctx.fill(x + 8, y + h - 2, x + w - 8, y + h - 1, Theme.color());
                ctx.fill(x + 4, y + 6, x + 6, y + h - 6, Theme.color());
            }
            ctx.drawCenteredTextWithShadow(font, b.getMessage(), x + w / 2, y + (h - 8) / 2,
                    hover ? 0xFFFFFFFF : 0xFFC8C8D8);
        }
    }

    private static void logo(DrawContext ctx) {
        var font = MinecraftClient.getInstance().textRenderer;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int side = w / 2 - 110;                 // свободное место слева от кнопок
        if (side < 60) return;
        float scale = Math.min(3f, (side - 8) / (float) font.getWidth("SHXRKK"));
        int y = h / 2 - 30;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(side / 2f + 4, y, 0);
        ctx.getMatrices().scale(scale, scale, 1);
        ctx.drawCenteredTextWithShadow(font, "SHXRKK", 0, 0, Theme.color());
        ctx.drawCenteredTextWithShadow(font, "VISUALS", 0, 11, 0xFFFFFFFF);
        ctx.getMatrices().pop();
        int line = y + (int) (23 * scale);
        ctx.fill(side / 2 - 30, line, side / 2 + 38, line + 1, Theme.color());
        ctx.drawCenteredTextWithShadow(font, "made by alkasj123", side / 2 + 4, line + 6, 0xFFAAC4D8);
    }
}
