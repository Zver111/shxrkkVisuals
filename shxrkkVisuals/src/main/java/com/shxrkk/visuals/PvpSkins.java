package com.shxrkk.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import java.io.*;
import java.nio.file.*;

// Металлические PvP-скины: форма ванильная, цвет и объём свои
public class PvpSkins {
    public static final String[] NAMES = {"Выкл", "Дамаск", "Воронёная сталь", "Карбон", "Лава", "Лёд"};
    // тень, основной цвет, блик
    private static final int[][] PALETTE = {
            {0x2B2F36, 0x8C949E, 0xF2F5F8}, {0x07090F, 0x27344F, 0x9DB8E8}, {0x08080A, 0x26272B, 0xE0323C},
            {0x1A0503, 0x6E1A0C, 0xFFB02E}, {0x0B2A47, 0x3E9BC8, 0xEFFFFF}};

    public static void write(Path root) throws IOException {
        int sword = Config.get("pvpSword", 0), mace = Config.get("pvpMace", 0), armor = Config.get("pvpArmor", 0);
        for (String mat : new String[]{"diamond", "netherite"}) {
            if (sword > 0) paint(root, "textures/item/" + mat + "_sword.png", sword, true);
            if (armor > 0) {
                paint(root, "textures/entity/equipment/humanoid/" + mat + ".png", armor, false);
                paint(root, "textures/entity/equipment/humanoid_leggings/" + mat + ".png", armor, false);
            }
            for (String piece : new String[]{"helmet", "chestplate", "leggings", "boots"}) {
                String path = "textures/item/" + mat + "_" + piece + ".png";
                if (armor > 0) paint(root, path, armor, false);
                else Files.deleteIfExists(root.resolve("assets/minecraft/" + path));
            }
        }
        if (mace > 0) paint(root, "textures/item/mace.png", mace, true);
    }

    private static int mix(int a, int b, float t) {
        int result = 0;
        for (int s = 0; s <= 16; s += 8)
            result |= (int) ((a >> s & 255) + ((b >> s & 255) - (a >> s & 255)) * t) << s;
        return result;
    }

    private static int light(int argb) {
        return ((argb >> 16 & 255) * 3 + (argb >> 8 & 255) * 6 + (argb & 255)) / 10;
    }

    private static boolean empty(NativeImage img, int x, int y) {
        return x < 0 || y < 0 || x >= img.getWidth() || y >= img.getHeight() || (img.getColorArgb(x, y) >>> 24) == 0;
    }

    private static void paint(Path root, String path, int style, boolean weapon) throws IOException {
        var source = MinecraftClient.getInstance().getDefaultResourcePack()
                .open(ResourceType.CLIENT_RESOURCES, Identifier.ofVanilla(path));
        if (source == null) return;
        Path out = root.resolve("assets/minecraft/" + path);
        Files.createDirectories(out.getParent());
        try (InputStream in = source.get(); NativeImage img = NativeImage.read(in)) {
            int min = 255, max = 0;
            for (int y = 0; y < img.getHeight(); y++)
                for (int x = 0; x < img.getWidth(); x++)
                    if (!empty(img, x, y)) {
                        min = Math.min(min, light(img.getColorArgb(x, y)));
                        max = Math.max(max, light(img.getColorArgb(x, y)));
                    }
            int[] c = PALETTE[style - 1];
            // сначала считаем новые цвета, потом записываем, чтобы не мешать проверке краёв
            int[] result = new int[img.getWidth() * img.getHeight()];
            for (int y = 0; y < img.getHeight(); y++) {
                for (int x = 0; x < img.getWidth(); x++) {
                    int argb = img.getColorArgb(x, y);
                    result[y * img.getWidth() + x] = argb;
                    if ((argb >>> 24) == 0) continue;
                    int r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255;
                    if (weapon && r > b + 20 && r > g) continue;   // деревянная рукоять остаётся
                    float t = (light(argb) - min) / (float) Math.max(1, max - min);
                    if (style == 1) t += (float) Math.sin((x - y) * 1.9 + Math.sin((x + y) * 0.8) * 2) * 0.18f;
                    if (style == 3) t = t * 0.45f + ((x / 1 + y) % 2 == 0 ? 0.12f : 0f);
                    if (style == 4 && (x * 7 + y * 13) % 11 < 2) t += 0.45f;
                    if (empty(img, x - 1, y) || empty(img, x, y - 1)) t += 0.22f;   // свет сверху слева
                    if (empty(img, x + 1, y) || empty(img, x, y + 1)) t -= 0.22f;   // тень снизу справа
                    if (style == 3 && (empty(img, x - 1, y) || empty(img, x, y - 1))) t = 1f;   // красная кромка
                    t = Math.max(0f, Math.min(1f, t));
                    int color = t < 0.5f ? mix(c[0], c[1], t * 2) : mix(c[1], c[2], t * 2 - 1);
                    result[y * img.getWidth() + x] = (argb & 0xFF000000) | color;
                }
            }
            for (int y = 0; y < img.getHeight(); y++)
                for (int x = 0; x < img.getWidth(); x++) img.setColorArgb(x, y, result[y * img.getWidth() + x]);
            img.writeTo(out);
        }
    }
}
