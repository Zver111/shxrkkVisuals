package com.shxrkk.visuals;

import java.io.IOException;
import java.nio.file.*;

// 3D-модели мечей: подменяют описание предмета в нашем ресурспаке
public class Models {
    public static final String[] NAMES = {"Обычный", "Катана", "Клеймор", "Коса", "Кинжал",
            "Гладиус", "Викинг", "Сабля", "Рапира", "Секира",
            "Карамельная катана", "Морозная коса", "Меч-ёлка"};
    private static final String[] FILES = {"", "katana", "claymore", "scythe", "dagger",
            "gladius", "viking", "saber", "rapier", "axe",
            "santa_katana", "frost_scythe", "tree_sword"};

    public static String file(int i) { return FILES[i]; }

    public static int selected() { return Math.floorMod(Config.get("model", 0), NAMES.length); }

    public static void write(Path root) throws IOException {
        for (String mat : new String[]{"diamond", "netherite"}) {
            Path out = root.resolve("assets/minecraft/items/" + mat + "_sword.json");
            if (selected() == 0) { Files.deleteIfExists(out); continue; }
            Files.createDirectories(out.getParent());
            Files.writeString(out, "{\"model\":{\"type\":\"minecraft:model\",\"model\":\"shxrkkvisuals:item/"
                    + FILES[selected()] + "\"}}");
        }
    }
}
