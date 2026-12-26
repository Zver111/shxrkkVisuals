package com.shxrkk.visuals;

// Общий цвет клиента: меню, HUD, прицел, шляпа и акула
public class Theme {
    public static final String[] NAMES = {"Бирюза", "Фиолет", "Красная", "Золото", "Зелёная", "Розовая"};
    private static final int[] COLORS = {0xFF55FFFF, 0xFFB450FF, 0xFFFF4C4C, 0xFFFFC832, 0xFF50FF6E, 0xFFFF6EC7};

    private static int index() { return Math.floorMod(Config.get("theme", 0), COLORS.length); }
    public static int color() { return COLORS[index()]; }
    public static String name() { return NAMES[index()]; }
    public static void next() { Config.set("theme", (index() + 1) % COLORS.length); }
}
