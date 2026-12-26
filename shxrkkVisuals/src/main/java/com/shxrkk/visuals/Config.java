package com.shxrkk.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.*;

// Бинды и настройки рук в одном файле
public class Config {
    public static final Properties P = new Properties();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("shxrkkvisuals-extra.properties"); }
    public static void load() { try (Reader r = Files.newBufferedReader(file())) { P.load(r); } catch (IOException ignored) {} }
    public static void save() {
        try (Writer w = Files.newBufferedWriter(file())) { P.store(w, null); }
        catch (IOException e) { e.printStackTrace(); }
    }
    public static int get(String key, int def) { return Integer.parseInt(P.getProperty(key, "" + def)); }
    public static void set(String key, int value) { P.setProperty(key, "" + value); save(); }
}
