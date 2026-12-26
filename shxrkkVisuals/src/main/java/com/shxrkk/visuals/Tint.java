package com.shxrkk.visuals;

import net.minecraft.client.texture.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;

// Перекрашивает собственные текстуры мода и кладёт копии в наш ресурспак
public class Tint {
    private static final String[] DARK = {"steel", "edge", "fuller", "dark", "damask", "hamon", "silk", "redwrap"};
    private static final String[] BRIGHT = {"ruby", "sapphire", "emerald"};

    public static void write(Path root) throws IOException {
        for (String n : DARK) sword(root, n, n.equals("edge") ? Theme.bright() : Theme.dark());
        for (String n : BRIGHT) sword(root, n, Theme.bright());
        if (Theme.syncTotem() && Totems.selected() > 0)
            tint("/assets/shxrkkvisuals/totems/t" + Totems.selected() + ".png",
                    root.resolve("assets/minecraft/textures/item/totem_of_undying.png"), Theme.bright());
    }

    private static void sword(Path root, String name, int color) throws IOException {
        Path out = root.resolve("assets/shxrkkvisuals/textures/item/sw_" + name + ".png");
        if (!Theme.sync()) Files.deleteIfExists(out);
        else tint("/assets/shxrkkvisuals/textures/item/sw_" + name + ".png", out, color);
    }

    private static void tint(String source, Path out, int color) throws IOException {
        try (InputStream in = Tint.class.getResourceAsStream(source)) {
            if (in == null) throw new IOException("Нет текстуры " + source);
            Files.createDirectories(out.getParent());
            try (NativeImage img = NativeImage.read(in)) {
                for (int y = 0; y < img.getHeight(); y++)
                    for (int x = 0; x < img.getWidth(); x++)
                        img.setColorArgb(x, y, shade(img.getColorArgb(x, y), color));
                img.writeTo(out);
            }
        }
    }

    // яркость берём из исходной текстуры, цвет из темы, блики остаются светлыми
    public static int shade(int argb, int color) {
        int light = Math.max(argb >> 16 & 255, Math.max(argb >> 8 & 255, argb & 255));
        int shine = Math.max(0, light - 200);
        int result = argb & 0xFF000000;
        for (int bit = 0; bit <= 16; bit += 8)
            result |= Math.min(255, (color >> bit & 255) * (light + 40) / 220 + shine) << bit;
        return result;
    }
}
