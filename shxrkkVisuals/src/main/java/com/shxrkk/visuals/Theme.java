package com.shxrkk.visuals;

import net.minecraft.util.math.MathHelper;

// Общий цвет клиента: меню, HUD, эффекты, мечи, броня, огонь, небо и туман
public class Theme {
    public static final String[] NAMES = {"Бирюза", "Фиолет", "Красная", "Золото", "Зелёная", "Розовая",
            "Синяя", "Оранжевая", "Белая", "Серая", "Графит", "Бордо", "Мята", "Радуга"};
    // яркий цвет: интерфейс, эффекты, камни, броня
    private static final int[] COLORS = {0x55FFFF, 0xB450FF, 0xFF4C4C, 0xFFC832, 0x50FF6E, 0xFF6EC7,
            0x4C8DFF, 0xFF8A2A, 0xF4F6FA, 0xA8ADB8, 0x8C92A4, 0xC22C50, 0x7CF5C4, 0xB450FF};
    // тёмный оттенок: клинки и обмотка
    private static final int[] DARK = {0x2C8C98, 0x5C2C92, 0x8E1F26, 0xA87A1E, 0x247A40, 0xA8447E,
            0x2A4A9C, 0xA4521A, 0xC9CED8, 0x6C707A, 0x34363F, 0x5E1228, 0x3E9C7E, 0x5C2C92};
    private static final int[] SKY = {0x4FA8B8, 0x4B2A72, 0x6E1E24, 0xB8863A, 0x3C7A52, 0xC2689A,
            0x23428F, 0xC2602A, 0xD8DEE6, 0x767C86, 0x1C1D24, 0x3E1020, 0x7FC8B0, 0x4B2A72};

    public static int index() { return Math.floorMod(Config.get("theme", 1), COLORS.length); }
    private static boolean rainbow() { return index() == COLORS.length - 1; }
    private static int hue(float saturation, float value) {
        return MathHelper.hsvToRgb((System.currentTimeMillis() % 6000) / 6000f, saturation, value) & 0xFFFFFF;
    }

    public static int color() { return 0xFF000000 | (rainbow() ? hue(0.65f, 1f) : COLORS[index()]); }
    // для текстур радуга не меняется, иначе пришлось бы постоянно перезагружать ресурсы
    public static int bright() { return COLORS[index()]; }
    public static int dark() { return DARK[index()]; }
    public static int sky() { return rainbow() ? hue(0.55f, 0.7f) : SKY[index()]; }
    public static String name() { return NAMES[index()]; }
    public static void next(int dir) { Config.set("theme", Math.floorMod(index() + dir, COLORS.length)); }

    public static void set(int i) { Config.set("theme", Math.floorMod(i, COLORS.length)); }
    public static int swatch(int i) { return i == COLORS.length - 1 ? 0xFF000000 | hue(0.65f, 1f) : 0xFF000000 | COLORS[i]; }

    public static boolean sync() { return Config.get("sync", 1) == 1; }
    public static boolean syncTotem() { return Config.get("synctotem", 0) == 1; }
}
