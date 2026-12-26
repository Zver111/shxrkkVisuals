package com.shxrkk.visuals;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Skins {
    public static final String[] COLORS = {"обычный", "красный", "фиолет", "бирюза", "золото", "зелёный", "розовый"};
    public static final String[] NAMES = {"Шлем", "Нагрудник", "Штаны", "Ботинки",
            "Алмазный меч", "Незерит. меч", "Небо", "Огонь"};
    private static final int[] RGB = {-1, 0xFF3C3C, 0xB450FF, 0x50FFFF, 0xFFC832, 0x50FF6E, 0xFF6EC7};
    public static final int[] choice = new int[NAMES.length];
    private static final String PACK = "shxrkk_custom";

    public static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) { p.load(r); } catch (IOException ignored) {}
        for (int i = 0; i < choice.length; i++)
            choice[i] = Integer.parseInt(p.getProperty("slot" + i, "0"));
    }

    public static void save() {
        Properties p = new Properties();
        for (int i = 0; i < choice.length; i++) p.setProperty("slot" + i, "" + choice[i]);
        try (Writer w = Files.newBufferedWriter(file())) { p.store(w, null); }
        catch (IOException e) { e.printStackTrace(); }
    }

    // свой цвет слота важнее темы; -1 значит не красить
    private static int pick(int slot, int themed) {
        return choice[slot] > 0 ? RGB[choice[slot]] : Theme.sync() ? themed : -1;
    }

    public static int skyColor() { return pick(6, Theme.sky()); }

    public static float daylight() {
        var world = MinecraftClient.getInstance().world;
        if (world == null) return 1f;
        return Math.max(0.12f, Math.min(1f, (float) Math.cos(world.getSkyAngleRadians(1f)) * 2f + 0.5f));
    }

    // Красит стандартные текстуры, складывает их в ресурспак и перезагружает игру
    public static void apply() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Path root = FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(PACK);
        try {
            Files.createDirectories(root);
            Files.writeString(root.resolve("pack.mcmeta"),
                    "{\"pack\":{\"pack_format\":46,\"description\":\"shxrkkVisuals\"}}");
            for (String mat : new String[]{"diamond", "netherite"}) {
                int sword = pick(mat.equals("diamond") ? 4 : 5, Theme.dark());
                paint(root, "textures/item/" + mat + "_sword.png", (x, y) -> sword, sword >= 0);
                // На одной текстуре: шлем сверху, ботинки слева снизу, нагрудник справа снизу
                int head = pick(0, Theme.bright()), chest = pick(1, Theme.bright());
                int legs = pick(2, Theme.bright()), feet = pick(3, Theme.bright());
                paint(root, "textures/entity/equipment/humanoid/" + mat + ".png",
                        (x, y) -> y < 16 ? head : x < 16 ? feet : chest, head >= 0 || chest >= 0 || feet >= 0);
                paint(root, "textures/entity/equipment/humanoid_leggings/" + mat + ".png",
                        (x, y) -> legs, legs >= 0);
            }
            int flame = pick(7, Theme.bright());
            for (String fire : new String[]{"textures/block/fire_0.png", "textures/block/fire_1.png"}) {
                paint(root, fire, (x, y) -> flame, flame >= 0);
                // без этого файла огонь перестанет двигаться
                Path meta = root.resolve("assets/minecraft/" + fire + ".mcmeta");
                if (flame >= 0) Files.writeString(meta, "{\"animation\":{}}");
                else Files.deleteIfExists(meta);
            }
            Models.write(root);
            Totems.write(root);
            Tint.write(root);
            Sets.write(root);
            PvpSkins.write(root);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        ResourcePackManager manager = mc.getResourcePackManager();
        manager.scanPacks();
        List<String> enabled = new ArrayList<>(manager.getEnabledIds());
        enabled.remove("file/" + PACK);
        enabled.add("file/" + PACK);
        manager.setEnabledProfiles(enabled);
        List<String> before = new ArrayList<>(mc.options.resourcePacks);
        mc.options.refreshResourcePacks(manager);
        if (before.equals(mc.options.resourcePacks)) mc.reloadResources();
    }

    private interface Picker { int at(int x, int y); }

    private static void paint(Path root, String path, Picker picker, boolean used) throws IOException {
        // цвет не выбран: удаляем файл, чтобы работали другие ресурспаки
        if (!used) {
            Files.deleteIfExists(root.resolve("assets/minecraft/" + path));
            return;
        }
        var source = MinecraftClient.getInstance().getDefaultResourcePack()
                .open(ResourceType.CLIENT_RESOURCES, Identifier.ofVanilla(path));
        if (source == null) throw new IOException("Нет текстуры " + path);
        Path out = root.resolve("assets/minecraft/" + path);
        Files.createDirectories(out.getParent());
        try (InputStream in = source.get(); NativeImage img = NativeImage.read(in)) {
            for (int y = 0; y < img.getHeight(); y++) {
                for (int x = 0; x < img.getWidth(); x++) {
                    int color = picker.at(x, y);
                    int argb = img.getColorArgb(x, y);
                    if (color < 0 || (argb >>> 24) == 0) continue;
                    int r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255;
                    // не перекрашиваем коричневую рукоять
                    if (path.contains("sword") && r > b + 20 && r > g) continue;
                    int light = Math.min(255, Math.max(r, Math.max(g, b)) + 30);
                    img.setColorArgb(x, y, (argb & 0xFF000000)
                            | (color >> 16 & 255) * light / 255 << 16
                            | (color >> 8 & 255) * light / 255 << 8
                            | (color & 255) * light / 255);
                }
            }
            img.writeTo(out);
        }
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("shxrkkvisuals-skins.properties");
    }
}
