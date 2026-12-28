package com.shxrkk.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.*;
import java.util.function.IntConsumer;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"Галерея", "Тема", "HUD", "Выживание", "PvP",
            "Визуалы", "Эффекты", "Скины", "No Render", "Руки"};
    private static final int GALLERY = 0, THEME = 1, HUD = 2, SURVIVAL = 3, PVP = 4,
            VISUALS = 5, FX = 6, SKINS = 7, NORENDER = 8, HANDS = 9;
    private static final String[] GROUPS = {"Мечи", "Булавы", "Тотемы", "Броня"};
    private static final int PANEL = 0xF2131318, SIDE = 0xFF18181F, CARD = 0xFF1C1C24,
            HOVER = 0xFF262632, WHITE = 0xFFFFFFFF, GRAY = 0xFF8C92A8, TOP = 46;

    private enum Kind { HEADER, TOGGLE, VALUE, SLIDER, TILE }

    private record Entry(Kind kind, String title, String value, boolean on, String bind,
                         IntConsumer click, String icon, ItemStack stack, int color) {}

    private record Box(Entry e, int x, int y, int w, int h) {}

    private static int tab, group;
    private static String open;
    private final Map<String, Float> knobs = new HashMap<>();
    private final long opened = System.currentTimeMillis();
    private String query = "";
    private String waiting, sliding;
    private int slidingX, contentHeight;
    private float scroll, shown;
    private boolean texturesChanged, swallowChar;

    public MenuScreen() { super(Text.literal("shxrkkVisuals")); }

    // ---------- размеры ----------
    private int pw() { return Math.min(440, width - 12); }
    private int ph() { return Math.min(264, height - 12); }
    private int left() { return (width - pw()) / 2; }
    private int top() {
        float t = Math.min(1f, (System.currentTimeMillis() - opened) / 180f);
        return (height - ph()) / 2 + (int) ((1 - t) * (1 - t) * 16); // мягкое появление
    }
    private int tabStep() { return Math.max(12, Math.min(18, (ph() - 72) / TABS.length)); }

    // ---------- содержимое ----------
    private static Entry header(String title) {
        return new Entry(Kind.HEADER, title, "", false, null, button -> {}, null, null, 0);
    }

    private static Entry value(String title, String value, boolean on, String bind, IntConsumer click) {
        return new Entry(Kind.VALUE, title, value, on, bind, click, null, null, 0);
    }

    private void toggle(List<Entry> list, String key, String title, boolean on, String bind, Runnable flip) {
        List<Opt.Def> defs = Opt.defs(key);
        String mark = defs.isEmpty() ? "" : key.equals(open) ? " ▾" : " ▸";
        list.add(new Entry(Kind.TOGGLE, title + mark, "", on, bind, button -> {
            if (button != 1) flip.run();
            else if (!defs.isEmpty()) open = key.equals(open) ? null : key;
        }, null, null, 0));
        if (key.equals(open))
            for (Opt.Def d : defs)
                list.add(value("· " + d.label(), Opt.text(key, d), true, null,
                        button -> Opt.change(key, d, button == 1 ? -1 : 1)));
    }

    private void modules(List<Entry> list, int... ids) {
        for (int id : ids) {
            Module m = Module.values()[id];
            toggle(list, "M:" + m.name(), m.title, m.enabled, "M:" + m.name(), () -> {
                m.enabled = !m.enabled;
                Module.save();
            });
        }
    }

    private void flag(List<Entry> list, String title, String key, boolean on) {
        toggle(list, "C:" + key, title, on, null, () -> {
            Config.set(key, on ? 0 : 1);
            texturesChanged = true;
        });
    }

    private void skin(List<Entry> list, int s) {
        boolean themed = Skins.choice[s] == 0 && Theme.sync();
        list.add(value(Skins.NAMES[s], themed ? "тема" : Skins.COLORS[Skins.choice[s]],
                Skins.choice[s] > 0 || themed, null, button -> {
            int n = Skins.COLORS.length;
            Skins.choice[s] = (Skins.choice[s] + (button == 1 ? n - 1 : 1)) % n;
            if (s != 6) texturesChanged = true;
            Skins.save();
        }));
    }

    private void tiles(List<Entry> list, String key, String[] names, int selected, String prefix, ItemStack plain) {
        for (int i = 0; i < names.length; i++) {
            int id = i;
            String icon = i == 0 || prefix.equals("pvp") ? null : prefix.equals("sword") ? Models.file(i) : prefix + i;
            list.add(new Entry(Kind.TILE, names[i], "", i == selected, null, button -> {
                Config.set(key, id);
                // обычный набор и PvP-скин на одном предмете не смешиваются
                if (id > 0 && key.equals("model")) Config.set("pvpSword", 0);
                if (id > 0 && key.equals("mace")) Config.set("pvpMace", 0);
                if (id > 0 && key.equals("armorset")) Config.set("pvpArmor", 0);
                if (id > 0 && key.equals("pvpSword")) Config.set("model", 0);
                if (id > 0 && key.equals("pvpMace")) Config.set("mace", 0);
                if (id > 0 && key.equals("pvpArmor")) Config.set("armorset", 0);
                texturesChanged = true;
            }, icon, i == 0 || prefix.equals("pvp") ? plain : null, 0));
        }
    }

    private List<Entry> entries(int category) {
        List<Entry> list = new ArrayList<>();
        switch (category) {
            case GALLERY -> {
                if (group == 0) tiles(list, "model", Models.NAMES, Models.selected(), "sword",
                        new ItemStack(Items.DIAMOND_SWORD));
                else if (group == 1) tiles(list, "mace", Sets.MACES, Sets.mace(), "mace", new ItemStack(Items.MACE));
                else if (group == 2) tiles(list, "totem", Totems.NAMES, Totems.selected(), "totem",
                        new ItemStack(Items.TOTEM_OF_UNDYING));
                else tiles(list, "armorset", Sets.ARMOR, Sets.armor(), "armor",
                        new ItemStack(Items.DIAMOND_CHESTPLATE));
                if (group != 2) {
                    String key = group == 0 ? "pvpSword" : group == 1 ? "pvpMace" : "pvpArmor";
                    ItemStack item = new ItemStack(group == 0 ? Items.NETHERITE_SWORD
                            : group == 1 ? Items.MACE : Items.NETHERITE_CHESTPLATE);
                    list.add(header("PvP скины"));
                    tiles(list, key, PvpSkins.NAMES, Config.get(key, 0), "pvp", item);
                }
            }
            case THEME -> {
                flag(list, "Всё в цвет темы", "sync", Theme.sync());
                flag(list, "Тотем в цвет темы", "synctotem", Theme.syncTotem());
                list.add(header("Цвет"));
                for (int i = 0; i < Theme.NAMES.length; i++) {
                    int id = i;
                    list.add(new Entry(Kind.TILE, Theme.NAMES[i], "", Theme.index() == i, null, button -> {
                        Theme.set(id);
                        texturesChanged = true;
                    }, null, null, Theme.swatch(i)));
                }
            }
            case HUD -> {
                modules(list, 0, 1, 2, 3, 4, 5, 6, 10, 12, 13);
                list.add(header("Дополнительно"));
                for (Extra e : Extra.values()) toggle(list, "X:" + e.name(), e.title, e.on(), null, e::toggle);
                list.add(header("Профили (клавиша K)"));
                for (int i = 0; i < Plus.PROFILES.length; i++) {
                    int id = i;
                    list.add(value(Plus.PROFILES[i], Plus.profile() == i ? "✔" : "выбрать", Plus.profile() == i,
                            null, button -> Plus.load(id)));
                }
                list.add(value("Сохранить в текущий", "»", true, null, button -> Plus.save()));
                list.add(header("Новый пак (J — фоторежим)"));
                for (More x : More.values()) toggle(list, "Q:" + x.name(), x.title, x.on(), null, x::toggle);
                list.add(header("Liquid Glass"));
                for (Glass g : Glass.values()) toggle(list, "G:" + g.name(), g.title, g.on(), null, g::toggle);
                list.add(header("Новое"));
                toggle(list, "W:notify", "Уведомления", Plus.notifications(), null, () -> Plus.flip("notify", Plus.notifications()));
                toggle(list, "W:hotbar", "Красивый хотбар", Plus.hotbar(), null, () -> Plus.flip("hotbar", Plus.hotbar()));
                toggle(list, "W:cape", "Плащ Shxrkk", Plus.cape(), null, () -> Plus.flip("cape", Plus.cape()));
                String[][] sounds = {{"menu", "Звук меню"}, {"hit", "Звук удара"}, {"kill", "Звук убийства"}};
                for (String[] s : sounds)
                    list.add(value(s[1], Plus.sound(s[0]), !Plus.sound(s[0]).equals("выкл"), null,
                            button -> Plus.cycleSound(s[0], button == 1 ? -1 : 1)));
            }
            case SURVIVAL -> {
                for (Survival s : Survival.values())
                    toggle(list, "S:" + s.name(), s.title, s.on(), "S:" + s.name(), s::toggle);
            }
            case PVP -> {
                modules(list, 20);
                list.add(value("Свап", AutoSwap.pairName(), true, null, button -> AutoSwap.nextPair()));
                modules(list, 14, 15, 16, 17, 18, 19);
                for (PvpFx p : PvpFx.values()) toggle(list, "P:" + p.name(), p.title, p.on(), null, p::toggle);
                list.add(header("Дуэль"));
                for (Duel d : Duel.values()) toggle(list, "D:" + d.name(), d.title, d.on(), null, d::toggle);
                list.add(header("Бинды на предметы"));
                toggle(list, "C:quick", "Быстрый бросок", ItemBinds.quick(), null,
                        () -> Config.set("quick", ItemBinds.quick() ? 0 : 1));
                for (ItemBinds b : ItemBinds.values()) {
                    String key = "I:" + b.name();
                    boolean bound = Config.get(key, -1) >= 0;
                    list.add(value(b.title, bound ? "" : "назначить", bound, key, button -> waiting = key));
                }
            }
            case VISUALS -> {
                modules(list, 7, 8, 9, 11);
                skin(list, 6);
            }
            case FX -> {
                for (Fx f : Fx.values()) toggle(list, "F:" + f.name(), f.title, f.on(), null, f::toggle);
            }
            case SKINS -> {
                for (int s : new int[]{0, 1, 2, 3, 4, 5, 6, 7}) skin(list, s);
            }
            case NORENDER -> {
                for (NoRender n : NoRender.values())
                    toggle(list, "N:" + n.name(), n.title, n.on, "N:" + n.name(), () -> {
                        n.on = !n.on;
                        NoRender.save();
                    });
            }
            default -> {
                String[] axes = {"X", "Y", "Z", "Размер"};
                for (String hand : new String[]{"M", "O"}) {
                    list.add(header(hand.equals("M") ? "Основная рука" : "Вторая рука"));
                    for (int i = 0; i < axes.length; i++)
                        list.add(new Entry(Kind.SLIDER, axes[i], "", true, "vm" + hand + i, button -> {},
                                null, null, 0));
                    list.add(value("Сбросить руку", "сброс", false, null, button -> {
                        for (int i = 0; i < 4; i++) Config.set("vm" + hand + i, 0);
                    }));
                }
            }
        }
        return list;
    }

    // при поиске показываем совпадения из всех разделов со списками
    private List<Entry> visible() {
        if (query.isEmpty()) return entries(tab);
        List<Entry> found = new ArrayList<>();
        for (int c : new int[]{HUD, SURVIVAL, PVP, VISUALS, FX, NORENDER})
            for (Entry e : entries(c))
                if (e.kind() != Kind.HEADER && e.title().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
                    found.add(e);
        return found;
    }

    // ---------- раскладка ----------
    private int viewTop() { return top() + TOP + (tab == GALLERY && query.isEmpty() ? 18 : 0); }
    private int viewBottom() { return top() + ph() - 18; }

    private List<Box> layout() {
        int x0 = left() + 104, w = pw() - 112;
        int x = 0, y = 0, rowHeight = 0;
        List<Box> boxes = new ArrayList<>();
        for (Entry e : visible()) {
            int cols = Math.max(1, w / 62);
            int bw = switch (e.kind()) {
                case HEADER, SLIDER -> w;
                case TILE -> (w - (cols - 1) * 4) / cols;
                default -> (w - 4) / 2;
            };
            int bh = e.kind() == Kind.TILE ? 58 : e.kind() == Kind.HEADER ? 14 : 22;
            if (x + bw > w) {
                x = 0;
                y += rowHeight + 4;
                rowHeight = 0;
            }
            boxes.add(new Box(e, x0 + x, y, bw, bh));
            x += bw + 4;
            rowHeight = Math.max(rowHeight, bh);
        }
        contentHeight = y + rowHeight;
        int offset = viewTop() - Math.round(shown);
        boxes.replaceAll(b -> new Box(b.e(), b.x(), b.y() + offset, b.w(), b.h()));
        return boxes;
    }

    // ---------- рисование ----------
    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void round(DrawContext ctx, int x, int y, int w, int h, int color) {
        Ui.glass(ctx, x, y, w, h, color);
    }

    private static int alpha(int color, int a) { return a << 24 | color & 0xFFFFFF; }

    private String fit(String text, int max) {
        if (textRenderer.getWidth(text) <= max) return text;
        return textRenderer.trimToWidth(text, max - textRenderer.getWidth("..")) + "..";
    }

    private void text(DrawContext ctx, String text, int x, int y, int color) {
        ctx.drawTextWithShadow(textRenderer, text, x, y, color);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int x = left(), y = top(), w = pw(), h = ph(), accent = Theme.color();

        round(ctx, x, y, w, h, PANEL);
        Ui.shine(ctx, x, y, w, h, mouseX, mouseY);
        round(ctx, x + 2, y + 2, 96, h - 4, SIDE);
        ctx.fillGradient(x + 2, y + 2, x + 98, y + 30, alpha(accent, 80), alpha(accent, 0));
        text(ctx, "shxrkkVisuals", x + 12, y + 11, accent);

        int step = tabStep();
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 28 + i * step;
            boolean active = i == tab && query.isEmpty();
            if (active) {
                round(ctx, x + 6, ty, 88, step - 2, alpha(accent, 55));
                ctx.fill(x + 6, ty + 2, x + 8, ty + step - 4, accent);
            } else if (inside(mouseX, mouseY, x + 6, ty, 88, step - 2)) {
                round(ctx, x + 6, ty, 88, step - 2, HOVER);
            }
            text(ctx, TABS[i], x + 14, ty + (step - 9) / 2, active ? WHITE : GRAY);
        }
        String[] actions = {"Буст FPS", "Двигать HUD"};
        for (int i = 0; i < actions.length; i++) {
            int by = y + h - 40 + i * 19;
            round(ctx, x + 6, by, 88, 17, inside(mouseX, mouseY, x + 6, by, 88, 17) ? HOVER : CARD);
            ctx.drawCenteredTextWithShadow(textRenderer, actions[i], x + 50, by + 5, accent);
        }

        // заголовок и поиск
        text(ctx, query.isEmpty() ? TABS[tab] : "Поиск", x + 106, y + 12, WHITE);
        int sx = x + w - 138;
        round(ctx, sx, y + 7, 130, 18, CARD);
        text(ctx, query.isEmpty() ? "печатай для поиска" : fit(query, 112) + "_", sx + 7, y + 12,
                query.isEmpty() ? GRAY : WHITE);
        ctx.fill(x + 104, y + 31, x + w - 8, y + 32, alpha(accent, 70));
        text(ctx, "ПКМ: настройки, колесо: бинд", x + 106, y + 35, GRAY);

        if (tab == GALLERY && query.isEmpty()) {
            int gw = (w - 112) / GROUPS.length;
            for (int i = 0; i < GROUPS.length; i++) {
                int gx = x + 104 + i * gw;
                boolean hover = inside(mouseX, mouseY, gx, y + TOP, gw - 4, 14);
                round(ctx, gx, y + TOP, gw - 4, 14, group == i ? alpha(accent, 110) : hover ? HOVER : CARD);
                ctx.drawCenteredTextWithShadow(textRenderer, GROUPS[i], gx + (gw - 4) / 2, y + TOP + 3,
                        group == i ? WHITE : GRAY);
            }
        }

        List<Box> boxes = layout();
        int view = viewBottom() - viewTop();
        scroll = Math.max(0, Math.min(scroll, Math.max(0, contentHeight - view)));
        shown += (scroll - shown) * 0.35f;
        if (Math.abs(scroll - shown) < 0.5f) shown = scroll;

        String hovered = null;
        ctx.enableScissor(x + 100, viewTop(), x + w - 2, viewBottom());
        for (Box b : boxes) {
            if (b.y() + b.h() < viewTop() || b.y() > viewBottom()) continue;
            boolean hover = inside(mouseX, mouseY, b.x(), b.y(), b.w(), b.h())
                    && mouseY >= viewTop() && mouseY < viewBottom();
            if (hover) hovered = b.e().title();
            draw(ctx, b, hover, accent);
        }
        ctx.disableScissor();

        if (contentHeight > view) {
            int size = Math.max(16, view * view / contentHeight);
            int pos = Math.round((view - size) * shown / (contentHeight - view));
            ctx.fill(x + w - 5, viewTop() + pos, x + w - 3, viewTop() + pos + size, accent);
        }
        String hint = waiting != null ? "Нажми клавишу, Esc убирает бинд"
                : tab == GALLERY && query.isEmpty()
                ? (hovered != null ? hovered + " · " : "") + "применится после закрытия меню"
                : "Тема: " + Theme.name();
        text(ctx, fit(hint, w - 116), x + 106, y + h - 13, waiting != null ? 0xFFFFFF55 : GRAY);
    }

    private void draw(DrawContext ctx, Box b, boolean hover, int accent) {
        Entry e = b.e();
        int x = b.x(), y = b.y(), w = b.w(), h = b.h();
        if (e.kind() == Kind.HEADER) {
            text(ctx, e.title(), x + 2, y + 3, accent);
            ctx.fill(x + textRenderer.getWidth(e.title()) + 8, y + 7, x + w, y + 8, alpha(accent, 60));
            return;
        }
        if (e.kind() == Kind.TILE) {
            if (e.on()) round(ctx, x - 1, y - 1, w + 2, h + 2, accent);
            round(ctx, x, y, w, h, hover ? HOVER : CARD);
            int ix = x + (w - 32) / 2, iy = y + (hover ? 4 : 6); // плитка «приподнимается»
            if (e.color() != 0) {
                round(ctx, ix, iy, 32, 32, e.color());
                ctx.fillGradient(ix + 2, iy + 2, ix + 30, iy + 16, 0x50FFFFFF, 0x00FFFFFF);
            } else if (e.icon() != null) {
                ctx.drawTexture(RenderLayer::getGuiTextured,
                        Identifier.of("shxrkkvisuals", "textures/gui/icon/" + e.icon() + ".png"),
                        ix, iy, 0f, 0f, 32, 32, 64, 64, 64, 64);
            } else if (e.stack() != null) {
                ctx.getMatrices().push();
                ctx.getMatrices().translate(ix, iy, 0);
                ctx.getMatrices().scale(2f, 2f, 1f);
                ctx.drawItem(e.stack(), 0, 0);
                ctx.getMatrices().pop();
            }
            ctx.drawCenteredTextWithShadow(textRenderer, fit(e.title(), w - 6), x + w / 2, y + h - 13,
                    e.on() ? accent : GRAY);
            return;
        }

        round(ctx, x, y, w, h, hover ? HOVER : CARD);
        String title = e.title();
        boolean isWaiting = e.bind() != null && e.bind().equals(waiting);
        if (e.kind() != Kind.SLIDER && e.bind() != null && Config.get(e.bind(), -1) >= 0)
            title += " [" + InputUtil.fromKeyCode(Config.get(e.bind(), -1), 0).getLocalizedText().getString() + "]";

        if (e.kind() == Kind.SLIDER) {
            text(ctx, title, x + 8, y + 7, WHITE);
            int value = Config.get(e.bind(), 0), tx = x + 60;
            int knob = tx + (value + 20) * 3;
            ctx.fill(tx, y + 10, tx + 121, y + 12, 0xFF343A52);
            ctx.fill(Math.min(knob, tx + 60), y + 10, Math.max(knob, tx + 60), y + 12, accent);
            round(ctx, knob - 3, y + 5, 7, 12, WHITE);
            text(ctx, "" + value, tx + 132, y + 7, accent);
        } else if (e.kind() == Kind.TOGGLE) {
            text(ctx, fit(title, w - 40), x + 7, y + 7, e.on() ? WHITE : GRAY);
            float target = e.on() ? 1f : 0f;
            float k = knobs.getOrDefault(e.title(), target);
            k += (target - k) * 0.3f;
            knobs.put(e.title(), k);
            round(ctx, x + w - 28, y + 6, 22, 11, e.on() ? alpha(accent, 200) : 0xFF343A52);
            round(ctx, x + w - 27 + Math.round(11 * k), y + 7, 9, 9, WHITE);
        } else {
            String value = isWaiting ? "жми..." : e.value();
            int vw = textRenderer.getWidth(value);
            text(ctx, fit(title, w - vw - 16), x + 7, y + 7, WHITE);
            text(ctx, value, x + w - 7 - vw, y + 7, isWaiting ? 0xFFFFFF55 : e.on() ? accent : GRAY);
        }
    }

    // ---------- управление ----------
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (float) vertical * 24;
        return true;
    }

    private void select(int newTab) {
        tab = newTab;
        query = "";
        open = null;
        scroll = shown = 0;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = left(), y = top(), w = pw(), h = ph();
        int step = tabStep();
        for (int i = 0; i < TABS.length; i++)
            if (inside(mx, my, x + 6, y + 28 + i * step, 88, step - 2)) {
                select(i);
                return true;
            }
        if (inside(mx, my, x + 6, y + h - 40, 88, 17)) {
            client.options.getEntityShadows().setValue(false);
            client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            client.options.getBiomeBlendRadius().setValue(0);
            client.options.write();
            NoRender.PARTICLES.on = true;
            NoRender.save();
            return true;
        }
        if (inside(mx, my, x + 6, y + h - 21, 88, 17)) {
            close();
            client.setScreen(new HudEditorScreen());
            return true;
        }
        if (tab == GALLERY && query.isEmpty()) {
            int gw = (w - 112) / GROUPS.length;
            for (int i = 0; i < GROUPS.length; i++)
                if (inside(mx, my, x + 104 + i * gw, y + TOP, gw - 4, 14)) {
                    group = i;
                    scroll = shown = 0;
                    return true;
                }
        }
        if (my >= viewTop() && my < viewBottom()) {
            for (Box b : layout()) {
                if (b.e().kind() == Kind.HEADER || !inside(mx, my, b.x(), b.y(), b.w(), b.h())) continue;
                Entry e = b.e();
                if (e.kind() == Kind.SLIDER) {
                    sliding = e.bind();
                    slidingX = b.x() + 60;
                    slide(mx);
                } else if (button == 2) waiting = e.bind();
                else e.click().accept(button);
                return true;
            }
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

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        swallowChar = false;
        if (waiting != null) { // 256 = Esc, 261 = Delete
            Config.set(waiting, keyCode == 256 || keyCode == 261 ? -1 : keyCode);
            waiting = null;
            swallowChar = true; // чтобы клавиша бинда не попала в поиск
            return true;
        }
        if (!query.isEmpty() && (keyCode == 259 || keyCode == 256)) { // Backspace или Esc
            query = keyCode == 256 ? "" : query.substring(0, query.length() - 1);
            scroll = shown = 0;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (swallowChar) {
            swallowChar = false;
            return true;
        }
        if (chr < 32 || query.length() >= 20 || query.isEmpty() && chr == ' ') return false;
        query += chr;
        scroll = shown = 0;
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
