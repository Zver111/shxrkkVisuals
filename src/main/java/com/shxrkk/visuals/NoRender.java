package com.shxrkk.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public enum NoRender {
    FIRE("Огонь"), LOW_FIRE("Low Fire"), SHAKE("Тряска камеры"), BOSSBAR("Боссбар"),
    SCOREBOARD("Табло"), PARTICLES("Частицы"), GLOW("Свечение игроков"), TOTEM("Анимация тотема"),
    EFFECTS("Значки зелий"), VIGNETTE("Затемнение краёв");

    public final String title;
    public boolean on;

    NoRender(String title) { this.title = title; }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("shxrkkvisuals-norender.properties");
    }

    public static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) { p.load(r); } catch (IOException ignored) {}
        for (NoRender n : values()) n.on = Boolean.parseBoolean(p.getProperty(n.name(), "false"));
    }

    public static void save() {
        Properties p = new Properties();
        for (NoRender n : values()) p.setProperty(n.name(), String.valueOf(n.on));
        try (Writer w = Files.newBufferedWriter(file())) { p.store(w, null); }
        catch (IOException e) { e.printStackTrace(); }
    }
}
