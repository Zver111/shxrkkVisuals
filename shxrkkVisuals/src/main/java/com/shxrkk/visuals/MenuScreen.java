package com.shxrkk.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"HUD", "Визуалы", "Скины", "No Render", "Руки", "PvP", "Эффекты"};
    private static final int PANEL = 0xF0121218, ROW = 0xFF1E1E28,
            HOVER = 0xFF2A2A38, WHITE = 0xFFFFFFFF, GRAY = 0xFF8A8A99;
    private static int tab;
    private boolean texturesChanged;

    public MenuScreen() { super(Text.literal("shxrkkVisuals")); }

    private int left() { return width / 2 - 160; }
    private int top() { return height / 2 - 116; }

    // Строки текущей вкладки: модули (>= 0) и настройки цвета (< 0)
    private int[] rows() {
        if (tab == 0) return new int[]{0, 1, 2, 3, 4, 5, 6, 10, 12, 13};
        if (tab == 1) return new int[]{7, 8, 9, 11, -7};
        if (tab == 3) return new int[]{100, 101, 102, 103, 104, 105, 106, 107, 108, 109};
        if (tab == 4) return new int[]{200, 201, 202, 203};
        if (tab == 5) return new int[]{20, 300, 14, 15, 16, 17, 18, 19, 500, 501, 502, 503, 504};
        if (tab == 6) return new int[]{400, 401, 402, 403, 404, 405, 406, 407, 408, 409, 410, 411};
        return new int[]{-1, -2, -3, -4, -5, -6, -8};
    }

    private int step() { return tab == 6 ? 16 : tab == 5 ? 15 : 19; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int x = left(), y = top();
        ctx.fill(x, y, x + 320, y + 236, PANEL);
        ctx.fill(x, y, x + 320, y + 2, Theme.color());
        ctx.drawTextWithShadow(textRenderer, "shxrkkVisuals", x + 10, y + 12, Theme.color());

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 36 + i * 18;
            if (i == tab) {
                ctx.fill(x + 6, ty, x + 86, ty + 16, ROW);
                ctx.fill(x + 6, ty, x + 8, ty + 16, Theme.color());
            }
            ctx.drawTextWithShadow(textRenderer, TABS[i], x + 16, ty + 5, i == tab ? WHITE : GRAY);
        }

        ctx.fill(x + 6, y + 190, x + 86, y + 212, HOVER);
        ctx.drawCenteredTextWithShadow(textRenderer, "Двигать HUD", x + 46, y + 197, Theme.color());

        ctx.fill(x + 6, y + 164, x + 86, y + 186, HOVER);
        ctx.drawCenteredTextWithShadow(textRenderer, "Буст FPS", x + 46, y + 171, 0xFF55FF55);

        ctx.fill(x + 6, y + 212, x + 86, y + 232, HOVER);
        ctx.drawCenteredTextWithShadow(textRenderer, Theme.name(), x + 46, y + 218, Theme.color());

        int[] rows = rows();
        for (int i = 0; i < rows.length; i++) {
            int rx = x + 96, ry = y + 36 + i * step();
            boolean hover = mouseX >= rx && mouseX < x + 312 && mouseY >= ry && mouseY < ry + step() - 1;
            ctx.fill(rx, ry, x + 312, ry + step() - 1, hover ? HOVER : ROW);
            int id = rows[i];
            String name, value;
            int color;
            if (id >= 500) {
                PvpFx pvp = PvpFx.values()[id - 500];
                name = pvp.title;
                value = pvp.on() ? "ВКЛ" : "ВЫКЛ";
                color = pvp.on() ? Theme.color() : GRAY;
            } else if (id >= 400) {
                Fx fx = Fx.values()[id - 400];
                name = fx.title;
                value = fx.on() ? "ВКЛ" : "ВЫКЛ";
                color = fx.on() ? Theme.color() : GRAY;
            } else if (id == 300) {
                name = "Свап";
                value = AutoSwap.pairName();
                color = Theme.color();
            } else if (id >= 200) {
                name = HANDS[id - 200];
                value = "" + Config.get("vm" + (id - 200), 0);
                color = Theme.color();
            } else if (id >= 100) {
                NoRender n = NoRender.values()[id - 100];
                name = n.title;
                value = n.on ? "ВКЛ" : "ВЫКЛ";
                color = n.on ? Theme.color() : GRAY;
            } else if (id >= 0) {
                Module m = Module.values()[id];
                name = m.title;
                value = m.enabled ? "ВКЛ" : "ВЫКЛ";
                color = m.enabled ? Theme.color() : GRAY;
            } else {
                int s = -id - 1;
                name = Skins.NAMES[s];
                value = Skins.COLORS[Skins.choice[s]];
                color = Skins.choice[s] > 0 ? Theme.color() : GRAY;
            }
            if (waiting != null && waiting.equals(bindId(id))) {
                value = "жми клавишу...";
                color = 0xFFFFFF55;
            } else if (bindId(id) != null && Config.get(bindId(id), -1) >= 0) {
                name += " [" + net.minecraft.client.util.InputUtil.fromKeyCode(Config.get(bindId(id), -1), 0)
                        .getLocalizedText().getString() + "]";
            }
            ctx.drawTextWithShadow(textRenderer, name, rx + 8, ry + (step() - 9) / 2 + 1, WHITE);
            ctx.drawTextWithShadow(textRenderer, value, x + 304 - textRenderer.getWidth(value), ry + (step() - 9) / 2 + 1, color);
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
        if (mouseX >= x + 6 && mouseX < x + 86 && mouseY >= y + 212 && mouseY < y + 232) {
            Theme.next();
            return true;
        }
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 36 + i * 18;
            if (mouseX >= x + 6 && mouseX < x + 86 && mouseY >= ty && mouseY < ty + 16) {
                tab = i;
                return true;
            }
        }
        int[] rows = rows();
        for (int i = 0; i < rows.length; i++) {
            int ry = y + 36 + i * step();
            if (mouseX < x + 96 || mouseX >= x + 312 || mouseY < ry || mouseY >= ry + step() - 1) continue;
            int id = rows[i];
            if (button == 2) {
                waiting = bindId(id);
                return true;
            }
            if (id >= 500) {
                PvpFx.values()[id - 500].toggle();
            } else if (id >= 400) {
                Fx.values()[id - 400].toggle();
            } else if (id == 300) {
                AutoSwap.nextPair();
            } else if (id >= 200) {
                String key = "vm" + (id - 200);
                Config.set(key, Math.max(-5, Math.min(5, Config.get(key, 0) + (button == 1 ? -1 : 1))));
            } else if (id >= 100) {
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

    private static final String[] HANDS = {"Вбок", "Вверх", "Вперёд", "Размер"};
    private String waiting;

    private String bindId(int id) {
        if (id >= 100 && id < 200) return "N:" + NoRender.values()[id - 100].name();
        return id >= 0 && id < 100 ? "M:" + Module.values()[id].name() : null;
    }

    // Esc или Delete убирают бинд
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waiting == null) return super.keyPressed(keyCode, scanCode, modifiers);
        Config.set(waiting, keyCode == 256 || keyCode == 261 ? -1 : keyCode);
        waiting = null;
        return true;
    }

    @Override
    public void close() {
        super.close();
        if (texturesChanged) Skins.apply();
    }

    @Override
    public boolean shouldPause() { return false; }
}
