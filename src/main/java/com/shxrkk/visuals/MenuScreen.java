package com.shxrkk.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"HUD", "Визуалы", "Скины"};
    private static final int ACCENT = 0xFF55FFFF, PANEL = 0xF0121218, ROW = 0xFF1E1E28,
            HOVER = 0xFF2A2A38, WHITE = 0xFFFFFFFF, GRAY = 0xFF8A8A99;
    private static int tab;
    private boolean texturesChanged;

    public MenuScreen() { super(Text.literal("shxrkkVisuals")); }

    private int left() { return width / 2 - 160; }
    private int top() { return height / 2 - 110; }

    // Строки текущей вкладки: модули (>= 0) и настройки цвета (< 0)
    private int[] rows() {
        if (tab == 0) return new int[]{0, 1, 2, 3, 4, 5, 6, 10};
        if (tab == 1) return new int[]{7, 8, 9, -7};
        return new int[]{-1, -2, -3, -4, -5, -6, -8};
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int x = left(), y = top();
        ctx.fill(x, y, x + 320, y + 220, PANEL);
        ctx.fill(x, y, x + 320, y + 2, ACCENT);
        ctx.drawTextWithShadow(textRenderer, "shxrkkVisuals", x + 10, y + 12, ACCENT);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 36 + i * 24;
            if (i == tab) {
                ctx.fill(x + 6, ty, x + 86, ty + 20, ROW);
                ctx.fill(x + 6, ty, x + 8, ty + 20, ACCENT);
            }
            ctx.drawTextWithShadow(textRenderer, TABS[i], x + 16, ty + 6, i == tab ? WHITE : GRAY);
        }

        ctx.fill(x + 6, y + 190, x + 86, y + 212, HOVER);
        ctx.drawCenteredTextWithShadow(textRenderer, "Двигать HUD", x + 46, y + 197, ACCENT);

        int[] rows = rows();
        for (int i = 0; i < rows.length; i++) {
            int rx = x + 96, ry = y + 36 + i * 22;
            boolean hover = mouseX >= rx && mouseX < x + 312 && mouseY >= ry && mouseY < ry + 20;
            ctx.fill(rx, ry, x + 312, ry + 20, hover ? HOVER : ROW);
            int id = rows[i];
            String name, value;
            int color;
            if (id >= 0) {
                Module m = Module.values()[id];
                name = m.title;
                value = m.enabled ? "ВКЛ" : "ВЫКЛ";
                color = m.enabled ? ACCENT : GRAY;
            } else {
                int s = -id - 1;
                name = Skins.NAMES[s];
                value = Skins.COLORS[Skins.choice[s]];
                color = Skins.choice[s] > 0 ? ACCENT : GRAY;
            }
            ctx.drawTextWithShadow(textRenderer, name, rx + 8, ry + 6, WHITE);
            ctx.drawTextWithShadow(textRenderer, value, x + 304 - textRenderer.getWidth(value), ry + 6, color);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = left(), y = top();
        if (mouseX >= x + 6 && mouseX < x + 86 && mouseY >= y + 190 && mouseY < y + 212) {
            close();
            client.setScreen(new HudEditorScreen());
            return true;
        }
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 36 + i * 24;
            if (mouseX >= x + 6 && mouseX < x + 86 && mouseY >= ty && mouseY < ty + 20) {
                tab = i;
                return true;
            }
        }
        int[] rows = rows();
        for (int i = 0; i < rows.length; i++) {
            int ry = y + 36 + i * 22;
            if (mouseX < x + 96 || mouseX >= x + 312 || mouseY < ry || mouseY >= ry + 20) continue;
            int id = rows[i];
            if (id >= 0) {
                Module m = Module.values()[id];
                m.enabled = !m.enabled;
                Module.save();
            } else {
                int s = -id - 1;
                Skins.choice[s] = (Skins.choice[s] + 1) % Skins.COLORS.length;
                if (s != 6) texturesChanged = true;
                Skins.save();
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        super.close();
        if (texturesChanged) Skins.apply();
    }

    @Override
    public boolean shouldPause() { return false; }
}
