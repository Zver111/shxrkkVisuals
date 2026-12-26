package com.shxrkk.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

// Смещения элементов HUD от их обычных мест
public class HudLayout {
    public static final int[] x = new int[6], y = new int[6];

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("shxrkkvisuals-hud.properties");
    }

    public static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) { p.load(r); } catch (IOException ignored) {}
        for (int i = 0; i < x.length; i++) {
            x[i] = Integer.parseInt(p.getProperty("x" + i, "0"));
            y[i] = Integer.parseInt(p.getProperty("y" + i, "0"));
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (int i = 0; i < x.length; i++) {
            p.setProperty("x" + i, "" + x[i]);
            p.setProperty("y" + i, "" + y[i]);
        }
        try (Writer w = Files.newBufferedWriter(file())) { p.store(w, null); }
        catch (IOException e) { e.printStackTrace(); }
    }
}
