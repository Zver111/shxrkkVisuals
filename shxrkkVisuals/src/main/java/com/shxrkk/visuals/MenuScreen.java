package com.shxrkk.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import java.util.*;
import java.util.function.IntConsumer;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"HUD", "Визуалы", "Эффекты", "PvP", "Скины", "No Render", "Руки", "Предметы"};
    private static final int PANEL = 0xF0121218, ROW = 0xFF1E1E28, SUB = 0xFF17171F,
            HOVER = 0xFF2A2A38, WHITE = 0xFFFFFFFF, GRAY = 0xFF8A8A99, VISIBLE = 9;
    private static int tab, scroll;
    private static String open;
    private boolean texturesChanged;
    private String waiting;
    private String sliding;
    private int slidingX;

    private record Row(String name, String value, boolean active, boolean sub, String bind, IntConsumer click) {}

    public MenuScreen() { super(Text.literal("shxrkkVisuals")); }

    private int left() { return width / 2 - 160; }
    private int top() { return height / 2 - 116; }

    // переключатель, а под ним его настройки, если открыты
    private void toggle(List<Row> rows, String key, String title, boolean on, String bind, Runnable flip) {
        List<Opt.Def> defs = Opt.defs(key);
        String mark = defs.isEmpty() ? "" : key.equals(open) ? " ▾" : " ▸";
        rows.add(new Row(title + mark, on ? "ВКЛ" : "ВЫКЛ", on, false, bind, button -> {
            if (button != 1) flip.run();
            else if (!defs.isEmpty()) open = key.equals(open) ? null : key;
        }));
        if (key.equals(open))
            for (Opt.Def d : defs)
                rows.add(new Row(d.label(), Opt.text(key, d), true, true, null,
                        button -> Opt.change(key, d, button == 1 ? -1 : 1)));
    }

    private void modules(List<Row> rows, int... ids) {
        for (int id : ids) {
            Module m = Module.values()[id];
            toggle(rows, "M:" + m.name(), m.title, m.enabled, "M:" + m.name(), () -> {
                m.enabled = !m.enabled;
                Module.save();
            });
        }
    }

    private void skin(List<Row> rows, int s) {
        rows.add(new Row(Skins.NAMES[s], Skins.choice[s] == 0 && Theme.sync() ? "тема" : Skins.COLORS[Skins.choice[s]], Skins.choice[s] > 0 || Theme.sync(), false, null, button -> {
            int n = Skins.COLORS.length;
            Skins.choice[s] = (Skins.choice[s] + (button == 1 ? n - 1 : 1)) % n;
            if (s != 6) texturesChanged = true;
            Skins.save();
        }));
    }

    private void flag(List<Row> rows, String title, String key, boolean on) {
        rows.add(new Row(title, on ? "ВКЛ" : "ВЫКЛ", on, false, null, button -> {
            Config.set(key, on ? 0 : 1);
            texturesChanged = true;
        }));
    }

    private List<Row> rows() {
        List<Row> rows = new ArrayList<>();
        switch (tab) {
            case 0 -> {
                rows.add(new Row("— Выживание —", "", false, false, null, button -> {}));
                for (Survival s : Survival.values())
                    toggle(rows, "S:" + s.name(), s.title, s.on(), "S:" + s.name(), s::toggle);
                rows.add(new Row("— HUD —", "", false, false, null, button -> {}));
                modules(rows, 0, 1, 2, 3, 4, 5, 6, 10, 12, 13);
                for (Extra e : Extra.values()) toggle(rows, "X:" + e.name(), e.title, e.on(), null, e::toggle);
            }
            case 1 -> {
                flag(rows, "Всё в цвет темы", "sync", Theme.sync());
                flag(rows, "Тотем в цвет темы", "synctotem", Theme.syncTotem());
                modules(rows, 7, 8, 9, 11);
                skin(rows, 6);
            }
            case 2 -> {
                for (Fx f : Fx.values()) toggle(rows, "F:" + f.name(), f.title, f.on(), null, f::toggle);
            }
            case 3 -> {
                modules(rows, 20);
                rows.add(new Row("Свап", AutoSwap.pairName(), true, false, null, button -> AutoSwap.nextPair()));
                modules(rows, 14, 15, 16, 17, 18, 19);
                for (PvpFx p : PvpFx.values()) toggle(rows, "P:" + p.name(), p.title, p.on(), null, p::toggle);
                rows.add(new Row("— Бинды на предметы —", "", false, false, null, button -> {}));
                rows.add(new Row("Быстрый бросок", ItemBinds.quick() ? "ВКЛ" : "ВЫКЛ", ItemBinds.quick(),
                        false, null, button -> Config.set("quick", ItemBinds.quick() ? 0 : 1)));
                for (ItemBinds b : ItemBinds.values()) {
                    String key = "I:" + b.name();
                    boolean bound = Config.get(key, -1) >= 0;
                    rows.add(new Row(b.title, bound ? "изменить" : "назначить", bound, false, key,
                            button -> waiting = key));
                }
            }
            case 4 -> {
                for (int s : new int[]{0, 1, 2, 3, 4, 5, 7}) skin(rows, s);
            }
            case 5 -> {
                for (NoRender n : NoRender.values())
                    toggle(rows, "N:" + n.name(), n.title, n.on, "N:" + n.name(), () -> {
                        n.on = !n.on;
                        NoRender.save();
                    });
            }
            case 7 -> {
                rows.add(new Row("— Тотемы —", "", false, false, null, button -> {}));
                for (int i = 0; i < Totems.NAMES.length; i++) {
                    int id = i;
                    boolean on = Totems.selected() == i;
                    rows.add(new Row(Totems.NAMES[i], on ? "✔ выбрано" : "выбрать", on, false, null, button -> {
                        Config.set("totem", id);
                        texturesChanged = true;
                    }));
                }
                rows.add(new Row("— Мечи —", "", false, false, null, button -> {}));
                for (int i = 0; i < Models.NAMES.length; i++) {
                    int id = i;
                    boolean on = Models.selected() == i;
                    rows.add(new Row(Models.NAMES[i], on ? "✔ выбрано" : "выбрать", on, false, null, button -> {
                        Config.set("model", id);
                        texturesChanged = true;
                    }));
                }
            }
            default -> {
                String[] axes = {"X", "Y", "Z", "Размер"};
                for (String hand : new String[]{"M", "O"}) {
                    rows.add(new Row(hand.equals("M") ? "— Основная рука —" : "— Вторая рука —",
                            "сброс", false, false, null, button -> {
                        for (int i = 0; i < 4; i++) Config.set("vm" + hand + i, 0);
                    }));
                    for (int i = 0; i < axes.length; i++) {
                        String key = "vm" + hand + i;
                        rows.add(new Row(axes[i], "" + Config.get(key, 0), true, true, key, button -> {}));
                    }
                }
            }
        }
        return rows;
    }

    private boolean over(double mx, double my, int x1, int y1, int x2, int y2) {
        return mx >= left() + x1 && mx < left() + x2 && my >= top() + y1 && my < top() + y2;
    }

    private void button(DrawContext ctx, int by, String text, int color) {
        ctx.fill(left() + 6, top() + by, left() + 86, top() + by + 20, HOVER);
        ctx.drawCenteredTextWithShadow(textRenderer, text, left() + 46, top() + by + 6, color);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int x = left(), y = top();
        ctx.fill(x, y, x + 320, y + 236, PANEL);
        ctx.fill(x, y, x + 320, y + 2, Theme.color());
        ctx.drawTextWithShadow(textRenderer, "shxrkkVisuals", x + 10, y + 12, Theme.color());
        ctx.drawTextWithShadow(textRenderer, "ПКМ: настройки, колесо: бинд", x + 96, y + 12, GRAY);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 30 + i * 16;
            if (i == tab) {
                ctx.fill(x + 6, ty, x + 86, ty + 14, ROW);
                ctx.fill(x + 6, ty, x + 8, ty + 14, Theme.color());
            }
            ctx.drawTextWithShadow(textRenderer, TABS[i], x + 16, ty + 3, i == tab ? WHITE : GRAY);
        }
        button(ctx, 162, "Буст FPS", 0xFF55FF55);
        button(ctx, 186, "Двигать HUD", Theme.color());
        button(ctx, 210, Theme.name(), Theme.color());

        List<Row> rows = rows();
        scroll = Math.max(0, Math.min(scroll, rows.size() - VISIBLE));
        for (int i = 0; i < VISIBLE && scroll + i < rows.size(); i++) {
            Row row = rows.get(scroll + i);
            int rx = x + (row.sub() ? 108 : 96), ry = y + 30 + i * 22;
            boolean hover = over(mouseX, mouseY, 96, 30 + i * 22, 308, 50 + i * 22);
            ctx.fill(rx, ry, x + 308, ry + 20, hover ? HOVER : row.sub() ? SUB : ROW);
            String name = row.name(), value = row.value();
            int color = row.active() ? Theme.color() : GRAY;
            if (row.bind() != null && row.bind().equals(waiting)) {
                value = "жми клавишу...";
                color = 0xFFFFFF55;
            } else if (row.bind() != null && Config.get(row.bind(), -1) >= 0) {
                name += " [" + InputUtil.fromKeyCode(Config.get(row.bind(), -1), 0).getLocalizedText().getString() + "]";
            }
            if (row.bind() != null && row.bind().startsWith("vm")) {
                // ползунок: значения от -20 до 20
                int knob = x + 160 + (Config.get(row.bind(), 0) + 20) * 3;
                ctx.fill(x + 160, ry + 9, x + 281, ry + 11, GRAY);
                ctx.fill(knob - 2, ry + 4, knob + 3, ry + 16, Theme.color());
            }
            ctx.drawTextWithShadow(textRenderer, name, rx + 8, ry + 6, WHITE);
            ctx.drawTextWithShadow(textRenderer, value, x + 300 - textRenderer.getWidth(value), ry + 6, color);
        }
        if (rows.size() > VISIBLE) {   // полоса прокрутки
            int size = 196 * VISIBLE / rows.size();
            int pos = (196 - size) * scroll / (rows.size() - VISIBLE);
            ctx.fill(x + 312, y + 30 + pos, x + 315, y + 30 + pos + size, Theme.color());
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < TABS.length; i++)
            if (over(mx, my, 6, 30 + i * 16, 86, 44 + i * 16)) {
                tab = i;
                scroll = 0;
                open = null;
                return true;
            }
        if (over(mx, my, 6, 162, 86, 182)) {
            client.options.getEntityShadows().setValue(false);
            client.options.getCloudRenderMode().setValue(net.minecraft.client.option.CloudRenderMode.OFF);
            client.options.getBiomeBlendRadius().setValue(0);
            client.options.write();
            NoRender.PARTICLES.on = true;
            NoRender.save();
            return true;
        }
        if (over(mx, my, 6, 186, 86, 206)) {
            close();
            client.setScreen(new HudEditorScreen());
            return true;
        }
        if (over(mx, my, 6, 210, 86, 230)) {
            Theme.next(button == 1 ? -1 : 1);
            texturesChanged = true;
            return true;
        }
        List<Row> rows = rows();
        for (int i = 0; i < VISIBLE && scroll + i < rows.size(); i++) {
            if (!over(mx, my, 96, 30 + i * 22, 308, 50 + i * 22)) continue;
            Row row = rows.get(scroll + i);
            if (row.bind() != null && row.bind().startsWith("vm")) {
                sliding = row.bind();
                slidingX = left() + 160;
                slide(mx);
            } else if (button == 2) waiting = row.bind();
            else row.click().accept(button);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void slide(double mx) {
        int value = (int) Math.round((mx - slidingX) / 3.0) - 20;
        value = Math.max(-20, Math.min(20, value));
        if (value != Config.get(sliding, 0)) Config.set(sliding, value);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (sliding == null) return false;
        slide(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        sliding = null;
        return super.mouseReleased(mx, my, button);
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
