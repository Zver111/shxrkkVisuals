package com.shxrkk.visuals;

import java.util.ArrayList;
import java.util.List;

// Настройки модулей, открываются по ПКМ
public class Opt {
    public record Def(String name, String label, int min, int max, int def, int step) {}

    private static final String[] COLOR_NAMES = {"тема", "бирюза", "фиолет", "красный", "золото", "зелёный", "розовый"};
    private static final int[] COLORS = {0xFF55FFFF, 0xFFB450FF, 0xFFFF4C4C, 0xFFFFC832, 0xFF50FF6E, 0xFFFF6EC7};
    public static final String[] PARTICLES = {"свет", "огонь", "сердца", "ноты", "синий огонь", "сакура", "снег", "искры"};

    public static int get(String key, String name, int def) { return Config.get("set:" + key + ":" + name, def); }

    public static int color(String key) {
        int i = get(key, "color", 0);
        return i <= 0 || i > COLORS.length ? Theme.color() : COLORS[i - 1];
    }

    public static List<Def> defs(String key) {
        List<Def> list = new ArrayList<>();
        String n = key.substring(2);
        if (" CROSSHAIR CHINA_HAT JUMP TRAIL TARGET_RING HALO ORBS SLOT WINGS PULSE SPIRAL MARK ".contains(" " + n + " "))
            list.add(new Def("color", "Цвет", 0, 6, 0, 1));
        if (n.equals("DOWN_SWING")) list.add(new Def("anim", "Анимация", 0, 3, 0, 1));
        switch (n) {
            case "CROSSHAIR" -> {
                list.add(new Def("size", "Длина", 2, 12, 5, 1));
                list.add(new Def("gap", "Зазор", 0, 8, 2, 1));
            }
            case "CHINA_HAT", "HALO", "JUMP", "WINGS", "PULSE", "SPIRAL", "MARK" ->
                    list.add(new Def("size", "Размер %", 50, 200, 100, 25));
            case "TRAIL" -> list.add(new Def("len", "Длина", 10, 100, 30, 10));
            case "ORBS" -> list.add(new Def("count", "Количество", 1, 8, 3, 1));
            case "SNOW" -> list.add(new Def("count", "Густота", 1, 15, 4, 1));
            case "KILL", "HIT_FX" -> list.add(new Def("count", "Частиц", 10, 150, 40, 10));
            default -> {}
        }
        if (" AURA STEPS HIT_FX FIREFLY KILL ".contains(" " + n + " "))
            list.add(new Def("type", "Частицы", 0, PARTICLES.length - 1, n.equals("AURA") ? 2 : 0, 1));
        return list;
    }

    public static String text(String key, Def d) {
        int v = get(key, d.name(), d.def());
        if (d.name().equals("color")) return COLOR_NAMES[v];
        if (d.name().equals("type")) return PARTICLES[v];
        if (d.name().equals("anim")) return new String[]{"вниз", "рубящий", "тычок", "вращение"}[v];
        return "" + v;
    }

    public static void change(String key, Def d, int dir) {
        int v = get(key, d.name(), d.def()) + dir * d.step();
        if (v > d.max()) v = d.min();
        if (v < d.min()) v = d.max();
        Config.set("set:" + key + ":" + d.name(), v);
    }
}
