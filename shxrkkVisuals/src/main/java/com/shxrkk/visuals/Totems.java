package com.shxrkk.visuals;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;

// Текстуры тотемов: выбранная копируется в наш ресурспак
public class Totems {
    public static final String[] NAMES = {"Обычный", "Золотой идол", "Ледяной кристалл", "Страж пустоты",
            "Феникс", "Акула", "Чёрная акула", "Акула бездны", "Акула-молот",
            "Кровавый страж", "Изумрудный страж", "Теневой страж"};

    public static int selected() { return Math.floorMod(Config.get("totem", 0), NAMES.length); }

    public static void write(Path root) throws IOException {
        Path out = root.resolve("assets/minecraft/textures/item/totem_of_undying.png");
        if (selected() == 0) { Files.deleteIfExists(out); return; }
        String path = "/assets/shxrkkvisuals/totems/t" + selected() + ".png";
        try (InputStream in = Totems.class.getResourceAsStream(path)) {
            if (in == null) throw new IOException("Нет текстуры " + path);
            Files.createDirectories(out.getParent());
            Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
