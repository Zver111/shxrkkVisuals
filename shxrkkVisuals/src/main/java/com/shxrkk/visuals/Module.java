package com.shxrkk.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public enum Module {
    WATERMARK("Watermark"), ARRAY_LIST("ArrayList"), FPS("FPS"), COORDS("Coords"),
    KEYSTROKES("Keystrokes"), ARMOR("ArmorHUD"), TARGET("TargetHUD"),
    CROSSHAIR("Crosshair"), HIT_PARTICLES("HitParticles"), CHINA_HAT("ChinaHat"), INVENTORY("Inventory"), DOWN_SWING("Swing Animation"), POTIONS("PotionHUD"), CPS("CPS"),
    HITMARKER("HitMarker"), LOW_HP("LowHP"), ITEM_COUNT("ItemCounter"), DURABILITY("Прочность"),
    PING("Ping"), COMPASS("Компас"), AUTOSWAP("AutoSwap");

    public final String title;
    public boolean enabled = true;

    Module(String title) { this.title = title; }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("shxrkkvisuals.properties");
    }

    public static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            p.load(r);
        } catch (IOException ignored) { return; }
        for (Module m : values()) m.enabled = Boolean.parseBoolean(p.getProperty(m.name(), "true"));
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : values()) p.setProperty(m.name(), String.valueOf(m.enabled));
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "shxrkkVisuals");
        } catch (IOException e) { e.printStackTrace(); }
    }
}
