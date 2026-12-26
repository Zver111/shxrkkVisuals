package com.shxrkk.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"HUD", "Визуалы", "Скины", "No Render"};
    private static final int ACCENT = 0xFF55FFFF, PANEL = 0xF0121218, ROW = 0xFF1E1E28,
            HOVER = 0xFF2A2A38, WHITE = 0xFFFFFFFF, GRAY = 0xFF8A8A99;
    private static int tab;
    private boolean texturesChanged;

    public MenuScreen() { super(Text.literal("shxrkkVisuals")); }

    private int left() { return width / 2 - 160; }
    private int top() { return height / 2 - 116; }

    // Строки текущей вкладки: модули (>= 0) и настройки цвета (< 0)
    private int[] rows() {
        if (tab == 0) return new int[]{0, 1, 2, 3, 4, 5, 6, 10};
        if (tab == 1) return new int[]{7, 8, 9, 11, -7};
        if (tab == 3) return new int[]{100, 101, 102, 103, 104, 105, 106, 107, 108, 109};
        return new int[]{-1, -2, -3, -4, -5, -6, -8};
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int x = left(), y = top();
        ctx.fill(x, y, x + 320, y + 236, PANEL);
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

        ctx.fill(x + 6, y + 164, x + 86, y + 186, HOVER);
        ctx.drawCenteredTextWithShadow(textRenderer, "Буст FPS", x + 46, y + 171, 0xFF55FF55);

        int[] rows = rows();
        for (int i = 0; i < rows.length; i++) {
            int rx = x + 96, ry = y + 36 + i * 19;
            boolean hover = mouseX >= rx && mouseX < x + 312 && mouseY >= ry && mouseY < ry + 18;
            ctx.fill(rx, ry, x + 312, ry + 18, hover ? HOVER : ROW);
            int id = rows[i];
            String name, value;
            int color;
            if (id >= 100) {
                NoRender n = NoRender.values()[id - 100];
                name = n.title;
                value = n.on ? "ВКЛ" : "ВЫКЛ";
                color = n.on ? ACCENT : GRAY;
            } else if (id >= 0) {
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
            ctx.drawTextWithShadow(textRenderer, name, rx + 8, ry + 5, WHITE);
            ctx.drawTextWithShadow(textRenderer, value, x + 304 - textRenderer.getWidth(value), ry + 5, color);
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
        if (mouseX >= x + 6 && mouseX < x + 86 && mouseY >= y + 164 && mouseY < y + 186) {
            client.options.getEntityShadows().setValue(false);
            client.options.getCloudRenderMode().setValue(net.minecraft.client.option.CloudRenderMode.OFF);
            client.options.getBiomeBlendRadius().setValue(0);
            client.options.write();
            NoRender.PARTICLES.on = true;
            NoRender.save();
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
            int ry = y + 36 + i * 19;
            if (mouseX < x + 96 || mouseX >= x + 312 || mouseY < ry || mouseY >= ry + 18) continue;
            int id = rows[i];
            if (id >= 100) {
                NoRender n = NoRender.values()[id - 100];
                n.on = !n.on;
                NoRender.save();
            } else if (id >= 0) {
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
